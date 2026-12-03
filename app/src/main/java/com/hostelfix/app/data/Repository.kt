package com.hostelfix.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class Repository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Students log in with registration number; Firebase needs an email, so we build one.
    private fun email(regNo: String) = "${regNo.trim().lowercase()}@hostelfix.app"

    suspend fun currentProfile(): UserProfile? {
        val u = auth.currentUser ?: return null
        return db.collection("users").document(u.uid).get().await().toObject(UserProfile::class.java)
    }

    suspend fun login(regNo: String, pwd: String, role: String): UserProfile {
        auth.signInWithEmailAndPassword(email(regNo), pwd).await()
        val p = currentProfile()
        if (p == null) {
            auth.signOut()
            throw Exception("Profile not found. Please contact the admin.")
        }
        if (p.role != role) {
            auth.signOut()
            throw Exception("This account is not registered as ${if (role == "admin") "staff" else role}.")
        }
        return p
    }

    fun logout() = auth.signOut()

    // ---------- live lists ----------
    fun myComplaints(uid: String): Flow<List<Complaint>> = callbackFlow {
        val l = db.collection("complaints").whereEqualTo("userId", uid).addSnapshotListener { s, e ->
            if (e != null) { close(e); return@addSnapshotListener }
            if (s != null) trySend(s.toObjects(Complaint::class.java).sortedByDescending { it.createdAt })
        }
        awaitClose { l.remove() }
    }

    fun allComplaints(): Flow<List<Complaint>> = callbackFlow {
        val l = db.collection("complaints").addSnapshotListener { s, e ->
            if (e != null) { close(e); return@addSnapshotListener }
            if (s != null) trySend(s.toObjects(Complaint::class.java).sortedByDescending { it.createdAt })
        }
        awaitClose { l.remove() }
    }

    fun notices(): Flow<List<Notice>> = callbackFlow {
        val l = db.collection("notices").addSnapshotListener { s, e ->
            if (e != null) { close(e); return@addSnapshotListener }
            if (s != null) trySend(s.toObjects(Notice::class.java).sortedByDescending { it.createdAt })
        }
        awaitClose { l.remove() }
    }

    fun notifications(uid: String): Flow<List<UserNotification>> = callbackFlow {
        val l = db.collection("notifications").whereEqualTo("userId", uid).addSnapshotListener { s, e ->
            if (e != null) { close(e); return@addSnapshotListener }
            if (s != null) trySend(s.toObjects(UserNotification::class.java).sortedByDescending { it.createdAt })
        }
        awaitClose { l.remove() }
    }

    // ---------- complaints ----------
    // Reads the counter, adds 1 and saves the complaint in ONE transaction, so numbers never repeat.
    suspend fun addComplaint(c: Complaint) {
        val counterRef = db.collection("counters").document("complaints")
        val newRef = db.collection("complaints").document()
        db.runTransaction { tx ->
            val snap = tx.get(counterRef)
            val next = (snap.getLong("last") ?: 1000L) + 1
            tx.set(counterRef, mapOf("last" to next))
            tx.set(newRef, c.copy(complaintNo = "CMP$next"))
            null
        }.await()
    }

    // Student actions (confirm / reopen): no notification needed.
    suspend fun update(id: String, fields: Map<String, Any>) {
        db.collection("complaints").document(id).update(fields).await()
    }

    // Admin action: changes the status AND creates a notification for the student, in one batch.
    suspend fun updateStatus(c: Complaint, status: String, remark: String) {
        val now = System.currentTimeMillis()
        val label = if (c.complaintNo.isNotBlank()) "#${c.complaintNo}" else c.title
        val body = "Status: $status" + if (remark.isNotBlank()) " | Remark: $remark" else ""
        val batch = db.batch()
        batch.update(
            db.collection("complaints").document(c.id),
            mapOf("status" to status, "remark" to remark, "updatedAt" to now)
        )
        batch.set(
            db.collection("notifications").document(),
            UserNotification(
                userId = c.userId, complaintId = c.id, complaintNo = c.complaintNo,
                title = "Complaint $label updated", body = body, read = false, createdAt = now
            )
        )
        batch.commit().await()
    }

    suspend fun markRead(ids: List<String>) {
        if (ids.isEmpty()) return
        val batch = db.batch()
        ids.forEach { batch.update(db.collection("notifications").document(it), "read", true) }
        batch.commit().await()
    }

    suspend fun addNotice(n: Notice) { db.collection("notices").add(n).await() }
}
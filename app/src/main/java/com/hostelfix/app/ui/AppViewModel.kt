package com.hostelfix.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.hostelfix.app.ai.ComplaintAi
import com.hostelfix.app.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class AppViewModel : ViewModel() {
    private val repo = Repository()
    private val jobs = mutableListOf<Job>()

    var user by mutableStateOf<UserProfile?>(null); private set
    var checking by mutableStateOf(true); private set
    var busy by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null); private set
    var complaints by mutableStateOf<List<Complaint>>(emptyList()); private set
    var notices by mutableStateOf<List<Notice>>(emptyList()); private set
    var notifications by mutableStateOf<List<UserNotification>>(emptyList()); private set
    val unreadCount: Int get() = notifications.count { !it.read }

    val chat = mutableStateListOf<ChatMsg>()
    var draft by mutableStateOf(Draft()); private set
    var aiBusy by mutableStateOf(false); private set

    init {
        viewModelScope.launch {
            try { repo.currentProfile()?.let { start(it) } } catch (_: Exception) { }
            checking = false
        }
    }

    fun clearMessage() { message = null }

    private fun friendly(e: Exception) = when (e) {
        is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> "Wrong ID or password."
        else -> e.localizedMessage ?: "Something went wrong. Try again."
    }

    private fun start(p: UserProfile) {
        jobs.forEach { it.cancel() }
        jobs.clear()
        user = p
        jobs += viewModelScope.launch {
            (if (p.role == "student") repo.myComplaints(p.uid) else repo.allComplaints())
                .catch { }.collect { complaints = it }
        }
        jobs += viewModelScope.launch { repo.notices().catch { }.collect { notices = it } }
        if (p.role == "student") {
            jobs += viewModelScope.launch { repo.notifications(p.uid).catch { }.collect { notifications = it } }
        }
        resetChat()
    }

    fun login(regNo: String, pwd: String, role: String) {
        if (regNo.isBlank() || pwd.isBlank()) { message = "Enter your ID and password."; return }
        viewModelScope.launch {
            busy = true; message = null
            try { start(repo.login(regNo, pwd, role)) } catch (e: Exception) { message = friendly(e) }
            busy = false
        }
    }

    fun logout() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        repo.logout()
        user = null; complaints = emptyList(); notices = emptyList(); notifications = emptyList(); message = null
    }

    // ---------- AI chat + form ----------
    private fun resetChat() {
        chat.clear()
        val first = user?.name?.substringBefore(' ').orEmpty().ifBlank { "there" }
        chat.add(ChatMsg("Hi $first! Tell me what is wrong and I will fill the form for you.", false))
        draft = Draft(contact = user?.phone.orEmpty())
    }

    fun startDraft(category: String) {
        resetChat()
        draft = draft.copy(category = category)
    }

    fun updateDraft(d: Draft) { draft = d }

    fun sendChat(text: String) {
        if (text.isBlank() || aiBusy) return
        val history = chat.toList()
        chat.add(ChatMsg(text.trim(), true))
        aiBusy = true
        viewModelScope.launch {
            try {
                val r = ComplaintAi.analyse(history, text.trim())
                chat.add(ChatMsg(r.reply, false))
                draft = draft.copy(
                    subject = r.subject.ifBlank { draft.subject },
                    category = r.category.ifBlank { draft.category },
                    priority = r.priority.ifBlank { draft.priority },
                    description = r.description.ifBlank { draft.description }
                )
            } catch (e: Exception) {
                chat.add(ChatMsg("AI error: ${e.message}", false))
            }
            aiBusy = false
        }
    }

    fun submit(onDone: () -> Unit) {
        val u = user ?: return
        val d = draft
        if (d.subject.isBlank() || d.description.isBlank() || d.category.isBlank()) {
            message = "Please fill subject, category and description."; return
        }
        viewModelScope.launch {
            busy = true
            try {
                val now = System.currentTimeMillis()
                repo.addComplaint(
                    Complaint(
                        userId = u.uid, studentName = u.name, regNo = u.regNo, block = u.block, room = u.room,
                        title = d.subject.trim(), category = d.category, description = d.description.trim(),
                        priority = d.priority, contact = d.contact.trim(), image = d.image,
                        status = Status.PENDING, createdAt = now, updatedAt = now
                    )
                )
                message = null
                resetChat()
                onDone()
            } catch (e: Exception) { message = friendly(e) }
            busy = false
        }
    }

    // ---------- status changes ----------
    // Admin: updates the complaint and creates a notification for the student.
    fun setStatus(c: Complaint, status: String, remark: String) {
        viewModelScope.launch {
            try { repo.updateStatus(c, status, remark) } catch (e: Exception) { message = friendly(e) }
        }
    }

    // Student: confirm the fix or reopen.
    fun confirm(c: Complaint, rating: Int) = studentUpdate(c.id, mapOf("status" to Status.CLOSED, "rating" to rating))

    fun reopen(c: Complaint) =
        studentUpdate(c.id, mapOf("status" to Status.REOPENED, "remark" to "Reopened by student: problem not fixed."))

    private fun studentUpdate(id: String, f: Map<String, Any>) {
        viewModelScope.launch {
            try { repo.update(id, f + ("updatedAt" to System.currentTimeMillis())) }
            catch (e: Exception) { message = friendly(e) }
        }
    }

    fun markAllRead() {
        val ids = notifications.filter { !it.read }.map { it.id }
        if (ids.isEmpty()) return
        viewModelScope.launch { try { repo.markRead(ids) } catch (_: Exception) { } }
    }

    fun postNotice(title: String, body: String, tag: String, onDone: () -> Unit) {
        if (title.isBlank() || body.isBlank()) { message = "Enter title and message."; return }
        viewModelScope.launch {
            try {
                repo.addNotice(Notice(title = title.trim(), body = body.trim(), tag = tag, createdAt = System.currentTimeMillis()))
                message = null; onDone()
            } catch (e: Exception) { message = friendly(e) }
        }
    }
}
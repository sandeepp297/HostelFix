package com.hostelfix.app.data

import com.google.firebase.firestore.DocumentId

object Status {
    const val PENDING = "Pending"
    const val IN_PROGRESS = "In Progress"
    const val RESOLVED = "Resolved"
    const val CLOSED = "Closed"
    const val REOPENED = "Reopened"
}

val CATEGORIES = listOf("Electrical", "Plumbing", "WiFi", "Cleaning", "Mess", "Furniture", "Security", "Other")
val PRIORITIES = listOf("Low", "Medium", "High")

// Replace these with real LPU hostel numbers before publishing.
object Contacts {
    const val WARDEN = "0000000000"
    const val SECURITY = "0000000000"
    const val MEDICAL = "0000000000"
}

data class UserProfile(
    @DocumentId val uid: String = "",
    val regNo: String = "",
    val name: String = "",
    val role: String = "student", // student | admin (admin = hostel staff)
    val block: String = "",
    val room: String = "",
    val phone: String = "",
    val course: String = "",
    val hostel: String = "",
    val photo: String = ""
)

data class Complaint(
    @DocumentId val id: String = "",
    val complaintNo: String = "",
    val userId: String = "",
    val studentName: String = "",
    val regNo: String = "",
    val block: String = "",
    val room: String = "",
    val title: String = "",
    val category: String = "Other",
    val description: String = "",
    val priority: String = "Medium",
    val contact: String = "",
    val image: String = "",
    val status: String = Status.PENDING,
    val remark: String = "",
    val rating: Int = 0,
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)

data class Notice(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val tag: String = "Notice",
    val createdAt: Long = 0
)

data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val complaintId: String = "",
    val complaintNo: String = "",
    val title: String = "",
    val body: String = "",
    val read: Boolean = false,
    val createdAt: Long = 0
)

data class ChatMsg(val text: String, val fromUser: Boolean)

data class Draft(
    val subject: String = "",
    val category: String = "",
    val priority: String = "Medium",
    val description: String = "",
    val contact: String = "",
    val image: String = ""
)
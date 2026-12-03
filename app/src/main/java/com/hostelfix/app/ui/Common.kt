package com.hostelfix.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.Status
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val CardBorder = Color(0xFFE3E1F2)

val CATEGORY_COLORS = mapOf(
    "Electrical" to Color(0xFFFEF3C7), "Plumbing" to Color(0xFFDBEAFE), "WiFi" to Color(0xFFE0E7FF),
    "Cleaning" to Color(0xFFDCFCE7), "Mess" to Color(0xFFFFE4E6), "Furniture" to Color(0xFFFDE8D7),
    "Security" to Color(0xFFE5E7EB), "Other" to Color(0xFFF3E8FF)
)

fun formatDate(ms: Long): String =
    if (ms == 0L) "" else SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ms))

@Composable
fun ScreenTitle(text: String) = Text(text, fontSize = 22.sp, fontWeight = FontWeight.Bold)

@Composable
fun StatusChip(status: String) {
    val (bg, fg) = when (status) {
        Status.PENDING -> Color(0xFFFFF1E0) to Color(0xFFB45309)
        Status.IN_PROGRESS, Status.REOPENED -> Color(0xFFE0E7FF) to Color(0xFF3730A3)
        else -> Color(0xFFDCFCE7) to Color(0xFF166534)
    }
    Text(
        status, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(bg, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

package com.hostelfix.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.Complaint

// Indigo bar at the top of every screen. Pass onBack to show the back arrow.
@Composable
fun AppTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().background(Indigo).statusBarsPadding().height(56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
        } else Spacer(Modifier.width(12.dp))
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        actions()
    }
}

fun categoryIcon(cat: String): ImageVector = when (cat) {
    "Electrical" -> Icons.Default.Bolt
    "Plumbing" -> Icons.Default.WaterDrop
    "WiFi" -> Icons.Default.Wifi
    "Cleaning" -> Icons.Default.CleaningServices
    "Mess" -> Icons.Default.Restaurant
    "Furniture" -> Icons.Default.Chair
    "Security" -> Icons.Default.Security
    else -> Icons.Default.Build
}

fun numberLabel(c: Complaint) =
    if (c.complaintNo.isNotBlank()) "#${c.complaintNo}" else "#" + c.id.take(6).uppercase()

@Composable
fun ComplaintRow(c: Complaint, showStudent: Boolean = false, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(46.dp).background(CATEGORY_COLORS[c.category] ?: Color(0xFFEFEDFA), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(categoryIcon(c.category), null, tint = Indigo) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(numberLabel(c), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    StatusChip(c.status)
                }
                Text(c.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                Text(
                    if (showStudent) "${c.studentName} | Block ${c.block}, Room ${c.room}" else formatDate(c.createdAt),
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

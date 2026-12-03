package com.hostelfix.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.Complaint
import com.hostelfix.app.data.Status

@Composable
fun DetailScreen(vm: AppViewModel, id: String, onBack: () -> Unit) {
    val c = vm.complaints.firstOrNull { it.id == id }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Complaint Details", onBack)
        if (c == null) Text("Complaint not found.", Modifier.padding(16.dp))
        else DetailBody(vm, c, vm.user?.role != "student")
    }
}

@Composable
private fun DetailBody(vm: AppViewModel, c: Complaint, isAdmin: Boolean) {
    var newStatus by remember(c.id, c.status) { mutableStateOf(c.status) }
    var remark by remember(c.id) { mutableStateOf(c.remark) }
    var rating by remember { mutableIntStateOf(5) }
    val img = remember(c.image) { base64ToBitmap(c.image) }
    val steps = listOf("Complaint Raised", Status.IN_PROGRESS, Status.RESOLVED, Status.CLOSED)
    val cur = when (c.status) {
        Status.PENDING -> 0
        Status.IN_PROGRESS, Status.REOPENED -> 1
        Status.RESOLVED -> 2
        else -> 3
    }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(48.dp).background(CATEGORY_COLORS[c.category] ?: Color(0xFFEFEDFA), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { Icon(categoryIcon(c.category), null, tint = Indigo) }
                Column(Modifier.weight(1f)) {
                    Text(numberLabel(c), fontWeight = FontWeight.Bold)
                    Text(c.title, fontSize = 14.sp)
                }
                StatusChip(c.status)
            }
        }

        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Details", fontWeight = FontWeight.Bold)
                Line("Date", formatDate(c.createdAt))
                Line("Category", c.category)
                Line("Priority", c.priority)
                Line("Description", c.description)
                if (isAdmin) {
                    Line("Student", "${c.studentName} (${c.regNo})")
                    Line("Location", "Block ${c.block}, Room ${c.room}")
                    if (c.contact.isNotBlank()) Line("Contact", c.contact)
                }
                if (img != null) {
                    Text("Attachment", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Image(
                        img, "Attachment", contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
            }
        }

        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Status Timeline", fontWeight = FontWeight.Bold)
                steps.forEachIndexed { i, s ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(14.dp).background(if (i <= cur) Indigo else Color(0xFFD5D3E6), CircleShape))
                        Column {
                            Text(s, fontWeight = if (i == cur) FontWeight.Bold else FontWeight.Normal)
                            if (i == 0) Text(formatDate(c.createdAt), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            else if (i == cur) Text(formatDate(c.updatedAt), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (c.remark.isNotBlank()) {
                    HorizontalDivider()
                    Text("Staff remark", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(c.remark)
                }
                if (c.status == Status.CLOSED && c.rating > 0) Text("Student rating: ${c.rating}/5")
            }
        }

        if (!isAdmin && c.status == Status.RESOLVED) {
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Is your problem fixed?", fontWeight = FontWeight.Bold)
                    Row {
                        (1..5).forEach { i ->
                            IconButton(onClick = { rating = i }) {
                                Icon(if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder, "$i stars", tint = Indigo)
                            }
                        }
                    }
                    Button(onClick = { vm.confirm(c, rating) }, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("Confirm Solved") }
                    OutlinedButton(onClick = { vm.reopen(c) }, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("Not solved - Reopen") }
                }
            }
        }

        if (isAdmin && c.status != Status.CLOSED) {
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Indigo)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Update Complaint", fontWeight = FontWeight.Bold)
                    Text("Update Status", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(Status.PENDING, Status.IN_PROGRESS, Status.RESOLVED).forEach { s ->
                            FilterChip(selected = newStatus == s, onClick = { newStatus = s }, label = { Text(s, fontSize = 12.sp, maxLines = 1) })
                        }
                    }
                    OutlinedTextField(remark, { remark = it }, Modifier.fillMaxWidth(), minLines = 2, label = { Text("Add Remark (Optional)") })
                    Button(
                        onClick = { vm.setStatus(c, newStatus, remark.trim()) },
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Update", fontWeight = FontWeight.Bold) }
                    Text("The student gets a notification.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun Line(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(90.dp))
        Text(value.ifBlank { "-" }, fontSize = 14.sp, modifier = Modifier.weight(1f))
    }
}

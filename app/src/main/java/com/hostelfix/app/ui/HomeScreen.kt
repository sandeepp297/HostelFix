package com.hostelfix.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.Status

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onRoom: () -> Unit,
    onComplaints: () -> Unit,
    onNotices: () -> Unit,
    onBell: () -> Unit
) {
    val user = vm.user ?: return
    val latest = vm.complaints.firstOrNull { it.status != Status.CLOSED }

    Column(Modifier.fillMaxSize()) {
        AppTopBar("LPU Hostel", actions = {
            IconButton(onClick = onBell) {
                BadgedBox(badge = { if (vm.unreadCount > 0) Badge { Text("${vm.unreadCount}") } }) {
                    Icon(Icons.Default.Notifications, "Notifications", tint = Color.White)
                }
            }
        })
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).background(Indigo, CircleShape), contentAlignment = Alignment.Center) {
                            Text(user.name.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Welcome, ${user.name.substringBefore(' ')}!", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text("Block ${user.block} | Room ${user.room}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFEDFA)),
                    border = BorderStroke(1.dp, Indigo)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Something wrong in your room?", fontWeight = FontWeight.Bold)
                        Text("Tell our AI. It fills the complaint form for you.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = { vm.startDraft(""); onNew() }) { Text("Ask AI") }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile("Raise Complaint", Icons.Default.Campaign, Modifier.weight(1f)) { vm.startDraft(""); onNew() }
                        Tile("My Room Details", Icons.Default.Bed, Modifier.weight(1f), onRoom)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile("My Complaints", Icons.Default.Description, Modifier.weight(1f), onComplaints)
                        Tile("Notices", Icons.Default.Info, Modifier.weight(1f), onNotices)
                    }
                }
            }
            if (latest != null) item {
                val step = when (latest.status) {
                    Status.PENDING -> 1
                    Status.IN_PROGRESS, Status.REOPENED -> 2
                    else -> 3
                }
                Card(
                    Modifier.fillMaxWidth().clickable { onOpen(latest.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${numberLabel(latest)}  ${latest.title}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            StatusChip(latest.status)
                        }
                        LinearProgressIndicator(progress = { step / 3f }, modifier = Modifier.fillMaxWidth(), color = Indigo)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("Submitted", "In Progress", "Resolved").forEach {
                                Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (latest.remark.isNotBlank()) Text(latest.remark, fontSize = 13.sp)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent Updates", fontWeight = FontWeight.Bold)
                    Text("View All", color = Indigo, fontSize = 13.sp, modifier = Modifier.clickable { onNotices() })
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (vm.notices.isEmpty()) {
                        Text("No updates yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    vm.notices.take(2).forEach { n ->
                        Card(
                            Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(n.title, fontWeight = FontWeight.SemiBold)
                                Text(formatDate(n.createdAt), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Tile(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier.clickable { onClick() }, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.size(48.dp).background(Color(0xFFEFEDFA), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Indigo)
            }
            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

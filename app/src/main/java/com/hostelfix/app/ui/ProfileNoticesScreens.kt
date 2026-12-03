package com.hostelfix.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.Contacts
import com.hostelfix.app.data.Status

@Composable
fun ProfileScreen(vm: AppViewModel, onPanel: () -> Unit) {
    val u = vm.user ?: return
    val total = vm.complaints.size
    val solved = vm.complaints.count { it.status == Status.RESOLVED || it.status == Status.CLOSED }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Profile")
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(Modifier.size(96.dp).background(Indigo, CircleShape), contentAlignment = Alignment.Center) {
                Text(u.name.take(1).uppercase(), color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            }
            Text(u.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                if (u.role == "admin") "Staff" else "Student", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = Color(0xFF3730A3),
                modifier = Modifier.background(Color(0xFFE0E7FF), CircleShape).padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Section("Personal details") {
                InfoRow(if (u.role == "student") "Registration no." else "Employee ID", u.regNo)
                InfoRow("Full name", u.name)
                if (u.role == "student") InfoRow("Course", u.course)
                InfoRow("Phone", u.phone)
            }
            if (u.role == "student") {
                Section("Hostel details") {
                    InfoRow("Hostel", u.hostel)
                    InfoRow("Block", u.block)
                    InfoRow("Room", u.room)
                }
                Section("My complaints") {
                    InfoRow("Total raised", "$total")
                    InfoRow("Resolved", "$solved")
                    InfoRow("Open", "${total - solved}")
                }
            } else {
                Button(onClick = onPanel, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("Admin Panel") }
            }
            OutlinedButton(onClick = { vm.logout() }, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("Logout") }
        }
    }
}

@Composable
fun MyRoomScreen(vm: AppViewModel, onBack: () -> Unit) {
    val u = vm.user ?: return
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        AppTopBar("My Room Details", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Section("Room") {
                InfoRow("Hostel", u.hostel)
                InfoRow("Block", u.block)
                InfoRow("Room no.", u.room)
                InfoRow("Course", u.course)
                InfoRow("Phone", u.phone)
            }
            Section("Hostel office") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Warden" to Contacts.WARDEN, "Security" to Contacts.SECURITY, "Medical" to Contacts.MEDICAL).forEach { (l, n) ->
                        OutlinedButton(
                            onClick = { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$n"))) },
                            modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)
                        ) { Text(l, fontSize = 13.sp) }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(vm: AppViewModel, onBack: () -> Unit, onOpen: (String) -> Unit) {
    // Everything is marked as read when the student leaves this screen.
    DisposableEffect(Unit) { onDispose { vm.markAllRead() } }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Notifications", onBack)
        if (vm.notifications.isEmpty()) {
            Text("No notifications yet.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.notifications) { n ->
                Card(
                    Modifier.fillMaxWidth().clickable { onOpen(n.complaintId) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = if (n.read) Color.White else Color(0xFFEFEDFA)),
                    border = BorderStroke(1.dp, if (n.read) CardBorder else Indigo)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(n.title, fontWeight = if (n.read) FontWeight.Normal else FontWeight.Bold)
                        Text(n.body, fontSize = 13.sp)
                        Text(formatDate(n.createdAt), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// Student: reads notices. Admin: also posts notices.
@Composable
fun NoticesScreen(vm: AppViewModel) {
    val isAdmin = vm.user?.role == "admin"
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Notice") }
    LaunchedEffect(Unit) { vm.clearMessage() }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Notices")
        LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (isAdmin) item {
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Indigo)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Send a notice", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Notice", "Water", "WiFi", "Mess").forEach { t ->
                                FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t) })
                            }
                        }
                        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Title") })
                        OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth(), minLines = 3, label = { Text("Message") })
                        vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(
                            onClick = { vm.postNotice(title, body, tag) { title = ""; body = "" } },
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Post notice") }
                    }
                }
            }
            if (vm.notices.isEmpty()) item { Text("No notices yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(vm.notices) { n ->
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(n.tag, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Indigo)
                        Text(n.title, fontWeight = FontWeight.Bold)
                        Text(n.body, fontSize = 14.sp)
                        Text(formatDate(n.createdAt), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "-" }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

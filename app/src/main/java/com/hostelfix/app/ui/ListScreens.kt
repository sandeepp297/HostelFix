package com.hostelfix.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.Complaint
import com.hostelfix.app.data.Status

private fun isPending(c: Complaint) = c.status == Status.PENDING || c.status == Status.REOPENED
private fun isDone(c: Complaint) = c.status == Status.RESOLVED || c.status == Status.CLOSED

// Student: "My Complaints". Admin: "All Complaints". Same screen, different data.
@Composable
fun ComplaintsScreen(vm: AppViewModel, onOpen: (String) -> Unit) {
    val isAdmin = vm.user?.role != "student"
    val tabs = listOf("All", "Pending", "In Progress", "Resolved")
    var tab by remember { mutableIntStateOf(0) }
    val all = vm.complaints
    val list = when (tab) {
        1 -> all.filter { isPending(it) }
        2 -> all.filter { it.status == Status.IN_PROGRESS }
        3 -> all.filter { isDone(it) }
        else -> all
    }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(if (isAdmin) "All Complaints" else "My Complaints")
        TabRow(selectedTabIndex = tab, containerColor = Color.White, contentColor = Indigo) {
            tabs.forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t, fontSize = 12.sp, maxLines = 1) })
            }
        }
        if (list.isEmpty()) {
            Text("No complaints here yet.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(list) { c -> ComplaintRow(c, showStudent = isAdmin) { onOpen(c.id) } }
        }
    }
}

// Admin home: counts + recent complaints.
@Composable
fun DashboardScreen(vm: AppViewModel, onOpen: (String) -> Unit, onViewAll: () -> Unit) {
    val all = vm.complaints
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Staff Dashboard")
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CountCard("Pending", all.count { isPending(it) }, Color(0xFFB45309), Modifier.weight(1f))
                    CountCard("In Progress", all.count { it.status == Status.IN_PROGRESS }, Indigo, Modifier.weight(1f))
                    CountCard("Resolved", all.count { isDone(it) }, Color(0xFF166534), Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Recent Complaints", fontWeight = FontWeight.Bold)
                    TextButton(onClick = onViewAll, contentPadding = PaddingValues(0.dp)) { Text("View All") }
                }
            }
            if (all.isEmpty()) item { Text("No complaints yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(all.take(5)) { c -> ComplaintRow(c, showStudent = true) { onOpen(c.id) } }
        }
    }
}

@Composable
private fun CountCard(label: String, value: Int, color: Color, modifier: Modifier) {
    Card(
        modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("$value", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

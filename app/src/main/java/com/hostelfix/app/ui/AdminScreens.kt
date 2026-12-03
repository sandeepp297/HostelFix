package com.hostelfix.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.CATEGORIES
import com.hostelfix.app.data.Status

@Composable
fun AdminPanelScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onComplaints: () -> Unit,
    onNotices: () -> Unit,
    onReports: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Admin Panel", onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PanelRow("Send Notices", Icons.Default.Campaign, onNotices)
            PanelRow("View Complaints", Icons.Default.Description, onComplaints)
            PanelRow("View Reports", Icons.Default.BarChart, onReports)
            PanelRow("Logout", Icons.AutoMirrored.Filled.Logout) { vm.logout() }
        }
    }
}

@Composable
private fun PanelRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, null, tint = Indigo)
            Text(label, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ReportsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val all = vm.complaints
    val total = all.size.coerceAtLeast(1)
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Reports", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Total complaints: ${all.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("By status", fontWeight = FontWeight.Bold)
                    BarRow("Pending", all.count { it.status == Status.PENDING || it.status == Status.REOPENED }, total)
                    BarRow("In Progress", all.count { it.status == Status.IN_PROGRESS }, total)
                    BarRow("Resolved", all.count { it.status == Status.RESOLVED }, total)
                    BarRow("Closed", all.count { it.status == Status.CLOSED }, total)
                }
            }
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("By category", fontWeight = FontWeight.Bold)
                    CATEGORIES.forEach { cat -> BarRow(cat, all.count { it.category == cat }, total) }
                }
            }
        }
    }
}

@Composable
private fun BarRow(label: String, count: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 14.sp)
            Text("$count", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        LinearProgressIndicator(
            progress = { count / total.toFloat() }, modifier = Modifier.fillMaxWidth(),
            color = Indigo, trackColor = Color(0xFFE5E3F5)
        )
    }
}

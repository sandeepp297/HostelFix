package com.hostelfix.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(vm: AppViewModel) {
    // The "Staff" tab uses the role value "admin", so your existing accounts and rules keep working.
    var role by remember { mutableStateOf("student") }
    var reg by remember { mutableStateOf("") }
    var pwd by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { vm.clearMessage() }

    Column(
        Modifier.fillMaxSize().background(Color(0xFFF4F3FB))
            .verticalScroll(rememberScrollState()).navigationBarsPadding().imePadding()
    ) {
        Box(Modifier.fillMaxWidth().height(290.dp).background(Indigo), contentAlignment = Alignment.Center) {
            Column(Modifier.statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(72.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    Text("LPU", color = Orange, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text("Hostel Management", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Stay Better, Live Better", color = Color(0xFFD9D4FF))
            }
        }
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = (-40).dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEFEDFA)).padding(4.dp)
                ) {
                    listOf("student" to "Student", "admin" to "Staff").forEach { (k, l) ->
                        val sel = role == k
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                                .background(if (sel) Indigo else Color.Transparent)
                                .clickable { role = k }.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(l, color = if (sel) Color.White else Color(0xFF3A3F55), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                OutlinedTextField(
                    reg, { reg = it }, Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    label = { Text(if (role == "student") "Registration Number" else "Employee ID") }
                )
                OutlinedTextField(
                    pwd, { pwd = it }, Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Lock, null) },
                    label = { Text("Password") },
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { show = !show }) {
                            Icon(
                                if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (show) "Hide password" else "Show password"
                            )
                        }
                    }
                )
                vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                Button(
                    onClick = { vm.login(reg, pwd, role) },
                    enabled = !vm.busy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (vm.busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "Use the ID and password given by the university",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Text(
            "LPU", color = Orange, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().offset(y = (-24).dp)
        )
    }
}

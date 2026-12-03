package com.hostelfix.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostelfix.app.data.CATEGORIES
import com.hostelfix.app.data.ChatMsg
import com.hostelfix.app.data.PRIORITIES

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewComplaintScreen(vm: AppViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var input by remember { mutableStateOf("") }
    val d = vm.draft
    val listState = rememberLazyListState()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) uriToBase64(ctx, uri)?.let { vm.updateDraft(vm.draft.copy(image = it)) }
    }
    val preview = remember(d.image) { base64ToBitmap(d.image) }
    LaunchedEffect(vm.chat.size, vm.aiBusy) {
        listState.animateScrollToItem(maxOf(0, vm.chat.size - 1 + if (vm.aiBusy) 1 else 0))
    }
    LaunchedEffect(Unit) { vm.clearMessage() }

    Column(Modifier.fillMaxSize().imePadding()) {
        AppTopBar("Raise Complaint", onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Indigo)
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tell our AI what is wrong", fontWeight = FontWeight.Bold)
                    LazyColumn(
                        state = listState, modifier = Modifier.fillMaxWidth().height(190.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(vm.chat) { m -> Bubble(m) }
                        if (vm.aiBusy) item { Text("AI is typing...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(input, { input = it }, Modifier.weight(1f), placeholder = { Text("Describe your problem...") })
                        IconButton(onClick = { vm.sendChat(input); input = "" }, enabled = !vm.aiBusy) {
                            Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Indigo)
                        }
                    }
                }
            }

            Text("Complaint form (you can edit anything)", fontWeight = FontWeight.Bold)
            OutlinedTextField(d.subject, { vm.updateDraft(d.copy(subject = it)) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Subject *") })
            Text("Complaint Category *", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.forEach { c ->
                    FilterChip(selected = d.category == c, onClick = { vm.updateDraft(d.copy(category = c)) }, label = { Text(c) })
                }
            }
            Text("Priority", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PRIORITIES.forEach { p ->
                    FilterChip(selected = d.priority == p, onClick = { vm.updateDraft(d.copy(priority = p)) }, label = { Text(p) })
                }
            }
            OutlinedTextField(d.description, { vm.updateDraft(d.copy(description = it)) }, Modifier.fillMaxWidth(), minLines = 3, label = { Text("Description *") })
            OutlinedTextField(
                d.contact, { vm.updateDraft(d.copy(contact = it)) }, Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Contact number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Text("Upload Image (Optional)", fontWeight = FontWeight.SemiBold)
            Box(
                Modifier.fillMaxWidth().height(130.dp).clip12().border(1.dp, Color(0xFFB9B5DD), RoundedCornerShape(12.dp))
                    .clickable { picker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (preview != null) Image(preview, "Selected image", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color(0xFF6B6F8A))
                    Text("Tap to upload", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("(small image, saved with the complaint)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (preview != null) TextButton(onClick = { vm.updateDraft(d.copy(image = "")) }) { Text("Remove image") }

            vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { vm.submit(onBack) }, enabled = !vm.busy,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (vm.busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                else Text("Submit Complaint", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun Modifier.clip12() = this.then(Modifier.clip(RoundedCornerShape(12.dp)))

@Composable
private fun Bubble(m: ChatMsg) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.fromUser) Arrangement.End else Arrangement.Start) {
        Text(
            m.text, fontSize = 14.sp,
            color = if (m.fromUser) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.widthIn(max = 260.dp)
                .background(if (m.fromUser) Indigo else Color(0xFFF0EEFA), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

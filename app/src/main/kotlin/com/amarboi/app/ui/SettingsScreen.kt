package com.amarboi.app.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amarboi.app.data.ReminderScheduler

@Composable
fun SettingsScreen(vm: AmarBoiViewModel) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    val folders by vm.folders.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showAddCategory by remember { mutableStateOf(false) }
    var categoryName by remember { mutableStateOf("") }
    var renameCatId by remember { mutableStateOf<Long?>(null) }
    var renameCatName by remember { mutableStateOf("") }
    var deleteCatId by remember { mutableStateOf<Long?>(null) }
    var showAddFolder by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var renameFolderId by remember { mutableStateOf<Long?>(null) }
    var renameFolderName by remember { mutableStateOf("") }
    var deleteFolderId by remember { mutableStateOf<Long?>(null) }

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri) { ok -> toast(if (ok) "ব্যাকআপ সংরক্ষিত হয়েছে" else "ব্যাকআপ ব্যর্থ হয়েছে") }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importBackup(uri) { ok -> toast(if (ok) "ব্যাকআপ থেকে পুনরুদ্ধার হয়েছে" else "ব্যাকআপ ফাইলটি সঠিক নয়") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text("সেটিংস", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        // চেহারা
        SectionTitle("চেহারা")
        SettingRow("অ্যাপের থিম") {
            Row {
                listOf("system" to "সিস্টেম", "light" to "হালকা", "dark" to "অন্ধকার").forEach { (v, label) ->
                    SegButton(label, vm.darkMode == v) { vm.updateDarkMode(v) }
                }
            }
        }
        SettingRow("রিডারের ডিফল্ট থিম") {
            Row {
                listOf("white" to "সাদা", "sepia" to "সেপিয়া", "night" to "রাত").forEach { (v, label) ->
                    SegButton(label, vm.readerTheme == v) { vm.updateReaderTheme(v) }
                }
            }
        }
        SettingRow("পাতা উল্টানোর শব্দ", "পাতা বদলালে হালকা শব্দ হবে") {
            Switch(checked = vm.soundEnabled, onCheckedChange = { vm.setSound(it) })
        }

        // স্মার্ট রিমাইন্ডার
        SectionTitle("স্মার্ট রিমাইন্ডার")
        SettingRow("প্রতিদিন মনে করিয়ে দিন") {
            Switch(
                checked = vm.reminderEnabled,
                onCheckedChange = { vm.setReminder(it, vm.reminderHour, vm.reminderMinute) }
            )
        }
        if (vm.reminderEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("সময়: ", style = MaterialTheme.typography.bodyLarge)
                StepButton("-") {
                    val h = (vm.reminderHour - 1 + 24) % 24
                    vm.setReminder(true, h, vm.reminderMinute)
                }
                Text(
                    bn(vm.reminderHour) + ":" + bn(vm.reminderMinute).padStart(2, '০'),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                StepButton("+") {
                    val h = (vm.reminderHour + 1) % 24
                    vm.setReminder(true, h, vm.reminderMinute)
                }
                Spacer(modifier = Modifier.width(16.dp))
                StepButton("−১৫ মি") {
                    val total = (vm.reminderHour * 60 + vm.reminderMinute - 15 + 1440) % 1440
                    vm.setReminder(true, total / 60, total % 60)
                }
                StepButton("+১৫ মি") {
                    val total = (vm.reminderHour * 60 + vm.reminderMinute + 15) % 1440
                    vm.setReminder(true, total / 60, total % 60)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = { ReminderScheduler.testNow(context) }) {
                Text("পরীক্ষামূলক নোটিফিকেশন দেখুন")
            }
        }

        // ব্যাকআপ
        SectionTitle("ব্যাকআপ")
        Text(
            "লাইব্রেরির তথ্য (বইয়ের তালিকা, ফোল্ডার, ক্যাটাগরি, বুকমার্ক, নোট, পড়ার হিসাব) একটি ফাইলে সংরক্ষণ করা যায়। PDF ফাইলগুলো অ্যাপের ভেতরেই থাকে।",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Button(onClick = { exportLauncher.launch("amarboi-backup.json") }) { Text("ব্যাকআপ নিন") }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json")) }) { Text("পুনরুদ্ধার করুন") }
        }

        // ক্যাটাগরি
        SectionTitle("ক্যাটাগরি")
        categories.forEach { c ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(c.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                IconButton(onClick = { renameCatId = c.id; renameCatName = c.name }) {
                    Icon(Icons.Filled.Edit, contentDescription = "নাম পরিবর্তন")
                }
                IconButton(onClick = { deleteCatId = c.id }) {
                    Icon(Icons.Filled.Delete, contentDescription = "মুছুন")
                }
            }
        }
        OutlinedButton(onClick = { showAddCategory = true }) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("নতুন ক্যাটাগরি")
        }

        // ফোল্ডার
        SectionTitle("ফোল্ডার")
        if (folders.isEmpty()) {
            Text("এখনো কোনো ফোল্ডার নেই।", style = MaterialTheme.typography.bodyMedium)
        }
        folders.forEach { f ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(f.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                IconButton(onClick = { renameFolderId = f.id; renameFolderName = f.name }) {
                    Icon(Icons.Filled.Edit, contentDescription = "নাম পরিবর্তন")
                }
                IconButton(onClick = { deleteFolderId = f.id }) {
                    Icon(Icons.Filled.Delete, contentDescription = "মুছুন")
                }
            }
        }
        OutlinedButton(onClick = { showAddFolder = true }) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("নতুন ফোল্ডার")
        }

        // হোম উইজেট
        SectionTitle("হোম স্ক্রিন উইজেট")
        Text(
            "হোম স্ক্রিনে চাপ দিয়ে ধরে রাখুন → “উইজেট” → “আমার বই” বেছে নিন। উইজেটে শেষ পড়া বই ও আজকের অগ্রগতি দেখা যাবে।",
            style = MaterialTheme.typography.bodyMedium
        )

        // সম্পর্কে
        SectionTitle("অ্যাপ সম্পর্কে")
        Text("আমার বই — বাংলা PDF বই পড়ার অ্যাপ", style = MaterialTheme.typography.bodyMedium)
        Text("সংস্করণ ১.০.০", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showAddCategory) {
        AlertDialog(
            onDismissRequest = { showAddCategory = false },
            title = { Text("নতুন ক্যাটাগরি") },
            text = {
                OutlinedTextField(value = categoryName, onValueChange = { categoryName = it }, placeholder = { Text("ক্যাটাগরির নাম") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (categoryName.isNotBlank()) vm.createCategory(categoryName.trim())
                    categoryName = ""
                    showAddCategory = false
                }) { Text("যোগ করুন") }
            },
            dismissButton = { TextButton(onClick = { showAddCategory = false }) { Text("বাতিল") } }
        )
    }
    if (showAddFolder) {
        AlertDialog(
            onDismissRequest = { showAddFolder = false },
            title = { Text("নতুন ফোল্ডার") },
            text = {
                OutlinedTextField(value = folderName, onValueChange = { folderName = it }, placeholder = { Text("ফোল্ডারের নাম") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (folderName.isNotBlank()) vm.createFolder(folderName.trim())
                    folderName = ""
                    showAddFolder = false
                }) { Text("বানাও") }
            },
            dismissButton = { TextButton(onClick = { showAddFolder = false }) { Text("বাতিল") } }
        )
    }
    val rcId = renameCatId
    if (rcId != null) {
        AlertDialog(
            onDismissRequest = { renameCatId = null },
            title = { Text("নাম পরিবর্তন") },
            text = {
                OutlinedTextField(value = renameCatName, onValueChange = { renameCatName = it }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameCatName.isNotBlank()) vm.renameCategory(rcId, renameCatName.trim())
                    renameCatId = null
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { renameCatId = null }) { Text("বাতিল") } }
        )
    }
    val dcId = deleteCatId
    if (dcId != null) {
        AlertDialog(
            onDismissRequest = { deleteCatId = null },
            title = { Text("ক্যাটাগরি মুছে ফেলবেন?") },
            text = { Text("এই ক্যাটাগরির বইগুলো “অন্যান্য”-তে থাকবে না — বইয়ের ক্যাটাগরি আগের মতোই থাকবে, শুধু তালিকা থেকে নামটি যাবে।") },
            confirmButton = {
                TextButton(onClick = { vm.deleteCategory(dcId); deleteCatId = null }) { Text("মুছুন") }
            },
            dismissButton = { TextButton(onClick = { deleteCatId = null }) { Text("বাতিল") } }
        )
    }
    val rfId = renameFolderId
    if (rfId != null) {
        AlertDialog(
            onDismissRequest = { renameFolderId = null },
            title = { Text("নাম পরিবর্তন") },
            text = {
                OutlinedTextField(value = renameFolderName, onValueChange = { renameFolderName = it }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameFolderName.isNotBlank()) vm.renameFolder(rfId, renameFolderName.trim())
                    renameFolderId = null
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { renameFolderId = null }) { Text("বাতিল") } }
        )
    }
    val dfId = deleteFolderId
    if (dfId != null) {
        AlertDialog(
            onDismissRequest = { deleteFolderId = null },
            title = { Text("ফোল্ডার মুছে ফেলবেন?") },
            text = { Text("ফোল্ডারের ভেতরের বইগুলো “সব বই”-তে চলে যাবে, মুছবে না।") },
            confirmButton = {
                TextButton(onClick = { vm.deleteFolder(dfId); deleteFolderId = null }) { Text("মুছুন") }
            },
            dismissButton = { TextButton(onClick = { deleteFolderId = null }) { Text("বাতিল") } }
        )
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        content()
    }
}

@Composable
private fun SegButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) Green else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

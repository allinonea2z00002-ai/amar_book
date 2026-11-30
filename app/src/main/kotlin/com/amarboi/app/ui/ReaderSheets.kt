package com.amarboi.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amarboi.app.data.BookmarkEntity
import com.amarboi.app.data.HighlightEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    theme: String,
    onThemeChange: (String) -> Unit,
    zoom: Float,
    onZoomChange: (Float) -> Unit,
    onZoomFinished: () -> Unit,
    autoScrollSec: Int,
    onAutoScrollChange: (Int) -> Unit,
    focusMinutes: Int,
    onFocusChange: (Int) -> Unit,
    soundEnabled: Boolean,
    onSoundChange: (Boolean) -> Unit,
    onShowBookmarks: () -> Unit,
    onShowHighlights: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text("পড়ার সেটিংস", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            Text("থিম", style = MaterialTheme.typography.labelLarge)
            Row {
                listOf("white" to "সাদা", "sepia" to "সেপিয়া", "night" to "রাত").forEach { (v, label) ->
                    SegButton(label, theme == v) { onThemeChange(v) }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text("পাতার আকার: " + bn((zoom * 100).toInt()) + "%", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = zoom,
                onValueChange = onZoomChange,
                onValueChangeFinished = onZoomFinished,
                valueRange = 0.75f..1.5f
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text("অটো-স্ক্রল", style = MaterialTheme.typography.labelLarge)
            Row {
                listOf(0 to "বন্ধ", 15 to "১৫ সেকেন্ড", 30 to "৩০ সেকেন্ড").forEach { (v, label) ->
                    SegButton(label, autoScrollSec == v) { onAutoScrollChange(v) }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text("ফোকাস টাইমার", style = MaterialTheme.typography.labelLarge)
            Row {
                listOf(0 to "বন্ধ", 15 to "১৫ মিনিট", 25 to "২৫ মিনিট", 45 to "৪৫ মিনিট").forEach { (v, label) ->
                    SegButton(label, focusMinutes == v) { onFocusChange(v) }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("পাতা উল্টানোর শব্দ", modifier = Modifier.weight(1f))
                Switch(checked = soundEnabled, onCheckedChange = onSoundChange)
            }
            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = onShowBookmarks, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Bookmark, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("বুকমার্ক দেখুন")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onShowHighlights, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Highlight, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("হাইলাইট দেখুন")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
                Text("অগ্রগতি শেয়ার করুন")
            }
        }
    }
}

@Composable
private fun SegButton(label: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.Surface(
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
fun NoteSheet(
    page: Int,
    initialText: String,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initialText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("পৃষ্ঠা " + bn(page + 1) + "-এর নোট") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("এই পৃষ্ঠা সম্পর্কে লিখুন...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }) { Text("সংরক্ষণ") }
        },
        dismissButton = {
            Row {
                if (initialText.isNotEmpty()) {
                    TextButton(onClick = onDelete) { Text("মুছুন") }
                }
                TextButton(onClick = onDismiss) { Text("বাতিল") }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksSheet(
    bookmarks: List<BookmarkEntity>,
    onJump: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text("বুকমার্ক", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            if (bookmarks.isEmpty()) {
                Text("এখনো কোনো বুকমার্ক নেই — পৃষ্ঠায় বুকমার্ক চিহ্ন চাপ দিন।")
            } else {
                bookmarks.forEach { bm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onJump(bm.page) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = Amber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("পৃষ্ঠা " + bn(bm.page + 1), modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(bm.page) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "মুছুন")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightsSheet(
    highlights: List<HighlightEntity>,
    onJump: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text("হাইলাইট", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            if (highlights.isEmpty()) {
                Text("এখনো কোনো হাইলাইট নেই — পৃষ্ঠায় হাইলাইট চিহ্ন চাপ দিন।")
            } else {
                highlights.forEach { hl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onJump(hl.page) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Highlight, contentDescription = null, tint = Amber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("পৃষ্ঠা " + bn(hl.page + 1), modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(hl.page) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "মুছুন")
                        }
                    }
                }
            }
        }
    }
}

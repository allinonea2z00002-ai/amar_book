package com.amarboi.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Note
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amarboi.app.data.BookEntity
import com.amarboi.app.data.PageSound
import com.amarboi.app.data.PdfDoc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ReaderScreen(
    vm: AmarBoiViewModel,
    book: BookEntity,
    startPage: Int,
    onClose: () -> Unit
) {
    var file by remember { mutableStateOf<File?>(null) }
    var loadError by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(startPage.coerceIn(0, (book.totalPages - 1).coerceAtLeast(0))) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var rendering by remember { mutableStateOf(false) }
    var zoom by remember { mutableStateOf(1f) }
    var renderZoom by remember { mutableStateOf(1f) }
    var theme by remember { mutableStateOf(vm.readerTheme) }
    var autoScrollSec by remember { mutableStateOf(0) }
    var focusLeft by remember { mutableStateOf(0) }
    var focusTotalMin by remember { mutableStateOf(0) }
    var showBreak by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showNote by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showHighlights by remember { mutableStateOf(false) }
    var pagesTurned by remember { mutableStateOf(0) }

    val bookmarks by vm.bookmarksFlow(book.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val notes by vm.notesFlow(book.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val highlights by vm.highlightsFlow(book.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current
    val isBookmarked = bookmarks.any { it.page == page }
    val isHighlighted = highlights.any { it.page == page }
    val noteForPage = notes.firstOrNull { it.page == page }?.text ?: ""

    val pageState = rememberUpdatedState(page)

    fun goTo(p: Int) {
        val np = p.coerceIn(0, book.totalPages - 1)
        if (np != page) {
            pagesTurned++
            PageSound.play(vm.soundEnabled)
            page = np
        }
    }

    // PDF ফাইল খোলা (নমুনা বই হলে প্রথমবার তৈরি হয়)
    LaunchedEffect(book.id) {
        val f = withContext(Dispatchers.IO) { vm.bookFile(book) }
        if (f == null) loadError = true else file = f
    }

    // পৃষ্ঠা রেন্ডার
    LaunchedEffect(file, page, renderZoom) {
        val f = file ?: return@LaunchedEffect
        rendering = true
        val bmp = withContext(Dispatchers.IO) {
            try {
                PdfDoc(f).use { doc -> doc.render(page, 1080, renderZoom) }
            } catch (_: Exception) {
                null
            }
        }
        bitmap?.recycle()
        bitmap = bmp
        rendering = false
    }

    // পৃষ্ঠা সংরক্ষণ
    LaunchedEffect(page) { vm.setPage(book.id, page) }

    // পড়ার মিনিট গোনা (প্রতি ৬০ সেকেন্ডে ১ মিনিট)
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            vm.bankReading(1, 0)
        }
    }

    // অটো-স্ক্রল
    LaunchedEffect(autoScrollSec) {
        if (autoScrollSec <= 0) return@LaunchedEffect
        while (true) {
            delay(autoScrollSec * 1000L)
            val cur = pageState.value
            if (cur < book.totalPages - 1) goTo(cur + 1) else break
        }
    }

    // ফোকাস টাইমার
    LaunchedEffect(focusLeft) {
        if (focusLeft <= 0) return@LaunchedEffect
        delay(1000)
        focusLeft--
        if (focusLeft == 0) {
            showBreak = true
            autoScrollSec = 0
        }
    }

    // বন্ধ করার সময় পড়া পৃষ্ঠা জমা
    DisposableEffect(Unit) {
        onDispose { if (pagesTurned > 0) vm.bankReading(0, pagesTurned) }
    }

    val bgColor = when (theme) {
        "sepia" -> Color(0xFFF6EAD1)
        "night" -> Color(0xFF161616)
        else -> Color(0xFFFFFDF8)
    }
    val overlayColor = when (theme) {
        "sepia" -> Color(0xFFD9B36C).copy(alpha = 0.10f)
        "night" -> Color.Black.copy(alpha = 0.30f)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // উপরের বার
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "ফিরে যান", tint = if (theme == "night") Color.White else Color.Black)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        book.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (theme == "night") Color.White else Color.Black
                    )
                    Text(
                        book.author,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (theme == "night") Color(0xFFBBBBBB) else InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = {
                    vm.toggleBookmark(book.id, page) {}
                }) {
                    Icon(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "বুকমার্ক",
                        tint = if (isBookmarked) Amber else if (theme == "night") Color.White else Color.Black
                    )
                }
                IconButton(onClick = { showNote = true }) {
                    Icon(Icons.Filled.Note, contentDescription = "নোট", tint = if (noteForPage.isNotEmpty()) Green else if (theme == "night") Color.White else Color.Black)
                }
                IconButton(onClick = {
                    vm.toggleHighlight(book.id, page) {}
                }) {
                    Icon(
                        Icons.Filled.Highlight,
                        contentDescription = "হাইলাইট",
                        tint = if (isHighlighted) Amber else if (theme == "night") Color.White else Color.Black
                    )
                }
                IconButton(onClick = { showSettings = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "সেটিংস", tint = if (theme == "night") Color.White else Color.Black)
                }
            }

            if (focusLeft > 0) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "ফোকাস: " + bn(focusLeft / 60) + ":" + bn(focusLeft % 60).padStart(2, '০'),
                        style = MaterialTheme.typography.labelLarge,
                        color = GreenDeep,
                        modifier = Modifier
                            .background(GreenSoft, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            // পৃষ্ঠা
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { offset ->
                                val third = size.width / 3
                                when {
                                    offset.x < third -> goTo(page - 1)
                                    offset.x > 2 * third -> goTo(page + 1)
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        var total = 0f
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (total < -100) goTo(page + 1)
                                else if (total > 100) goTo(page - 1)
                                total = 0f
                            },
                            onHorizontalDrag = { _, dragAmount -> total += dragAmount }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                when {
                    loadError -> Text(
                        "এই বইটি খোলা যায়নি",
                        color = if (theme == "night") Color.White else Color.Black
                    )
                    rendering || bitmap == null -> CircularProgressIndicator(color = Green)
                    else -> {
                        val bmp = bitmap!!
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "পৃষ্ঠা " + bn(page + 1),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (overlayColor != Color.Transparent) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(overlayColor)
                            )
                        }
                    }
                }
            }

            // নিচের বার
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { goTo(page - 1) }, enabled = page > 0) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "আগের পৃষ্ঠা")
                }
                Slider(
                    value = page.toFloat(),
                    onValueChange = { page = it.toInt() },
                    valueRange = 0f..(book.totalPages - 1).coerceAtLeast(0).toFloat(),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { goTo(page + 1) }, enabled = page < book.totalPages - 1) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "পরের পৃষ্ঠা")
                }
            }
            Text(
                "পৃষ্ঠা " + bn(page + 1) + " / " + bn(book.totalPages),
                style = MaterialTheme.typography.bodySmall,
                color = if (theme == "night") Color(0xFFBBBBBB) else InkSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    if (showSettings) {
        ReaderSettingsSheet(
            theme = theme,
            onThemeChange = { theme = it; vm.updateReaderTheme(it) },
            zoom = zoom,
            onZoomChange = { zoom = it },
            onZoomFinished = { renderZoom = zoom },
            autoScrollSec = autoScrollSec,
            onAutoScrollChange = { autoScrollSec = it },
            focusMinutes = focusTotalMin,
            onFocusChange = { mins ->
                focusTotalMin = mins
                focusLeft = mins * 60
            },
            soundEnabled = vm.soundEnabled,
            onSoundChange = { vm.setSound(it) },
            onShowBookmarks = { showSettings = false; showBookmarks = true },
            onShowHighlights = { showSettings = false; showHighlights = true },
            onShare = {
                showSettings = false
                val text = "আমি “আমার বই” অ্যাপে “" + book.title + "” পড়ছি — পৃষ্ঠা " +
                    bn(page + 1) + " / " + bn(book.totalPages) + "।"
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_TEXT, text)
                }
                context.startActivity(
                    android.content.Intent.createChooser(intent, "শেয়ার করুন")
                )
            },
            onDismiss = { showSettings = false }
        )
    }

    if (showNote) {
        NoteSheet(
            page = page,
            initialText = noteForPage,
            onSave = { text ->
                vm.saveNote(book.id, page, text)
                showNote = false
            },
            onDelete = {
                vm.saveNote(book.id, page, "")
                showNote = false
            },
            onDismiss = { showNote = false }
        )
    }

    if (showBookmarks) {
        BookmarksSheet(
            bookmarks = bookmarks,
            onJump = { p -> showBookmarks = false; goTo(p) },
            onDelete = { p -> vm.toggleBookmark(book.id, p) {} },
            onDismiss = { showBookmarks = false }
        )
    }

    if (showHighlights) {
        HighlightsSheet(
            highlights = highlights,
            onJump = { p -> showHighlights = false; goTo(p) },
            onDelete = { p -> vm.toggleHighlight(book.id, p) {} },
            onDismiss = { showHighlights = false }
        )
    }

    if (showBreak) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showBreak = false },
            title = { Text("সময় শেষ! একটু বিরতি নাও") },
            text = { Text("ফোকাস টাইম শেষ হয়েছে। চোখকে একটু বিশ্রাম দিন, পানি খান — তারপর আবার মন দিয়ে পড়ুন।") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showBreak = false }) { Text("ঠিক আছে") }
            }
        )
    }
}

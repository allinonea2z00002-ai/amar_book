package com.amarboi.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amarboi.app.data.BookEntity
import com.amarboi.app.data.PdfTools

@Composable
fun LibraryScreen(vm: AmarBoiViewModel, onOpenBook: (BookEntity, Int) -> Unit) {
    val books by vm.books.collectAsStateWithLifecycle()
    val folders by vm.folders.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()

    var showAddFolder by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var showAddCategory by remember { mutableStateOf(false) }
    var categoryName by remember { mutableStateOf("") }
    var menuBook by remember { mutableStateOf<BookEntity?>(null) }
    var renameBook by remember { mutableStateOf<BookEntity?>(null) }
    var renameTitle by remember { mutableStateOf("") }
    var renameAuthor by remember { mutableStateOf("") }
    var deleteBook by remember { mutableStateOf<BookEntity?>(null) }
    var moveBook by remember { mutableStateOf<BookEntity?>(null) }
    var catBook by remember { mutableStateOf<BookEntity?>(null) }
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var pendingName by remember { mutableStateOf("") }
    var showAddBook by remember { mutableStateOf(false) }
    var addTitle by remember { mutableStateOf("") }
    var addAuthor by remember { mutableStateOf("") }
    var addCategory by remember { mutableStateOf("অন্যান্য") }
    var addFolder by remember { mutableStateOf(0L) }
    var toast by remember { mutableStateOf<String?>(null) }

    val pickPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pendingUri = uri
            pendingName = uri.lastPathSegment ?: ""
            addTitle = PdfTools.titleFromName(pendingName)
            addAuthor = ""
            addCategory = "অন্যান্য"
            addFolder = vm.selectedFolderId
            showAddBook = true
        }
    }

    val filtered = books.filter { b ->
        (vm.selectedFolderId == 0L || b.folderId == vm.selectedFolderId) &&
            (vm.selectedCategory == "সব" || b.category == vm.selectedCategory) &&
            (vm.query.isBlank() ||
                b.title.contains(vm.query, ignoreCase = true) ||
                b.author.contains(vm.query, ignoreCase = true))
    }
    val resumeBook = books.filter { it.currentPage > 0 }.maxByOrNull { it.lastReadAt }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text("আমার বই", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(10.dp))

        // খোঁজ
        OutlinedTextField(
            value = vm.query,
            onValueChange = { vm.query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("বই খুঁজুন...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (vm.query.isNotEmpty()) {
                    IconButton(onClick = { vm.query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "মুছুন")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // যেখানে থেমেছিলেন
        val resume = resumeBook
        if (resume != null && vm.query.isBlank()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBook(resume, resume.currentPage) },
                colors = CardDefaults.cardColors(containerColor = GreenSoft)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("শেষ পড়া বই", style = MaterialTheme.typography.labelMedium, color = GreenDeep)
                        Text(resume.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            "পৃষ্ঠা " + bn(resume.currentPage + 1) + " / " + bn(resume.totalPages),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        "পড়া চালিয়ে যান",
                        color = GreenDeep,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // ফোল্ডার
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FolderChip(
                label = "সব বই (" + bn(books.size) + ")",
                selected = vm.selectedFolderId == 0L,
                onClick = { vm.selectedFolderId = 0L }
            )
            folders.forEach { f ->
                val count = books.count { it.folderId == f.id }
                FolderChip(
                    label = f.name + " (" + bn(count) + ")",
                    selected = vm.selectedFolderId == f.id,
                    onClick = { vm.selectedFolderId = f.id }
                )
            }
            Surface(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { showAddFolder = true },
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Icon(Icons.Filled.CreateNewFolder, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ফোল্ডার বানাও")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // ক্যাটাগরি
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CatChip("সব", vm.selectedCategory == "সব") { vm.selectedCategory = "সব" }
            categories.forEach { c ->
                CatChip(
                    c.name,
                    vm.selectedCategory == c.name,
                    colorHex = c.color
                ) { vm.selectedCategory = c.name }
            }
            Surface(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { showAddCategory = true },
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text("+ ক্যাটাগরি", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("আমার লাইব্রেরি", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { pickPdf.launch(arrayOf("application/pdf")) }) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("PDF যোগ করো")
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        if (filtered.isEmpty()) {
            EmptyView(
                if (books.isEmpty()) "এখনো কোনো বই নেই — “PDF যোগ করো” চাপ দিয়ে আপনার প্রথম বই যোগ করুন।"
                else "কোনো বই পাওয়া যায়নি"
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { book ->
                    BookCard(
                        book = book,
                        onClick = { onOpenBook(book, book.currentPage) },
                        onLongClick = { menuBook = book }
                    )
                }
            }
        }
    }

    if (toast != null) {
        AlertDialog(
            onDismissRequest = { toast = null },
            confirmButton = { TextButton(onClick = { toast = null }) { Text("ঠিক আছে") } },
            text = { Text(toast ?: "") }
        )
    }

    if (showAddFolder) {
        AlertDialog(
            onDismissRequest = { showAddFolder = false },
            title = { Text("নতুন ফোল্ডার") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    placeholder = { Text("ফোল্ডারের নাম") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (folderName.isNotBlank()) {
                        vm.createFolder(folderName.trim())
                        folderName = ""
                        showAddFolder = false
                    }
                }) { Text("বানাও") }
            },
            dismissButton = { TextButton(onClick = { showAddFolder = false }) { Text("বাতিল") } }
        )
    }

    if (showAddCategory) {
        AlertDialog(
            onDismissRequest = { showAddCategory = false },
            title = { Text("নতুন ক্যাটাগরি") },
            text = {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    placeholder = { Text("ক্যাটাগরির নাম") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (categoryName.isNotBlank()) {
                        vm.createCategory(categoryName.trim())
                        categoryName = ""
                        showAddCategory = false
                    }
                }) { Text("যোগ করুন") }
            },
            dismissButton = { TextButton(onClick = { showAddCategory = false }) { Text("বাতিল") } }
        )
    }

    if (showAddBook && pendingUri != null) {
        val uri = pendingUri!!
        AlertDialog(
            onDismissRequest = { showAddBook = false },
            title = { Text("নতুন PDF বই যোগ করুন") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = addTitle,
                        onValueChange = { addTitle = it },
                        label = { Text("বইয়ের নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = addAuthor,
                        onValueChange = { addAuthor = it },
                        label = { Text("লেখক (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("ক্যাটাগরি", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        categories.forEach { c ->
                            CatChip(c.name, addCategory == c.name, colorHex = c.color) {
                                addCategory = c.name
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ফোল্ডার", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        FolderChip("সব বই", addFolder == 0L) { addFolder = 0L }
                        folders.forEach { f ->
                            FolderChip(f.name, addFolder == f.id) { addFolder = f.id }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAddBook = false
                    vm.addBook(uri, addFolder, addCategory) { added ->
                        toast = if (added != null) "বই যোগ হয়েছে: " + added.title
                        else "এই ফাইলটি PDF নয় — অন্য ফাইল বেছে নিন"
                    }
                }) { Text("যোগ করুন") }
            },
            dismissButton = { TextButton(onClick = { showAddBook = false }) { Text("বাতিল") } }
        )
    }

    val mb = menuBook
    if (mb != null) {
        AlertDialog(
            onDismissRequest = { menuBook = null },
            title = { Text(mb.title) },
            text = {
                Column {
                    MenuRow("নাম পরিবর্তন") { renameTitle = mb.title; renameAuthor = mb.author; renameBook = mb; menuBook = null }
                    MenuRow("ফোল্ডার বদলান") { moveBook = mb; menuBook = null }
                    MenuRow("ক্যাটাগরি বদলান") { catBook = mb; menuBook = null }
                    MenuRow("বইটি মুছে ফেলুন") { deleteBook = mb; menuBook = null }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { menuBook = null }) { Text("বন্ধ করুন") } }
        )
    }

    val rb = renameBook
    if (rb != null) {
        AlertDialog(
            onDismissRequest = { renameBook = null },
            title = { Text("নাম পরিবর্তন") },
            text = {
                Column {
                    OutlinedTextField(value = renameTitle, onValueChange = { renameTitle = it }, label = { Text("বইয়ের নাম") }, singleLine = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = renameAuthor, onValueChange = { renameAuthor = it }, label = { Text("লেখক") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameTitle.isNotBlank()) vm.renameBook(rb.id, renameTitle.trim(), renameAuthor.trim())
                    renameBook = null
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { renameBook = null }) { Text("বাতিল") } }
        )
    }

    val mv = moveBook
    if (mv != null) {
        AlertDialog(
            onDismissRequest = { moveBook = null },
            title = { Text("ফোল্ডার বেছে নিন") },
            text = {
                Column {
                    FolderRow("সব বই", mv.folderId == 0L) { vm.moveBookToFolder(mv.id, 0L); moveBook = null }
                    folders.forEach { f ->
                        FolderRow(f.name, mv.folderId == f.id) {
                            vm.moveBookToFolder(mv.id, f.id); moveBook = null
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { moveBook = null }) { Text("বাতিল") } }
        )
    }

    val cb = catBook
    if (cb != null) {
        AlertDialog(
            onDismissRequest = { catBook = null },
            title = { Text("ক্যাটাগরি বেছে নিন") },
            text = {
                Column {
                    categories.forEach { c ->
                        FolderRow(c.name, cb.category == c.name) {
                            vm.setBookCategory(cb.id, c.name); catBook = null
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { catBook = null }) { Text("বাতিল") } }
        )
    }

    val db = deleteBook
    if (db != null) {
        AlertDialog(
            onDismissRequest = { deleteBook = null },
            title = { Text("বইটি মুছে ফেলবেন?") },
            text = { Text("“" + db.title + "” লাইব্রেরি থেকে মুছে যাবে।") },
            confirmButton = {
                TextButton(onClick = { vm.deleteBook(db); deleteBook = null }) { Text("মুছুন") }
            },
            dismissButton = { TextButton(onClick = { deleteBook = null }) { Text("বাতিল") } }
        )
    }
}

@Composable
private fun FolderChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .padding(end = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = if (selected) Green else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) androidx.compose.ui.graphics.Color.White
        else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Icon(Icons.Filled.Folder, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(label)
        }
    }
}

@Composable
private fun CatChip(name: String, selected: Boolean, colorHex: String? = null, onClick: () -> Unit) {
    val bg = if (selected) {
        try {
            androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(colorHex ?: "#177a5b"))
        } catch (_: Exception) {
            Green
        }
    } else MaterialTheme.colorScheme.surfaceVariant
    Surface(
        modifier = Modifier
            .padding(end = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = bg,
        contentColor = if (selected) androidx.compose.ui.graphics.Color.White
        else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(name, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

@Composable
private fun MenuRow(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
private fun FolderRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Folder, contentDescription = null, tint = Green)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, modifier = Modifier.weight(1f))
        if (selected) Text("✓", color = Green, fontWeight = FontWeight.Bold)
    }
}

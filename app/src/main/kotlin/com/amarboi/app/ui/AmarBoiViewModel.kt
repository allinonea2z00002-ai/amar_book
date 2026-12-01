package com.amarboi.app.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.amarboi.app.AmarBoiApp
import com.amarboi.app.data.AmarBoiRepository
import com.amarboi.app.data.BookEntity
import com.amarboi.app.data.CategoryEntity
import com.amarboi.app.data.DailyStatEntity
import com.amarboi.app.data.FolderEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AmarBoiViewModel(app: Application) : AndroidViewModel(app) {

    private val repo: AmarBoiRepository = (app as AmarBoiApp).repository

    val books: StateFlow<List<BookEntity>> =
        repo.books.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val folders: StateFlow<List<FolderEntity>> =
        repo.folders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val categories: StateFlow<List<CategoryEntity>> =
        repo.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val dailyStats: StateFlow<List<DailyStatEntity>> =
        repo.dailyStats.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // লাইব্রেরির ফিল্টার অবস্থা
    var selectedFolderId by mutableStateOf(0L) // 0 = সব বই
    var selectedCategory by mutableStateOf("সব")
    var query by mutableStateOf("")

    // সেটিংস (StateFlow আয়না — বদলালে UI আপডেট হয়)
    var goalMinutes by mutableStateOf(repo.goalMinutes)
    var readerTheme by mutableStateOf(repo.readerTheme)
    var soundEnabled by mutableStateOf(repo.soundEnabled)
    var darkMode by mutableStateOf(repo.darkMode)
    var reminderEnabled by mutableStateOf(repo.reminderEnabled)
    var reminderHour by mutableStateOf(repo.reminderHour)
    var reminderMinute by mutableStateOf(repo.reminderMinute)

    init {
        viewModelScope.launch { repo.seedIfNeeded() }
    }

    // ---------- বই ----------
    fun addBook(uri: Uri, folderId: Long, category: String, onDone: (BookEntity?) -> Unit) {
        viewModelScope.launch {
            onDone(repo.addBookFromUri(uri, folderId, category))
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch { repo.deleteBook(book) }
    }

    fun renameBook(id: Long, title: String, author: String) {
        viewModelScope.launch { repo.renameBook(id, title, author) }
    }

    fun moveBookToFolder(id: Long, folderId: Long) {
        viewModelScope.launch { repo.moveBookToFolder(id, folderId) }
    }

    fun setBookCategory(id: Long, category: String) {
        viewModelScope.launch { repo.setBookCategory(id, category) }
    }

    fun setPage(bookId: Long, page: Int) {
        viewModelScope.launch { repo.setPage(bookId, page) }
    }

    suspend fun bookFile(book: BookEntity) = repo.bookFile(book)

    // ---------- ফোল্ডার ----------
    fun createFolder(name: String) {
        viewModelScope.launch { repo.createFolder(name) }
    }

    fun renameFolder(id: Long, name: String) {
        viewModelScope.launch { repo.renameFolder(id, name) }
    }

    fun deleteFolder(id: Long) {
        viewModelScope.launch {
            if (selectedFolderId == id) selectedFolderId = 0
            repo.deleteFolder(id)
        }
    }

    // ---------- ক্যাটাগরি ----------
    fun createCategory(name: String) {
        viewModelScope.launch {
            val colors = listOf("#b3543f", "#177a5b", "#8a6d1f", "#7a4a21", "#3f6d8e", "#5f7161", "#96506e", "#4a5d8a")
            val color = colors[categories.value.size % colors.size]
            repo.createCategory(name, color)
        }
    }

    fun renameCategory(id: Long, name: String) {
        viewModelScope.launch { repo.renameCategory(id, name) }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch { repo.deleteCategory(id) }
    }

    // ---------- বুকমার্ক / নোট / হাইলাইট ----------
    fun toggleBookmark(bookId: Long, page: Int, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(repo.toggleBookmark(bookId, page)) }
    }

    fun saveNote(bookId: Long, page: Int, text: String) {
        viewModelScope.launch { repo.saveNote(bookId, page, text) }
    }

    fun toggleHighlight(bookId: Long, page: Int, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(repo.toggleHighlight(bookId, page)) }
    }

    fun bookmarksFlow(bookId: Long) = repo.bookmarksFlow(bookId)
    fun notesFlow(bookId: Long) = repo.notesFlow(bookId)
    fun highlightsFlow(bookId: Long) = repo.highlightsFlow(bookId)
    fun bookFlow(id: Long) = repo.bookFlow(id)

    // ---------- পড়ার পরিসংখ্যান ----------
    fun bankReading(minutes: Int, pages: Int) {
        viewModelScope.launch { repo.bankReading(minutes, pages) }
    }

    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun todayMinutes(): Int =
        dailyStats.value.firstOrNull { it.day == todayKey() }?.minutes ?: 0

    // ---------- সেটিংস ----------
    fun setGoal(minutes: Int) {
        goalMinutes = minutes
        repo.goalMinutes = minutes
    }

    fun updateReaderTheme(theme: String) {
        readerTheme = theme
        repo.readerTheme = theme
    }

    fun setSound(enabled: Boolean) {
        soundEnabled = enabled
        repo.soundEnabled = enabled
    }

    fun updateDarkMode(mode: String) {
        darkMode = mode
        repo.darkMode = mode
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        reminderEnabled = enabled
        reminderHour = hour
        reminderMinute = minute
        repo.reminderEnabled = enabled
        repo.reminderHour = hour
        repo.reminderMinute = minute
        com.amarboi.app.data.ReminderScheduler.schedule(
            getApplication(), enabled, hour, minute
        )
    }

    // ---------- ব্যাকআপ ----------
    fun exportBackup(uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(repo.exportBackup(uri)) }
    }

    fun importBackup(uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(repo.importBackup(uri)) }
    }
}

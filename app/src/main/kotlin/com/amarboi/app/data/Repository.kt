package com.amarboi.app.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** অ্যাপের সব ডেটা ও সেটিংস — Room + SharedPreferences। */
class AmarBoiRepository(private val context: Context) {

    val db: AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, "amarboi.db")
        .fallbackToDestructiveMigration()
        .build()

    private val prefs: SharedPreferences =
        context.getSharedPreferences("amarboi_prefs", Context.MODE_PRIVATE)

    // ---------- সেটিংস ----------
    var goalMinutes: Int
        get() = prefs.getInt("goal_minutes", 30)
        set(v) = prefs.edit().putInt("goal_minutes", v).apply()

    /** white / sepia / night — রিডারের ডিফল্ট থিম */
    var readerTheme: String
        get() = prefs.getString("reader_theme", "white") ?: "white"
        set(v) = prefs.edit().putString("reader_theme", v).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(v) = prefs.edit().putBoolean("sound_enabled", v).apply()

    /** system / light / dark */
    var darkMode: String
        get() = prefs.getString("dark_mode", "system") ?: "system"
        set(v) = prefs.edit().putString("dark_mode", v).apply()

    var reminderEnabled: Boolean
        get() = prefs.getBoolean("reminder_enabled", false)
        set(v) = prefs.edit().putBoolean("reminder_enabled", v).apply()

    var reminderHour: Int
        get() = prefs.getInt("reminder_hour", 19)
        set(v) = prefs.edit().putInt("reminder_hour", v).apply()

    var reminderMinute: Int
        get() = prefs.getInt("reminder_minute", 0)
        set(v) = prefs.edit().putInt("reminder_minute", v).apply()

    // ---------- ফ্লো ----------
    val books: Flow<List<BookEntity>> = db.bookDao().getAllBooks()
    val folders: Flow<List<FolderEntity>> = db.folderDao().getAllFolders()
    val categories: Flow<List<CategoryEntity>> = db.categoryDao().getAllCategories()
    val dailyStats: Flow<List<DailyStatEntity>> = db.dailyStatDao().getAll()

    fun bookFlow(id: Long): Flow<BookEntity?> = db.bookDao().getBook(id)
    fun bookmarksFlow(bookId: Long): Flow<List<BookmarkEntity>> = db.bookmarkDao().getForBook(bookId)
    fun notesFlow(bookId: Long): Flow<List<NoteEntity>> = db.noteDao().getForBook(bookId)
    fun highlightsFlow(bookId: Long): Flow<List<HighlightEntity>> = db.highlightDao().getForBook(bookId)

    // ---------- প্রথম চালু: নমুনা ডেটা ----------
    suspend fun seedIfNeeded() {
        if (db.categoryDao().count() == 0) {
            db.categoryDao().insertAll(
                DEFAULT_CATEGORIES.map { CategoryEntity(name = it.first, color = it.second) }
            )
        }
        if (db.bookDao().count() == 0) {
            db.bookDao().insertAll(
                SAMPLE_BOOKS.map {
                    BookEntity(
                        title = it.title, author = it.author, category = it.cat,
                        folderId = 0, fileName = "", totalPages = it.total,
                        currentPage = it.page.coerceIn(0, it.total - 1).coerceAtLeast(0),
                        lastReadAt = System.currentTimeMillis() - it.last * 60_000L,
                        isSample = true, sampleId = it.id
                    )
                }
            )
        }
    }

    // ---------- বই যোগ / মুছা ----------
    suspend fun addBookFromUri(uri: Uri, folderId: Long, category: String): BookEntity? {
        val copied = PdfTools.copyFromUri(context, uri) ?: return null
        val name = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
        }
        val title = if (!name.isNullOrBlank()) PdfTools.titleFromName(name) else "নতুন বই"
        val id = db.bookDao().insert(
            BookEntity(
                title = title, author = "", category = category,
                folderId = folderId, fileName = copied.first,
                totalPages = copied.second.coerceAtLeast(1)
            )
        )
        return db.bookDao().getBookOnce(id)
    }

    suspend fun deleteBook(book: BookEntity) {
        db.bookmarkDao().deleteForBook(book.id)
        db.noteDao().deleteForBook(book.id)
        db.highlightDao().deleteForBook(book.id)
        db.bookDao().delete(book.id)
        if (book.fileName.isNotEmpty()) {
            try { File(PdfTools.booksDir(context), book.fileName).delete() } catch (_: Exception) { }
        }
    }

    /** বইয়ের আসল PDF ফাইল — নমুনা বই হলে প্রথম খোলার সময় তৈরি হয়। */
    suspend fun bookFile(book: BookEntity): File? {
        if (book.isSample) {
            val sample = SAMPLE_BOOKS.firstOrNull { it.id == book.sampleId } ?: return null
            val file = SamplePdfGenerator.build(context, sample)
            if (book.fileName.isEmpty()) {
                db.bookDao().setFileName(book.id, file.name)
            }
            return file
        }
        if (book.fileName.isEmpty()) return null
        val f = File(PdfTools.booksDir(context), book.fileName)
        return if (f.exists()) f else null
    }

    suspend fun setPage(bookId: Long, page: Int) {
        db.bookDao().setPage(bookId, page, System.currentTimeMillis())
    }

    suspend fun renameBook(id: Long, title: String, author: String) =
        db.bookDao().rename(id, title, author)

    suspend fun moveBookToFolder(id: Long, folderId: Long) = db.bookDao().setFolder(id, folderId)
    suspend fun setBookCategory(id: Long, category: String) = db.bookDao().setCategory(id, category)

    // ---------- ফোল্ডার ----------
    suspend fun createFolder(name: String): Long =
        db.folderDao().insert(FolderEntity(name = name))

    suspend fun renameFolder(id: Long, name: String) = db.folderDao().rename(id, name)

    suspend fun deleteFolder(id: Long) {
        db.folderDao().clearBooksFolder(id)
        db.folderDao().delete(id)
    }

    // ---------- ক্যাটাগরি ----------
    suspend fun createCategory(name: String, color: String): Long =
        db.categoryDao().insert(CategoryEntity(name = name, color = color))

    suspend fun renameCategory(id: Long, name: String) = db.categoryDao().rename(id, name)

    suspend fun deleteCategory(id: Long) {
        db.categoryDao().delete(id)
    }

    // ---------- বুকমার্ক / নোট / হাইলাইট ----------
    suspend fun toggleBookmark(bookId: Long, page: Int): Boolean {
        val existing = db.bookmarkDao().find(bookId, page)
        return if (existing != null) {
            db.bookmarkDao().delete(bookId, page)
            false
        } else {
            db.bookmarkDao().insert(BookmarkEntity(bookId = bookId, page = page))
            true
        }
    }

    suspend fun saveNote(bookId: Long, page: Int, text: String) {
        if (text.isBlank()) {
            db.noteDao().delete(bookId, page)
        } else {
            db.noteDao().upsert(NoteEntity(bookId = bookId, page = page, text = text))
        }
    }

    suspend fun toggleHighlight(bookId: Long, page: Int, note: String = ""): Boolean {
        val existing = db.highlightDao().find(bookId, page)
        return if (existing != null) {
            db.highlightDao().delete(bookId, page)
            false
        } else {
            db.highlightDao().upsert(HighlightEntity(bookId = bookId, page = page, note = note))
            true
        }
    }

    // ---------- পড়ার পরিসংখ্যান ----------
    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun monthKey(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    suspend fun bankReading(minutes: Int, pages: Int) {
        if (minutes <= 0 && pages <= 0) return
        val day = todayKey()
        val old = db.dailyStatDao().find(day)
        db.dailyStatDao().upsert(
            DailyStatEntity(
                day = day,
                minutes = (old?.minutes ?: 0) + minutes,
                pagesRead = (old?.pagesRead ?: 0) + pages
            )
        )
    }

    suspend fun todayMinutes(): Int = db.dailyStatDao().find(todayKey())?.minutes ?: 0

    // ---------- ব্যাকআপ (লোকাল JSON — PDF ফাইল নয়, শুধু লাইব্রেরির তথ্য) ----------
    suspend fun exportBackup(uri: Uri): Boolean {
        return try {
            val booksArr = JSONArray()
            kotlinx.coroutines.flow.first(db.bookDao().getAllBooks()).forEach { b ->
                booksArr.put(
                    JSONObject().apply {
                        put("title", b.title); put("author", b.author)
                        put("category", b.category); put("folderId", b.folderId)
                        put("fileName", b.fileName); put("totalPages", b.totalPages)
                        put("currentPage", b.currentPage); put("isSample", b.isSample)
                        put("sampleId", b.sampleId)
                    }
                )
            }
            val root = JSONObject()
            root.put("app", "amarboi")
            root.put("version", 1)
            root.put("books", booksArr)
            val foldersArr = JSONArray()
            kotlinx.coroutines.flow.first(db.folderDao().getAllFolders()).forEach { f ->
                foldersArr.put(JSONObject().apply { put("id", f.id); put("name", f.name) })
            }
            root.put("folders", foldersArr)
            val catsArr = JSONArray()
            kotlinx.coroutines.flow.first(db.categoryDao().getAllCategories()).forEach { c ->
                catsArr.put(JSONObject().apply { put("name", c.name); put("color", c.color) })
            }
            root.put("categories", catsArr)
            val statsArr = JSONArray()
            kotlinx.coroutines.flow.first(db.dailyStatDao().getAll()).forEach { s ->
                statsArr.put(
                    JSONObject().apply {
                        put("day", s.day); put("minutes", s.minutes); put("pagesRead", s.pagesRead)
                    }
                )
            }
            root.put("dailyStats", statsArr)
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(root.toString(2).toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun importBackup(uri: Uri): Boolean {
        return try {
            val text = context.contentResolver.openInputStream(uri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            } ?: return false
            val root = JSONObject(text)
            if (root.optString("app") != "amarboi") return false
            val folders = root.optJSONArray("folders") ?: JSONArray()
            val folderIdMap = mutableMapOf<Long, Long>()
            for (i in 0 until folders.length()) {
                val o = folders.getJSONObject(i)
                val newId = db.folderDao().insert(FolderEntity(name = o.getString("name")))
                folderIdMap[o.optLong("id", -1)] = newId
            }
            val books = root.optJSONArray("books") ?: JSONArray()
            for (i in 0 until books.length()) {
                val o = books.getJSONObject(i)
                val oldFolder = o.optLong("folderId", 0)
                db.bookDao().insert(
                    BookEntity(
                        title = o.getString("title"), author = o.optString("author", ""),
                        category = o.optString("category", "অন্যান্য"),
                        folderId = folderIdMap[oldFolder] ?: 0,
                        fileName = o.optString("fileName", ""),
                        totalPages = o.optInt("totalPages", 1),
                        currentPage = o.optInt("currentPage", 0),
                        isSample = o.optBoolean("isSample", false),
                        sampleId = o.optInt("sampleId", 0)
                    )
                )
            }
            val stats = root.optJSONArray("dailyStats") ?: JSONArray()
            for (i in 0 until stats.length()) {
                val o = stats.getJSONObject(i)
                db.dailyStatDao().upsert(
                    DailyStatEntity(
                        day = o.getString("day"),
                        minutes = o.optInt("minutes", 0),
                        pagesRead = o.optInt("pagesRead", 0)
                    )
                )
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}

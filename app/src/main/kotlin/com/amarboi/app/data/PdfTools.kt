package com.amarboi.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/** Android-এর বিল্ট-ইন PdfRenderer দিয়ে PDF পড়া — কোনো PdfBox নেই। */
class PdfDoc(private val file: File) : Closeable {
    private val pfd: ParcelFileDescriptor =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = PdfRenderer(pfd)

    val pageCount: Int get() = renderer.pageCount

    /** পৃষ্ঠাটিকে Bitmap-এ রেন্ডার করে (সাদা ব্যাকগ্রাউন্ড)। */
    fun render(page: Int, widthPx: Int, scale: Float): Bitmap? {
        if (page !in 0 until renderer.pageCount) return null
        val p = renderer.openPage(page)
        return try {
            val w = (widthPx * scale).toInt().coerceAtLeast(1)
            val h = (w.toFloat() * p.height / p.width).toInt().coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bmp.eraseColor(Color.WHITE)
            p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bmp
        } finally {
            p.close()
        }
    }

    override fun close() {
        try { renderer.close() } catch (_: Exception) { }
        try { pfd.close() } catch (_: Exception) { }
    }
}

object PdfTools {
    const val BOOKS_DIR = "books"

    fun booksDir(context: Context): File =
        File(context.filesDir, BOOKS_DIR).apply { if (!exists()) mkdirs() }

    /** ফাইলটি আসলেই PDF কি না — %PDF ম্যাজিক বাইট দেখে। */
    fun isPdf(bytes: ByteArray): Boolean =
        bytes.size > 4 && bytes[0] == '%'.code.toByte() && bytes[1] == 'P'.code.toByte() &&
            bytes[2] == 'D'.code.toByte() && bytes[3] == 'F'.code.toByte()

    /** পৃষ্ঠা সংখ্যা: প্রথম ২৫৬ KB-তে সবচেয়ে বড় /Count N মানটি (পেজ-ট্রি রুটের গোনা)। */
    fun pageCountOf(bytes: ByteArray): Int {
        val head = bytes.copyOf(minOf(bytes.size, 256 * 1024))
        val text = String(head, Charsets.ISO_8859_1)
        var best = 0
        var idx = 0
        while (true) {
            val i = text.indexOf("/Count", idx)
            if (i < 0) break
            var j = i + 6
            while (j < text.length && !text[j].isDigit()) j++
            var k = j
            while (k < text.length && text[k].isDigit()) k++
            if (k > j) {
                val n = text.substring(j, k).toIntOrNull() ?: 0
                if (n > best) best = n
            }
            idx = k
        }
        return best
    }

    /**
     * SAF URI থেকে PDF পড়ে অ্যাপের ভেতরের স্টোরেজে কপি করে।
     * @return (ফাইলের নাম, পৃষ্ঠা সংখ্যা) অথবা null (PDF নয় / পড়া যায়নি)।
     */
    fun copyFromUri(context: Context, uri: Uri): Pair<String, Int>? {
        return try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null
            if (!isPdf(bytes)) return null
            val pages = pageCountOf(bytes)
            val name = "book-" + UUID.randomUUID().toString() + ".pdf"
            FileOutputStream(File(booksDir(context), name)).use { it.write(bytes) }
            Pair(name, pages)
        } catch (_: Exception) {
            null
        }
    }

    /** ফাইলের নাম থেকে সুন্দর শিরোনাম (এক্সটেনশন বাদ, _ ও - কে স্পেস)। */
    fun titleFromName(name: String): String {
        val base = name.substringAfterLast('/').substringBeforeLast('.')
        return base.replace('_', ' ').replace('-', ' ').trim()
            .ifEmpty { "নতুন বই" }
    }
}

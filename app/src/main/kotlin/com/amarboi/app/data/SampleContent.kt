package com.amarboi.app.data

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.amarboi.app.R
import java.io.File
import java.io.FileOutputStream

/**
 * ডেমোর নমুনা বই ও লেখা — ডেমোর নিজের কনটেন্ট হুবহু।
 * (ডেমোর ৫ নম্বর বই "ফেলুদা সমগ্র ১"-এর নাম বদলে "গোয়েন্দা সমগ্র ১" রাখা হয়েছে;
 *  কপিরাইটযুক্ত চরিত্রের নাম কোডে রাখা হয় না।)
 */
data class SampleBook(
    val id: Int,
    val title: String,
    val author: String,
    val cat: String,
    val scene: String,
    val total: Int,
    val page: Int,
    val last: Int
)

val SAMPLE_BOOKS = listOf(
    SampleBook(1, "শেষের কবিতা", "রবীন্দ্রনাথ ঠাকুর", "উপন্যাস", "moon", 232, 158, 96),
    SampleBook(2, "পথের পাঁচালী", "বিভূতিভূষণ বন্দ্যোপাধ্যায়", "উপন্যাস", "sun", 304, 103, 92),
    SampleBook(3, "দেবদাস", "শরৎচন্দ্র চট্টোপাধ্যায়", "উপন্যাস", "rain", 176, 162, 88),
    SampleBook(4, "প্যারাডক্সিক্যাল সাজিদ", "আরিফ আজাদ", "ধর্ম", "dawn", 256, 141, 80),
    SampleBook(5, "গোয়েন্দা সমগ্র ১", "সত্যজিৎ রায়", "গল্প", "hills", 560, 252, 74),
    SampleBook(6, "প্রাচীন বাংলার ইতিহাস", "স্ক্যান করা সংস্করণ", "ইতিহাস", "delta", 320, 64, 66),
    SampleBook(7, "গল্পগুচ্ছ", "রবীন্দ্রনাথ ঠাকুর", "গল্প", "flowers", 480, 58, 55),
    SampleBook(8, "হিমু", "হুমায়ূন আহমেদ", "উপন্যাস", "night", 208, 0, 40),
    SampleBook(9, "উচ্চতর গণিত (১ম পত্র)", "পাঠ্যবই", "পড়াশোনা", "geo", 412, 33, 30)
)

/** ডেমোর ১২টি নমুনা অনুচ্ছেদ — নমুনা বইয়ের পৃষ্ঠাগুলো এগুলো দিয়ে তৈরি। */
val PARAS = listOf(
    "গ্রামের পাশ দিয়ে বয়ে গেছে ছোট্ট একটি নদী। ভোরের আলোয় নদীর পানি ঝিলমিল করে, আর দূরের বাঁশবনে পাখির ডাক শোনা যায়। এই নদীর ধারেই কেটেছে কত মানুষের শৈশব, কত গল্প জমা আছে এর প্রতিটি বাঁকে।",
    "বই পড়া মানে শুধু শব্দ পড়া নয়, বই পড়া মানে অন্যের চোখে পৃথিবী দেখা। প্রতিটি পৃষ্ঠা খুলে দেয় নতুন এক জানালা, যেখান দিয়ে দেখা যায় অজানা শহর, অচেনা মানুষ আর অদেখা সময়।",
    "বিকেলের রোদ জানালা দিয়ে এসে পড়েছে টেবিলের উপর। পুরনো বইয়ের পাতায় হাত বুলিয়ে সে মনে করল, ঠিক এই জায়গা থেকেই একদিন শুরু হয়েছিল তার দীর্ঘ যাত্রা। বাইরে তখন ধীরে ধীরে নামছে সন্ধ্যা।",
    "শহরের ভিড়ে মানুষ হারিয়ে যায়, কিন্তু বইয়ের ভিড়ে মানুষ নিজেকে খুঁজে পায়। লাইব্রেরির নীরব ঘরে প্রতিটি তাকে সাজানো থাকে হাজারো জীবন, হাজারো স্বপ্ন আর অজানা গল্পের ভান্ডার।",
    "নদীর ঘাটে বসে জেলেরা জাল মেরামত করে। তাদের গল্পে উঠে আসে বর্ষার ভয়ংকর রাত, পদ্মার ঢেউ, আর হারিয়ে যাওয়া সেই নৌকার কথা যার খোঁজ আজও কেউ পায়নি। গল্পগুলো প্রজন্ম থেকে প্রজন্মে বয়ে চলে।",
    "পড়ার অভ্যাস গড়ে ওঠে ধীরে ধীরে, প্রতিদিন অল্প অল্প করে। আজ দশ মিনিট, কাল পনেরো মিনিট — এভাবেই একদিন দেখা যায়, বই ছাড়া একটা দিনও যেন অসম্পূর্ণ লাগে। অভ্যাসই মানুষের দ্বিতীয় প্রকৃতি।",
    "বর্ষার দিনে টিনের চালে বৃষ্টির শব্দ আর হাতে প্রিয় বই — এই সুখের কোনো তুলনা হয় না। জানালার বাইরে সবুজ ধানক্ষেত, ভিতরে গরম চায়ের কাপ, আর গল্পের নায়কের সঙ্গে অজানা পথে হাঁটা।",
    "ইতিহাস আমাদের শেখায়, সময় কখনো থেমে থাকে না। রাজপ্রাসাদ ধ্বংস হয়, সাম্রাজ্য বদলায়, কিন্তু মানুষের গল্প থেকে যায়। সেই গল্প জানলেই বোঝা যায় আজকের পৃথিবী কীভাবে তৈরি হলো ধাপে ধাপে।",
    "রাত গভীর হলে গ্রামের পথে জোনাকি জ্বলে। অন্ধকারে সেই আলো দেখে মনে হয়, ছোট ছোট আলোই তো পথ দেখায়। বইয়ের প্রতিটি অধ্যায় ঠিক তেমনি — অন্ধকারে একটু একটু করে আলো জ্বালিয়ে দেয় মনে।",
    "পরীক্ষার আগে রাত জেগে পড়া, নোট খাতায় রঙিন কালির দাগ, বন্ধুদের সঙ্গে আলোচনা — পড়াশোনার এই দিনগুলোই পরে সবচেয়ে বেশি মনে পড়ে। জ্ঞান শুধু নম্বরের জন্য নয়, জীবনের জন্যও।",
    "সমুদ্রের ধারে দাঁড়ালে মন বড় হয়ে যায়। ঢেউয়ের পর ঢেউ এসে বলে, জীবন মানেই এগিয়ে চলা। থেমে গেলেই শেষ, চলতে থাকলেই গল্প। প্রতিটি যাত্রীর জীবনেই থাকে নিজের নিজের সমুদ্র।",
    "মা বলতেন, বই হলো এমন বন্ধু যে কখনো রাগ করে না, কখনো দূরে যায় না। দুঃখের দিনে বই সান্ত্বনা দেয়, আনন্দের দিনে বই সেই আনন্দ দ্বিগুণ করে। তাই তো বইয়ের প্রতি ভালোবাসা কখনো পুরনো হয় না।"
)

/** ডেমোর প্রচ্ছদ দৃশ্যের রঙ (উপরে → নিচে গ্রেডিয়েন্ট)। */
val SCENE_COLORS: Map<String, Pair<Long, Long>> = mapOf(
    "moon" to (0xFF1F2A44L to 0xFF5B7A9E),
    "sun" to (0xFFE8A33DL to 0xFFB3543F),
    "rain" to (0xFF3F6D8EL to 0xFF22303A),
    "dawn" to (0xFFF2C96BL to 0xFFD9932C),
    "hills" to (0xFF5F7161L to 0xFF22312A),
    "delta" to (0xFF7A4A21L to 0xFF3F6D8E),
    "flowers" to (0xFF96506EL to 0xFFB3543F),
    "night" to (0xFF101613L to 0xFF2A4A3A),
    "geo" to (0xFF4A5D8AL to 0xFF22303A)
)

val DEFAULT_CATEGORIES = listOf(
    "গল্প" to "#b3543f",
    "উপন্যাস" to "#177a5b",
    "ধর্ম" to "#8a6d1f",
    "ইতিহাস" to "#7a4a21",
    "পড়াশোনা" to "#3f6d8e",
    "অন্যান্য" to "#5f7161"
)

/**
 * নমুনা বইয়ের আসল PDF বানায় (প্রথমবার খোলার সময়, একবারই)।
 * ডেমোর মতোই প্রতি পৃষ্ঠায় ২টি অনুচ্ছেদ — PARAS থেকে ঘুরিয়ে ঘুরিয়ে।
 */
object SamplePdfGenerator {
    fun build(context: Context, book: SampleBook): File {
        val out = File(PdfTools.booksDir(context), "sample-${book.id}.pdf")
        if (out.exists() && out.length() > 0) return out
        val typeface = ResourcesCompat.getFont(context, R.font.hind_siliguri_regular)
        val bold = ResourcesCompat.getFont(context, R.font.hind_siliguri_bold)
        val bodyPaint = TextPaint().apply {
            this.typeface = typeface
            textSize = 15f
            color = Color.BLACK
        }
        val titlePaint = TextPaint().apply {
            this.typeface = bold
            textSize = 20f
            color = Color.BLACK
        }
        val smallPaint = TextPaint().apply {
            this.typeface = typeface
            textSize = 11f
            color = Color.DKGRAY
        }
        val pageW = 595
        val pageH = 842
        val doc = PdfDocument()
        try {
            for (p in 0 until book.total) {
                val info = PdfDocument.PageInfo.Builder(pageW, pageH, p + 1).create()
                val page = doc.startPage(info)
                val canvas = page.canvas
                canvas.drawText(book.title, 48f, 56f, titlePaint)
                canvas.drawText(book.author, 48f, 78f, smallPaint)
                val a = PARAS[(p + book.id * 3) % PARAS.size]
                val c = PARAS[(p * 2 + book.id + 4) % PARAS.size]
                val layout = StaticLayout.Builder.obtain(a + "\n\n" + c, 0, (a + "\n\n" + c).length, bodyPaint, pageW - 96)
                    .setLineSpacing(6f, 1f)
                    .build()
                canvas.save()
                canvas.translate(48f, 104f)
                layout.draw(canvas)
                canvas.restore()
                val bn = "০১২৩৪৫৬৭৮৯"
                val pg = "পৃষ্ঠা " + (p + 1).toString().map { bn[it - '0'] }.joinToString("")
                canvas.drawText(pg, (pageW / 2 - 20).toFloat(), (pageH - 36).toFloat(), smallPaint)
                doc.finishPage(page)
            }
            FileOutputStream(out).use { doc.writeTo(it) }
        } finally {
            doc.close()
        }
        return out
    }
}

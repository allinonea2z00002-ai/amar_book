package com.amarboi.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amarboi.app.data.BookEntity
import com.amarboi.app.data.SAMPLE_BOOKS
import com.amarboi.app.data.SCENE_COLORS

/** বইয়ের প্রচ্ছদ — দৃশ্যের গ্রেডিয়েন্ট + শিরোনাম (ডেমোর SVG দৃশ্যের সরল সংস্করণ)। */
@Composable
fun CoverArt(book: BookEntity, modifier: Modifier = Modifier) {
    val (top, bottom) = coverColors(book)
    Box(
        modifier = modifier
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(top), Color(bottom))))
            .padding(8.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Column {
            Text(
                text = book.title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = book.author,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun coverColors(book: BookEntity): Pair<Long, Long> {
    if (book.isSample) {
        val scene = SAMPLE_BOOKS.firstOrNull { it.id == book.sampleId }?.scene
        SCENE_COLORS[scene]?.let { return it }
    }
    val c = categoryColorHex(book.category)
    return c to darken(c)
}

fun categoryColorHex(category: String): Long = when (category) {
    "গল্প" -> 0xFFB3543F
    "উপন্যাস" -> 0xFF177A5B
    "ধর্ম" -> 0xFF8A6D1F
    "ইতিহাস" -> 0xFF7A4A21
    "পড়াশোনা" -> 0xFF3F6D8E
    else -> 0xFF5F7161
}

private fun darken(hex: Long): Long {
    val r = ((hex shr 16) and 0xFF) * 55 / 100
    val g = ((hex shr 8) and 0xFF) * 55 / 100
    val b = (hex and 0xFF) * 55 / 100
    return (0xFF000000L) or (r shl 16) or (g shl 8) or b
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookCard(
    book: BookEntity,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        CoverArt(book, Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = book.author,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (book.totalPages > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (book.currentPage + 1).toFloat() / book.totalPages.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Green,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                text = bn(book.currentPage + 1) + " / " + bn(book.totalPages) + " পৃষ্ঠা",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun EmptyView(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

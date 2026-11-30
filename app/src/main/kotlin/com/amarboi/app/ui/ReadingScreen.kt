package com.amarboi.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amarboi.app.data.BookEntity

@Composable
fun ReadingScreen(vm: AmarBoiViewModel, onOpenBook: (BookEntity, Int) -> Unit) {
    val books by vm.books.collectAsStateWithLifecycle()
    val reading = books.filter { it.currentPage > 0 }.sortedByDescending { it.lastReadAt }
    val finished = books.filter { it.totalPages > 0 && it.currentPage >= it.totalPages - 1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text("পড়ছি", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(10.dp))

        if (reading.isEmpty()) {
            EmptyView("এখনো কোনো বই শুরু হয়নি — লাইব্রেরি থেকে একটি বই খুলে পড়া শুরু করুন।")
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    SectionTitle("চলমান বই")
                }
                items(reading, key = { it.id }) { book ->
                    ReadingRow(book = book, onOpen = { onOpenBook(book, book.currentPage) })
                    Spacer(modifier = Modifier.height(10.dp))
                }
                if (finished.isNotEmpty()) {
                    item {
                        SectionTitle("শেষ করা বই")
                    }
                    items(finished, key = { "f" + it.id }) { book ->
                        ReadingRow(book = book, onOpen = { onOpenBook(book, 0) })
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ReadingRow(book: BookEntity, onOpen: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverArt(book = book, modifier = Modifier.size(width = 64.dp, height = 94.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(book.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                book.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (book.currentPage + 1).toFloat() / book.totalPages.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Green,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "পৃষ্ঠা " + bn(book.currentPage + 1) + " / " + bn(book.totalPages),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = onOpen) {
            Text(if (book.currentPage >= book.totalPages - 1) "আবার পড়ুন" else "পড়ুন")
        }
    }
}

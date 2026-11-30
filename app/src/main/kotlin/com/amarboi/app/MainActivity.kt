package com.amarboi.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amarboi.app.data.BookEntity
import com.amarboi.app.ui.AmarBoiTheme
import com.amarboi.app.ui.AmarBoiViewModel
import com.amarboi.app.ui.GoalsScreen
import com.amarboi.app.ui.LibraryScreen
import com.amarboi.app.ui.ReaderScreen
import com.amarboi.app.ui.ReadingScreen
import com.amarboi.app.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        setContent {
            val vm: AmarBoiViewModel = viewModel()
            AmarBoiAppContent(vm)
        }
    }
}

@Composable
fun AmarBoiAppContent(vm: AmarBoiViewModel) {
    var tab by remember { mutableStateOf(0) } // 0 লাইব্রেরি, 1 পড়ছি, 2 লক্ষ্য, 3 সেটিংস
    var readingBook by remember { mutableStateOf<BookEntity?>(null) }
    var readingStartPage by remember { mutableStateOf(0) }

    AmarBoiTheme(darkMode = vm.darkMode) {
        Box {
            Scaffold(
                bottomBar = {
                    if (readingBook == null) {
                        NavigationBar {
                            NavigationBarItem(
                                selected = tab == 0,
                                onClick = { tab = 0 },
                                icon = { Icon(Icons.Filled.Book, contentDescription = null) },
                                label = { Text("লাইব্রেরি") }
                            )
                            NavigationBarItem(
                                selected = tab == 1,
                                onClick = { tab = 1 },
                                icon = { Icon(Icons.Filled.MenuBook, contentDescription = null) },
                                label = { Text("পড়ছি") }
                            )
                            NavigationBarItem(
                                selected = tab == 2,
                                onClick = { tab = 2 },
                                icon = { Icon(Icons.Filled.TrackChanges, contentDescription = null) },
                                label = { Text("লক্ষ্য") }
                            )
                            NavigationBarItem(
                                selected = tab == 3,
                                onClick = { tab = 3 },
                                icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                                label = { Text("সেটিংস") }
                            )
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    when (tab) {
                        0 -> LibraryScreen(
                            vm = vm,
                            onOpenBook = { book, page ->
                                readingBook = book
                                readingStartPage = page
                            }
                        )
                        1 -> ReadingScreen(
                            vm = vm,
                            onOpenBook = { book, page ->
                                readingBook = book
                                readingStartPage = page
                            }
                        )
                        2 -> GoalsScreen(vm = vm)
                        else -> SettingsScreen(vm = vm)
                    }
                }
            }
            val book = readingBook
            if (book != null) {
                ReaderScreen(
                    vm = vm,
                    book = book,
                    startPage = readingStartPage,
                    onClose = { readingBook = null }
                )
            }
        }
    }
}

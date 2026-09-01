package com.tejpriya.librarymanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.tejpriya.librarymanagement.ui.LibraryApp
import com.tejpriya.librarymanagement.ui.theme.LibraryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LibraryTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    LibraryApp()
                }
            }
        }
    }
}

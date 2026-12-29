package io.github.yakayna.garenaavatar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.yakayna.garenaavatar.ui.AvatarApp
import io.github.yakayna.garenaavatar.ui.AvatarTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AvatarTheme {
                AvatarApp(viewModel)
            }
        }
    }
}


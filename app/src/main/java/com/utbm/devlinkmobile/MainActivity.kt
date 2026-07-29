package com.utbm.devlinkmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.utbm.devlinkmobile.ui.DevLinkMobileApp
import com.utbm.devlinkmobile.ui.theme.DevLinkTheme
import com.utbm.devlinkmobile.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {
            DevLinkTheme {
                DevLinkMobileApp(viewModel = viewModel)
            }
        }
    }
}


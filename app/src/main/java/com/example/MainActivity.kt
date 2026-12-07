package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.KosKuApp
import com.example.ui.KosKuViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as KosKuApplication
        val factory = KosKuViewModel.Factory(app)
        val viewModel = ViewModelProvider(this, factory)[KosKuViewModel::class.java]

        if (savedInstanceState == null) {
            viewModel.lockIfPinConfigured()
        }

        setContent {
            KosKuApp(viewModel = viewModel)
        }
    }
}

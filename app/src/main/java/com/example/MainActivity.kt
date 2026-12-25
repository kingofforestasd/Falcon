package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.FalconApp
import com.example.ui.FalconViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FalconViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            processShareIntent(intent)
        }

        setContent {
            FalconApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processShareIntent(intent)
    }

    private fun processShareIntent(incomingIntent: Intent?) {
        if (incomingIntent == null) return
        val action = incomingIntent.action ?: return
        if (action == Intent.ACTION_SEND || action == Intent.ACTION_SEND_MULTIPLE) {
            viewModel.handleIncomingShareIntent(incomingIntent)
            // Replace activity intent with a clean launcher intent so rotation won't re-save
            setIntent(Intent(Intent.ACTION_MAIN))
        }
    }
}

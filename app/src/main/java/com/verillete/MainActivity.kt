package com.verillete

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.verillete.ui.VerilleteScreen
import com.verillete.ui.VerilleteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: VerilleteViewModel = viewModel()
            VerilleteScreen(viewModel = viewModel)
        }
    }
}

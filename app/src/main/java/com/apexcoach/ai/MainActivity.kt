package com.apexcoach.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apexcoach.ai.ui.navigation.ApexNavGraph
import com.apexcoach.ai.ui.theme.ApexCoachTheme
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApexCoachTheme {
                val vm: ApexCoachViewModel = viewModel()
                ApexNavGraph(viewModel = vm)
            }
        }
    }
}

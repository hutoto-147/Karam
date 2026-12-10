package com.hutoto147.karam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.hutoto147.karam.ui.KaramApp
import com.hutoto147.karam.ui.theme.KaramTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: KaramViewModel = viewModel()
            val settings by vm.settings.collectAsState()
            KaramTheme(settings) {
                KaramApp(vm = vm, settings = settings)
            }
        }
    }
}

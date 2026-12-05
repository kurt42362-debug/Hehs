package com.ansiklopedi.turkiye

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ansiklopedi.turkiye.ui.AppNav
import com.ansiklopedi.turkiye.ui.LibraryViewModel
import com.ansiklopedi.turkiye.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: LibraryViewModel = viewModel()
            AppTheme(dark = vm.settings.dark) { AppNav(vm) }
        }
    }
}

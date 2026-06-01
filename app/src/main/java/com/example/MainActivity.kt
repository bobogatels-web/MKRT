package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.local.AppDatabase
import com.example.data.repository.FinanceRepository
import com.example.ui.screen.FintechSuperApp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FinanceViewModel
import com.example.ui.viewmodel.FinanceViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room Database, associated Repository and ViewModel Factory
    val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
    val dao = database.financeDao()
    val repository = FinanceRepository(applicationContext, dao)
    val factory = FinanceViewModelFactory(application, repository)
    val viewModel = ViewModelProvider(this, factory)[FinanceViewModel::class.java]

    setContent {
      var isDarkTheme by remember { mutableStateOf(true) }

      MyApplicationTheme(darkTheme = isDarkTheme) {
        FintechSuperApp(
            viewModel = viewModel,
            isDarkTheme = isDarkTheme,
            onToggleTheme = { isDarkTheme = !isDarkTheme }
        )
      }
    }
  }
}


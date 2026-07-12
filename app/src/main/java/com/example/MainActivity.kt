package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.database.AppDatabase
import com.example.data.repository.FashionRepository
import com.example.ui.screens.MainNavigation
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FashionViewModel
import com.example.ui.viewmodel.FashionViewModelFactory

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.isSystemInDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize database, repository, and viewmodel factory using constructor injection
        val database = AppDatabase.getDatabase(this)
        val repository = FashionRepository(
            userProfileDao = database.userProfileDao(),
            savedStyleDao = database.savedStyleDao(),
            outfitPostDao = database.outfitPostDao()
        )
        val viewModel: FashionViewModel by viewModels {
            FashionViewModelFactory(repository)
        }

        setContent {
            val profileState by viewModel.userProfile.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (profileState.themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> systemDark
            }

            MyApplicationTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavigation(viewModel = viewModel)
                }
            }
        }
    }
}


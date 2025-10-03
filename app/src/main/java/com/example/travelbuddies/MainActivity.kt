package com.example.travelbuddies

import androidx.compose.runtime.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.travelbuddies.authentication.AuthRepository
import com.example.travelbuddies.authentication.UserSession
import com.example.travelbuddies.screens.ReminderHandler
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.navigation.AppNavigation
import com.example.travelbuddies.viewmodels.TravelProposalViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.example.travelbuddies.ui.theme.TravelBuddiesTheme
import com.example.travelbuddies.viewmodels.ThemeViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)  // Initialize Firebase
        val firebaseAuth = FirebaseAuth.getInstance()  // Create FirebaseAuth instance
        val credentialManager = CredentialManager.create(this)  // Create CredentialManager instance

        AuthRepository.initialize(  // Initialize AuthRepository singleton
            firebaseAuth = firebaseAuth,
            credentialManager = credentialManager,
        )
        UserSession.initialize(AuthRepository.getInstance())  // Initialize UserSession singleton

        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val isDarkMode by themeViewModel.isDarkMode.collectAsState()


            TravelBuddiesTheme(darkTheme = isDarkMode) {
                val snackbarHostState = remember { SnackbarHostState() } //state of snackbar
                val travelProposalModel = TravelProposalModel()
                val navController = rememberNavController()
                val travelProposalViewModel: TravelProposalViewModel = viewModel(factory = Factory)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        content = { paddingValues ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues)
                            ) {
                                AppNavigation(navController = navController)
                                ReminderHandler(
                                    snackbarHostState = snackbarHostState,
                                    navController = navController,
                                    travelProposalModel = travelProposalModel,
                                    travelProposalViewModel = travelProposalViewModel
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

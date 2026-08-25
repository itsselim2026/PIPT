package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.screens.*
import com.example.ui.theme.ImmersiveBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val toastMsg by viewModel.toastMessage.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(toastMsg) {
                    toastMsg?.let {
                        snackbarHostState.showSnackbar(it)
                        viewModel.clearToast()
                    }
                }

                BackHandler(enabled = currentScreen !in listOf(AppScreen.DASHBOARD, AppScreen.CONSENT, AppScreen.LOCK)) {
                    viewModel.navigateTo(AppScreen.DASHBOARD)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = ImmersiveBackground,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ImmersiveBackground)
                    ) {
                        when (currentScreen) {
                            AppScreen.CONSENT -> ConsentOnboardingScreen(viewModel = viewModel)
                            AppScreen.LOCK -> LockScreen(viewModel = viewModel)
                            AppScreen.PANIC_SAFE -> PanicSafeScreen(viewModel = viewModel)
                            AppScreen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                            AppScreen.INTIMACY_LOG_FORM -> IntimacyLogScreen(viewModel = viewModel)
                            AppScreen.SELF_LOG_FORM -> SelfLogScreen(viewModel = viewModel)
                            AppScreen.PERIOD_TRACKER -> PeriodTrackerScreen(viewModel = viewModel)
                            AppScreen.CALENDAR -> CalendarScreen(viewModel = viewModel)
                            AppScreen.TIMELINE -> TimelineMemoriesScreen(viewModel = viewModel)
                            AppScreen.ANALYTICS -> AnalyticsScreen(viewModel = viewModel)
                            AppScreen.PARTNERS -> PartnersScreen(viewModel = viewModel)
                            AppScreen.PARTNER_FORM -> PartnerFormScreen(viewModel = viewModel)
                            AppScreen.SETTINGS -> SettingsScreen(viewModel = viewModel)
                            AppScreen.USER_PROFILE -> UserProfileScreen(viewModel = viewModel)
                            AppScreen.ERD_DOCS -> ErdDocsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

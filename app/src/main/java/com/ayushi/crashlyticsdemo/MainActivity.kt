package com.ayushi.crashlyticsdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ayushi.crashlyticsdemo.ui.CrashTestScreen
import com.ayushi.crashlyticsdemo.ui.CrashTestViewModel
import com.ayushi.crashlyticsdemo.ui.theme.CrashlyticsDemoTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CrashTestViewModel by viewModels {
        val app = application as CrashlyticsApplication
        CrashTestViewModel.Factory(
            sessionId = app.sessionId,
            appVersion = BuildConfig.VERSION_NAME,
            buildType = BuildConfig.BUILD_TYPE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrashlyticsDemoTheme {
                val uiState by viewModel.uiState.collectAsState()
                CrashTestScreen(
                    uiState = uiState,
                    onDebugNoteChanged = viewModel::onDebugNoteChanged,
                    onGenerateFatalCrash = viewModel::onGenerateFatalCrash,
                    onGenerateNonFatalException = viewModel::onGenerateNonFatalException,
                    onCheckAndSendUnsentReports = viewModel::onCheckAndSendUnsentReports
                )
            }
        }
    }
}

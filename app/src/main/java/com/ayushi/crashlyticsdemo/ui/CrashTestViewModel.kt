package com.ayushi.crashlyticsdemo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ayushi.crashlyticsdemo.crash.CrashContext
import com.ayushi.crashlyticsdemo.crash.CrashReporter
import com.ayushi.crashlyticsdemo.crash.FirebaseCrashReporter
import com.ayushi.crashlyticsdemo.crash.NonFatalReportResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CrashTestUiState(
    val sessionId: String,
    val appVersion: String,
    val buildType: String,
    val didCrashOnPreviousExecution: Boolean = false,
    val customDebugNote: String = "QA verification run",
    val fatalAttemptCount: Int = 0,
    val nonFatalAttemptCount: Int = 0,
    val lastNonFatalReport: NonFatalReportResult? = null,
    val statusBannerMessage: String? = null
)

class CrashTestViewModel(
    private val crashReporter: CrashReporter,
    private val sessionId: String,
    private val appVersion: String,
    private val buildType: String,
    private val utcTimestampProvider: () -> String = ::currentUtcIsoTimestamp
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CrashTestUiState(
            sessionId = sessionId,
            appVersion = appVersion,
            buildType = buildType,
            didCrashOnPreviousExecution = crashReporter.didCrashOnPreviousExecution()
        )
    )
    val uiState: StateFlow<CrashTestUiState> = _uiState.asStateFlow()

    fun onDebugNoteChanged(note: String) {
        _uiState.update { it.copy(customDebugNote = note) }
    }

    fun onGenerateFatalCrash() {
        val nextAttempt = _uiState.value.fatalAttemptCount + 1
        _uiState.update { it.copy(fatalAttemptCount = nextAttempt) }

        val context = CrashContext(
            sessionId = sessionId,
            scenarioName = "fatal_null_pointer_test",
            screenName = "CrashTestScreen",
            lastUserAction = "Tapped Generate Fatal Crash",
            attemptNumber = nextAttempt,
            customNote = _uiState.value.customDebugNote.trim(),
            timestampUtc = utcTimestampProvider()
        )
        crashReporter.triggerFatalNullPointerException(context)
    }

    fun onGenerateNonFatalException() {
        val nextAttempt = _uiState.value.nonFatalAttemptCount + 1
        val context = CrashContext(
            sessionId = sessionId,
            scenarioName = "non_fatal_null_pointer_test",
            screenName = "CrashTestScreen",
            lastUserAction = "Tapped Generate Non-Fatal Exception",
            attemptNumber = nextAttempt,
            customNote = _uiState.value.customDebugNote.trim(),
            timestampUtc = utcTimestampProvider()
        )

        val result = crashReporter.triggerNonFatalNullPointerException(context)
        _uiState.update {
            it.copy(
                nonFatalAttemptCount = nextAttempt,
                lastNonFatalReport = result,
                statusBannerMessage =
                    "Non-fatal NullPointerException caught & reported to Crashlytics (#$nextAttempt)."
            )
        }
    }

    fun onCheckAndSendUnsentReports() {
        crashReporter.checkAndSendUnsentReports { hadUnsent ->
            val message = if (hadUnsent) {
                "Unsent Crashlytics reports found and queued for upload."
            } else {
                "No pending unsent Crashlytics reports on device."
            }
            _uiState.update { it.copy(statusBannerMessage = message) }
        }
    }

    class Factory(
        private val sessionId: String,
        private val appVersion: String,
        private val buildType: String,
        private val crashReporter: CrashReporter = FirebaseCrashReporter()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CrashTestViewModel(
                crashReporter = crashReporter,
                sessionId = sessionId,
                appVersion = appVersion,
                buildType = buildType
            ) as T
        }
    }
}

private fun currentUtcIsoTimestamp(): String {
    return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date())
}

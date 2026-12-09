package com.ayushi.crashlyticsdemo

import com.ayushi.crashlyticsdemo.crash.CrashContext
import com.ayushi.crashlyticsdemo.crash.CrashReporter
import com.ayushi.crashlyticsdemo.crash.NonFatalReportResult
import com.ayushi.crashlyticsdemo.ui.CrashTestViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashTestViewModelTest {

    private class FakeCrashReporter(
        private val previousCrash: Boolean = false,
        private val hasUnsentReports: Boolean = false
    ) : CrashReporter {

        var lastFatalContext: CrashContext? = null
        var lastNonFatalContext: CrashContext? = null

        override fun didCrashOnPreviousExecution(): Boolean = previousCrash

        override fun checkAndSendUnsentReports(onResult: (Boolean) -> Unit) {
            onResult(hasUnsentReports)
        }

        override fun triggerFatalNullPointerException(context: CrashContext): Nothing {
            lastFatalContext = context
            throw NullPointerException("Simulated fatal NullPointerException")
        }

        override fun triggerNonFatalNullPointerException(context: CrashContext): NonFatalReportResult {
            lastNonFatalContext = context
            return NonFatalReportResult(
                exceptionType = NullPointerException::class.java.name,
                message = "Simulated non-fatal NullPointerException",
                timestampUtc = context.timestampUtc,
                context = context,
                customKeysSnapshot = mapOf(
                    "exception_mode" to "non_fatal",
                    "debug_note" to context.customNote
                ),
                breadcrumbs = listOf("Simulated breadcrumb"),
                stackTracePreview = "java.lang.NullPointerException: Simulated"
            )
        }
    }

    @Test
    fun `initial state exposes session metadata and previous crash flag`() {
        val reporter = FakeCrashReporter(previousCrash = true)
        val viewModel = CrashTestViewModel(
            crashReporter = reporter,
            sessionId = "sess-1234",
            appVersion = "1.0.0",
            buildType = "debug",
            utcTimestampProvider = { "2026-12-08T12:00:00Z" }
        )

        val state = viewModel.uiState.value
        assertEquals("sess-1234", state.sessionId)
        assertEquals("1.0.0", state.appVersion)
        assertEquals("debug", state.buildType)
        assertTrue(state.didCrashOnPreviousExecution)
    }

    @Test
    fun `generating non-fatal exception updates report state without crashing`() {
        val reporter = FakeCrashReporter()
        val viewModel = CrashTestViewModel(
            crashReporter = reporter,
            sessionId = "sess-abcd",
            appVersion = "1.0.0",
            buildType = "debug",
            utcTimestampProvider = { "2026-12-08T12:05:00Z" }
        )

        viewModel.onDebugNoteChanged("  Checkout flow verification  ")
        viewModel.onGenerateNonFatalException()

        val state = viewModel.uiState.value
        assertEquals(1, state.nonFatalAttemptCount)
        assertNotNull(state.lastNonFatalReport)
        assertEquals(NullPointerException::class.java.name, state.lastNonFatalReport?.exceptionType)
        assertEquals("Checkout flow verification", reporter.lastNonFatalContext?.customNote)
        assertEquals("non_fatal_null_pointer_test", reporter.lastNonFatalContext?.scenarioName)
        assertEquals(
            "Non-fatal NullPointerException recorded successfully.",
            state.statusBannerMessage
        )
    }

    @Test
    fun `generating fatal crash forwards fatal context and throws NullPointerException`() {
        val reporter = FakeCrashReporter()
        val viewModel = CrashTestViewModel(
            crashReporter = reporter,
            sessionId = "sess-fatal",
            appVersion = "1.0.0",
            buildType = "debug",
            utcTimestampProvider = { "2026-12-08T12:10:00Z" }
        )

        viewModel.onDebugNoteChanged("Fatal crash verification")

        var caught: NullPointerException? = null
        try {
            viewModel.onGenerateFatalCrash()
        } catch (e: NullPointerException) {
            caught = e
        }

        assertNotNull(caught)
        assertEquals("fatal_null_pointer_test", reporter.lastFatalContext?.scenarioName)
        assertEquals(1, reporter.lastFatalContext?.attemptNumber)
        assertEquals("Fatal crash verification", reporter.lastFatalContext?.customNote)
    }

    @Test
    fun `checking unsent reports updates status banner`() {
        val reporterWithPending = FakeCrashReporter(hasUnsentReports = true)
        val vmPending = CrashTestViewModel(
            crashReporter = reporterWithPending,
            sessionId = "sess-1",
            appVersion = "1.0.0",
            buildType = "debug"
        )
        vmPending.onCheckAndSendUnsentReports()
        assertEquals(
            "Unsent Crashlytics reports found and queued for upload.",
            vmPending.uiState.value.statusBannerMessage
        )

        val reporterClean = FakeCrashReporter(hasUnsentReports = false)
        val vmClean = CrashTestViewModel(
            crashReporter = reporterClean,
            sessionId = "sess-2",
            appVersion = "1.0.0",
            buildType = "debug"
        )
        vmClean.onCheckAndSendUnsentReports()
        assertEquals(
            "No pending unsent Crashlytics reports on device.",
            vmClean.uiState.value.statusBannerMessage
        )
    }
}

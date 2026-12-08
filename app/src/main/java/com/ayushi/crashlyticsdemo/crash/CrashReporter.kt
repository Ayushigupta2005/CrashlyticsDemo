package com.ayushi.crashlyticsdemo.crash

/**
 * Abstraction over crash reporting to decouple UI/ViewModel logic from the Firebase SDK
 * and enable deterministic unit testing.
 */
interface CrashReporter {
    fun didCrashOnPreviousExecution(): Boolean

    fun checkAndSendUnsentReports(onResult: (Boolean) -> Unit)

    fun triggerFatalNullPointerException(context: CrashContext): Nothing

    fun triggerNonFatalNullPointerException(context: CrashContext): NonFatalReportResult
}

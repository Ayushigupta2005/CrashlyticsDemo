package com.ayushi.crashlyticsdemo.crash

interface CrashReporter {
    fun didCrashOnPreviousExecution(): Boolean

    fun checkAndSendUnsentReports(onResult: (Boolean) -> Unit)

    fun triggerFatalNullPointerException(context: CrashContext): Nothing

    fun triggerNonFatalNullPointerException(context: CrashContext): NonFatalReportResult
}

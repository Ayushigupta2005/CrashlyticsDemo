package com.ayushi.crashlyticsdemo.crash

/**
 * Contextual metadata attached to Crashlytics reports before triggering a test exception.
 */
data class CrashContext(
    val sessionId: String,
    val scenarioName: String,
    val screenName: String,
    val lastUserAction: String,
    val attemptNumber: Int,
    val customNote: String,
    val timestampUtc: String
)

/**
 * Outcome returned after reporting a non-fatal exception to Firebase Crashlytics.
 */
data class NonFatalReportResult(
    val exceptionType: String,
    val message: String,
    val timestampUtc: String,
    val context: CrashContext,
    val customKeysSnapshot: Map<String, String>,
    val breadcrumbs: List<String>,
    val stackTracePreview: String
)

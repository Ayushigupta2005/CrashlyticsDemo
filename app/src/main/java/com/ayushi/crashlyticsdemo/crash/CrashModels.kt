package com.ayushi.crashlyticsdemo.crash

data class CrashContext(
    val sessionId: String,
    val scenarioName: String,
    val screenName: String,
    val lastUserAction: String,
    val attemptNumber: Int,
    val customNote: String,
    val timestampUtc: String
)

data class NonFatalReportResult(
    val exceptionType: String,
    val message: String,
    val timestampUtc: String,
    val context: CrashContext,
    val customKeysSnapshot: Map<String, String>,
    val breadcrumbs: List<String>,
    val stackTracePreview: String
)

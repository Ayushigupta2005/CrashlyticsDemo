package com.ayushi.crashlyticsdemo.crash

import com.ayushi.crashlyticsdemo.BuildConfig
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.crashlytics.setCustomKeys

/**
 * Firebase Crashlytics implementation of [CrashReporter].
 *
 * Enriches both fatal and non-fatal NullPointerException reports with custom keys,
 * chronological breadcrumb logs, and a synthetic diagnostic context.
 */
class FirebaseCrashReporter(
    private val crashlytics: FirebaseCrashlytics = FirebaseCrashlytics.getInstance()
) : CrashReporter {

    override fun didCrashOnPreviousExecution(): Boolean =
        crashlytics.didCrashOnPreviousExecution()

    override fun checkAndSendUnsentReports(onResult: (Boolean) -> Unit) {
        crashlytics.checkForUnsentReports().addOnCompleteListener { task ->
            val hasUnsent = task.isSuccessful && (task.result == true)
            if (hasUnsent) {
                crashlytics.sendUnsentReports()
            }
            onResult(hasUnsent)
        }
    }

    override fun triggerFatalNullPointerException(context: CrashContext): Nothing {
        val keys = buildCustomKeys(context, exceptionMode = "fatal")
        val breadcrumbs = buildBreadcrumbs(context, isFatal = true)

        applyContextToCrashlytics(keys, breadcrumbs)

        // Intentionally dereference a null reference inside a named diagnostic helper
        // so the resulting stack trace clearly identifies the fatal test path.
        simulateFatalProfileLookup(null, context)
    }

    override fun triggerNonFatalNullPointerException(context: CrashContext): NonFatalReportResult {
        val keys = buildCustomKeys(context, exceptionMode = "non_fatal")
        val breadcrumbs = buildBreadcrumbs(context, isFatal = false)

        applyContextToCrashlytics(keys, breadcrumbs)

        return try {
            simulateNonFatalConfigRead(null, context)
            error("Expected NullPointerException was not thrown")
        } catch (exception: NullPointerException) {
            val caughtBreadcrumb =
                "Caught non-fatal ${exception::class.java.simpleName}; recording via Crashlytics.recordException()"
            crashlytics.log(caughtBreadcrumb)
            crashlytics.recordException(exception)

            val preview = exception.stackTraceToString()
                .lineSequence()
                .take(8)
                .joinToString(separator = "\n")

            NonFatalReportResult(
                exceptionType = exception::class.java.name,
                message = exception.message ?: "NullPointerException",
                timestampUtc = context.timestampUtc,
                context = context,
                customKeysSnapshot = keys,
                breadcrumbs = breadcrumbs + caughtBreadcrumb,
                stackTracePreview = preview
            )
        }
    }

    private fun applyContextToCrashlytics(
        keys: Map<String, String>,
        breadcrumbs: List<String>
    ) {
        crashlytics.setCustomKeys {
            keys.forEach { (k, v) -> key(k, v) }
        }
        breadcrumbs.forEach { message ->
            crashlytics.log(message)
        }
    }

    private fun buildCustomKeys(
        context: CrashContext,
        exceptionMode: String
    ): Map<String, String> = linkedMapOf(
        "exception_mode" to exceptionMode,
        "crash_scenario" to context.scenarioName,
        "screen_name" to context.screenName,
        "last_user_action" to context.lastUserAction,
        "session_id" to context.sessionId,
        "attempt_number" to context.attemptNumber.toString(),
        "triggered_at_utc" to context.timestampUtc,
        "app_build_type" to BuildConfig.BUILD_TYPE,
        "debug_note" to context.customNote.ifBlank { "none" }
    )

    private fun buildBreadcrumbs(
        context: CrashContext,
        isFatal: Boolean
    ): List<String> = listOf(
        "[${context.timestampUtc}] Screen=${context.screenName} Action=${context.lastUserAction}",
        "Session=${context.sessionId} Attempt=#${context.attemptNumber} Mode=${if (isFatal) "FATAL" else "NON_FATAL"}",
        "DebugNote=${context.customNote.ifBlank { "none" }}"
    )

    private fun simulateFatalProfileLookup(
        uninitializedProfileName: String?,
        context: CrashContext
    ): Nothing {
        val length = uninitializedProfileName?.length
            ?: throw NullPointerException(
                "Intentional fatal NullPointerException in simulateFatalProfileLookup " +
                    "[session=${context.sessionId}, attempt=${context.attemptNumber}, note=${context.customNote}]"
            )
        throw IllegalStateException("Unreachable profile length=$length")
    }

    private fun simulateNonFatalConfigRead(
        missingConfigToken: String?,
        context: CrashContext
    ): Int {
        return missingConfigToken?.length
            ?: throw NullPointerException(
                "Intentional non-fatal NullPointerException in simulateNonFatalConfigRead " +
                    "[session=${context.sessionId}, attempt=${context.attemptNumber}, note=${context.customNote}]"
            )
    }
}

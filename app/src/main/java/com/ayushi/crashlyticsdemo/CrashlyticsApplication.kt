package com.ayushi.crashlyticsdemo

import android.app.Application
import android.os.Build
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.crashlytics.setCustomKeys
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Application entry point that initializes Firebase Crashlytics collection
 * and attaches baseline environment metadata for every session.
 */
class CrashlyticsApplication : Application() {

    lateinit var sessionId: String
        private set

    override fun onCreate() {
        super.onCreate()
        sessionId = "sess-${UUID.randomUUID().toString().take(8)}"

        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.isCrashlyticsCollectionEnabled = true
        crashlytics.setUserId("qa-$sessionId")

        val startedAtUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

        crashlytics.setCustomKeys {
            key("session_id", sessionId)
            key("app_version", BuildConfig.VERSION_NAME)
            key("app_build_type", BuildConfig.BUILD_TYPE)
            key("device_manufacturer", Build.MANUFACTURER)
            key("device_model", Build.MODEL)
            key("android_sdk_int", Build.VERSION.SDK_INT)
            key("session_started_utc", startedAtUtc)
        }

        crashlytics.log("Application started: session=$sessionId build=${BuildConfig.BUILD_TYPE}")
    }
}

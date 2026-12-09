package com.ayushi.crashlyticsdemo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ayushi.crashlyticsdemo.crash.NonFatalReportResult
import com.ayushi.crashlyticsdemo.ui.theme.EmeraldContainer
import com.ayushi.crashlyticsdemo.ui.theme.EmeraldOnContainer
import com.ayushi.crashlyticsdemo.ui.theme.EmeraldSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrashTestScreen(
    uiState: CrashTestUiState,
    onDebugNoteChanged: (String) -> Unit,
    onGenerateFatalCrash: () -> Unit,
    onGenerateNonFatalException: () -> Unit,
    onCheckAndSendUnsentReports: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Firebase Crashlytics Demo",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "v${uiState.appVersion} (${uiState.buildType})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    CrashlyticsStatusBadge(
                        modifier = Modifier.padding(end = 12.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.didCrashOnPreviousExecution) {
                PreviousCrashBanner()
            }

            uiState.statusBannerMessage?.let { statusMessage ->
                StatusConfirmationBanner(message = statusMessage)
            }

            SessionContextCard(
                uiState = uiState,
                onDebugNoteChanged = onDebugNoteChanged
            )

            ExceptionActionsCard(
                onGenerateFatalCrash = onGenerateFatalCrash,
                onGenerateNonFatalException = onGenerateNonFatalException,
                onCheckAndSendUnsentReports = onCheckAndSendUnsentReports
            )

            uiState.lastNonFatalReport?.let { report ->
                NonFatalDiagnosticCard(report = report)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CrashlyticsStatusBadge(modifier: Modifier = Modifier) {
    Surface(
        color = EmeraldContainer,
        contentColor = EmeraldOnContainer,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = EmeraldSuccess,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Crashlytics Enabled",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun PreviousCrashBanner() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = "Previous crash detected",
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Previous Fatal Crash Detected",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Crashlytics detected an uncaught crash from the previous launch. " +
                        "Re-launching allows the SDK to upload the fatal report to Firebase.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun StatusConfirmationBanner(message: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = EmeraldContainer,
            contentColor = EmeraldOnContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Success",
                tint = EmeraldSuccess
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SessionContextCard(
    uiState: CrashTestUiState,
    onDebugNoteChanged: (String) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Diagnostic Session Context",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Session ID: ${uiState.sessionId}   |   Non-Fatal Attempts: ${uiState.nonFatalAttemptCount}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = uiState.customDebugNote,
                onValueChange = onDebugNoteChanged,
                label = { Text("Custom Crashlytics Debug Note") },
                supportingText = {
                    Text("Attached as custom key 'debug_note' and breadcrumb log before throwing.")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ExceptionActionsCard(
    onGenerateFatalCrash: () -> Unit,
    onGenerateNonFatalException: () -> Unit,
    onCheckAndSendUnsentReports: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Exception Triggers",
                style = MaterialTheme.typography.titleMedium
            )

            Button(
                onClick = onGenerateFatalCrash,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Fatal Crash")
            }
            Text(
                text = "Throws an uncaught NullPointerException to simulate a fatal application crash. " +
                    "Reopen the app to allow Crashlytics to upload the report.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Button(
                onClick = onGenerateNonFatalException,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.BugReport,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Non-Fatal Exception")
            }
            Text(
                text = "Catches a NullPointerException and records it using " +
                    "FirebaseCrashlytics.recordException() without terminating the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = onCheckAndSendUnsentReports,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Flush Unsent Reports")
            }
        }
    }
}

@Composable
private fun NonFatalDiagnosticCard(report: NonFatalReportResult) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Last Recorded Non-Fatal Report",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Exception: ${report.exceptionType}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Timestamp (UTC): ${report.timestampUtc}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Message: ${report.message}",
                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider()

            ExpandableDiagnosticSection(
                title = "Attached Custom Keys (${report.customKeysSnapshot.size})"
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        report.customKeysSnapshot.forEach { (key, value) ->
                            Text(
                                text = "$key = $value",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                    }
                }
            }

            ExpandableDiagnosticSection(
                title = "Breadcrumbs Logged (${report.breadcrumbs.size})"
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        report.breadcrumbs.forEach { line ->
                            Text(
                                text = "• $line",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                    }
                }
            }

            ExpandableDiagnosticSection(
                title = "Stack Trace Preview"
            ) {
                Surface(
                    color = Color(0xFF1A1C22),
                    contentColor = Color(0xFFE4E7EF),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = report.stackTracePreview,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableDiagnosticSection(
    title: String,
    content: @Composable () -> Unit
) {
    var expanded by rememberSaveable(title) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable { expanded = !expanded }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AnimatedVisibility(visible = expanded) {
            content()
        }
    }
}

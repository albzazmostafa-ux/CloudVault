package com.example.cloudvault

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CloudAccount(val name: String, val provider: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CloudVaultApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudVaultApp() {
    val context = LocalContext.current
    val accounts = remember {
        listOf(
            CloudAccount("Account 1", "Not connected"),
            CloudAccount("Account 2", "Not connected"),
            CloudAccount("Account 3", "Not connected"),
            CloudAccount("Account 4", "Not connected")
        )
    }
    val logLines = remember {
        mutableStateListOf("CloudVault diagnostic log", "Application started.")
    }
    var status by remember { mutableStateOf("Ready") }

    fun addLog(message: String) {
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        logLines.add("$stamp | $message")
        Log.i("CloudVault", message)
    }

    val exportLog = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri == null) {
            status = "Export cancelled"
            addLog("Diagnostic log export cancelled")
        } else {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(logLines.joinToString("\n"))
                } ?: error("Could not open selected file")
                status = "Diagnostic log saved"
                addLog("Diagnostic log exported successfully")
            } catch (e: Exception) {
                status = "Export failed: ${e.message}"
                addLog("ERROR exporting log: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }

    MaterialTheme {
        Scaffold(topBar = { TopAppBar(title = { Text("CloudVault") }) }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Your cloud space", style = MaterialTheme.typography.headlineSmall)
                    Text("One place to manage up to four cloud accounts.")
                }
                item {
                    Card {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Cloud, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Cloud accounts", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("Connect a supported provider to begin. Provider quotas and API limits still apply.")
                        }
                    }
                }
                items(accounts) { account ->
                    Card {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Folder, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(account.name, style = MaterialTheme.typography.titleMedium)
                                Text(account.provider, style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedButton(onClick = {
                                addLog("Connect selected for ${account.name}; no provider configured")
                                status = "No provider configured for ${account.name}"
                            }) { Text("Connect") }
                        }
                    }
                }
                item {
                    Text(
                        "CloudVault adds no artificial file-count or file-size cap. Actual limits depend on the selected provider.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                item {
                    Card {
                        Column(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.BugReport, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Diagnostics & error log", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("Status: $status", style = MaterialTheme.typography.bodySmall)
                            Text("Recorded events: ${logLines.size}", style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = {
                                    addLog("User requested diagnostic log export")
                                    exportLog.launch("CloudVault-error-log.txt")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Download error log (.txt)")
                            }
                            Text(
                                "This exports app events. GitHub Actions separately stores the complete build log, including failed builds.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

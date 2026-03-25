package com.example.codesnippetorganizer.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.codesnippetorganizer.ui.viewmodel.SnippetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnippetDetailScreen(
    snippetId: Int,
    viewModel: SnippetViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSnapCode: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val currentSnippet by viewModel.currentSnippet.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val context = LocalContext.current

    var isFullScreen by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(0) } // 0=Code, 1=Preview
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(snippetId) {
        viewModel.loadSnippetById(snippetId)
    }

    BackHandler(enabled = isFullScreen) {
        isFullScreen = false
    }

    // ================= FULLSCREEN =================
    if (isFullScreen) {
        val snippet = currentSnippet ?: return

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(snippet.title.ifEmpty { "Preview" }) },
                    navigationIcon = {
                        IconButton(onClick = { isFullScreen = false }) {
                            Icon(Icons.Default.FullscreenExit, null)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            copyToClipboard(context, snippet.code)
                        }) {
                            Icon(Icons.Default.ContentCopy, null)
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {

                AndroidView(
                    factory = {
                        WebView(it).apply {
                            webViewRef = this
                            settings.javaScriptEnabled = true
                            webViewClient = WebViewClient()
                        }
                    },
                    update = {
                        val html = if (viewMode == 0)
                            buildSimpleCodeHtml(snippet.code)
                        else buildRenderedHtml(snippet.code)

                        it.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FloatingActionButton(onClick = { webViewRef?.zoomIn() }) {
                        Icon(Icons.Default.Add, null)
                    }
                    FloatingActionButton(onClick = { webViewRef?.zoomOut() }) {
                        Icon(Icons.Default.Remove, null)
                    }
                }
            }
        }
        return
    }

    // ================= NORMAL VIEW =================
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(currentSnippet?.title ?: "Loading...")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        if (currentSnippet == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val snippet = currentSnippet!!
        val isHtml = isHtmlCode(snippet.code, snippet.language)

        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ===== TOGGLE =====
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = viewMode == 0,
                    onClick = { viewMode = 0 },
                    label = { Text("Code") }
                )

                if (isHtml) {
                    FilterChip(
                        selected = viewMode == 1,
                        onClick = { viewMode = 1 },
                        label = { Text("Preview") }
                    )
                }
            }

            // ===== CODE CARD =====
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AndroidView(
                    factory = {
                        WebView(it).apply {
                            settings.javaScriptEnabled = true
                            webViewClient = WebViewClient()
                        }
                    },
                    update = {
                        val html = if (viewMode == 0)
                            buildSimpleCodeHtml(snippet.code)
                        else buildRenderedHtml(snippet.code)

                        it.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
            }

            // ===== ACTIONS =====
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                OutlinedButton(
                    onClick = { copyToClipboard(context, snippet.code) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Copy")
                }

                OutlinedButton(
                    onClick = { onNavigateToSnapCode(snippet.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Image, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Snap")
                }

                OutlinedButton(
                    onClick = {
                        context.startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, snippet.code)
                                },
                                "Share"
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Share")
                }
            }

            Divider()

            // ===== AI SECTION =====
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("AI Explanation", fontWeight = FontWeight.Bold)

                if (!isAiLoading && snippet.aiExplanation == null) {
                    TextButton(onClick = {
                        viewModel.generateAiExplanation(snippet.id)
                    }) {
                        Icon(Icons.Default.AutoAwesome, null)
                        Spacer(Modifier.width(4.dp))
                        Text("Generate")
                    }
                }
            }

            if (isAiLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (snippet.aiExplanation != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        snippet.aiExplanation!!,
                        modifier = Modifier.padding(16.dp),
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

// ================= HELPERS =================

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Code", text))
    Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
}

private fun isHtmlCode(code: String, language: String?): Boolean {
    val lang = language?.lowercase() ?: ""
    return lang.contains("html") || code.trim().startsWith("<")
}

private fun buildSimpleCodeHtml(code: String): String {
    val escaped = code
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    return """
        <html>
        <body style="background:#0d1117;color:#c9d1d9;padding:16px;">
        <pre>$escaped</pre>
        </body>
        </html>
    """.trimIndent()
}

private fun buildRenderedHtml(code: String): String {
    return if (code.contains("<html>", true)) code
    else "<html><body>$code</body></html>"
}
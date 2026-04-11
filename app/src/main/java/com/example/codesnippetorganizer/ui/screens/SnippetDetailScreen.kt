package com.example.codesnippetorganizer.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.example.codesnippetorganizer.data.local.SnippetEntity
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
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snippetId) {
        viewModel.loadSnippetById(snippetId)
    }

    BackHandler(enabled = isFullScreen) {
        isFullScreen = false
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Snippet?") },
            text = { Text("Are you sure you want to permanently remove this snippet? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        currentSnippet?.let { viewModel.deleteSnippet(it) }
                        showDeleteDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    // ================= FULLSCREEN =================
    if (isFullScreen) {
        val snippet = currentSnippet ?: return

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(snippet.title.ifEmpty { "Immersive View" }) },
                    navigationIcon = {
                        IconButton(onClick = { isFullScreen = false }) {
                            Icon(Icons.Default.FullscreenExit, null)
                        }
                    },
                    actions = {
                        IconButton(onClick = { copyToClipboard(context, snippet.code) }) {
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
                    SmallFloatingActionButton(onClick = { webViewRef?.zoomIn() }) {
                        Icon(Icons.Default.Add, null)
                    }
                    SmallFloatingActionButton(onClick = { webViewRef?.zoomOut() }) {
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
                title = { Text(currentSnippet?.title ?: "Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                actions = {
                    currentSnippet?.let { snippet ->
                        IconButton(onClick = { viewModel.toggleFavorite(snippet) }) {
                            Icon(
                                if (snippet.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favorite",
                                tint = if (snippet.isFavorite) Color(0xFFFFC107) else LocalContentColor.current
                            )
                        }
                        IconButton(onClick = { onNavigateToEdit(snippet.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { onNavigateToSnapCode(snippet.id) }) {
                            Icon(Icons.Default.Image, contentDescription = "SnapCode")
                        }
                        IconButton(onClick = {
                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, snippet.code)
                            }, "Share Snippet"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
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
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // View Toggle Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = viewMode == 0,
                    onClick = { viewMode = 0 },
                    label = { Text("Code View") },
                    leadingIcon = if (viewMode == 0) { { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) } } else null
                )

                if (isHtml) {
                    FilterChip(
                        selected = viewMode == 1,
                        onClick = { viewMode = 1 },
                        label = { Text("Rendered Output") },
                        leadingIcon = if (viewMode == 1) { { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) } } else null
                    )
                }
            }

            // Code Display Area
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(400.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                AndroidView(
                    factory = {
                        WebView(it).apply {
                            settings.javaScriptEnabled = true
                            webViewClient = WebViewClient()
                            setBackgroundColor(0) // Transparent background
                        }
                    },
                    update = {
                        val html = if (viewMode == 0) buildSimpleCodeHtml(snippet.code)
                        else buildRenderedHtml(snippet.code)
                        it.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Lower Action Bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { copyToClipboard(context, snippet.code) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Copy Code")
                    }
                    OutlinedButton(
                        onClick = { isFullScreen = true },
                        modifier = Modifier.weight(0.5f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Fullscreen, null)
                    }
                }
            }

            // AI Explanation Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("AI Explanation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "Powered by Gemini",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (isAiLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(CircleShape))
                } else if (snippet.aiExplanation != null) {
                    AiExplanationContent(snippet.aiExplanation!!)
                } else {
                    OutlinedButton(
                        onClick = { viewModel.generateAiExplanation(snippet.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Analyze with AI")
                    }
                }
            }
            
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun AiExplanationContent(explanation: String) {
    // Basic formatting for categories
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val text = explanation.trim()
            
            // Heuristic to detect categories and style them
            val categories = listOf("Purpose:", "Structure:", "Suggestions:")
            
            Column {
                text.lines().forEach { line ->
                    val isHeader = categories.any { line.trim().startsWith(it, ignoreCase = true) }
                    if (isHeader) {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

// ================= HELPERS =================

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Code", text))
    Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
}

private fun isHtmlCode(code: String, language: String?): Boolean {
    val lang = language?.lowercase() ?: ""
    return lang.contains("html") || lang.contains("css") || code.trim().startsWith("<")
}

private fun buildSimpleCodeHtml(code: String): String {
    val escaped = code
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    return """
        <!DOCTYPE html>
        <html>
        <head>
            <style>
                body { background: #0d1117; color: #c9d1d9; padding: 20px; font-family: 'Courier New', monospace; font-size: 14px; line-height: 1.5; }
                pre { white-space: pre-wrap; word-wrap: break-word; }
            </style>
        </head>
        <body>
            <pre><code>$escaped</code></pre>
        </body>
        </html>
    """.trimIndent()
}

private fun buildRenderedHtml(code: String): String {
    return if (code.lowercase().contains("<html")) code
    else """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>body { font-family: sans-serif; padding: 16px; }</style>
        </head>
        <body>$code</body>
        </html>
    """.trimIndent()
}

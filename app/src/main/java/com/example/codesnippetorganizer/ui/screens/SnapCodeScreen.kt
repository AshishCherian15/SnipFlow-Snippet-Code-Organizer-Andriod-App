package com.example.codesnippetorganizer.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codesnippetorganizer.data.local.SnippetEntity
import java.io.File
import java.io.FileOutputStream

fun generateCodeBitmap(snippet: SnippetEntity): Bitmap {
    val bgColor = android.graphics.Color.parseColor("#1E1E1E")
    val headerColor = android.graphics.Color.parseColor("#252526")
    val textColor = android.graphics.Color.parseColor("#D4D4D4")
    val keywordColor = android.graphics.Color.parseColor("#CC7832")
    val stringColor = android.graphics.Color.parseColor("#6A8759")
    val commentColor = android.graphics.Color.parseColor("#608B4E")
    val accentColor = android.graphics.Color.parseColor("#569CD6")

    val lines = snippet.code.lines()
    val textSize = 28f
    val lineHeight = textSize * 1.6f
    val padding = 48f
    val headerHeight = 80f
    val footerHeight = 40f

    val paint = Paint().apply {
        this.textSize = textSize
        typeface = Typeface.MONOSPACE
        isAntiAlias = true
    }

    val maxLineWidth = lines.maxOfOrNull { line -> paint.measureText(line) } ?: 400f
    val bitmapWidth = (maxLineWidth + padding * 2 + 60f).toInt().coerceAtLeast(600)  // line number space
    val bitmapHeight = (lines.size * lineHeight + headerHeight + footerHeight + padding * 2).toInt()

    val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Background
    canvas.drawColor(bgColor)

    // Header bar
    val headerPaint = Paint().apply { color = headerColor }
    canvas.drawRect(0f, 0f, bitmapWidth.toFloat(), headerHeight, headerPaint)

    // Traffic lights
    val dotPaint = Paint().apply { isAntiAlias = true; style = Paint.Style.FILL }
    dotPaint.color = android.graphics.Color.parseColor("#FF5F57")
    canvas.drawCircle(padding, headerHeight / 2, 10f, dotPaint)
    dotPaint.color = android.graphics.Color.parseColor("#FEBC2E")
    canvas.drawCircle(padding + 28f, headerHeight / 2, 10f, dotPaint)
    dotPaint.color = android.graphics.Color.parseColor("#28C840")
    canvas.drawCircle(padding + 56f, headerHeight / 2, 10f, dotPaint)

    // Title in header
    val titlePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#CCCCCC")
        this.textSize = textSize * 0.75f
        typeface = Typeface.DEFAULT_BOLD
        isAntiAlias = true
    }
    val snippetTitle = snippet.title.ifEmpty { "snippet.${snippet.language?.lowercase() ?: "txt"}" }
    canvas.drawText(snippetTitle, bitmapWidth / 2f - titlePaint.measureText(snippetTitle) / 2f, headerHeight * 0.65f, titlePaint)

    // Code lines
    lines.forEachIndexed { index, line ->
        val y = headerHeight + padding + index * lineHeight + textSize

        // Line numbers
        val lineNumPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#6B737C")
            this.textSize = textSize * 0.85f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        canvas.drawText("${index + 1}", padding, y, lineNumPaint)

        // Actual code text - basic keyword coloring
        val codePaint = Paint().apply {
            color = textColor
            this.textSize = textSize
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }

        val codeX = padding + 60f

        // Keyword detection (very basic inline)
        val keywords = listOf("val", "var", "fun", "class", "import", "package", "if", "else", "for", "while", "return", "object", "interface", "when", "is", "in", "null")
        val isKeywordLine = keywords.any { kw -> " $line ".contains(" $kw ") || line.trimStart().startsWith(kw + " ") }
        val isCommentLine = line.trimStart().startsWith("//") || line.trimStart().startsWith("/*") || line.trimStart().startsWith("*")
        val isStringLine = line.contains("\"")

        codePaint.color = when {
            isCommentLine -> commentColor
            else -> textColor
        }
        canvas.drawText(line, codeX, y, codePaint)
    }

    // Footer: language badge
    val footerPaint = Paint().apply { color = headerColor }
    canvas.drawRect(0f, bitmapHeight - footerHeight, bitmapWidth.toFloat(), bitmapHeight.toFloat(), footerPaint)
    val langPaint = Paint().apply {
        color = accentColor
        this.textSize = textSize * 0.7f
        typeface = Typeface.DEFAULT_BOLD
        isAntiAlias = true
    }
    val langText = snippet.language ?: "Code"
    canvas.drawText(langText, bitmapWidth - langPaint.measureText(langText) - padding, bitmapHeight - footerHeight / 3f, langPaint)

    return bitmap
}

fun saveAndShareBitmap(context: Context, bitmap: Bitmap, snippet: SnippetEntity) {
    try {
        val fileName = "snippet_${snippet.title.replace(" ", "_").take(20)}_${System.currentTimeMillis()}.png"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CodeSnippets")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { imageUri ->
                context.contentResolver.openOutputStream(imageUri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                shareImageUri(context, imageUri, snippet)
            }
        } else {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "CodeSnippets")
            dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val uri = Uri.fromFile(file)
            shareImageUri(context, uri, snippet)
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Could not save image: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun shareImageUri(context: Context, uri: Uri, snippet: SnippetEntity) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "Check out this code snippet: ${snippet.title}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share SnapCode Image"))
}

fun exportSnippetAsText(context: Context, snippet: SnippetEntity) {
    val text = buildString {
        appendLine("=".repeat(50))
        appendLine("Title: ${snippet.title.ifEmpty { "Untitled" }}")
        appendLine("Language: ${snippet.language ?: "N/A"}")
        appendLine("Tags: ${snippet.tags ?: "N/A"}")
        appendLine("=".repeat(50))
        appendLine()
        appendLine(snippet.code)
        appendLine()
        snippet.aiExplanation?.let {
            appendLine("--- AI Explanation ---")
            appendLine(it)
        }
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Code Snippet: ${snippet.title}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Export Snippet"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnapCodeScreen(
    snippet: SnippetEntity,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    val bgOptions = listOf(
        "Dark IDE" to Color(0xFF1E1E1E),
        "Monokai" to Color(0xFF272822),
        "Solarized" to Color(0xFF002B36),
        "Ocean" to Color(0xFF1B2B34),
        "Purple" to Color(0xFF2D1B69)
    )
    var selectedBgIdx by remember { mutableStateOf(0) }
    var isGenerating by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SnapCode", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier.padding(paddingVals).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // Code Preview Card (simulated)
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(240.dp),
                colors = CardDefaults.cardColors(containerColor = bgOptions[selectedBgIdx].second)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Traffic lights
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = androidx.compose.foundation.shape.CircleShape, color = Color(0xFFFF5F57), modifier = Modifier.size(10.dp)) {}
                        Surface(shape = androidx.compose.foundation.shape.CircleShape, color = Color(0xFFFEBC2E), modifier = Modifier.size(10.dp)) {}
                        Surface(shape = androidx.compose.foundation.shape.CircleShape, color = Color(0xFF28C840), modifier = Modifier.size(10.dp)) {}
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = snippet.code.lines().take(8).joinToString("\n"),
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = Color(0xFFD4D4D4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    )
                }
            }

            // Background options
            Text("Theme", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                bgOptions.forEachIndexed { idx, (name, color) ->
                    FilterChip(
                        selected = selectedBgIdx == idx,
                        onClick = { selectedBgIdx = idx },
                        label = { Text(name) },
                        leadingIcon = {
                            Surface(shape = androidx.compose.foundation.shape.CircleShape, color = color, modifier = Modifier.size(12.dp)) {}
                        }
                    )
                }
            }

            Divider()

            // Action buttons
            Button(
                onClick = {
                    isGenerating = true
                    val bitmap = generateCodeBitmap(snippet)
                    saveAndShareBitmap(context, bitmap, snippet)
                    isGenerating = false
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Default.Image, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate & Share as Image", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { exportSnippetAsText(context, snippet) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.FileUpload, null)
                Spacer(Modifier.width(8.dp))
                Text("Export as Text / Copy")
            }

            OutlinedButton(
                onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, snippet.code)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Code"))
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Code, null)
                Spacer(Modifier.width(8.dp))
                Text("Share Raw Code")
            }
        }
    }
}

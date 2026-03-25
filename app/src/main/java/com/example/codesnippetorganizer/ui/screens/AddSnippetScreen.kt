package com.example.codesnippetorganizer.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codesnippetorganizer.data.local.SnippetEntity
import com.example.codesnippetorganizer.ui.viewmodel.SnippetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSnippetScreen(
    viewModel: SnippetViewModel,
    snippetId: Int? = null,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // Load snippet for editing
    LaunchedEffect(snippetId) {
        if (snippetId != null) {
            viewModel.loadSnippetById(snippetId)
        }
    }

    val currentSnippet by viewModel.currentSnippet.collectAsState()
    var hasLoadedEditData by remember { mutableStateOf(false) }

    LaunchedEffect(currentSnippet, snippetId) {
        if (snippetId != null && currentSnippet != null && !hasLoadedEditData) {
            currentSnippet?.let {
                title = it.title
                code = it.code
                language = it.language ?: ""
                tags = it.tags ?: ""
                description = it.description ?: ""
                hasLoadedEditData = true
            }
        }
    }

    val languages = listOf(
        "Kotlin", "Java", "Python", "JavaScript", "TypeScript",
        "C++", "C", "Swift", "Dart", "Go", "Rust",
        "HTML", "CSS", "SQL", "Ruby", "PHP",
        "Shell", "XML", "JSON", "YAML", "Markdown",
        "R", "Scala", "Lua", "Perl"
    )
    // Multi-language support: allow combinations
    val multiLanguages = listOf(
        "HTML + CSS", "HTML + CSS + JS", "Kotlin + XML", "Python + SQL"
    )

    var languageMenuExpanded by remember { mutableStateOf(false) }
    var showCustomLangField by remember { mutableStateOf(false) }
    var customLanguage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (snippetId != null) "Edit Snippet" else "New Snippet", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isNotBlank() || code.isNotBlank()) {
                                val finalLang = if (showCustomLangField && customLanguage.isNotBlank()) {
                                    customLanguage.trim()
                                } else {
                                    language.ifBlank { null }
                                }
                                val s = SnippetEntity(
                                    id = if (snippetId != null) (currentSnippet?.id ?: 0) else 0,
                                    title = title.trim(),
                                    code = code,
                                    language = finalLang,
                                    tags = tags.ifBlank { null },
                                    description = description.ifBlank { null },
                                    isFavorite = currentSnippet?.isFavorite ?: false,
                                    aiExplanation = currentSnippet?.aiExplanation,
                                    timestamp = currentSnippet?.timestamp ?: System.currentTimeMillis()
                                )
                                if (snippetId != null) {
                                    viewModel.updateSnippet(s)
                                } else {
                                    viewModel.insertSnippet(s)
                                }
                                onNavigateBack()
                            }
                        },
                        enabled = title.isNotBlank() || code.isNotBlank()
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .padding(paddingVals)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Info Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Snippet Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        placeholder = { Text("e.g. Center a Div") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) }
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (Optional)") },
                        placeholder = { Text("What does this snippet do?") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2,
                        maxLines = 4
                    )
                }
            }

            // Categorization Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Categorization",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Language dropdown
                    ExposedDropdownMenuBox(
                        expanded = languageMenuExpanded,
                        onExpandedChange = { languageMenuExpanded = !languageMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = if (showCustomLangField) customLanguage else language,
                            onValueChange = {
                                if (showCustomLangField) customLanguage = it
                                else language = it
                            },
                            label = { Text("Language") },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageMenuExpanded) },
                            leadingIcon = { Icon(Icons.Default.Code, null, tint = MaterialTheme.colorScheme.primary) },
                            singleLine = true,
                            readOnly = !showCustomLangField
                        )
                        ExposedDropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false }
                        ) {
                            // Regular single languages
                            Text(
                                "  Single Language",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            languages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang) },
                                    onClick = {
                                        language = lang
                                        showCustomLangField = false
                                        customLanguage = ""
                                        languageMenuExpanded = false
                                    }
                                )
                            }

                            Divider(Modifier.padding(vertical = 4.dp))

                            // Multi-language presets
                            Text(
                                "  Multi-Language",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            multiLanguages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang) },
                                    leadingIcon = { Icon(Icons.Default.Layers, null, Modifier.size(18.dp)) },
                                    onClick = {
                                        language = lang
                                        showCustomLangField = false
                                        customLanguage = ""
                                        languageMenuExpanded = false
                                    }
                                )
                            }

                            Divider(Modifier.padding(vertical = 4.dp))

                            // Other - custom input
                            DropdownMenuItem(
                                text = { Text("Other (Type custom)") },
                                leadingIcon = { Icon(Icons.Default.Settings, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.tertiary) },
                                onClick = {
                                    showCustomLangField = true
                                    language = ""
                                    languageMenuExpanded = false
                                }
                            )
                        }
                    }

                    // Show info text for custom language input
                    AnimatedVisibility(visible = showCustomLangField) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Info, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                            Text(
                                "Type your custom language(s). Use '+' for multiple (e.g. Python + SQL)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Tags (comma separated)") },
                        placeholder = { Text("e.g. ui, networking, layout") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.List, null, tint = MaterialTheme.colorScheme.primary) }
                    )
                }
            }

            // Code Editor Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Code, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Code Editor",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "${code.lines().size} lines",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            // Code TextField
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                placeholder = { Text("Paste or type your code here...", fontFamily = FontFamily.Monospace) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 500.dp),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

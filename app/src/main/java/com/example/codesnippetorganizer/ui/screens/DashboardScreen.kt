package com.example.codesnippetorganizer.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codesnippetorganizer.data.local.SnippetEntity
import com.example.codesnippetorganizer.ui.viewmodel.FilterMode
import com.example.codesnippetorganizer.ui.viewmodel.SnippetViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SnippetViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCollections: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val snippets by viewModel.snippets.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterMode by viewModel.filterMode.collectAsState()
    val profileName by viewModel.profileName.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                // Drawer Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    profileName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            profileName,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "${snippets.size} snippets saved",
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Dashboard") },
                    selected = filterMode == FilterMode.ALL,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.setFilterMode(FilterMode.ALL)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Folder, null) },
                    label = { Text("Collections") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToCollections() }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Star, null) },
                    label = { Text("Favorites") },
                    selected = filterMode == FilterMode.FAVORITES,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.setFilterMode(FilterMode.FAVORITES)
                    }
                )

                Divider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToProfile() }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text("Settings") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToSettings() }
                )
                
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Info, null) },
                    label = { Text("About SnipFlow") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToAbout() }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                if (filterMode == FilterMode.FAVORITES) "Favorites" else "My Library",
                                fontWeight = FontWeight.Bold
                            )
                            AnimatedVisibility(visible = snippets.isNotEmpty()) {
                                Text(
                                    "${snippets.size} snippets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToProfile) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        profileName.take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToAdd,
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("New Snippet") },
                    shape = RoundedCornerShape(16.dp)
                )
            }
        ) { paddingVals ->
            Column(modifier = Modifier.padding(paddingVals).fillMaxSize()) {
                // Search Bar
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = { Text("Search snippets, tags, language...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        AnimatedVisibility(visible = searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, null)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                // Filter Chips Row
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filterMode == FilterMode.ALL,
                            onClick = { viewModel.setFilterMode(FilterMode.ALL) },
                            label = { Text("All (${snippets.size})") },
                            leadingIcon = if (filterMode == FilterMode.ALL) {
                                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterMode == FilterMode.FAVORITES,
                            onClick = { viewModel.setFilterMode(FilterMode.FAVORITES) },
                            label = { Text("⭐ Favorites") },
                            leadingIcon = if (filterMode == FilterMode.FAVORITES) {
                                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onNavigateToCollections() },
                            label = { Text("\uD83D\uDCC2 Collections") }
                        )
                    }
                }

                // Content
                if (snippets.isEmpty()) {
                    EmptyState(filterMode = filterMode, onAdd = onNavigateToAdd)
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(snippets, key = { it.id }) { snippet ->
                            SnippetCard(
                                snippet = snippet,
                                onClick = { onNavigateToDetail(snippet.id) },
                                onToggleFavorite = { viewModel.toggleFavorite(snippet) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(filterMode: FilterMode, onAdd: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.size(100.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (filterMode == FilterMode.FAVORITES) Icons.Default.Star else Icons.Default.Code,
                        contentDescription = null,
                        modifier = Modifier.size(52.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                if (filterMode == FilterMode.FAVORITES) "No Favorites Yet" else "Your Library is Empty",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                if (filterMode == FilterMode.FAVORITES)
                    "Tap the ⭐ star icon on any snippet to save it here for quick access."
                else
                    "Tap the button below to save your first code snippet!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            if (filterMode == FilterMode.ALL) {
                Button(onClick = onAdd, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add First Snippet")
                }
            }
        }
    }
}

@Composable
fun SnippetCard(snippet: SnippetEntity, onClick: () -> Unit, onToggleFavorite: () -> Unit) {
    val languageColors = mapOf(
        "Kotlin" to Color(0xFF7F52FF), "Java" to Color(0xFFED8B00),
        "Python" to Color(0xFF3572A5), "JavaScript" to Color(0xFFF7DF1E),
        "TypeScript" to Color(0xFF3178C6), "C++" to Color(0xFF00599C),
        "Swift" to Color(0xFFFA7343), "Dart" to Color(0xFF0175C2),
        "Go" to Color(0xFF00ACD7), "Rust" to Color(0xFFDEA584),
        "SQL" to Color(0xFF336791), "HTML" to Color(0xFFE34F26),
        "CSS" to Color(0xFF1572B6)
    )
    val langColor = languageColors[snippet.language] ?: MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier.fillMaxWidth().shadow(
            elevation = 4.dp,
            shape = RoundedCornerShape(16.dp),
            ambientColor = langColor.copy(alpha = 0.2f),
            spotColor = langColor.copy(alpha = 0.4f)
        ).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            if (snippet.language != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(
                            Brush.horizontalGradient(listOf(langColor, langColor.copy(alpha = 0.2f))),
                            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                        )
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = snippet.title.ifEmpty { "Untitled Snippet" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        snippet.description?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (snippet.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Toggle Favorite",
                            tint = if (snippet.isFavorite) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }

                if (snippet.code.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = snippet.code.lines().take(2).joinToString("\n"),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    snippet.language?.let {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = langColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                it,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = langColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    snippet.tags?.split(",")?.take(2)?.forEach { tag ->
                        if (tag.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                            ) {
                                Text(
                                    "#${tag.trim()}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (snippet.aiExplanation != null) {
                        Icon(
                            Icons.Default.AutoAwesome, 
                            null, 
                            Modifier.size(16.dp), 
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

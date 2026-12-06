@file:OptIn(ExperimentalMaterial3Api::class)

package com.ansiklopedi.turkiye.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(vm: LibraryViewModel, nav: NavHostController, bookId: String?) {
    val books by vm.books.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<SearchHit>>(emptyList()) }
    val byId = remember(books) { books.associateBy { it.id } }

    LaunchedEffect(query) {
        delay(300)
        hits = vm.search(query, bookId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        placeholder = { Text(if (bookId != null) "Bu kitapta ara…" else "Tüm kitaplarda ara…") },
                        colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.background, unfocusedContainerColor = MaterialTheme.colorScheme.background),
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { pad ->
        LazyColumn(Modifier.padding(pad), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (query.trim().length >= 2 && hits.isEmpty()) item { Text("Sonuç bulunamadı.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(hits) { h ->
                Card(onClick = { nav.navigate("reader/${h.bookId}/${h.chapterIdx}/${h.itemIdx}") }) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${byId[h.bookId]?.title ?: h.bookId} · ${h.chapterTitle}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, maxLines = 2)
                        Spacer(Modifier.height(4.dp))
                        Text("…${h.snippet}…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

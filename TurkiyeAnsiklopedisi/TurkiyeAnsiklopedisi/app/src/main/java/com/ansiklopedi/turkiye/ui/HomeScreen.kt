@file:OptIn(ExperimentalMaterial3Api::class)

package com.ansiklopedi.turkiye.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansiklopedi.turkiye.data.BookEntity
import com.ansiklopedi.turkiye.data.ProgressEntity

@Composable
fun HomeScreen(vm: LibraryViewModel, nav: NavHostController) {
    val books by vm.books.collectAsState()
    val progress by vm.progress.collectAsState()
    val favs by vm.favorites.collectAsState()
    val history by vm.history.collectAsState()
    val marks by vm.bookmarks.collectAsState()
    val ready by vm.ready.collectAsState()
    val msg by vm.message.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val snack = remember { SnackbarHostState() }
    val byId = remember(books) { books.associateBy { it.id } }

    LaunchedEffect(msg) { msg?.let { snack.showSnackbar(it); vm.clearMessage() } }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importFrom(uri)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            TopAppBar(
                title = { Text("Türkiye Ansiklopedisi", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    IconButton({ nav.navigate("search") }) { Icon(Icons.Filled.Search, "Ara") }
                    IconButton({ vm.settings.setDark(!vm.settings.dark) }) {
                        Icon(if (vm.settings.dark) Icons.Filled.LightMode else Icons.Filled.DarkMode, "Tema")
                    }
                    IconButton({ picker.launch(arrayOf("text/plain", "*/*")) }) { Icon(Icons.Filled.Add, "Kitap paketi ekle") }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                listOf(
                    "Kitaplık" to Icons.Filled.AutoStories,
                    "Favoriler" to Icons.Filled.Favorite,
                    "Geçmiş" to Icons.Filled.History,
                    "Yer imleri" to Icons.Filled.Bookmark,
                ).forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icon, null) }, label = { Text(label) })
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> LibraryTab(books, progress, ready, byId, nav)
                1 -> BookList(
                    list = books.filter { it.id in favs },
                    empty = "Henüz favori kitap yok. Kitap sayfasındaki ♥ simgesiyle ekleyebilirsin.",
                    nav = nav,
                )
                2 -> BookList(
                    list = history.mapNotNull { byId[it.bookId] },
                    empty = "Okuma geçmişin burada görünecek.",
                    nav = nav,
                )
                else -> BookmarksTab(vm, marks, byId, nav)
            }
        }
    }
}

@Composable
private fun LibraryTab(
    books: List<BookEntity>, progress: List<ProgressEntity>, ready: Boolean,
    byId: Map<String, BookEntity>, nav: NavHostController,
) {
    val last = progress.firstOrNull { byId.containsKey(it.bookId) }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (last != null) {
            val b = byId.getValue(last.bookId)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    onClick = { nav.navigate("reader/${b.id}/${last.chapterIdx}/${last.itemIdx}") },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Kaldığın yerden devam et", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.height(4.dp))
                        Text(b.title, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Bölüm ${last.chapterIdx + 1}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Kategoriler", style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
        }
        if (!ready && books.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) { CircularProgressIndicator() }
            }
        }
        items(Categories.all, key = { it.id }) { cat ->
            val n = books.count { it.category == cat.id }
            Box(Modifier.clickable { nav.navigate("category/${cat.id}") }) {
                BookCover(cat.title, if (n > 0) "$n kitap" else "Hazırlanıyor", cat.color, cat.icon, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun BookList(list: List<BookEntity>, empty: String, nav: NavHostController) {
    if (list.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
            Text(empty, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(list, key = { it.id }) { BookRow(it) { nav.navigate("book/${it.id}") } }
        }
    }
}

@Composable
private fun BookmarksTab(vm: LibraryViewModel, marks: List<com.ansiklopedi.turkiye.data.BookmarkEntity>, byId: Map<String, BookEntity>, nav: NavHostController) {
    if (marks.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
            Text("Okurken üstteki yer imi simgesine dokunarak işaret koyabilirsin.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(marks, key = { it.id }) { m ->
            Card(onClick = { nav.navigate("reader/${m.bookId}/${m.chapterIdx}/${m.itemIdx}") }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(byId[m.bookId]?.title ?: m.bookId, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(m.label, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                    }
                    IconButton({ vm.deleteBookmark(m.id) }) { Icon(Icons.Filled.Delete, "Sil") }
                }
            }
        }
    }
}

@Composable
fun BookRow(b: BookEntity, onClick: () -> Unit) {
    val cat = Categories.byId(b.category)
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        BookCover(b.title, b.subtitle, parseColor(b.colorHex), cat?.icon ?: Icons.Filled.AutoStories, Modifier.width(84.dp))
        Column(Modifier.weight(1f).align(Alignment.CenterVertically)) {
            Text(b.title, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
            if (b.subtitle.isNotBlank()) Text(b.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(b.summary, style = MaterialTheme.typography.bodySmall, maxLines = 3, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

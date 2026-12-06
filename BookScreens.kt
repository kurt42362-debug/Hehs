@file:OptIn(ExperimentalMaterial3Api::class)

package com.ansiklopedi.turkiye.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansiklopedi.turkiye.data.TocItem

@Composable
fun CategoryScreen(vm: LibraryViewModel, nav: NavHostController, catId: String) {
    val books by vm.books.collectAsState()
    val cat = Categories.byId(catId)
    val list = books.filter { it.category == catId }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(cat?.title ?: "Kategori", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            BookList(
                list = list,
                empty = "Bu kategorinin içerik paketi henüz hazırlanıyor. Yeni paketler uygulamaya sağ üstteki + düğmesiyle veya assets/books klasörüne eklenerek yüklenir.",
                nav = nav,
            )
        }
    }
}

@Composable
fun BookDetailScreen(vm: LibraryViewModel, nav: NavHostController, bookId: String) {
    val book by remember(bookId) { vm.book(bookId) }.collectAsState(initial = null)
    val toc by remember(bookId) { vm.toc(bookId) }.collectAsState(initial = emptyList<TocItem>())
    val progress by vm.progress.collectAsState()
    val favs by vm.favorites.collectAsState()
    val b = book
    val p = progress.firstOrNull { it.bookId == bookId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") } },
                actions = {
                    IconButton({ nav.navigate("search?book=$bookId") }) { Icon(Icons.Filled.Search, "Kitapta ara") }
                    IconButton({ vm.toggleFavorite(bookId) }) {
                        Icon(if (bookId in favs) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favori")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { pad ->
        if (b == null) { Box(Modifier.padding(pad).fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }; return@Scaffold }
        LazyColumn(Modifier.padding(pad), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
            item {
                BookRow(b) {}
                Spacer(Modifier.height(16.dp))
                Text(b.summary, style = MaterialTheme.typography.bodyLarge, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(8.dp))
                Text("Son güncelleme: ${b.lastUpdated}  ·  Paket sürümü ${b.version}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (p != null) nav.navigate("reader/$bookId/${p.chapterIdx}/${p.itemIdx}")
                        else nav.navigate("reader/$bookId/0/0")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.AutoStories, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (p != null) "Devam et (Bölüm ${p.chapterIdx + 1})" else "Okumaya başla")
                }
                val mk = vm.settings.marker(bookId)
                if (mk != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { nav.navigate("reader/$bookId/${mk.first}/${mk.second}") },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("📍 İşaretli yerden devam et (Bölüm ${mk.first + 1})") }
                }
                Spacer(Modifier.height(20.dp))
                Text("İçindekiler", style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
            }
            items(toc, key = { it.idx }) { t ->
                Column(Modifier.fillMaxWidth().clickable { nav.navigate("reader/$bookId/${t.idx}/0") }.padding(vertical = 12.dp)) {
                    Text("${t.idx + 1}. ${t.title}", style = MaterialTheme.typography.bodyLarge)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            }
            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Not: Metinler derleme niteliğindedir; kesin bilgi için her bölümün sonundaki kaynakçaya başvurun. Güncel (ekonomi, siyaset vb.) bilgilerde güncelleme tarihine dikkat edin.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

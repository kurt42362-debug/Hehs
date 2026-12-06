@file:OptIn(ExperimentalMaterial3Api::class)

package com.ansiklopedi.turkiye.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.ansiklopedi.turkiye.data.BookEntity
import com.ansiklopedi.turkiye.data.ChapterEntity
import com.ansiklopedi.turkiye.data.TocItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private const val CHARS_PER_PAGE = 1500

@Composable
fun ReaderScreen(vm: LibraryViewModel, bookId: String, chapterIdx: Int, startItem: Int, nav: NavHostController) {
    val book by remember(bookId) { vm.book(bookId) }.collectAsState(initial = null)
    val toc by remember(bookId) { vm.toc(bookId) }.collectAsState(initial = emptyList<TocItem>())
    var chapter by remember(bookId, chapterIdx) { mutableStateOf<ChapterEntity?>(null) }

    LaunchedEffect(bookId, chapterIdx) {
        chapter = vm.chapter(bookId, chapterIdx)
        vm.recordOpen(bookId, chapterIdx)
    }
    val ch = chapter
    if (ch == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), Alignment.Center) { CircularProgressIndicator() }
    } else {
        ReaderBody(vm, book, ch, toc, startItem, nav)
    }
}

@Composable
private fun ReaderBody(
    vm: LibraryViewModel, book: BookEntity?, ch: ChapterEntity, toc: List<TocItem>,
    startItem: Int, nav: NavHostController,
) {
    val paragraphs = remember(ch) { ch.body.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() } }
    val sources = remember(ch) { ch.sources.split("\n").filter { it.isNotBlank() } }
    val n = paragraphs.size
    val lastItem = n + 1 // 0 = başlık, 1..n = paragraflar, n+1 = kaynakça + gezinme

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startItem.coerceIn(0, lastItem))
    val idx by remember { derivedStateOf { listState.firstVisibleItemIndex } }

    // Sayfa numarası tahmini: karakter sayısına göre
    val prefix = remember(paragraphs) {
        val a = IntArray(n + 2)
        var run = 0
        for (k in 1..n) { a[k] = run; run += paragraphs[k - 1].length }
        a[n + 1] = run
        a
    }
    val pages = prefix[n + 1] / CHARS_PER_PAGE + 1
    val page = prefix[idx.coerceIn(0, n + 1)] / CHARS_PER_PAGE + 1
    val percent = idx * 100 / lastItem.coerceAtLeast(1)

    // Kaldığım yeri kaydet
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collectLatest {
            delay(500)
            vm.saveProgress(ch.bookId, ch.idx, it)
        }
    }
    DisposableEffect(ch) {
        onDispose { vm.saveProgress(ch.bookId, ch.idx, listState.firstVisibleItemIndex) }
    }

    var showToc by remember { mutableStateOf(false) }
    var showFont by remember { mutableStateOf(false) }
    val snack = remember { SnackbarHostState() }
    val msg by vm.message.collectAsState()
    LaunchedEffect(msg) { msg?.let { snack.showSnackbar(it); vm.clearMessage() } }

    fun openChapter(i: Int) {
        nav.navigate("reader/${ch.bookId}/$i/0") { popUpTo("reader/{id}/{ch}/{p}") { inclusive = true } }
    }

    val font = vm.settings.fontSize
    val accent = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            TopAppBar(
                title = { Text(book?.title ?: "", maxLines = 1, style = MaterialTheme.typography.titleSmall) },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") } },
                actions = {
                    IconButton({ nav.navigate("search?book=${ch.bookId}") }) { Icon(Icons.Filled.Search, "Ara") }
                    IconButton({
                        val snippet = paragraphs.getOrNull(idx - 1)?.replace("**", "")?.replace("## ", "")?.take(70).orEmpty()
                        vm.addBookmark(ch.bookId, ch.idx, idx, "${ch.title}${if (snippet.isNotEmpty()) " — $snippet…" else ""}")
                    }) { Icon(Icons.Filled.Bookmark, "Yer imi ekle") }
                    IconButton({ showFont = true }) { Icon(Icons.Filled.TextFields, "Yazı ayarları") }
                    IconButton({ showToc = true }) { Icon(Icons.Filled.Menu, "İçindekiler") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.background).navigationBarsPadding()) {
                LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                Text(
                    "Bölüm ${ch.idx + 1}/${toc.size.coerceAtLeast(1)}  ·  Sayfa $page/$pages  ·  %$percent",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        },
    ) { pad ->
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
        ) {
            item {
                Text("BÖLÜM ${ch.idx + 1}", style = MaterialTheme.typography.labelLarge, color = accent)
                Spacer(Modifier.height(6.dp))
                Text(ch.title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = (font + 6).sp, lineHeight = (font + 12).sp)
                Text("İpucu: Okuduğun yeri işaretlemek için bir paragrafa dokun; kitap sayfasından işaretli yerden devam edebilirsin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(18.dp))
            }
            items(paragraphs.size) { i ->
                val p = paragraphs[i]
                if (p.startsWith("## ")) {
                    Text(
                        p.removePrefix("## "), color = accent, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                        fontSize = (font + 2).sp, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                    )
                } else {
                    val marked = vm.settings.markers[ch.bookId] == "${ch.idx}:${i + 1}"
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .then(
                                if (marked) Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), RoundedCornerShape(8.dp)).padding(8.dp)
                                else Modifier
                            )
                            .clickable {
                                if (marked) { vm.settings.clearMarker(ch.bookId); vm.message.value = "İşaret kaldırıldı" }
                                else { vm.settings.setMarker(ch.bookId, ch.idx, i + 1); vm.message.value = "Okuduğun yer işaretlendi" }
                            },
                    ) {
                        if (marked) Text("📍 Okuduğum yer", style = MaterialTheme.typography.labelMedium, color = accent)
                        Text(
                            styled(p.replace(Regex("(?m)^- "), "• "), accent),
                            fontFamily = FontFamily.Serif, fontSize = font.sp, lineHeight = (font * 1.65f).sp,
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                if (sources.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(12.dp))
                    Text("Kaynakça", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
                    Spacer(Modifier.height(6.dp))
                    val uri = LocalUriHandler.current
                    sources.forEach { s ->
                        val url = Regex("https?://\\S+").find(s)?.value?.trimEnd(')', '.', ',')
                        Text(
                            "• $s",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (url != null) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = if (url != null) TextDecoration.Underline else null,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .then(if (url != null) Modifier.clickable { runCatching { uri.openUri(url) } } else Modifier),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton({ openChapter(ch.idx - 1) }, enabled = ch.idx > 0, modifier = Modifier.weight(1f)) { Text("Önceki") }
                    Button({ openChapter(ch.idx + 1) }, enabled = ch.idx + 1 < toc.size, modifier = Modifier.weight(1f)) { Text("Sonraki") }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    if (showToc) {
        AlertDialog(
            onDismissRequest = { showToc = false },
            confirmButton = { TextButton({ showToc = false }) { Text("Kapat") } },
            title = { Text("İçindekiler") },
            text = {
                LazyColumn {
                    items(toc, key = { it.idx }) { t ->
                        Text(
                            "${t.idx + 1}. ${t.title}",
                            fontWeight = if (t.idx == ch.idx) FontWeight.Bold else FontWeight.Normal,
                            color = if (t.idx == ch.idx) accent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth().clickable { showToc = false; openChapter(t.idx) }.padding(vertical = 10.dp),
                        )
                    }
                }
            },
        )
    }

    if (showFont) {
        AlertDialog(
            onDismissRequest = { showFont = false },
            confirmButton = { TextButton({ showFont = false }) { Text("Tamam") } },
            title = { Text("Okuma ayarları") },
            text = {
                Column {
                    Text("Yazı boyutu: ${font.toInt()}")
                    Slider(value = font, onValueChange = { vm.settings.setFontSize(it) }, valueRange = 14f..30f)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Koyu tema", Modifier.weight(1f))
                        Switch(checked = vm.settings.dark, onCheckedChange = { vm.settings.setDark(it) })
                    }
                }
            },
        )
    }
}

/** **kalın** işaretlerini kalın metne çevirir. */
private fun styled(text: String, accent: androidx.compose.ui.graphics.Color) = buildAnnotatedString {
    text.split("**").forEachIndexed { i, part ->
        if (i % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = accent)) { append(part) } else append(part)
    }
}

package com.ansiklopedi.turkiye.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ansiklopedi.turkiye.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class SearchHit(
    val bookId: String, val chapterIdx: Int, val itemIdx: Int,
    val chapterTitle: String, val snippet: String,
)

class LibraryViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private val importer = ContentImporter(app, dao)
    val settings = AppSettings(app)

    private fun <T> Flow<T>.state(init: T) = stateIn(viewModelScope, SharingStarted.Eagerly, init)

    val books = dao.books().state(emptyList())
    val progress = dao.allProgress().state(emptyList())
    val bookmarks = dao.bookmarks().state(emptyList())
    val favorites = dao.favorites().map { l -> l.map { it.bookId }.toSet() }.state(emptySet())
    val history = dao.history().state(emptyList())
    val ready = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            importer.importAssets()
            ready.value = true
        }
    }

    fun book(id: String) = dao.book(id)
    fun toc(id: String) = dao.toc(id)
    suspend fun chapter(id: String, idx: Int) = dao.chapter(id, idx)
    fun clearMessage() { message.value = null }

    fun recordOpen(bookId: String, chapterIdx: Int) {
        viewModelScope.launch { dao.addHistory(HistoryEntity(bookId, chapterIdx, System.currentTimeMillis())) }
    }

    fun saveProgress(bookId: String, chapterIdx: Int, itemIdx: Int) {
        viewModelScope.launch { dao.saveProgress(ProgressEntity(bookId, chapterIdx, itemIdx, System.currentTimeMillis())) }
    }

    fun toggleFavorite(bookId: String) {
        viewModelScope.launch {
            if (bookId in favorites.value) dao.removeFavorite(bookId)
            else dao.addFavorite(FavoriteEntity(bookId, System.currentTimeMillis()))
        }
    }

    fun addBookmark(bookId: String, chapterIdx: Int, itemIdx: Int, label: String) {
        viewModelScope.launch {
            dao.addBookmark(BookmarkEntity(bookId = bookId, chapterIdx = chapterIdx, itemIdx = itemIdx, label = label, createdAt = System.currentTimeMillis()))
            message.value = "Yer imi eklendi"
        }
    }

    fun deleteBookmark(id: Long) { viewModelScope.launch { dao.deleteBookmark(id) } }

    fun importFrom(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val r = runCatching {
                withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)!!.use { importer.importStream(it) }
                }
            }
            message.value = r.fold(
                { if (it) "Kitap paketi eklendi/güncellendi." else "Bu paket zaten güncel." },
                { "Paket okunamadı: ${it.message}" },
            )
        }
    }

    /** Metin içinde arama (Türkçe büyük/küçük harf duyarlı). bookId null ise tüm kitaplarda arar. */
    suspend fun search(query: String, bookId: String?): List<SearchHit> = withContext(Dispatchers.Default) {
        val loc = Locale("tr", "TR")
        val needle = query.trim().lowercase(loc)
        if (needle.length < 2) return@withContext emptyList()
        val out = mutableListOf<SearchHit>()
        for (r in dao.searchRows(bookId)) {
            val paras = r.body.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
            for ((i, p) in paras.withIndex()) {
                val pos = p.lowercase(loc).indexOf(needle)
                if (pos >= 0) {
                    val s = (pos - 50).coerceAtLeast(0)
                    val e = (pos + needle.length + 90).coerceAtMost(p.length)
                    out += SearchHit(r.bookId, r.idx, i + 1, r.title, p.substring(s, e).replace("**", "").replace("\n", " "))
                    if (out.size >= 100) return@withContext out
                }
            }
        }
        out
    }
}

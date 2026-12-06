package com.ansiklopedi.turkiye.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

/**
 * Kitap paketi biçimi (düz metin, UTF-8, uzantı .txt):
 *
 *   @id: benzersiz-kitap-kodu
 *   @category: osmanli | cumhuriyet | cumhurbaskanlari | siyaset | ekonomi | darbeler | din_toplum | dunya | genel_kultur
 *   @title: ...   @subtitle: ...   @summary: ...   @color: #RRGGBB
 *   @updated: YYYY-AA-GG   @version: 1   @order: 1
 *
 *   # Bölüm başlığı
 *   Paragraf (paragraflar boş satırla ayrılır)
 *
 *   ## Alt başlık
 *   **kalın** metin, "- " ile madde işareti
 *
 *   @kaynaklar
 *   - Kaynak 1 (https://... isteğe bağlı)
 *
 * Aynı id'li paket, version daha yüksekse mevcut kitabın yerine geçer (okuma ilerlemesi korunur).
 */
object PackParser {
    private class Tmp(val title: String) {
        val body = StringBuilder()
        val src = StringBuilder()
        var inSrc = false
    }

    fun parse(text: String): Pair<BookEntity, List<ChapterEntity>> {
        val meta = mutableMapOf<String, String>()
        val chapters = mutableListOf<Tmp>()
        var cur: Tmp? = null
        for (raw in text.removePrefix("\uFEFF").lines()) {
            val line = raw.trimEnd()
            val c = cur
            when {
                c == null && line.startsWith("@") -> {
                    val i = line.indexOf(':')
                    if (i > 0) meta[line.substring(1, i).trim()] = line.substring(i + 1).trim()
                }
                line.startsWith("# ") -> { val t = Tmp(line.substring(2).trim()); chapters += t; cur = t }
                c != null && line.trim() == "@kaynaklar" -> c.inSrc = true
                c != null -> if (c.inSrc) {
                    if (line.isNotBlank()) c.src.append(line.trim().removePrefix("- ")).append('\n')
                } else c.body.append(line).append('\n')
            }
        }
        val id = meta["id"]?.takeIf { it.isNotBlank() } ?: throw IllegalArgumentException("@id eksik")
        val category = meta["category"] ?: throw IllegalArgumentException("@category eksik")
        val title = meta["title"] ?: throw IllegalArgumentException("@title eksik")
        require(chapters.isNotEmpty()) { "Hiç bölüm yok" }
        val book = BookEntity(
            id = id, category = category, title = title,
            subtitle = meta["subtitle"].orEmpty(), summary = meta["summary"].orEmpty(),
            colorHex = meta["color"] ?: "#7B1E2B", lastUpdated = meta["updated"].orEmpty(),
            version = meta["version"]?.toIntOrNull() ?: 1, sortOrder = meta["order"]?.toIntOrNull() ?: 0,
        )
        val list = chapters.mapIndexed { i, t ->
            ChapterEntity(id, i, t.title, t.body.toString().trim().replace(Regex("\n{3,}"), "\n\n"), t.src.toString().trim())
        }
        return book to list
    }
}

class ContentImporter(private val context: Context, private val dao: LibraryDao) {

    // assets/books klasöründeki .txt dosyalarını okur; sürümü yeni olanları veritabanına yazar.
    suspend fun importAssets() = withContext(Dispatchers.IO) {
        val files = context.assets.list("books").orEmpty().filter { it.endsWith(".txt") }.sorted()
        for (f in files) {
            runCatching { context.assets.open("books/$f").use { importStream(it) } }
        }
    }

    /** true: eklendi/güncellendi, false: zaten güncel. Hatada exception fırlatır. */
    suspend fun importStream(input: InputStream): Boolean = withContext(Dispatchers.IO) {
        val (book, chapters) = PackParser.parse(input.bufferedReader(Charsets.UTF_8).readText())
        val existing = dao.versionOf(book.id)
        if (existing != null && existing >= book.version) return@withContext false
        dao.replaceBook(book, chapters)
        true
    }
}

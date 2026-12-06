package com.ansiklopedi.turkiye.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppSettings(ctx: Context) {
    private val sp = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var dark by mutableStateOf(sp.getBoolean("dark", true))
        private set
    var fontSize by mutableStateOf(sp.getFloat("font", 19f))
        private set

    /** Kitap başına tek "okuduğum yer" işareti: "bölüm:öğe" */
    val markers = mutableStateMapOf<String, String>().apply {
        sp.all.forEach { (k, v) -> if (k.startsWith("mk_") && v is String) put(k.removePrefix("mk_"), v) }
    }
    fun setMarker(bookId: String, ch: Int, item: Int) {
        markers[bookId] = "$ch:$item"; sp.edit().putString("mk_$bookId", "$ch:$item").apply()
    }
    fun clearMarker(bookId: String) { markers.remove(bookId); sp.edit().remove("mk_$bookId").apply() }
    fun marker(bookId: String): Pair<Int, Int>? =
        markers[bookId]?.split(":")?.let { if (it.size == 2) (it[0].toIntOrNull() ?: return null) to (it[1].toIntOrNull() ?: return null) else null }

    fun setDark(v: Boolean) { dark = v; sp.edit().putBoolean("dark", v).apply() }
    fun setFontSize(v: Float) { fontSize = v; sp.edit().putFloat("font", v).apply() }
}

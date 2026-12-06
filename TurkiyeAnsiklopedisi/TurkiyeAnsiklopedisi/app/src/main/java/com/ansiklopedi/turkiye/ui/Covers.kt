package com.ansiklopedi.turkiye.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Category(val id: String, val title: String, val tagline: String, val color: Color, val icon: ImageVector)

object Categories {
    val all = listOf(
        Category("osmanli", "Osmanlı Devleti", "Kuruluştan yıkılışa", Color(0xFF7B1E2B), Icons.Filled.Shield),
        Category("cumhuriyet", "Cumhuriyet'in Kuruluşu", "Mondros'tan İnönü'ye", Color(0xFF9B2226), Icons.Filled.Flag),
        Category("cumhurbaskanlari", "Cumhurbaşkanları", "Kronolojik siyasi tarih", Color(0xFF1F4E79), Icons.Filled.Star),
        Category("siyaset", "Siyaset ve Devlet Sistemi", "Kurumlar, anayasa, yargı", Color(0xFF2F5D50), Icons.Filled.AccountBalance),
        Category("ekonomi", "Ekonomik Tarih", "Osmanlı'dan bugüne", Color(0xFF8A6D1D), Icons.Filled.Paid),
        Category("darbeler", "Darbeler ve Siyasi Olaylar", "Krizler ve müdahaleler", Color(0xFF4A3A63), Icons.Filled.Warning),
        Category("din_toplum", "Din, Toplum ve Kültür", "Kurumlar ve dönüşümler", Color(0xFF5B3A29), Icons.Filled.Groups),
        Category("dunya", "Dünya Tarihi ve Uluslararası İlişkiler", "Savaşlar, bloklar, diplomasi", Color(0xFF1B5E6B), Icons.Filled.Public),
        Category("genel_kultur", "Genel Kültür ve Yaşam Bilgisi", "Bilim, hukuk, medya, finans", Color(0xFF3E4C59), Icons.Filled.Lightbulb),
        Category("cografya", "Türkiye'nin Coğrafyası", "Yer şekilleri, iklim, bölgeler", Color(0xFF2E6B3A), Icons.Filled.Terrain),
        Category("turk_kulturu", "Türk Gelenekleri ve Toplum", "Bayramlar, adetler, değerler", Color(0xFFA3501F), Icons.Filled.Coffee),
        Category("sozluk", "Sözlük: Zor Kelimeler", "Tarih ve siyaset terimleri", Color(0xFF5A4E7C), Icons.Filled.MenuBook),
        Category("avrupa", "Avrupa'ya Kısa Bakış", "Coğrafya, tarih, AB", Color(0xFF244B8F), Icons.Filled.Euro),
    )
    fun byId(id: String) = all.firstOrNull { it.id == id }
}

fun parseColor(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color(0xFF7B1E2B))

@Composable
fun BookCover(title: String, subtitle: String, color: Color, icon: ImageVector, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 4.dp)
    val dark = lerp(color, Color.Black, 0.55f)
    Box(
        modifier
            .aspectRatio(0.7f)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(listOf(color, dark))),
    ) {
        Box(Modifier.fillMaxHeight().width(9.dp).background(Color.Black.copy(alpha = 0.28f)))
        Column(
            Modifier.fillMaxSize().padding(start = 18.dp, end = 10.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(icon, null, tint = Color(0xFFE9CF8F), modifier = Modifier.size(26.dp))
            Column {
                Text(
                    title, color = Color(0xFFF4EBD8), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, lineHeight = 18.sp, maxLines = 4, overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(subtitle, color = Color(0xFFE9CF8F), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

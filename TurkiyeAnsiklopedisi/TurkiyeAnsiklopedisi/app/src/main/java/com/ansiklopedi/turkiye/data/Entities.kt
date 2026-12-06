package com.ansiklopedi.turkiye.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val colorHex: String,
    val lastUpdated: String,
    val version: Int,
    val sortOrder: Int,
)

@Entity(tableName = "chapters", primaryKeys = ["bookId", "idx"], indices = [Index("bookId")])
data class ChapterEntity(
    val bookId: String,
    val idx: Int,
    val title: String,
    val body: String,
    val sources: String,
)

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val bookId: String,
    val chapterIdx: Int,
    val itemIdx: Int,
    val updatedAt: Long,
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: String,
    val chapterIdx: Int,
    val itemIdx: Int,
    val label: String,
    val createdAt: Long,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val bookId: String, val addedAt: Long)

@Entity(tableName = "history")
data class HistoryEntity(@PrimaryKey val bookId: String, val chapterIdx: Int, val openedAt: Long)

data class TocItem(val idx: Int, val title: String)
data class SearchRow(val bookId: String, val idx: Int, val title: String, val body: String)

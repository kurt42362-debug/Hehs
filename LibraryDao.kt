package com.ansiklopedi.turkiye.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class LibraryDao {
    // ---- Kitaplar ----
    @Query("SELECT * FROM books ORDER BY category, sortOrder")
    abstract fun books(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id")
    abstract fun book(id: String): Flow<BookEntity?>

    @Query("SELECT version FROM books WHERE id = :id")
    abstract suspend fun versionOf(id: String): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertBook(b: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertChapters(c: List<ChapterEntity>)

    @Query("DELETE FROM chapters WHERE bookId = :id")
    abstract suspend fun deleteChapters(id: String)

    @Transaction
    open suspend fun replaceBook(b: BookEntity, c: List<ChapterEntity>) {
        upsertBook(b)
        deleteChapters(b.id)
        insertChapters(c)
    }

    // ---- Bölümler ----
    @Query("SELECT idx, title FROM chapters WHERE bookId = :id ORDER BY idx")
    abstract fun toc(id: String): Flow<List<TocItem>>

    @Query("SELECT * FROM chapters WHERE bookId = :id AND idx = :idx")
    abstract suspend fun chapter(id: String, idx: Int): ChapterEntity?

    @Query("SELECT bookId, idx, title, body FROM chapters WHERE (:bookId IS NULL OR bookId = :bookId) ORDER BY bookId, idx")
    abstract suspend fun searchRows(bookId: String?): List<SearchRow>

    // ---- Okuma ilerlemesi ----
    @Query("SELECT * FROM progress ORDER BY updatedAt DESC")
    abstract fun allProgress(): Flow<List<ProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun saveProgress(p: ProgressEntity)

    // ---- Yer imleri ----
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    abstract fun bookmarks(): Flow<List<BookmarkEntity>>

    @Insert
    abstract suspend fun addBookmark(b: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    abstract suspend fun deleteBookmark(id: Long)

    // ---- Favoriler ----
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    abstract fun favorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun addFavorite(f: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE bookId = :id")
    abstract suspend fun removeFavorite(id: String)

    // ---- Geçmiş ----
    @Query("SELECT * FROM history ORDER BY openedAt DESC LIMIT 100")
    abstract fun history(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun addHistory(h: HistoryEntity)
}

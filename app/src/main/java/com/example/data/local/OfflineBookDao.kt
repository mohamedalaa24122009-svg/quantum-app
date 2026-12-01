package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineBookDao {
    @Query("SELECT * FROM offline_books ORDER BY downloadedAtMillis DESC")
    fun observeAll(): Flow<List<OfflineBookEntity>>

    @Query("SELECT * FROM offline_books WHERE contentId = :contentId LIMIT 1")
    suspend fun getById(contentId: String): OfflineBookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(book: OfflineBookEntity)

    @Query("UPDATE offline_books SET currentPage = :page, bookmarksCsv = :bookmarksCsv, notesText = :notesText WHERE contentId = :contentId")
    suspend fun updateReaderState(contentId: String, page: Int, bookmarksCsv: String, notesText: String)

    @Query("DELETE FROM offline_books WHERE contentId = :contentId")
    suspend fun deleteById(contentId: String)
}

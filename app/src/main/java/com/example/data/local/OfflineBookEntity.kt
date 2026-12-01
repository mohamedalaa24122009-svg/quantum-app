package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offline_books")
data class OfflineBookEntity(
    @PrimaryKey val contentId: String,
    val subjectId: String,
    val title: String,
    val description: String,
    val contentType: String,
    val bodyText: String,
    val pageCount: Int,
    val currentPage: Int = 1,
    val bookmarksCsv: String = "",
    val notesText: String = "",
    val downloadedAtMillis: Long = System.currentTimeMillis()
)

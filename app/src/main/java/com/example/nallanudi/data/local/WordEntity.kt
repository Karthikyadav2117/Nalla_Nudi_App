package com.example.nallanudi.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "words",
    indices = [
        Index(value = ["englishWord"]),
        Index(value = ["subject"]),
        Index(value = ["englishWord", "subject"], unique = true)
    ]
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val englishWord: String,
    val kannadaWord: String,
    val explanation: String,
    val subject: String,
    val isSaved: Boolean = false
)

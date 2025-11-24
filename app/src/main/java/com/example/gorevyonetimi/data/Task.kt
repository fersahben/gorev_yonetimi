package com.example.gorevyonetimi.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: Long, // Timestamp
    val importance: Int, // 1: Low, 2: Medium, 3: High
    val isCompleted: Boolean = false
)

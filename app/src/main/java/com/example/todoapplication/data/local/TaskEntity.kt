package com.example.todoapplication.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val isDone: Boolean = false,
    val priority: String = "Normal",
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(defaultValue = "NULL")
    val dueDateTimeMillis: Long? = null,

    @ColumnInfo(defaultValue = "0")
    val reminderEnabled: Boolean = false
)

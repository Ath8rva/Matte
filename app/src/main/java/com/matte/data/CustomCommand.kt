package com.matte.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_commands")
data class CustomCommand(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val trigger: String,
    val systemPrompt: String,
    val description: String = "",
)

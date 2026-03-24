package com.matte.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandHistoryDao {
    @Query("SELECT * FROM command_history ORDER BY timestamp DESC")
    fun getAll(): Flow<List<CommandHistoryEntry>>

    @Query("SELECT * FROM command_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<CommandHistoryEntry>>

    @Insert
    suspend fun insert(entry: CommandHistoryEntry)

    @Query("DELETE FROM command_history")
    suspend fun clearAll()
}

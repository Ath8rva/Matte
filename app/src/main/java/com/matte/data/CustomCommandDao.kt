package com.matte.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomCommandDao {
    @Query("SELECT * FROM custom_commands ORDER BY trigger ASC")
    fun getAll(): Flow<List<CustomCommand>>

    @Query("SELECT * FROM custom_commands")
    suspend fun getAllSync(): List<CustomCommand>

    @Query("SELECT * FROM custom_commands WHERE trigger = :trigger LIMIT 1")
    suspend fun getByTrigger(trigger: String): CustomCommand?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(command: CustomCommand)

    @Update
    suspend fun update(command: CustomCommand)

    @Delete
    suspend fun delete(command: CustomCommand)
}

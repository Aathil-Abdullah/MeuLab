package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionChecklistDao {
    @Query("SELECT * FROM session_checklists ORDER BY timestamp DESC")
    fun getAllChecklists(): Flow<List<SessionChecklist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklist(checklist: SessionChecklist): Long

    @Query("DELETE FROM session_checklists WHERE id = :id")
    suspend fun deleteChecklistById(id: Long)
}

package com.example.data

import kotlinx.coroutines.flow.Flow

class ChecklistRepository(private val dao: SessionChecklistDao) {
    val allChecklists: Flow<List<SessionChecklist>> = dao.getAllChecklists()

    suspend fun insertChecklist(checklist: SessionChecklist): Long {
        return dao.insertChecklist(checklist)
    }

    suspend fun deleteChecklistById(id: Long) {
        dao.deleteChecklistById(id)
    }
}

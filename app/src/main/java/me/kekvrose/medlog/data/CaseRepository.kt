package me.kekvrose.medlog.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CaseRepository(private val dao: CaseDao) {

    fun getAllCases(): Flow<List<Case>> = dao.getAllCases()

    fun getCasesByTag(tag: String): Flow<List<Case>> = dao.getCasesByTag(tag)

    fun getTagCounts(): Flow<List<TagCount>> = dao.getTagCounts()

    suspend fun getCaseById(id: UUID): Case? = dao.getCaseById(id)

    suspend fun saveCase(case: Case) {
        val existing = dao.getCaseById(case.id)
        if (existing == null) {
            dao.insert(case)
        } else {
            dao.update(case.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun deleteCase(case: Case) = dao.delete(case)
}

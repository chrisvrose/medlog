package me.kekvrose.medlog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface CaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(case: Case)

    @Update
    suspend fun update(case: Case)

    @Delete
    suspend fun delete(case: Case)

    @Query("SELECT * FROM cases ORDER BY date DESC, createdAt DESC")
    fun getAllCases(): Flow<List<Case>>

    @Query("SELECT * FROM cases WHERE id = :id")
    suspend fun getCaseById(id: UUID): Case?

    /**
     * Tag filter: tags column is a JSON array string like ["spinal","paeds"].
     * LIKE '%"tag"%' is a simple approach; works for all well-formed tags.
     */
    @Query("""
        SELECT * FROM cases
        WHERE tags LIKE '%"' || :tag || '"%'
        ORDER BY date DESC, createdAt DESC
    """)
    fun getCasesByTag(tag: String): Flow<List<Case>>

    /**
     * Returns every distinct tag with its case count, derived by exploding
     * the JSON arrays in SQL. Requires SQLite JSON1 extension (available on
     * Android API 30+ by default; API 35 is minSdk so this is safe).
     */
    @Query("""
        SELECT json_each.value AS tag, COUNT(*) AS count
        FROM cases, json_each(cases.tags)
        GROUP BY json_each.value
        ORDER BY count DESC
    """)
    fun getTagCounts(): Flow<List<TagCount>>
}

data class TagCount(
    val tag: String,
    val count: Int,
)

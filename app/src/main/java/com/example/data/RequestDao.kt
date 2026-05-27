package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestDao {
    @Query("SELECT * FROM nakliyat_requests ORDER BY timestamp DESC")
    fun getAllRequests(): Flow<List<RequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: RequestEntity): Long

    @Query("DELETE FROM nakliyat_requests WHERE id = :id")
    suspend fun deleteRequestById(id: Int)

    @Update
    suspend fun updateRequest(request: RequestEntity)

    @Query("SELECT * FROM nakliyat_requests WHERE id = :id LIMIT 1")
    suspend fun getRequestById(id: Int): RequestEntity?
}

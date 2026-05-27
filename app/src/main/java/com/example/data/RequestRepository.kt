package com.example.data

import kotlinx.coroutines.flow.Flow

class RequestRepository(private val requestDao: RequestDao) {
    val allRequests: Flow<List<RequestEntity>> = requestDao.getAllRequests()

    suspend fun insert(request: RequestEntity): Long {
        return requestDao.insertRequest(request)
    }

    suspend fun update(request: RequestEntity) {
        requestDao.updateRequest(request)
    }

    suspend fun deleteById(id: Int) {
        requestDao.deleteRequestById(id)
    }

    suspend fun getById(id: Int): RequestEntity? {
        return requestDao.getRequestById(id)
    }
}

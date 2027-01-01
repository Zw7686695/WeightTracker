package com.example.weighttracker.data

import androidx.lifecycle.LiveData

class WeightRepository(private val dao: EntryDao) {

    fun getAll(): LiveData<List<Entry>> = dao.getAllLive()

    suspend fun getByDate(date: String): Entry? = dao.getByDate(date)

    suspend fun upsert(entry: Entry) = dao.upsert(entry)

    suspend fun delete(entry: Entry) = dao.delete(entry)
}

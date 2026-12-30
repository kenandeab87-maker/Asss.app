package com.example.data.repository

import com.example.data.local.LedgerDao
import com.example.data.model.AccountingEngine
import com.example.data.model.ComputedLedger
import com.example.data.model.LedgerEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LedgerRepository(private val dao: LedgerDao) {

    val computedLedger: Flow<ComputedLedger> = dao.observeAll()
        .map { entries -> AccountingEngine.computeLedger(entries) }

    suspend fun insert(entry: LedgerEntry) = withContext(Dispatchers.IO) {
        dao.insert(entry)
    }

    suspend fun update(entry: LedgerEntry) = withContext(Dispatchers.IO) {
        dao.update(entry)
    }

    suspend fun deleteById(id: String) = withContext(Dispatchers.IO) {
        dao.deleteById(id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.clearAll()
    }

    suspend fun replaceAllFromImport(entries: List<LedgerEntry>) = withContext(Dispatchers.IO) {
        dao.clearAll()
        dao.insertAll(entries)
    }
}

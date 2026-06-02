package com.example.data

import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val dao: FinanceDao) {
    val transactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()
    val tasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    val notes: Flow<List<NoteEntity>> = dao.getAllNotes()

    suspend fun addTransaction(transaction: TransactionEntity) {
        dao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(id: String) {
        dao.deleteTransaction(id)
    }

    suspend fun addTask(task: TaskEntity) {
        dao.insertTask(task)
    }

    suspend fun updateTaskStatus(id: String, status: String) {
        dao.updateTaskStatus(id, status)
    }

    suspend fun deleteTask(id: String) {
        dao.deleteTask(id)
    }
    
    suspend fun addNote(note: NoteEntity) {
        dao.insertNote(note)
    }
    
    suspend fun deleteNote(id: String) {
        dao.deleteNote(id)
    }
    
    suspend fun clearAll() {
        dao.clearTransactions()
        dao.clearTasks()
        dao.clearNotes()
    }
    
    suspend fun importData(
        transactionsList: List<TransactionEntity>?,
        tasksList: List<TaskEntity>?,
        notesList: List<NoteEntity>?,
        replace: Boolean
    ) {
        if (replace && transactionsList != null) dao.clearTransactions()
        transactionsList?.forEach { dao.insertTransaction(it) }

        if (replace && tasksList != null) dao.clearTasks()
        tasksList?.forEach { dao.insertTask(it) }

        if (replace && notesList != null) dao.clearNotes()
        notesList?.forEach { dao.insertNote(it) }
    }
}

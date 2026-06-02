package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettingsRepository
import com.example.data.FinanceRepository
import com.example.data.TaskEntity
import com.example.data.TransactionEntity
import com.example.worker.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FinanceViewModel(
    private val repository: FinanceRepository,
    private val appSettingsRepository: AppSettingsRepository,
    private val applicationContext: Context
) : ViewModel() {

    val language: StateFlow<String> = appSettingsRepository.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "am")

    val isDarkMode: StateFlow<Boolean> = appSettingsRepository.isDarkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val appTheme: StateFlow<String> = appSettingsRepository.appThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "default")

    val pin: StateFlow<String?> = appSettingsRepository.pinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val profileName: StateFlow<String> = appSettingsRepository.profileNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Kise User")

    val profilePicUri: StateFlow<String?> = appSettingsRepository.profilePicUriFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<com.example.data.NoteEntity>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isBalanceHidden = kotlinx.coroutines.flow.MutableStateFlow(true)
    val isBalanceHidden: StateFlow<Boolean> = _isBalanceHidden

    fun toggleBalanceVisibility() {
        _isBalanceHidden.value = !_isBalanceHidden.value
    }

    fun setLanguage(lang: String) = viewModelScope.launch { appSettingsRepository.setLanguage(lang) }
    fun setDarkMode(isDark: Boolean) = viewModelScope.launch { appSettingsRepository.setDarkMode(isDark) }
    fun setAppTheme(theme: String) = viewModelScope.launch { appSettingsRepository.setAppTheme(theme) }
    fun setPin(pin: String?) = viewModelScope.launch { appSettingsRepository.setPin(pin) }
    fun setProfileName(name: String) = viewModelScope.launch { appSettingsRepository.setProfileName(name) }
    fun setProfilePicUri(uri: String?) = viewModelScope.launch { appSettingsRepository.setProfilePicUri(uri) }

    fun addIncome(amount: Double, category: String, note: String) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    amount = amount,
                    type = "INCOME",
                    category = category,
                    date = System.currentTimeMillis(),
                    note = note
                )
            )
        }
    }

    fun addExpense(amount: Double, category: String, note: String) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    amount = amount,
                    type = "EXPENSE",
                    category = category,
                    date = System.currentTimeMillis(),
                    note = note
                )
            )
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun addTask(title: String, description: String, dueDate: Long?, repeatDays: String?) {
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            repository.addTask(
                TaskEntity(
                    id = id,
                    title = title,
                    description = description,
                    dueDate = dueDate,
                    status = "PENDING",
                    repeatDays = repeatDays
                )
            )
            if (dueDate != null) {
                AlarmScheduler.schedule(applicationContext, id, dueDate, title, description)
            }
        }
    }

    fun toggleTaskStatus(task: TaskEntity) {
        viewModelScope.launch {
            val newStatus = if (task.status == "PENDING") "COMPLETED" else "PENDING"
            repository.updateTaskStatus(task.id, newStatus)
            if (newStatus == "COMPLETED") {
                AlarmScheduler.cancel(applicationContext, task.id)
            } else if (task.dueDate != null) {
                AlarmScheduler.schedule(applicationContext, task.id, task.dueDate, task.title, task.description)
            }
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repository.deleteTask(id)
            AlarmScheduler.cancel(applicationContext, id)
        }
    }
    
    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            repository.addNote(
                com.example.data.NoteEntity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    content = content,
                    createdAt = System.currentTimeMillis(),
                    modifiedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateNote(id: String, title: String, content: String, createdAt: Long) {
        viewModelScope.launch {
            repository.addNote(
                com.example.data.NoteEntity(
                    id = id,
                    title = title,
                    content = content,
                    createdAt = createdAt,
                    modifiedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repository.deleteNote(id)
        }
    }
    
    private val _messageEvent = kotlinx.coroutines.flow.MutableSharedFlow<String>()
    val messageEvent: kotlinx.coroutines.flow.SharedFlow<String> = _messageEvent

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAll()
            _messageEvent.emit("All Data Cleared")
        }
    }
    
    fun exportData(password: String, hint: String) {
        viewModelScope.launch {
            try {
                val txs = transactions.value
                val ts = tasks.value
                val ns = notes.value
                val json = com.example.utils.ExportImportManager.createExportJson(txs, ts, ns)
                com.example.utils.ExportImportManager.shareEncryptedData(applicationContext, json, password, hint)
                // Export intent will show, but notify success too
                _messageEvent.emit("Export Prepared Successfully")
            } catch (e: Exception) {
                _messageEvent.emit("Export Failed: ${e.message}")
            }
        }
    }

    fun importData(uri: android.net.Uri, password: String, doTransactions: Boolean, doTasks: Boolean, doNotes: Boolean, replace: Boolean) {
        viewModelScope.launch {
            try {
                val parsed = com.example.utils.ExportImportManager.decryptAndParse(applicationContext, uri, password)
                repository.importData(
                    if (doTransactions) parsed.transactions else null,
                    if (doTasks) parsed.tasks else null,
                    if (doNotes) parsed.notes else null,
                    replace
                )
                _messageEvent.emit("Import Successful")
            } catch (e: Exception) {
                e.printStackTrace()
                _messageEvent.emit("Import Failed: Incorrect Password or Corrupt File")
            }
        }
    }
}

class FinanceViewModelFactory(
    private val repository: FinanceRepository,
    private val appSettingsRepository: AppSettingsRepository,
    private val applicationContext: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(repository, appSettingsRepository, applicationContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

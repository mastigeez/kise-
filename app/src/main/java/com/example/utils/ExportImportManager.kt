package com.example.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStreamReader

data class ParsedData(
    val transactions: List<TransactionEntity>,
    val tasks: List<TaskEntity>,
    val notes: List<NoteEntity>
)

object ExportImportManager {
    fun createExportJson(transactions: List<TransactionEntity>, tasks: List<TaskEntity>, notes: List<NoteEntity>): String {
        val root = JSONObject()
        
        val txArray = JSONArray()
        transactions.forEach { tx ->
            val obj = JSONObject()
            obj.put("id", tx.id)
            obj.put("amount", tx.amount)
            obj.put("category", tx.category)
            obj.put("type", tx.type)
            obj.put("date", tx.date)
            obj.put("note", tx.note)
            obj.put("isDeleted", tx.isDeleted)
            txArray.put(obj)
        }
        root.put("transactions", txArray)
        
        val tasksArray = JSONArray()
        tasks.forEach { t ->
            val obj = JSONObject()
            obj.put("id", t.id)
            obj.put("title", t.title)
            obj.put("description", t.description)
            obj.put("dueDate", t.dueDate ?: 0L)
            obj.put("status", t.status)
            obj.put("repeatDays", t.repeatDays ?: "")
            obj.put("isDeleted", t.isDeleted)
            tasksArray.put(obj)
        }
        root.put("tasks", tasksArray)
        
        val notesArray = JSONArray()
        notes.forEach { n ->
            val obj = JSONObject()
            obj.put("id", n.id)
            obj.put("title", n.title)
            obj.put("content", n.content)
            obj.put("createdAt", n.createdAt)
            obj.put("modifiedAt", n.modifiedAt)
            obj.put("isDeleted", n.isDeleted)
            notesArray.put(obj)
        }
        root.put("notes", notesArray)
        
        return root.toString()
    }

    fun shareEncryptedData(context: Context, jsonData: String, password: String, hint: String) {
        val encrypted = CryptoUtils.encrypt(jsonData, password)
        
        val wrapper = JSONObject()
        wrapper.put("password_hint", hint)
        wrapper.put("encrypted_data", encrypted)
        
        val tempDir = File(context.cacheDir, "exports")
        tempDir.mkdirs()
        val file = File(tempDir, "Backup_${System.currentTimeMillis()}.enc")
        
        file.writeText(wrapper.toString())
        
        try {
            val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "*/*"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = android.content.Intent.createChooser(shareIntent, "Save Backup To")
            chooser.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch(e: Exception) {
            e.printStackTrace()
        }
    }

    fun readHint(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val text = InputStreamReader(inputStream).readText()
            val root = JSONObject(text)
            root.optString("password_hint", null).takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }

    fun decryptAndParse(context: Context, uri: Uri, password: String): ParsedData {
        val inputStream = context.contentResolver.openInputStream(uri) ?: throw IllegalArgumentException("Could not open file")
        val fileContent = InputStreamReader(inputStream).readText()
        
        val encrypted = try {
            val root = JSONObject(fileContent)
            root.getString("encrypted_data")
        } catch (e: Exception) {
            // Fallback for older backups that are just raw ciphertext
            fileContent
        }
        
        val decryptedJson = CryptoUtils.decrypt(encrypted, password)
        
        val root = JSONObject(decryptedJson)
        val txs = mutableListOf<TransactionEntity>()
        if (root.has("transactions")) {
            val arr = root.getJSONArray("transactions")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                txs.add(
                    TransactionEntity(
                        id = obj.getString("id"),
                        amount = obj.getDouble("amount"),
                        category = obj.getString("category"),
                        type = obj.getString("type"),
                        date = obj.getLong("date"),
                        note = obj.optString("note", ""),
                        isDeleted = obj.optBoolean("isDeleted", false)
                    )
                )
            }
        }
        
        val ts = mutableListOf<TaskEntity>()
        if (root.has("tasks")) {
            val arr = root.getJSONArray("tasks")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val dueDate = obj.getLong("dueDate")
                val rd = obj.getString("repeatDays")
                ts.add(
                    TaskEntity(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        dueDate = if (dueDate == 0L) null else dueDate,
                        status = obj.getString("status"),
                        repeatDays = if (rd.isEmpty()) null else rd,
                        isDeleted = obj.optBoolean("isDeleted", false)
                    )
                )
            }
        }
        
        val ns = mutableListOf<NoteEntity>()
        if (root.has("notes")) {
            val arr = root.getJSONArray("notes")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                ns.add(
                    NoteEntity(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        content = obj.getString("content"),
                        createdAt = obj.getLong("createdAt"),
                        modifiedAt = obj.getLong("modifiedAt"),
                        isDeleted = obj.optBoolean("isDeleted", false)
                    )
                )
            }
        }
        
        return ParsedData(txs, ts, ns)
    }
}

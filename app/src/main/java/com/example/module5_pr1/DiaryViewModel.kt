package com.example.module5_pr1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val filesDir: File = application.filesDir

    private val _entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val entries: StateFlow<List<DiaryEntry>> = _entries.asStateFlow()

    init {
        loadAllEntries()
    }

    private fun loadAllEntries() {
        val files = filesDir.listFiles { file -> file.extension == "txt" } ?: emptyArray()
        _entries.value = files
            .map { parseFile(it) }
            .sortedByDescending { it.timestamp }
    }

    private fun parseFile(file: File): DiaryEntry {
        val lines = file.readLines()
        val title = lines.firstOrNull() ?: ""
        val content = lines.drop(1).joinToString("\n")
        val timestamp = file.nameWithoutExtension.toLongOrNull() ?: file.lastModified()
        return DiaryEntry(
            fileName = file.name,
            title = title,
            preview = content.take(40),
            timestamp = timestamp
        )
    }

    fun saveEntry(title: String, content: String, existingFileName: String? = null) {
        val fileName = existingFileName ?: "${System.currentTimeMillis()}.txt"
        val file = File(filesDir, fileName)
        file.writeText("$title\n$content")

        val timestamp = file.nameWithoutExtension.toLongOrNull() ?: file.lastModified()
        val entry = DiaryEntry(
            fileName = fileName,
            title = title,
            preview = content.take(40),
            timestamp = timestamp
        )

        if (existingFileName != null) {
            _entries.value = _entries.value.map { if (it.fileName == existingFileName) entry else it }
        } else {
            _entries.value = listOf(entry) + _entries.value
        }
    }

    fun deleteEntry(fileName: String) {
        File(filesDir, fileName).delete()
        _entries.value = _entries.value.filter { it.fileName != fileName }
    }

    fun loadEntryContent(fileName: String): Pair<String, String> {
        val file = File(filesDir, fileName)
        if (!file.exists()) return Pair("", "")
        val lines = file.readLines()
        val title = lines.firstOrNull() ?: ""
        val content = lines.drop(1).joinToString("\n")
        return Pair(title, content)
    }
}
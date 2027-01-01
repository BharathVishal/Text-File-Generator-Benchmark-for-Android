/**
 *
 * Copyright 2018-2027 Bharath Vishal G.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 **/

package com.bharathvishal.textfilegeneratorbenchmark

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import kotlin.random.Random
import kotlin.system.measureTimeMillis

data class GenerationProgress(val generated: Int, val total: Int)

data class BenchmarkResult(val fileCount: Int, val timeMillis: Long, val singleTask: Boolean)

data class BenchmarkUiState(
    val fileCountInput: String = "10000",
    val useSingleTask: Boolean = true,
    val progress: GenerationProgress? = null,
    val result: BenchmarkResult? = null
)

class BenchmarkViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(BenchmarkUiState())
    val uiState = _uiState.asStateFlow()

    private val _messages = Channel<Int>(Channel.BUFFERED)

    //String resources to be shown as toasts
    val messages = _messages.receiveAsFlow()

    private val benchmarkDir = File(application.filesDir, "FileBenchmark")

    //Generation and cleanup must never touch the directory at the same time
    private val directoryMutex = Mutex()
    private var generationJob: Job? = null

    fun onFileCountChange(value: String) {
        _uiState.update { it.copy(fileCountInput = value.filter(Char::isDigit)) }
    }

    fun onUseSingleTaskChange(value: Boolean) {
        _uiState.update { it.copy(useSingleTask = value) }
    }

    fun dismissResult() {
        _uiState.update { it.copy(result = null) }
    }

    fun generateFiles() {
        val state = _uiState.value
        if (state.progress != null) return

        val total = state.fileCountInput.toIntOrNull() ?: 0
        if (total !in 1..MAX_FILES) {
            showMessage(R.string.invalid_file_count)
            return
        }

        _uiState.update { it.copy(progress = GenerationProgress(0, total), result = null) }
        generationJob = viewModelScope.launch {
            directoryMutex.withLock {
                try {
                    runBenchmark(total, state.useSingleTask)
                } catch (e: CancellationException) {
                    withContext(NonCancellable) { deleteBenchmarkFiles() }
                    throw e
                }
            }
        }
    }

    fun cancelGeneration(@StringRes message: Int) {
        generationJob?.cancel()
        _uiState.update { it.copy(progress = null) }
        showMessage(message)
    }

    fun cleanupFiles() {
        viewModelScope.launch {
            directoryMutex.withLock { deleteBenchmarkFiles() }
            showMessage(R.string.files_deleted)
        }
    }

    private suspend fun runBenchmark(total: Int, singleTask: Boolean) {
        //Cleanup the files generated in a previous benchmark
        deleteBenchmarkFiles()

        val timeMillis = measureTimeMillis {
            withContext(Dispatchers.IO) {
                benchmarkDir.mkdirs()
                splitWork(total, if (singleTask) 1 else PARALLEL_TASKS).forEach { count ->
                    launch { writeFiles(count) }
                }
            }
        }

        val generated = withContext(Dispatchers.IO) { countFiles() }
        if (generated >= total) {
            _uiState.update {
                it.copy(progress = null, result = BenchmarkResult(total, timeMillis, singleTask))
            }
            showMessage(R.string.files_generated)
        } else {
            _uiState.update { it.copy(progress = null) }
            showMessage(R.string.generation_failed)
        }
    }

    private suspend fun writeFiles(count: Int) {
        repeat(count) {
            currentCoroutineContext().ensureActive()
            try {
                RandomAccessFile(newFile(), "rw").use { file ->
                    file.setLength(Random.nextLong(MAX_FILE_SIZE_BYTES + 1))
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }

            //Listing the directory for every file is part of the measured workload
            val generated = countFiles()
            _uiState.update { it.copy(progress = it.progress?.copy(generated = generated)) }
        }
    }

    private fun newFile(): File {
        while (true) {
            val name = String(CharArray(5) { Constants.allowedCharacters.random() })
            val file = File(benchmarkDir, "$name.txt")
            if (!file.exists()) return file
        }
    }

    private fun countFiles(): Int = benchmarkDir.list()?.size ?: 0

    private suspend fun deleteBenchmarkFiles() = withContext(Dispatchers.IO) {
        if (benchmarkDir.exists()) Utilities.deleteFiles(benchmarkDir)
    }

    private fun showMessage(@StringRes message: Int) {
        _messages.trySend(message)
    }

    companion object {
        const val MAX_FILES = 50000
        private const val PARALLEL_TASKS = 4
        private const val MAX_FILE_SIZE_BYTES = 8192L

        //The last task also takes the remainder, e.g. 15 files over 4 tasks: 3, 3, 3, 6
        internal fun splitWork(total: Int, tasks: Int): List<Int> {
            val share = total / tasks
            return List(tasks) { if (it == tasks - 1) total - share * (tasks - 1) else share }
        }
    }
}

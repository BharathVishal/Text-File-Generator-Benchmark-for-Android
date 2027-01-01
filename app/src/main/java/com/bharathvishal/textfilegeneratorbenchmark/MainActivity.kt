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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bharathvishal.textfilegeneratorbenchmark.ui.BenchmarkScreen
import com.bharathvishal.textfilegeneratorbenchmark.ui.theme.AppTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: BenchmarkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AppTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(viewModel) {
                    viewModel.messages.collect { showToast(it) }
                }

                DoubleBackToExit()

                BenchmarkScreen(
                    uiState = uiState,
                    onFileCountChange = viewModel::onFileCountChange,
                    onUseSingleTaskChange = viewModel::onUseSingleTaskChange,
                    onGenerate = viewModel::generateFiles,
                    onCleanup = viewModel::cleanupFiles,
                    onStopGeneration = { viewModel.cancelGeneration(R.string.generation_stopped) },
                    onAbortGeneration = { viewModel.cancelGeneration(R.string.generation_aborted) },
                    onDismissResult = viewModel::dismissResult
                )
            }
        }
    }

    //The first back press only shows a hint, a second one within 1.5 seconds exits
    @Composable
    private fun DoubleBackToExit() {
        var exitArmed by remember { mutableStateOf(false) }

        BackHandler(enabled = !exitArmed) {
            exitArmed = true
            showToast(R.string.press_back_again)
        }

        LaunchedEffect(exitArmed) {
            if (exitArmed) {
                delay(1500)
                exitArmed = false
            }
        }
    }

    private fun showToast(message: Int) {
        Utilities.showCustomToast(getString(message), this)
    }
}

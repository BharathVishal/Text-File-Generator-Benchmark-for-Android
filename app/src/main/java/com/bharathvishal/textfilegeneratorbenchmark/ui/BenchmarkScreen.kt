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

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.bharathvishal.textfilegeneratorbenchmark.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.bharathvishal.textfilegeneratorbenchmark.BenchmarkResult
import com.bharathvishal.textfilegeneratorbenchmark.BenchmarkUiState
import com.bharathvishal.textfilegeneratorbenchmark.GenerationProgress
import com.bharathvishal.textfilegeneratorbenchmark.R
import com.bharathvishal.textfilegeneratorbenchmark.ui.theme.AppTheme

@Composable
fun BenchmarkScreen(
    uiState: BenchmarkUiState,
    onFileCountChange: (String) -> Unit,
    onUseSingleTaskChange: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onCleanup: () -> Unit,
    onStopGeneration: () -> Unit,
    onAbortGeneration: () -> Unit,
    onDismissResult: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IntroCard()
                OptionsCard(uiState, onFileCountChange, onUseSingleTaskChange)
                Actions(onGenerate, onCleanup)
                Text(
                    text = stringResource(R.string.txtCredits).trim(),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    uiState.progress?.let { ProgressDialog(it, onStopGeneration, onAbortGeneration) }
    uiState.result?.let { ResultDialog(it, onDismissResult) }
}

@Composable
private fun IntroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialShapes.Cookie9Sided.toShape()
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_insert_drive_file_black_24dp),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.app_description),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun OptionsCard(
    uiState: BenchmarkUiState,
    onFileCountChange: (String) -> Unit,
    onUseSingleTaskChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.fileCountInput,
                onValueChange = onFileCountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.file_count_label)) },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = uiState.useSingleTask,
                        role = Role.Switch,
                        onValueChange = onUseSingleTaskChange
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.use_single_task),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(checked = uiState.useSingleTask, onCheckedChange = null)
            }
        }
    }
}

@Composable
private fun Actions(onGenerate: () -> Unit, onCleanup: () -> Unit) {
    val height = ButtonDefaults.MediumContainerHeight
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onGenerate,
            shapes = ButtonDefaults.shapesFor(height),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = height),
            contentPadding = ButtonDefaults.contentPaddingFor(height)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.iconSizeFor(height))
            )
            Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(height)))
            Text(
                text = stringResource(R.string.generate_files),
                style = ButtonDefaults.textStyleFor(height)
            )
        }
        FilledTonalButton(
            onClick = onCleanup,
            shapes = ButtonDefaults.shapesFor(height),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = height),
            contentPadding = ButtonDefaults.contentPaddingFor(height)
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.iconSizeFor(height))
            )
            Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(height)))
            Text(
                text = stringResource(R.string.cleanup_files),
                style = ButtonDefaults.textStyleFor(height)
            )
        }
    }
}

@Composable
private fun ProgressDialog(
    progress: GenerationProgress,
    onStop: () -> Unit,
    onAbort: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onAbort,
        properties = DialogProperties(dismissOnClickOutside = false),
        icon = { LoadingIndicator() },
        title = { Text(stringResource(R.string.generating_files)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    stringResource(
                        R.string.generation_progress,
                        progress.generated,
                        progress.total
                    )
                )
                LinearWavyProgressIndicator(
                    progress = { progress.generated / progress.total.toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onStop, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ResultDialog(result: BenchmarkResult, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.benchmark_results)) },
        text = {
            Text(
                stringResource(
                    if (result.singleTask) R.string.result_single_task
                    else R.string.result_parallel_tasks,
                    result.fileCount,
                    result.timeMillis
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.ok))
            }
        }
    )
}

@Preview(name = "Light", heightDp = 900)
@Preview(name = "Dark", heightDp = 900, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BenchmarkScreenPreview() {
    AppTheme(dynamicColor = false) {
        BenchmarkScreen(
            uiState = BenchmarkUiState(),
            onFileCountChange = {},
            onUseSingleTaskChange = {},
            onGenerate = {},
            onCleanup = {},
            onStopGeneration = {},
            onAbortGeneration = {},
            onDismissResult = {}
        )
    }
}

@Preview
@Composable
private fun ProgressDialogPreview() {
    AppTheme(dynamicColor = false) {
        ProgressDialog(GenerationProgress(4200, 10000), onStop = {}, onAbort = {})
    }
}

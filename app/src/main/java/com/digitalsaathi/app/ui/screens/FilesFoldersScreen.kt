package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.FeedbackDialog
import com.digitalsaathi.app.ui.theme.AccentOrange
import kotlinx.coroutines.launch

/** A simulated file-system entry — either a folder or a file. */
private data class FileEntry(val name: String, val isFolder: Boolean)

/** The guided steps a student must complete in the simulated file manager. */
private enum class FileStep { CREATE_FOLDER, SAVE_FILE, DELETE_FILE, DONE }

/**
 * Module 5: Files and Folders.
 * A simulated file manager: students create a folder, name and save a
 * file, then delete a file — practicing the core file-organization
 * actions from the CEP brief without needing a real file system.
 */
@Composable
fun FilesFoldersScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(FileStep.CREATE_FOLDER) }
    var entries by remember { mutableStateOf(listOf<FileEntry>()) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showSaveFileDialog by remember { mutableStateOf(false) }
    var folderNameInput by remember { mutableStateOf("") }
    var fileNameInput by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val progressPercent = when (step) {
        FileStep.CREATE_FOLDER -> 0
        FileStep.SAVE_FILE -> 33
        FileStep.DELETE_FILE -> 66
        FileStep.DONE -> 100
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Files & Folders", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Files and folders",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "A file stores your work, like a drawing " +
                                "or story. A folder is like a box that holds " +
                                "files, so you can keep things organized. " +
                                "Let's practice creating a folder, saving a " +
                                "file, and deleting a file.",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val instruction = when (step) {
                FileStep.CREATE_FOLDER -> "Tap 'New Folder' and give it a name."
                FileStep.SAVE_FILE -> "Tap 'New File' and give it a name to save it."
                FileStep.DELETE_FILE -> "Tap the 🗑 next to your file to delete it."
                FileStep.DONE -> "You've practiced files and folders!"
            }
            Text(text = instruction, fontWeight = FontWeight.Bold, fontSize = 15.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showCreateFolderDialog = true },
                    enabled = step == FileStep.CREATE_FOLDER,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                ) {
                    Text("+ New Folder")
                }
                Button(
                    onClick = { showSaveFileDialog = true },
                    enabled = step == FileStep.SAVE_FILE
                ) {
                    Text("+ New File")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(entries) { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (entry.isFolder) Icons.Filled.Folder else Icons.Filled.Description,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(entry.name, fontSize = 15.sp)
                        }
                        if (!entry.isFolder) {
                            IconButton(
                                onClick = {
                                    if (step == FileStep.DELETE_FILE) {
                                        entries = entries.filterNot { it == entry }
                                        feedback = true to "File deleted successfully!"
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                    Divider()
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            AppProgressBar(percent = progressPercent)
        }

        Button(
            onClick = {
                scope.launch {
                    progressRepository.markModuleComplete(
                        module = ModuleId.FILES_FOLDERS,
                        xpReward = 20
                    )
                }
                onBackClick()
            },
            enabled = step == FileStep.DONE,
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp)
        ) {
            Text(text = "Mark Module Complete", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    // Create folder dialog
    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Name your folder") },
            text = {
                OutlinedTextField(
                    value = folderNameInput,
                    onValueChange = { folderNameInput = it },
                    singleLine = true,
                    label = { Text("Folder name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (folderNameInput.isNotBlank()) {
                        entries = entries + FileEntry(folderNameInput.trim(), isFolder = true)
                        folderNameInput = ""
                        showCreateFolderDialog = false
                        feedback = true to "Great job! You created a folder."
                    }
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Save file dialog
    if (showSaveFileDialog) {
        AlertDialog(
            onDismissRequest = { showSaveFileDialog = false },
            title = { Text("Name your file") },
            text = {
                OutlinedTextField(
                    value = fileNameInput,
                    onValueChange = { fileNameInput = it },
                    singleLine = true,
                    label = { Text("File name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (fileNameInput.isNotBlank()) {
                        entries = entries + FileEntry(fileNameInput.trim(), isFolder = false)
                        fileNameInput = ""
                        showSaveFileDialog = false
                        feedback = true to "Excellent! Your file was saved."
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveFileDialog = false }) { Text("Cancel") }
            }
        )
    }

    feedback?.let { (isSuccess, message) ->
        FeedbackDialog(
            isSuccess = isSuccess,
            message = message,
            onDismiss = {
                feedback = null
                step = when (step) {
                    FileStep.CREATE_FOLDER -> FileStep.SAVE_FILE
                    FileStep.SAVE_FILE -> FileStep.DELETE_FILE
                    FileStep.DELETE_FILE -> FileStep.DONE
                    FileStep.DONE -> FileStep.DONE
                }
            }
        )
    }
}

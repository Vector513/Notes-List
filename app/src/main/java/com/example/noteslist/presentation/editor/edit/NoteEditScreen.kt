package com.example.noteslist.presentation.editor.edit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.noteslist.R
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.editor.EditorCardShape
import com.example.noteslist.presentation.editor.NoteFormCard
import com.example.noteslist.presentation.editor.SwitchRow
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale.forLanguageTag("ru"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(
    note: Note,
    modifier: Modifier = Modifier,
    onSave: (title: String, text: String, isImportant: Boolean, isRead: Boolean) -> Unit
) {
    var title by rememberSaveable { mutableStateOf(note.title) }
    var text by rememberSaveable { mutableStateOf(note.text) }
    var isImportant by rememberSaveable { mutableStateOf(note.isImportant) }
    var isRead by rememberSaveable { mutableStateOf(note.isRead) }
    var titleError by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val containerColor = MaterialTheme.colorScheme.secondaryContainer
    val contentColor = MaterialTheme.colorScheme.onSecondaryContainer

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.editor_title_edit_note)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = containerColor,
                    titleContentColor = contentColor
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { focusManager.clearFocus() }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NoteFormCard(
                title = title,
                onTitleChange = {
                    title = it
                    if (titleError) titleError = false
                },
                text = text,
                onTextChange = { text = it },
                titleError = titleError,
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = EditorCardShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    SwitchRow(
                        label = stringResource(R.string.editor_important),
                        checked = isImportant,
                        onCheckedChange = { isImportant = it },
                        containerColor = containerColor,
                        contentColor = contentColor
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SwitchRow(
                        label = stringResource(R.string.editor_is_read),
                        checked = isRead,
                        onCheckedChange = { isRead = it },
                        containerColor = containerColor,
                        contentColor = contentColor
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = EditorCardShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = note.createdTime.format(dateFormatter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            Button(
                onClick = {
                    if (title.isBlank()) titleError = true
                    else onSave(title, text, isImportant, isRead)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = EditorCardShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = contentColor
                )
            ) {
                Text(
                    text = stringResource(R.string.editor_save_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

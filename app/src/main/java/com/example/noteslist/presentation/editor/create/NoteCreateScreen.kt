package com.example.noteslist.presentation.editor.create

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
import com.example.noteslist.presentation.editor.EditorCardShape
import com.example.noteslist.presentation.editor.NoteFormCard
import com.example.noteslist.presentation.editor.SwitchRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteCreateScreen(
    modifier: Modifier = Modifier,
    onAdd: (title: String, text: String, isImportant: Boolean) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var text by rememberSaveable { mutableStateOf("") }
    var isImportant by rememberSaveable { mutableStateOf(false) }
    var titleError by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val containerColor = MaterialTheme.colorScheme.secondaryContainer
    val contentColor = MaterialTheme.colorScheme.onSecondaryContainer

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.editor_title_new_note)) },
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
                SwitchRow(
                    label = stringResource(R.string.editor_important),
                    checked = isImportant,
                    onCheckedChange = { isImportant = it },
                    containerColor = containerColor,
                    contentColor = contentColor
                )
            }

            Button(
                onClick = {
                    if (title.isBlank()) titleError = true
                    else onAdd(title, text, isImportant)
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
                    text = stringResource(R.string.editor_add_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

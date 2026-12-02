@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.gondroid.subtrack.feature.profile.templates

import com.gondroid.subtrack.core.designsystem.theme.BgSheet
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.subtrack.core.designsystem.components.feedback.LocalSnackbarMessenger
import com.gondroid.subtrack.core.designsystem.theme.AccentRed
import com.gondroid.subtrack.core.designsystem.theme.BgSurface
import com.gondroid.subtrack.core.designsystem.theme.SubTrackTheme
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextSecondary
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.common_cancel
import com.gondroid.subtrack.resources.common_error_generic
import com.gondroid.subtrack.resources.edit_template_discard_confirm
import com.gondroid.subtrack.resources.edit_template_discard_title
import com.gondroid.subtrack.resources.edit_template_saved_toast
import com.gondroid.subtrack.resources.template_action_delete_disabled
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTemplateScreen(
    templateId: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = koinViewModel<EditTemplateViewModel>(
        key = templateId ?: "new",
        parameters = { parametersOf(templateId) }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showDiscardDialog by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    val emojiSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var messageFieldValue by remember { mutableStateOf(TextFieldValue("")) }

    val editing = uiState as? EditTemplateUiState.Editing

    // Sync local TextFieldValue when ViewModel changes from outside (insert variable, init)
    LaunchedEffect(editing?.form?.messageBody, editing?.form?.cursorPosition) {
        val form = editing?.form ?: return@LaunchedEffect
        if (messageFieldValue.text != form.messageBody) {
            messageFieldValue = TextFieldValue(
                text = form.messageBody,
                selection = TextRange(form.cursorPosition.coerceIn(0, form.messageBody.length))
            )
        }
    }

    EditTemplateEventsEffect(viewModel.events, onBack)

    fun requestBack() {
        val form = editing?.form
        val hasContent = form != null && (form.name.isNotBlank() || form.messageBody.isNotBlank())
        if (hasContent) showDiscardDialog = true else onBack()
    }

    BackHandler { requestBack() }

    if (showDiscardDialog) {
        DiscardChangesDialog(onConfirm = onBack, onDismiss = { showDiscardDialog = false })
    }

    if (showEmojiPicker) {
        EmojiPickerSheet(
            sheetState = emojiSheetState,
            selected = editing?.form?.emoji ?: "💬",
            onDismiss = { showEmojiPicker = false },
            onEmojiSelected = { emoji ->
                viewModel.updateEmoji(emoji)
                showEmojiPicker = false
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        EditTemplateTopBar(
            isNew = templateId == null,
            canSave = editing?.form?.isValid == true && uiState !is EditTemplateUiState.Saving,
            onBack = ::requestBack,
            onSave = { viewModel.save() }
        )

        if (editing != null) {
            EditTemplateForm(
                isNew = templateId == null,
                form = editing.form,
                messageFieldValue = messageFieldValue,
                onMessageChange = { new ->
                    messageFieldValue = new
                    viewModel.updateMessageBody(new.text)
                    viewModel.updateCursor(new.selection.start)
                },
                onEmojiClick = { showEmojiPicker = true },
                onNameChange = viewModel::updateName,
                onToneChange = { viewModel.updateTone(it) },
                onInsertVariable = { viewModel.insertVariable(it) },
                onTogglePreview = { viewModel.togglePreview() },
                onDelete = { viewModel.delete() }
            )
        }
    }
}

/** Shows the one-shot events and leaves the screen after saving or deleting. */
@Composable
private fun EditTemplateEventsEffect(events: Flow<EditTemplateEvent>, onBack: () -> Unit) {
    val messenger = LocalSnackbarMessenger.current
    LaunchedEffect(Unit) {
        events.collect { event ->
            when (event) {
                is EditTemplateEvent.Saved -> {
                    messenger.show(Res.string.edit_template_saved_toast)
                    onBack()
                }
                is EditTemplateEvent.Deleted -> onBack()
                EditTemplateEvent.Error -> messenger.show(Res.string.common_error_generic)
                EditTemplateEvent.CannotDeleteDefault -> messenger.show(Res.string.template_action_delete_disabled)
            }
        }
    }
}

@Composable
private fun DiscardChangesDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.edit_template_discard_title), color = TextPrimary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(Res.string.edit_template_discard_confirm), color = AccentRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.common_cancel), color = TextSecondary)
            }
        },
        containerColor = BgSurface
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmojiPickerSheet(
    sheetState: SheetState,
    selected: String,
    onDismiss: () -> Unit,
    onEmojiSelected: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BgSheet,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        EmojiPickerSheetContent(selected = selected, onEmojiSelected = onEmojiSelected)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C)
@Composable
internal fun EditTemplateScreenPreview() {
    SubTrackTheme { EditTemplateScreen(templateId = "template_1", onBack = {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C)
@Composable
internal fun EditTemplateScreenNewPreview() {
    SubTrackTheme { EditTemplateScreen(templateId = null, onBack = {}) }
}

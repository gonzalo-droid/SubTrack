package com.gondroid.subtrack.feature.profile.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gondroid.subtrack.core.designsystem.components.buttons.STIconButton
import com.gondroid.subtrack.core.designsystem.components.input.STTextField
import com.gondroid.subtrack.core.designsystem.components.input.TemplateMessageEditor
import com.gondroid.subtrack.core.designsystem.components.text.Eyebrow
import com.gondroid.subtrack.core.designsystem.theme.AccentBlue
import com.gondroid.subtrack.core.designsystem.theme.AccentRed
import com.gondroid.subtrack.core.designsystem.theme.AccentRedBg
import com.gondroid.subtrack.core.designsystem.theme.BgSurfaceEl
import com.gondroid.subtrack.core.designsystem.theme.BorderDefault
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackShapes
import com.gondroid.subtrack.core.designsystem.theme.SubTrackType
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextTertiary
import com.gondroid.subtrack.core.util.TemplateRenderer
import com.gondroid.subtrack.domain.model.TemplateVariable
import com.gondroid.subtrack.domain.model.enums.TemplateTone
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.common_back
import com.gondroid.subtrack.resources.edit_template_delete
import com.gondroid.subtrack.resources.edit_template_eyebrow_edit
import com.gondroid.subtrack.resources.edit_template_eyebrow_new
import com.gondroid.subtrack.resources.edit_template_message_label
import com.gondroid.subtrack.resources.edit_template_name_label
import com.gondroid.subtrack.resources.edit_template_name_placeholder
import com.gondroid.subtrack.resources.edit_template_preview_collapse
import com.gondroid.subtrack.resources.edit_template_preview_toggle
import com.gondroid.subtrack.resources.edit_template_save
import com.gondroid.subtrack.resources.edit_template_title_edit
import com.gondroid.subtrack.resources.edit_template_title_new
import com.gondroid.subtrack.resources.edit_template_tone_label
import com.gondroid.subtrack.resources.edit_template_variables_hint
import com.gondroid.subtrack.resources.edit_template_variables_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditTemplateTopBar(
    isNew: Boolean,
    canSave: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.base, vertical = Spacing.m),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        STIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(Res.string.common_back),
            onClick = onBack
        )
        Text(
            text = if (isNew) stringResource(Res.string.edit_template_title_new)
                   else stringResource(Res.string.edit_template_title_edit),
            style = SubTrackType.headlineS,
            color = TextPrimary
        )
        TextButton(
            onClick = onSave,
            enabled = canSave
        ) {
            Text(
                text = stringResource(Res.string.edit_template_save),
                style = SubTrackType.titleL,
                color = if (canSave) AccentBlue else TextTertiary
            )
        }
    }
}

@Composable
internal fun EditTemplateForm(
    isNew: Boolean,
    form: TemplateFormState,
    messageFieldValue: TextFieldValue,
    onMessageChange: (TextFieldValue) -> Unit,
    onEmojiClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onToneChange: (TemplateTone) -> Unit,
    onInsertVariable: (TemplateVariable) -> Unit,
    onTogglePreview: () -> Unit,
    onDelete: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
        modifier = Modifier.padding(horizontal = Spacing.base)
    ) {
        item {
            Eyebrow(
                text = if (isNew) stringResource(Res.string.edit_template_eyebrow_new)
                       else stringResource(Res.string.edit_template_eyebrow_edit)
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = "${form.emoji} ${form.name.ifBlank { if (isNew) "Nueva plantilla" else "Editar plantilla" }}",
                style = SubTrackType.headlineL,
                color = TextPrimary
            )
            Spacer(Modifier.height(Spacing.xs))
        }
        item { NameEmojiCard(form, onEmojiClick, onNameChange) }
        item { ToneSelectorCard(form.tone, onToneChange) }
        item { MessageEditorCard(form.charCount, messageFieldValue, onMessageChange) }
        item { VariablesCard(onInsertVariable) }
        item { PreviewCard(form, onTogglePreview) }
        // Delete (edit mode only, not for defaults)
        if (!isNew && !form.isDefault) {
            item { DeleteTemplateButton(onDelete) }
        }
        item { Spacer(Modifier.height(Spacing.xl)) }
    }
}

@Composable
private fun NameEmojiCard(
    form: TemplateFormState,
    onEmojiClick: () -> Unit,
    onNameChange: (String) -> Unit
) {
    SectionCard {
        Eyebrow(text = stringResource(Res.string.edit_template_name_label))
        Spacer(Modifier.height(Spacing.s))
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(SubTrackShapes.base)
                    .background(BgSurfaceEl)
                    .border(1.dp, BorderDefault, SubTrackShapes.base)
                    .clickable(onClick = onEmojiClick)
            ) {
                Text(form.emoji, fontSize = 22.sp)
            }
            STTextField(
                value = form.name,
                onValueChange = onNameChange,
                label = "",
                placeholder = stringResource(Res.string.edit_template_name_placeholder),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ToneSelectorCard(selected: TemplateTone, onToneChange: (TemplateTone) -> Unit) {
    SectionCard {
        Eyebrow(text = stringResource(Res.string.edit_template_tone_label))
        Spacer(Modifier.height(Spacing.s))
        val tones = TemplateTone.entries
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                ToneOption(tones[0], selected == tones[0], Modifier.weight(1f), onToneChange)
                ToneOption(tones[1], selected == tones[1], Modifier.weight(1f), onToneChange)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                ToneOption(tones[2], selected == tones[2], Modifier.weight(1f), onToneChange)
                ToneOption(tones[3], selected == tones[3], Modifier.weight(1f), onToneChange)
            }
        }
    }
}

@Composable
private fun MessageEditorCard(
    charCount: Int,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit
) {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Eyebrow(text = stringResource(Res.string.edit_template_message_label))
            Text("$charCount/500", style = SubTrackType.monoXS, color = TextTertiary)
        }
        Spacer(Modifier.height(Spacing.s))
        TemplateMessageEditor(value = value, onValueChange = onValueChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VariablesCard(onInsertVariable: (TemplateVariable) -> Unit) {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Eyebrow(text = stringResource(Res.string.edit_template_variables_label))
            Text(
                stringResource(Res.string.edit_template_variables_hint),
                style = SubTrackType.monoXS,
                color = TextTertiary
            )
        }
        Spacer(Modifier.height(Spacing.s))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            TemplateVariable.entries.forEach { variable ->
                VariableChip(variable = variable) { onInsertVariable(variable) }
            }
        }
    }
}

@Composable
private fun PreviewCard(form: TemplateFormState, onTogglePreview: () -> Unit) {
    SectionCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onTogglePreview),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Eyebrow(
                text = if (form.previewExpanded) stringResource(Res.string.edit_template_preview_collapse)
                       else stringResource(Res.string.edit_template_preview_toggle)
            )
            Icon(
                imageVector = if (form.previewExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(16.dp)
            )
        }
        if (form.previewExpanded) {
            Spacer(Modifier.height(Spacing.m))
            WhatsAppBubble(
                text = TemplateRenderer.renderWithExamples(form.messageBody)
            )
        }
    }
}

/** Emits its parts straight into the lazy item. */
@Composable
private fun DeleteTemplateButton(onDelete: () -> Unit) {
    HorizontalDivider(color = BorderDefault)
    Spacer(Modifier.height(Spacing.m))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SubTrackShapes.l)
            .background(AccentRedBg.copy(alpha = 0.5f))
            .border(1.dp, AccentRed.copy(alpha = 0.2f), SubTrackShapes.l)
            .clickable(onClick = onDelete)
            .padding(Spacing.m),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Delete, null, tint = AccentRed, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(Spacing.s))
        Text(
            stringResource(Res.string.edit_template_delete),
            style = SubTrackType.bodyM,
            color = AccentRed
        )
    }
}

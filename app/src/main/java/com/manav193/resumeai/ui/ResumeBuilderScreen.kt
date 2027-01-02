package com.manav193.resumeai.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.manav193.resumeai.R
import com.manav193.resumeai.domain.AtsEvaluation
import com.manav193.resumeai.model.ResumeDraft
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeBuilderScreen(
    uiState: ResumeBuilderUiState,
    isDarkTheme: Boolean,
    onToggleDarkMode: () -> Unit,
    onLoadSample: () -> Unit,
    onClearDraft: () -> Unit,
    onSelectTab: (BuilderTab) -> Unit,
    onUpdateDraft: ((ResumeDraft) -> ResumeDraft) -> Unit,
    onGenerateSummary: () -> Unit,
    onAddSuggestedSkill: (String) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.snackbar_copied)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.app_name)) },
                actions = {
                    TextButton(onClick = onToggleDarkMode) {
                        Text(
                            text = stringResource(
                                if (isDarkTheme) R.string.action_light else R.string.action_dark,
                            ),
                        )
                    }
                    TextButton(onClick = onLoadSample) {
                        Text(text = stringResource(R.string.action_sample))
                    }
                    TextButton(onClick = onClearDraft) {
                        Text(text = stringResource(R.string.action_clear))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            AtsReadinessCard(
                evaluation = uiState.atsEvaluation,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            TabRow(selectedTabIndex = uiState.selectedTab.ordinal) {
                Tab(
                    selected = uiState.selectedTab == BuilderTab.EDIT,
                    onClick = { onSelectTab(BuilderTab.EDIT) },
                    text = { Text(text = stringResource(R.string.tab_edit)) },
                )
                Tab(
                    selected = uiState.selectedTab == BuilderTab.PREVIEW,
                    onClick = { onSelectTab(BuilderTab.PREVIEW) },
                    text = { Text(text = stringResource(R.string.tab_preview)) },
                )
            }

            when (uiState.selectedTab) {
                BuilderTab.EDIT -> EditResumeContent(
                    draft = uiState.draft,
                    suggestedSkills = uiState.suggestedSkills,
                    onUpdateDraft = onUpdateDraft,
                    onGenerateSummary = onGenerateSummary,
                    onAddSuggestedSkill = onAddSuggestedSkill,
                )

                BuilderTab.PREVIEW -> PreviewResumeContent(
                    formattedResume = uiState.formattedResume,
                    onCopyClick = {
                        clipboardManager.setText(AnnotatedString(uiState.formattedResume))
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(copiedMessage)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun AtsReadinessCard(
    evaluation: AtsEvaluation,
    modifier: Modifier = Modifier,
) {
    val remainingChecks = evaluation.checks.filterNot { it.passed }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.ats_readiness_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "${evaluation.score}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { evaluation.score / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (remainingChecks.isEmpty()) {
                Text(
                    text = stringResource(R.string.ats_all_passed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            } else {
                val nextTip = remainingChecks.first()
                Text(
                    text = "${nextTip.label}: ${nextTip.tip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (remainingChecks.size > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Remaining: ${remainingChecks.drop(1).joinToString(", ") { it.label }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditResumeContent(
    draft: ResumeDraft,
    suggestedSkills: List<String>,
    onUpdateDraft: ((ResumeDraft) -> ResumeDraft) -> Unit,
    onGenerateSummary: () -> Unit,
    onAddSuggestedSkill: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard(title = stringResource(R.string.section_contact)) {
            OutlinedTextField(
                value = draft.fullName,
                onValueChange = { value -> onUpdateDraft { it.copy(fullName = value) } },
                label = { Text(stringResource(R.string.label_full_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.targetRole,
                onValueChange = { value -> onUpdateDraft { it.copy(targetRole = value) } },
                label = { Text(stringResource(R.string.label_target_role)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.email,
                onValueChange = { value -> onUpdateDraft { it.copy(email = value) } },
                label = { Text(stringResource(R.string.label_email)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.phone,
                onValueChange = { value -> onUpdateDraft { it.copy(phone = value) } },
                label = { Text(stringResource(R.string.label_phone)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.location,
                onValueChange = { value -> onUpdateDraft { it.copy(location = value) } },
                label = { Text(stringResource(R.string.label_location)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        SectionCard(title = stringResource(R.string.section_summary)) {
            OutlinedTextField(
                value = draft.summary,
                onValueChange = { value -> onUpdateDraft { it.copy(summary = value) } },
                label = { Text(stringResource(R.string.label_summary)) },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth(),
            )
            FilledTonalButton(onClick = onGenerateSummary) {
                Text(text = stringResource(R.string.action_generate_summary))
            }
        }

        SectionCard(title = stringResource(R.string.section_skills)) {
            OutlinedTextField(
                value = draft.skillsInput,
                onValueChange = { value -> onUpdateDraft { it.copy(skillsInput = value) } },
                label = { Text(stringResource(R.string.label_skills_input)) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            if (suggestedSkills.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.label_suggested_skills),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    suggestedSkills.forEach { skill ->
                        SuggestionChip(
                            onClick = { onAddSuggestedSkill(skill) },
                            label = { Text(text = "+ $skill") },
                        )
                    }
                }
            }
        }

        SectionCard(title = stringResource(R.string.section_experience)) {
            OutlinedTextField(
                value = draft.experienceRole,
                onValueChange = { value -> onUpdateDraft { it.copy(experienceRole = value) } },
                label = { Text(stringResource(R.string.label_experience_role)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.experienceCompany,
                onValueChange = { value -> onUpdateDraft { it.copy(experienceCompany = value) } },
                label = { Text(stringResource(R.string.label_experience_company)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.experienceDuration,
                onValueChange = { value -> onUpdateDraft { it.copy(experienceDuration = value) } },
                label = { Text(stringResource(R.string.label_experience_duration)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.experienceHighlights,
                onValueChange = { value -> onUpdateDraft { it.copy(experienceHighlights = value) } },
                label = { Text(stringResource(R.string.label_experience_highlights)) },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        SectionCard(title = stringResource(R.string.section_education)) {
            OutlinedTextField(
                value = draft.educationDegree,
                onValueChange = { value -> onUpdateDraft { it.copy(educationDegree = value) } },
                label = { Text(stringResource(R.string.label_education_degree)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.educationInstitution,
                onValueChange = { value -> onUpdateDraft { it.copy(educationInstitution = value) } },
                label = { Text(stringResource(R.string.label_education_institution)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.educationYear,
                onValueChange = { value -> onUpdateDraft { it.copy(educationYear = value) } },
                label = { Text(stringResource(R.string.label_education_year)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PreviewResumeContent(
    formattedResume: String,
    onCopyClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Text(
                text = formattedResume.ifBlank { stringResource(R.string.preview_empty_hint) },
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(16.dp),
            )
        }

        Button(
            onClick = onCopyClick,
            enabled = formattedResume.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_copy_ats_text))
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

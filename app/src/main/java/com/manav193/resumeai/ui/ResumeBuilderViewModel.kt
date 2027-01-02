package com.manav193.resumeai.ui

import androidx.lifecycle.ViewModel
import com.manav193.resumeai.domain.AtsEvaluation
import com.manav193.resumeai.domain.ResumeAssistant
import com.manav193.resumeai.domain.ResumeAtsEvaluator
import com.manav193.resumeai.domain.ResumePlainTextFormatter
import com.manav193.resumeai.model.ResumeDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class BuilderTab {
    EDIT,
    PREVIEW,
}

data class ResumeBuilderUiState(
    val draft: ResumeDraft = ResumeDraft(),
    val selectedTab: BuilderTab = BuilderTab.EDIT,
    val isDarkModeOverride: Boolean? = null,
    val suggestedSkills: List<String> = ResumeAssistant.suggestSkills(ResumeDraft()),
    val atsEvaluation: AtsEvaluation = ResumeAtsEvaluator.evaluate(ResumeDraft()),
    val formattedResume: String = ResumePlainTextFormatter.format(ResumeDraft()),
)

class ResumeBuilderViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ResumeBuilderUiState())
    val uiState: StateFlow<ResumeBuilderUiState> = _uiState.asStateFlow()

    fun updateDraft(transform: (ResumeDraft) -> ResumeDraft) {
        val current = _uiState.value
        val updatedDraft = transform(current.draft)
        _uiState.value = buildState(
            draft = updatedDraft,
            selectedTab = current.selectedTab,
            isDarkModeOverride = current.isDarkModeOverride,
        )
    }

    fun selectTab(tab: BuilderTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun toggleDarkMode(currentIsDark: Boolean) {
        _uiState.value = _uiState.value.copy(isDarkModeOverride = !currentIsDark)
    }

    fun applyGeneratedSummary() {
        updateDraft { draft ->
            draft.copy(summary = ResumeAssistant.generateSummary(draft))
        }
    }

    fun addSuggestedSkill(skill: String) {
        val trimmedSkill = skill.trim()
        if (trimmedSkill.isEmpty()) return

        updateDraft { draft ->
            val existing = draft.parsedSkills()
            if (existing.any { it.equals(trimmedSkill, ignoreCase = true) }) {
                draft
            } else {
                val updatedSkills = (existing + trimmedSkill).joinToString(", ")
                draft.copy(skillsInput = updatedSkills)
            }
        }
    }

    fun loadSampleDraft() {
        val current = _uiState.value
        _uiState.value = buildState(
            draft = ResumeDraft.sample(),
            selectedTab = current.selectedTab,
            isDarkModeOverride = current.isDarkModeOverride,
        )
    }

    fun clearDraft() {
        val current = _uiState.value
        _uiState.value = buildState(
            draft = ResumeDraft(),
            selectedTab = current.selectedTab,
            isDarkModeOverride = current.isDarkModeOverride,
        )
    }

    private fun buildState(
        draft: ResumeDraft,
        selectedTab: BuilderTab,
        isDarkModeOverride: Boolean?,
    ): ResumeBuilderUiState = ResumeBuilderUiState(
        draft = draft,
        selectedTab = selectedTab,
        isDarkModeOverride = isDarkModeOverride,
        suggestedSkills = ResumeAssistant.suggestSkills(draft),
        atsEvaluation = ResumeAtsEvaluator.evaluate(draft),
        formattedResume = ResumePlainTextFormatter.format(draft),
    )
}

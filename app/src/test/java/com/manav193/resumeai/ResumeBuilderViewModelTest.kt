package com.manav193.resumeai

import com.manav193.resumeai.ui.BuilderTab
import com.manav193.resumeai.ui.ResumeBuilderViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeBuilderViewModelTest {

    @Test
    fun initialState_isEmptyEditTabWithSystemTheme() {
        val viewModel = ResumeBuilderViewModel()
        val state = viewModel.uiState.value

        assertTrue(state.draft.isEmpty())
        assertEquals(BuilderTab.EDIT, state.selectedTab)
        assertNull(state.isDarkModeOverride)
        assertEquals(0, state.atsEvaluation.score)
        assertEquals("", state.formattedResume)
        assertTrue(state.suggestedSkills.isNotEmpty())
    }

    @Test
    fun updateDraft_andApplyGeneratedSummary_updatesDerivedState() {
        val viewModel = ResumeBuilderViewModel()

        viewModel.updateDraft { it.copy(targetRole = "Android Developer") }
        viewModel.applyGeneratedSummary()

        val state = viewModel.uiState.value
        assertTrue(state.draft.summary.contains("Android Developer"))
        assertTrue(state.atsEvaluation.checks.first { it.id == "summary" }.passed)
        assertTrue(state.formattedResume.contains("SUMMARY"))
    }

    @Test
    fun addSuggestedSkill_appendsSkillAndRemovesFromSuggestions() {
        val viewModel = ResumeBuilderViewModel()
        viewModel.updateDraft { it.copy(targetRole = "Android Developer") }

        val firstSuggestion = viewModel.uiState.value.suggestedSkills.first()
        viewModel.addSuggestedSkill(firstSuggestion)

        val updated = viewModel.uiState.value
        assertTrue(updated.draft.parsedSkills().contains(firstSuggestion))
        assertFalse(updated.suggestedSkills.any { it.equals(firstSuggestion, ignoreCase = true) })
    }

    @Test
    fun selectTab_loadSample_clearDraft_andToggleDarkMode() {
        val viewModel = ResumeBuilderViewModel()

        viewModel.selectTab(BuilderTab.PREVIEW)
        assertEquals(BuilderTab.PREVIEW, viewModel.uiState.value.selectedTab)

        viewModel.loadSampleDraft()
        assertEquals(100, viewModel.uiState.value.atsEvaluation.score)
        assertTrue(viewModel.uiState.value.formattedResume.contains("Aarav Sharma"))

        viewModel.toggleDarkMode(currentIsDark = false)
        assertEquals(true, viewModel.uiState.value.isDarkModeOverride)
        viewModel.toggleDarkMode(currentIsDark = true)
        assertEquals(false, viewModel.uiState.value.isDarkModeOverride)

        viewModel.clearDraft()
        assertTrue(viewModel.uiState.value.draft.isEmpty())
        assertEquals(0, viewModel.uiState.value.atsEvaluation.score)
    }
}

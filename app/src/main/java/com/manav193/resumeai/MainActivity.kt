package com.manav193.resumeai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.manav193.resumeai.ui.ResumeBuilderScreen
import com.manav193.resumeai.ui.ResumeBuilderViewModel
import com.manav193.resumeai.ui.theme.ResumeAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ResumeBuilderViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDarkTheme = uiState.isDarkModeOverride ?: isSystemInDarkTheme()

            ResumeAiTheme(darkTheme = isDarkTheme) {
                ResumeBuilderScreen(
                    uiState = uiState,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkMode = { viewModel.toggleDarkMode(isDarkTheme) },
                    onLoadSample = viewModel::loadSampleDraft,
                    onClearDraft = viewModel::clearDraft,
                    onSelectTab = viewModel::selectTab,
                    onUpdateDraft = viewModel::updateDraft,
                    onGenerateSummary = viewModel::applyGeneratedSummary,
                    onAddSuggestedSkill = viewModel::addSuggestedSkill,
                )
            }
        }
    }
}

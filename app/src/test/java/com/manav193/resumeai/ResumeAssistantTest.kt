package com.manav193.resumeai

import com.manav193.resumeai.domain.ResumeAssistant
import com.manav193.resumeai.model.ResumeDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeAssistantTest {

    @Test
    fun generateSummary_includesRoleSkillsAndExperience() {
        val draft = ResumeDraft(
            targetRole = "Android Developer",
            skillsInput = "Kotlin, Jetpack Compose, Coroutines, Room, MVVM",
            experienceRole = "Mobile Engineer",
            experienceCompany = "Acme Labs",
        )

        val summary = ResumeAssistant.generateSummary(draft)

        assertTrue(summary.contains("Android Developer"))
        assertTrue(summary.contains("Kotlin"))
        assertTrue(summary.contains("Jetpack Compose"))
        assertTrue(summary.contains("Mobile Engineer"))
        assertTrue(summary.contains("Acme Labs"))
        // Should cap at top 4 skills so summary stays concise
        assertFalse(summary.contains("MVVM"))
    }

    @Test
    fun generateSummary_usesDefaultRoleWhenDraftIsBlank() {
        val summary = ResumeAssistant.generateSummary(ResumeDraft())

        assertTrue(summary.startsWith("Software Professional"))
        assertTrue(summary.split(Regex("""\s+""")).size >= 15)
    }

    @Test
    fun suggestSkills_returnsAndroidSkillsAndExcludesExistingCaseInsensitively() {
        val draft = ResumeDraft(
            targetRole = "Senior Android Engineer",
            skillsInput = "kotlin, jetpack compose",
        )

        val suggestions = ResumeAssistant.suggestSkills(draft, limit = 5)

        assertEquals(5, suggestions.size)
        assertTrue(suggestions.contains("Material 3"))
        assertFalse(suggestions.any { it.equals("Kotlin", ignoreCase = true) })
        assertFalse(suggestions.any { it.equals("Jetpack Compose", ignoreCase = true) })
    }

    @Test
    fun suggestSkills_respectsLimitAndFallsBackForUnmatchedRole() {
        val draft = ResumeDraft(targetRole = "Operations Coordinator")

        val suggestions = ResumeAssistant.suggestSkills(draft, limit = 3)

        assertEquals(3, suggestions.size)
        assertTrue(suggestions.contains("Problem Solving"))
        assertTrue(ResumeAssistant.suggestSkills(draft, limit = 0).isEmpty())
    }
}

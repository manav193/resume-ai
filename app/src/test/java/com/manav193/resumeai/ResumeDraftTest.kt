package com.manav193.resumeai

import com.manav193.resumeai.model.ResumeDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeDraftTest {

    @Test
    fun parsedSkills_splitsCommasAndNewlines_trimsAndDropsBlanks() {
        val draft = ResumeDraft(
            skillsInput = " Kotlin, Jetpack Compose , \n Coroutines \r\n\n MVVM , ",
        )

        assertEquals(
            listOf("Kotlin", "Jetpack Compose", "Coroutines", "MVVM"),
            draft.parsedSkills(),
        )
    }

    @Test
    fun parsedSkills_deduplicatesCaseInsensitively_preservingFirstSeenCasing() {
        val draft = ResumeDraft(
            skillsInput = "Kotlin, kotlin, KOTLIN, Jetpack Compose, jetpack compose, Git",
        )

        assertEquals(
            listOf("Kotlin", "Jetpack Compose", "Git"),
            draft.parsedSkills(),
        )
    }

    @Test
    fun parsedSkills_emptyOrWhitespaceReturnsEmptyList() {
        val draft = ResumeDraft(skillsInput = "  , \n , ")

        assertTrue(draft.parsedSkills().isEmpty())
    }

    @Test
    fun isEmpty_reflectsDraftContent() {
        assertTrue(ResumeDraft().isEmpty())
        assertFalse(ResumeDraft(fullName = "Priya").isEmpty())
        assertFalse(ResumeDraft.sample().isEmpty())
    }
}

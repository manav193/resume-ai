package com.manav193.resumeai

import com.manav193.resumeai.domain.ResumeAtsEvaluator
import com.manav193.resumeai.model.ResumeDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeAtsEvaluatorTest {

    @Test
    fun evaluate_emptyDraftScoresZero() {
        val evaluation = ResumeAtsEvaluator.evaluate(ResumeDraft())

        assertEquals(0, evaluation.score)
        assertEquals(5, evaluation.checks.size)
        assertTrue(evaluation.checks.none { it.passed })
    }

    @Test
    fun evaluate_sampleDraftScoresOneHundred() {
        val evaluation = ResumeAtsEvaluator.evaluate(ResumeDraft.sample())

        assertEquals(100, evaluation.score)
        assertTrue(evaluation.checks.all { it.passed })
    }

    @Test
    fun evaluate_invalidEmailFailsContactCheck() {
        val draft = ResumeDraft.sample().copy(email = "not-an-email")

        val evaluation = ResumeAtsEvaluator.evaluate(draft)
        val contactCheck = evaluation.checks.first { it.id == "contact" }

        assertFalse(contactCheck.passed)
        assertEquals(80, evaluation.score)
    }

    @Test
    fun evaluate_unquantifiedExperienceFailsExperienceCheckWithTip() {
        val draft = ResumeDraft.sample().copy(
            experienceHighlights = "Built new Android screens and collaborated with designers.",
        )

        val evaluation = ResumeAtsEvaluator.evaluate(draft)
        val experienceCheck = evaluation.checks.first { it.id == "experience" }

        assertFalse(experienceCheck.passed)
        assertTrue(experienceCheck.tip.contains("metric", ignoreCase = true))
        assertEquals(80, evaluation.score)
    }
}

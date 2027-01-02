package com.manav193.resumeai.domain

import com.manav193.resumeai.model.ResumeDraft

data class AtsCheckItem(
    val id: String,
    val label: String,
    val passed: Boolean,
    val tip: String,
)

data class AtsEvaluation(
    val score: Int,
    val checks: List<AtsCheckItem>,
)

/**
 * Evaluates a [ResumeDraft] against 5 core ATS readiness checks (20 points each).
 */
object ResumeAtsEvaluator {

    private val emailRegex = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")
    private val quantifiedRegex = Regex("""\d+""")

    fun evaluate(draft: ResumeDraft): AtsEvaluation {
        val hasValidContact = draft.fullName.isNotBlank() &&
            emailRegex.matches(draft.email.trim()) &&
            (draft.phone.isNotBlank() || draft.location.isNotBlank())

        val summaryWordCount = draft.summary
            .trim()
            .split(Regex("""\s+"""))
            .count { it.isNotEmpty() }
        val hasStrongSummary = draft.targetRole.isNotBlank() && summaryWordCount >= 15

        val skillCount = draft.parsedSkills().size
        val hasEnoughSkills = skillCount >= 4

        val hasQuantifiedExperience = draft.experienceRole.isNotBlank() &&
            draft.experienceCompany.isNotBlank() &&
            quantifiedRegex.containsMatchIn(draft.experienceHighlights)

        val hasEducation = draft.educationDegree.isNotBlank() &&
            draft.educationInstitution.isNotBlank()

        val checks = listOf(
            AtsCheckItem(
                id = "contact",
                label = "Contact details",
                passed = hasValidContact,
                tip = "Add your full name, a valid email address, and a phone number or location.",
            ),
            AtsCheckItem(
                id = "summary",
                label = "Targeted summary",
                passed = hasStrongSummary,
                tip = "Set a target role and write a summary with at least 15 words.",
            ),
            AtsCheckItem(
                id = "skills",
                label = "Core skills (4+)",
                passed = hasEnoughSkills,
                tip = "List at least 4 distinct skills relevant to your target role.",
            ),
            AtsCheckItem(
                id = "experience",
                label = "Quantified experience",
                passed = hasQuantifiedExperience,
                tip = "Add job title, company, and at least one achievement containing a metric or number.",
            ),
            AtsCheckItem(
                id = "education",
                label = "Education",
                passed = hasEducation,
                tip = "Include your degree and institution name.",
            ),
        )

        val score = checks.count { it.passed } * 20
        return AtsEvaluation(score = score, checks = checks)
    }
}

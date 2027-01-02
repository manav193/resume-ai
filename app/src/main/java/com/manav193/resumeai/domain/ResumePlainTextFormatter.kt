package com.manav193.resumeai.domain

import com.manav193.resumeai.model.ResumeDraft

/**
 * Formats a [ResumeDraft] as clean, single-column ATS-friendly plain text.
 */
object ResumePlainTextFormatter {

    fun format(draft: ResumeDraft): String {
        val sections = mutableListOf<String>()

        val headerLines = buildList {
            if (draft.fullName.isNotBlank()) add(draft.fullName.trim())
            if (draft.targetRole.isNotBlank()) add(draft.targetRole.trim())
            val contactLine = listOf(draft.email, draft.phone, draft.location)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" | ")
            if (contactLine.isNotEmpty()) add(contactLine)
        }
        if (headerLines.isNotEmpty()) {
            sections.add(headerLines.joinToString("\n"))
        }

        if (draft.summary.isNotBlank()) {
            sections.add("SUMMARY\n${draft.summary.trim()}")
        }

        val skills = draft.parsedSkills()
        if (skills.isNotEmpty()) {
            sections.add("SKILLS\n${skills.joinToString(", ")}")
        }

        val experienceLines = buildList {
            val roleAndCompany = listOf(draft.experienceRole, draft.experienceCompany)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" - ")
            if (roleAndCompany.isNotEmpty()) add(roleAndCompany)
            if (draft.experienceDuration.isNotBlank()) add(draft.experienceDuration.trim())

            val bullets = draft.experienceHighlights
                .lines()
                .map { it.trim().trimStart('-', '*', '•').trim() }
                .filter { it.isNotEmpty() }
                .map { "- $it" }
            addAll(bullets)
        }
        if (experienceLines.isNotEmpty()) {
            sections.add("EXPERIENCE\n${experienceLines.joinToString("\n")}")
        }

        val educationLines = buildList {
            val degreeAndInstitution = listOf(draft.educationDegree, draft.educationInstitution)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" - ")
            if (degreeAndInstitution.isNotEmpty()) add(degreeAndInstitution)
            if (draft.educationYear.isNotBlank()) add(draft.educationYear.trim())
        }
        if (educationLines.isNotEmpty()) {
            sections.add("EDUCATION\n${educationLines.joinToString("\n")}")
        }

        return sections.joinToString("\n\n")
    }
}

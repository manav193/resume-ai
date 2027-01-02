package com.manav193.resumeai.domain

import com.manav193.resumeai.model.ResumeDraft

/**
 * Deterministic, offline rule-based writing helper for summaries and role-aligned skills.
 * Does not require API keys or network connectivity.
 */
object ResumeAssistant {

    private val roleSkillCatalog: List<Pair<List<String>, List<String>>> = listOf(
        listOf("android", "kotlin", "mobile") to listOf(
            "Kotlin",
            "Jetpack Compose",
            "Material 3",
            "Coroutines",
            "Room",
            "MVVM",
            "Navigation Compose",
            "Unit Testing",
            "Git",
        ),
        listOf("frontend", "web", "react", "javascript", "typescript", "ui") to listOf(
            "TypeScript",
            "React",
            "HTML/CSS",
            "Accessibility",
            "State Management",
            "REST APIs",
            "Responsive Design",
            "Unit Testing",
            "Git",
        ),
        listOf("backend", "server", "api", "cloud", "java", "spring", "node", "go") to listOf(
            "REST APIs",
            "SQL",
            "PostgreSQL",
            "Docker",
            "CI/CD",
            "System Design",
            "Automated Testing",
            "Observability",
            "Git",
        ),
        listOf("data", "analytics", "ml", "machine learning", "ai", "scientist") to listOf(
            "Python",
            "SQL",
            "Data Visualization",
            "Statistics",
            "Machine Learning",
            "ETL Pipelines",
            "Pandas",
            "A/B Testing",
            "Git",
        ),
        listOf("product", "ux", "designer", "design", "pm") to listOf(
            "User Research",
            "Wireframing",
            "Prototyping",
            "Figma",
            "Roadmapping",
            "Stakeholder Management",
            "Analytics",
            "Accessibility",
            "Agile",
        ),
    )

    private val generalSkills: List<String> = listOf(
        "Problem Solving",
        "Git",
        "REST APIs",
        "Automated Testing",
        "Agile",
        "Technical Documentation",
        "CI/CD",
        "Communication",
    )

    /**
     * Generates a concise two-sentence, ATS-friendly professional summary using the draft fields.
     */
    fun generateSummary(draft: ResumeDraft): String {
        val role = draft.targetRole.trim().ifEmpty { "Software Professional" }
        val skills = draft.parsedSkills().take(4)
        val expRole = draft.experienceRole.trim()
        val expCompany = draft.experienceCompany.trim()

        val firstSentence = when {
            skills.isNotEmpty() -> {
                "$role skilled in ${joinNatural(skills)}, delivering reliable and maintainable solutions."
            }
            else -> {
                "$role focused on delivering clear, reliable, and user-centered solutions with strong attention to quality."
            }
        }

        val secondSentence = when {
            expRole.isNotEmpty() && expCompany.isNotEmpty() -> {
                "Most recently contributed as $expRole at $expCompany, collaborating across teams to ship measurable improvements."
            }
            expRole.isNotEmpty() -> {
                "Brings hands-on experience as $expRole, collaborating across teams to ship measurable improvements."
            }
            expCompany.isNotEmpty() -> {
                "Previously contributed at $expCompany, turning requirements into well-tested, maintainable outcomes."
            }
            else -> {
                "Committed to continuous learning, clean engineering practices, and measurable team impact."
            }
        }

        return "$firstSentence $secondSentence"
    }

    /**
     * Returns up to [limit] role-aligned skill suggestions excluding skills already in [draft].
     */
    fun suggestSkills(draft: ResumeDraft, limit: Int = 6): List<String> {
        if (limit <= 0) return emptyList()

        val roleLower = draft.targetRole.trim().lowercase()
        val existingLower = draft.parsedSkills().map { it.lowercase() }.toSet()

        val matched = roleSkillCatalog
            .firstOrNull { (keywords, _) -> keywords.any { keyword -> roleLower.contains(keyword) } }
            ?.second
            .orEmpty()

        val candidates = (matched + generalSkills).distinctBy { it.lowercase() }
        return candidates
            .filter { it.lowercase() !in existingLower }
            .take(limit)
    }

    private fun joinNatural(items: List<String>): String = when (items.size) {
        0 -> ""
        1 -> items[0]
        2 -> "${items[0]} and ${items[1]}"
        else -> items.dropLast(1).joinToString(", ") + ", and " + items.last()
    }
}

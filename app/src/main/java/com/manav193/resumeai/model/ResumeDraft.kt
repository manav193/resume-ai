package com.manav193.resumeai.model

/**
 * Editable state for a single resume draft.
 */
data class ResumeDraft(
    val fullName: String = "",
    val targetRole: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val summary: String = "",
    val skillsInput: String = "",
    val experienceRole: String = "",
    val experienceCompany: String = "",
    val experienceDuration: String = "",
    val experienceHighlights: String = "",
    val educationDegree: String = "",
    val educationInstitution: String = "",
    val educationYear: String = "",
) {
    /**
     * Parses [skillsInput] split on commas or newlines, trims whitespace, removes blanks,
     * and deduplicates case-insensitively while preserving first-seen casing.
     */
    fun parsedSkills(): List<String> {
        val seen = mutableSetOf<String>()
        return skillsInput
            .split(',', '\n', '\r')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .filter { skill -> seen.add(skill.lowercase()) }
    }

    /**
     * Returns true when all text fields are blank.
     */
    fun isEmpty(): Boolean = listOf(
        fullName,
        targetRole,
        email,
        phone,
        location,
        summary,
        skillsInput,
        experienceRole,
        experienceCompany,
        experienceDuration,
        experienceHighlights,
        educationDegree,
        educationInstitution,
        educationYear,
    ).all { it.isBlank() }

    companion object {
        fun sample(): ResumeDraft = ResumeDraft(
            fullName = "Aarav Sharma",
            targetRole = "Android Developer",
            email = "aarav.sharma@example.com",
            phone = "+91 98765 43210",
            location = "Bengaluru, India",
            summary = "Android Developer with hands-on experience building accessible Kotlin and Jetpack Compose apps using MVVM architecture, focused on clean code, fast rendering, and reliable offline-first user flows.",
            skillsInput = "Kotlin, Jetpack Compose, Material 3, Coroutines, MVVM, Unit Testing",
            experienceRole = "Junior Android Engineer",
            experienceCompany = "BrightApps Studio",
            experienceDuration = "2024 - Present",
            experienceHighlights = "Migrated 4 legacy XML screens to Jetpack Compose, reducing UI boilerplate by 35%.\nAdded JUnit test coverage for core view models, lowering regression bugs by 20%.",
            educationDegree = "B.Tech in Computer Science",
            educationInstitution = "National Institute of Technology",
            educationYear = "2024",
        )
    }
}

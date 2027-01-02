package com.manav193.resumeai

import com.manav193.resumeai.domain.ResumePlainTextFormatter
import com.manav193.resumeai.model.ResumeDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumePlainTextFormatterTest {

    @Test
    fun format_emptyDraftReturnsEmptyString() {
        assertEquals("", ResumePlainTextFormatter.format(ResumeDraft()))
    }

    @Test
    fun format_formatsSampleDraftAsCleanSingleColumnSections() {
        val formatted = ResumePlainTextFormatter.format(ResumeDraft.sample())

        assertTrue(formatted.contains("Aarav Sharma\nAndroid Developer"))
        assertTrue(formatted.contains("aarav.sharma@example.com | +91 98765 43210 | Bengaluru, India"))
        assertTrue(formatted.contains("SUMMARY\n"))
        assertTrue(formatted.contains("SKILLS\n"))
        assertTrue(formatted.contains("EXPERIENCE\nJunior Android Engineer - BrightApps Studio"))
        assertTrue(formatted.contains("- Migrated 4 legacy XML screens to Jetpack Compose, reducing UI boilerplate by 35%."))
        assertTrue(formatted.contains("EDUCATION\nB.Tech in Computer Science - National Institute of Technology"))
    }

    @Test
    fun format_omitsBlankSectionsAndNormalizesBulletPrefixes() {
        val draft = ResumeDraft(
            fullName = "Meera Nair",
            email = "meera@example.com",
            phone = "",
            location = "Pune, India",
            experienceRole = "Backend Engineer",
            experienceCompany = "CloudWorks",
            experienceHighlights = "* Built REST APIs\n• Reduced latency by 40%\n- Automated deployments\n\nPlain bullet",
        )

        val formatted = ResumePlainTextFormatter.format(draft)

        assertTrue(formatted.contains("meera@example.com | Pune, India"))
        assertFalse(formatted.contains(" |  | "))
        assertFalse(formatted.contains("SUMMARY"))
        assertFalse(formatted.contains("SKILLS"))
        assertFalse(formatted.contains("EDUCATION"))
        assertTrue(formatted.contains("- Built REST APIs\n- Reduced latency by 40%\n- Automated deployments\n- Plain bullet"))
    }
}

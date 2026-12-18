package com.crispvanelabs.trayberth

import com.crispvanelabs.trayberth.domain.HelpCatalog
import com.crispvanelabs.trayberth.domain.HelpSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpSearchEngineTest {

    @Test
    fun catalogIsSortedStrictlyAlphabetically() {
        val titles = HelpCatalog.topics.map { it.title }
        assertEquals(titles.sortedBy { it.lowercase() }, titles)
    }

    @Test
    fun blankQueryReturnsAllTopics() {
        assertEquals(HelpCatalog.topics.size, HelpSearchEngine.filter("").size)
        assertEquals(HelpCatalog.topics.size, HelpSearchEngine.filter("   ").size)
    }

    @Test
    fun booleanAndOrNotGroupingWorkAccurately() {
        val andMatches = HelpSearchEngine.filter("privacy AND offline")
        assertTrue(andMatches.any { it.id == "privacy_security" })
        assertTrue(andMatches.all {
            it.body.contains("offline", ignoreCase = true) ||
                it.summary.contains("offline", ignoreCase = true) ||
                it.tags.any { tag -> tag.contains("offline", ignoreCase = true) }
        })

        val orMatches = HelpSearchEngine.filter("section:about OR section:legal")
        assertEquals(setOf("about", "legal_licenses"), orMatches.map { it.id }.toSet())

        val notMatches = HelpSearchEngine.filter("tables NOT privacy")
        assertTrue(notMatches.any { it.id == "features_usage" })
        assertFalse(notMatches.any { it.id == "privacy_security" })

        val grouped = HelpSearchEngine.filter("(section:privacy OR section:support) AND 24h")
        assertEquals(listOf("report_concern"), grouped.map { it.id })
    }

    @Test
    fun exactPhraseExclusionWildcardAndFieldQualifiersWork() {
        val phraseMatches = HelpSearchEngine.filter("\"diagonal lines\"")
        assertTrue(phraseMatches.any { it.id == "features_usage" })

        val excluded = HelpSearchEngine.filter("search -reference")
        assertTrue(excluded.any { it.id == "insert_operator" })
        assertFalse(excluded.any { it.id == "search_reference" })

        val wildcard = HelpSearchEngine.filter("priv*")
        assertTrue(wildcard.any { it.id == "privacy_security" })

        val titleScoped = HelpSearchEngine.filter("title:About")
        assertEquals(listOf("about"), titleScoped.map { it.id })
    }

    @Test
    fun malformedQueriesNeverCrash() {
        HelpSearchEngine.filter("((AND OR NOT")
        HelpSearchEngine.filter("\"unclosed phrase")
        HelpSearchEngine.filter("))) ---")
        HelpSearchEngine.filter("section:")
    }
}

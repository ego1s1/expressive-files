/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.components

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Search-highlight contract (long-standing UX gap: matches were never
 * highlighted). The matcher is pure string logic so it stays fast and
 * unit-testable; [FileRow] memoizes the result per name/query pair instead of
 * recomputing it on every recomposition.
 */
class HighlightMatchesTest {

    private val style = SpanStyle(fontWeight = FontWeight.Bold)

    private fun rangesOf(text: String, query: String) =
        highlightMatches(text, query, style).spanStyles.map { Triple(it.start, it.end, it.item) }

    @Test
    fun emptyQuery_returnsPlainText() {
        assertEquals("Report.txt", highlightMatches("Report.txt", "", style).text)
        assertTrue(rangesOf("Report.txt", "").isEmpty())
    }

    @Test
    fun noMatch_returnsPlainText() {
        assertTrue(rangesOf("Report.txt", "xyz").isEmpty())
    }

    @Test
    fun singleMatch_coversExactRangeWithStyle() {
        val ranges = rangesOf("Report.txt", "port")

        assertEquals(listOf(Triple(2, 6, style)), ranges)
    }

    @Test
    fun matchingIsCaseInsensitive() {
        val ranges = rangesOf("Report.txt", "REPORT")

        assertEquals(listOf(Triple(0, 6, style)), ranges)
    }

    @Test
    fun multipleMatches_allCovered() {
        val ranges = rangesOf("a-b-a", "a")

        assertEquals(listOf(Triple(0, 1, style), Triple(4, 5, style)), ranges)
    }

    @Test
    fun overlappingMatches_doNotOverlap() {
        val ranges = rangesOf("aaa", "aa")

        assertEquals(listOf(Triple(0, 2, style)), ranges)
    }

    @Test
    fun queryLongerThanText_returnsPlainText() {
        assertTrue(rangesOf("ab", "abcdef").isEmpty())
    }
}

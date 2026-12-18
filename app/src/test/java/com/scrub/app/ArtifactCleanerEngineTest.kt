package com.scrub.app

import com.scrub.app.domain.ArtifactCleanerEngine
import com.scrub.app.domain.RuleGroupId
import com.scrub.app.ui.components.CustomScrubRule
import com.scrub.app.ui.screens.ArtifactType
import com.scrub.app.ui.state.ScrubViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtifactCleanerEngineTest {

    private val engine = ArtifactCleanerEngine()

    @Test
    fun `strips grounding citations and metadata tokens`() {
        val raw = """[cite_start]Clean output[1][2][3] with source_id="doc_12" chunk_index=4[cite_end]"""
        val result = engine.clean(raw)

        assertEquals("Clean output with", result.cleanedText)
        assertTrue(result.removedCount >= 4)
        assertTrue((result.breakdownByCategory[ArtifactType.Citation] ?: 0) >= 4)
    }

    @Test
    fun `strips html spans entities and unclosed xml ui tags`() {
        val raw = """<thought>Thinking</thought><span class="a">Hello&nbsp;world</span><br><FollowUp>Next</FollowUp><Image src="a.png">"""
        val result = engine.clean(raw)

        assertEquals("ThinkingHello worldNext", result.cleanedText)
        assertTrue((result.breakdownByCategory[ArtifactType.Html] ?: 0) >= 6)
    }

    @Test
    fun `strips debug json queries and internal double check monologue`() {
        val raw = """{"queries": ["q1", "q2"]}
Wait, let me double-check the exact count.
Final answer is ready."""
        val result = engine.clean(raw)

        assertEquals("Final answer is ready.", result.cleanedText)
        assertTrue((result.breakdownByCategory[ArtifactType.Json] ?: 0) >= 2)
    }

    @Test
    fun `collapses triple blank lines and fixes punctuation spacing`() {
        val raw = "First line   \n\n\n\nSecond line , cleanly formatted ."
        val result = engine.clean(raw)

        assertEquals("First line\n\nSecond line, cleanly formatted.", result.cleanedText)
        assertTrue((result.breakdownByCategory[ArtifactType.Markdown] ?: 0) >= 3)
    }

    @Test
    fun `respects disabled rule group and applies custom rule`() {
        val raw = "[1] Hello [END_TAG]"
        val customRule = CustomScrubRule(
            id = "r1",
            name = "End tag",
            pattern = "[END_TAG]",
            isRegex = false,
            category = ArtifactType.Json
        )
        val result = engine.clean(
            input = raw,
            enabledGroups = setOf(RuleGroupId.MarkdownGlitches),
            customRules = listOf(customRule)
        )

        assertEquals("[1] Hello", result.cleanedText)
        assertFalse(result.cleanedText.contains("[END_TAG]"))
    }

    @Test
    fun `viewModel initializes mock history and filters by query and category`() {
        val viewModel = ScrubViewModel(engine = engine, initialLoadingDelayMs = 0L)
        val initial = viewModel.uiState.value

        assertFalse(initial.isLoading)
        assertEquals(4, initial.historyItems.size)
        assertEquals(4, initial.activeRuleGroupCount)

        viewModel.onSearchQueryChange("Distributed")
        assertEquals(1, viewModel.uiState.value.filteredHistoryItems.size)

        viewModel.onSearchQueryChange("")
        viewModel.onFilterSelected(ArtifactType.Html)
        assertTrue(viewModel.uiState.value.filteredHistoryItems.all { it.primaryArtifact == ArtifactType.Html })
    }
}

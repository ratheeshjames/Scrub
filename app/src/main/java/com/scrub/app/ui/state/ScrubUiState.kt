package com.scrub.app.ui.state

import androidx.compose.runtime.Immutable
import com.scrub.app.domain.ArtifactCleanerEngine
import com.scrub.app.domain.RuleGroup
import com.scrub.app.ui.components.CustomScrubRule
import com.scrub.app.ui.screens.ArtifactType
import com.scrub.app.ui.screens.CleanSnippet

@Immutable
data class ScrubUiState(
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val historyItems: List<CleanSnippet> = emptyList(),
    val ruleGroups: List<RuleGroup> = ArtifactCleanerEngine.defaultRuleGroups(),
    val customRules: List<CustomScrubRule> = emptyList(),
    val selectedSnippet: CleanSnippet? = null,
    val activeFilter: ArtifactType? = null,
    val isStarredOnly: Boolean = false,
    val starredIds: Set<String> = emptySet()
) {
    val activeRuleGroupCount: Int
        get() = ruleGroups.count { it.isEnabled } + customRules.size

    val filteredHistoryItems: List<CleanSnippet>
        get() {
            val trimmedQuery = searchQuery.trim()
            return historyItems.filter { item ->
                val matchesFilter = activeFilter == null || item.primaryArtifact == activeFilter
                val matchesStarred = !isStarredOnly || item.id in starredIds
                val matchesQuery = trimmedQuery.isEmpty() ||
                    item.previewTitle.contains(trimmedQuery, ignoreCase = true) ||
                    item.cleanedText.contains(trimmedQuery, ignoreCase = true) ||
                    item.rawText.contains(trimmedQuery, ignoreCase = true)
                matchesFilter && matchesStarred && matchesQuery
            }
        }
}

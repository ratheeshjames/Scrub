package com.scrub.app.ui.state

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scrub.app.domain.ArtifactCleanerEngine
import com.scrub.app.domain.RuleGroupId
import com.scrub.app.ui.components.CustomScrubRule
import com.scrub.app.ui.screens.ArtifactType
import com.scrub.app.ui.screens.CleanSnippet
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ScrubUiEvent {
    data class ShowCleanedToast(val strippedCount: Int) : ScrubUiEvent
    data class ShowCopiedToast(val strippedCount: Int) : ScrubUiEvent
    data object ShowClipboardEmpty : ScrubUiEvent
    data object ShowSnippetDeleted : ScrubUiEvent
    data object ShowHistoryCleared : ScrubUiEvent
    data class ShowRuleAdded(val ruleName: String) : ScrubUiEvent
    data object ShowRuleDeleted : ScrubUiEvent
    data object ShowBackupCopied : ScrubUiEvent
    data object ShowAbout : ScrubUiEvent
}

class ScrubViewModel(
    private val engine: ArtifactCleanerEngine = ArtifactCleanerEngine(),
    initialLoadingDelayMs: Long = 380L
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScrubUiState(isLoading = initialLoadingDelayMs > 0L))
    val uiState: StateFlow<ScrubUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ScrubUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<ScrubUiEvent> = _events.asSharedFlow()

    init {
        val seedSnippets = buildInitialMockHistory()
        val initialStarred = setOf(seedSnippets.first().id)
        if (initialLoadingDelayMs > 0L) {
            viewModelScope.launch {
                delay(initialLoadingDelayMs)
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        historyItems = seedSnippets,
                        starredIds = initialStarred
                    )
                }
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    historyItems = seedSnippets,
                    starredIds = initialStarred
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterSelected(filter: ArtifactType?) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun onStarredOnlyChanged(starredOnly: Boolean) {
        _uiState.update { it.copy(isStarredOnly = starredOnly) }
    }

    fun onToggleStar(snippetId: String) {
        _uiState.update { state ->
            val updated = if (snippetId in state.starredIds) {
                state.starredIds - snippetId
            } else {
                state.starredIds + snippetId
            }
            state.copy(starredIds = updated)
        }
    }

    fun onSelectSnippet(snippet: CleanSnippet?) {
        _uiState.update { it.copy(selectedSnippet = snippet) }
    }

    fun onToggleRuleGroup(groupId: RuleGroupId, enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                ruleGroups = state.ruleGroups.map { group ->
                    if (group.id == groupId) group.copy(isEnabled = enabled) else group
                }
            )
        }
    }

    fun onAddCustomRule(rule: CustomScrubRule) {
        _uiState.update { state ->
            state.copy(customRules = listOf(rule) + state.customRules)
        }
        _events.tryEmit(ScrubUiEvent.ShowRuleAdded(rule.name))
    }

    fun onDeleteCustomRule(ruleId: String) {
        _uiState.update { state ->
            state.copy(customRules = state.customRules.filterNot { it.id == ruleId })
        }
        _events.tryEmit(ScrubUiEvent.ShowRuleDeleted)
    }

    fun onDeleteSnippet(snippet: CleanSnippet) {
        _uiState.update { state ->
            state.copy(
                historyItems = state.historyItems.filterNot { it.id == snippet.id },
                starredIds = state.starredIds - snippet.id,
                selectedSnippet = if (state.selectedSnippet?.id == snippet.id) null else state.selectedSnippet
            )
        }
        _events.tryEmit(ScrubUiEvent.ShowSnippetDeleted)
    }

    fun onClearHistory() {
        _uiState.update { state ->
            state.copy(
                historyItems = emptyList(),
                starredIds = emptySet(),
                selectedSnippet = null
            )
        }
        _events.tryEmit(ScrubUiEvent.ShowHistoryCleared)
    }

    fun pasteAndClean(clipboard: ClipboardManager, context: Context) {
        val rawClip = clipboard.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(context)
            ?.toString()

        if (rawClip.isNullOrBlank()) {
            _events.tryEmit(ScrubUiEvent.ShowClipboardEmpty)
            return
        }
        cleanAndSave(rawText = rawClip, clipboard = clipboard)
    }

    fun scrubManualInput(rawText: String, clipboard: ClipboardManager) {
        if (rawText.isBlank()) return
        cleanAndSave(rawText = rawText, clipboard = clipboard)
    }

    fun copyLast(clipboard: ClipboardManager) {
        val latest = _uiState.value.historyItems.firstOrNull() ?: return
        copyCleanText(snippet = latest, clipboard = clipboard)
    }

    fun copyCleanText(snippet: CleanSnippet, clipboard: ClipboardManager) {
        writeToClipboard(clipboard = clipboard, text = snippet.cleanedText)
        _events.tryEmit(ScrubUiEvent.ShowCopiedToast(snippet.artifactsStripped))
    }

    fun exportRulesBackup(clipboard: ClipboardManager) {
        val state = _uiState.value
        val groupsJson = state.ruleGroups.joinToString(separator = ",") { group ->
            """{"id":"${group.id.name}","enabled":${group.isEnabled}}"""
        }
        val customJson = state.customRules.joinToString(separator = ",") { rule ->
            val safeName = rule.name.replace("\"", "\\\"")
            val safePattern = rule.pattern.replace("\\", "\\\\").replace("\"", "\\\"")
            """{"name":"$safeName","pattern":"$safePattern","isRegex":${rule.isRegex},"category":"${rule.category.name}"}"""
        }
        val backupJson = """{"ruleGroups":[$groupsJson],"customRules":[$customJson]}"""
        writeToClipboard(clipboard = clipboard, text = backupJson)
        _events.tryEmit(ScrubUiEvent.ShowBackupCopied)
    }

    fun showAboutInfo() {
        _events.tryEmit(ScrubUiEvent.ShowAbout)
    }

    private fun cleanAndSave(rawText: String, clipboard: ClipboardManager) {
        val state = _uiState.value
        val enabledIds = state.ruleGroups.filter { it.isEnabled }.map { it.id }.toSet()
        val result = engine.clean(
            input = rawText,
            enabledGroups = enabledIds,
            customRules = state.customRules
        )
        val preview = result.cleanedText
            .lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?: result.cleanedText

        val snippet = CleanSnippet(
            id = "snippet_${System.currentTimeMillis()}",
            previewTitle = preview,
            rawText = result.originalText,
            cleanedText = result.cleanedText,
            primaryArtifact = result.primaryArtifact,
            artifactsStripped = result.removedCount,
            timestampLabel = "Just now"
        )

        _uiState.update { current ->
            current.copy(historyItems = listOf(snippet) + current.historyItems)
        }
        writeToClipboard(clipboard = clipboard, text = result.cleanedText)
        _events.tryEmit(ScrubUiEvent.ShowCleanedToast(result.removedCount))
    }

    private fun writeToClipboard(clipboard: ClipboardManager, text: String) {
        clipboard.setPrimaryClip(ClipData.newPlainText("Cleaned Text", text))
    }

    private fun buildInitialMockHistory(): List<CleanSnippet> {
        val samples = listOf(
            Triple(
                "snippet_1",
                "2m ago",
                """[cite_start]Distributed queues decouple ingestion [1] from downstream workers[2][3] for resilient throughput , even under burst load . source_id="doc_48" chunk_index=3[cite_end]"""
            ),
            Triple(
                "snippet_2",
                "14m ago",
                """<thought>Checking release metrics formatting</thought><span class="metric">Cold-start latency dropped by 34%&nbsp;across edge nodes</span><br/><FollowUp>Ask about memory footprint</FollowUp><Image id="chart_02" />"""
            ),
            Triple(
                "snippet_3",
                "42m ago",
                """{"queries": ["postgres index bloat check", "vacuum analyze stats"]}
Wait, let me double-check whether the migration script locks the table.
Run schema verification on staging before promoting the release."""
            ),
            Triple(
                "snippet_4",
                "2h ago",
                """Action items for sprint review   



Finalize offline rule presets , and verify clipboard triggers !"""
            )
        )

        return samples.map { (id, timestamp, raw) ->
            val result = engine.clean(raw)
            val title = result.cleanedText
                .lineSequence()
                .firstOrNull { it.isNotBlank() }
                ?: result.cleanedText
            CleanSnippet(
                id = id,
                previewTitle = title,
                rawText = raw,
                cleanedText = result.cleanedText,
                primaryArtifact = result.primaryArtifact,
                artifactsStripped = result.removedCount,
                timestampLabel = timestamp
            )
        }
    }
}

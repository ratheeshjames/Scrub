package com.scrub.app.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Difference
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.scrub.app.ui.components.ShimmerSnippetCard
import com.scrub.app.ui.components.pressBounceScale
import com.scrub.app.ui.theme.PillShape
import com.scrub.app.ui.theme.ScrubTheme

enum class ArtifactType(
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    Citation(
        labelRes = R.string.artifact_citation,
        icon = Icons.Rounded.FormatQuote
    ),
    Html(
        labelRes = R.string.artifact_html,
        icon = Icons.Rounded.Code
    ),
    Json(
        labelRes = R.string.artifact_json,
        icon = Icons.Rounded.DataObject
    ),
    Markdown(
        labelRes = R.string.artifact_markdown,
        icon = Icons.Rounded.TextFormat
    )
}

@Immutable
data class CleanSnippet(
    val id: String,
    val previewTitle: String,
    val rawText: String,
    val cleanedText: String,
    val primaryArtifact: ArtifactType,
    val artifactsStripped: Int,
    val timestampLabel: String
)

fun defaultRecentSnippets(): List<CleanSnippet> = listOf(
    CleanSnippet(
        id = "snippet_1",
        previewTitle = "Quarterly architecture memo without inline citations",
        rawText = "Distributed queues decouple ingestion [1, 2] from downstream workers【3†source】.",
        cleanedText = "Distributed queues decouple ingestion from downstream workers.",
        primaryArtifact = ArtifactType.Citation,
        artifactsStripped = 12,
        timestampLabel = "2m ago"
    ),
    CleanSnippet(
        id = "snippet_2",
        previewTitle = "Release notes stripped of stray span styling",
        rawText = "<span class=\"highlight\">Latency dropped by 34%</span> across cold-start paths.<br>",
        cleanedText = "Latency dropped by 34% across cold-start paths.",
        primaryArtifact = ArtifactType.Html,
        artifactsStripped = 8,
        timestampLabel = "18m ago"
    ),
    CleanSnippet(
        id = "snippet_3",
        previewTitle = "API migration checklist without debug payload",
        rawText = "Run schema check before rollout.\n```json\n{\"trace\":\"dbg_991\"}\n```",
        cleanedText = "Run schema check before rollout.",
        primaryArtifact = ArtifactType.Json,
        artifactsStripped = 5,
        timestampLabel = "1h ago"
    ),
    CleanSnippet(
        id = "snippet_4",
        previewTitle = "Meeting action items with balanced formatting",
        rawText = "### Action items **Finalize export ** and verify ** offline rules",
        cleanedText = "Action items Finalize export and verify offline rules",
        primaryArtifact = ArtifactType.Markdown,
        artifactsStripped = 7,
        timestampLabel = "3h ago"
    )
)

@Composable
fun CleanScreen(
    snippets: List<CleanSnippet>,
    activeRuleGroupCount: Int,
    isLoading: Boolean,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
    onPasteAndClean: () -> Unit,
    onCopyLast: () -> Unit,
    onCopySnippet: (CleanSnippet) -> Unit,
    onInspectSnippet: (CleanSnippet) -> Unit,
    onDeleteSnippet: (CleanSnippet) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .testTag("clean_screen_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topContentPadding,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "clean_summary_card") {
            CleanSummaryCard(
                activeRuleGroupCount = activeRuleGroupCount,
                canCopyLast = snippets.isNotEmpty() && !isLoading,
                onPasteAndClean = onPasteAndClean,
                onCopyLast = onCopyLast,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            )
        }

        if (isLoading) {
            item(key = "recent_header_loading") {
                Text(
                    text = stringResource(R.string.clean_recent_header),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            items(4, key = { "clean_shimmer_$it" }) {
                ShimmerSnippetCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
        } else if (snippets.isNotEmpty()) {
            item(key = "recent_header") {
                Text(
                    text = stringResource(R.string.clean_recent_header),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            items(
                items = snippets,
                key = { it.id }
            ) { snippet ->
                CleanedSnippetRow(
                    snippet = snippet,
                    onCopyClean = { onCopySnippet(snippet) },
                    onViewDiff = { onInspectSnippet(snippet) },
                    onDelete = { onDeleteSnippet(snippet) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
        } else {
            item(key = "empty_clean_state") {
                CleanEmptyState(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CleanSummaryCard(
    activeRuleGroupCount: Int,
    canCopyLast: Boolean,
    onPasteAndClean: () -> Unit,
    onCopyLast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val pasteInteraction = remember { MutableInteractionSource() }
    val copyInteraction = remember { MutableInteractionSource() }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.testTag("clean_summary_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.clean_summary_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.clean_rules_active_subtitle,
                        activeRuleGroupCount
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPasteAndClean()
                    },
                    shape = PillShape,
                    interactionSource = pasteInteraction,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .wrapContentWidth()
                        .pressBounceScale(pasteInteraction)
                        .testTag("paste_and_clean_button")
                ) {
                    Row(
                        modifier = Modifier.wrapContentWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.clean_action_paste),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.wrapContentWidth()
                        )
                    }
                }

                FilledTonalButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCopyLast()
                    },
                    enabled = canCopyLast,
                    shape = PillShape,
                    interactionSource = copyInteraction,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .wrapContentWidth()
                        .pressBounceScale(copyInteraction)
                        .testTag("copy_last_button")
                ) {
                    Row(
                        modifier = Modifier.wrapContentWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.clean_action_copy_last),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.wrapContentWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanedSnippetRow(
    snippet: CleanSnippet,
    onCopyClean: () -> Unit,
    onViewDiff: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    var menuExpanded by remember { mutableStateOf(false) }

    val (badgeContainer, badgeContent) = when (snippet.primaryArtifact) {
        ArtifactType.Citation -> {
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        }
        ArtifactType.Html -> {
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        }
        ArtifactType.Json -> {
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        }
        ArtifactType.Markdown -> {
            MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurface
        }
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        onClick = {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onViewDiff()
        },
        modifier = modifier.testTag("snippet_item_${snippet.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = badgeContainer,
                contentColor = badgeContent,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = snippet.primaryArtifact.icon,
                        contentDescription = stringResource(snippet.primaryArtifact.labelRes),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = snippet.previewTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.clean_item_subtitle,
                        snippet.artifactsStripped,
                        snippet.timestampLabel
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("snippet_overflow_${snippet.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_snippet_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    shape = MaterialTheme.shapes.medium
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.clean_menu_copy)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCopyClean()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.clean_menu_diff)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Difference,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onViewDiff()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.clean_menu_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CleanEmptyState(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.testTag("clean_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_empty_clean),
                contentDescription = null,
                modifier = Modifier.size(88.dp)
            )
            Text(
                text = stringResource(R.string.clean_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.clean_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BlankScratchpadDialog(
    onDismiss: () -> Unit,
    onScrubText: (String) -> Unit
) {
    var draftText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(
                text = stringResource(R.string.scratchpad_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.scratchpad_input_hint),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    minLines = 4,
                    maxLines = 8,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scratchpad_input_field")
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = { onScrubText(draftText) },
                enabled = draftText.isNotBlank(),
                shape = PillShape,
                modifier = Modifier
                    .wrapContentWidth()
                    .testTag("scratchpad_scrub_button")
            ) {
                Text(
                    text = stringResource(R.string.scratchpad_action_scrub),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.wrapContentWidth()
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = PillShape,
                modifier = Modifier.wrapContentWidth()
            ) {
                Text(
                    text = stringResource(R.string.dialog_close),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.wrapContentWidth()
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun CleanScreenPreview() {
    ScrubTheme(dynamicColor = false) {
        CleanScreen(
            snippets = defaultRecentSnippets(),
            activeRuleGroupCount = 4,
            isLoading = false,
            topContentPadding = 16.dp,
            bottomContentPadding = 96.dp,
            onPasteAndClean = {},
            onCopyLast = {},
            onCopySnippet = {},
            onInspectSnippet = {},
            onDeleteSnippet = {}
        )
    }
}

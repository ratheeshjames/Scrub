package com.scrub.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Difference
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.scrub.app.ui.theme.PillShape
import com.scrub.app.ui.theme.ScrubTheme

@Composable
fun HistoryScreen(
    items: List<CleanSnippet>,
    starredIds: Set<String>,
    searchQuery: String,
    activeFilter: ArtifactType?,
    isStarredOnly: Boolean,
    isLoading: Boolean,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
    onFilterSelected: (ArtifactType?) -> Unit,
    onStarredOnlyChanged: (Boolean) -> Unit,
    onClearSearchQuery: () -> Unit,
    onToggleStar: (String) -> Unit,
    onCopySnippet: (CleanSnippet) -> Unit,
    onInspectSnippet: (CleanSnippet) -> Unit,
    onDeleteSnippet: (CleanSnippet) -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .testTag("history_screen_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topContentPadding,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "history_filter_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = activeFilter == null && !isStarredOnly,
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onStarredOnlyChanged(false)
                        onFilterSelected(null)
                    },
                    shape = PillShape,
                    border = null,
                    colors = chipColors,
                    label = {
                        Text(
                            text = stringResource(R.string.history_filter_all),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.wrapContentWidth()
                        )
                    },
                    modifier = Modifier
                        .wrapContentWidth()
                        .testTag("history_chip_all")
                )

                FilterChip(
                    selected = isStarredOnly,
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onStarredOnlyChanged(!isStarredOnly)
                    },
                    shape = PillShape,
                    border = null,
                    colors = chipColors,
                    leadingIcon = {
                        Icon(
                            imageVector = if (isStarredOnly) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.history_filter_starred),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.wrapContentWidth()
                        )
                    },
                    modifier = Modifier
                        .wrapContentWidth()
                        .testTag("history_chip_starred")
                )

                ArtifactType.entries.forEach { category ->
                    val isSelected = activeFilter == category
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFilterSelected(if (isSelected) null else category)
                        },
                        shape = PillShape,
                        border = null,
                        colors = chipColors,
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(category.labelRes),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.wrapContentWidth()
                            )
                        },
                        modifier = Modifier
                            .wrapContentWidth()
                            .testTag("history_chip_${category.name.lowercase()}")
                    )
                }
            }
        }

        if (searchQuery.isNotBlank()) {
            item(key = "active_search_banner") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.history_search_active, searchQuery.trim()),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClearSearchQuery()
                        },
                        modifier = Modifier.testTag("history_clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (isLoading) {
            items(4, key = { "history_shimmer_$it" }) {
                ShimmerSnippetCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
        } else if (items.isEmpty()) {
            item(key = "history_empty_state") {
                HistoryEmptyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
        } else {
            items(
                items = items,
                key = { it.id }
            ) { snippet ->
                HistorySnippetCard(
                    snippet = snippet,
                    isStarred = snippet.id in starredIds,
                    onToggleStar = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleStar(snippet.id)
                    },
                    onCopyClean = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCopySnippet(snippet)
                    },
                    onViewDiff = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onInspectSnippet(snippet)
                    },
                    onDelete = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteSnippet(snippet)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
        }
    }
}

@Composable
private fun HistorySnippetCard(
    snippet: CleanSnippet,
    isStarred: Boolean,
    onToggleStar: () -> Unit,
    onCopyClean: () -> Unit,
    onViewDiff: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        onClick = onViewDiff,
        modifier = modifier.testTag("history_item_${snippet.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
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

            IconButton(
                onClick = onToggleStar,
                modifier = Modifier.testTag("history_star_${snippet.id}")
            ) {
                Icon(
                    imageVector = if (isStarred) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(R.string.cd_toggle_star),
                    tint = if (isStarred) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("history_overflow_${snippet.id}")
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
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryEmptyCard(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.testTag("history_empty_state")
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
                text = stringResource(R.string.history_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.history_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    ScrubTheme(dynamicColor = false) {
        HistoryScreen(
            items = defaultRecentSnippets(),
            starredIds = setOf("snippet_1"),
            searchQuery = "",
            activeFilter = null,
            isStarredOnly = false,
            isLoading = false,
            topContentPadding = 16.dp,
            bottomContentPadding = 96.dp,
            onFilterSelected = {},
            onStarredOnlyChanged = {},
            onClearSearchQuery = {},
            onToggleStar = {},
            onCopySnippet = {},
            onInspectSnippet = {},
            onDeleteSnippet = {}
        )
    }
}

package com.scrub.app.ui.navigation

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.scrub.app.ui.components.AccountSwitcherSheet
import com.scrub.app.ui.components.AddRuleDialog
import com.scrub.app.ui.components.DiffPreviewSheet
import com.scrub.app.ui.components.FloatingScrubSearchBar
import com.scrub.app.ui.components.SpeedDialFab
import com.scrub.app.ui.screens.BlankScratchpadDialog
import com.scrub.app.ui.screens.CleanScreen
import com.scrub.app.ui.screens.HistoryScreen
import com.scrub.app.ui.screens.RulesScreen
import com.scrub.app.ui.state.ScrubUiEvent
import com.scrub.app.ui.state.ScrubViewModel
import com.scrub.app.ui.theme.PillShape
import com.scrub.app.ui.theme.ScrubTheme
import kotlinx.coroutines.launch

private enum class ActiveScreen {
    Clean,
    Rules,
    History,
    Settings
}

@Composable
fun ScrubNavShell(
    viewModel: ScrubViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val hapticFeedback = LocalHapticFeedback.current
    val context = LocalContext.current
    val clipboardManager = remember(context) {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    var selectedTab by rememberSaveable { mutableStateOf(ScrubTab.Clean) }
    var selectedDrawerItem by rememberSaveable { mutableStateOf(ScrubDrawerItem.AllSnippets) }
    var activeScreen by rememberSaveable { mutableStateOf(ActiveScreen.Clean) }

    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var isSpeedDialExpanded by rememberSaveable { mutableStateOf(false) }
    var showScratchpadDialog by rememberSaveable { mutableStateOf(false) }
    var showAccountSwitcherSheet by rememberSaveable { mutableStateOf(false) }
    var showAddRuleDialog by rememberSaveable { mutableStateOf(false) }

    var collapsedSearchHeightPx by remember { mutableIntStateOf(0) }
    val searchTopInsetDp = with(LocalDensity.current) { collapsedSearchHeightPx.toDp() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                is ScrubUiEvent.ShowCleanedToast -> {
                    context.getString(R.string.clean_scrubbed_toast, event.strippedCount)
                }
                is ScrubUiEvent.ShowCopiedToast -> {
                    context.getString(R.string.clean_copied_message, event.strippedCount)
                }
                ScrubUiEvent.ShowClipboardEmpty -> {
                    context.getString(R.string.clean_clipboard_empty)
                }
                ScrubUiEvent.ShowSnippetDeleted -> {
                    context.getString(R.string.clean_deleted_message)
                }
                ScrubUiEvent.ShowHistoryCleared -> {
                    context.getString(R.string.account_history_cleared)
                }
                is ScrubUiEvent.ShowRuleAdded -> {
                    context.getString(R.string.add_rule_added_toast, event.ruleName)
                }
                ScrubUiEvent.ShowRuleDeleted -> {
                    context.getString(R.string.rules_deleted_message)
                }
                ScrubUiEvent.ShowBackupCopied -> {
                    context.getString(R.string.account_backup_copied)
                }
                ScrubUiEvent.ShowAbout -> {
                    context.getString(R.string.account_about_toast)
                }
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }
    BackHandler(enabled = isSearchExpanded) {
        isSearchExpanded = false
    }
    BackHandler(enabled = isSpeedDialExpanded) {
        isSpeedDialExpanded = false
    }
    BackHandler(
        enabled = !drawerState.isOpen &&
            !isSearchExpanded &&
            !isSpeedDialExpanded &&
            activeScreen != ActiveScreen.Clean
    ) {
        viewModel.onStarredOnlyChanged(false)
        selectedTab = ScrubTab.Clean
        selectedDrawerItem = ScrubDrawerItem.AllSnippets
        activeScreen = ActiveScreen.Clean
    }

    ModalNavigationDrawer(
        modifier = modifier.testTag("scrub_navigation_drawer"),
        drawerState = drawerState,
        gesturesEnabled = !isSearchExpanded,
        drawerContent = {
            ScrubDrawerContent(
                selectedItem = selectedDrawerItem,
                onItemSelected = { item ->
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isSpeedDialExpanded = false
                    selectedDrawerItem = item
                    when (item) {
                        ScrubDrawerItem.AllSnippets -> {
                            viewModel.onStarredOnlyChanged(false)
                            selectedTab = ScrubTab.History
                            activeScreen = ActiveScreen.History
                        }
                        ScrubDrawerItem.Starred -> {
                            viewModel.onStarredOnlyChanged(true)
                            selectedTab = ScrubTab.History
                            activeScreen = ActiveScreen.History
                        }
                        ScrubDrawerItem.CustomRules -> {
                            viewModel.onStarredOnlyChanged(false)
                            selectedTab = ScrubTab.Rules
                            activeScreen = ActiveScreen.Rules
                        }
                        ScrubDrawerItem.Settings -> {
                            activeScreen = ActiveScreen.Settings
                        }
                    }
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("scrub_shell_scaffold"),
                containerColor = MaterialTheme.colorScheme.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButton = {
                    AnimatedVisibility(
                        visible = activeScreen == ActiveScreen.Clean && !isSearchExpanded,
                        enter = fadeIn(animationSpec = tween(durationMillis = 180)) +
                            scaleIn(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                initialScale = 0.85f
                            ),
                        exit = fadeOut(animationSpec = tween(durationMillis = 120)) +
                            scaleOut(targetScale = 0.85f)
                    ) {
                        SpeedDialFab(
                            expanded = isSpeedDialExpanded,
                            onToggle = { isSpeedDialExpanded = !isSpeedDialExpanded },
                            onPasteClipboard = {
                                isSpeedDialExpanded = false
                                viewModel.pasteAndClean(clipboardManager, context)
                            },
                            onNewCustomRule = {
                                isSpeedDialExpanded = false
                                showAddRuleDialog = true
                            },
                            onBlankScratchpad = {
                                isSpeedDialExpanded = false
                                showScratchpadDialog = true
                            }
                        )
                    }
                },
                bottomBar = {
                    NavigationBar(
                        modifier = Modifier.testTag("scrub_bottom_nav"),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 0.dp
                    ) {
                        ScrubTab.entries.forEach { tab ->
                            val isSelected = when (tab) {
                                ScrubTab.Clean -> activeScreen == ActiveScreen.Clean
                                ScrubTab.Rules -> activeScreen == ActiveScreen.Rules
                                ScrubTab.History -> activeScreen == ActiveScreen.History
                            }
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    hapticFeedback.performHapticFeedback(
                                        HapticFeedbackType.TextHandleMove
                                    )
                                    isSpeedDialExpanded = false
                                    selectedTab = tab
                                    activeScreen = when (tab) {
                                        ScrubTab.Clean -> {
                                            viewModel.onStarredOnlyChanged(false)
                                            ActiveScreen.Clean
                                        }
                                        ScrubTab.Rules -> {
                                            viewModel.onStarredOnlyChanged(false)
                                            selectedDrawerItem = ScrubDrawerItem.CustomRules
                                            ActiveScreen.Rules
                                        }
                                        ScrubTab.History -> {
                                            viewModel.onStarredOnlyChanged(false)
                                            selectedDrawerItem = ScrubDrawerItem.AllSnippets
                                            ActiveScreen.History
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = null
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = activeScreen,
                    transitionSpec = {
                        (fadeIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialOffsetY = { it / 28 }
                        )) togetherWith fadeOut(
                            animationSpec = tween(durationMillis = 120)
                        )
                    },
                    label = "scrub_screen_transition"
                ) { screen ->
                    when (screen) {
                        ActiveScreen.Clean -> CleanScreen(
                            snippets = uiState.historyItems,
                            activeRuleGroupCount = uiState.activeRuleGroupCount,
                            isLoading = uiState.isLoading,
                            topContentPadding = searchTopInsetDp + 16.dp,
                            bottomContentPadding = innerPadding.calculateBottomPadding() + 96.dp,
                            onPasteAndClean = {
                                isSpeedDialExpanded = false
                                viewModel.pasteAndClean(clipboardManager, context)
                            },
                            onCopyLast = {
                                isSpeedDialExpanded = false
                                viewModel.copyLast(clipboardManager)
                            },
                            onCopySnippet = { snippet ->
                                viewModel.copyCleanText(snippet, clipboardManager)
                            },
                            onInspectSnippet = { snippet ->
                                isSpeedDialExpanded = false
                                viewModel.onSelectSnippet(snippet)
                            },
                            onDeleteSnippet = { snippet ->
                                viewModel.onDeleteSnippet(snippet)
                            }
                        )
                        ActiveScreen.Rules -> RulesScreen(
                            ruleGroups = uiState.ruleGroups,
                            customRules = uiState.customRules,
                            topContentPadding = searchTopInsetDp + 16.dp,
                            bottomContentPadding = innerPadding.calculateBottomPadding() + 24.dp,
                            onToggleRuleGroup = { id, enabled ->
                                viewModel.onToggleRuleGroup(id, enabled)
                            },
                            onOpenAddRule = {
                                showAddRuleDialog = true
                            },
                            onDeleteCustomRule = { rule ->
                                viewModel.onDeleteCustomRule(rule.id)
                            }
                        )
                        ActiveScreen.History -> HistoryScreen(
                            items = uiState.filteredHistoryItems,
                            starredIds = uiState.starredIds,
                            searchQuery = uiState.searchQuery,
                            activeFilter = uiState.activeFilter,
                            isStarredOnly = uiState.isStarredOnly,
                            isLoading = uiState.isLoading,
                            topContentPadding = searchTopInsetDp + 16.dp,
                            bottomContentPadding = innerPadding.calculateBottomPadding() + 24.dp,
                            onFilterSelected = { filter ->
                                viewModel.onFilterSelected(filter)
                            },
                            onStarredOnlyChanged = { starred ->
                                viewModel.onStarredOnlyChanged(starred)
                                selectedDrawerItem = if (starred) {
                                    ScrubDrawerItem.Starred
                                } else {
                                    ScrubDrawerItem.AllSnippets
                                }
                            },
                            onClearSearchQuery = {
                                viewModel.onSearchQueryChange("")
                            },
                            onToggleStar = { snippetId ->
                                viewModel.onToggleStar(snippetId)
                            },
                            onCopySnippet = { snippet ->
                                viewModel.copyCleanText(snippet, clipboardManager)
                            },
                            onInspectSnippet = { snippet ->
                                viewModel.onSelectSnippet(snippet)
                            },
                            onDeleteSnippet = { snippet ->
                                viewModel.onDeleteSnippet(snippet)
                            }
                        )
                        ActiveScreen.Settings -> ScreenPlaceholder(
                            icon = Icons.Rounded.Settings,
                            titleRes = R.string.placeholder_settings_title,
                            bodyRes = R.string.placeholder_settings_body,
                            badgeRes = R.string.drawer_settings,
                            tag = "screen_placeholder_settings",
                            modifier = Modifier.padding(
                                top = searchTopInsetDp + 16.dp,
                                bottom = innerPadding.calculateBottomPadding()
                            )
                        )
                    }
                }
            }

            FloatingScrubSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                onSearch = { query ->
                    viewModel.onSearchQueryChange(query)
                    viewModel.onStarredOnlyChanged(false)
                    selectedTab = ScrubTab.History
                    selectedDrawerItem = ScrubDrawerItem.AllSnippets
                    activeScreen = ActiveScreen.History
                },
                expanded = isSearchExpanded,
                onExpandedChange = { expanded ->
                    if (expanded) isSpeedDialExpanded = false
                    isSearchExpanded = expanded
                },
                onMenuClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isSpeedDialExpanded = false
                    coroutineScope.launch { drawerState.open() }
                },
                onAvatarClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isSpeedDialExpanded = false
                    showAccountSwitcherSheet = true
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .onSizeChanged { size ->
                        if (!isSearchExpanded) {
                            collapsedSearchHeightPx = size.height
                        }
                    }
            )
        }
    }

    if (showAccountSwitcherSheet) {
        AccountSwitcherSheet(
            onDismiss = { showAccountSwitcherSheet = false },
            onExportRulesBackup = {
                viewModel.exportRulesBackup(clipboardManager)
                showAccountSwitcherSheet = false
            },
            onOpenPreferences = {
                showAccountSwitcherSheet = false
                selectedDrawerItem = ScrubDrawerItem.Settings
                activeScreen = ActiveScreen.Settings
            },
            onClearHistory = {
                viewModel.onClearHistory()
                showAccountSwitcherSheet = false
            },
            onAboutScrub = {
                showAccountSwitcherSheet = false
                viewModel.showAboutInfo()
            }
        )
    }

    uiState.selectedSnippet?.let { snippet ->
        DiffPreviewSheet(
            snippet = snippet,
            onDismiss = { viewModel.onSelectSnippet(null) },
            onCopyCleanText = { target ->
                viewModel.copyCleanText(target, clipboardManager)
                viewModel.onSelectSnippet(null)
            }
        )
    }

    if (showAddRuleDialog) {
        AddRuleDialog(
            onDismiss = { showAddRuleDialog = false },
            onAddRule = { rule ->
                viewModel.onAddCustomRule(rule)
                showAddRuleDialog = false
            }
        )
    }

    if (showScratchpadDialog) {
        BlankScratchpadDialog(
            onDismiss = { showScratchpadDialog = false },
            onScrubText = { rawText ->
                showScratchpadDialog = false
                viewModel.scrubManualInput(rawText, clipboardManager)
            }
        )
    }
}

@Composable
private fun ScrubDrawerContent(
    selectedItem: ScrubDrawerItem,
    onItemSelected: (ScrubDrawerItem) -> Unit
) {
    ModalDrawerSheet(
        drawerShape = MaterialTheme.shapes.extraLarge,
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .widthIn(max = 320.dp)
            .testTag("scrub_drawer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.drawer_header_subtitle),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ScrubDrawerItem.entries.forEach { item ->
                val isSelected = selectedItem == item
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = stringResource(item.labelRes),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    selected = isSelected,
                    onClick = { onItemSelected(item) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = null
                        )
                    },
                    shape = PillShape,
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(item.testTag)
                )
            }
        }
    }
}

@Composable
private fun ScreenPlaceholder(
    icon: ImageVector,
    @StringRes titleRes: Int,
    @StringRes bodyRes: Int,
    @StringRes badgeRes: Int,
    tag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(badgeRes),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScrubNavShellPreview() {
    ScrubTheme(dynamicColor = false) {
        ScrubNavShell(viewModel = ScrubViewModel(initialLoadingDelayMs = 0L))
    }
}

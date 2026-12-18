package com.scrub.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

sealed interface ScrubDestination {
    @get:StringRes
    val labelRes: Int
    val selectedIcon: ImageVector
    val unselectedIcon: ImageVector
    val testTag: String
}

enum class ScrubTab(
    @StringRes override val labelRes: Int,
    override val selectedIcon: ImageVector,
    override val unselectedIcon: ImageVector,
    override val testTag: String
) : ScrubDestination {
    Clean(
        labelRes = R.string.nav_clean,
        selectedIcon = Icons.Rounded.AutoFixHigh,
        unselectedIcon = Icons.Outlined.AutoFixHigh,
        testTag = "nav_tab_clean"
    ),
    Rules(
        labelRes = R.string.nav_rules,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_tab_rules"
    ),
    History(
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_history"
    )
}

enum class ScrubDrawerItem(
    @StringRes override val labelRes: Int,
    override val selectedIcon: ImageVector,
    override val unselectedIcon: ImageVector,
    override val testTag: String
) : ScrubDestination {
    AllSnippets(
        labelRes = R.string.drawer_all_snippets,
        selectedIcon = Icons.Rounded.Inbox,
        unselectedIcon = Icons.Outlined.Inbox,
        testTag = "drawer_item_all_snippets"
    ),
    Starred(
        labelRes = R.string.drawer_starred,
        selectedIcon = Icons.Rounded.Star,
        unselectedIcon = Icons.Outlined.StarOutline,
        testTag = "drawer_item_starred"
    ),
    CustomRules(
        labelRes = R.string.drawer_custom_rules,
        selectedIcon = Icons.Rounded.Rule,
        unselectedIcon = Icons.Outlined.Rule,
        testTag = "drawer_item_custom_rules"
    ),
    Settings(
        labelRes = R.string.drawer_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "drawer_item_settings"
    )
}

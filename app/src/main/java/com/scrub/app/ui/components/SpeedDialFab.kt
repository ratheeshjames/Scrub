package com.scrub.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.scrub.app.ui.theme.PillShape
import kotlinx.coroutines.delay

private data class SpeedDialAction(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun SpeedDialFab(
    expanded: Boolean,
    onToggle: () -> Unit,
    onPasteClipboard: () -> Unit,
    onNewCustomRule: () -> Unit,
    onBlankScratchpad: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val mainFabInteraction = remember { MutableInteractionSource() }
    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "speed_dial_icon_rotation"
    )

    val actions = listOf(
        SpeedDialAction(
            labelRes = R.string.fab_paste_clipboard,
            icon = Icons.Rounded.ContentPaste,
            testTag = "speed_dial_paste_clipboard",
            onClick = onPasteClipboard
        ),
        SpeedDialAction(
            labelRes = R.string.fab_new_rule,
            icon = Icons.Rounded.Rule,
            testTag = "speed_dial_new_rule",
            onClick = onNewCustomRule
        ),
        SpeedDialAction(
            labelRes = R.string.fab_blank_scratchpad,
            icon = Icons.Rounded.EditNote,
            testTag = "speed_dial_blank_scratchpad",
            onClick = onBlankScratchpad
        )
    )

    Column(
        modifier = modifier.wrapContentWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.wrapContentWidth(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            actions.forEachIndexed { index, action ->
                var itemVisible by remember { mutableStateOf(expanded) }
                LaunchedEffect(expanded) {
                    if (expanded) {
                        delay((actions.lastIndex - index) * 40L)
                        itemVisible = true
                    } else {
                        delay(index * 25L)
                        itemVisible = false
                    }
                }

                AnimatedVisibility(
                    visible = itemVisible,
                    enter = fadeIn(animationSpec = tween(durationMillis = 180)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialOffsetY = { it / 2 }
                        ) +
                        scaleIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialScale = 0.88f,
                            transformOrigin = TransformOrigin(1f, 1f)
                        ),
                    exit = fadeOut(animationSpec = tween(durationMillis = 120)) +
                        slideOutVertically(
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            targetOffsetY = { it / 3 }
                        ) +
                        scaleOut(
                            targetScale = 0.88f,
                            transformOrigin = TransformOrigin(1f, 1f)
                        )
                ) {
                    SpeedDialPillButton(
                        label = stringResource(action.labelRes),
                        icon = action.icon,
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            action.onClick()
                        },
                        modifier = Modifier.testTag(action.testTag)
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                hapticFeedback.performHapticFeedback(
                    if (!expanded) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                )
                onToggle()
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 3.dp,
                pressedElevation = 6.dp
            ),
            interactionSource = mainFabInteraction,
            modifier = Modifier
                .pressBounceScale(mainFabInteraction, pressedScale = 0.93f)
                .testTag("speed_dial_main_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_speed_dial_main),
                modifier = Modifier
                    .size(26.dp)
                    .rotate(iconRotation)
            )
        }
    }
}

@Composable
private fun SpeedDialPillButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        shape = PillShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shadowElevation = 2.dp,
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .wrapContentWidth()
            .pressBounceScale(interactionSource)
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.wrapContentWidth()
            )
        }
    }
}

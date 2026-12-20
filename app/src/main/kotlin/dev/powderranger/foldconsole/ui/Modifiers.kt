package dev.powderranger.foldconsole.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

/** Standard press feedback for pills and tabs, kept in one place so a skin can restyle it later. */
fun Modifier.pressable(onClick: () -> Unit): Modifier = composed {
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = ripple(), onClick = onClick)
}

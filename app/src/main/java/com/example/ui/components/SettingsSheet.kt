package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnimalTheme
import com.example.model.Player
import com.example.ui.theme.CritterTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    theme: AnimalTheme,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    starter: Player,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectStarter: (Player) -> Unit,
    onResetScores: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = CritterTheme.palette
    var scoresClearedBanner by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 48.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceCardLip)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_settings_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = palette.textPrimary
                    )
                }
            }

            SettingToggleRow(
                icon = Icons.Rounded.GraphicEq,
                iconTint = palette.p1Color,
                iconBg = palette.p1Soft,
                title = stringResource(R.string.settings_sound),
                subtitle = stringResource(R.string.settings_sound_desc),
                checked = soundEnabled,
                onToggle = onToggleSound,
                testTag = "settings_sound_toggle"
            )

            SettingToggleRow(
                icon = Icons.Rounded.Vibration,
                iconTint = palette.p2Color,
                iconBg = palette.p2Soft,
                title = stringResource(R.string.settings_haptics),
                subtitle = stringResource(R.string.settings_haptics_desc),
                checked = hapticsEnabled,
                onToggle = onToggleHaptics,
                testTag = "settings_haptics_toggle"
            )

            // Who goes first selector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.bgTop.copy(alpha = 0.65f))
                    .border(1.5.dp, palette.surfaceCardLip, RoundedCornerShape(22.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_starter),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StarterChip(
                        theme = theme,
                        player = Player.ONE,
                        selected = starter == Player.ONE,
                        accentColor = palette.p1Color,
                        softColor = palette.p1Soft,
                        onClick = { onSelectStarter(Player.ONE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("starter_player_one")
                    )
                    StarterChip(
                        theme = theme,
                        player = Player.TWO,
                        selected = starter == Player.TWO,
                        accentColor = palette.p2Color,
                        softColor = palette.p2Soft,
                        onClick = { onSelectStarter(Player.TWO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("starter_player_two")
                    )
                }
            }

            // Reset scores chunky pill button
            val resetShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(
                        if (scoresClearedBanner) palette.accent.copy(alpha = 0.45f) else palette.p1Color.copy(alpha = 0.25f),
                        resetShape
                    )
                    .padding(bottom = 3.dp)
                    .clip(resetShape)
                    .background(
                        if (scoresClearedBanner) palette.accentContainer else Color(0xFFFFF1F2),
                        resetShape
                    )
                    .border(
                        1.5.dp,
                        if (scoresClearedBanner) palette.accent else Color(0xFFFDA4AF),
                        resetShape
                    )
                    .clickable(
                        interactionSource = null,
                        indication = ripple(bounded = true),
                        onClick = {
                            onResetScores()
                            scoresClearedBanner = true
                        }
                    )
                    .testTag("reset_scores_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = if (scoresClearedBanner) palette.onAccentContainer else Color(0xFFBE123C),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (scoresClearedBanner) R.string.settings_reset_confirm else R.string.settings_reset_scores
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (scoresClearedBanner) palette.onAccentContainer else Color(0xFFBE123C)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    val palette = CritterTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.bgTop.copy(alpha = 0.65f))
            .border(1.5.dp, palette.surfaceCardLip, RoundedCornerShape(22.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.primary,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.surfaceCardLip.copy(alpha = 0.6f)
            )
        )
    }
}

@Composable
private fun StarterChip(
    theme: AnimalTheme,
    player: Player,
    selected: Boolean,
    accentColor: Color,
    softColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = CritterTheme.palette
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(if (selected) softColor else palette.surfaceCard)
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected) accentColor else palette.surfaceCardLip,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        AnimalAvatar(
            kind = theme.animalFor(player),
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = theme.shortNameFor(player),
            style = MaterialTheme.typography.labelLarge,
            color = palette.textPrimary,
            maxLines = 1
        )
    }
}

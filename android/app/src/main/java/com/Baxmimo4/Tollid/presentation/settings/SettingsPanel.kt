package com.Baxmimo4.Tollid.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.Disabled
import com.Baxmimo4.Tollid.core.theme.SnowBgDeep
import com.Baxmimo4.Tollid.core.theme.SnowBgMid
import com.Baxmimo4.Tollid.core.theme.SnowBgTop
import com.Baxmimo4.Tollid.core.theme.SurfaceWhite
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.theme.TokenPlum
import com.Baxmimo4.Tollid.core.ui.ClayCard
import com.Baxmimo4.Tollid.core.ui.MenuBlobs
import com.Baxmimo4.Tollid.core.ui.ScreenHeader
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.domain.model.DropSide
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.presentation.dialog.ConfirmDialog

@Composable
fun SettingsRoute(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        settingsViewModel.refresh()
    }

    SettingsPanel(
        state = state,
        onSnow = { density -> settingsViewModel.setSnow(density) },
        onAimGuide = { enabled -> settingsViewModel.setAimGuide(enabled) },
        onDropSide = { side -> settingsViewModel.setDropSide(side) },
        onAskReset = { settingsViewModel.askReset() },
        onCancelReset = { settingsViewModel.cancelReset() },
        onConfirmReset = { settingsViewModel.confirmReset() },
        onMenu = onMenu
    )
}

@Composable
fun SettingsPanel(
    state: SettingsUiState,
    onSnow: (SnowDensity) -> Unit,
    onAimGuide: (Boolean) -> Unit,
    onDropSide: (DropSide) -> Unit,
    onAskReset: () -> Unit,
    onCancelReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onLabel = stringResource(R.string.state_on)
    val offLabel = stringResource(R.string.state_off)

    SnowfallBackground(
        density = state.options.snow,
        gradient = listOf(SnowBgTop, SnowBgMid, SnowBgDeep),
        imageAlpha = 0.45f,
        overlayAlpha = 0.9f,
        modifier = modifier,
        blobs = MenuBlobs,
        flakeColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ScreenHeader(title = stringResource(R.string.settings))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                ClayCard(modifier = Modifier.fillMaxWidth(), accent = AccentFrost, corner = 22.dp) {
                    Text(
                        text = stringResource(R.string.set_snowfall),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SegmentOption(
                            label = stringResource(R.string.opt_full),
                            selected = state.options.snow == SnowDensity.FULL,
                            onSelect = { onSnow(SnowDensity.FULL) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentOption(
                            label = stringResource(R.string.opt_light),
                            selected = state.options.snow == SnowDensity.LIGHT,
                            onSelect = { onSnow(SnowDensity.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentOption(
                            label = stringResource(R.string.opt_off),
                            selected = state.options.snow == SnowDensity.OFF,
                            onSelect = { onSnow(SnowDensity.OFF) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                ClayCard(modifier = Modifier.fillMaxWidth(), accent = AccentPink, corner = 22.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                stateDescription = if (state.options.aimGuide) onLabel else offLabel
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.set_aim),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Switch(
                            checked = state.options.aimGuide,
                            onCheckedChange = onAimGuide,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SurfaceWhite,
                                checkedTrackColor = AccentPink,
                                uncheckedThumbColor = SurfaceWhite,
                                uncheckedTrackColor = Disabled
                            )
                        )
                    }
                }

                ClayCard(modifier = Modifier.fillMaxWidth(), accent = AccentFrost, corner = 22.dp) {
                    Text(
                        text = stringResource(R.string.set_dropside),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SegmentOption(
                            label = stringResource(R.string.opt_left),
                            selected = state.options.dropSide == DropSide.LEFT,
                            onSelect = { onDropSide(DropSide.LEFT) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentOption(
                            label = stringResource(R.string.opt_right),
                            selected = state.options.dropSide == DropSide.RIGHT,
                            onSelect = { onDropSide(DropSide.RIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                SecondaryButton(
                    text = stringResource(R.string.reset_progress),
                    onClick = onAskReset,
                    accent = AccentPink,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                accent = TokenPlum,
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = stringResource(R.string.cd_home),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (state.confirmReset) {
        ConfirmDialog(
            title = stringResource(R.string.reset_title),
            body = stringResource(R.string.reset_body),
            confirmText = stringResource(R.string.reset),
            cancelText = stringResource(R.string.cancel),
            onConfirm = onConfirmReset,
            onCancel = onCancelReset
        )
    }
}

@Composable
private fun SegmentOption(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) AccentFrost.copy(alpha = 0.22f) else SurfaceWhite.copy(alpha = 0.7f))
            .border(
                1.5.dp,
                if (selected) AccentFrost else Disabled,
                shape
            )
            .clickable(onClick = onSelect),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) AccentFrost else TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

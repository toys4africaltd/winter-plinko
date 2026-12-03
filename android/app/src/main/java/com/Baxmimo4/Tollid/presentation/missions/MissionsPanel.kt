package com.Baxmimo4.Tollid.presentation.missions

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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.Baxmimo4.Tollid.core.theme.FrostBgDeep
import com.Baxmimo4.Tollid.core.theme.FrostBgMid
import com.Baxmimo4.Tollid.core.theme.FrostBgTop
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.theme.TokenPlum
import com.Baxmimo4.Tollid.core.ui.ClayCard
import com.Baxmimo4.Tollid.core.ui.MenuBlobs
import com.Baxmimo4.Tollid.core.ui.ProgressTrack
import com.Baxmimo4.Tollid.core.ui.ScreenHeader
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowBalancePill
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.domain.model.MissionCard

@Composable
fun MissionsRoute(onMenu: () -> Unit) {
    val missionsViewModel: MissionsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by missionsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        missionsViewModel.refresh()
    }

    MissionsPanel(
        state = state,
        onClaim = { missionId -> missionsViewModel.claim(missionId) },
        onMenu = onMenu
    )
}

@Composable
fun MissionsPanel(
    state: MissionsUiState,
    onClaim: (String) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    SnowfallBackground(
        density = state.snow,
        gradient = listOf(FrostBgTop, FrostBgMid, FrostBgDeep),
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
            ScreenHeader(
                title = stringResource(R.string.missions_title),
                trailing = { SnowBalancePill(amount = state.snowflakes) }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                state.missions.forEach { mission ->
                    MissionRow(mission = mission, onClaim = onClaim)
                }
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
}

@Composable
private fun MissionRow(mission: MissionCard, onClaim: (String) -> Unit) {
    val description = stringResource(
        R.string.mission_state,
        mission.progress,
        mission.template.target
    )
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = description },
        accent = if (mission.complete) AccentPink else AccentFrost,
        corner = 22.dp
    ) {
        Text(
            text = stringResource(mission.template.titleRes),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                ProgressTrack(
                    progress = mission.progress.toFloat() / mission.template.target.toFloat(),
                    accent = if (mission.complete) AccentPink else AccentFrost,
                    height = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = stringResource(
                    R.string.value_fraction,
                    mission.progress,
                    mission.template.target
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.mission_reward, mission.template.reward),
                style = MaterialTheme.typography.labelSmall,
                color = AccentFrost,
                textAlign = TextAlign.Start
            )
            SecondaryButton(
                text = stringResource(R.string.claim),
                onClick = { onClaim(mission.template.id) },
                enabled = mission.complete,
                accent = AccentPink,
                height = 48.dp,
                modifier = Modifier.width(120.dp)
            )
        }
    }
}

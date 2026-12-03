package com.Baxmimo4.Tollid.presentation.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.Disabled
import com.Baxmimo4.Tollid.core.theme.DisabledText
import com.Baxmimo4.Tollid.core.theme.ResultBgDeep
import com.Baxmimo4.Tollid.core.theme.ResultBgMid
import com.Baxmimo4.Tollid.core.theme.ResultBgTop
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.theme.TokenPlum
import com.Baxmimo4.Tollid.core.ui.ClayCard
import com.Baxmimo4.Tollid.core.ui.MenuBlobs
import com.Baxmimo4.Tollid.core.ui.PrimaryButton
import com.Baxmimo4.Tollid.core.ui.ScreenHeader
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowBalancePill
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.core.ui.TokenEmblem
import com.Baxmimo4.Tollid.core.ui.tokenColor
import com.Baxmimo4.Tollid.domain.model.SetBonus
import com.Baxmimo4.Tollid.presentation.dialog.CardRevealDialog

@Composable
fun CollectionRoute(onMenu: () -> Unit) {
    val collectionViewModel: CollectionViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by collectionViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        collectionViewModel.refresh()
    }

    CollectionPanel(
        state = state,
        onOpenPack = { collectionViewModel.openPack() },
        onDismissReveal = { collectionViewModel.dismissReveal() },
        onMenu = onMenu
    )
}

@Composable
fun CollectionPanel(
    state: CollectionUiState,
    onOpenPack: () -> Unit,
    onDismissReveal: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val packHint = stringResource(R.string.pack_needs)

    SnowfallBackground(
        density = state.snow,
        gradient = listOf(ResultBgTop, ResultBgMid, ResultBgDeep),
        imageAlpha = 0.42f,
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
                title = stringResource(R.string.collection_title),
                trailing = { SnowBalancePill(amount = state.snowflakes) }
            )

            if (state.unlockedCount == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.collection_empty),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.sets) { group ->
                        SetSection(group = group)
                    }
                }
            }

            PrimaryButton(
                text = stringResource(R.string.open_pack),
                onClick = onOpenPack,
                enabled = state.packAffordable && state.packAvailable,
                height = 64.dp,
                textStyle = MaterialTheme.typography.titleMedium,
                stateInfo = if (state.packAffordable) null else packHint,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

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

    val revealed = state.revealed
    if (revealed != null) {
        CardRevealDialog(card = revealed, onClose = onDismissReveal)
    }
}

@Composable
private fun SetSection(group: CollectionSetUi) {
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        accent = AccentPink,
        corner = 22.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(group.set.nameRes),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.value_fraction, group.owned, group.total),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                if (group.owned == group.total) {
                    Text(
                        text = stringResource(
                            if (group.bonus == SetBonus.EXTRA_TOKEN) {
                                R.string.set_bonus_token
                            } else {
                                R.string.set_bonus_ribbon
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentPink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            group.cards.forEach { entry ->
                val accent = tokenColor(entry.card.token)
                val label = stringResource(if (entry.unlocked) entry.card.nameRes else R.string.locked)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .semantics { stateDescription = label },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (entry.unlocked) accent.copy(alpha = 0.2f) else Disabled.copy(alpha = 0.5f)
                            )
                            .border(
                                1.5.dp,
                                if (entry.unlocked) accent.copy(alpha = 0.7f) else Disabled,
                                RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        TokenEmblem(
                            type = entry.card.token,
                            size = 44.dp,
                            dimmed = !entry.unlocked,
                            decorative = true
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (entry.unlocked) TextPrimary else DisabledText,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

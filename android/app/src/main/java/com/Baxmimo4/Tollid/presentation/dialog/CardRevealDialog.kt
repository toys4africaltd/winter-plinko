package com.Baxmimo4.Tollid.presentation.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.ui.ClayCard
import com.Baxmimo4.Tollid.core.ui.PrimaryButton
import com.Baxmimo4.Tollid.core.ui.TokenEmblem
import com.Baxmimo4.Tollid.core.ui.tokenColor
import com.Baxmimo4.Tollid.domain.model.PictureCard

@Composable
fun CardRevealDialog(card: PictureCard, onClose: () -> Unit) {
    val accent = tokenColor(card.token)
    Dialog(onDismissRequest = onClose) {
        ClayCard(
            modifier = Modifier.width(300.dp),
            accent = accent,
            corner = 28.dp,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.new_card),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                TokenEmblem(type = card.token, size = 76.dp, decorative = true)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(card.nameRes),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(card.captionRes),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryButton(
                text = stringResource(R.string.close),
                onClick = onClose,
                height = 56.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

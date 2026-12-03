package com.Baxmimo4.Tollid.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.SurfaceWhite
import com.Baxmimo4.Tollid.domain.model.TokenType

@Composable
fun SnowBalancePill(
    amount: Int,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(SurfaceWhite.copy(alpha = 0.85f))
            .border(1.dp, AccentPink.copy(alpha = 0.35f), shape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TokenEmblem(type = TokenType.SNOWFLAKE, size = 18.dp, decorative = true)
        Text(
            text = stringResource(R.string.snow_balance, amount),
            style = MaterialTheme.typography.labelSmall,
            color = AccentFrost,
            maxLines = 1
        )
    }
}

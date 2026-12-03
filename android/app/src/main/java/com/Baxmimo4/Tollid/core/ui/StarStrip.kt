package com.Baxmimo4.Tollid.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.theme.Disabled
import com.Baxmimo4.Tollid.core.theme.TokenGold

@Composable
fun StarStrip(
    earned: Int,
    modifier: Modifier = Modifier,
    total: Int = 3,
    size: Dp = 20.dp
) {
    val description = stringResource(R.string.result_stars, earned)
    Row(
        modifier = modifier.semantics { stateDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val lit = index < earned
            val scale by animateFloatAsState(
                targetValue = if (lit) 1f else 0.82f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 320f),
                label = "starScale"
            )
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_star),
                contentDescription = null,
                tint = if (lit) TokenGold else Disabled,
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            )
        }
    }
}

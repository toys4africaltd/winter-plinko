package com.Baxmimo4.Tollid.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.SurfaceWhite

@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    accent: Color = AccentPink,
    fill: Color = SurfaceWhite.copy(alpha = 0.92f),
    corner: Dp = 24.dp,
    elevation: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(corner),
                spotColor = accent.copy(alpha = 0.45f),
                ambientColor = accent.copy(alpha = 0.22f)
            )
            .clip(RoundedCornerShape(corner))
            .background(fill)
            .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(corner))
            .padding(contentPadding),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = verticalArrangement,
        content = content
    )
}

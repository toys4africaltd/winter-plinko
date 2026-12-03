package com.Baxmimo4.Tollid.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.theme.TokenCandy
import com.Baxmimo4.Tollid.core.theme.TokenFrost
import com.Baxmimo4.Tollid.core.theme.TokenGold
import com.Baxmimo4.Tollid.core.theme.TokenPine
import com.Baxmimo4.Tollid.core.theme.TokenPlum
import com.Baxmimo4.Tollid.domain.model.TokenType

fun tokenDrawable(type: TokenType): Int = when (type) {
    TokenType.STAR -> R.drawable.sprite_1
    TokenType.BAUBLE -> R.drawable.sprite_2
    TokenType.GIFT -> R.drawable.sprite_3
    TokenType.SNOWFLAKE -> R.drawable.sprite_4
    TokenType.CANDY -> R.drawable.sprite_5
}

fun tokenNameRes(type: TokenType): Int = when (type) {
    TokenType.STAR -> R.string.token_star
    TokenType.BAUBLE -> R.string.token_bauble
    TokenType.GIFT -> R.string.token_gift
    TokenType.SNOWFLAKE -> R.string.token_snowflake
    TokenType.CANDY -> R.string.token_candy
}

fun tokenColor(type: TokenType): Color = when (type) {
    TokenType.STAR -> TokenGold
    TokenType.BAUBLE -> TokenPine
    TokenType.GIFT -> TokenPlum
    TokenType.SNOWFLAKE -> TokenFrost
    TokenType.CANDY -> TokenCandy
}

@Composable
fun TokenEmblem(
    type: TokenType,
    size: Dp,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    decorative: Boolean = false
) {
    Image(
        painter = painterResource(tokenDrawable(type)),
        contentDescription = if (decorative) null else stringResource(tokenNameRes(type)),
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit,
        alpha = if (dimmed) 0.30f else 1f
    )
}

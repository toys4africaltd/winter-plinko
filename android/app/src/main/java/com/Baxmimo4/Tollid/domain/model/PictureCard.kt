package com.Baxmimo4.Tollid.domain.model

data class PictureCard(
    val id: String,
    val setId: String,
    val nameRes: Int,
    val captionRes: Int,
    val token: TokenType
)

enum class SetBonus {
    EXTRA_TOKEN,
    EXTRA_RIBBON
}

data class CardSet(
    val id: String,
    val nameRes: Int,
    val bonus: SetBonus
)

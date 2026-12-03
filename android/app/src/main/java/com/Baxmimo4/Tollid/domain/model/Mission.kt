package com.Baxmimo4.Tollid.domain.model

enum class MissionGoal {
    MATCHES,
    RIBBON_PEGS,
    STARS,
    CLEAN_LEVEL,
    CARDS,
    MULTIPLIER
}

data class MissionTemplate(
    val id: String,
    val titleRes: Int,
    val goal: MissionGoal,
    val target: Int,
    val reward: Int
)

data class MissionState(
    val id: String,
    val progress: Int
)

data class MissionCard(
    val template: MissionTemplate,
    val progress: Int
) {
    val complete: Boolean get() = progress >= template.target
}

package com.Baxmimo4.Tollid.data.sample

import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.domain.model.CardSet
import com.Baxmimo4.Tollid.domain.model.MissionGoal
import com.Baxmimo4.Tollid.domain.model.MissionTemplate
import com.Baxmimo4.Tollid.domain.model.PictureCard
import com.Baxmimo4.Tollid.domain.model.SetBonus
import com.Baxmimo4.Tollid.domain.model.TokenType

object SampleData {

    const val SET_VILLAGE = "village"
    const val SET_FOREST = "forest"
    const val SET_TREATS = "treats"
    const val SET_NIGHT = "night"

    val cardSets: List<CardSet> = listOf(
        CardSet(SET_VILLAGE, R.string.set_village, SetBonus.EXTRA_TOKEN),
        CardSet(SET_FOREST, R.string.set_forest, SetBonus.EXTRA_TOKEN),
        CardSet(SET_TREATS, R.string.set_treats, SetBonus.EXTRA_RIBBON),
        CardSet(SET_NIGHT, R.string.set_night, SetBonus.EXTRA_RIBBON)
    )

    val cards: List<PictureCard> = listOf(
        PictureCard("lantern", SET_VILLAGE, R.string.card_lantern, R.string.card_lantern_note, TokenType.GIFT),
        PictureCard("bakery", SET_VILLAGE, R.string.card_bakery, R.string.card_bakery_note, TokenType.GIFT),
        PictureCard("bridge", SET_VILLAGE, R.string.card_bridge, R.string.card_bridge_note, TokenType.GIFT),
        PictureCard("fox", SET_FOREST, R.string.card_fox, R.string.card_fox_note, TokenType.BAUBLE),
        PictureCard("owl", SET_FOREST, R.string.card_owl, R.string.card_owl_note, TokenType.BAUBLE),
        PictureCard("deer", SET_FOREST, R.string.card_deer, R.string.card_deer_note, TokenType.BAUBLE),
        PictureCard("cocoa", SET_TREATS, R.string.card_cocoa, R.string.card_cocoa_note, TokenType.CANDY),
        PictureCard("gingerbread", SET_TREATS, R.string.card_gingerbread, R.string.card_gingerbread_note, TokenType.CANDY),
        PictureCard("candycane", SET_TREATS, R.string.card_candycane, R.string.card_candycane_note, TokenType.CANDY),
        PictureCard("aurora", SET_NIGHT, R.string.card_aurora, R.string.card_aurora_note, TokenType.STAR),
        PictureCard("comet", SET_NIGHT, R.string.card_comet, R.string.card_comet_note, TokenType.STAR),
        PictureCard("northstar", SET_NIGHT, R.string.card_northstar, R.string.card_northstar_note, TokenType.STAR)
    )

    val missionTemplates: List<MissionTemplate> = listOf(
        MissionTemplate("match8", R.string.mission_match, MissionGoal.MATCHES, 8, 60),
        MissionTemplate("ribbon5", R.string.mission_ribbon, MissionGoal.RIBBON_PEGS, 5, 80),
        MissionTemplate("stars6", R.string.mission_stars, MissionGoal.STARS, 6, 100),
        MissionTemplate("clean1", R.string.mission_clean, MissionGoal.CLEAN_LEVEL, 1, 80),
        MissionTemplate("cards2", R.string.mission_cards, MissionGoal.CARDS, 2, 100),
        MissionTemplate("multi3", R.string.mission_multiplier, MissionGoal.MULTIPLIER, 1, 60)
    )

    val tutorialSteps: List<Pair<Int, Int>> = listOf(
        R.string.tut_1_title to R.string.tut_1_body,
        R.string.tut_2_title to R.string.tut_2_body,
        R.string.tut_3_title to R.string.tut_3_body,
        R.string.tut_4_title to R.string.tut_4_body
    )
}

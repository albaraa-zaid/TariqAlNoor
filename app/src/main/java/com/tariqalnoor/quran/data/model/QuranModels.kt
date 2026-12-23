package com.tariqalnoor.quran.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Surah(val number: Int, val name: String, val verses: List<Verse>)

@Serializable
data class Verse(val number: Int, val text: String)

@Serializable
data class QuranData(val surahs: List<Surah>)

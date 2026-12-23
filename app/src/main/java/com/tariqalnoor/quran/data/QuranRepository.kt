package com.tariqalnoor.quran.data

import android.content.Context
import com.tariqalnoor.quran.data.model.QuranData
import kotlinx.serialization.json.Json

class QuranRepository(private val context: Context) {
    private var cached: QuranData? = null

    fun load(): QuranData {
        if (cached != null) return cached!!
        val text = context.assets.open("quran_uthmani.json")
            .bufferedReader().use { it.readText() }
        val data = Json { ignoreUnknownKeys = true }.decodeFromString<QuranData>(text)
        cached = data
        return data
    }
}

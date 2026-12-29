package com.tariqalnoor.quran.data

import android.content.Context
import com.tariqalnoor.quran.data.model.QuranData
import com.tariqalnoor.quran.data.model.Surah
import com.tariqalnoor.quran.data.model.Verse
import kotlinx.serialization.json.*

class QuranRepository(private val context: Context) {
    private var cached: QuranData? = null

    fun load(): QuranData {
        if (cached != null) return cached!!
        return try {
            val text = context.assets.open("quran_uthmani.json")
                .bufferedReader().use { it.readText() }
            val json = Json { ignoreUnknownKeys = true; isLenient = true }
            val root = json.parseToJsonElement(text).jsonObject
            val dataObj = root["data"]?.jsonObject ?: root
            val surahsArray = dataObj["surahs"]?.jsonArray ?: JsonArray(emptyList())

            val surahs = surahsArray.map { sElem ->
                val obj = sElem.jsonObject
                val number = obj["number"]?.jsonPrimitive?.intOrNull ?: 0
                // الاسم في الملف "سورة الفاتحة" نشيل كلمة سورة عشان العرض يكون أنظف
                val rawName = obj["name"]?.jsonPrimitive?.contentOrNull ?: "سورة $number"
                val name = rawName.replace("سورة ", "").trim()
                val ayahs = obj["ayahs"]?.jsonArray ?: JsonArray(emptyList())
                val verses = ayahs.map { vElem ->
                    val vObj = vElem.jsonObject
                    val vNum = vObj["numberInSurah"]?.jsonPrimitive?.intOrNull
                        ?: vObj["number"]?.jsonPrimitive?.intOrNull ?: 0
                    val vText = vObj["text"]?.jsonPrimitive?.contentOrNull ?: ""
                    Verse(number = vNum, text = vText)
                }
                Surah(number = number, name = name, verses = verses)
            }.filter { it.verses.isNotEmpty() }

            val data = QuranData(surahs)
            cached = data
            data
        } catch (e: Exception) {
            e.printStackTrace()
            // لو صار أي خطأ، لا ننهار، نرجع الفاتحة
            val fatiha = Surah(1, "الفاتحة", listOf(
                Verse(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
                Verse(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ")
            ))
            val data = QuranData(listOf(fatiha))
            cached = data
            data
        }
    }
}

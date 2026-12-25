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
            
            // المحاولة 1: الشكل المتوقع الأصلي
            try {
                val data = json.decodeFromString<QuranData>(text)
                if (data.surahs.isNotEmpty()) { cached = data; return data }
            } catch (e: Exception) { }

            // المحاولة 2: قراءة يدوية مرنة - تفهم أي شكل
            val element = json.parseToJsonElement(text)
            val surahs = mutableListOf<Surah>()

            val surahsArray: JsonArray? = when {
                element is JsonObject && element["surahs"] is JsonArray -> element["surahs"] as JsonArray
                element is JsonObject && element["data"] is JsonObject && element["data"]!!.jsonObject["surahs"] is JsonArray -> element["data"]!!.jsonObject["surahs"] as JsonArray
                element is JsonArray -> element
                element is JsonObject -> {
                    // شكل { "1": {...}, "2": {...} }
                    val list = mutableListOf<JsonElement>()
                    element.entries.sortedBy { it.key.toIntOrNull() ?: 0 }.forEach { list.add(it.value) }
                    JsonArray(list)
                }
                else -> null
            }

            surahsArray?.forEach { sElem ->
                val obj = sElem.jsonObject
                val number = (obj["number"]?.jsonPrimitive?.intOrNull
                    ?: obj["surah"]?.jsonPrimitive?.intOrNull
                    ?: obj["id"]?.jsonPrimitive?.intOrNull ?: 0)
                val name = obj["name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["englishName"]?.jsonPrimitive?.contentOrNull
                    ?: obj["surahName"]?.jsonPrimitive?.contentOrNull ?: "سورة $number"
                
                val versesArray = when {
                    obj["verses"] is JsonArray -> obj["verses"] as JsonArray
                    obj["ayahs"] is JsonArray -> obj["ayahs"] as JsonArray
                    else -> JsonArray(emptyList())
                }
                val verses = versesArray.map { vElem ->
                    val vObj = vElem.jsonObject
                    val vNum = vObj["number"]?.jsonPrimitive?.intOrNull
                        ?: vObj["numberInSurah"]?.jsonPrimitive?.intOrNull
                        ?: vObj["ayah"]?.jsonPrimitive?.intOrNull ?: 0
                    val vText = vObj["text"]?.jsonPrimitive?.contentOrNull ?: ""
                    Verse(number = vNum, text = vText)
                }
                if (verses.isNotEmpty()) surahs.add(Surah(number, name, verses))
            }

            if (surahs.isNotEmpty()) {
                val data = QuranData(surahs)
                cached = data
                return data
            }

            // إذا كل شي فشل، رجّع الفاتحة عشان التطبيق يفتح ولا ينهار
            fallback()
        } catch (e: Exception) {
            e.printStackTrace()
            fallback()
        }
    }

    private fun fallback(): QuranData {
        val fatiha = Surah(1, "الفاتحة", listOf(
            Verse(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
            Verse(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"),
            Verse(3, "الرَّحْمَٰنِ الرَّحِيمِ"),
            Verse(4, "مَالِكِ يَوْمِ الدِّينِ"),
            Verse(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ"),
            Verse(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ"),
            Verse(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ")
        ))
        val data = QuranData(listOf(fatiha))
        cached = data
        return data
    }
}

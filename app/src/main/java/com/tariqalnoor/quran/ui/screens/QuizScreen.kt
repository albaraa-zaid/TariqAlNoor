package com.tariqalnoor.quran.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tariqalnoor.quran.data.model.QuranData
import kotlin.random.Random

@Composable
fun QuizScreen(quran: QuranData, memorized: Set<String>) {
    var surahIndex by remember { mutableIntStateOf(0) }
    var verseIndex by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }

    val surah = quran.surahs[surahIndex]
    val verse = surah.verses.getOrNull(verseIndex) ?: surah.verses[0]

    fun next(random: Boolean = true) {
        showAnswer = false
        if (random) {
            surahIndex = Random.nextInt(quran.surahs.size)
            val s = quran.surahs[surahIndex]
            verseIndex = Random.nextInt(s.verses.size)
        } else {
            if (verseIndex < surah.verses.size - 1) verseIndex++ else verseIndex = 0
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("اختبار الحفظ - من نفس السورة فقط", fontSize = 20.sp)
        Text("النقاط: $score", fontSize = 18.sp)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("سورة ${surah.name}", fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                if (showAnswer) Text(verse.text + " ﴿${verse.number}﴾", fontSize = 24.sp)
                else Text("أكمل الآية رقم ${verse.number} من ذاكرتك...", fontSize = 20.sp)
            }
        }
        Button(onClick = { showAnswer = true }, modifier = Modifier.fillMaxWidth()) { Text("إظهار الإجابة") }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { score++; next() }) { Text("صح ✓") }
            Button(onClick = { next() }) { Text("آية عشوائية") }
            Button(onClick = { next(false) }) { Text("التالي") }
        }
        Text("القاعدة: الاختبار من السورة اللي تختارها فقط، ما نخلط السور.", style = MaterialTheme.typography.bodySmall)
    }
}

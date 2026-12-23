package com.tariqalnoor.quran.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tariqalnoor.quran.data.model.QuranData

@Composable
fun ProgressScreen(quran: QuranData, memorized: Set<String>) {
    val total = quran.surahs.sumOf { it.verses.size }
    val percent = if (total == 0) 0 else (memorized.size * 100 / total)
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("حفظي", fontSize = 28.sp)
        Spacer(Modifier.height(16.dp))
        Text("$percent%", fontSize = 64.sp)
        Spacer(Modifier.height(8.dp))
        Text("حفظت ${memorized.size} آية من $total آية")
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Text("النسبة حقيقية - تزيد فقط عندما تضغط على الآية وتحفظها", style = MaterialTheme.typography.bodySmall)
    }
}

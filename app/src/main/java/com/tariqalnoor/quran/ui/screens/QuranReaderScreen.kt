package com.tariqalnoor.quran.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tariqalnoor.quran.data.local.SettingsDataStore
import com.tariqalnoor.quran.data.model.QuranData
import kotlinx.coroutines.launch

@Composable
fun QuranReaderScreen(quran: QuranData, memorized: Set<String>, store: SettingsDataStore) {
    val scope = rememberCoroutineScope()
    var surahIndex by remember { mutableIntStateOf(0) }
    val surah = quran.surahs[surahIndex]

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { if (surahIndex > 0) surahIndex-- }) { Text("السابق") }
            Text(surah.name, fontSize = 22.sp)
            Button(onClick = { if (surahIndex < quran.surahs.size - 1) surahIndex++ }) { Text("التالي") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(surah.verses) { v ->
                val key = "${surah.number}:${v.number}"
                val isMem = memorized.contains(key)
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clickable { scope.launch { store.toggleVerse(key, !isMem) } },
                    colors = CardDefaults.cardColors(containerColor = if (isMem) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = v.text + " ﴿${v.number}﴾ " + if (isMem) "✓" else "",
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        fontSize = 24.sp, textAlign = TextAlign.Right
                    )
                }
            }
        }
    }
}

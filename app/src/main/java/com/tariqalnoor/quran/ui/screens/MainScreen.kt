package com.tariqalnoor.quran.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tariqalnoor.quran.data.QuranRepository
import com.tariqalnoor.quran.data.local.SettingsDataStore

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val repo = remember { QuranRepository(context) }
    val store = remember { SettingsDataStore(context) }
    val quran = remember {
        try { repo.load() } catch (e: Exception) { null }
    }
    var tab by remember { mutableIntStateOf(0) }
    val memorized by store.memorized.collectAsState(emptySet())

    if (quran == null || quran.surahs.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp)
        ) {
            Text(
                text = "طريق النور\n\nالتطبيق فتح، بس ملف القرآن ما انقرأ.\nجاري استخدام الفاتحة فقط.",
                textAlign = TextAlign.Center
            )
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        label = { Text("المصحف") },
                        icon = { Text("📖") }
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        label = { Text("حفظي") },
                        icon = { Text("⭐") }
                    )
                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = { tab = 2 },
                        label = { Text("اختبار") },
                        icon = { Text("📝") }
                    )
                }
            }
        ) { pad ->
            Box(modifier = Modifier.padding(pad)) {
                when (tab) {
                    0 -> QuranReaderScreen(quran, memorized, store)
                    1 -> ProgressScreen(quran, memorized)
                    2 -> QuizScreen(quran, memorized)
                }
            }
        }
    }
}

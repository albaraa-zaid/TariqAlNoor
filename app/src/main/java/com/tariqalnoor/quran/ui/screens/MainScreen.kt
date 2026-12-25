package com.tariqalnoor.quran.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.tariqalnoor.quran.data.QuranRepository
import com.tariqalnoor.quran.data.local.SettingsDataStore

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val repo = remember { QuranRepository(context) }
    val store = remember { SettingsDataStore(context) }

    // تحميل آمن: إذا فشل، رجّع قائمة فاضية ولا تنهار
    val quran = remember {
        try { repo.load() } catch (e: Exception) { e.printStackTrace(); emptyList() }
    }
    var tab by remember { mutableIntStateOf(0) }
    val memorized by store.memorized.collectAsState(emptySet())

    // إذا القرآن فاضي، اعرض رسالة بدل الانهيار
    if (quran.surahs.isEmpty())
        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(
                text = "طريق النور\n\nالتطبيق فتح تمام، بس ملف القرآن مو موجود.\nانسخ لي ملف QuranRepository.kt عشان أصلحه لك.",
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, label = { Text("المصحف") }, icon = { Text("📖") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, label = { Text("حفظي") }, icon = { Text("⭐") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, label = { Text("اختبار") }, icon = { Text("📝") })
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (tab) {
                0 -> QuranReaderScreen(quran, memorized, store)
                1 -> ProgressScreen(quran, memorized)
                2 -> QuizScreen(quran, memorized)
            }
        }
    }
}

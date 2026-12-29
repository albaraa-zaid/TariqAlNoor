package com.tariqalnoor.quran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val preview = remember {
                try {
                    val text = context.assets.open("quran_uthmani.json").bufferedReader().use { it.readText() }
                    "طول الملف: ${text.length}\n\nأول 600 حرف:\n" + text.take(600)
                } catch (e: Exception) {
                    "خطأ: ${e.message}"
                }
            }
            Text(
                text = preview,
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())
            )
        }
    }
}

package com.tariqalnoor.quran.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun TariqTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(), content = content)
}

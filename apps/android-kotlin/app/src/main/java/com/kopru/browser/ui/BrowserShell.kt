package com.kopru.browser.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BrowserShell(onOpenBridge: () -> Unit = {}, onOpenSettings: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KopruColors.BgVoid)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Köprü — Honor 400", color = KopruColors.TextPrimary)
        Text("Sık kullanılanlar ve Niyet Çubuğu alanı.", color = KopruColors.TextMuted)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            Button(
                onClick = onOpenBridge,
                colors = ButtonDefaults.buttonColors(containerColor = KopruColors.Navy)
            ) {
                Text("Köprü Chat")
            }
            Button(
                onClick = onOpenSettings,
                colors = ButtonDefaults.buttonColors(containerColor = KopruColors.Surface)
            ) {
                Text("Ayarlar")
            }
        }
    }
}

package com.kopru.browser.ui

import android.content.Context
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.kopru.browser.webview.SmartWebViewHost

private data class FavSite(val title: String, val url: String)
private data class ChatEntry(val sender: String, val text: String)

private enum class ActiveScreen { HOME, WEB, CHAT, SETTINGS }

@Composable
fun BrowserShell(onOpenBridge: () -> Unit = {}, onOpenSettings: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("kopru_prefs", Context.MODE_PRIVATE) }

    var screen by remember { mutableStateOf(ActiveScreen.HOME) }
    var inputUrl by remember { mutableStateOf("") }
    var currentUrl by remember { mutableStateOf("") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    var autoTranslate by remember { mutableStateOf(prefs.getBoolean("auto_tr", true)) }
    var warmFilter by remember { mutableStateOf(prefs.getBoolean("warm_filter", false)) }

    val rawDomains = remember {
        setOf("giris.turkiye.gov.tr", "turkiye.gov.tr", "osym.gov.tr", "ais.osym.gov.tr")
    }

    var favorites by remember {
        mutableStateOf(
            listOf(
                FavSite("YouTube Müzik", "https://music.youtube.com"),
                FavSite("ÖSYM", "https://osym.gov.tr"),
                FavSite("e-Devlet", "https://turkiye.gov.tr"),
                FavSite("GitHub", "https://github.com")
            )
        )
    }

    var newFavTitle by remember { mutableStateOf("") }
    var newFavUrl by remember { mutableStateOf("") }

    var chatInput by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatEntry("Honor 400", "Köprü Chat hazır. Buraya not veya link bırakabilirsin.")
            )
        )
    }

    fun openTarget(raw: String) {
        val q = raw.trim()
        if (q.isEmpty()) return
        val target = when {
            q.startsWith("http://", ignoreCase = true) || q.startsWith("https://", ignoreCase = true) -> q
            !q.contains(" ") && q.contains(".") -> "https://$q"
            else -> "https://www.google.com/search?q=${q.replace(" ", "+")}"
        }
        currentUrl = target
        inputUrl = target
        screen = ActiveScreen.WEB
        webViewRef?.loadUrl(target)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KopruColors.BgVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Üst Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(KopruColors.BgElevated)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Köprü",
                    color = KopruColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.clickable { screen = ActiveScreen.HOME }
                )
                OutlinedTextField(
                    value = inputUrl,
                    onValueChange = { inputUrl = it },
                    placeholder = {
                        Text(
                            "Adres veya arama...",
                            color = KopruColors.TextMuted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = KopruColors.TextPrimary,
                        unfocusedTextColor = KopruColors.TextSoft,
                        focusedBorderColor = KopruColors.NavyBright,
                        unfocusedBorderColor = KopruColors.SurfaceHover,
                        focusedContainerColor = KopruColors.Surface,
                        unfocusedContainerColor = KopruColors.Surface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                )
                Button(
                    onClick = { openTarget(inputUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = KopruColors.Navy),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Git", color = KopruColors.TextPrimary, fontSize = 13.sp)
                }
            }

            // Orta İçerik
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (screen) {
                    ActiveScreen.HOME -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text(
                                    "Sık Kullanılanlar",
                                    color = KopruColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "Bir siteye dokun veya üst çubuktan adres yaz.",
                                    color = KopruColors.TextMuted,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            items(favorites) { fav ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(KopruColors.Surface, RoundedCornerShape(12.dp))
                                        .clickable { openTarget(fav.url) }
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            fav.title,
                                            color = KopruColors.TextPrimary,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            fav.url,
                                            color = KopruColors.TextMuted,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        "Aç",
                                        color = KopruColors.NavyBright,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(10.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(KopruColors.BgElevated, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "Yeni Kısayol Ekle",
                                        color = KopruColors.TextSoft,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                    OutlinedTextField(
                                        value = newFavTitle,
                                        onValueChange = { newFavTitle = it },
                                        placeholder = { Text("Başlık", color = KopruColors.TextMuted) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = KopruColors.TextPrimary,
                                            unfocusedTextColor = KopruColors.TextSoft,
                                            focusedContainerColor = KopruColors.Surface,
                                            unfocusedContainerColor = KopruColors.Surface
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = newFavUrl,
                                        onValueChange = { newFavUrl = it },
                                        placeholder = { Text("ornek.com", color = KopruColors.TextMuted) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = KopruColors.TextPrimary,
                                            unfocusedTextColor = KopruColors.TextSoft,
                                            focusedContainerColor = KopruColors.Surface,
                                            unfocusedContainerColor = KopruColors.Surface
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            if (newFavTitle.isNotBlank() && newFavUrl.isNotBlank()) {
                                                val fixed = if (newFavUrl.startsWith("http")) newFavUrl.trim() else "https://${newFavUrl.trim()}"
                                                favorites = favorites + FavSite(newFavTitle.trim(), fixed)
                                                newFavTitle = ""
                                                newFavUrl = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = KopruColors.Navy),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Ekle", color = KopruColors.TextPrimary)
                                    }
                                }
                            }
                        }
                    }

                    ActiveScreen.WEB -> {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).also { wv ->
                                    SmartWebViewHost.configure(ctx, wv, rawDomains)
                                    if (currentUrl.isNotBlank()) wv.loadUrl(currentUrl)
                                    webViewRef = wv
                                }
                            },
                            update = { wv ->
                                if (currentUrl.isNotBlank() && wv.url != currentUrl) {
                                    wv.loadUrl(currentUrl)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    ActiveScreen.CHAT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                "Köprü Chat (Yerel)",
                                color = KopruColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )
                            Text(
                                "Firebase bağlandığında Lenovo ile anlık eşleşir.",
                                color = KopruColors.TextMuted,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(messages) { msg ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(KopruColors.Surface, RoundedCornerShape(10.dp))
                                            .padding(12.dp)
                                    ) {
                                        Text(msg.sender, color = KopruColors.NavyBright, fontSize = 11.sp)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(msg.text, color = KopruColors.TextPrimary, fontSize = 14.sp)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    placeholder = { Text("Mesaj veya link yaz...", color = KopruColors.TextMuted) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = KopruColors.TextPrimary,
                                        unfocusedTextColor = KopruColors.TextSoft,
                                        focusedContainerColor = KopruColors.Surface,
                                        unfocusedContainerColor = KopruColors.Surface
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (chatInput.isNotBlank()) {
                                            messages = messages + ChatEntry("Honor 400", chatInput.trim())
                                            chatInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = KopruColors.Navy)
                                ) {
                                    Text("Gönder", color = KopruColors.TextPrimary)
                                }
                            }
                        }
                    }

                    ActiveScreen.SETTINGS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Ayarlar",
                                color = KopruColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(KopruColors.Surface, RoundedCornerShape(12.dp))
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Otomatik Türkçe Çeviri", color = KopruColors.TextPrimary, fontSize = 15.sp)
                                    Text("Ham Mod siteleri hariç uygulanır.", color = KopruColors.TextMuted, fontSize = 12.sp)
                                }
                                Switch(
                                    checked = autoTranslate,
                                    onCheckedChange = {
                                        autoTranslate = it
                                        prefs.edit().putBoolean("auto_tr", it).apply()
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(KopruColors.Surface, RoundedCornerShape(12.dp))
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sıcak Göz Konforu Filtresi", color = KopruColors.TextPrimary, fontSize = 15.sp)
                                    Text("Gece kullanımı için yumuşak katman.", color = KopruColors.TextMuted, fontSize = 12.sp)
                                }
                                Switch(
                                    checked = warmFilter,
                                    onCheckedChange = {
                                        warmFilter = it
                                        prefs.edit().putBoolean("warm_filter", it).apply()
                                    }
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(KopruColors.Surface, RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Text("Korunan Ham Mod Siteleri", color = KopruColors.TextPrimary, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(rawDomains.joinToString("\n"), color = KopruColors.TextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Alt Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(KopruColors.BgElevated)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { screen = ActiveScreen.HOME },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (screen == ActiveScreen.HOME) KopruColors.Navy else KopruColors.Surface
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ana Sayfa", color = KopruColors.TextPrimary, fontSize = 12.sp, maxLines = 1)
                }
                Button(
                    onClick = {
                        screen = ActiveScreen.CHAT
                        onOpenBridge()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (screen == ActiveScreen.CHAT) KopruColors.Navy else KopruColors.Surface
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Chat", color = KopruColors.TextPrimary, fontSize = 12.sp, maxLines = 1)
                }
                Button(
                    onClick = {
                        screen = ActiveScreen.SETTINGS
                        onOpenSettings()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (screen == ActiveScreen.SETTINGS) KopruColors.Navy else KopruColors.Surface
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ayarlar", color = KopruColors.TextPrimary, fontSize = 12.sp, maxLines = 1)
                }
            }
        }

        // Opsiyonel Sıcak Göz Konforu Katmanı
        if (warmFilter) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x26FFA242))
            )
        }
    }
}

package com.kopru.browser.bridge

import android.net.Uri

/**
 * Ayni Wi-Fi aginda Honor 400 <-> Lenovo arasinda buluta cikmadan
 * 16-64 KB parcalar halinde fotograf ve video aktarimi arayuzu.
 */
interface WebRtcLanClient {
    fun isLanPeerConnected(): Boolean
    suspend fun sendMediaChunked(uri: Uri, chunkKb: Int = 64): Boolean
}

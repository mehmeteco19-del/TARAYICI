package com.kopru.browser.bridge

/**
 * users/{uid}/settings, favorites, bridge_messages ve tab_handoff koleksiyonlari
 * ile konusacak ince senkronizasyon sozlesmesi.
 */
interface FirestoreSync {
    suspend fun sendTextOrLink(text: String, url: String? = null)
    suspend fun sendTabHandoff(title: String, url: String, summaryBullets: List<String>)
    suspend fun pullSettingsJson(): String?
}

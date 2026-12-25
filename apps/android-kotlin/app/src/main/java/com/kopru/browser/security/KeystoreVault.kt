package com.kopru.browser.security

/**
 * Gemini API anahtari JSON ayar dosyasinda tutulmaz.
 * Android Keystore / EncryptedSharedPreferences baglantisi buraya yazilacak.
 */
interface KeystoreVault {
    fun saveApiKey(key: String)
    fun readApiKey(): String?
    fun clearApiKey()
}

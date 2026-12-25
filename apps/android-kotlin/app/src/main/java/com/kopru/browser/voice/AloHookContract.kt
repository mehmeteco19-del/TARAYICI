package com.kopru.browser.voice

/**
 * Ileride ALO sesli asistaniyla entegrasyon icin hazir ince sozlesme.
 */
interface AloHookContract {
    fun onVoiceCommand(command: String, currentUrl: String?)
}

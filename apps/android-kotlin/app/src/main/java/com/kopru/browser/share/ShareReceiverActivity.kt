package com.kopru.browser.share

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Honor 400 paylasim menusunden metin / fotograf / video alip
 * FirestoreSync veya WebRtcLanClient kuyruguna iletmek icin giris noktasi.
 */
class ShareReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == Intent.ACTION_SEND) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            // Faz 3: sharedText veya Intent.EXTRA_STREAM URI bilgisini Bridge kuyruguna yaz.
            if (!sharedText.isNullOrBlank()) {
                // Placeholder: kuyruga eklendi
            }
        }
        finish()
    }
}

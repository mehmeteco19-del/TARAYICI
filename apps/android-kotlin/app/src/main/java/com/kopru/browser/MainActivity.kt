package com.kopru.browser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kopru.browser.ui.BrowserShell
import com.kopru.browser.ui.KopruTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KopruTheme {
                BrowserShell()
            }
        }
    }
}

package com.example.groqchat

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity() {
    private val vm: ChatViewModel by viewModels()
    private var pendingShareText by mutableStateOf<String?>(null)
    private var pendingShareImageUri by mutableStateOf<Uri?>(null)
    private var openSettingsOnLaunch by mutableStateOf(false)
    private var newChatOnLaunch by mutableStateOf(false)
    private var openLastOnLaunch by mutableStateOf(false)

    override fun onStart() {
        super.onStart()
        vm.onForeground()
    }

    override fun onStop() {
        super.onStop()
        vm.onBackground()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleIntent(intent)
        enableEdgeToEdge()
        setContent {
            val st = vm.settings
            val systemDark = isSystemInDarkTheme()
            val dark = when (st.theme) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }
            DisposableEffect(st.hideRecents) {
                if (st.hideRecents) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                onDispose { }
            }
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { dark }
                )
                onDispose { }
            }
            LpuPrecisionTheme(darkTheme = dark, pureBlack = st.amoled) {
                Surface(Modifier.fillMaxSize()) {
                    GroqApp(
                        vm = vm,
                        pendingShareText = pendingShareText,
                        onShareConsumed = { pendingShareText = null },
                        pendingShareImageUri = pendingShareImageUri,
                        onShareImageConsumed = { pendingShareImageUri = null },
                        forceSettings = openSettingsOnLaunch,
                        onSettingsConsumed = { openSettingsOnLaunch = false },
                        forceNewChat = newChatOnLaunch,
                        onNewChatConsumed = { newChatOnLaunch = false },
                        forceOpenLast = openLastOnLaunch,
                        onOpenLastConsumed = { openLastOnLaunch = false }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                if (intent.type?.startsWith("text/") == true) {
                    pendingShareText = intent.getStringExtra(Intent.EXTRA_TEXT)
                } else if (intent.type?.startsWith("image/") == true) {
                    pendingShareImageUri = if (Build.VERSION.SDK_INT >= 33) {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_STREAM)
                    }
                }
            }
            GroqWidget.ACTION_NEW_CHAT -> newChatOnLaunch = true
            GroqWidget.ACTION_OPEN_SETTINGS -> openSettingsOnLaunch = true
            GroqWidget.ACTION_OPEN_LAST -> openLastOnLaunch = true
        }
    }
}

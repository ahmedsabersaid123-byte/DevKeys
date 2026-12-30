package com.ahmedsabersaid.devkeys

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView

class DevKeysImeService : InputMethodService() {
    private var keyboardWebView: WebView? = null

    override fun onCreateInputView(): View {
        val web = WebView(this)
        keyboardWebView = web
        web.setBackgroundColor(Color.rgb(9, 16, 12))
        web.isVerticalScrollBarEnabled = false
        web.isHorizontalScrollBarEnabled = false
        web.overScrollMode = View.OVER_SCROLL_NEVER
        web.isFocusable = true
        web.isFocusableInTouchMode = true
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = false
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
        }
        web.addJavascriptInterface(ImeBridge(), "DevKeysImeBridge")
        web.webChromeClient = WebChromeClient()
        web.loadUrl("file:///android_asset/stitch/keyboard-ime.html")
        // Give the complete Stitch keyboard dock a stable IME height.
        // The HTML itself handles the device width and the keyboard's internal layout.
        web.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(340)
        )
        return web
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
    }

    private inner class ImeBridge {
        @JavascriptInterface
        fun commitText(value: String) {
            currentInputConnection?.commitText(value, 1)
        }

        @JavascriptInterface
        fun sendKey(name: String) {
            val code = when (name.uppercase()) {
                "BACKSPACE" -> KeyEvent.KEYCODE_DEL
                "FORWARD_DELETE" -> KeyEvent.KEYCODE_FORWARD_DEL
                "LEFT" -> KeyEvent.KEYCODE_DPAD_LEFT
                "RIGHT" -> KeyEvent.KEYCODE_DPAD_RIGHT
                "UP" -> KeyEvent.KEYCODE_DPAD_UP
                "DOWN" -> KeyEvent.KEYCODE_DPAD_DOWN
                "HOME" -> KeyEvent.KEYCODE_MOVE_HOME
                "END" -> KeyEvent.KEYCODE_MOVE_END
                "PAGEUP" -> KeyEvent.KEYCODE_PAGE_UP
                "PAGEDOWN" -> KeyEvent.KEYCODE_PAGE_DOWN
                "ENTER" -> KeyEvent.KEYCODE_ENTER
                "TAB" -> KeyEvent.KEYCODE_TAB
                "ESC" -> KeyEvent.KEYCODE_ESCAPE
                else -> return
            }
            sendKeyToEditor(code)
        }

        @JavascriptInterface
        fun performAction(action: String) {
            val ic = currentInputConnection ?: return
            when (action) {
                "select-all" -> ic.performContextMenuAction(android.R.id.selectAll)
                "copy" -> ic.performContextMenuAction(android.R.id.copy)
                "cut" -> ic.performContextMenuAction(android.R.id.cut)
                "paste" -> ic.performContextMenuAction(android.R.id.paste)
                "undo" -> sendKeyToEditor(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON)
                "redo" -> sendKeyToEditor(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON or KeyEvent.META_SHIFT_ON)
            }
        }
    }

    private fun sendKeyToEditor(code: Int, meta: Int = 0) {
        val ic: InputConnection = currentInputConnection ?: return
        val now = SystemClock.uptimeMillis()
        ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, 0, meta))
        ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, code, 0, meta))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
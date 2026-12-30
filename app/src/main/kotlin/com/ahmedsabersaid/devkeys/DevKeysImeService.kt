package com.ahmedsabersaid.devkeys

import android.graphics.Color
import android.util.Log
import android.widget.FrameLayout
import android.widget.TextView
import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import android.webkit.WebSettings
import android.webkit.WebView

class DevKeysImeService : InputMethodService() {
    private var keyboardWebView: WebView? = null
    private var diagnosticView: TextView? = null

    override fun onCreateInputView(): View {
        val web = WebView(this)
        keyboardWebView = web
        val container = FrameLayout(this)
        val diagnostic = TextView(this).apply {
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(90, 20, 20))
            textSize = 13f
            setPadding(dp(12), dp(12), dp(12), dp(12))
            visibility = View.GONE
        }
        diagnosticView = diagnostic
        // The IME framework measures the returned root view, not only its WebView child.
        // Give the root a fixed keyboard height so it cannot collapse to zero in the input window.
        container.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(340)
        )
        container.minimumHeight = dp(340)
        container.setBackgroundColor(Color.rgb(9, 16, 12))
        container.addView(web, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        container.addView(diagnostic, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, android.view.Gravity.TOP))
        web.setBackgroundColor(Color.rgb(9, 16, 12))
        // Avoid vendor WebView GPU-surface composition failures inside the IME window.
        web.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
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
        web.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(message: android.webkit.ConsoleMessage): Boolean {
                Log.e("DevKeysIME", message.message() + " (" + message.sourceId() + ":" + message.lineNumber() + ")")
                return true
            }
        }
        web.webViewClient = object : WebViewClient() {
            override fun onReceivedError(view: WebView, request: android.webkit.WebResourceRequest, error: android.webkit.WebResourceError) {
                super.onReceivedError(view, request, error)
                if (request.isForMainFrame) showDiagnostic("فشل تحميل واجهة الكيبورد: " + error.description)
            }

            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                // Apply the IME host layout after the Stitch document has actually loaded.
                // This prevents the demo/editor wrapper from consuming the keyboard viewport.
                view.evaluateJavascript("""
                    (function() {
                      try {
                      window.onerror = function(message, source, line, column) {
                        if (window.DevKeysImeBridge) DevKeysImeBridge.reportError(String(message) + ' — ' + line + ':' + column);
                      };
                      window.onunhandledrejection = function(event) {
                        if (window.DevKeysImeBridge) DevKeysImeBridge.reportError('Promise: ' + String(event.reason));
                      };
                      document.documentElement.style.cssText += ';width:100%;height:100%;overflow:hidden';
                      document.body.classList.add('ime-mode');
                      var root = document.body.firstElementChild;
                      var dock = document.getElementById('keyboard-dock');
                      var code = document.getElementById('panel-code');
                      if (root) {
                        root.style.setProperty('display','flex','important');
                        root.style.setProperty('flex-direction','column','important');
                        root.style.setProperty('justify-content','flex-end','important');
                        root.style.setProperty('width','100%','important');
                        root.style.setProperty('height','100%','important');
                        root.style.setProperty('min-height','0','important');
                        root.style.setProperty('max-width','none','important');
                        root.style.setProperty('overflow','hidden','important');
                        if (root.firstElementChild) root.firstElementChild.style.setProperty('display','none','important');
                      }
                      if (dock) {
                        dock.style.setProperty('display','flex','important');
                        dock.style.setProperty('flex-direction','column','important');
                        dock.style.setProperty('justify-content','flex-end','important');
                        dock.style.setProperty('flex','1 1 auto','important');
                        dock.style.setProperty('width','100%','important');
                        dock.style.setProperty('min-height','0','important');
                        dock.style.setProperty('overflow','hidden','important');
                        dock.style.setProperty('box-sizing','border-box','important');
                        dock.style.setProperty('padding-bottom','12px','important');
                      }
                      if (!root || !dock || !code) return JSON.stringify({error:'missing element',root:!!root,dock:!!dock,code:!!code});
                      code.hidden = false;
                      code.style.setProperty('display','flex','important');
                      code.style.setProperty('flex-direction','column','important');
                      code.style.setProperty('width','100%','important');
                      code.style.setProperty('flex','0 0 auto','important');
                      var rr=root.getBoundingClientRect(), dr=dock.getBoundingClientRect(), cr=code.getBoundingClientRect();
                      var cs=getComputedStyle(code), ds=getComputedStyle(dock);
                      return JSON.stringify({
                        ready:document.readyState, viewport:{w:innerWidth,h:innerHeight},
                        root:{w:Math.round(rr.width),h:Math.round(rr.height),display:getComputedStyle(root).display},
                        dock:{w:Math.round(dr.width),h:Math.round(dr.height),display:ds.display,visibility:ds.visibility,overflow:ds.overflow},
                        code:{w:Math.round(cr.width),h:Math.round(cr.height),display:cs.display,visibility:cs.visibility,opacity:cs.opacity,hidden:code.hidden},
                        keys:code.querySelectorAll('.dk-key').length,
                        letterKeys:code.querySelectorAll('[data-key-char]').length,
                        numberRows:document.querySelectorAll('#type-number-row .dk-key').length,
                        visibleKeys:Array.from(code.querySelectorAll('.dk-key')).filter(function(k) {
                          var r=k.getBoundingClientRect(), s=getComputedStyle(k);
                          return r.width>0 && r.height>0 && s.display!=='none' && s.visibility!=='hidden' && Number(s.opacity)>0;
                        }).length,
                        codeText:(code.innerText||'').trim().slice(0,100)
                      };
                    } catch (e) {
                      return {error:String(e),stack:(e&&e.stack?String(e.stack):'').slice(0,500)};
                    }
                    })();
                """.trimIndent(), { result ->
                    Log.i("DevKeysIME", "IME DOM check: " + result)
                    val broken = result == null ||
                        result.contains("\\"error\\"") ||
                        result.contains("\\"missing element\\"") ||
                        result.contains("\\"keys\\":0") ||
                        result.contains("\\"visibleKeys\\":0") ||
                        result.contains("\\"h\\":0")
                    if (broken) showDiagnostic("فحص واجهة الكيبورد: " + (result ?: "لا توجد نتيجة"))
                })
            }
        }
        web.loadUrl("file:///android_asset/stitch/keyboard-ime.html")
        // Give the complete Stitch keyboard dock a stable IME height.
        // The HTML itself handles the device width and the keyboard's internal layout.
        web.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        return container
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
    }

    private fun showDiagnostic(message: String) {
        Log.e("DevKeysIME", message)
        Handler(Looper.getMainLooper()).post {
            diagnosticView?.apply {
                text = "DevKeys — تشخيص مؤقت\n" + message
                visibility = View.VISIBLE
            }
        }
    }

    private inner class ImeBridge {
        @JavascriptInterface
        fun reportError(message: String) {
            showDiagnostic("JavaScript: " + message)
        }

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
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
        container.minimumHeight = dp(380)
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
                      window.onerror = function(message, source, line, column) {
                        if (window.DevKeysImeBridge) DevKeysImeBridge.reportError('JavaScript: ' + String(message) + ' — ' + line + ':' + column);
                      };
                      window.onunhandledrejection = function(event) {
                        if (window.DevKeysImeBridge) DevKeysImeBridge.reportError('Promise: ' + String(event.reason));
                      };

                      var html = document.documentElement;
                      var body = document.body;
                      var root = body ? body.firstElementChild : null;
                      var dock = document.getElementById('keyboard-dock');
                      var code = document.getElementById('panel-code');
                      if (!html || !body || !root || !dock || !code) {
                        var missing = 'IME missing nodes: html=' + !!html + ', body=' + !!body +
                          ', root=' + !!root + ', dock=' + !!dock + ', code=' + !!code;
                        if (window.DevKeysImeBridge) DevKeysImeBridge.reportError(missing);
                        return missing;
                      }

                      // Use the measured WebView viewport and keep the original Stitch dock as the only visible zone.
                      html.style.setProperty('width', '100%', 'important');
                      html.style.setProperty('height', '100%', 'important');
                      html.style.setProperty('min-height', '0', 'important');
                      html.style.setProperty('overflow', 'hidden', 'important');
                      body.classList.add('ime-mode');
                      body.style.setProperty('width', '100%', 'important');
                      body.style.setProperty('height', '100%', 'important');
                      body.style.setProperty('min-height', '0', 'important');
                      body.style.setProperty('margin', '0', 'important');
                      body.style.setProperty('overflow', 'hidden', 'important');

                      root.style.setProperty('display', 'flex', 'important');
                      root.style.setProperty('flex-direction', 'column', 'important');
                      root.style.setProperty('justify-content', 'flex-end', 'important');
                      root.style.setProperty('width', '100%', 'important');
                      root.style.setProperty('height', '100%', 'important');
                      root.style.setProperty('min-height', '0', 'important');
                      root.style.setProperty('max-height', '100%', 'important');
                      root.style.setProperty('max-width', 'none', 'important');
                      root.style.setProperty('margin', '0', 'important');
                      root.style.setProperty('overflow', 'hidden', 'important');

                      // Hide only the Stitch demo/editor region. The keyboard dock remains visible.
                      if (root.firstElementChild) {
                        root.firstElementChild.style.setProperty('display', 'none', 'important');
                      }

                      dock.hidden = false;
                      dock.style.setProperty('display', 'flex', 'important');
                      dock.style.setProperty('visibility', 'visible', 'important');
                      dock.style.setProperty('opacity', '1', 'important');
                      dock.style.setProperty('flex-direction', 'column', 'important');
                      dock.style.setProperty('justify-content', 'flex-start', 'important');
                      dock.style.setProperty('flex', '1 1 auto', 'important');
                      dock.style.setProperty('width', '100%', 'important');
                      dock.style.setProperty('height', '100%', 'important');
                      dock.style.setProperty('min-height', '0', 'important');
                      dock.style.setProperty('max-height', '100%', 'important');
                      dock.style.setProperty('overflow-y', 'auto', 'important');
                      dock.style.setProperty('overflow-x', 'hidden', 'important');
                      dock.style.setProperty('box-sizing', 'border-box', 'important');
                      dock.style.setProperty('padding-bottom', '44px', 'important');
                      dock.style.setProperty('overscroll-behavior', 'none', 'important');
                      dock.style.setProperty('touch-action', 'pan-x', 'important');
                      var touchStartY = 0;
                      dock.addEventListener('touchstart', function(e) {
                        if (e.touches && e.touches.length) touchStartY = e.touches[0].clientY;
                      }, {passive:true});
                      dock.addEventListener('touchmove', function(e) {
                        if (!e.touches || !e.touches.length) return;
                        if (Math.abs(e.touches[0].clientY - touchStartY) > 4 && e.cancelable) e.preventDefault();
                      }, {passive:false});
                      dock.scrollTop = 0;

                      var nav = dock.querySelector('nav');
                      var modifiers = dock.querySelector('[aria-label="Persistent modifier bar"]');
                      [nav, modifiers].forEach(function(el) {
                        if (!el) return;
                        el.style.setProperty('display', 'flex', 'important');
                        el.style.setProperty('visibility', 'visible', 'important');
                        el.style.setProperty('flex', '0 0 auto', 'important');
                      });

                      code.hidden = false;
                      code.style.setProperty('display', 'flex', 'important');
                      code.style.setProperty('visibility', 'visible', 'important');
                      code.style.setProperty('opacity', '1', 'important');
                      code.style.setProperty('flex-direction', 'column', 'important');
                      code.style.setProperty('flex', '0 0 auto', 'important');
                      code.style.setProperty('width', '100%', 'important');
                      code.style.setProperty('max-height', 'none', 'important');
                      code.style.setProperty('transform', 'none', 'important');
                      dock.scrollTop = 0;

                      // Recheck after WebView has completed layout; report invisible/zero-sized nodes on-device.
                      requestAnimationFrame(function() {
                        requestAnimationFrame(function() {
                          var r = root.getBoundingClientRect();
                          var d = dock.getBoundingClientRect();
                          var p = code.getBoundingClientRect();
                          var cs = window.getComputedStyle(code);
                          var message = 'IME layout: viewport=' + window.innerWidth + 'x' + window.innerHeight +
                            ', root=' + Math.round(r.width) + 'x' + Math.round(r.height) +
                            ', dock=' + Math.round(d.width) + 'x' + Math.round(d.height) +
                            ', code=' + Math.round(p.width) + 'x' + Math.round(p.height) +
                            ', display=' + cs.display + ', visibility=' + cs.visibility +
                            ', children=' + code.children.length;
                          console.info(message);
                          // Geometry is logged for development only. Do not cover the keyboard with a diagnostic banner.
                        });
                      });
                      return 'IME layout setup applied';
                    })();
                """.trimIndent(), { result ->
                    Log.i("DevKeysIME", "IME DOM check: " + result)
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
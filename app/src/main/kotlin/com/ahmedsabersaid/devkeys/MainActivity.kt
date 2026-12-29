package com.ahmedsabersaid.devkeys

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(14, 21, 17)
    private val surface = Color.rgb(26, 33, 29)
    private val surfaceHigh = Color.rgb(36, 44, 39)
    private val green = Color.rgb(78, 222, 163)
    private val text = Color.rgb(221, 228, 221)
    private val muted = Color.rgb(155, 171, 159)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderSafely()
    }

    override fun onResume() {
        super.onResume()
        if (::rootView.isInitialized) renderSafely()
    }

    private fun renderSafely() {
        try {
            render()
        } catch (error: Throwable) {
            showDiagnostic(error)
        }
    }

    private fun showDiagnostic(error: Throwable) {
        val details = buildString {
            append(error.javaClass.name)
            append("\\n")
            append(error.message ?: "(no error message)")
            append("\\n\\n")
            append(error.stackTraceToString())
        }
        val message = TextView(this).apply {
            text = details
            textSize = 12f
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val screen = ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(message)
        }
        setContentView(screen)
    }

    private lateinit var rootView: LinearLayout

    private fun render() {
        rootView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(30), dp(20), dp(24))
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = column(0)
        brand.addView(label("DevKeys", 29f, text, true))
        brand.addView(label("YOUR PROGRAMMING KEYBOARD", 10f, muted, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(pill("BETA", green))
        rootView.addView(header)

        rootView.addView(space(26))
        rootView.addView(label("Keyboard setup", 21f, text, true))
        rootView.addView(label("Activate DevKeys once, then choose it whenever you code.", 13f, muted, false))
        rootView.addView(space(16))

        val status = card()
        status.addView(label("ACTIVATION STATUS", 10f, muted, true))
        status.addView(space(10))
        val enabled = isImeEnabled()
        val selected = isImeSelected()
        status.addView(label(if (enabled) "✓ DevKeys is enabled" else "○ DevKeys is not enabled yet", 16f, if (enabled) green else text, true))
        status.addView(label(if (selected) "Currently selected as your keyboard" else if (enabled) "Enabled — select DevKeys to start typing" else "Enable it in Android keyboard settings", 12f, muted, false))
        rootView.addView(status)

        rootView.addView(space(12))
        rootView.addView(actionButton("1   Enable DevKeys", true) {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        rootView.addView(space(8))
        rootView.addView(actionButton("2   Choose DevKeys", false) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })

        rootView.addView(space(26))
        rootView.addView(label("WORKSPACES", 11f, green, true))
        rootView.addView(space(10))
        val workspaces = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        workspaces.addView(infoCard("TYPE", "Everyday\ntyping"), LinearLayout.LayoutParams(0, dp(88), 1f))
        workspaces.addView(spaceWidth(8))
        workspaces.addView(infoCard("CODE", "Symbols &\nprogramming"), LinearLayout.LayoutParams(0, dp(88), 1f))
        workspaces.addView(spaceWidth(8))
        workspaces.addView(infoCard("CTRL", "Editing &\nnavigation"), LinearLayout.LayoutParams(0, dp(88), 1f))
        rootView.addView(workspaces)

        rootView.addView(space(22))
        rootView.addView(label("BUILT FOR CODING", 11f, green, true))
        rootView.addView(label("Fast access to symbols, navigation keys and editing tools — without leaving the keyboard.", 13f, muted, false))
        rootView.addView(space(18))
        rootView.addView(actionButton("Keyboard settings", false) {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        rootView.addView(space(10))
        rootView.addView(label("DevKeys · Local keyboard · No account required", 10f, muted, false).apply { gravity = Gravity.CENTER })
        setContentView(rootView)
    }

    private fun isImeEnabled(): Boolean {
        // Android restricts direct reads of ENABLED_INPUT_METHODS for apps
        // targeting newer SDKs. Use the public InputMethodManager API instead.
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        return imm.enabledInputMethodList.any {
            it.packageName == packageName && it.serviceName.endsWith(".DevKeysImeService")
        }
    }

    private fun isImeSelected(): Boolean {
        // DEFAULT_INPUT_METHOD may also be restricted by Android on newer targets.
        return try {
            val selected = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            ) ?: return false
            selected.startsWith("$packageName/.DevKeysImeService")
        } catch (_: SecurityException) {
            false
        }
    }

    private fun column(padding: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, 0, padding, 0)
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(15), dp(16), dp(15))
        background = rounded(surface, 14)
    }

    private fun infoCard(title: String, desc: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(10), dp(10), dp(8), dp(10))
        background = rounded(surfaceHigh, 12)
        addView(label(title, 12f, green, true))
        addView(label(desc, 11f, muted, false))
    }

    private fun actionButton(title: String, primary: Boolean, action: () -> Unit) = Button(this).apply {
        text = title
        textSize = 14f
        isAllCaps = false
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(if (primary) bg else Color.rgb(221, 228, 221))
        background = rounded(if (primary) green else surfaceHigh, 12)
        setPadding(dp(12), dp(5), dp(12), dp(5))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, dp(50))
    }

    private fun pill(value: String, color: Int) = TextView(this).apply {
        text = value
        textSize = 10f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(color)
        setPadding(dp(11), dp(6), dp(11), dp(6))
        background = rounded(surfaceHigh, 20)
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        setPadding(0, dp(2), 0, dp(3))
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun space(height: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun spaceWidth(width: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(width), 1)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

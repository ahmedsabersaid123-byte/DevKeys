package com.ahmedsabersaid.devkeys

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class DevKeysImeService : InputMethodService() {
    private var coding = false
    private var shifted = false

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (info?.inputType?.and(0x0000000F) == 0x00000001) {
            // Ordinary text fields use the standard typing layout.
        }
    }

    private fun buildKeyboard(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 6, 5, 6)
            setBackgroundColor(Color.rgb(22, 26, 33))
        }
        val toolbar = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        toolbar.addView(key(if (coding) "CODE" else "TYPE", 1f) {
            coding = !coding
            setInputView(buildKeyboard())
        })
        toolbar.addView(key("CTRL", .8f) {})
        toolbar.addView(key("SHIFT", .8f) { shifted = !shifted })
        toolbar.addView(key("CLIP", .8f) { })
        panel.addView(toolbar)
        if (coding) {
            panel.addView(row(listOf("{", "}", "[", "]", "(", ")", "<", ">", ";", ":")))
            panel.addView(row(listOf("=", "+", "-", "*", "/", "&", "|", "!", "%", "#")))
        } else {
            panel.addView(row(listOf("1","2","3","4","5","6","7","8","9","0")))
        }
        val letters = listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("⇧","z","x","c","v","b","n","m","⌫")
        )
        letters.forEach { panel.addView(row(it)) }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key("EN", .9f) { })
        bottom.addView(key("😊", .8f) { })
        bottom.addView(key(",", .5f) { commitText(",") })
        bottom.addView(key("Space", 3f) { commitText(" ") })
        bottom.addView(key(".", .5f) { commitText(".") })
        bottom.addView(key("↵", .9f) { currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)) })
        panel.addView(bottom)
        return panel
    }

    private fun row(labels: List<String>): View {
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        labels.forEach { label ->
            line.addView(key(if (shifted) label.uppercase() else label, 1f) {
                when (label) {
                    "⇧" -> { shifted = !shifted; setInputView(buildKeyboard()) }
                    "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                    else -> commitText(if (shifted) label.uppercase() else label)
                }
            })
        }
        return line
    }

    private fun key(label: String, weight: Float, action: () -> Unit): View {
        val button = Button(this).apply {
            text = label
            textSize = if (label.length > 3) 10f else 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            isAllCaps = false
            background = GradientDrawable().apply {
                setColor(if (label in listOf("CODE", "TYPE")) Color.rgb(48, 91, 126) else Color.rgb(43, 49, 59))
                cornerRadius = 9f
                setStroke(1, Color.rgb(65, 74, 88))
            }
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(0, dp(43), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        }
        return button
    }

    private fun commitText(value: String) { currentInputConnection?.commitText(value, 1) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

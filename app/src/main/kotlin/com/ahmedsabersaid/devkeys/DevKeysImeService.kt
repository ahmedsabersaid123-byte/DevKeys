package com.ahmedsabersaid.devkeys

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class DevKeysImeService : InputMethodService() {
    private enum class Mode { TYPE, CODE, CONTROL, CLIP }
    private var mode = Mode.TYPE
    private var shifted = false
    private var caps = false
    private var ctrl = false

    private val backgroundColor = Color.rgb(14, 21, 17)
    private val keyColor = Color.rgb(36, 44, 39)
    private val accent = Color.rgb(78, 222, 163)
    private val textColor = Color.rgb(221, 228, 221)

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        shifted = false
        ctrl = false
        // Never inspect or retain text from password and other sensitive fields.
        if (info?.inputType?.and(0x0000000F) == 0x00000001) {
            mode = Mode.TYPE
        }
    }

    private fun buildKeyboard(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(6), dp(5), dp(6))
            setBackgroundColor(backgroundColor)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        Mode.values().forEach { item ->
            toolbar.addView(key(item.name, 1f, item == mode, 11f) {
                mode = item
                setInputView(buildKeyboard())
            })
        }
        toolbar.addView(key("⚙", .72f, false, 16f) {
            requestHideSelf(0)
            packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
        })
        panel.addView(toolbar)

        when (mode) {
            Mode.TYPE -> buildType(panel, false)
            Mode.CODE -> buildType(panel, true)
            Mode.CONTROL -> buildControl(panel)
            Mode.CLIP -> buildClipboard(panel)
        }
        return panel
    }

    private fun buildType(panel: LinearLayout, code: Boolean) {
        if (code) {
            panel.addView(row(listOf("{", "}", "[", "]", "(", ")", "<", ">", ";", ":")))
            panel.addView(row(listOf("=", "+", "-", "*", "/", "&", "|", "!", "%", "#")))
            panel.addView(row(listOf("$", "@", "'", "\"", "\\", "`", "_", "~", "^", "?")))
        } else {
            panel.addView(row(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")))
        }
        panel.addView(row(listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")))
        panel.addView(row(listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"), .0f))
        val third = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        third.addView(key("⇧", 1.25f, shifted, 14f) { shifted = !shifted; refresh() })
        listOf("z", "x", "c", "v", "b", "n", "m").forEach { letter ->
            third.addView(key(if (shifted || caps) letter.uppercase() else letter, 1f, false, 15f) {
                type(letter)
            })
        }
        third.addView(key("⌫", 1.25f, false, 16f) { send(KeyEvent.KEYCODE_DEL) })
        panel.addView(third)

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key("123", .9f, false, 11f) { mode = if (code) Mode.TYPE else Mode.CODE; refresh() })
        bottom.addView(key("CTRL", .9f, ctrl, 10f) { ctrl = !ctrl; refresh() })
        bottom.addView(key(",", .55f, false, 16f) { commit(",") })
        bottom.addView(key("☻", .65f, false, 15f) { commit("😊") })
        bottom.addView(key("SPACE", 2.8f, false, 10f) { commit(" ") })
        bottom.addView(key(".", .55f, false, 16f) { commit(".") })
        bottom.addView(key("↵", .8f, false, 17f) { send(KeyEvent.KEYCODE_ENTER) })
        panel.addView(bottom)
    }

    private fun buildControl(panel: LinearLayout) {
        panel.addView(row(listOf("ESC", "TAB", "CTRL", "ALT", "SHIFT", "FN"), 0f))
        panel.addView(row(listOf("HOME", "↑", "END", "PGUP"), 0f))
        panel.addView(row(listOf("←", "↓", "→", "PGDN"), 0f))
        panel.addView(row(listOf("INS", "DEL", "⌫", "↵"), 0f))
        panel.addView(row(listOf("SELECT ALL", "COPY", "CUT", "PASTE"), 0f))
        panel.addView(row(listOf("UNDO", "REDO"), 0f))
    }

    private fun buildClipboard(panel: LinearLayout) {
        panel.addView(row(listOf("SELECT ALL", "COPY", "CUT", "PASTE"), 0f))
        panel.addView(row(listOf("UNDO", "REDO", "HOME", "END"), 0f))
        panel.addView(row(listOf("←", "↑", "↓", "→"), 0f))
        panel.addView(row(listOf("TAB", "ESC", "DEL", "⌫"), 0f))
    }

    private fun row(labels: List<String>, ignored: Float = 0f): View {
        val line = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        labels.forEach { label ->
            val weight = if (label.length > 5) 1.65f else if (label.length > 3) 1.25f else 1f
            line.addView(key(label, weight, false, if (label.length > 4) 9f else 14f) {
                handle(label)
            })
        }
        return line
    }

    private fun handle(label: String) {
        when (label) {
            "⇧", "SHIFT" -> { shifted = !shifted; refresh() }
            "CTRL" -> { ctrl = !ctrl; refresh() }
            "ALT", "FN" -> Unit
            "SPACE" -> commit(" ")
            "⌫" -> send(KeyEvent.KEYCODE_DEL)
            "DEL" -> send(KeyEvent.KEYCODE_FORWARD_DEL)
            "↵" -> send(KeyEvent.KEYCODE_ENTER)
            "TAB" -> send(KeyEvent.KEYCODE_TAB)
            "ESC" -> send(KeyEvent.KEYCODE_ESCAPE)
            "HOME" -> send(KeyEvent.KEYCODE_MOVE_HOME)
            "END" -> send(KeyEvent.KEYCODE_MOVE_END)
            "PGUP" -> send(KeyEvent.KEYCODE_PAGE_UP)
            "PGDN" -> send(KeyEvent.KEYCODE_PAGE_DOWN)
            "←" -> send(KeyEvent.KEYCODE_DPAD_LEFT)
            "→" -> send(KeyEvent.KEYCODE_DPAD_RIGHT)
            "↑" -> send(KeyEvent.KEYCODE_DPAD_UP)
            "↓" -> send(KeyEvent.KEYCODE_DPAD_DOWN)
            "SELECT ALL" -> shortcut(KeyEvent.KEYCODE_A)
            "COPY" -> shortcut(KeyEvent.KEYCODE_C)
            "CUT" -> shortcut(KeyEvent.KEYCODE_X)
            "PASTE" -> shortcut(KeyEvent.KEYCODE_V)
            "UNDO" -> shortcut(KeyEvent.KEYCODE_Z)
            "REDO" -> { send(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON or KeyEvent.META_SHIFT_ON) }
            else -> type(label)
        }
    }

    private fun type(value: String) {
        val output = if (value.length == 1 && value[0].isLetter()) {
            if (shifted || caps) value.uppercase() else value.lowercase()
        } else value
        if (ctrl && output.length == 1 && output[0].isLetter()) {
            shortcut(output.uppercase()[0].codeToKeyCode())
        } else {
            commit(output)
        }
        if (shifted) shifted = false
        ctrl = false
        refresh()
    }

    private fun Char.codeToKeyCode(): Int = when (this) {
        'A' -> KeyEvent.KEYCODE_A; 'B' -> KeyEvent.KEYCODE_B; 'C' -> KeyEvent.KEYCODE_C
        'D' -> KeyEvent.KEYCODE_D; 'E' -> KeyEvent.KEYCODE_E; 'F' -> KeyEvent.KEYCODE_F
        'G' -> KeyEvent.KEYCODE_G; 'H' -> KeyEvent.KEYCODE_H; 'I' -> KeyEvent.KEYCODE_I
        'J' -> KeyEvent.KEYCODE_J; 'K' -> KeyEvent.KEYCODE_K; 'L' -> KeyEvent.KEYCODE_L
        'M' -> KeyEvent.KEYCODE_M; 'N' -> KeyEvent.KEYCODE_N; 'O' -> KeyEvent.KEYCODE_O
        'P' -> KeyEvent.KEYCODE_P; 'Q' -> KeyEvent.KEYCODE_Q; 'R' -> KeyEvent.KEYCODE_R
        'S' -> KeyEvent.KEYCODE_S; 'T' -> KeyEvent.KEYCODE_T; 'U' -> KeyEvent.KEYCODE_U
        'V' -> KeyEvent.KEYCODE_V; 'W' -> KeyEvent.KEYCODE_W; 'X' -> KeyEvent.KEYCODE_X
        'Y' -> KeyEvent.KEYCODE_Y; else -> KeyEvent.KEYCODE_Z
    }

    private fun shortcut(keyCode: Int) = send(keyCode, KeyEvent.META_CTRL_ON)

    private fun send(keyCode: Int, modifiers: Int = 0) {
        val connection = currentInputConnection ?: return
        val activeModifiers = modifiers or (if (ctrl) KeyEvent.META_CTRL_ON else 0) or (if (shifted) KeyEvent.META_SHIFT_ON else 0)
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode, 0, activeModifiers))
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode, 0, activeModifiers))
        ctrl = false
        refresh()
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
    }

    private fun refresh() {
        setInputView(buildKeyboard())
    }

    private fun key(label: String, weight: Float, active: Boolean, size: Float, action: () -> Unit): View {
        return Button(this).apply {
            text = label
            textSize = size
            setTextColor(if (active) backgroundColor else textColor)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            isAllCaps = false
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            includeFontPadding = false
            background = GradientDrawable().apply {
                setColor(if (active) accent else keyColor)
                cornerRadius = dp(7).toFloat()
                setStroke(dp(1), if (active) accent else Color.rgb(60, 74, 66))
            }
            setPadding(dp(1), 0, dp(1), 0)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(0, dp(42), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

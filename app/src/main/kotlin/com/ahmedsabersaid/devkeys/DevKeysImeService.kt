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
import android.widget.TextView

class DevKeysImeService : InputMethodService() {
    private enum class Mode { TYPE, CODE, CTRL, CLIP }
    private var mode = Mode.CODE
    private var shifted = false
    private var caps = false
    private var ctrl = false
    private var alt = false
    private var fn = false
    private val bg = Color.rgb(9, 16, 12)
    private val surface = Color.rgb(22, 29, 25)
    private val key = Color.rgb(36, 44, 39)
    private val keyAlt = Color.rgb(26, 33, 29)
    private val accent = Color.rgb(16, 185, 129)
    private val accentText = Color.rgb(0, 33, 19)
    private val text = Color.rgb(221, 228, 221)
    private val muted = Color.rgb(187, 202, 191)
    private val outline = Color.rgb(60, 74, 66)

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        shifted = false; ctrl = false; alt = false; fn = false
        val inputClass = info?.inputType?.and(0xF)
        if (inputClass == 2 || inputClass == 3 || inputClass == 4) mode = Mode.TYPE
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(5), dp(5), dp(5))
            setBackgroundColor(bg)
        }
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(2), dp(2), dp(2), dp(5))
            setBackgroundColor(surface)
        }
        listOf(Mode.TYPE, Mode.CODE, Mode.CTRL, Mode.CLIP).forEach { item ->
            val name = when (item) { Mode.TYPE -> "⌨ TYPE"; Mode.CODE -> "‹› CODE"; Mode.CTRL -> "⌘ CTRL"; Mode.CLIP -> "▣ CLIP" }
            toolbar.addView(keyButton(name, 1f, item == mode, 10f) { mode = item; refresh() })
        }
        toolbar.addView(keyButton("♩", .55f, false, 15f) { commit("🎙") })
        toolbar.addView(keyButton("☻", .55f, false, 15f) { commit("😊") })
        toolbar.addView(keyButton("⚙", .55f, false, 15f) {
            requestHideSelf(0)
            packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
        })
        root.addView(toolbar)

        val modifiers = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(1), dp(2), dp(1), dp(4))
        }
        listOf("CTRL", "SHIFT", "ALT", "FN", "ESC", "TAB").forEach { label ->
            val active = when (label) {
                "CTRL" -> ctrl; "SHIFT" -> shifted || caps; "ALT" -> alt; "FN" -> fn; else -> false
            }
            modifiers.addView(keyButton(label, 1f, active, 10f) { modifier(label) })
        }
        root.addView(modifiers)
        when (mode) {
            Mode.TYPE -> buildTyping(root, false)
            Mode.CODE -> buildTyping(root, true)
            Mode.CTRL -> buildControl(root)
            Mode.CLIP -> buildClipboard(root)
        }
        return root
    }

    private fun buildTyping(root: LinearLayout, code: Boolean) {
        if (code) {
            listOf(
                listOf("(", ")", "{", "}", "[", "]", "<", ">", ";", ":"),
                listOf("=", "+", "-", "*", "/", "&", "|", "!", "'", "\""),
                listOf("~", "^", "%", "$", "#", "@", "`", "\\", "_", "?")
            ).forEach { addKeyRow(root, it, true) }
        } else {
            addKeyRow(root, listOf("1","2","3","4","5","6","7","8","9","0"), true,
                listOf("!","@","#","$","%","^","&","*","(",")"))
        }

        val rows = listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("z","x","c","v","b","n","m")
        )
        rows.forEachIndexed { index, letters ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            if (index == 2) line.addView(keyButton("⇧", 1.25f, shifted || caps, 16f) {
                if (shifted) { shifted = false; caps = true } else if (caps) caps = false else shifted = true
                refresh()
            })
            if (index == 1) line.setPadding(dp(10), 0, dp(10), 0)
            letters.forEachIndexed { i, letter ->
                val displayed = if (shifted || caps) letter.uppercase() else letter
                val sub = if (code && index == 0) listOf("1","2","3","4","5","6","7","8","9","0")[i] else null
                line.addView(keyButton(if (sub == null) displayed else displayed + "\n" + sub, 1f, false, 15f) { type(letter) })
            }
            if (index == 2) line.addView(keyButton("⌫", 1.25f, false, 17f) { send(KeyEvent.KEYCODE_DEL) })
            root.addView(line)
        }

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(keyButton("⊕ EN", 1.05f, false, 10f) { commit(" ") })
        bottom.addView(keyButton(",", .55f, false, 16f) { commit(",") })
        bottom.addView(keyButton(if (code) "DevKeys · CODE" else "DevKeys · TYPE", 3.2f, false, 10f) { commit(" ") })
        bottom.addView(keyButton(".", .55f, false, 16f) { commit(".") })
        if (code) bottom.addView(keyButton("=>", .75f, true, 11f) { commit("=>") })
        bottom.addView(keyButton("↵", 1.05f, true, 18f) { send(KeyEvent.KEYCODE_ENTER) })
        root.addView(bottom)
    }

    private fun buildControl(root: LinearLayout) {
        addKeyRow(root, listOf("↑", "HOME", "END", "PGUP", "PGDN"), false)
        addKeyRow(root, listOf("←", "↓", "→", "WORD ←", "WORD →"), false)
        addKeyRow(root, listOf("ALL", "COPY", "CUT", "PASTE", "UNDO", "REDO"), false)
    }

    private fun buildClipboard(root: LinearLayout) {
        root.addView(TextView(this).apply {
            text = "Clipboard tools"; textSize = 12f; setTextColor(muted)
            gravity = Gravity.CENTER; setPadding(0, dp(12), 0, dp(12))
        })
        addKeyRow(root, listOf("COPY", "CUT", "PASTE", "ALL"), false)
        addKeyRow(root, listOf("UNDO", "REDO", "HOME", "END"), false)
    }

    private fun addKeyRow(root: LinearLayout, labels: List<String>, symbol: Boolean, hints: List<String>? = null) {
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        labels.forEachIndexed { index, label ->
            val caption = if (hints == null) label else label + "\n" + hints[index]
            line.addView(keyButton(caption, if (label.length > 4) 1.35f else 1f, false, if (symbol) 13f else 10f) {
                if (symbol) commit(label) else handle(label)
            })
        }
        root.addView(line)
    }

    private fun modifier(label: String) {
        when (label) {
            "CTRL" -> ctrl = !ctrl; "SHIFT" -> shifted = !shifted
            "ALT" -> alt = !alt; "FN" -> fn = !fn
            "ESC" -> send(KeyEvent.KEYCODE_ESCAPE); "TAB" -> send(KeyEvent.KEYCODE_TAB)
        }
        refresh()
    }

    private fun handle(label: String) {
        when (label) {
            "↑" -> send(KeyEvent.KEYCODE_DPAD_UP); "↓" -> send(KeyEvent.KEYCODE_DPAD_DOWN)
            "←" -> send(KeyEvent.KEYCODE_DPAD_LEFT); "→" -> send(KeyEvent.KEYCODE_DPAD_RIGHT)
            "HOME" -> send(KeyEvent.KEYCODE_MOVE_HOME); "END" -> send(KeyEvent.KEYCODE_MOVE_END)
            "PGUP" -> send(KeyEvent.KEYCODE_PAGE_UP); "PGDN" -> send(KeyEvent.KEYCODE_PAGE_DOWN)
            "ALL" -> shortcut(KeyEvent.KEYCODE_A); "COPY" -> shortcut(KeyEvent.KEYCODE_C)
            "CUT" -> shortcut(KeyEvent.KEYCODE_X); "PASTE" -> shortcut(KeyEvent.KEYCODE_V)
            "UNDO" -> shortcut(KeyEvent.KEYCODE_Z)
            "REDO" -> send(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON or KeyEvent.META_SHIFT_ON)
            "WORD ←" -> send(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.META_CTRL_ON)
            "WORD →" -> send(KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.META_CTRL_ON)
            else -> type(label)
        }
    }

    private fun type(value: String) {
        val output = if (value.length == 1 && value[0].isLetter() && (shifted || caps)) value.uppercase() else value
        if (ctrl && output.length == 1 && output[0].isLetter()) shortcut(letterCode(output[0].uppercaseChar())) else commit(output)
        if (shifted) shifted = false
        ctrl = false
        refresh()
    }

    private fun letterCode(c: Char) = when (c) {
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

    private fun shortcut(code: Int) = send(code, KeyEvent.META_CTRL_ON)

    private fun send(code: Int, extra: Int = 0) {
        val mods = extra or (if (ctrl) KeyEvent.META_CTRL_ON else 0) or
            (if (shifted) KeyEvent.META_SHIFT_ON else 0) or (if (alt) KeyEvent.META_ALT_ON else 0)
        currentInputConnection?.sendKeyEvent(KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, code, 0, mods))
        currentInputConnection?.sendKeyEvent(KeyEvent(0L, 0L, KeyEvent.ACTION_UP, code, 0, mods))
        ctrl = false; alt = false
        refresh()
    }

    private fun commit(value: String) { currentInputConnection?.commitText(value, 1) }
    private fun refresh() { setInputView(buildKeyboard()) }

    private fun keyButton(label: String, weight: Float, active: Boolean, size: Float, action: () -> Unit): View =
        Button(this).apply {
            text = label; textSize = size
            setTextColor(if (active) accentText else this@DevKeysImeService.text)
            typeface = Typeface.create("monospace", Typeface.NORMAL)
            isAllCaps = false; minWidth = 0; minimumWidth = 0; minHeight = 0; minimumHeight = 0
            includeFontPadding = false
            background = GradientDrawable().apply {
                setColor(if (active) accent else if (label.length > 4) keyAlt else key)
                cornerRadius = dp(6).toFloat()
                setStroke(dp(1), if (active) accent else outline)
            }
            setPadding(dp(1), 0, dp(1), 0)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(0, dp(if (label.contains("\n")) 38 else 42), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

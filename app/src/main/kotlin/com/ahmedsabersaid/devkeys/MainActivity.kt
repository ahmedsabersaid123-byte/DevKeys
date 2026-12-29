package com.ahmedsabersaid.devkeys

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(0xFF15191F.toInt())
        }
        val title = TextView(this).apply {
            text = "DevKeys"
            textSize = 30f
            setTextColor(0xFFF4F6F8.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Programming keyboard for Android"
            textSize = 15f
            setTextColor(0xFFB7C0CC.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 32)
        }
        val enable = Button(this).apply {
            text = "Enable DevKeys"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }
        val choose = Button(this).apply {
            text = "Choose DevKeys"
            setOnClickListener {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }
        val note = TextView(this).apply {
            text = "Enable the keyboard in Android settings, then select DevKeys as your current keyboard."
            textSize = 13f
            setTextColor(0xFFB7C0CC.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(enable)
        root.addView(choose)
        root.addView(note)
        setContentView(root)
    }
}

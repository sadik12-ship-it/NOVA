package com.sadik.nova

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

object Ui {
    const val BG = 0xFF0B0B12.toInt()
    const val PANEL = 0xFF171722.toInt()
    const val PANEL2 = 0xFF20202D.toInt()
    const val WHITE = 0xFFF5F3FF.toInt()
    const val MUTED = 0xFFA6A3B5.toInt()
    const val PURPLE = 0xFFA78BFA.toInt()

    fun page(c: Context): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(c, 18), dp(c, 14), dp(c, 18), dp(c, 16))
        setBackgroundColor(BG)
    }
    fun text(c: Context, value: String, size: Float = 15f, color: Int = WHITE, bold: Boolean = false): TextView =
        TextView(c).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(dp(c, 2).toFloat(), 1f)
        }
    fun button(c: Context, value: String, primary: Boolean = false): Button = Button(c).apply {
        text = value; textSize = 13f; isAllCaps = false
        setTextColor(if (primary) Color.BLACK else WHITE)
        background = rounded(if (primary) PURPLE else PANEL2, 14, c)
        minHeight = dp(c, 46); stateListAnimator = null
    }
    fun rounded(color: Int, radius: Int, c: Context): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(c, radius).toFloat() }
    fun dp(c: Context, n: Int) = (n * c.resources.displayMetrics.density).toInt()
    fun field(c: Context, hintText: String, secret: Boolean = false): EditText = EditText(c).apply {
        hint = hintText; setHintTextColor(MUTED); setTextColor(WHITE); textSize = 15f
        setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10))
        background = rounded(PANEL2, 12, c)
        if (secret) inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
    }
    fun label(c: Context, value: String): TextView = text(c, value, 12f, MUTED, true).apply {
        setPadding(2, dp(c, 12), 2, dp(c, 6))
    }
    fun gap(c: Context, h: Int = 10) = View(c).apply { layoutParams = LinearLayout.LayoutParams(1, dp(c, h)) }
}

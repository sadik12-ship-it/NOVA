
package com.sadik.nova

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val purple = Color.rgb(153, 102, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(180, 170, 205)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(17, 12, 29)
        window.navigationBarColor = Color.rgb(17, 12, 29)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(14))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(37, 23, 65),
                    Color.rgb(19, 15, 34),
                    Color.rgb(10, 10, 18)
                )
            )
        }

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }

        header.addView(label("NOVA", 26f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f))

        header.addView(label("● ONLINE", 12f,
            Color.rgb(120, 230, 170), true))

        root.addView(header)

        root.addView(space(35))

        root.addView(label(
            "YOUR PERSONAL AI",
            12f, purple, true
        ))

        root.addView(space(8))

        root.addView(label(
            "Hello! I'm NOVA.",
            29f, white, true
        ))

        root.addView(space(8))

        root.addView(label(
            "Your intelligent assistant is ready.",
            14f, muted, false
        ))

        root.addView(space(35))

        val orb = TextView(this).apply {
            text = "N"
            textSize = 65f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(80, 65, 190),
                    Color.rgb(180, 65, 255),
                    Color.rgb(55, 130, 255)
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(3), Color.rgb(190, 150, 255))
            }
            elevation = dp(15).toFloat()
        }

        val orbContainer = FrameLayout(this).apply {
            addView(orb, FrameLayout.LayoutParams(
                dp(165), dp(165), Gravity.CENTER
            ))
        }

        root.addView(orbContainer,
            LinearLayout.LayoutParams(-1, dp(190)))

        root.addView(space(12))

        root.addView(label(
            "NOVA AI ASSISTANT",
            15f, white, true
        ).apply {
            gravity = Gravity.CENTER
        })

        root.addView(space(8))

        root.addView(label(
            "Tap the microphone to start your conversation",
            12f, muted, false
        ).apply {
            gravity = Gravity.CENTER
        })

        root.addView(space(35))

        val chat = EditText(this).apply {
            hint = "Message NOVA..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = rounded(Color.rgb(43, 34, 61), 22)
        }

        root.addView(chat,
            LinearLayout.LayoutParams(-1, dp(52)))

        root.addView(space(14))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val voice = actionButton("🎙 Voice")
        val send = actionButton("➤ Send")

        actions.addView(voice,
            LinearLayout.LayoutParams(0, dp(50), 1f))

        actions.addView(spaceHorizontal(12))

        actions.addView(send,
            LinearLayout.LayoutParams(0, dp(50), 1f))

        root.addView(actions)

        root.addView(space(22))

        root.addView(label(
            "QUICK ACCESS",
            12f, muted, true
        ))

        root.addView(space(12))

        val quick = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        quick.addView(quickCard("💬", "Chat"))
        quick.addView(spaceHorizontal(8))
        quick.addView(quickCard("🧠", "Memory"))
        quick.addView(spaceHorizontal(8))
        quick.addView(quickCard("⚙️", "Settings"))

        root.addView(quick)

        root.addView(space(20))

        root.addView(label(
            "NOVA • YOUR AI COMPANION",
            10f, muted, false
        ).apply {
            gravity = Gravity.CENTER
        })

        voice.setOnClickListener {
            Toast.makeText(
                this,
                "Voice assistant coming soon!",
                Toast.LENGTH_SHORT
            ).show()
        }

        send.setOnClickListener {
            val message = chat.text.toString().trim()
            if (message.isNotEmpty()) {
                Toast.makeText(
                    this,
                    "Chat feature coming soon!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        setContentView(root)
    }

    private fun label(
        text: String,
        size: Float,
        color: Int,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun actionButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(white)
            isAllCaps = false
            background = rounded(
                Color.rgb(105, 69, 185), 18
            )
        }
    }

    private fun quickCard(
        emoji: String,
        title: String
    ): View {
        return TextView(this).apply {
            text = "$emoji\n$title"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(white)
            background = rounded(
                Color.rgb(48, 37, 69), 16
            )
            layoutParams = LinearLayout.LayoutParams(
                0, dp(75), 1f
            )
        }
    }

    private fun rounded(color: Int, radius: Int) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun spaceHorizontal(width: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(width), 1)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

package com.sadik.nova

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var messages: LinearLayout
    private lateinit var input: EditText
    private lateinit var providerLabel: TextView
    private lateinit var tts: TextToSpeech
    private val worker = Executors.newSingleThreadExecutor()
    private val history = mutableListOf<Pair<Boolean, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
        loadHistory()
        if (history.isEmpty()) addMessage(false, "Hello! I'm NOVA. Add an API provider in Settings to start chatting.")
    }

    private fun buildUi() {
        val page = Ui.page(this)
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(Ui.text(this, "NOVA", 25f, Ui.WHITE, true))
        providerLabel = Ui.text(this, "Personal AI Assistant", 11f, Ui.MUTED)
        brand.addView(providerLabel)
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val settings = Ui.button(this, "⚙", false)
        settings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        header.addView(settings)
        page.addView(header)
        page.addView(Ui.gap(this, 12))
        val line = Ui.text(this, "YOUR AI CONVERSATION", 10f, Ui.MUTED, true)
        page.addView(line)
        val scroll = ScrollView(this).apply { isFillViewport = true }
        messages = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, Ui.dp(this@MainActivity, 12), 0, Ui.dp(this@MainActivity, 12)) }
        scroll.addView(messages)
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val composer = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        input = Ui.field(this, "Message NOVA…").apply { minHeight = Ui.dp(this@MainActivity, 52) }
        composer.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        val mic = Ui.button(this, "🎙")
        mic.setOnClickListener { startVoiceInput() }
        composer.addView(mic)
        val send = Ui.button(this, "➤", true)
        send.setOnClickListener { sendMessage() }
        composer.addView(send)
        page.addView(Ui.gap(this, 8))
        page.addView(composer)
        setContentView(page)
        refreshProvider()
    }

    override fun onResume() { super.onResume(); if (::providerLabel.isInitialized) refreshProvider() }
    private fun refreshProvider() {
        val p = ProfileStore.active(this)
        providerLabel.text = p?.let { "Connected profile: ${it.name}" } ?: "No API provider • Open Settings"
    }

    private fun addMessage(user: Boolean, value: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@MainActivity, 14), Ui.dp(this@MainActivity, 11), Ui.dp(this@MainActivity, 14), Ui.dp(this@MainActivity, 11))
            background = Ui.rounded(if (user) 0xFF30264A.toInt() else Ui.PANEL, 16, this@MainActivity)
        }
        card.addView(Ui.text(this, if (user) "YOU" else "NOVA", 10f, Ui.PURPLE, true))
        card.addView(Ui.text(this, value, 15f))
        val lp = LinearLayout.LayoutParams(if (user) Ui.dp(this, 300) else -1, -2)
        lp.gravity = if (user) Gravity.END else Gravity.START
        lp.bottomMargin = Ui.dp(this, 10)
        messages.addView(card, lp)
        history += user to value
        saveHistory()
        messages.post { (messages.parent as? ScrollView)?.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun sendMessage() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) return
        input.setText("")
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(input.windowToken, 0)
        addMessage(true, prompt)
        val profile = ProfileStore.active(this)
        if (profile == null) { addMessage(false, "No API profile found. Tap ⚙ Settings and add Gemini or an OpenAI-compatible provider."); return }
        val key = ProfileStore.decryptKey(this, profile.encryptedKey)
        addMessage(false, "Thinking…")
        val placeholder = messages.getChildAt(messages.childCount - 1)
        worker.execute {
            val result = try { ApiClient.ask(profile, key, prompt) } catch (e: Exception) { "Sorry, I couldn't complete that request. ${e.message ?: "Check your connection and API settings."}" }
            runOnUiThread {
                messages.removeView(placeholder)
                if (history.isNotEmpty() && !history.last().first && history.last().second == "Thinking…") history.removeAt(history.lastIndex)
                addMessage(false, result)
            }
        }
    }

    private fun startVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to NOVA")
            }
            startActivityForResult(intent, 51)
        } catch (_: Exception) { Toast.makeText(this, "Speech recognition is not available on this device.", Toast.LENGTH_LONG).show() }
    }

    @Deprecated("Deprecated Android callback retained for broad compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 51 && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) { input.setText(spoken); sendMessage() }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts.language = Locale.getDefault()
    }

    private fun loadHistory() {
        val raw = getSharedPreferences("nova_chat", MODE_PRIVATE).getString("history", "[]") ?: "[]"
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i); history += o.getBoolean("user") to o.getString("text")
                renderMessage(o.getBoolean("user"), o.getString("text"))
            }
        } catch (_: Exception) { }
    }
    private fun renderMessage(user: Boolean, value: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@MainActivity, 14), Ui.dp(this@MainActivity, 11), Ui.dp(this@MainActivity, 14), Ui.dp(this@MainActivity, 11))
            background = Ui.rounded(if (user) 0xFF30264A.toInt() else Ui.PANEL, 16, this@MainActivity)
        }
        card.addView(Ui.text(this, if (user) "YOU" else "NOVA", 10f, Ui.PURPLE, true))
        card.addView(Ui.text(this, value, 15f))
        val lp = LinearLayout.LayoutParams(if (user) Ui.dp(this, 300) else -1, -2)
        lp.gravity = if (user) Gravity.END else Gravity.START; lp.bottomMargin = Ui.dp(this, 10)
        messages.addView(card, lp)
    }
    private fun saveHistory() {
        val arr = JSONArray()
        history.takeLast(80).forEach { (u, t) -> arr.put(JSONObject().put("user", u).put("text", t)) }
        getSharedPreferences("nova_chat", MODE_PRIVATE).edit().putString("history", arr.toString()).apply()
    }
    override fun onDestroy() { if (::tts.isInitialized) tts.shutdown(); worker.shutdown(); super.onDestroy() }
}

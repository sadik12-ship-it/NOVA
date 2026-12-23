package com.sadik.nova

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.util.UUID

class SettingsActivity : Activity() {
    private lateinit var list: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render() }

    private fun render() {
        val page = Ui.page(this)
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = Ui.text(this, "API PROVIDERS", 23f, Ui.WHITE, true)
        top.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val back = Ui.button(this, "Back")
        back.setOnClickListener { finish() }
        top.addView(back); page.addView(top)
        page.addView(Ui.text(this, "Add more than one provider and choose which one NOVA uses.", 13f, Ui.MUTED))
        page.addView(Ui.gap(this, 12))
        val add = Ui.button(this, "+ Add API provider", true)
        add.setOnClickListener { showEditor(null) }
        page.addView(add)
        page.addView(Ui.gap(this, 12))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(list)
        setContentView(page)
        refreshList()
    }

    private fun refreshList() {
        list.removeAllViews()
        val profiles = ProfileStore.all(this)
        if (profiles.isEmpty()) list.addView(Ui.text(this, "No providers yet. Add Gemini or an OpenAI-compatible API.", 14f, Ui.MUTED))
        profiles.forEach { p ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(Ui.dp(this@SettingsActivity, 14), Ui.dp(this@SettingsActivity, 12), Ui.dp(this@SettingsActivity, 14), Ui.dp(this@SettingsActivity, 12))
                background = Ui.rounded(Ui.PANEL, 16, this@SettingsActivity)
            }
            val name = Ui.text(this, p.name, 17f, Ui.WHITE, true)
            card.addView(name)
            card.addView(Ui.text(this, "${p.provider} • ${p.model}", 12f, Ui.MUTED))
            card.addView(Ui.gap(this, 8))
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            val active = ProfileStore.activeId(this) == p.id
            val use = Ui.button(this, if (active) "✓ Active" else "Use this", !active)
            use.setOnClickListener { ProfileStore.setActive(this, p.id); refreshList() }
            row.addView(use)
            val edit = Ui.button(this, "Edit")
            edit.setOnClickListener { showEditor(p) }; row.addView(edit)
            val delete = Ui.button(this, "Delete")
            delete.setOnClickListener {
                AlertDialog.Builder(this).setTitle("Delete provider?")
                    .setMessage("Remove ${p.name} from NOVA?")
                    .setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ ->
                        val updated = ProfileStore.all(this).filterNot { it.id == p.id }
                        ProfileStore.save(this, updated)
                        if (ProfileStore.activeId(this) == p.id) updated.firstOrNull()?.let { ProfileStore.setActive(this, it.id) }
                        refreshList()
                    }.show()
            }; row.addView(delete)
            card.addView(row)
            val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = Ui.dp(this, 10)
            list.addView(card, lp)
        }
        list.addView(Ui.text(this, "Supported formats: Google Gemini and OpenAI-compatible chat completions APIs. Provider availability, pricing and model names depend on the service you choose.", 11f, Ui.MUTED))
    }

    private fun showEditor(existing: ApiProfile?) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(Ui.dp(this@SettingsActivity, 18), Ui.dp(this@SettingsActivity, 6), Ui.dp(this@SettingsActivity, 18), 0)
        }
        fun addField(label: String, hint: String, value: String = "", secret: Boolean = false): EditText {
            box.addView(Ui.label(this, label))
            val field = Ui.field(this, hint, secret); field.setText(value); box.addView(field)
            return field
        }
        val name = addField("PROFILE NAME", "e.g. My Gemini", existing?.name ?: "")
        box.addView(Ui.label(this, "PROVIDER"))
        val provider = Spinner(this)
        val options = listOf("Gemini", "OpenAI-compatible")
        provider.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
        provider.setSelection(if (existing?.provider == "OpenAI-compatible") 1 else 0)
        box.addView(provider)
        val base = addField("BASE URL", "API base URL", existing?.baseUrl ?: "https://generativelanguage.googleapis.com/v1beta/models")
        val model = addField("MODEL", "e.g. gemini-2.0-flash", existing?.model ?: "gemini-2.0-flash")
        val key = addField("API KEY", "Paste your API key", existing?.let { ProfileStore.decryptKey(this, it.encryptedKey) } ?: "", true)
        provider.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (position == 0) {
                    if (base.text.toString().isBlank() || base.text.toString().contains("api.openai.com")) base.setText("https://generativelanguage.googleapis.com/v1beta/models")
                    if (model.text.toString().isBlank() || model.text.toString() == "gpt-4o-mini") model.setText("gemini-2.0-flash")
                } else {
                    if (base.text.toString().isBlank() || base.text.toString().contains("generativelanguage")) base.setText("https://api.openai.com/v1")
                    if (model.text.toString().isBlank() || model.text.toString().startsWith("gemini")) model.setText("gpt-4o-mini")
                }
            }
        }
        val scroll = ScrollView(this); scroll.addView(box)
        AlertDialog.Builder(this).setTitle(if (existing == null) "Add API provider" else "Edit API provider")
            .setView(scroll).setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null).create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val n = name.text.toString().trim()
                        val k = key.text.toString().trim()
                        if (n.isBlank() || model.text.toString().isBlank() || base.text.toString().isBlank() || (k.isBlank() && existing == null)) {
                            Toast.makeText(this, "Fill in name, base URL, model and API key.", Toast.LENGTH_LONG).show(); return@setOnClickListener
                        }
                        val profiles = ProfileStore.all(this)
                        val p = ApiProfile(existing?.id ?: UUID.randomUUID().toString(), n,
                            options[provider.selectedItemPosition], base.text.toString().trim(), model.text.toString().trim(),
                            if (k.isBlank() && existing != null) existing.encryptedKey else ProfileStore.encryptKey(this, k))
                        profiles.removeAll { it.id == p.id }; profiles.add(p); ProfileStore.save(this, profiles)
                        if (existing == null || ProfileStore.activeId(this) == null) ProfileStore.setActive(this, p.id)
                        dialog.dismiss(); refreshList()
                    }
                }
                dialog.show()
            }
    }
}

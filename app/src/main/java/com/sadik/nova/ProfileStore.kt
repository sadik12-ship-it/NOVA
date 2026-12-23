package com.sadik.nova

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object ProfileStore {
    private const val PREFS = "nova_profiles"
    private const val DATA = "profiles"
    private const val ACTIVE = "active_profile"
    private const val ALIAS = "nova_api_key_aes"

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun all(c: Context): MutableList<ApiProfile> {
        val arr = JSONArray(prefs(c).getString(DATA, "[]") ?: "[]")
        val out = mutableListOf<ApiProfile>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out += ApiProfile(o.getString("id"), o.getString("name"), o.getString("provider"),
                o.getString("baseUrl"), o.getString("model"), o.optString("encryptedKey", ""))
        }
        return out
    }

    fun save(c: Context, profiles: List<ApiProfile>) {
        val arr = JSONArray()
        profiles.forEach { p ->
            arr.put(JSONObject().put("id", p.id).put("name", p.name).put("provider", p.provider)
                .put("baseUrl", p.baseUrl).put("model", p.model).put("encryptedKey", p.encryptedKey))
        }
        prefs(c).edit().putString(DATA, arr.toString()).apply()
    }

    fun activeId(c: Context): String? = prefs(c).getString(ACTIVE, null)
    fun setActive(c: Context, id: String) { prefs(c).edit().putString(ACTIVE, id).apply() }
    fun active(c: Context): ApiProfile? {
        val list = all(c)
        return list.firstOrNull { it.id == activeId(c) } ?: list.firstOrNull()
    }

    fun encryptKey(c: Context, value: String): String {
        if (value.isBlank()) return ""
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    fun decryptKey(c: Context, value: String): String {
        if (value.isBlank()) return ""
        return try {
            val raw = Base64.decode(value, Base64.NO_WRAP)
            val iv = raw.copyOfRange(0, 12)
            val body = raw.copyOfRange(12, raw.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(body), Charsets.UTF_8)
        } catch (_: Exception) { "" }
    }

    private fun getKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }
}

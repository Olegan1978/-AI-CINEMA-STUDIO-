package com.aicinema.studio

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AiProviderConfig(
    val endpoint: String,
    val model: String,
    val apiKey: String
)

object AiProviderStore {
    private const val PREFS = "ai_provider_secure"
    private const val VALUE = "config"
    private const val ALIAS = "ai_cinema_provider_key"

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    fun save(context: Context, config: AiProviderConfig) {
        val plain = JSONObject().apply {
            put("endpoint", config.endpoint.trim())
            put("model", config.model.trim())
            put("apiKey", config.apiKey)
        }.toString().toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(plain)
        val packed = cipher.iv + encrypted
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(VALUE, Base64.encodeToString(packed, Base64.NO_WRAP)).apply()
    }

    fun load(context: Context): AiProviderConfig? = try {
        val packed = Base64.decode(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(VALUE, null),
            Base64.NO_WRAP
        )
        require(packed.size > 12)
        val iv = packed.copyOfRange(0, 12)
        val encrypted = packed.copyOfRange(12, packed.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        val json = JSONObject(String(cipher.doFinal(encrypted), Charsets.UTF_8))
        AiProviderConfig(
            endpoint = json.optString("endpoint"),
            model = json.optString("model"),
            apiKey = json.optString("apiKey")
        )
    } catch (_: Exception) { null }
}

object AiProductionClient {
    suspend fun generate(config: AiProviderConfig, prompt: String): String = withContext(Dispatchers.IO) {
        require(config.endpoint.startsWith("https://", ignoreCase = true)) {
            "Для защиты ключа укажи HTTPS-адрес API."
        }
        require(config.model.isNotBlank()) { "Укажи название модели." }
        require(config.apiKey.isNotBlank()) { "Укажи API-ключ." }

        val connection = (URL(config.endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 180000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Authorization", "Bearer ${config.apiKey}")
        }
        try {
            val body = JSONObject().apply {
                put("model", config.model)
                put("temperature", 0.7)
                put("messages", JSONArray().put(
                    JSONObject().put("role", "user").put("content", prompt)
                ))
            }.toString()
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val detail = try { JSONObject(response).optString("error", response) } catch (_: Exception) { response }
                throw IllegalStateException("Ошибка API HTTP $code: ${detail.take(700)}")
            }
            val content = JSONObject(response).optJSONArray("choices")
                ?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
                ?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Модель вернула пустой ответ. Проверь совместимость API.")
            content.trim()
        } finally {
            connection.disconnect()
        }
    }
}

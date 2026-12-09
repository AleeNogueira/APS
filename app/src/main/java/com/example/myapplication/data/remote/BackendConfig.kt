package com.example.myapplication.data.remote

import android.content.Context
import android.content.SharedPreferences

/**
 * RF002 - Gerenciador de Configurações da URL Base do Backend REST.
 */
object BackendConfig {

    private const val PREFS_NAME = "santos_port_config"
    private const val KEY_BASE_URL = "backend_base_url"

    const val DEFAULT_EMULATOR_URL = "http://10.0.2.2:8080"
    const val DEFAULT_ADB_REVERSE_URL = "http://127.0.0.1:8080"
    const val DEFAULT_WIFI_URL = "http://192.168.1.100:8080"

    private var sharedPreferences: SharedPreferences? = null

    fun init(context: Context) {
        if (sharedPreferences == null) {
            sharedPreferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    var baseUrl: String
        get() {
            val url = sharedPreferences?.getString(KEY_BASE_URL, DEFAULT_EMULATOR_URL) ?: DEFAULT_EMULATOR_URL
            return if (url.endsWith("/")) url.substring(0, url.length - 1) else url
        }
        set(value) {
            val cleanUrl = value.trim()
            val formatted = if (cleanUrl.endsWith("/")) cleanUrl.substring(0, cleanUrl.length - 1) else cleanUrl
            sharedPreferences?.edit()?.putString(KEY_BASE_URL, formatted)?.apply()
        }
}

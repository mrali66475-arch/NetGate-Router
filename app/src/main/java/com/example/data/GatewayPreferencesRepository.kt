package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gatewayDataStore: DataStore<Preferences> by preferencesDataStore(name = "netgate_prefs")

class GatewayPreferencesRepository(private val context: Context) {

    private object Keys {
        val CUSTOM_GATEWAY_IP = stringPreferencesKey("custom_gateway_ip")
        val LAST_PORTAL_URL = stringPreferencesKey("last_portal_url")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val customGatewayIpFlow: Flow<String?> = context.gatewayDataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_GATEWAY_IP]
    }

    val lastPortalUrlFlow: Flow<String?> = context.gatewayDataStore.data.map { prefs ->
        prefs[Keys.LAST_PORTAL_URL]
    }

    val languageFlow: Flow<AppLanguage> = context.gatewayDataStore.data.map { prefs ->
        when (prefs[Keys.APP_LANGUAGE]) {
            AppLanguage.ROMAN_URDU.code -> AppLanguage.ROMAN_URDU
            else -> AppLanguage.EN
        }
    }

    suspend fun saveCustomGatewayIp(ip: String?) {
        context.gatewayDataStore.edit { prefs ->
            if (ip.isNullOrBlank()) {
                prefs.remove(Keys.CUSTOM_GATEWAY_IP)
            } else {
                prefs[Keys.CUSTOM_GATEWAY_IP] = ip.trim()
            }
        }
    }

    suspend fun saveLastPortalUrl(url: String) {
        context.gatewayDataStore.edit { prefs ->
            prefs[Keys.LAST_PORTAL_URL] = url.trim()
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.gatewayDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }
}

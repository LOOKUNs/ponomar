package com.tihiyponomar.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.tihiyponomar.app.model.Role
import com.tihiyponomar.app.model.ServiceLogEntry
import com.tihiyponomar.app.model.ServiceType

class Prefs(context: Context) {
    private val prefs = context.getSharedPreferences("tihiy_ponomar", Context.MODE_PRIVATE)
    private val gson = Gson()

    var lastRole: Role
        get() = try {
            Role.valueOf(prefs.getString("last_role", Role.ALTAR.name)!!)
        } catch (e: Exception) {
            Role.ALTAR
        }
        set(value) = prefs.edit().putString("last_role", value.name).apply()

    var lastServiceType: ServiceType
        get() = try {
            ServiceType.valueOf(prefs.getString("last_type", ServiceType.LITURGY.name)!!)
        } catch (e: Exception) {
            ServiceType.LITURGY
        }
        set(value) = prefs.edit().putString("last_type", value.name).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration", true)
        set(value) = prefs.edit().putBoolean("vibration", value).apply()

    fun addLog(entry: ServiceLogEntry) {
        val list = getLogs().toMutableList()
        list.add(0, entry) // новые сверху
        if (list.size > 100) list.removeAt(list.lastIndex) // ограничение
        prefs.edit().putString("logs", gson.toJson(list)).apply()
    }

    fun getLogs(): List<ServiceLogEntry> {
        val json = prefs.getString("logs", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ServiceLogEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun clearLogs() {
        prefs.edit().remove("logs").apply()
    }
}

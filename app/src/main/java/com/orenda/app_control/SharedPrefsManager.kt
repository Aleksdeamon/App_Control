package com.orenda.app_control

import android.content.Context

class SharedPrefsManager(context: Context) {
    private val p = context.getSharedPreferences("OrendaPrefs", Context.MODE_PRIVATE)

    fun save(e: List<String>, a: List<String>, c: List<String>, d: List<String>) {
        p.edit().apply {
            putString("e", e.joinToString("|"))
            putString("a", a.joinToString("|"))
            putString("c", c.joinToString("|"))
            putString("d", d.joinToString("|"))
            apply()
        }
    }

    fun load(k: String, def: String): MutableList<String> {
        val s = p.getString(k, def) ?: def
        return if (s.isBlank()) mutableListOf() else s.split("|").toMutableList()
    }
}

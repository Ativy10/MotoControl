package com.motocare.app.data

import android.content.Context

/** Preferencias simples guardadas solo en el dispositivo. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("motocare", Context.MODE_PRIVATE)

    var nombre: String
        get() = sp.getString("nombre", "") ?: ""
        set(v) = sp.edit().putString("nombre", v).apply()

    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()

    var motoSeleccionada: Long
        get() = sp.getLong("moto_sel", -1L)
        set(v) = sp.edit().putLong("moto_sel", v).apply()

    /** Claves de alertas que ya se notificaron, para no repetir el aviso cada día. */
    var avisados: Set<String>
        get() = HashSet(sp.getStringSet("avisados", emptySet()) ?: emptySet())
        set(v) = sp.edit().putStringSet("avisados", HashSet(v)).apply()
}

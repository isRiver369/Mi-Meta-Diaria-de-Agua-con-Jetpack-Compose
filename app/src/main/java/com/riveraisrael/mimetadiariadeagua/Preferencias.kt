package com.riveraisrael.mimetadiariadeagua


import android.content.Context

const val CLAVE_NOMBRE = "nombre"
const val CLAVE_META = "meta"
const val CLAVE_VASOS = "vasos_hoy"
const val CLAVE_MODO_OSCURO = "modo_oscuro"
const val CLAVE_FECHA = "ultima_fecha"

class Preferencias(context: Context) {

    private val prefs = context.getSharedPreferences("agua", Context.MODE_PRIVATE)

    fun nombre(): String = prefs.getString(CLAVE_NOMBRE, "") ?: ""
    fun guardarNombre(valor: String) = prefs.edit().putString(CLAVE_NOMBRE, valor).apply()

    fun meta(): Int = prefs.getInt(CLAVE_META, 8)
    fun guardarMeta(valor: Int) = prefs.edit().putInt(CLAVE_META, valor).apply()

    fun vasos(): Int = prefs.getInt(CLAVE_VASOS, 0)
    fun guardarVasos(valor: Int) = prefs.edit().putInt(CLAVE_VASOS, valor).apply()

    fun modoOscuro(): Boolean = prefs.getBoolean(CLAVE_MODO_OSCURO, false)
    fun guardarModoOscuro(valor: Boolean) = prefs.edit().putBoolean(CLAVE_MODO_OSCURO, valor).apply()

    fun fecha(): String = prefs.getString(CLAVE_FECHA, "") ?: ""
    fun guardarFecha(valor: String) = prefs.edit().putString(CLAVE_FECHA, valor).apply()

    fun borrarTodo() = prefs.edit().clear().apply()
}
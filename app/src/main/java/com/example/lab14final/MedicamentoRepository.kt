package com.example.lab14final

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class Medicamento(
    val nombre: String,
    val dosis: String,
    val stock: Int,
    val consumidoHoy: Int,
    val historial: Map<String, Int>
)

private val Context.medicamentosDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dispensalud_prefs"
)

private val MEDICAMENTOS_KEY = stringPreferencesKey("medicamentos")

object MedicamentoRepository {

    val DIAS = listOf("LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB", "DOM")

    suspend fun getMedicamentos(context: Context): List<Medicamento> {
        val raw = context.medicamentosDataStore.data
            .map { it[MEDICAMENTOS_KEY] }
            .first()

        if (raw.isNullOrBlank()) {
            val iniciales = ejemplos()
            guardar(context, iniciales)
            return iniciales
        }

        return parsear(raw)
    }

    suspend fun addMedicamento(context: Context, nombre: String, dosis: String, stock: Int) {
        val actuales = getMedicamentos(context).toMutableList()
        actuales.add(
            Medicamento(
                nombre = nombre.trim(),
                dosis = dosis.trim(),
                stock = stock,
                consumidoHoy = 0,
                historial = DIAS.associateWith { 0 }
            )
        )
        guardar(context, actuales)
    }

    suspend fun registrarToma(context: Context, nombre: String) {
        val hoy = diaActual()
        val actualizados = getMedicamentos(context).map { medicamento ->
            if (medicamento.nombre.equals(nombre, ignoreCase = true)) {
                val historial = medicamento.historial.toMutableMap()
                historial[hoy] = (historial[hoy] ?: 0) + 1

                medicamento.copy(
                    stock = (medicamento.stock - 1).coerceAtLeast(0),
                    consumidoHoy = medicamento.consumidoHoy + 1,
                    historial = historial
                )
            } else {
                medicamento
            }
        }
        guardar(context, actualizados)
    }

    fun resumen(medicamentos: List<Medicamento>): Pair<Int, Int> {
        val activos = medicamentos.size
        val tomasHoy = medicamentos.sumOf { it.consumidoHoy }
        return activos to tomasHoy
    }

    private suspend fun guardar(context: Context, medicamentos: List<Medicamento>) {
        val arreglo = JSONArray()

        medicamentos.forEach { medicamento ->
            val objeto = JSONObject()
                .put("nombre", medicamento.nombre)
                .put("dosis", medicamento.dosis)
                .put("stock", medicamento.stock)
                .put("consumidoHoy", medicamento.consumidoHoy)

            val historial = JSONObject()
            medicamento.historial.forEach { (dia, cantidad) ->
                historial.put(dia, cantidad)
            }
            objeto.put("historial", historial)

            arreglo.put(objeto)
        }

        context.medicamentosDataStore.edit { preferences ->
            preferences[MEDICAMENTOS_KEY] = arreglo.toString()
        }
    }

    private fun parsear(raw: String): List<Medicamento> {
        val arreglo = JSONArray(raw)
        val resultado = mutableListOf<Medicamento>()

        for (i in 0 until arreglo.length()) {
            val objeto = arreglo.getJSONObject(i)
            val historialJson = objeto.optJSONObject("historial") ?: JSONObject()
            val historial = DIAS.associateWith { dia -> historialJson.optInt(dia, 0) }

            resultado.add(
                Medicamento(
                    nombre = objeto.optString("nombre", "Medicamento"),
                    dosis = objeto.optString("dosis", ""),
                    stock = objeto.optInt("stock", 0),
                    consumidoHoy = objeto.optInt("consumidoHoy", 0),
                    historial = historial
                )
            )
        }

        return resultado
    }

    private fun ejemplos(): List<Medicamento> {
        val hoy = diaActual()

        return listOf(
            Medicamento(
                nombre = "Paracetamol",
                dosis = "500 mg",
                stock = 18,
                consumidoHoy = 2,
                historial = mapOf(
                    "LUN" to 3, "MAR" to 2, "MIÉ" to 4,
                    "JUE" to 1, "VIE" to 3, "SÁB" to 2, "DOM" to 2
                ).actualizado(hoy, 2)
            ),
            Medicamento(
                nombre = "Losartán",
                dosis = "50 mg",
                stock = 11,
                consumidoHoy = 1,
                historial = mapOf(
                    "LUN" to 1, "MAR" to 1, "MIÉ" to 2,
                    "JUE" to 1, "VIE" to 1, "SÁB" to 0, "DOM" to 1
                ).actualizado(hoy, 1)
            ),
            Medicamento(
                nombre = "Vitamina D",
                dosis = "1000 UI",
                stock = 24,
                consumidoHoy = 1,
                historial = mapOf(
                    "LUN" to 1, "MAR" to 0, "MIÉ" to 1,
                    "JUE" to 1, "VIE" to 1, "SÁB" to 1, "DOM" to 1
                ).actualizado(hoy, 1)
            )
        )
    }

    private fun Map<String, Int>.actualizado(dia: String, valor: Int): Map<String, Int> {
        return this.toMutableMap().apply { this[dia] = valor }.toMap()
    }

    private fun diaActual(): String {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "LUN"
            Calendar.TUESDAY -> "MAR"
            Calendar.WEDNESDAY -> "MIÉ"
            Calendar.THURSDAY -> "JUE"
            Calendar.FRIDAY -> "VIE"
            Calendar.SATURDAY -> "SÁB"
            else -> "DOM"
        }
    }
}

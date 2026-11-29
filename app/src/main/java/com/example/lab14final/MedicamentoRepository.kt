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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class Medicamento(
    val nombre: String,
    val dosis: String,
    val stock: Int,
    val consumidoHoy: Int,
    val objetivoDiario: Int,
    val historial: Map<String, Int>
)

data class ProximaDosis(
    val hora: String,
    val medicamento: String,
    val dosis: String,
    val manana: Boolean
)

data class Resumen(
    val activos: Int,
    val tomasHoy: Int,
    val objetivo: Int,
    val stockTotal: Int
) {
    val progreso: Float
        get() = if (objetivo == 0) 0f else (tomasHoy.toFloat() / objetivo).coerceIn(0f, 1f)

    val completado: Boolean
        get() = objetivo > 0 && tomasHoy >= objetivo
}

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
                objetivoDiario = 1,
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

    suspend fun registrarTomaAutomatica(context: Context) {
        val actuales = getMedicamentos(context)
        val pendiente = actuales.firstOrNull { it.consumidoHoy < it.objetivoDiario }
            ?: actuales.firstOrNull()
            ?: return
        registrarToma(context, pendiente.nombre)
    }

    fun resumen(medicamentos: List<Medicamento>): Resumen {
        return Resumen(
            activos = medicamentos.size,
            tomasHoy = medicamentos.sumOf { it.consumidoHoy },
            objetivo = medicamentos.sumOf { it.objetivoDiario },
            stockTotal = medicamentos.sumOf { it.stock }
        )
    }

    fun proximaDosis(medicamentos: List<Medicamento>): ProximaDosis? {
        val ahora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val horarios = listOf("08:00", "14:00", "20:00")

        val pendientes = medicamentos.filter { it.consumidoHoy < it.objetivoDiario }
        if (pendientes.isEmpty()) return null

        val candidatas = mutableListOf<ProximaDosis>()
        pendientes.forEach { medicamento ->
            val inicio = medicamento.consumidoHoy.coerceAtMost(medicamento.objetivoDiario - 1)
            for (i in inicio until medicamento.objetivoDiario) {
                candidatas.add(
                    ProximaDosis(
                        hora = horarios.getOrNull(i) ?: horarios.last(),
                        medicamento = medicamento.nombre,
                        dosis = medicamento.dosis,
                        manana = false
                    )
                )
            }
        }

        val deHoy = candidatas.filter { it.hora > ahora }.minByOrNull { it.hora }
        if (deHoy != null) return deHoy

        val primera = candidatas.minByOrNull { it.hora } ?: return null
        return primera.copy(hora = horarios.first(), manana = true)
    }

    private suspend fun guardar(context: Context, medicamentos: List<Medicamento>) {
        val arreglo = JSONArray()

        medicamentos.forEach { medicamento ->
            val objeto = JSONObject()
                .put("nombre", medicamento.nombre)
                .put("dosis", medicamento.dosis)
                .put("stock", medicamento.stock)
                .put("consumidoHoy", medicamento.consumidoHoy)
                .put("objetivoDiario", medicamento.objetivoDiario)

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
                    objetivoDiario = objeto.optInt("objetivoDiario", 1),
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
                consumidoHoy = 1,
                objetivoDiario = 2,
                historial = mapOf(
                    "LUN" to 3, "MAR" to 2, "MIÉ" to 4,
                    "JUE" to 1, "VIE" to 3, "SÁB" to 2, "DOM" to 2
                ).actualizado(hoy, 1)
            ),
            Medicamento(
                nombre = "Losartán",
                dosis = "50 mg",
                stock = 11,
                consumidoHoy = 1,
                objetivoDiario = 1,
                historial = mapOf(
                    "LUN" to 1, "MAR" to 1, "MIÉ" to 2,
                    "JUE" to 1, "VIE" to 1, "SÁB" to 0, "DOM" to 1
                ).actualizado(hoy, 1)
            ),
            Medicamento(
                nombre = "Vitamina D",
                dosis = "1000 UI",
                stock = 24,
                consumidoHoy = 0,
                objetivoDiario = 1,
                historial = mapOf(
                    "LUN" to 1, "MAR" to 0, "MIÉ" to 1,
                    "JUE" to 1, "VIE" to 1, "SÁB" to 1, "DOM" to 1
                ).actualizado(hoy, 0)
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

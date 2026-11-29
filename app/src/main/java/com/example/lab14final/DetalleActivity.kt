package com.example.lab14final

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch

class DetalleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B1B33)
                ) {
                    PantallaConsumo()
                }
            }
        }
    }
}

@Composable
fun PantallaConsumo() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var medicamentos by remember { mutableStateOf<List<Medicamento>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var actualizacion by remember { mutableStateOf(0) }

    LaunchedEffect(actualizacion) {
        medicamentos = MedicamentoRepository.getMedicamentos(context)
        cargando = false
    }

    val resumen = MedicamentoRepository.resumen(medicamentos)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DispenSalud",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Seguimiento de tomas · pastillero inteligente",
            color = Color(0xFF00B8F4),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (cargando) {
            Text(text = "Cargando datos del pastillero…", color = Color.White)
        } else {
            TarjetasResumen(resumen)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (resumen.completado) {
                    "Completado · todas las tomas del día fueron registradas"
                } else {
                    "En progreso · faltan ${resumen.objetivo - resumen.tomasHoy} toma(s) para completar el día"
                },
                color = if (resumen.completado) Color(0xFF34D399) else Color(0xFFBFD7EA),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = resumen.progreso,
                color = if (resumen.completado) Color(0xFF34D399) else Color(0xFF00B8F4),
                trackColor = Color(0xFF2A4A70),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "El dispensador envía lecturas parciales. Actualizar registra solo una dosis pendiente; las demás se conservan.",
                color = Color(0xFFBFD7EA),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        MedicamentoRepository.registrarTomaAutomatica(context)
                        FinalWidgetContent().updateAll(context)
                        actualizacion++
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Actualizar")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Consumo día a día",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            GraficoConsumo(medicamentos)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Medicamentos registrados",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            medicamentos.forEach { medicamento ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF123A5E), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "${medicamento.nombre} · ${medicamento.dosis}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = (medicamento.stock.coerceAtMost(30) / 30f).coerceIn(0f, 1f),
                        color = Color(0xFF00B8F4),
                        trackColor = Color(0xFF2A4A70),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Stock: ${medicamento.stock} und  ·  Hoy: ${medicamento.consumidoHoy}/${medicamento.objetivoDiario} toma(s)",
                        color = Color(0xFFBFD7EA),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { (context as? Activity)?.finish() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Volver al inicio")
            }
        }
    }
}

@Composable
private fun TarjetasResumen(resumen: Resumen) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        TarjetaResumen(valor = resumen.activos.toString(), etiqueta = "Medicamentos")
        TarjetaResumen(
            valor = "${resumen.tomasHoy}/${resumen.objetivo}",
            etiqueta = "Tomas hoy"
        )
        TarjetaResumen(valor = resumen.stockTotal.toString(), etiqueta = "Stock total")
    }
}

@Composable
private fun TarjetaResumen(valor: String, etiqueta: String) {
    Column(
        modifier = Modifier
            .background(Color(0xFF123A5E), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = valor,
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF00B8F4)
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFBFD7EA)
        )
    }
}

@Composable
private fun GraficoConsumo(medicamentos: List<Medicamento>) {
    val totales = MedicamentoRepository.DIAS.associateWith { dia ->
        medicamentos.sumOf { it.historial[dia] ?: 0 }
    }
    val maximo = (totales.values.maxOrNull() ?: 1).coerceAtLeast(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        MedicamentoRepository.DIAS.forEach { dia ->
            val valor = totales[dia] ?: 0
            val altura = if (valor == 0) 4.dp else (88.dp * (valor.toFloat() / maximo))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(88.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(altura)
                            .background(
                                Color(0xFF00B8F4),
                                RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dia,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBFD7EA)
                )

                Text(
                    text = valor.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}

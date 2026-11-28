package com.example.lab14final

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

class FinalWidgetContent : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val medicamentos = MedicamentoRepository.getMedicamentos(context)
        val (activos, tomasHoy) = MedicamentoRepository.resumen(medicamentos)

        provideContent {
            GlanceTheme {
                ContenidoWidget(medicamentos, activos, tomasHoy)
            }
        }
    }
}

@Composable
private fun ContenidoWidget(
    medicamentos: List<Medicamento>,
    activos: Int,
    tomasHoy: Int
) {
    val azulOscuro = Color(0xFF0B1B33)
    val celeste = Color(0xFF00B8F4)
    val blanco = Color.White
    val grisClaro = Color(0xFFBFD7EA)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(azulOscuro))
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(5.dp)
                .background(ColorProvider(celeste))
        ) {}

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = "DispenSalud",
            style = TextStyle(
                color = ColorProvider(blanco),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Text(
            text = "Pastillero inteligente",
            style = TextStyle(
                color = ColorProvider(celeste),
                fontSize = 11.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = "$activos medicamentos  ·  $tomasHoy tomas hoy",
            style = TextStyle(
                color = ColorProvider(blanco),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        medicamentos.take(2).forEach { medicamento ->
            Text(
                text = "${medicamento.nombre} · ${medicamento.dosis} · stock ${medicamento.stock}",
                style = TextStyle(
                    color = ColorProvider(grisClaro),
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Row(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                text = "Agregar",
                onClick = actionStartActivity<AgregarMedicamentoActivity>(),
                style = TextStyle(
                    color = ColorProvider(blanco),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = ColorProvider(celeste),
                    contentColor = ColorProvider(blanco)
                )
            )

            Spacer(modifier = GlanceModifier.width(12.dp))

            Button(
                text = "Consumo",
                onClick = actionStartActivity<DetalleActivity>(),
                style = TextStyle(
                    color = ColorProvider(blanco),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = ColorProvider(Color(0xFF123A5E)),
                    contentColor = ColorProvider(blanco)
                )
            )
        }
    }
}

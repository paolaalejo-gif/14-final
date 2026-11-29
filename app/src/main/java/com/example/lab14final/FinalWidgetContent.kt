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
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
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
        val proxima = MedicamentoRepository.proximaDosis(medicamentos)

        provideContent {
            GlanceTheme {
                ContenidoWidget(proxima)
            }
        }
    }
}

@Composable
private fun ContenidoWidget(proxima: ProximaDosis?) {
    val azulOscuro = Color(0xFF0B1B33)
    val celeste = Color(0xFF00B8F4)
    val blanco = Color.White
    val gris = Color(0xFFBFD7EA)
    val verde = Color(0xFF34D399)

    Column(
        modifier = GlanceModifier
            .height(100.dp)
            .background(ColorProvider(azulOscuro))
            .cornerRadius(14.dp)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (proxima == null) {
            Text(
                text = "Todas las tomas completadas",
                style = TextStyle(
                    color = ColorProvider(verde),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Sin dosis pendientes hoy",
                style = TextStyle(
                    color = ColorProvider(gris),
                    fontSize = 11.sp
                )
            )
        } else {
            Text(
                text = "Próxima dosis ${if (proxima.manana) "mañana " else ""}${proxima.hora}",
                style = TextStyle(
                    color = ColorProvider(celeste),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "${proxima.medicamento} · ${proxima.dosis}",
                style = TextStyle(
                    color = ColorProvider(blanco),
                    fontSize = 11.sp
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        Row(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                text = "Agregar",
                onClick = actionStartActivity<AgregarMedicamentoActivity>(),
                style = TextStyle(
                    color = ColorProvider(blanco),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = ColorProvider(celeste),
                    contentColor = ColorProvider(blanco)
                )
            )

            Spacer(modifier = GlanceModifier.width(20.dp))

            Button(
                text = "Detalle",
                onClick = actionStartActivity<DetalleActivity>(),
                style = TextStyle(
                    color = ColorProvider(blanco),
                    fontSize = 11.sp,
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

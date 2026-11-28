package com.example.lab14final

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

class FinalWidgetContent : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val acciones = ActionsRepository.getActions(context)

        provideContent {
            GlanceTheme {
                ContenidoWidget(acciones)
            }
        }
    }
}

@Composable
private fun ContenidoWidget(acciones: List<String>) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF0F172A)))
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Actividad reciente",
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = "Panel rápido de tu aplicación",
            style = TextStyle(
                color = ColorProvider(Color(0xFF94A3B8)),
                fontSize = 12.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(12.dp))

        if (acciones.isEmpty()) {
            Text(
                text = "Todavía no hay acciones.\nToca Registrar para crear la primera.",
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 13.sp
                )
            )
        } else {
            acciones.forEach { accion ->
                Text(
                    text = "• $accion",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 13.sp
                    )
                )
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        Row(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                text = "Registrar",
                onClick = actionRunCallback<RegisterActionCallback>()
            )

            Spacer(modifier = GlanceModifier.width(12.dp))

            Button(
                text = "Detalle",
                onClick = actionStartActivity<DetalleActivity>()
            )
        }
    }
}

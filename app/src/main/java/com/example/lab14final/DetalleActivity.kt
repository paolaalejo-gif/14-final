package com.example.lab14final

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetalleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F172A)
                ) {
                    PantallaDetalle()
                }
            }
        }
    }
}

@Composable
fun PantallaDetalle() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var acciones by remember { mutableStateOf<List<String>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var actualizacion by remember { mutableStateOf(0) }

    LaunchedEffect(actualizacion) {
        acciones = ActionsRepository.getActions(context)
        cargando = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Actividad reciente",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Últimas acciones guardadas",
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        when {
            cargando -> CircularProgressIndicator(color = Color(0xFF3B82F6))

            acciones.isEmpty() -> Text(
                text = "Aún no hay acciones registradas.\nToca «Registrar nueva» para crear la primera.",
                color = Color.White,
                textAlign = TextAlign.Center
            )

            else -> acciones.forEachIndexed { indice, accion ->
                Text(
                    text = "${indice + 1}. $accion",
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                scope.launch {
                    val hora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    ActionsRepository.addAction(context, "$hora · Registro desde la app")
                    FinalWidgetContent().updateAll(context)
                    actualizacion++
                }
            }
        ) {
            Text(text = "Registrar nueva")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = { (context as? Activity)?.finish() }) {
            Text(text = "Volver")
        }
    }
}

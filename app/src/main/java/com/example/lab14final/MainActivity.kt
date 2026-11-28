package com.example.lab14final

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B1B33)
                ) {
                    PantallaInicial(
                        onVerConsumo = {
                            startActivity(Intent(this@MainActivity, DetalleActivity::class.java))
                        },
                        onAgregar = {
                            startActivity(Intent(this@MainActivity, AgregarMedicamentoActivity::class.java))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaInicial(onVerConsumo: () -> Unit, onAgregar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DispenSalud",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Pastillero inteligente",
            color = Color(0xFF00B8F4),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Agrega medicamentos desde el widget o revisa el consumo diario registrado por los sensores del pastillero.",
            color = Color(0xFFBFD7EA),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(onClick = onVerConsumo) {
            Text(text = "Ver consumo")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onAgregar) {
            Text(text = "Agregar medicamento")
        }
    }
}

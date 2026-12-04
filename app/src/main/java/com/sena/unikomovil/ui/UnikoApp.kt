package com.sena.unikomovil.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Pestañas del mapa de navegación (después de iniciar sesión). */
enum class Pestana { CLIENTES, PEDIDOS }

/**
 * Raíz de la aplicación y mapa de navegación:
 * Login -> (Clientes | Pedidos) -> Cerrar sesión -> Login.
 */
@Composable
fun UnikoApp() {
    val estado = remember { EstadoApp() }
    var pestana by remember { mutableStateOf(Pestana.CLIENTES) }

    Column(Modifier.fillMaxSize()) {
        if (estado.cargando) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        estado.mensaje?.let {
            Text(it, color = RojoError, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }
        estado.info?.let {
            Text(it, color = VerdeOk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }

        if (estado.usuario == null) {
            Box(Modifier.weight(1f)) { LoginScreen(estado) }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Usuario: ${estado.usuario}", modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { estado.cerrarSesion() }) { Text("Cerrar sesión") }
            }
            Row(Modifier.fillMaxWidth().padding(16.dp)) {
                if (pestana == Pestana.CLIENTES) {
                    Button(onClick = { pestana = Pestana.CLIENTES }) { Text("Clientes") }
                } else {
                    OutlinedButton(onClick = { pestana = Pestana.CLIENTES }) { Text("Clientes") }
                }
                Box(Modifier.padding(4.dp))
                if (pestana == Pestana.PEDIDOS) {
                    Button(onClick = { pestana = Pestana.PEDIDOS }) { Text("Pedidos") }
                } else {
                    OutlinedButton(onClick = { pestana = Pestana.PEDIDOS }) { Text("Pedidos") }
                }
            }
            Box(Modifier.weight(1f)) {
                when (pestana) {
                    Pestana.CLIENTES -> ClientesScreen(estado)
                    Pestana.PEDIDOS -> PedidosScreen(estado)
                }
            }
        }
    }
}

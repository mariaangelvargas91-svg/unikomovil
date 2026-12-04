package com.sena.unikomovil.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sena.unikomovil.data.ESTADOS
import com.sena.unikomovil.data.Pedido
import com.sena.unikomovil.util.formatearNumero
import com.sena.unikomovil.util.formatearPesos

private fun etiquetaEstado(estado: String): String = when (estado) {
    "PENDIENTE" -> "Pendiente"
    "EN_PROCESO" -> "En proceso"
    "ENTREGADO" -> "Entregado"
    else -> estado
}

/** Módulo de pedidos: consultar, registrar, cambiar el estado y eliminar. */
@Composable
fun PedidosScreen(estado: EstadoApp) {
    var editando by remember { mutableStateOf<Pedido?>(null) }
    var mostrarForm by remember { mutableStateOf(false) }
    var porEliminar by remember { mutableStateOf<Pedido?>(null) }

    if (mostrarForm) {
        PedidoForm(
            inicial = editando,
            estado = estado,
            alTerminar = {
                mostrarForm = false
                editando = null
            }
        )
    } else {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Pedidos (${estado.pedidos.size})",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Rosa,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    editando = null
                    mostrarForm = true
                }) { Text("Nuevo pedido") }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(estado.pedidos, key = { it.id }) { pedido ->
                    val nombre = estado.clientes.firstOrNull { it.id == pedido.idCliente }
                        ?.nombreCompleto ?: pedido.nombreCliente.ifBlank { "Cliente" }
                    PedidoTarjeta(
                        pedido = pedido,
                        nombreCliente = nombre,
                        alCambiarEstado = { estado.cambiarEstado(pedido, it) },
                        alEditar = {
                            editando = pedido
                            mostrarForm = true
                        },
                        alEliminar = { porEliminar = pedido }
                    )
                }
            }
        }
    }

    porEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar pedido") },
            text = { Text("¿Desea eliminar el pedido \"${pedido.descripcion}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    estado.eliminarPedido(pedido.id)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

/** Componente reutilizable: tarjeta con los datos de un pedido. */
@Composable
fun PedidoTarjeta(
    pedido: Pedido,
    nombreCliente: String,
    alCambiarEstado: (String) -> Unit,
    alEditar: () -> Unit,
    alEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(pedido.descripcion, fontWeight = FontWeight.Bold)
            Text("Cliente: $nombreCliente")
            Text("Precio: ${formatearPesos(pedido.precio)}")
            Text("Pedido: ${pedido.fechaPedido}   Entrega: ${pedido.fechaEntrega.ifBlank { "sin fecha" }}")
            Text("Estado: ${etiquetaEstado(pedido.estado)}", color = Rosa, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ESTADOS.forEach { e ->
                    OutlinedButton(
                        onClick = { alCambiarEstado(e) },
                        enabled = pedido.estado != e,
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text(etiquetaEstado(e), fontSize = 12.sp) }
                }
            }
            Row(Modifier.padding(top = 4.dp)) {
                OutlinedButton(onClick = alEditar) { Text("Editar") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = alEliminar) { Text("Eliminar") }
            }
        }
    }
}

/** Formulario de pedido (sirve para registrar y para actualizar). */
@Composable
fun PedidoForm(inicial: Pedido?, estado: EstadoApp, alTerminar: () -> Unit) {
    var idCliente by remember { mutableStateOf(inicial?.idCliente ?: "") }
    var descripcion by remember { mutableStateOf(inicial?.descripcion ?: "") }
    var precio by remember { mutableStateOf(inicial?.let { formatearNumero(it.precio) } ?: "") }
    var fechaEntrega by remember { mutableStateOf(inicial?.fechaEntrega ?: "") }
    var estadoPedido by remember { mutableStateOf(inicial?.estado ?: "PENDIENTE") }
    var menuAbierto by remember { mutableStateOf(false) }
    val clienteElegido = estado.clientes.firstOrNull { it.id == idCliente }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text(
            if (inicial == null) "Nuevo pedido" else "Editar pedido",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Rosa
        )
        Spacer(Modifier.height(8.dp))
        Text("Cliente *")
        Box {
            OutlinedButton(onClick = { menuAbierto = true }) {
                Text(clienteElegido?.nombreCompleto ?: "Seleccionar cliente")
            }
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                estado.clientes.forEach { cliente ->
                    DropdownMenuItem(
                        text = { Text(cliente.nombreCompleto) },
                        onClick = {
                            idCliente = cliente.id
                            menuAbierto = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = descripcion, onValueChange = { descripcion = it },
            label = { Text("Descripción *") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = precio, onValueChange = { precio = it },
            label = { Text("Precio *") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = fechaEntrega, onValueChange = { fechaEntrega = it },
            label = { Text("Fecha de entrega (AAAA-MM-DD)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text("Estado", fontWeight = FontWeight.Bold)
        ESTADOS.forEach { e ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = estadoPedido == e, onClick = { estadoPedido = e })
                Text(etiquetaEstado(e))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row {
            Button(
                enabled = !estado.cargando,
                onClick = {
                    estado.guardarPedido(
                        inicial, idCliente, descripcion, precio, fechaEntrega, estadoPedido, alTerminar
                    )
                }
            ) { Text("Guardar") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = alTerminar) { Text("Cancelar") }
        }
    }
}

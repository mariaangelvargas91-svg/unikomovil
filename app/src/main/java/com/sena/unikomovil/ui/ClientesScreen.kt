package com.sena.unikomovil.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sena.unikomovil.data.Cliente
import com.sena.unikomovil.data.MEDIDAS

/** Módulo de clientes: consultar, buscar, registrar, actualizar y eliminar. */
@Composable
fun ClientesScreen(estado: EstadoApp) {
    var editando by remember { mutableStateOf<Cliente?>(null) }
    var mostrarForm by remember { mutableStateOf(false) }
    var buscar by remember { mutableStateOf("") }
    var porEliminar by remember { mutableStateOf<Cliente?>(null) }

    if (mostrarForm) {
        ClienteForm(
            inicial = editando,
            estado = estado,
            alTerminar = {
                mostrarForm = false
                editando = null
            }
        )
    } else {
        val filtrados = estado.clientes.filter {
            it.nombreCompleto.contains(buscar.trim(), ignoreCase = true)
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Clientes (${estado.clientes.size})",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Rosa,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    editando = null
                    mostrarForm = true
                }) { Text("Nuevo cliente") }
            }
            OutlinedTextField(
                value = buscar,
                onValueChange = { buscar = it },
                label = { Text("Buscar por nombre o apellido") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtrados, key = { it.id }) { cliente ->
                    ClienteTarjeta(
                        cliente = cliente,
                        alEditar = {
                            editando = cliente
                            mostrarForm = true
                        },
                        alEliminar = { porEliminar = cliente }
                    )
                }
            }
        }
    }

    porEliminar?.let { cliente ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar cliente") },
            text = { Text("¿Desea eliminar a ${cliente.nombreCompleto}?") },
            confirmButton = {
                TextButton(onClick = {
                    estado.eliminarCliente(cliente.id)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

/** Componente reutilizable: tarjeta con los datos de un cliente. */
@Composable
fun ClienteTarjeta(cliente: Cliente, alEditar: () -> Unit, alEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(cliente.nombreCompleto, fontWeight = FontWeight.Bold)
            Text("Teléfono: ${cliente.telefono}")
            if (cliente.correo.isNotBlank()) Text("Correo: ${cliente.correo}")
            Row(Modifier.padding(top = 8.dp)) {
                OutlinedButton(onClick = alEditar) { Text("Editar") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = alEliminar) { Text("Eliminar") }
            }
        }
    }
}

/** Formulario de cliente (sirve para registrar y para actualizar). */
@Composable
fun ClienteForm(inicial: Cliente?, estado: EstadoApp, alTerminar: () -> Unit) {
    var nombre by remember { mutableStateOf(inicial?.nombre ?: "") }
    var apellido by remember { mutableStateOf(inicial?.apellido ?: "") }
    var telefono by remember { mutableStateOf(inicial?.telefono ?: "") }
    var correo by remember { mutableStateOf(inicial?.correo ?: "") }
    val medidas = remember {
        mutableStateMapOf<String, String>().apply {
            MEDIDAS.forEach { put(it, inicial?.medidas?.get(it) ?: "") }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text(
            if (inicial == null) "Nuevo cliente" else "Editar cliente",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Rosa
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre *") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = apellido, onValueChange = { apellido = it },
            label = { Text("Apellido *") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = telefono, onValueChange = { telefono = it },
            label = { Text("Teléfono *") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = correo, onValueChange = { correo = it },
            label = { Text("Correo") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text("Medidas (cm)", fontWeight = FontWeight.Bold)
        MEDIDAS.forEach { medida ->
            OutlinedTextField(
                value = medidas[medida] ?: "",
                onValueChange = { medidas[medida] = it },
                label = { Text(medida.replaceFirstChar { it.uppercase() }) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
        Row {
            Button(
                enabled = !estado.cargando,
                onClick = {
                    estado.guardarCliente(
                        Cliente(
                            id = inicial?.id ?: "",
                            nombre = nombre,
                            apellido = apellido,
                            telefono = telefono,
                            correo = correo,
                            medidas = medidas.toMap()
                        ),
                        alTerminar
                    )
                }
            ) { Text("Guardar") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = alTerminar) { Text("Cancelar") }
        }
    }
}

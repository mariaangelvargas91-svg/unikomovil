package com.sena.unikomovil.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sena.unikomovil.data.ApiException
import com.sena.unikomovil.data.Cliente
import com.sena.unikomovil.data.Pedido
import com.sena.unikomovil.data.Repositorio
import com.sena.unikomovil.util.Validaciones
import kotlin.concurrent.thread

/**
 * Estado de la aplicación (sesión, clientes, pedidos y mensajes). Las pantallas
 * solo leen este estado y llaman a sus funciones; la red se usa en un hilo
 * aparte para no bloquear la interfaz.
 */
class EstadoApp {
    var usuario by mutableStateOf<String?>(null)
    var clientes by mutableStateOf<List<Cliente>>(emptyList())
    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
    var cargando by mutableStateOf(false)
    var mensaje by mutableStateOf<String?>(null)
    var info by mutableStateOf<String?>(null)

    /** Ejecuta una tarea de red en segundo plano y captura los errores. */
    private fun ejecutar(tarea: () -> Unit) {
        cargando = true
        mensaje = null
        info = null
        thread {
            try {
                tarea()
            } catch (e: ApiException) {
                mensaje = e.message
            } catch (e: Exception) {
                mensaje = "Ocurrió un error inesperado."
            } finally {
                cargando = false
            }
        }
    }

    private fun cargarTodo() {
        clientes = Repositorio.listarClientes()
        pedidos = Repositorio.listarPedidos()
    }

    // ---------- Sesión ----------
    fun iniciarSesion(usuarioTexto: String, password: String) {
        val error = Validaciones.validarCredenciales(usuarioTexto, password)
        if (error != null) {
            mensaje = error
            return
        }
        ejecutar {
            Repositorio.iniciarSesion(usuarioTexto, password)
            usuario = usuarioTexto.trim().lowercase()
            cargarTodo()
        }
    }

    fun registrarUsuario(usuarioTexto: String, password: String) {
        val error = Validaciones.validarCredenciales(usuarioTexto, password)
        if (error != null) {
            mensaje = error
            return
        }
        ejecutar {
            Repositorio.registrarUsuario(usuarioTexto, password)
            info = "Usuario registrado. Ahora puede iniciar sesión."
        }
    }

    fun cerrarSesion() {
        usuario = null
        clientes = emptyList()
        pedidos = emptyList()
        mensaje = null
        info = null
    }

    // ---------- Clientes ----------
    fun guardarCliente(cliente: Cliente, alGuardar: () -> Unit) {
        val error = Validaciones.validarCliente(
            cliente.nombre, cliente.apellido, cliente.telefono, cliente.correo, cliente.medidas
        )
        if (error != null) {
            mensaje = error
            return
        }
        ejecutar {
            Repositorio.guardarCliente(cliente)
            clientes = Repositorio.listarClientes()
            info = "Cliente guardado correctamente."
            alGuardar()
        }
    }

    fun eliminarCliente(id: String) {
        ejecutar {
            Repositorio.eliminarCliente(id)
            clientes = Repositorio.listarClientes()
            info = "Cliente eliminado correctamente."
        }
    }

    // ---------- Pedidos ----------
    fun guardarPedido(
        existente: Pedido?,
        idCliente: String,
        descripcion: String,
        precio: String,
        fechaEntrega: String,
        estadoPedido: String,
        alGuardar: () -> Unit
    ) {
        val error = Validaciones.validarPedido(idCliente, descripcion, precio, fechaEntrega)
        if (error != null) {
            mensaje = error
            return
        }
        val pedido = Pedido(
            id = existente?.id ?: "",
            idCliente = idCliente,
            descripcion = descripcion.trim(),
            fechaPedido = existente?.fechaPedido ?: "",
            fechaEntrega = fechaEntrega.trim(),
            estado = estadoPedido,
            precio = precio.trim().toDouble()
        )
        ejecutar {
            Repositorio.guardarPedido(pedido)
            pedidos = Repositorio.listarPedidos()
            info = "Pedido guardado correctamente."
            alGuardar()
        }
    }

    fun cambiarEstado(pedido: Pedido, nuevoEstado: String) {
        ejecutar {
            Repositorio.guardarPedido(pedido.copy(estado = nuevoEstado))
            pedidos = Repositorio.listarPedidos()
            info = "Estado actualizado."
        }
    }

    fun eliminarPedido(id: String) {
        ejecutar {
            Repositorio.eliminarPedido(id)
            pedidos = Repositorio.listarPedidos()
            info = "Pedido eliminado correctamente."
        }
    }
}

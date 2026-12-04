package com.sena.unikomovil.data

import com.sena.unikomovil.util.formatearNumero
import org.json.JSONObject

/**
 * Repositorio: único punto de acceso a los datos. Las pantallas no conocen
 * la API; solo piden clientes, pedidos o sesión a este objeto.
 */
object Repositorio {

    // ---------- Autenticación ----------
    fun iniciarSesion(usuario: String, password: String) {
        val cuerpo = JSONObject().put("usuario", usuario.trim()).put("password", password)
        ApiClient.pedir("/api/auth/login", "POST", cuerpo)
    }

    fun registrarUsuario(usuario: String, password: String) {
        val cuerpo = JSONObject().put("usuario", usuario.trim()).put("password", password)
        ApiClient.pedir("/api/auth/registro", "POST", cuerpo)
    }

    // ---------- Clientes ----------
    fun listarClientes(): List<Cliente> {
        val lista = ApiClient.pedir("/api/clientes").getJSONArray("clientes")
        return (0 until lista.length()).map { clienteDesdeJson(lista.getJSONObject(it)) }
    }

    fun guardarCliente(cliente: Cliente) {
        if (cliente.id.isBlank()) {
            ApiClient.pedir("/api/clientes", "POST", clienteAJson(cliente))
        } else {
            ApiClient.pedir("/api/clientes/${cliente.id}", "PUT", clienteAJson(cliente))
        }
    }

    fun eliminarCliente(id: String) {
        ApiClient.pedir("/api/clientes/$id", "DELETE")
    }

    // ---------- Pedidos ----------
    fun listarPedidos(): List<Pedido> {
        val lista = ApiClient.pedir("/api/pedidos").getJSONArray("pedidos")
        return (0 until lista.length()).map { pedidoDesdeJson(lista.getJSONObject(it)) }
    }

    fun guardarPedido(pedido: Pedido) {
        if (pedido.id.isBlank()) {
            ApiClient.pedir("/api/pedidos", "POST", pedidoAJson(pedido))
        } else {
            ApiClient.pedir("/api/pedidos/${pedido.id}", "PUT", pedidoAJson(pedido))
        }
    }

    fun eliminarPedido(id: String) {
        ApiClient.pedir("/api/pedidos/$id", "DELETE")
    }

    // ---------- Conversión JSON <-> modelos ----------
    private fun clienteDesdeJson(j: JSONObject): Cliente {
        val medidas = j.optJSONObject("medidas")
        val mapa = MEDIDAS.associateWith { m ->
            if (medidas != null && medidas.has(m) && !medidas.isNull(m)) {
                formatearNumero(medidas.getDouble(m))
            } else {
                ""
            }
        }
        return Cliente(
            id = j.getString("_id"),
            nombre = j.optString("nombre"),
            apellido = j.optString("apellido"),
            telefono = j.optString("telefono"),
            correo = j.optString("correo"),
            medidas = mapa
        )
    }

    private fun clienteAJson(c: Cliente): JSONObject {
        val medidas = JSONObject()
        MEDIDAS.forEach { m ->
            val valor = c.medidas[m].orEmpty().trim()
            if (valor.isNotEmpty()) medidas.put(m, valor.toDouble())
        }
        return JSONObject()
            .put("nombre", c.nombre.trim())
            .put("apellido", c.apellido.trim())
            .put("telefono", c.telefono.trim())
            .put("correo", c.correo.trim())
            .put("medidas", medidas)
    }

    private fun pedidoDesdeJson(j: JSONObject): Pedido {
        // La API devuelve el cliente "poblado" (objeto) o solo su id (texto).
        val cliente = j.opt("cliente")
        val idCliente = if (cliente is JSONObject) cliente.optString("_id") else (cliente?.toString() ?: "")
        val nombreCliente = if (cliente is JSONObject) {
            "${cliente.optString("nombre")} ${cliente.optString("apellido")}".trim()
        } else {
            ""
        }
        return Pedido(
            id = j.getString("_id"),
            idCliente = idCliente,
            nombreCliente = nombreCliente,
            descripcion = j.optString("descripcion"),
            fechaPedido = j.optString("fechaPedido").take(10),
            fechaEntrega = if (j.isNull("fechaEntrega")) "" else j.optString("fechaEntrega").take(10),
            estado = j.optString("estado", "PENDIENTE"),
            precio = j.optDouble("precio", 0.0)
        )
    }

    private fun pedidoAJson(p: Pedido): JSONObject {
        val json = JSONObject()
            .put("cliente", p.idCliente)
            .put("descripcion", p.descripcion.trim())
            .put("estado", p.estado)
            .put("precio", p.precio)
        if (p.fechaPedido.isNotBlank()) json.put("fechaPedido", p.fechaPedido)
        json.put("fechaEntrega", if (p.fechaEntrega.isBlank()) JSONObject.NULL else p.fechaEntrega)
        return json
    }
}

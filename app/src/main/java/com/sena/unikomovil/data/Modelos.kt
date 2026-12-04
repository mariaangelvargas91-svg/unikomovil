package com.sena.unikomovil.data

/** Medidas que se guardan de cada cliente (en centímetros). */
val MEDIDAS = listOf("busto", "cintura", "cadera", "espalda", "hombro", "largo")

/** Estados posibles de un pedido (los mismos que define la API). */
val ESTADOS = listOf("PENDIENTE", "EN_PROCESO", "ENTREGADO")

/** Cliente del taller con sus datos de contacto y medidas. */
data class Cliente(
    val id: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val telefono: String = "",
    val correo: String = "",
    val medidas: Map<String, String> = emptyMap()
) {
    val nombreCompleto: String
        get() = "$nombre $apellido".trim()
}

/** Pedido de una blusa a medida asociado a un cliente. */
data class Pedido(
    val id: String = "",
    val idCliente: String = "",
    val nombreCliente: String = "",
    val descripcion: String = "",
    val fechaPedido: String = "",
    val fechaEntrega: String = "",
    val estado: String = "PENDIENTE",
    val precio: Double = 0.0
)

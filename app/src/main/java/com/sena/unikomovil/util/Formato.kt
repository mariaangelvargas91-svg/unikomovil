package com.sena.unikomovil.util

/** Muestra un número sin decimales cuando es entero (170.0 -> "170"). */
fun formatearNumero(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString()

/** Da formato de pesos con puntos de miles (1200000 -> "$ 1.200.000"). */
fun formatearPesos(valor: Double): String {
    val miles = valor.toLong().toString().reversed().chunked(3).joinToString(".").reversed()
    return "$ $miles"
}

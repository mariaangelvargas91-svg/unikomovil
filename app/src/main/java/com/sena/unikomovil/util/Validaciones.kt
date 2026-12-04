package com.sena.unikomovil.util

/**
 * Reglas de validación de la aplicación móvil. Son las mismas que usa la API
 * y el sistema web de Uniko. Cada función devuelve un mensaje de error o
 * null cuando los datos son correctos. No dependen de Android, por eso se
 * prueban con pruebas unitarias locales.
 */
object Validaciones {

    private val REGEX_USUARIO = Regex("^[a-zA-Z0-9_]{3,30}$")
    private val REGEX_TELEFONO = Regex("^\\d{7,15}$")
    private val REGEX_FECHA = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun validarCredenciales(usuario: String, password: String): String? {
        if (!REGEX_USUARIO.matches(usuario.trim())) {
            return "El usuario debe tener entre 3 y 30 caracteres (letras, números o guion bajo)."
        }
        if (password.length < 6 || password.length > 72) {
            return "La contraseña debe tener entre 6 y 72 caracteres."
        }
        return null
    }

    fun validarCliente(
        nombre: String,
        apellido: String,
        telefono: String,
        correo: String,
        medidas: Map<String, String>
    ): String? {
        if (nombre.isBlank()) return "El nombre es obligatorio."
        if (apellido.isBlank()) return "El apellido es obligatorio."
        if (!REGEX_TELEFONO.matches(telefono.trim())) {
            return "El teléfono debe tener entre 7 y 15 dígitos."
        }
        if (correo.isNotBlank() && !correo.contains("@")) return "El correo debe contener @."
        for ((nombreMedida, valor) in medidas) {
            if (valor.isBlank()) continue
            val numero = valor.trim().toDoubleOrNull()
            if (numero == null || numero < 1 || numero > 200) {
                return "La medida $nombreMedida debe estar entre 1 y 200 cm."
            }
        }
        return null
    }

    fun validarPedido(
        idCliente: String,
        descripcion: String,
        precio: String,
        fechaEntrega: String
    ): String? {
        if (idCliente.isBlank()) return "Debe seleccionar un cliente."
        if (descripcion.isBlank()) return "La descripción es obligatoria."
        if (descripcion.trim().length > 255) return "La descripción no puede superar 255 caracteres."
        val valor = precio.trim().toDoubleOrNull()
        if (valor == null || valor < 0) return "El precio debe ser un número mayor o igual a 0."
        if (fechaEntrega.isNotBlank() && !esFecha(fechaEntrega.trim())) {
            return "La fecha de entrega debe tener el formato AAAA-MM-DD."
        }
        return null
    }

    /** Indica si el texto es una fecha real con formato AAAA-MM-DD. */
    fun esFecha(texto: String): Boolean {
        if (!REGEX_FECHA.matches(texto)) return false
        val anio = texto.substring(0, 4).toInt()
        val mes = texto.substring(5, 7).toInt()
        val dia = texto.substring(8, 10).toInt()
        if (mes !in 1..12 || dia < 1) return false
        val bisiesto = (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0
        val diasDelMes = when (mes) {
            2 -> if (bisiesto) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
        return dia <= diasDelMes
    }
}

package com.sena.unikomovil

import com.sena.unikomovil.util.Validaciones
import com.sena.unikomovil.util.formatearNumero
import com.sena.unikomovil.util.formatearPesos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas unitarias de los módulos de validación y formato (no necesitan emulador). */
class ValidacionesTest {

    // ---------- Módulo de autenticación ----------
    @Test
    fun credencialesCorrectas_noDevuelvenError() {
        assertNull(Validaciones.validarCredenciales("maria", "secreto1"))
    }

    @Test
    fun usuarioMuyCorto_devuelveError() {
        assertNotNull(Validaciones.validarCredenciales("ab", "secreto1"))
    }

    @Test
    fun usuarioConCaracteresInvalidos_devuelveError() {
        assertNotNull(Validaciones.validarCredenciales("maria perez", "secreto1"))
    }

    @Test
    fun contrasenaCorta_devuelveError() {
        assertEquals(
            "La contraseña debe tener entre 6 y 72 caracteres.",
            Validaciones.validarCredenciales("maria", "123")
        )
    }

    // ---------- Módulo de clientes ----------
    @Test
    fun clienteValido_noDevuelveError() {
        val medidas = mapOf("busto" to "90", "cintura" to "")
        assertNull(Validaciones.validarCliente("Lina", "Mayerli", "3132006438", "lina@gmail.com", medidas))
    }

    @Test
    fun clienteSinNombre_devuelveError() {
        assertEquals(
            "El nombre es obligatorio.",
            Validaciones.validarCliente(" ", "Mayerli", "3132006438", "", emptyMap())
        )
    }

    @Test
    fun telefonoConLetras_devuelveError() {
        assertNotNull(Validaciones.validarCliente("Lina", "Mayerli", "313abc", "", emptyMap()))
    }

    @Test
    fun correoSinArroba_devuelveError() {
        assertEquals(
            "El correo debe contener @.",
            Validaciones.validarCliente("Lina", "Mayerli", "3132006438", "linagmail.com", emptyMap())
        )
    }

    @Test
    fun medidaFueraDeRango_devuelveError() {
        val error = Validaciones.validarCliente("Lina", "Mayerli", "3132006438", "", mapOf("busto" to "500"))
        assertEquals("La medida busto debe estar entre 1 y 200 cm.", error)
    }

    // ---------- Módulo de pedidos ----------
    @Test
    fun pedidoValido_noDevuelveError() {
        assertNull(Validaciones.validarPedido("abc123", "Blusa de lino", "85000", "2026-12-20"))
    }

    @Test
    fun pedidoSinCliente_devuelveError() {
        assertEquals(
            "Debe seleccionar un cliente.",
            Validaciones.validarPedido("", "Blusa de lino", "85000", "")
        )
    }

    @Test
    fun precioNegativo_devuelveError() {
        assertNotNull(Validaciones.validarPedido("abc123", "Blusa", "-5", ""))
    }

    @Test
    fun fechaInexistente_devuelveError() {
        assertNotNull(Validaciones.validarPedido("abc123", "Blusa", "1000", "2026-02-30"))
    }

    @Test
    fun esFecha_reconoceAniosBisiestos() {
        assertTrue(Validaciones.esFecha("2028-02-29"))
        assertFalse(Validaciones.esFecha("2027-02-29"))
    }

    // ---------- Formato ----------
    @Test
    fun formatearNumero_quitaDecimalesInnecesarios() {
        assertEquals("170", formatearNumero(170.0))
        assertEquals("85.5", formatearNumero(85.5))
    }

    @Test
    fun formatearPesos_agregaPuntosDeMiles() {
        assertEquals("$ 1.200.000", formatearPesos(1200000.0))
        assertEquals("$ 850", formatearPesos(850.0))
    }
}

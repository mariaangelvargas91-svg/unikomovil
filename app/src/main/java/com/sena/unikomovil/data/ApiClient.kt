package com.sena.unikomovil.data

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/** Error con el mensaje que devuelve la API y su código HTTP (0 = sin conexión). */
class ApiException(mensaje: String, val estado: Int) : Exception(mensaje)

/**
 * Capa de comunicación: envía peticiones HTTP a la API REST de Uniko
 * (desplegada en Render) y devuelve la respuesta como JSON.
 */
object ApiClient {

    // Dirección de la API. Para probar con el servidor local desde el emulador
    // se usa "http://10.0.2.2:3000".
    const val BASE_URL = "https://uniko-integrado.onrender.com"

    // Render (plan gratis) puede tardar hasta ~50 s en despertar.
    private const val TIEMPO_MAXIMO_MS = 60_000

    fun pedir(ruta: String, metodo: String = "GET", cuerpo: JSONObject? = null): JSONObject {
        val conexion = URL(BASE_URL + ruta).openConnection() as HttpURLConnection
        try {
            conexion.requestMethod = metodo
            conexion.connectTimeout = TIEMPO_MAXIMO_MS
            conexion.readTimeout = TIEMPO_MAXIMO_MS
            conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conexion.setRequestProperty("Accept", "application/json")
            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.outputStream.use { it.write(cuerpo.toString().toByteArray(Charsets.UTF_8)) }
            }
            val codigo = conexion.responseCode
            val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val texto = flujo?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val json = try {
                JSONObject(texto)
            } catch (e: Exception) {
                JSONObject()
            }
            if (codigo !in 200..299) {
                throw ApiException(json.optString("mensaje", "Ocurrió un error inesperado."), codigo)
            }
            return json
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            throw ApiException("No se pudo conectar con el servidor. Intente de nuevo en unos segundos.", 0)
        } finally {
            conexion.disconnect()
        }
    }
}

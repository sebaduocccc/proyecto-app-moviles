package com.mastermartini.data.remote

import android.content.ContentResolver
import android.net.Uri
import okhttp3.MediaType
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.IOException

class ArchivoRequestBody(
    private val resolver: ContentResolver,
    private val uri: Uri,
    private val tipo: MediaType?,
    private val tamano: Long,
    private val onProgreso: (Float) -> Unit,
) : RequestBody() {

    override fun contentType(): MediaType? = tipo

    override fun contentLength(): Long = tamano

    override fun writeTo(sink: BufferedSink) {
        val entrada = resolver.openInputStream(uri) ?: throw IOException("No se pudo abrir el archivo")
        entrada.use { input ->
            val buffer = ByteArray(64 * 1024)
            var enviados = 0L
            var ultimoPorcentaje = -1
            while (true) {
                val leidos = input.read(buffer)
                if (leidos == -1) break
                sink.write(buffer, 0, leidos)
                enviados += leidos
                if (tamano > 0) {
                    val porcentaje = (enviados * 100 / tamano).toInt()
                    if (porcentaje != ultimoPorcentaje) {
                        ultimoPorcentaje = porcentaje
                        onProgreso(porcentaje / 100f)
                    }
                }
            }
        }
    }
}

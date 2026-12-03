package com.mastermartini.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.ArchivoRequestBody
import com.mastermartini.data.remote.SIN_CONEXION
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

class RemoteArchivoRepository(
    private val context: Context,
    private val bucketUrl: String,
) : ArchivoRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun tamano(uri: String): Long? = withContext(Dispatchers.IO) {
        context.contentResolver
            .query(Uri.parse(uri), arrayOf(OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
            }
    }

    override suspend fun subir(uri: String, carpeta: String, onProgreso: (Float) -> Unit): String {
        val origen = Uri.parse(uri)
        val tipo = context.contentResolver.getType(origen)
        val extension = tipo?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            ?: origen.lastPathSegment?.substringAfterLast('.', "")?.ifEmpty { null }
            ?: "bin"
        val url = "$bucketUrl$carpeta/${UUID.randomUUID()}.$extension"

        val cuerpo = ArchivoRequestBody(
            resolver = context.contentResolver,
            uri = origen,
            tipo = tipo?.toMediaTypeOrNull(),
            tamano = tamano(uri) ?: -1,
            onProgreso = onProgreso,
        )
        val request = Request.Builder().url(url).put(cuerpo).build()

        try {
            runInterruptible(Dispatchers.IO) {
                client.newCall(request).execute().use { respuesta ->
                    if (!respuesta.isSuccessful) {
                        throw ApiException(respuesta.code, "No se pudo subir el archivo (${respuesta.code})")
                    }
                }
            }
        } catch (e: IOException) {
            throw ApiException(SIN_CONEXION, "No se pudo subir el archivo. Revisa tu conexión e inténtalo de nuevo.")
        }
        return url
    }
}

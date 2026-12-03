package com.mastermartini.data.repository

const val CARPETA_IMAGENES = "imagenes"
const val CARPETA_VIDEOS = "videos"

const val TAMANO_MAXIMO_VIDEO = 1024L * 1024 * 1024

interface ArchivoRepository {

    suspend fun tamano(uri: String): Long?

    suspend fun subir(uri: String, carpeta: String, onProgreso: (Float) -> Unit = {}): String
}

fun esArchivoLocal(uri: String): Boolean =
    uri.startsWith("content://") || uri.startsWith("file://")

suspend fun ArchivoRepository.subirSiEsLocal(uri: String?, carpeta: String): String? =
    if (uri != null && esArchivoLocal(uri)) subir(uri, carpeta) else uri

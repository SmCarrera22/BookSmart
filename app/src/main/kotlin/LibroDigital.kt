package org.example.main

class LibroDigital (
    titulo : String,
    autor : String,
    precioBase : Double,
    diasPrestamo: Int,
    val drm : Boolean
) : Libro(titulo, autor, precioBase, diasPrestamo) {

    override fun mostrarinfo(): String {
        val drmTxt = if(drm) "DRM (restricciones de préstamos" else "Sin DRM"
        return "Título: $titulo - Autor: $autor || Digital: $drmTxt | Precio Base: $precioBase | Días de Préstamo: $diasPrestamo"
    }

    override fun costoFinal(): Double = if (drm) precioBase * 0.9 else precioBase

    override fun disponibilidad(): Boolean = drm

}
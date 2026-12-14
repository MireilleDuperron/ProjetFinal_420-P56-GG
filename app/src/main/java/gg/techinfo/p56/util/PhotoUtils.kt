package gg.techinfo.p56.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale

// JPEG réduit (400 px max) pour tenir confortablement dans une ligne Room
fun encodeJpegToBase64(bitmap: Bitmap, qualite: Int = 85, maxCote: Int = 400): String =
    try {
        val ratio = maxCote.toFloat() / maxOf(bitmap.width, bitmap.height)

        val reduit = if (ratio < 1f) {
            bitmap.scale(
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
            )
        } else {
            bitmap
        }

        val sortie = ByteArrayOutputStream()
        reduit.compress(Bitmap.CompressFormat.JPEG, qualite, sortie)
        Base64.encodeToString(sortie.toByteArray(), Base64.NO_WRAP)
    } catch (e: Exception) {
        ""
    }

// Transforme une image encodée en Base64 en un objet Bitmap
fun decodeBase64ToBitmap(base64: String): Bitmap? =
    try {
        val octets = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(octets, 0, octets.size)
    } catch (e: Exception) {
        null
    }

// Charge une image de la galerie en la sous-échantillonnant
fun chargerBitmap(context: Context, uri: Uri, maxCote: Int = 800): Bitmap? =
    try {
        val bornes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bornes) }

        var echantillon = 1

        while (maxOf(bornes.outWidth, bornes.outHeight) / echantillon > maxCote * 2) {
            echantillon *= 2
        }
        
        val options = BitmapFactory.Options().apply { inSampleSize = echantillon }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    } catch (e: Exception) {
        null
    }
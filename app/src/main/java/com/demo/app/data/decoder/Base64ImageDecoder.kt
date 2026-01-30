package com.demo.app.data.decoder

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Detected image type from Base64 payload (magic bytes / content).
 */
enum class ImageType {
    PNG,
    JPG,
    JPEG,
    SVG,
    UNKNOWN
}

/**
 * Decodes Base64 image strings into [Bitmap] or [Drawable], with type detection
 * and conversion to Compose [ImageBitmap]. Supports PNG, JPG, JPEG, and SVG.
 */
object Base64ImageDecoder {

    // PNG magic bytes: 89 50 4E 47 0D 0A 1A 0A
    private val PNG_HEADER = byteArrayOf(
        0x89.toByte(), 0x50, 0x4E.toByte(), 0x47,
        0x0D, 0x0A, 0x1A.toByte(), 0x0A
    )
    // JPEG magic bytes: FF D8 FF
    private val JPEG_HEADER = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())
    /** Max width/height for decoded bitmap to avoid OOM on large images. */
    private const val MAX_DECODE_DIMENSION = 2048

    /**
     * Detects image type from the raw Base64 payload (without data URL prefix).
     * Uses magic bytes for raster formats and XML/svg markers for SVG.
     */
    fun detectBase64Type(base64: String): ImageType {
        val clean = cleanBase64Input(base64)
        if (clean.isEmpty()) return ImageType.UNKNOWN
        val bytes = try {
            Base64.decode(clean, Base64.NO_WRAP)
        } catch (e: Exception) {
            return ImageType.UNKNOWN
        }
        if (bytes.isEmpty()) return ImageType.UNKNOWN

        return when {
            isPng(bytes) -> ImageType.PNG
            isJpeg(bytes) -> {
                // JPG and JPEG share the same magic bytes; treat both as raster
                ImageType.JPEG
            }
            isSvg(bytes) -> ImageType.SVG
            else -> ImageType.UNKNOWN
        }
    }

    private fun isPng(bytes: ByteArray): Boolean {
        if (bytes.size < 8) return false
        return (0 until 8).all { i -> bytes[i] == PNG_HEADER[i] }
    }

    private fun isJpeg(bytes: ByteArray): Boolean {
        if (bytes.size < 3) return false
        return (0 until 3).all { i -> bytes[i] == JPEG_HEADER[i] }
    }

    private fun isSvg(bytes: ByteArray): Boolean {
        val s = String(bytes, Charsets.UTF_8).trimStart()
        return s.startsWith("<svg", ignoreCase = true) || s.startsWith("<?xml", ignoreCase = true)
    }

    /**
     * Decodes a Base64 string into a raster [Bitmap] (PNG, JPG, JPEG).
     * Large images are scaled down to avoid OutOfMemoryError.
     * @throws IllegalArgumentException if decoding fails or result is null
     */
    fun decodeRaster(base64: String): Bitmap {
        val bytes = decodeBase64ToBytes(base64)
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        val width = options.outWidth
        val height = options.outHeight
        if (width <= 0 || height <= 0) {
            throw IllegalArgumentException("Invalid image dimensions (possibly corrupt or not a raster image)")
        }
        options.inJustDecodeBounds = false
        options.inSampleSize = computeInSampleSize(width, height)
        options.inPreferredConfig = Bitmap.Config.ARGB_8888
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            ?: throw IllegalArgumentException("Failed to decode image (possibly too large or corrupt)")
        return bitmap
    }

    private fun computeInSampleSize(width: Int, height: Int): Int {
        var inSampleSize = 1
        if (width > MAX_DECODE_DIMENSION || height > MAX_DECODE_DIMENSION) {
            val halfWidth = width / 2
            val halfHeight = height / 2
            while ((halfWidth / inSampleSize) >= MAX_DECODE_DIMENSION ||
                (halfHeight / inSampleSize) >= MAX_DECODE_DIMENSION) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    /**
     * Decodes a Base64 SVG string using the custom renderer (no external libraries)
     * and returns a [Bitmap].
     * @throws Exception if SVG parsing or rendering fails
     */
    fun decodeSvg(base64: String): Bitmap {
        val bytes = decodeBase64ToBytes(base64)
        val svgString = String(bytes, Charsets.UTF_8)
        return CustomSvgRenderer.renderToBitmap(svgString)
    }

    /**
     * Converts a [Drawable] (e.g. [PictureDrawable]) into a [Bitmap] by drawing
     * into a new bitmap of the drawable's intrinsic size.
     */
    fun drawableToBitmap(drawable: Drawable): Bitmap {
        val w = drawable.intrinsicWidth.coerceAtLeast(1)
        val h = drawable.intrinsicHeight.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    /**
     * Converts Android [Bitmap] to Compose [ImageBitmap].
     */
    fun bitmapToImageBitmap(bitmap: Bitmap): ImageBitmap = bitmap.asImageBitmap()

    /**
     * Full pipeline: detect type, decode to Bitmap or Drawable, then to ImageBitmap.
     * Raster: Base64 → Bitmap → ImageBitmap.
     * SVG: Base64 → PictureDrawable → Bitmap → ImageBitmap.
     */
    fun decodeToImageBitmap(base64: String): ImageBitmap {
        val type = detectBase64Type(base64)
        val bitmap = when (type) {
            ImageType.PNG, ImageType.JPG, ImageType.JPEG -> decodeRaster(base64)
            ImageType.SVG -> decodeSvg(base64)
            ImageType.UNKNOWN -> throw IllegalArgumentException("Unknown or unsupported image type")
        }
        return bitmapToImageBitmap(bitmap)
    }

    private fun cleanBase64Input(base64: String): String {
        var clean = base64.trim().replace("\\s".toRegex(), "")
        val base64Prefix = "base64,"
        val idx = clean.lowercase().indexOf(base64Prefix)
        if (idx >= 0) clean = clean.substring(idx + base64Prefix.length)
        return clean
    }

    private fun decodeBase64ToBytes(base64: String): ByteArray {
        val clean = cleanBase64Input(base64)
        if (clean.isEmpty()) throw IllegalArgumentException("Empty Base64 string")
        return try {
            Base64.decode(clean, Base64.NO_WRAP)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid Base64: ${e.message}")
        }
    }
}

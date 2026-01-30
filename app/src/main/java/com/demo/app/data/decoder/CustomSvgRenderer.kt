package com.demo.app.data.decoder

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.util.Locale

/**
 * Custom SVG renderer using only Android SDK APIs (no external libraries).
 * Parses SVG XML with [XmlPullParser] and draws to [Canvas] / [Bitmap].
 *
 * Supported elements: &lt;svg&gt;, &lt;circle&gt;, &lt;rect&gt;, &lt;ellipse&gt;, &lt;path&gt;.
 * Supported path commands: M, L, H, V, C, Q, Z.
 * Supports fill (named colors and #RRGGBB / #RGB).
 */
object CustomSvgRenderer {

    private const val DEFAULT_SIZE = 100

    /**
     * Renders SVG XML string to a [Bitmap]. Uses width/height from root &lt;svg&gt; or viewBox,
     * defaulting to [DEFAULT_SIZE] if missing.
     */
    fun renderToBitmap(svgXml: String): Bitmap {
        val inputStream = ByteArrayInputStream(svgXml.toByteArray(Charsets.UTF_8))
        val parser = Xml.newPullParser().apply {
            setInput(inputStream, "UTF-8")
        }

        var width = DEFAULT_SIZE
        var height = DEFAULT_SIZE
        var viewBox: FloatArray? = null

        // Parse root <svg> attributes
        var eventType = parser.eventType
        while (eventType != XmlPullParser.START_TAG) {
            eventType = parser.next()
        }
        if (parser.name?.lowercase(Locale.ROOT) != "svg") {
            throw IllegalArgumentException("Expected <svg> root element")
        }
        for (i in 0 until parser.attributeCount) {
            when (parser.getAttributeName(i).lowercase(Locale.ROOT)) {
                "width" -> width = parseLength(parser.getAttributeValue(i)) ?: DEFAULT_SIZE
                "height" -> height = parseLength(parser.getAttributeValue(i)) ?: DEFAULT_SIZE
                "viewbox" -> viewBox = parseViewBox(parser.getAttributeValue(i))
            }
        }

        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Optional viewBox scaling: map viewBox rect to (0,0)-(w,h)
        if (viewBox != null && viewBox[2] > 0 && viewBox[3] > 0) {
            canvas.scale(
                w / viewBox[2],
                h / viewBox[3]
            )
            canvas.translate(-viewBox[0], -viewBox[1])
        }

        // Parse and draw child elements
        eventType = parser.next()
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name?.lowercase(Locale.ROOT) ?: continue
                    val attrs = mutableMapOf<String, String>()
                    for (i in 0 until parser.attributeCount) {
                        attrs[parser.getAttributeName(i).lowercase(Locale.ROOT)] =
                            parser.getAttributeValue(i) ?: ""
                    }
                    when (name) {
                        "circle" -> drawCircle(canvas, attrs)
                        "rect" -> drawRect(canvas, attrs)
                        "ellipse" -> drawEllipse(canvas, attrs)
                        "path" -> drawPath(canvas, attrs)
                    }
                }
            }
            eventType = parser.next()
        }

        return bitmap
    }

    private fun parseLength(s: String?): Int? {
        if (s.isNullOrBlank()) return null
        val trimmed = s.trim().removeSuffix("px").trim()
        return trimmed.toFloatOrNull()?.toInt() ?: return null
    }

    private fun parseViewBox(s: String?): FloatArray? {
        if (s.isNullOrBlank()) return null
        val parts = s.trim().split(Regex("\\s+")).mapNotNull { it.toFloatOrNull() }
        if (parts.size != 4) return null
        return floatArrayOf(parts[0], parts[1], parts[2], parts[3])
    }

    private fun parseColor(s: String?): Int {
        if (s.isNullOrBlank()) return Color.BLACK
        val t = s.trim()
        when {
            t.startsWith("#") -> {
                return when (t.length) {
                    4 -> {
                        val r = t.substring(1, 2).toInt(16) * 17
                        val g = t.substring(2, 3).toInt(16) * 17
                        val b = t.substring(3, 4).toInt(16) * 17
                        Color.rgb(r, g, b)
                    }
                    7, 9 -> {
                        val hex = t.substring(1)
                        val color = if (hex.length == 6) 0xFF000000.toInt() or hex.toInt(16)
                        else hex.toLong(16).toInt()
                        color
                    }
                    else -> Color.BLACK
                }
            }
            else -> return when (t.lowercase(Locale.ROOT)) {
                "black" -> Color.BLACK
                "white" -> Color.WHITE
                "red" -> Color.RED
                "green" -> Color.GREEN
                "blue" -> Color.BLUE
                "none" -> Color.TRANSPARENT
                else -> Color.BLACK
            }
        }
    }

    private fun drawCircle(canvas: Canvas, attrs: Map<String, String>) {
        val cx = attrs["cx"]?.toFloatOrNull() ?: 0f
        val cy = attrs["cy"]?.toFloatOrNull() ?: 0f
        val r = attrs["r"]?.toFloatOrNull() ?: return
        val fill = parseColor(attrs["fill"])
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fill
            isAntiAlias = true
        }
        if (Color.alpha(fill) != 0) {
            canvas.drawCircle(cx, cy, r, paint)
        }
    }

    private fun drawRect(canvas: Canvas, attrs: Map<String, String>) {
        val x = attrs["x"]?.toFloatOrNull() ?: 0f
        val y = attrs["y"]?.toFloatOrNull() ?: 0f
        val w = attrs["width"]?.toFloatOrNull() ?: return
        val h = attrs["height"]?.toFloatOrNull() ?: return
        val fill = parseColor(attrs["fill"])
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fill
            isAntiAlias = true
        }
        if (Color.alpha(fill) != 0) {
            canvas.drawRect(x, y, x + w, y + h, paint)
        }
    }

    private fun drawEllipse(canvas: Canvas, attrs: Map<String, String>) {
        val cx = attrs["cx"]?.toFloatOrNull() ?: 0f
        val cy = attrs["cy"]?.toFloatOrNull() ?: 0f
        val rx = attrs["rx"]?.toFloatOrNull() ?: return
        val ry = attrs["ry"]?.toFloatOrNull() ?: return
        val fill = parseColor(attrs["fill"])
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fill
            isAntiAlias = true
        }
        if (Color.alpha(fill) != 0) {
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), paint)
        }
    }

    private fun drawPath(canvas: Canvas, attrs: Map<String, String>) {
        val d = attrs["d"] ?: return
        val path = parsePathD(d) ?: return
        val fill = parseColor(attrs["fill"])
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fill
            isAntiAlias = true
        }
        if (Color.alpha(fill) != 0) {
            canvas.drawPath(path, paint)
        }
    }

    /**
     * Parses SVG path "d" attribute into Android Path.
     * Supports M, L, H, V, C, Q, Z (absolute only for simplicity).
     */
    private fun parsePathD(d: String): Path? {
        val path = Path()
        val tokens = tokenizePathD(d)
        var i = 0
        var lastX = 0f
        var lastY = 0f
        var startX = 0f
        var startY = 0f
        var currentCmd = ' '

        fun nextFloat(): Float? {
            if (i >= tokens.size) return null
            val t = tokens[i]
            if (t.length == 1 && t[0].isLetter()) return null
            val f = t.toFloatOrNull() ?: return null
            i++
            return f
        }

        while (i < tokens.size) {
            val t = tokens[i]
            val cmd = if (t.length == 1 && t[0].isLetter()) {
                i++
                t[0].uppercaseChar()
            } else {
                // Implicit repeat of previous command (L or M)
                currentCmd
            }
            currentCmd = cmd

            when (cmd) {
                'M' -> {
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.moveTo(x, y)
                    lastX = x
                    lastY = y
                    startX = x
                    startY = y
                }
                'L' -> {
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.lineTo(x, y)
                    lastX = x
                    lastY = y
                }
                'H' -> {
                    val x = nextFloat() ?: break
                    path.lineTo(x, lastY)
                    lastX = x
                }
                'V' -> {
                    val y = nextFloat() ?: break
                    path.lineTo(lastX, y)
                    lastY = y
                }
                'C' -> {
                    val x1 = nextFloat() ?: break
                    val y1 = nextFloat() ?: break
                    val x2 = nextFloat() ?: break
                    val y2 = nextFloat() ?: break
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.cubicTo(x1, y1, x2, y2, x, y)
                    lastX = x
                    lastY = y
                }
                'Q' -> {
                    val x1 = nextFloat() ?: break
                    val y1 = nextFloat() ?: break
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.quadTo(x1, y1, x, y)
                    lastX = x
                    lastY = y
                }
                'Z' -> {
                    path.close()
                    lastX = startX
                    lastY = startY
                }
            }
        }
        return path
    }

    private fun tokenizePathD(d: String): List<String> {
        val result = mutableListOf<String>()
        var i = 0
        val sb = StringBuilder()
        while (i < d.length) {
            val c = d[i]
            when {
                c.isLetter() -> {
                    if (sb.isNotEmpty()) {
                        result.add(sb.toString())
                        sb.clear()
                    }
                    result.add(c.toString())
                    i++
                }
                c == '-' || c == '.' || c.isDigit() || c == 'e' || c == 'E' -> {
                    sb.append(c)
                    i++
                }
                c == ' ' || c == ',' || c == '\t' -> {
                    if (sb.isNotEmpty()) {
                        result.add(sb.toString())
                        sb.clear()
                    }
                    i++
                }
                else -> i++
            }
        }
        if (sb.isNotEmpty()) result.add(sb.toString())
        return result
    }
}

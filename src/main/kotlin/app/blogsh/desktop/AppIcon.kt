package app.blogsh.desktop

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Paint
import org.jetbrains.skia.RRect
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The app's icon, as the Android and the iOS app wear it: the engine's
 * mark, a terminal's cursor on a round of ink, on paper. Drawn from the
 * Android app's launcher icon (`ic_launcher_background.xml`,
 * `ic_launcher_foreground.xml`): its 72 units that a launcher always
 * shows, 18 to 90 of the 108, here filling a tile with rounded corners.
 * The window wears it, and the installers carry it as files
 * (`packaging/`), made from this by `IconTest`.
 */
object AppIcon {
    private const val PAPER = 0xFFEAE9E3.toInt()
    private const val INK = 0xFF1E1D1C.toInt()
    private const val CURSOR = 0xFF4AB3F4.toInt()

    /** The icon, `size` pixels square. */
    fun image(size: Int): Image {
        val surface = Surface.makeRasterN32Premul(size, size)
        val unit = size / 72f
        fun at(x: Float) = (x - 18f) * unit
        val paint = Paint().apply { isAntiAlias = true }
        surface.canvas.apply {
            clear(0)
            drawRRect(RRect.makeXYWH(0f, 0f, size.toFloat(), size.toFloat(), size * 0.22f), paint.apply { color = PAPER })
            drawCircle(at(54f), at(54f), 26.65f * unit, paint.apply { color = INK })
            drawRect(Rect.makeLTRB(at(46.27f), at(40.64f), at(61.74f), at(67.36f)), paint.apply { color = CURSOR })
        }
        return surface.makeImageSnapshot()
    }

    fun png(size: Int): ByteArray = image(size).encodeToData(EncodedImageFormat.PNG)!!.bytes

    /** What the window wears: in its title bar, on the taskbar, in the list of windows. */
    val painter: Painter by lazy { BitmapPainter(image(256).toComposeImageBitmap()) }

    /** The icon as Windows wants one in a file: each size a PNG of its own in one .ico. */
    fun ico(sizes: List<Int> = listOf(16, 24, 32, 48, 64, 128, 256)): ByteArray {
        val images = sizes.map { png(it) }
        val head = ByteBuffer.allocate(6 + 16 * sizes.size).order(ByteOrder.LITTLE_ENDIAN)
        head.putShort(0).putShort(1).putShort(sizes.size.toShort())
        var offset = 6 + 16 * sizes.size
        sizes.forEachIndexed { i, size ->
            val side = if (size >= 256) 0 else size
            head.put(side.toByte()).put(side.toByte()).put(0).put(0)
            head.putShort(1).putShort(32).putInt(images[i].size).putInt(offset)
            offset += images[i].size
        }
        return ByteArrayOutputStream().apply {
            write(head.array())
            images.forEach { write(it) }
        }.toByteArray()
    }
}

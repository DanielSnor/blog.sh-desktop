package app.blogsh.desktop

import org.jetbrains.skia.Image
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The icon the installers carry is the one the window wears: the files in
 * `packaging/` are made from `AppIcon`. After a change to it,
 * `./gradlew test --tests '*IconTest*' -Pblogsh.icons.write=true` writes
 * them anew.
 */
class IconTest {
    private val packaging = File("packaging")

    private fun kept(name: String, made: ByteArray) {
        val file = File(packaging, name)
        if (System.getProperty("blogsh.icons.write") == "true") file.apply { parentFile.mkdirs() }.writeBytes(made)
        assertArrayEquals("$name is not the icon the window wears", made, file.readBytes())
    }

    @Test
    fun theInstallersCarryTheWindowsIcon() {
        kept("blogsh.png", AppIcon.png(256))
        kept("blogsh.ico", AppIcon.ico())
    }

    /** Paper at the corner's inside, ink around the cursor, the cursor in the middle. */
    @Test
    fun theIconIsTheEnginesMark() {
        val image = Image.makeFromEncoded(AppIcon.png(72))
        val pixels = org.jetbrains.skia.Bitmap().apply { allocN32Pixels(72, 72); image.readPixels(this) }
        assertEquals(0xFFEAE9E3.toInt(), pixels.getColor(4, 36))
        assertEquals(0xFF1E1D1C.toInt(), pixels.getColor(14, 36))
        assertEquals(0xFF4AB3F4.toInt(), pixels.getColor(36, 36))
        assertNotEquals(0xFFEAE9E3.toInt(), pixels.getColor(0, 0))
    }

    /** Each size in the .ico is where its directory says. */
    @Test
    fun theIcoHoldsEverySize() {
        val ico = AppIcon.ico(listOf(16, 256))
        val head = ByteBuffer.wrap(ico).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(2, head.getShort(4).toInt())
        assertEquals(16, ico[6].toInt())
        assertEquals(0, ico[22].toInt())
        val second = head.getInt(22 + 12)
        assertEquals(0x89.toByte(), ico[second])
        assertEquals('P'.code.toByte(), ico[second + 1])
    }
}

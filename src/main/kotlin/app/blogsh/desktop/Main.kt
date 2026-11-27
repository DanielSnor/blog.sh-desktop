package app.blogsh.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import app.blogsh.android.model.Engine
import app.blogsh.android.ui.BackKeys
import app.blogsh.android.ui.BlogshTheme
import app.blogsh.android.ui.HomeScreen
import app.blogsh.android.ui.HomeState
import app.blogsh.android.ui.LocalNav
import app.blogsh.android.ui.Nav
import app.blogsh.android.ui.NavHost
import com.sun.jna.WString
import com.sun.jna.platform.win32.Shell32
import java.awt.Dimension
import java.awt.Toolkit

/** What the system knows the app by: the taskbar groups its windows under it, a desktop's menu finds its entry by it. */
const val APP_ID = "blogsh"

fun main() {
    claimTheName()
    Machine.install()
    Engine.installCrypto()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "./blog.sh",
            icon = AppIcon.painter,
            state = rememberWindowState(width = 1280.dp, height = 820.dp),
            // Esc is the way back: out of the sheet in front, then the screen beside the menu.
            onPreviewKeyEvent = { it.type == KeyEventType.KeyDown && it.key == Key.Escape && BackKeys.back() },
        ) {
            // Narrower than this, the menu and the screen beside it have no room to stand.
            window.minimumSize = Dimension(900, 600)
            App()
        }
    }
}

/**
 * The app goes by its own name, not by the Java it runs on. On Windows
 * the taskbar would put its window under javaw.exe -- "OpenJDK Platform
 * binary", with Java's cup -- until the process says whose it is. On
 * Linux the window's class is what a desktop matches against the menu's
 * entry (`StartupWMClass=blogsh`) for the icon and the name in its dock;
 * Java names it after the main class, app-blogsh-desktop-MainKt, unless
 * told otherwise -- which takes the Java option
 * `--add-opens=java.desktop/sun.awt.X11=ALL-UNNAMED`, given by the
 * installer. Without it, the window keeps Java's name and nothing fails.
 */
private fun claimTheName() {
    if (Machine.isWindows) {
        runCatching { Shell32.INSTANCE.SetCurrentProcessExplicitAppUserModelID(WString("cz.snor.daniel.$APP_ID")) }
        return
    }
    runCatching {
        val toolkit = Toolkit.getDefaultToolkit()
        if (toolkit.javaClass.name == "sun.awt.X11.XToolkit") {
            toolkit.javaClass.getDeclaredField("awtAppClassName").apply { isAccessible = true }.set(null, APP_ID)
        }
    }
}

/**
 * The Android app's screens as a tablet held on its side shows them: the
 * menu, and beside it the screen that is open.
 */
@Composable
fun App() {
    BlogshTheme {
        val nav = remember { Nav() }
        val home = remember { HomeState() }
        CompositionLocalProvider(LocalNav provides nav) {
            NavHost(nav) { HomeScreen(home) }
        }
    }
}

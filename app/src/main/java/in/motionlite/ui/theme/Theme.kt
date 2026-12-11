package `in`.motionlite.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Moss = Color(0xFF526B45)
private val MossDark = Color(0xFF263B2B)
private val Sage = Color(0xFFDCE8D4)
private val Parchment = Color(0xFFF6F7F1)

private val LightColors = lightColorScheme(
    primary = Moss,
    onPrimary = Color.White,
    primaryContainer = Sage,
    onPrimaryContainer = MossDark,
    secondary = Color(0xFF596650),
    background = Parchment,
    surface = Parchment,
    surfaceVariant = Color(0xFFE8EDE4),
    onSurface = Color(0xFF18231B),
    onSurfaceVariant = Color(0xFF5D675D),
    outline = Color(0xFF788474)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB6D5A8),
    onPrimary = MossDark,
    primaryContainer = Color(0xFF3D563A),
    onPrimaryContainer = Color(0xFFE1F0D9),
    secondary = Color(0xFFC1D0B8),
    background = Color(0xFF111A13),
    surface = Color(0xFF111A13),
    surfaceVariant = Color(0xFF29352A),
    onSurface = Color(0xFFE3E9DF),
    onSurfaceVariant = Color(0xFFC0C9BC),
    outline = Color(0xFF899587)
)

@Composable
fun MotionLiteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}

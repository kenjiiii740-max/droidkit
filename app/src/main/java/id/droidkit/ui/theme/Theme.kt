package id.droidkit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Gelap = darkColorScheme(primary = Color(0xFFD6A354), onPrimary = Color(0xFF201500), background = Color(0xFF161616), surface = Color(0xFF161616), surfaceContainer = Color(0xFF161616), surfaceContainerHighest = Color(0xFF262626), surfaceVariant = Color(0xFF262626), onBackground = Color(0xFFE8E8E8), onSurface = Color(0xFFE8E8E8), onSurfaceVariant = Color(0xFFA0A0A0), outline = Color(0xFFA0A0A0), outlineVariant = Color(0xFF303030))
private val Terang = lightColorScheme(primary = Color(0xFF855710), onPrimary = Color(0xFFFFFFFF), background = Color(0xFFFFFFFF), surface = Color(0xFFFFFFFF), surfaceContainer = Color(0xFFFFFFFF), surfaceContainerHighest = Color(0xFFF0F0F0), surfaceVariant = Color(0xFFF0F0F0), onBackground = Color(0xFF1B1B1B), onSurface = Color(0xFF1B1B1B), onSurfaceVariant = Color(0xFF5F5F5F), outline = Color(0xFF5F5F5F), outlineVariant = Color(0xFFE2E2E2))
private val Bentuk = Shapes(small = RoundedCornerShape(6.dp), medium = RoundedCornerShape(6.dp), large = RoundedCornerShape(8.dp))
@Composable fun DroidKitTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Gelap else Terang, shapes = Bentuk, content = content) }

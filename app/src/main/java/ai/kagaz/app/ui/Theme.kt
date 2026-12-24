package ai.kagaz.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val scheme = lightColorScheme(
    primary = Color(0xFF1B4D3E),
    onPrimary = Color.White,
    surface = Color(0xFFFFFBF4),
    background = Color(0xFFFFFBF4),
    onSurface = Color(0xFF141210),
    onBackground = Color(0xFF141210)
)

@Composable
fun KagazTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = scheme, content = content)

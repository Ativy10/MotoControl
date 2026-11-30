package com.motocare.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motocare.app.R

/** Colores de estado: el color de marca es cobalto para no confundirse con ellos. */
object Colores {
    val Tinta = Color(0xFF0F1319)
    val Asfalto = Color(0xFF1B222B)
    val Verde = Color(0xFF1FA463)
    val Ambar = Color(0xFFF5A524)
    val Rojo = Color(0xFFE5484D)
    val Revision = Color(0xFF14A3A8)
}

private val Claro = lightColorScheme(
    primary = Color(0xFF2F5BFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF0A1F6B),
    secondary = Color(0xFF1B222B),
    onSecondary = Color.White,
    background = Color(0xFFEDF0F5),
    onBackground = Color(0xFF0F1319),
    surface = Color.White,
    onSurface = Color(0xFF0F1319),
    surfaceVariant = Color(0xFFE0E5EC),
    onSurfaceVariant = Color(0xFF475060),
    outline = Color(0xFFB5BCC8),
    error = Color(0xFFE5484D)
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFF8CA6FF),
    onPrimary = Color(0xFF0A1F6B),
    primaryContainer = Color(0xFF1E3DB8),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFFC9D2E0),
    onSecondary = Color(0xFF0F1319),
    background = Color(0xFF0F1319),
    onBackground = Color(0xFFE8ECF2),
    surface = Color(0xFF1B222B),
    onSurface = Color(0xFFE8ECF2),
    surfaceVariant = Color(0xFF2A323D),
    onSurfaceVariant = Color(0xFFA7B0BE),
    outline = Color(0xFF4A5463),
    error = Color(0xFFFF7A7F)
)

private val Quicksand = FontFamily(
    Font(R.font.quicksand_regular, FontWeight.Normal),
    Font(R.font.quicksand_medium, FontWeight.Medium),
    Font(R.font.quicksand_bold, FontWeight.SemiBold),
    Font(R.font.quicksand_bold, FontWeight.Bold)
)

private fun tipografia(): Typography {
    val t = Typography()
    return t.copy(
        displayLarge = t.displayLarge.copy(fontFamily = Quicksand),
        displayMedium = t.displayMedium.copy(fontFamily = Quicksand),
        displaySmall = t.displaySmall.copy(fontFamily = Quicksand),
        headlineLarge = t.headlineLarge.copy(fontFamily = Quicksand),
        headlineMedium = t.headlineMedium.copy(fontFamily = Quicksand),
        headlineSmall = t.headlineSmall.copy(fontFamily = Quicksand),
        titleLarge = t.titleLarge.copy(fontFamily = Quicksand),
        titleMedium = t.titleMedium.copy(fontFamily = Quicksand),
        titleSmall = t.titleSmall.copy(fontFamily = Quicksand),
        bodyLarge = t.bodyLarge.copy(fontFamily = Quicksand),
        bodyMedium = t.bodyMedium.copy(fontFamily = Quicksand),
        bodySmall = t.bodySmall.copy(fontFamily = Quicksand),
        labelLarge = t.labelLarge.copy(fontFamily = Quicksand),
        labelMedium = t.labelMedium.copy(fontFamily = Quicksand),
        labelSmall = t.labelSmall.copy(fontFamily = Quicksand)
    )
}

@Composable
fun MotoCareTheme(oscuro: Boolean = isSystemInDarkTheme(), contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (oscuro) Oscuro else Claro,
        typography = tipografia(),
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(28.dp)
        ),
        content = contenido
    )
}

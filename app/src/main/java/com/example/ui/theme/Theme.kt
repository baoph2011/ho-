package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = ChemPrimaryDark,
    onPrimary = ChemOnPrimaryDark,
    primaryContainer = ChemPrimaryContainerDark,
    onPrimaryContainer = ChemOnPrimaryContainerDark,
    secondary = ChemSecondaryDark,
    onSecondary = ChemOnSecondaryDark,
    secondaryContainer = ChemSecondaryContainerDark,
    onSecondaryContainer = ChemOnSecondaryContainerDark,
    tertiary = ChemTertiaryDark,
    onTertiary = ChemOnTertiaryDark,
    tertiaryContainer = ChemTertiaryContainerDark,
    onTertiaryContainer = ChemOnTertiaryContainerDark,
    error = ChemErrorDark,
    onError = ChemOnErrorDark,
    errorContainer = ChemErrorContainerDark,
    onErrorContainer = ChemOnErrorContainerDark,
    background = ChemBackgroundDark,
    onBackground = ChemOnBackgroundDark,
    surface = ChemSurfaceDark,
    onSurface = ChemOnSurfaceDark,
    surfaceVariant = ChemSurfaceVariantDark,
    onSurfaceVariant = ChemOnSurfaceVariantDark,
    outline = ChemOutlineDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ChemPrimaryLight,
    onPrimary = ChemOnPrimaryLight,
    primaryContainer = ChemPrimaryContainerLight,
    onPrimaryContainer = ChemOnPrimaryContainerLight,
    secondary = ChemSecondaryLight,
    onSecondary = ChemOnSecondaryLight,
    secondaryContainer = ChemSecondaryContainerLight,
    onSecondaryContainer = ChemOnSecondaryContainerLight,
    tertiary = ChemTertiaryLight,
    onTertiary = ChemOnTertiaryLight,
    tertiaryContainer = ChemTertiaryContainerLight,
    onTertiaryContainer = ChemOnTertiaryContainerLight,
    error = ChemErrorLight,
    onError = ChemOnErrorLight,
    errorContainer = ChemErrorContainerLight,
    onErrorContainer = ChemOnErrorContainerLight,
    background = ChemBackgroundLight,
    onBackground = ChemOnBackgroundLight,
    surface = ChemSurfaceLight,
    onSurface = ChemOnSurfaceLight,
    surfaceVariant = ChemSurfaceVariantLight,
    onSurfaceVariant = ChemOnSurfaceVariantLight,
    outline = ChemOutlineLight,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun Hoa10Theme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}

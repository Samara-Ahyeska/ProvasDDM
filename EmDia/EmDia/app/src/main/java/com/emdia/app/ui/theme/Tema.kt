package com.emdia.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object Cores {
    val Fundo = Color(0xFFF4F5EE)
    val Superficie = Color(0xFFFFFFFF)
    val VerdeEscuro = Color(0xFF1F3A2E)
    val Lima = Color(0xFFD4F76A)
    val VerdeMedio = Color(0xFF2F6B4B)
    val VerdeClaro = Color(0xFFE3F0DA)
    val Borda = Color(0xFFDADDD0)
    val TextoPrimario = Color(0xFF1B2B22)
    val TextoSecundario = Color(0xFF6B756D)

    val Erro = Color(0xFFC62F2F)
    val ErroFundo = Color(0xFFFCE9E9)

    val Ambar = Color(0xFFA8650E)
    val AmbarFundo = Color(0xFFFDEFCF)

    val SucessoFundo = Color(0xFFDCEFE0)

    val RoxoTexto = Color(0xFF5B48A8)
    val RoxoFundo = Color(0xFFE9E4F8)
    val AzulTexto = Color(0xFF2F5F9E)
    val AzulFundo = Color(0xFFE1ECF8)
    val CinzaTexto = Color(0xFF59635B)
    val CinzaFundo = Color(0xFFECEDE6)
}

private val Esquema = lightColorScheme(
    primary = Cores.VerdeEscuro,
    onPrimary = Color.White,
    secondary = Cores.VerdeMedio,
    background = Cores.Fundo,
    onBackground = Cores.TextoPrimario,
    surface = Cores.Superficie,
    onSurface = Cores.TextoPrimario,
    error = Cores.Erro,
    outline = Cores.Borda
)

private val Fonte = FontFamily.SansSerif

private val Tipografia = Typography(
    headlineLarge = TextStyle(fontFamily = Fonte, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Fonte, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = Fonte, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = Fonte, fontWeight = FontWeight.Bold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = Fonte, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = Fonte, fontSize = 13.sp),
    bodySmall = TextStyle(fontFamily = Fonte, fontSize = 11.sp),
    labelLarge = TextStyle(fontFamily = Fonte, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = Fonte, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = Fonte, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
)

@Composable
fun EmDiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, typography = Tipografia, content = content)
}

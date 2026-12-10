package com.duja.uiboilerplate.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Compose theme kit. Color constants mirror the old View-based UiTheme so
 * ported screens keep identical palette; all builders are now @Composable.
 */
object UiTheme {

    // --- entry-screen palette (kept) ---
    const val BLACK = android.graphics.Color.BLACK
    const val WHITE = android.graphics.Color.WHITE
    const val CARD_BG = 0xE612172B.toInt()
    const val CARD_STROKE = 0x22FFFFFF
    const val DIVIDER = 0x14FFFFFF
    const val TEXT_PRIMARY = 0xFFFFFFFF.toInt()
    const val TEXT_SECONDARY = 0xFFB0BBD1.toInt()
    const val TEXT_MUTED = 0xFF8390AC.toInt()
    const val CYAN = 0xFF6ACDFF.toInt()
    const val BLUE = 0xFF4F6BFF.toInt()
    const val PURPLE = 0xFF8B3DFF.toInt()
    const val SOFT_RED = 0xFFFF8A80.toInt()
    const val AMBER = 0xFFFFB74D.toInt()
    const val GRADIENT_BLUE = BLUE
    const val GRADIENT_PURPLE = PURPLE
    const val GRADIENT_ORANGE_FROM = 0xFFEA580C.toInt()
    const val GRADIENT_ORANGE_TO = 0xFFD97706.toInt()

    // --- sheet palette (kept) ---
    const val SHEET_BG = 0xFF101025.toInt()
    const val SURFACE = 0x15FFFFFF
    const val SURFACE_MED = 0x22FFFFFF
    const val SURFACE_HI = 0x33FFFFFF
    const val SHEET_TEXT = 0xFFFFFFFF.toInt()
    const val SHEET_TEXT_SEC = 0xAAFFFFFF.toInt()
    const val SHEET_TEXT_DIM = 0x77FFFFFF
    const val SHEET_GREEN = 0xFF4CAF50.toInt()
    const val SHEET_ORANGE = 0xFFFF9800.toInt()
    const val SHEET_RED = 0xFFF44336.toInt()
    const val SHEET_BLUE = 0xFF1A73E8.toInt()

    // Compose Colors
    val CBlue = Color(0xFF4F6BFF)
    val CPurple = Color(0xFF8B3DFF)
    val CCardBg = Color(0xE612172B)
    val CSheetBg = Color(0xFF101025)
    val CTextPrimary = Color.White
    val CTextSecondary = Color(0xFFB0BBD1)
    val CTextMuted = Color(0xFF8390AC)
    val CSurfaceMed = Color(0x22FFFFFF)
    val CGreen = Color(0xFF4CAF50)
    val COrange = Color(0xFFFF9800)
    val CRed = Color(0xFFF44336)

    /** App dark theme wrapping Material3. */
    @Composable
    fun DujaTheme(content: @Composable () -> Unit) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = CBlue,
                secondary = CPurple,
                background = Color.Black,
                surface = CSheetBg,
                onBackground = Color.White,
                onSurface = Color.White,
            ),
            content = content
        )
    }

    @Composable
    fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(listOf(CBlue, CPurple)),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }

    @Composable
    fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x14FFFFFF))
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = CTextSecondary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }

    @Composable
    fun StatusChip(text: String, bg: Color, fg: Color) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(bg)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = fg, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    fun BrandTitle(text: String, fontSize: androidx.compose.ui.unit.TextUnit) {
        Text(
            text, color = Color.White, fontWeight = FontWeight.Bold,
            fontSize = fontSize, letterSpacing = (-0.5).sp, textAlign = TextAlign.Center
        )
    }

    @Composable
    fun BrandDescription(text: String, fontSize: androidx.compose.ui.unit.TextUnit) {
        Text(
            text, color = CTextSecondary, fontSize = fontSize,
            textAlign = TextAlign.Center, lineHeight = (fontSize.value + 4).sp
        )
    }
}

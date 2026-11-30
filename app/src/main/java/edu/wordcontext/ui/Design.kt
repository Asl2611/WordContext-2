package edu.wordcontext.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val paper = Color(0xFFFBF8EF)
val forest = Color(0xFF204C3F)
private val ink = Color(0xFF192E27)
private val day = lightColorScheme(
    primary = forest, onPrimary = Color.White, primaryContainer = Color(0xFFDFECDC),
    onPrimaryContainer = ink, secondary = Color(0xFF79513C), background = paper,
    surface = paper, onSurface = ink, onBackground = ink, surfaceVariant = Color(0xFFEAE9DF),
    onSurfaceVariant = Color(0xFF46544D), outline = Color(0xFF77837A)
)
private val night = darkColorScheme(
    primary = Color(0xFFA9D1B8), onPrimary = ink, primaryContainer = forest,
    onPrimaryContainer = Color.White, surface = Color(0xFF192420), background = Color(0xFF192420),
    onBackground = paper, onSurface = paper, onSurfaceVariant = Color(0xFFCCDBD1)
)

@Composable fun WordTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) night else day, content = content)
}

@Composable fun Page(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp), content = content
        )
    }
}

@Composable fun Title(text: String) {
    Text(text, Modifier.semantics { heading() }, fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 40.sp)
}

@Composable fun Section(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable fun Panel(content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

// An open book drawn from two leaves; decorative, with no information encoded in colour.
@Composable fun BookArt() {
    Canvas(Modifier.size(76.dp, 54.dp)) {
        val w = size.width
        val h = size.height
        fun leaf(left: Boolean): Path {
            val edge = if (left) 0.02f else 0.98f
            val curve = if (left) 0.25f else 0.75f
            return Path().apply {
                moveTo(w * .5f, h * .25f); quadraticBezierTo(w * curve, -h * .08f, w * edge, h * .09f)
                lineTo(w * edge, h * .82f); quadraticBezierTo(w * curve, h * .70f, w * .5f, h * .98f); close()
            }
        }
        drawPath(leaf(true), Color(0xFFF5DBAE))
        drawPath(leaf(false), Color(0xFFFFF4D9))
        drawLine(forest, Offset(w * .5f, h * .25f), Offset(w * .5f, h * .98f), 2.dp.toPx())
    }
}

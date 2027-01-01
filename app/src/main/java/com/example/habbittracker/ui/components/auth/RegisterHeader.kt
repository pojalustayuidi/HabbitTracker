package com.example.habbittracker.ui.components.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habbittracker.R
import com.example.habbittracker.ui.theme.CoinGreen
import com.example.habbittracker.ui.theme.CoinTextPrimary

@Composable
fun RegisterHeader(
    modifier: Modifier = Modifier,
    expanded: Float = 1f,
    mascot: @Composable () -> Unit
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val scale = LocalDensity.current.fontScale
        val large = (maxWidth * .416f).coerceIn(106.dp, 168.dp)
        val diameter = 76.dp + (large - 76.dp) * expanded
        val room = (maxWidth - large - 10.dp).value / scale
        val compact = room < 124f
        Row(
            Modifier.fillMaxWidth().padding(top = (6 + 22 * expanded).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                if (!compact && expanded > 0f) {
                    Box(Modifier.height(38.dp * expanded).graphicsLayer { alpha = ramp(expanded, .5f, 1f) }) {
                        Row(Modifier.requiredHeight(26.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(R.drawable.ic_coinhabit_mark), null, Modifier.size(24.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CoinHabit", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp,
                                color = CoinGreen, letterSpacing = (-.4).sp)
                        }
                    }
                }
                val font = if (compact) 20f else 19f + ((room / 6.85f).coerceIn(19f,35f) - 19f) * expanded
                Text(
                    if (compact) "Регистрация" else "Давай\nзнакомиться!",
                    color = CoinTextPrimary, fontSize = font.sp, lineHeight = (font * 1.1f).sp,
                    letterSpacing = (-.65).sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Box(Modifier.size(diameter)) {
                Box(Modifier.fillMaxSize().clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFFE6DCFF),Color(0xFFFFE9CF))))
                    .border(1.dp, Color(0x18A764CD), CircleShape)) {
                    mascot()
                }
                Spark(Modifier.align(Alignment.TopStart).offset(y = diameter * .03f)
                    .size(diameter * .15f), Color(0xFFFFAE1D))
                Spark(Modifier.align(Alignment.TopEnd).offset(y = diameter * .15f)
                    .size(diameter * .096f), Color(0xFF874CCA))
            }
        }
    }
}

@Composable
private fun Spark(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val d = size.minDimension
        val h = d / 2
        drawPath(Path().apply {
            moveTo(h, 0f)
            quadraticTo(h, h, d, h)
            quadraticTo(h, h, h, d)
            quadraticTo(h, h, 0f, h)
            quadraticTo(h, h, h, 0f)
            close()
        }, color)
    }
}

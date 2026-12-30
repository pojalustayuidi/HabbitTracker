package com.example.habbittracker.ui.screens

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.example.habbittracker.R
import com.example.habbittracker.ui.components.BrandHeader
import com.example.habbittracker.ui.theme.CoinBackground
import com.example.habbittracker.ui.theme.CoinGreen
import com.example.habbittracker.ui.theme.CoinTextPrimary
import com.example.habbittracker.ui.theme.CoinTextSecondary

@Composable
fun WelcomeScreen(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGuestClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(CoinBackground).then(modifier),
        contentAlignment = Alignment.TopCenter
    ) {
        val height = maxHeight
        val artSize = minOf(maxWidth - 24.dp, (height * 0.43f).coerceIn(208.dp, 368.dp))
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).heightIn(min = height)
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CompositionLocalProvider(LocalContentColor provides CoinTextPrimary) {
                BrandHeader()
            }
            WelcomeHero(Modifier.size(artSize))
            WelcomeMessage()
            WelcomeActions(onRegisterClick, onLoginClick, onGuestClick)
        }
    }
}

private val WelcomeViolet = Color(0xFF7442AC)

@Composable
private fun WelcomeHero(modifier: Modifier) {
    val context = LocalContext.current

    // Загрузчик для анимированного маскота
    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        WelcomeLandscape(Modifier.fillMaxSize())
        AsyncImage(
            model = R.drawable.mascot_welcome_v7,
            imageLoader = imageLoader,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun WelcomeLandscape(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.minDimension
        fun point(x: Float, y: Float) = Offset(w*x, w*y)
        drawCircle(
            Brush.verticalGradient(listOf(Color(0xFFE6D7FF), Color(0xFFFFF1D1)), w*.12f, w*.8f),
            w*.342f, point(.52f,.46f)
        )
        drawOval(Brush.verticalGradient(listOf(Color(0xFFD8EAB3), Color(0xFFEAF2D9)),w*.75f,w*.9f),
            point(.06f,.745f), Size(w*.88f,w*.148f))
        fun sprout(x: Float, y: Float, scale: Float) {
            val root = point(x,y)
            val h = w*scale
            for (side in listOf(-1,1)) {
                rotate(side*44f, root) {
                    drawOval(if (side < 0) Color(0xFF66A94F) else Color(0xFF9ACD53),
                        root - Offset(h*.19f,h), Size(h*.38f,h))
                }
            }
        }
        sprout(.155f,.8f,.115f)
        sprout(.852f,.802f,.087f)
        fun star(x: Float, y: Float, r: Float, color: Color) {
            val path = Path().apply {
                moveTo(x*w,(y-r)*w)
                quadraticBezierTo(x*w,y*w,(x+r*.83f)*w,y*w)
                quadraticBezierTo(x*w,y*w,x*w,(y+r)*w)
                quadraticBezierTo(x*w,y*w,(x-r*.83f)*w,y*w)
                quadraticBezierTo(x*w,y*w,x*w,(y-r)*w)
                close()
            }
            drawPath(path,color)
        }
        star(.16f,.31f,.059f,Color(0xFFFFB31C))
        star(.22f,.207f,.03f,WelcomeViolet)
        star(.87f,.57f,.048f,WelcomeViolet)
        star(.91f,.495f,.024f,Color(0xFFFFB31C))
    }
}

@Composable
private fun WelcomeMessage() {
    Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(R.string.welcome_title).replace(" в ", "\nв "),
            color = CoinTextPrimary, fontSize = 39.sp, lineHeight = 41.sp,
            letterSpacing = (-1.3).sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
        )
        Canvas(Modifier.width(136.dp).height(16.dp)) {
            drawPath(Path().apply {
                moveTo(2.dp.toPx(),size.height*.7f)
                quadraticBezierTo(size.width*.52f,0f,size.width-2.dp.toPx(),size.height*.48f)
            }, WelcomeViolet, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.welcome_description),
            modifier = Modifier.widthIn(max = 296.dp),
            color = CoinTextSecondary, fontSize = 17.sp, lineHeight = 24.sp,
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun WelcomeActions(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGuestClick: (() -> Unit)?
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onRegisterClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = CoinGreen, contentColor = Color.White),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
        ) {
            Text(stringResource(R.string.welcome_start), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(12.dp))
            Canvas(Modifier.size(20.dp)) {
                val end = Offset(size.width*.88f,center.y)
                val stroke = 2.dp.toPx()
                drawLine(Color.White, Offset(size.width*.1f,center.y),end,stroke,StrokeCap.Round)
                for (sign in listOf(-1,1)) {
                    drawLine(Color.White,end,end + Offset(-size.width*.32f, sign*size.height*.32f),stroke,StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onLoginClick, modifier = Modifier.fillMaxWidth()) {
            Text(buildAnnotatedString {
                append(stringResource(R.string.welcome_has_account))
                append(" ")
                withStyle(SpanStyle(color = CoinGreen, fontWeight = FontWeight.Bold)) {
                    append(stringResource(R.string.welcome_login))
                }
            }, color = CoinTextSecondary, fontSize = 15.sp, textAlign = TextAlign.Center)
        }
        if (onGuestClick != null) {
            TextButton(onClick = onGuestClick, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.welcome_guest), color = CoinGreen)
            }
        }
    }
}

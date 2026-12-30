package com.example.habbittracker.ui.components.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habbittracker.ui.components.BrandHeader
import com.example.habbittracker.ui.theme.CoinTextPrimary

@Composable
fun RegisterHeader(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    mascot: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        // Верхняя панель
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            contentAlignment = Alignment.Center
        ) {

            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .background(
                        color = Color(0xFFEEF0E9),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = CoinTextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            BrandHeader()
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // Заголовок и маскот
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Давай\nзнакомиться!",
                modifier = Modifier.weight(1f),
                color = CoinTextPrimary,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.8).sp,
                fontWeight = FontWeight.Black
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center
            ) {

                // Декоративный фон
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFE6D7FF),
                                    Color(0xFFFFF1D1)
                                )
                            ),
                            shape = CircleShape
                        )
                )


                mascot()
            }
        }
    }
}
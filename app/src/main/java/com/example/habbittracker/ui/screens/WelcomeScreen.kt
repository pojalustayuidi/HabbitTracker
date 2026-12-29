
package com.example.habbittracker.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        modifier = modifier
            .fillMaxSize()
            .background(CoinBackground)
    ) {
        val screenHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = screenHeight)
                .padding(
                    horizontal = 24.dp,
                    vertical = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            BrandHeader()

            WelcomeHero(
                modifier = Modifier.padding(vertical = 24.dp)
            )

            WelcomeActions(
                onRegisterClick = onRegisterClick,
                onLoginClick = onLoginClick,
                onGuestClick = onGuestClick
            )
        }
    }
}

@Composable
private fun WelcomeHero(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(
                id = R.drawable.mascot_welcome
            ),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(280.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.welcome_title),
            color = CoinTextPrimary,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 38.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.welcome_description),
            color = CoinTextSecondary,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WelcomeActions(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGuestClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Button(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CoinGreen,
                contentColor = Color.White
            )
        ) {
            Text(
                text = stringResource(R.string.welcome_start),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        TextButton(
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.welcome_has_account),
                color = CoinTextSecondary
            )

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = stringResource(R.string.welcome_login),
                color = CoinGreen,
                fontWeight = FontWeight.SemiBold
            )
        }

        TextButton(
            onClick = { onGuestClick?.invoke() },
            enabled = onGuestClick != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.welcome_guest)
            )
        }
    }
}

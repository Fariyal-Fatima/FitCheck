package com.fatima.fitcheck.ui.screen

import android.R.attr.onClick
import android.graphics.Paint
import androidx.compose.foundation.Image
import com.fatima.fitcheck.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.times
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.ui.components.GlowBackground
import com.fatima.fitcheck.ui.theme.BlueGrey
import com.fatima.fitcheck.ui.theme.BlueGreyLight
import com.fatima.fitcheck.ui.theme.DarkInk
import com.fatima.fitcheck.ui.theme.FitCheckTheme
import com.fatima.fitcheck.ui.theme.Peach


@Composable
fun WelcomeScreen(onSignUp: () -> Unit = {}) {
    GlowBackground {
        Column(
            modifier = Modifier
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(100.dp))

            Text(
                text = "Simple\nLook",
                style = MaterialTheme.typography.displayLarge,
                fontSize = 44.sp,
                lineHeight = 48.sp,
                textAlign = TextAlign.Center,
                color = DarkInk
            )

            Spacer(Modifier.height(32.dp))
            Box(
                modifier = Modifier
                    .width(240.dp)
                    .height(310.dp)

            ) {
                ArchImage(
                    imageRes = R.drawable.looksec1,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(y = 0.dp)
                )
                ArchImage(
                    imageRes = R.drawable.looksec2,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(y = 88.dp)
                )
                ArchImage(
                    imageRes = R.drawable.looksec3,
                    outlinedAccent = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(y = 165.dp)
                )
                Text(
                    text = "CLASSY\nFASHION",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 23.sp,
                    letterSpacing = 3.sp,
                    color = DarkInk,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 1.dp, y = 250.dp)
                )
            }

            Spacer(Modifier.height(140.dp))

            HorizontalDivider(color = DarkInk, thickness = 2.dp)

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onSignUp ,
                shape = RoundedCornerShape(11.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                )

            }
        }
    }
}

@Composable
fun ArchImage(
    imageRes: Int,
    modifier: Modifier = Modifier,
    outlinedAccent: Boolean = false
) {
    val archShape = RoundedCornerShape(topStart = 80.dp, topEnd = 80.dp)

    Box(modifier = modifier.size(width = 115.dp, height = 145.dp)) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .clip(archShape)
                .border(4.dp, Color.White, archShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-3).dp, y = 5.dp)
                .size(24.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
                .background(Peach)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    FitCheckTheme {
        WelcomeScreen()
    }
}
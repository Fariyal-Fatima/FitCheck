package com.fatima.fitcheck.ui.screen

import android.R.attr.title
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.tooling.ComposeToolingApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.ui.components.AppBottomBar
import com.fatima.fitcheck.ui.components.AppTopBar
import com.fatima.fitcheck.ui.components.GlowBackground
import com.fatima.fitcheck.ui.theme.DarkInk
import com.fatima.fitcheck.ui.theme.FitCheckTheme
import com.fatima.fitcheck.ui.theme.Peach

@Composable
fun HomeScreen(
    userName: String = "there",
    onTabSelected : (Int) -> Unit = {}) {
    GlowBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AppTopBar(title = "Hello, $userName") },
            bottomBar = { AppBottomBar(selectedIndex = 0, onTabSelected = onTabSelected) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    "Build your closet",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkInk
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Snap a photo - Beautify and tag it, all by AI",
                    fontSize = 14.sp,
                    color = DarkInk.copy(alpha = 0.6f)
                )

                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.ShoppingCart, null,
                        tint = DarkInk.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                }

                Spacer(Modifier.height(32.dp))

                ProgressCard(current = 0, total = 5)

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ProgressCard(current: Int, total: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.4f))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✨", fontSize = 24.sp)
            Spacer(Modifier.width(10.dp))
            Text(
                "Add $total items to unlock your personalized styling",
                fontWeight = FontWeight.SemiBold,
                color = DarkInk
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "$current / $total",
            color = DarkInk.copy(alpha = 0.6f),
            modifier = Modifier.align(Alignment.End)
        )
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { current / total.toFloat() },
            color = Peach,
            trackColor = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ){
            Icon(Icons.Default.Add,null)
            Spacer(Modifier.width(8.dp))
            Text("Add item")
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun HomeScreenPreview() {
    FitCheckTheme { HomeScreen() }
}
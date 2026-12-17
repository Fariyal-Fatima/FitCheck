package com.fatima.fitcheck.ui.screen

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.data.ClosetItem
import com.fatima.fitcheck.data.Outfit
import com.fatima.fitcheck.ui.OutfitUiState
import com.fatima.fitcheck.ui.components.AppBottomBar
import com.fatima.fitcheck.ui.components.AppTopBar
import com.fatima.fitcheck.ui.components.ChipRow
import com.fatima.fitcheck.ui.components.GlowBackground
import com.fatima.fitcheck.ui.sampleItems
import com.fatima.fitcheck.ui.theme.DarkInk
import com.fatima.fitcheck.ui.theme.FitCheckTheme

private val outfitTabs = listOf("Outfit", "Packing", "Calendar")

@Composable
fun OutfitScreen(
    state: OutfitUiState,
    closet: List<ClosetItem>,
    photos: Map<String, Bitmap>,
    onGenerate: (String) -> Unit,
    onTabSelected: (Int) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    GlowBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AppTopBar(title = "Outfit", showCalendar = false) },
            bottomBar = { AppBottomBar(selectedIndex = 2, onTabSelected = onTabSelected) }
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                OutfitTabs(selected = selectedTab, onSelect = { selectedTab = it })

                when (selectedTab) {
                    0 -> GeneratorTab(state, closet, photos, onGenerate)
                    else -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${outfitTabs[selectedTab]} coming soon",
                            color = DarkInk.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OutfitTabs(selected: Int, onSelect: (Int) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            outfitTabs.forEachIndexed { index, title ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontWeight = if (selected == index) FontWeight.Bold else FontWeight.Normal,
                        color = DarkInk.copy(alpha = if (selected == index) 1f else 0.5f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (selected == index) DarkInk else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = DarkInk.copy(alpha = 0.2f))
    }
}

@Composable
private fun GeneratorTab(
    state: OutfitUiState,
    closet: List<ClosetItem>,
    photos: Map<String, Bitmap>,
    onGenerate: (String) -> Unit
) {
    val occasions = listOf(
        "College", "Birthday party", "Club night",
        "Wedding guest", "Farewell party", "Interview", "Casual outing"
    )
    var occasion by remember { mutableStateOf(occasions.first()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Pick an occasion", fontWeight = FontWeight.Bold, color = DarkInk) }
        item { ChipRow(occasions, occasion) { occasion = it } }
        item {
            Button(
                onClick = { onGenerate(occasion) },
                enabled = state !is OutfitUiState.Loading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Generate outfits") }
        }
        when (state) {
            OutfitUiState.Idle -> {}
            OutfitUiState.Loading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DarkInk)
                }
            }
            is OutfitUiState.Success -> items(state.outfits) { OutfitCard(it, closet, photos) }
            is OutfitUiState.Error -> item { Text(state.message, color = DarkInk) }
        }
    }
}

@Composable
private fun OutfitCard(outfit: Outfit, closet: List<ClosetItem>, photos: Map<String, Bitmap>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.6f))
            .padding(16.dp)
    ) {
        Text(outfit.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkInk)
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            outfit.itemIds.forEach { id ->
                val item = closet.find { it.id == id } ?: return@forEach
                val bmp = photos[id]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Outlined.ShoppingCart, null,
                                tint = DarkInk.copy(alpha = 0.3f)
                            )
                        }
                    }
                    Text(item.name, fontSize = 11.sp, color = DarkInk, maxLines = 1)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(outfit.reason, fontSize = 14.sp, color = DarkInk.copy(alpha = 0.7f))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun OutfitScreenPreview() {
    FitCheckTheme {
        OutfitScreen(
            state = OutfitUiState.Idle,
            closet = sampleItems,
            photos = emptyMap(),
            onGenerate = {}
        )
    }
}
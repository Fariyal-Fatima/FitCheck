package com.fatima.fitcheck.ui.screen
import androidx.compose.foundation.layout.fillMaxSize
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.ai.ItemTags
import com.fatima.fitcheck.data.ClosetItem
import com.fatima.fitcheck.ui.components.AddItemDialog
import com.fatima.fitcheck.ui.components.AppBottomBar
import com.fatima.fitcheck.ui.components.AppTopBar
import com.fatima.fitcheck.ui.components.GlowBackground
import com.fatima.fitcheck.ui.sampleItems
import com.fatima.fitcheck.ui.theme.DarkInk
import com.fatima.fitcheck.ui.theme.FitCheckTheme
  import androidx.compose.foundation.gestures.detectTapGestures
 import androidx.compose.ui.input.pointer.pointerInput
 import androidx.compose.material3.AlertDialog
 import androidx.compose.material3.TextButton
private data class QuickAction(val label: String, val icon: ImageVector)

@Composable
fun ClosetScreen(
    closetItems: List<ClosetItem>,
    photos: Map<String, Bitmap>,
    onTag: suspend (Bitmap) -> ItemTags?,
    onAddItem: (String, String, String, String, Bitmap?) -> Unit,
    onDeleteItem: (String) -> Unit = {},
    onTabSelected: (Int) -> Unit = {}
) {
    var showDialog by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<ClosetItem?>(null) }
    val fullWidth: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }

    GlowBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AppTopBar(title = "Items") },
            bottomBar = { AppBottomBar(selectedIndex = 1, onTabSelected = onTabSelected) }
        ) { padding ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(span = fullWidth) { BeansBanner() }
                item(span = fullWidth) { Spacer(Modifier.height(12.dp)) }
                item(span = fullWidth) { QuickActionsRow() }
                item(span = fullWidth) { SectionHeader() }
                item(span = fullWidth) { FilterRow() }
                item(span = fullWidth) { Spacer(Modifier.height(10.dp)) }
                item(span = fullWidth) { CategoryTabs() }

                items(closetItems) { ClosetItemCard(it, photos[it.id], onLongClick = { toDelete = it }) }
                item { AddItemsTile(onClick = { showDialog = true }) }
            }
        }

        if (showDialog) {
            AddItemDialog(
                onDismiss = { showDialog = false },
                onTag = onTag,
                onAdd = onAddItem
            )
        }
        toDelete?.let { item ->
            AlertDialog(
                onDismissRequest = { toDelete = null },
                title = { Text("Delete ${item.name}?") },
                confirmButton = {
                    TextButton(onClick = { onDeleteItem(item.id); toDelete = null }) { Text("Delete") }
                },
                dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
            )
        }
    }
}

@Composable
private fun BeansBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.4f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Add 2 items to your closet and get 10 beans for free!",
            fontWeight = FontWeight.SemiBold,
            color = DarkInk,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Filled.KeyboardArrowDown, null, tint = DarkInk)
    }
}

@Composable
private fun QuickActionsRow() {
    val actions = listOf(
        QuickAction("Import items", Icons.Outlined.Email),
        QuickAction("Style stats", Icons.Outlined.Info),
        QuickAction("Wishlist", Icons.Outlined.Favorite),
        QuickAction("Beautify", Icons.Outlined.Star),
        QuickAction("Share Closet", Icons.Outlined.Share)
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(actions) { action ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.5f))
                        .clickable { /* TODO */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(action.icon, action.label, tint = DarkInk)
                }
                Spacer(Modifier.height(4.dp))
                Text(action.label, fontSize = 12.sp, color = DarkInk)
            }
        }
    }
}

@Composable
private fun SectionHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("All clothes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkInk)
        Icon(Icons.Filled.KeyboardArrowDown, null, tint = DarkInk)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Filled.MoreVert, "More", tint = DarkInk)
    }
}

@Composable
private fun FilterRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, DarkInk.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .clickable { /* TODO */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Menu, "Filter", tint = DarkInk, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, DarkInk.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .clickable { /* TODO */ }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recently added", color = DarkInk)
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = DarkInk)
        }
    }
}

@Composable
private fun CategoryTabs() {
    val tabs = listOf("All", "Tops")
    var selected by remember { mutableIntStateOf(0) }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        tabs.forEachIndexed { index, tab ->
            Text(
                text = tab,
                fontWeight = if (selected == index) FontWeight.Bold else FontWeight.Normal,
                color = DarkInk.copy(alpha = if (selected == index) 1f else 0.5f),
                modifier = Modifier.clickable { selected = index }
            )
        }
    }
}

@Composable
private fun ClosetItemCard(item: ClosetItem, photo: Bitmap?,onLongClick: () -> Unit) {
    Column(
        modifier = Modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(Unit) { detectTapGestures(onLongPress = { onLongClick() }) }
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                Image(
                    bitmap = photo.asImageBitmap(),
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
        Column(Modifier.padding(8.dp)) {
            Text(item.name, fontSize = 12.sp, color = DarkInk, maxLines = 1)
            Text(
                "${item.category} • ${item.color}",
                fontSize = 11.sp,
                color = DarkInk.copy(alpha = 0.5f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AddItemsTile(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.4f))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(DarkInk),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text("Add items", fontSize = 13.sp, color = DarkInk.copy(alpha = 0.7f))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun ClosetScreenPreview() {
    FitCheckTheme {
        ClosetScreen(
            closetItems = sampleItems,
            photos = emptyMap(),
            onTag = { null },
            onAddItem = { _, _, _, _, _ -> }
        )
    }
}
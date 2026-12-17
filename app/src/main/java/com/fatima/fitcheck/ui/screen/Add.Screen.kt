package com.fatima.fitcheck.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.fatima.fitcheck.ui.theme.DarkInk
import com.fatima.fitcheck.ui.theme.FitCheckTheme

@Composable
fun AddMenuPopup(onDismiss: () -> Unit) {

    val gap = with(LocalDensity.current) { 36.dp.roundToPx() }

    val positionProvider = remember(gap) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset = IntOffset(
                x = anchorBounds.center.x - popupContentSize.width / 2,
                y = anchorBounds.top - popupContentSize.height - gap
            )
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismiss,
        properties = PopupProperties
            (focusable = true)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier.width(260.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                MenuSection("Item")
                MenuRow(Icons.Outlined.Add, "Add item", onDismiss)
                MenuRow(Icons.Outlined.FavoriteBorder, "Add to wishlist", onDismiss)

                MenuSection("Outfit")
                MenuRow(Icons.Outlined.Star, "Add to outfit book", onDismiss)
                MenuRow(Icons.Outlined.DateRange, "Add to calendar", onDismiss)

                MenuSection("Community")
                MenuRow(Icons.Outlined.AddCircle
                    , "Upload post", onDismiss)
            }
        }
    }
}

@Composable
private fun MenuSection(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        color = DarkInk.copy(alpha = 0.5f),
        modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = DarkInk, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = DarkInk, fontSize = 15.sp)
    }
}
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun AddMenuPopupScreenPreview() {
    FitCheckTheme { AddMenuPopup(onDismiss = {}) }
}
package com.fatima.fitcheck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.ui.theme.DarkInk
import androidx.compose.runtime.staticCompositionLocalOf
val LocalOnProfileClick = staticCompositionLocalOf<() -> Unit> { {} }
@Composable

fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showCalendar: Boolean = true,

) {
    val onProfileClick = LocalOnProfileClick.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DarkInk
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showCalendar) {
                IconButton(onClick = { /* TODO */ }) {
                    Icon(Icons.Outlined.DateRange, "Calendar", tint = DarkInk)
                }
            }
            IconButton(onClick = { /* TODO */ }) {
                Icon(Icons.Outlined.Notifications, "Notifications", tint = DarkInk)
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(DarkInk.copy(alpha = 0.12f))
                    .clickable { onProfileClick()  },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = "Profile",
                    tint = DarkInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
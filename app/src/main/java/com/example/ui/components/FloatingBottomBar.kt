package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NavigationTab
import com.example.ui.theme.MaterialThemeColors

@Composable
fun FloatingBottomBar(
  currentTab: NavigationTab,
  onTabSelected: (NavigationTab) -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 18.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center
  ) {
    val themeColors = MaterialThemeColors
    val barBackground = if (themeColors.isDark) {
      Color(0xFF141923).copy(alpha = 0.96f)
    } else {
      Color(0xFF1C2026)
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(62.dp)
        .shadow(
          elevation = 14.dp,
          shape = RoundedCornerShape(31.dp),
          ambientColor = Color.Black.copy(alpha = 0.35f),
          spotColor = Color.Black.copy(alpha = 0.35f)
        )
        .clip(RoundedCornerShape(31.dp))
        .background(barBackground)
        .border(
          width = 1.dp,
          color = if (themeColors.isDark) themeColors.cardBorder else Color.White.copy(alpha = 0.08f),
          shape = RoundedCornerShape(31.dp)
        )
        .padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      BottomNavItem(
        title = "Orders",
        icon = Icons.Default.DateRange,
        selected = currentTab == NavigationTab.ORDERS,
        testTag = "nav_tab_orders",
        onClick = { onTabSelected(NavigationTab.ORDERS) }
      )
      BottomNavItem(
        title = "Chart",
        icon = Icons.Default.Equalizer,
        selected = currentTab == NavigationTab.CHART,
        testTag = "nav_tab_chart",
        onClick = { onTabSelected(NavigationTab.CHART) }
      )
      BottomNavItem(
        title = "Settings",
        icon = Icons.Default.Build,
        selected = currentTab == NavigationTab.SETTINGS,
        testTag = "nav_tab_settings",
        onClick = { onTabSelected(NavigationTab.SETTINGS) }
      )
    }
  }
}

@Composable
private fun BottomNavItem(
  title: String,
  icon: ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit
) {
  val themeColors = MaterialThemeColors
  val activeColor = themeColors.primary
  val unselectedColor = Color(0xFF94A3B8)
  val targetColor = if (selected) activeColor else unselectedColor
  val animatedColor by animateColorAsState(
    targetValue = targetColor,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "tab_color"
  )

  Column(
    modifier = Modifier
      .testTag(testTag)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = title,
      tint = animatedColor,
      modifier = Modifier.size(21.dp)
    )
    Spacer(modifier = Modifier.height(3.dp))
    Text(
      text = title,
      color = animatedColor,
      fontSize = 11.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
    )
  }
}

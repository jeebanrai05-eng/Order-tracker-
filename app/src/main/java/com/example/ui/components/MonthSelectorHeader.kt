package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MaterialThemeColors
import java.util.Calendar

val MONTH_NAMES = listOf(
  "January", "February", "March", "April", "May", "June",
  "July", "August", "September", "October", "November", "December"
)

@Composable
fun MonthSelectorHeader(
  year: Int,
  month: Int,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSelectYearMonth: (Int, Int) -> Unit,
  onTodayClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  var showPicker by remember { mutableStateOf(false) }
  val monthName = MONTH_NAMES.getOrElse(month - 1) { "December" }
  val themeColors = MaterialThemeColors

  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Left circular chevron button
    Box(
      modifier = Modifier
        .testTag("btn_prev_month")
        .size(40.dp)
        .shadow(
          elevation = if (themeColors.isDark) 4.dp else 3.dp,
          shape = CircleShape,
          ambientColor = Color.Black.copy(alpha = 0.08f),
          spotColor = Color.Black.copy(alpha = 0.12f)
        )
        .clip(CircleShape)
        .background(themeColors.cardBackground)
        .border(1.dp, if (themeColors.isDark) themeColors.cardBorder else Color(0xFFE2E8F0), CircleShape)
        .clickable(onClick = onPreviousMonth),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        contentDescription = "Previous Month",
        tint = themeColors.primary,
        modifier = Modifier.size(22.dp)
      )
    }

    Spacer(modifier = Modifier.width(18.dp))

    // Center clean Month Year ▾ trigger
    Row(
      modifier = Modifier
        .testTag("btn_select_month_dialog")
        .clip(RoundedCornerShape(12.dp))
        .clickable { showPicker = true }
        .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "$monthName $year",
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold,
        color = themeColors.textPrimary
      )
      Spacer(modifier = Modifier.width(4.dp))
      Icon(
        imageVector = Icons.Default.ArrowDropDown,
        contentDescription = "Select Month",
        tint = themeColors.primary,
        modifier = Modifier.size(20.dp)
      )
    }

    Spacer(modifier = Modifier.width(18.dp))

    // Right circular chevron button
    Box(
      modifier = Modifier
        .testTag("btn_next_month")
        .size(40.dp)
        .shadow(
          elevation = if (themeColors.isDark) 4.dp else 3.dp,
          shape = CircleShape,
          ambientColor = Color.Black.copy(alpha = 0.08f),
          spotColor = Color.Black.copy(alpha = 0.12f)
        )
        .clip(CircleShape)
        .background(themeColors.cardBackground)
        .border(1.dp, if (themeColors.isDark) themeColors.cardBorder else Color(0xFFE2E8F0), CircleShape)
        .clickable(onClick = onNextMonth),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = "Next Month",
        tint = themeColors.primary,
        modifier = Modifier.size(22.dp)
      )
    }
  }

  if (showPicker) {
    MonthYearPickerDialog(
      initialYear = year,
      initialMonth = month,
      onJumpToday = if (onTodayClick != null) {
        {
          onTodayClick()
          showPicker = false
        }
      } else null,
      onDismiss = { showPicker = false },
      onConfirm = { y, m ->
        onSelectYearMonth(y, m)
        showPicker = false
      }
    )
  }
}

@Composable
fun MonthYearPickerDialog(
  initialYear: Int,
  initialMonth: Int,
  onJumpToday: (() -> Unit)? = null,
  onDismiss: () -> Unit,
  onConfirm: (Int, Int) -> Unit
) {
  var selectedYear by remember { mutableIntStateOf(initialYear) }
  var selectedMonth by remember { mutableIntStateOf(initialMonth) }
  val themeColors = MaterialThemeColors

  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = { onConfirm(selectedYear, selectedMonth) },
        modifier = Modifier.testTag("btn_confirm_month_picker")
      ) {
        Text("Select", color = themeColors.primary, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      Row {
        if (onJumpToday != null) {
          TextButton(onClick = onJumpToday) {
            Text("Today", color = themeColors.primary, fontWeight = FontWeight.SemiBold)
          }
        }
        TextButton(onClick = onDismiss) {
          Text("Cancel", color = themeColors.textSecondary)
        }
      }
    },
    title = {
      Text("Choose Month & Year", fontWeight = FontWeight.Bold, color = themeColors.textPrimary)
    },
    text = {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = { selectedYear-- }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev Year", tint = themeColors.textPrimary)
          }
          Text(text = "$selectedYear", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = themeColors.textPrimary)
          IconButton(onClick = { selectedYear++ }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Year", tint = themeColors.textPrimary)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
          columns = GridCells.Fixed(3),
          modifier = Modifier.height(200.dp)
        ) {
          itemsIndexed(MONTH_NAMES) { index, name ->
            val monthNum = index + 1
            val isSelected = monthNum == selectedMonth
            Card(
              colors = CardDefaults.cardColors(
                containerColor = if (isSelected) themeColors.primary else (if (themeColors.isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .padding(4.dp)
                .clickable { selectedMonth = monthNum }
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = name.substring(0, 3),
                  color = if (isSelected) Color.White else themeColors.textPrimary,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  fontSize = 14.sp
                )
              }
            }
          }
        }
      }
    },
    containerColor = themeColors.cardBackground
  )
}

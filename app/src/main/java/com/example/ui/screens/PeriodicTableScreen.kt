package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.PeriodicTableData
import com.example.model.ElementCategory
import com.example.model.PeriodicElement
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicTableScreen() {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<ElementCategory?>(null) }
  var isGridMode by remember { mutableStateOf(true) }
  var selectedElement by remember { mutableStateOf<PeriodicElement?>(null) }

  val allElements = PeriodicTableData.elements
  val matchingIds =
    remember(searchQuery, selectedCategory) {
      allElements
        .filter { el ->
          val matchesQuery =
            searchQuery.isBlank() ||
              el.symbol.contains(searchQuery.trim(), ignoreCase = true) ||
              el.nameVi.contains(searchQuery.trim(), ignoreCase = true) ||
              el.nameIupac.contains(searchQuery.trim(), ignoreCase = true) ||
              el.atomicNumber.toString() == searchQuery.trim()
          val matchesCat = selectedCategory == null || el.category == selectedCategory
          matchesQuery && matchesCat
        }
        .map { it.atomicNumber }
        .toSet()
    }

  val elementMap = remember { allElements.associateBy { it.gridRow to it.gridCol } }

  Column(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Bảng tuần hoàn nguyên tố",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Chạm vào nguyên tố để xem cấu hình e & tính chất",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        SingleChoiceSegmentedButtonRow {
          SegmentedButton(
            selected = isGridMode,
            onClick = { isGridMode = true },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = { Icon(Icons.Filled.GridView, contentDescription = "Dạng bảng", modifier = Modifier.size(16.dp)) },
            label = { Text("Bảng") },
            modifier = Modifier.testTag("periodic_mode_grid"),
          )
          SegmentedButton(
            selected = !isGridMode,
            onClick = { isGridMode = false },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = { Icon(Icons.Filled.ViewList, contentDescription = "Dạng danh sách", modifier = Modifier.size(16.dp)) },
            label = { Text("DS") },
            modifier = Modifier.testTag("periodic_mode_list"),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Tìm ký hiệu (Fe), tên (Sắt), hoặc số hiệu Z (26)...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Filled.Close, contentDescription = "Xóa tìm kiếm")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("periodic_search_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            label = { Text("Tất cả (${allElements.size})") },
          )
        }
        items(ElementCategory.entries) { category ->
          val catColor = categoryColor(category)
          FilterChip(
            selected = selectedCategory == category,
            onClick = { selectedCategory = if (selectedCategory == category) null else category },
            leadingIcon = {
              Box(
                modifier =
                  Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(catColor)
              )
            },
            label = { Text(category.labelVi) },
          )
        }
      }
    }

    if (isGridMode) {
      val hScroll = rememberScrollState()
      val vScroll = rememberScrollState()

      Box(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(vScroll)
            .horizontalScroll(hScroll)
            .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          // Group headers row (1..18)
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Spacer(modifier = Modifier.width(24.dp))
            for (col in 1..18) {
              Box(
                modifier = Modifier.width(58.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "$col",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          for (row in 1..10) {
            if (row == 8) {
              Spacer(modifier = Modifier.height(8.dp))
              continue
            }
            Row(
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                val label =
                  when (row) {
                    in 1..7 -> "$row"
                    9 -> "La"
                    10 -> "Ac"
                    else -> ""
                  }
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = FontWeight.Bold,
                )
              }

              for (col in 1..18) {
                val element = elementMap[row to col]
                if (element != null) {
                  val isHighlighted = element.atomicNumber in matchingIds
                  ElementGridCell(
                    element = element,
                    isHighlighted = isHighlighted,
                    onClick = { selectedElement = element },
                  )
                } else {
                  val placeholderText =
                    when {
                      row == 6 && col == 3 -> "57-71"
                      row == 7 && col == 3 -> "89-103"
                      else -> null
                    }
                  if (placeholderText != null) {
                    Box(
                      modifier =
                        Modifier.size(width = 58.dp, height = 66.dp)
                          .clip(RoundedCornerShape(8.dp))
                          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = placeholderText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                      )
                    }
                  } else {
                    Spacer(modifier = Modifier.size(width = 58.dp, height = 66.dp))
                  }
                }
              }
            }
          }
        }
      }
    } else {
      val filteredList =
        remember(matchingIds) { allElements.filter { it.atomicNumber in matchingIds } }
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filteredList, key = { it.atomicNumber }) { el ->
          ElementListRow(element = el, onClick = { selectedElement = el })
        }
      }
    }
  }

  selectedElement?.let { el ->
    ModalBottomSheet(
      onDismissRequest = { selectedElement = null },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      ElementDetailSheetContent(element = el)
    }
  }
}

@Composable
private fun ElementGridCell(
  element: PeriodicElement,
  isHighlighted: Boolean,
  onClick: () -> Unit,
) {
  val catColor = categoryColor(element.category)
  Box(
    modifier =
      Modifier.size(width = 58.dp, height = 66.dp)
        .alpha(if (isHighlighted) 1f else 0.25f)
        .clip(RoundedCornerShape(10.dp))
        .background(catColor.copy(alpha = 0.16f))
        .border(1.dp, catColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(4.dp)
        .testTag("element_cell_${element.symbol}"),
  ) {
    Text(
      text = "${element.atomicNumber}",
      fontFamily = JetBrainsMonoFamily,
      fontSize = 9.sp,
      fontWeight = FontWeight.Bold,
      color = catColor,
      modifier = Modifier.align(Alignment.TopStart),
    )
    Text(
      text = element.symbol,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.align(Alignment.Center),
    )
    Text(
      text = element.nameVi,
      fontSize = 8.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.align(Alignment.BottomCenter),
    )
  }
}

@Composable
private fun ElementListRow(element: PeriodicElement, onClick: () -> Unit) {
  val catColor = categoryColor(element.category)
  Card(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(catColor.copy(alpha = 0.16f))
            .border(1.dp, catColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = element.symbol,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = catColor,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${element.atomicNumber}. ${element.nameVi} (${element.nameIupac})",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Cấu hình: ${element.electronConfig}  •  M = ${element.atomicMass}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ElementDetailSheetContent(element: PeriodicElement) {
  val catColor = categoryColor(element.category)
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.size(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(catColor.copy(alpha = 0.18f))
            .border(1.5.dp, catColor, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "Z = ${element.atomicNumber}",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall,
            color = catColor,
          )
          Text(
            text = element.symbol,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      Spacer(modifier = Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${element.nameVi} (${element.nameIupac})",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
          color = catColor.copy(alpha = 0.15f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = element.category.labelVi,
            style = MaterialTheme.typography.labelMedium,
            color = catColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }

    HorizontalDivider()

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      PropertyChipBox("Nguyên tử khối", element.atomicMass, Modifier.weight(1f))
      PropertyChipBox("Chu kỳ / Nhóm", "CK ${element.period} • N ${element.group}", Modifier.weight(1f))
      PropertyChipBox("Độ âm điện", element.electronegativity, Modifier.weight(1f))
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      PropertyChipBox("Trạng thái (25°C)", element.stateAtRoomTemp, Modifier.weight(1f))
      PropertyChipBox("Số oxi hóa", element.oxidationStates, Modifier.weight(1.4f))
    }

    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = "Cấu hình electron",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = element.electronConfig,
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Surface(
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = element.summaryVi,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(14.dp),
      )
    }

    Spacer(modifier = Modifier.height(18.dp))
  }
}

@Composable
private fun PropertyChipBox(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

private fun categoryColor(category: ElementCategory): Color =
  when (category) {
    ElementCategory.ALKALI_METAL -> Color(0xFFDC2626)
    ElementCategory.ALKALINE_EARTH -> Color(0xFFD97706)
    ElementCategory.TRANSITION_METAL -> Color(0xFF2563EB)
    ElementCategory.POST_TRANSITION -> Color(0xFF0891B2)
    ElementCategory.METALLOID -> Color(0xFF059669)
    ElementCategory.NONMETAL -> Color(0xFF16A34A)
    ElementCategory.HALOGEN -> Color(0xFF9333EA)
    ElementCategory.NOBLE_GAS -> Color(0xFF0D9488)
    ElementCategory.LANTHANIDE -> Color(0xFFDB2777)
    ElementCategory.ACTINIDE -> Color(0xFFBE123C)
  }

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DefaultData
import com.example.data.model.FoodItem
import com.example.ui.MainUiState
import com.example.ui.components.CategoryBadgeColors
import com.example.ui.components.SlotDropdownPicker
import com.example.ui.components.SoftCard
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Sage100
import com.example.ui.theme.Sage200
import com.example.ui.theme.Sage400
import com.example.ui.theme.Sage50
import com.example.ui.theme.Sage500
import com.example.ui.theme.Sage600
import com.example.ui.theme.Sage700
import com.example.ui.theme.Sage900

@Composable
fun MakananScreen(
    uiState: MainUiState,
    searchQuery: String,
    activeCategory: String,
    selectedSlotKey: String,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSlotChange: (String) -> Unit,
    onAddFoodToLog: (FoodItem) -> Unit,
    onAddCustomFood: (name: String, portion: String, calories: Int, category: String, protein: Double, carbs: Double, fat: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomModal by remember { mutableStateOf(false) }

    val filteredFoods = remember(uiState.allFoods, searchQuery, activeCategory) {
        uiState.allFoods.filter { food ->
            val matchCat = activeCategory == "Semua" || food.category == activeCategory
            val matchQuery = searchQuery.isBlank() ||
                food.name.contains(searchQuery, ignoreCase = true) ||
                food.category.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SoftCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.food_catalog_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = Sage900
                            )
                            Text(
                                text = "${filteredFoods.size} menu tersedia lengkap dengan makronutrisi",
                                style = MaterialTheme.typography.bodySmall,
                                color = Sage500
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { showCustomModal = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("open_custom_food_button")
                        ) {
                            Text(
                                text = stringResource(R.string.btn_custom_food),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.food_search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Sage400
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Sage500
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = Sage500
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Emerald600,
                            unfocusedBorderColor = Sage200,
                            focusedContainerColor = Sage50.copy(alpha = 0.6f),
                            unfocusedContainerColor = Sage50.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("food_search_input")
                    )

                    Spacer(Modifier.height(12.dp))

                    SlotDropdownPicker(
                        slots = uiState.activeSlots,
                        selectedSlotKey = selectedSlotKey,
                        onSelectSlot = onSlotChange,
                        label = stringResource(R.string.add_to_slot_label)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DefaultData.CATEGORIES.forEach { cat ->
                        val selected = cat == activeCategory
                        Surface(
                            onClick = { onCategoryChange(cat) },
                            shape = CircleShape,
                            color = if (selected) Emerald600 else Color.White,
                            border = BorderStroke(1.dp, if (selected) Emerald600 else Sage200),
                            modifier = Modifier.testTag("category_chip_$cat")
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else Sage700,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            if (filteredFoods.isEmpty()) {
                item {
                    SoftCard(contentPadding = 24.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🍽️",
                                style = MaterialTheme.typography.displayMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Makanan tidak ditemukan",
                                style = MaterialTheme.typography.titleMedium,
                                color = Sage900
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Coba kata kunci lain atau tambahkan sebagai makanan kustom.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Sage500
                            )
                        }
                    }
                }
            } else {
                items(filteredFoods, key = { it.id }) { food ->
                    FoodCatalogCard(
                        food = food,
                        onAdd = { onAddFoodToLog(food) }
                    )
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showCustomModal) {
        CustomFoodDialog(
            onDismiss = { showCustomModal = false },
            onSave = { name, portion, calories, category, protein, carbs, fat ->
                onAddCustomFood(name, portion, calories, category, protein, carbs, fat)
                showCustomModal = false
            }
        )
    }
}

@Composable
private fun FoodCatalogCard(
    food: FoodItem,
    onAdd: () -> Unit
) {
    val (bg, fg, border) = CategoryBadgeColors(food.category)
    SoftCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = bg,
                        border = BorderStroke(1.dp, border)
                    ) {
                        Text(
                            text = food.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (food.isCustom) {
                        Surface(
                            shape = CircleShape,
                            color = Sage100
                        ) {
                            Text(
                                text = "Kustom",
                                style = MaterialTheme.typography.labelSmall,
                                color = Sage700,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Sage900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = food.portion,
                    style = MaterialTheme.typography.bodySmall,
                    color = Sage500
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "P: ${formatMacro(food.protein)}g • K: ${formatMacro(food.carbs)}g • L: ${formatMacro(food.fat)}g",
                    style = MaterialTheme.typography.labelSmall,
                    color = Sage400
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = food.calories.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Sage900
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "kkal",
                        style = MaterialTheme.typography.bodySmall,
                        color = Sage500,
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onAdd,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("add_food_${food.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "Tambah",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomFoodDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String, Double, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var portion by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Lauk & Protein") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }

    val foodCategories = remember { DefaultData.CATEGORIES.filter { it != "Semua" } }
    val caloriesInt = caloriesText.toIntOrNull() ?: 0
    val isValid = name.isNotBlank() && portion.isNotBlank() && caloriesInt > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Tambah Makanan Kustom",
                style = MaterialTheme.typography.titleLarge,
                color = Sage900
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Makanan / Minuman") },
                    placeholder = { Text("Misal: Salad Buah Yogurt") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = portion,
                        onValueChange = { portion = it },
                        label = { Text("Porsi") },
                        placeholder = { Text("1 mangkok") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Kalori (kkal)") },
                        placeholder = { Text("250") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Category dropdown
                Box {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { categoryExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Sage50,
                        border = BorderStroke(1.dp, Sage200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Kategori", style = MaterialTheme.typography.labelSmall, color = Sage500)
                                Text(category, style = MaterialTheme.typography.bodyLarge, color = Sage900)
                            }
                            Text("▾", color = Sage600)
                        }
                    }
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        foodCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("P (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("K (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it },
                        label = { Text("L (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.btn_cancel), color = Sage700)
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    onSave(
                        name,
                        portion,
                        caloriesInt,
                        category,
                        proteinText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                        carbsText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                        fatText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_custom_food_button")
            ) {
                Text("Simpan")
            }
        }
    )
}

internal fun formatMacro(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
}

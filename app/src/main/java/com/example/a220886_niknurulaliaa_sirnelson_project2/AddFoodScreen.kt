package com.example.a220886_niknurulaliaa_sirnelson_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodScreen(
    viewModel: SwiftBiteViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit
) {
    var foodName by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // State untuk Dropdown Meal Time
    var mealType by remember { mutableStateOf("Breakfast") }
    var mealExpanded by remember { mutableStateOf(false) }
    val mealOptions = listOf("Breakfast", "Lunch", "Dinner")

    // State untuk API suggestions
    var suggestions by remember { mutableStateOf<List<NutritionResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var showSuggestions by remember { mutableStateOf(false) }
    var selectedFromApi by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Log Meal", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ikon Visual
            Text("🍱", fontSize = 60.sp)
            Spacer(Modifier.height(16.dp))

            Text(
                "What did you eat?",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(24.dp))

            // ── Food Name Input dengan API Search ────────────────────────
            OutlinedTextField(
                value = foodName,
                onValueChange = { input ->
                    foodName = input
                    selectedFromApi = false
                    calories = ""

                    // Cancel previous search job
                    searchJob?.cancel()

                    if (input.length >= 2) {
                        // Debounce: tunggu 600ms selepas user berhenti taip
                        searchJob = scope.launch {
                            delay(600)
                            isSearching = true
                            suggestions = NutritionApiService.searchNutrition(input)
                            showSuggestions = suggestions.isNotEmpty()
                            isSearching = false
                        }
                    } else {
                        suggestions = emptyList()
                        showSuggestions = false
                    }
                },
                label = { Text("Food Name") },
                placeholder = { Text("e.g. Nasi Lemak") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )

            // ── Suggestion Dropdown List ─────────────────────────────────
            if (showSuggestions && suggestions.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    LazyColumn {
                        items(suggestions) { result ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        // Auto-fill dari API
                                        foodName = result.name
                                        calories = result.calories.toString()
                                        selectedFromApi = true
                                        showSuggestions = false
                                        suggestions = emptyList()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        result.name,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (result.category.isNotBlank()) {
                                        Text(
                                            result.category,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        "${result.calories} kcal",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Calories Field ───────────────────────────────────────────
            OutlinedTextField(
                value = calories,
                onValueChange = { calories = it },
                label = { Text("Calories (kcal)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                // Tunjuk badge "From API" kalau data dari API
                trailingIcon = {
                    if (selectedFromApi) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                "API ✓",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            )

            // Info kalau data dari API
            if (selectedFromApi) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "✅ Nutrition data from API",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.align(Alignment.Start)
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Meal Time Dropdown ───────────────────────────────────────
            ExposedDropdownMenuBox(
                expanded = mealExpanded,
                onExpandedChange = { mealExpanded = !mealExpanded }
            ) {
                OutlinedTextField(
                    value = mealType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Meal Time") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(mealExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenu(
                    expanded = mealExpanded,
                    onDismissRequest = { mealExpanded = false }
                ) {
                    mealOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                mealType = option
                                mealExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Save Button ──────────────────────────────────────────────
            Button(
                onClick = {
                    val calValue = calories.toIntOrNull()
                    if (foodName.isBlank() || calValue == null) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Please enter a valid food name and calories!")
                        }
                    } else {
                        viewModel.addFood(foodName, calValue, mealType)
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("SAVE MEAL", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
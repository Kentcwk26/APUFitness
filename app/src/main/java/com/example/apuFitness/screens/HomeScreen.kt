package com.example.apuFitness

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isUserLoggedIn: Boolean,
    repository: FitnessRepository,
    onLogFinished: (String) -> Unit,
    onTriggerSync: (Int, Double, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedWorkout by remember { mutableStateOf<ApiWorkoutPlan?>(null) }
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    var workoutList by remember { mutableStateOf<List<ApiWorkoutPlan>>(apuWorkoutList) }
    var isLoadingWorkouts by remember { mutableStateOf(true) }
    var debugErrorMessage by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("All", "Cardio", "Strength", "Stretching", "Yoga")
    var activeCategory by remember { mutableStateOf("All") }

    LaunchedEffect(searchQuery, activeCategory) {
        isLoadingWorkouts = true
        if (searchQuery.isNotEmpty()) delay(400)

        repository.searchAndFilterWorkouts(searchQuery, activeCategory)
            .onSuccess { data ->
                workoutList = data.ifEmpty { apuWorkoutList }
                debugErrorMessage =
                    if (data.isEmpty() && searchQuery.isNotEmpty()) "No matches found. Showing fallbacks." else ""
                isLoadingWorkouts = false
            }
            .onFailure { exception ->
                debugErrorMessage = "Offline Mode: Showing default routines."
                workoutList = apuWorkoutList
                isLoadingWorkouts = false
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search exercises (e.g. Pushups...)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear input")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            shape = MaterialTheme.shapes.medium
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { categoryName ->
                FilterChip(
                    selected = activeCategory == categoryName,
                    onClick = { activeCategory = categoryName },
                    label = { Text(categoryName) }
                )
            }
        }

        if (debugErrorMessage.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = debugErrorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (isLoadingWorkouts) {
                CircularProgressIndicator()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(workoutList) { workout ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = isUserLoggedIn) {
                                    selectedWorkout = workout
                                    showBottomSheet = true
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = workout.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = workout.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.AccessTime,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = workout.workoutLength,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.Whatshot,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${workout.caloriesBurnedEstimate.toInt()} kcal",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                                if (!isUserLoggedIn) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Guest restricted",
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBottomSheet && selectedWorkout != null) {
        ModalBottomSheet(onDismissRequest = { showBottomSheet = false }, sheetState = sheetState) {
            val workout = selectedWorkout!!
            var isSyncing by remember { mutableStateOf(false) }
            var exerciseBitmap by remember { mutableStateOf<Bitmap?>(null) }
            var isImageLoading by remember { mutableStateOf(true) }

            LaunchedEffect(workout.id) {
                isImageLoading = true
                exerciseBitmap = repository.fetchExerciseImage(workout.id)
                isImageLoading = false
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 42.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = workout.title,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )

                if (showBottomSheet && selectedWorkout != null) {
                    ModalBottomSheet(
                        onDismissRequest = { showBottomSheet = false },
                        sheetState = sheetState
                    ) {
                        val workout = selectedWorkout!!
                        var isSyncing by remember { mutableStateOf(false) }
                        var svgCodeString by remember { mutableStateOf<String?>(null) }
                        var isImageLoading by remember { mutableStateOf(true) }

                        LaunchedEffect(workout.id) {
                            isImageLoading = true
                            svgCodeString = repository.fetchExerciseSvgCode(workout.id)
                            isImageLoading = false
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp, end = 24.dp, bottom = 42.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = workout.title,
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Text(
                                text = workout.description,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Button(
                                onClick = {
                                    val intent =
                                        Intent(Intent.ACTION_VIEW, Uri.parse(workout.videoUrl))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Default.PlayCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Watch Workout Video Tutorial")
                            }

                            Button(
                                onClick = {
                                    isSyncing = true
                                    onTriggerSync(1, workout.caloriesBurnedEstimate) {
                                        isSyncing = false
                                        showBottomSheet = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isSyncing
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("Mark Workout Complete & Sync Logs")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
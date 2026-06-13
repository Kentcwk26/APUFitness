package com.example.apuFitness

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FitnessRepository {
    private val workoutApi = NetworkClient.workoutApiService
    private val workoutApiKey = "99a2c0222056121d2ee998e0da252cfc07e0045d602fa739479339bb356affe4"

    suspend fun fetchWorkoutPlans(): Result<List<ApiWorkoutPlan>> {
        return try {
            val response = workoutApi.getAllExercises(apiKey = workoutApiKey)

            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                val apiExercises = response.body()!!

                val mappedPlans = apiExercises.map { raw ->
                    val instructionsText = raw.instructions?.joinToString(separator = " ") ?: ""
                    val targetMuscle = raw.target_muscles?.firstOrNull() ?: "Full Body"

                    ApiWorkoutPlan(
                        title = raw.name,
                        description = "$instructionsText (Target: $targetMuscle, Category: ${raw.category ?: "General"})".trim(),
                        workoutLength = "${raw.duration_minutes ?: 15} mins",
                        videoUrl = "https://www.youtube.com/results?search_query=${raw.name.replace(" ", "+")}",
                        caloriesBurnedEstimate = ((raw.duration_minutes ?: 15) * 8.5)
                    )
                }
                Result.success(mappedPlans)
            } else {
                Result.failure(Exception("Server Error: ${response.code()} - ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchAndFilterWorkouts(query: String, selectedCategory: String?): Result<List<ApiWorkoutPlan>> {
        return try {
            val categoryParam = if (selectedCategory == "All") null else selectedCategory
            val queryParam = query.ifEmpty { null }

            val response = workoutApi.filterExercises(
                apiKey = workoutApiKey,
                criteria = ExerciseFilterRequest(name = queryParam, category = categoryParam)
            )

            if (response.isSuccessful && response.body() != null) {
                val mapped = response.body()!!.map { raw ->
                    val instructionsText = raw.instructions?.joinToString(separator = " ") ?: ""
                    ApiWorkoutPlan(
                        title = raw.name,
                        description = instructionsText.ifEmpty { raw.description },
                        workoutLength = "${raw.duration_minutes ?: 15} mins",
                        caloriesBurnedEstimate = ((raw.duration_minutes ?: 15) * 8.5)
                    )
                }
                Result.success(mapped)
            } else {
                Result.failure(Exception("Query Failure: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchExerciseImage(exerciseId: String): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                val response = workoutApi.getExerciseImage(apiKey = workoutApiKey, exerciseId = exerciseId)
                if (response.isSuccessful && response.body() != null) {
                    val bytes = response.body()!!.bytes()
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun fetchExerciseSvgCode(exerciseId: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val response = workoutApi.getExerciseImage(apiKey = workoutApiKey, exerciseId = exerciseId)
                if (response.isSuccessful && response.body() != null) {
                    response.body()!!.string()
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}
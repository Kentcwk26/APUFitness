package com.example.apuFitness

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutApiResponse(
    val name: String,
    val description: String,
    val duration_minutes: Int? = null,
    val category: String? = null,
    val target_muscles: List<String>? = null,
    val instructions: List<String>? = null
)

@Serializable
data class ExerciseFilterRequest(
    val name: String? = null,
    val category: String? = null,
    val target_muscle: String? = null
)

@Serializable
data class WorkoutPlanResult(
    val exercises: List<DailySchedule>? = null
)

@Serializable
data class DailySchedule(
    val day: String,
    val exercises: List<RawExerciseItem>? = null
)

@Serializable
data class RawExerciseItem(
    val name: String,
    val duration: String? = null,
    val repetitions: String? = null,
    val sets: String? = null,
    val equipment: String? = null
)

@Serializable
data class WorkoutPlanRequest(
    val goal: String = "Improve overall fitness",
    val fitness_level: String = "Intermediate",
    val preferences: List<String> = listOf("HIIT", "Yoga"),
    val health_conditions: List<String> = listOf("Lower back pain"),
    val schedule: WorkoutSchedule = WorkoutSchedule(),
    val plan_duration_weeks: Int = 6,
    val custom_goals: List<String> = listOf("Increase flexibility", "Improve core strength"),
    val lang: String = "en"
)

@Serializable
data class WorkoutSchedule(
    val days_per_week: Int = 5,
    val session_duration: Int = 45
)

@Serializable
data class ApiWorkoutPlan(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val workoutLength: String = "45 mins",
    val videoUrl: String = "https://www.youtube.com",
    val caloriesBurnedEstimate: Double = 250.0
)

@Serializable
data class WorkoutLog(
    val studentId: String = "",
    val workoutId: String = "",
    val workoutTitle: String = "",
    val completedAt: Long = System.currentTimeMillis()
)

@Serializable
data class ReqResLogResponse(
    val id: String? = null,
    val createdAt: String? = null,
    val data: WorkoutLog? = null
)
package com.example.apuFitness

data class Workout(
    val id: String,
    val title: String,
    val description: String,
    val workoutLength: String,
    val videoUrl: String,
    val caloriesBurnedEstimate: Double
)

val apuWorkoutList = listOf(
    ApiWorkoutPlan(
        id = "w1",
        title = "APU Campus Stairs Blast",
        description = "High-intensity cardio session using the main block staircases to build lower body strength.",
        workoutLength = "15 mins",
        videoUrl = "https://www.youtube.com/watch?v=sample1",
        caloriesBurnedEstimate = 180.0
    ),
    ApiWorkoutPlan(
        id = "w2",
        title = "Dorm Room Full Body Stretch",
        description = "A quiet, no-equipment workout perfect for small student accommodation rooms.",
        workoutLength = "20 mins",
        videoUrl = "https://www.youtube.com/watch?v=sample2",
        caloriesBurnedEstimate = 90.0
    ),
    ApiWorkoutPlan(
        id = "w3",
        title = "Assignment Break Yoga",
        description = "Relieve neck and back tension from long hours of coding and writing reports.",
        workoutLength = "10 mins",
        videoUrl = "https://www.youtube.com/watch?v=sample3",
        caloriesBurnedEstimate = 50.0
    )
)
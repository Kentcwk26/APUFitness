package com.example.apuFitness

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface WorkoutApiService {

    @GET("exercises")
    suspend fun getAllExercises(
        @Header("X-API-KEY") apiKey: String,
        @Header("Accept") accept: String = "application/json"
    ): Response<List<WorkoutApiResponse>>

    @POST("exercises/filter")
    suspend fun filterExercises(
        @Header("X-API-KEY") apiKey: String,
        @Body criteria: ExerciseFilterRequest
    ): Response<List<WorkoutApiResponse>>

    @GET("exercises/{id}/image")
    suspend fun getExerciseImage(
        @Header("X-API-KEY") apiKey: String,
        @Path("id") exerciseId: String
    ): Response<ResponseBody>
}

interface ReqResApiService {
    @POST("api/users")
    suspend fun postWorkoutLog(@Body log: WorkoutLog): Response<ReqResLogResponse>
}

object NetworkClient {
    private const val REQRES_BASE_URL = "https://reqres.in/"
    private const val WORKOUT_API_BASE_URL = "https://api.workoutapi.com/"

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    val workoutApiService: WorkoutApiService by lazy {
        val contentType = "application/json".toMediaType()

        Retrofit.Builder()
            .baseUrl(WORKOUT_API_BASE_URL)
            .addConverterFactory(jsonConfig.asConverterFactory(contentType))
            .build()
            .create(WorkoutApiService::class.java)
    }

    val reqResApiService: ReqResApiService by lazy {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl(REQRES_BASE_URL)
            .addConverterFactory(jsonConfig.asConverterFactory(contentType))
            .build()
            .create(ReqResApiService::class.java)
    }
}
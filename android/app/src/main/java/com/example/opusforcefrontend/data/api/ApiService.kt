package com.example.opusforcefrontend.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("tasks/")
    suspend fun getTasks(): List<Task>

    @GET("tasks/{id}")
    suspend fun getTask(@Path("id") id: Long): Task
    @POST("tasks/")
    suspend fun createTask(@Body task: Task): Task

    @POST("users/")
    suspend fun createUser(@Body user: User): User
    @POST("users/login")
    suspend fun login(@Body user: User): AuthResponse



}
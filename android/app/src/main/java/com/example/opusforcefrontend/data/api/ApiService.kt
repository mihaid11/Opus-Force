package com.example.opusforcefrontend.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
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

    @PATCH("tasks/{id}/status")
    suspend fun updateStatus(@Path("id") id: Long, @Body body: StatusUpdate): Task

    @POST("tasks/{id}/assign")
    suspend fun assignTask(@Path("id") id: Long, @Body body: AssignRequest): Task

    @GET("tasks/{id}/chain")
    suspend fun getChain(@Path("id") id: Long): List<ChainLink>


    @GET("groups/")
    suspend fun getGroups(): List<Group>

    @POST("groups/")
    suspend fun createGroup(@Body group: Group): Group

    @POST("groups/{id}/members")
    suspend fun addMember(@Path("id") id: Long, @Body body: AddMember): Group

}
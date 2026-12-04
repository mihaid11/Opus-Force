package com.example.opusforcefrontend.data.api

data class Task(
    val id: Long? = null,
    val title: String = "",
    val description: String = "",
    val status: TaskStatus? = null
)

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}
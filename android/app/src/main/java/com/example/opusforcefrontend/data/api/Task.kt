package com.example.opusforcefrontend.data.api

data class Task(
    val id: Long? = null,
    val title: String = "",
    val description: String? = null,
    val status: TaskStatus? = null
)

enum class TaskStatus {
    todo,
    in_progress,
    done
}
data class StatusUpdate(val status: TaskStatus)

data class AssignRequest(
    val email: String? = null,
    val group_id: Long? = null,
    val can_change_status: Boolean = true,
    val can_assign: Boolean = true
)
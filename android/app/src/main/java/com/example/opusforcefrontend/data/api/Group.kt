package com.example.opusforcefrontend.data.api

data class Group(
    val id: Long? = null,
    val name: String = "",
    val users: List<User> = emptyList()
)

data class AddMember(val email: String)
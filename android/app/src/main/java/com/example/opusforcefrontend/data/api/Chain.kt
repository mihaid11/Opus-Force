package com.example.opusforcefrontend.data.api

data class ChainLink(
    val from_id: Long,
    val from_email: String,
    val to_id: Long,
    val to_email: String,
    val depth: Int
)

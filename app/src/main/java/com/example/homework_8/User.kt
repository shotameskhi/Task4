package com.example.homework_8

import java.io.Serializable
import java.util.UUID

data class User(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val lastName: String,
    val email: String,
    val age: Int
) : Serializable

package com.example.shemajamebeli_2

import java.io.Serializable

data class User(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val birthday: Long,
    val address: String,
    val email: String,
    val desc: String?
) : Serializable

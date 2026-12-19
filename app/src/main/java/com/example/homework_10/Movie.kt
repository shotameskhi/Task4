package com.example.homework_10

import androidx.annotation.DrawableRes
import java.io.Serializable

data class Movie(
    val title: String,
    val genre: String,
    val year: Int,
    val rating: Double,
    val duration: Int,
    val director: String,
    val ageRating: String,
    val description: String,
    @param:DrawableRes val posterResId: Int
) : Serializable

package com.example.homework_11

data class Task(
    val id: Int,
    val title: String,
    val category: String,
    val time: String,
    val priority: Priority,
    val isCompleted: Boolean = false
)

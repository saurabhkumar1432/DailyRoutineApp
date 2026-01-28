package com.dailyflow.routine.data

data class RoutineTask(
    val id: Long = 0,
    val time: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val completedDate: String? = null
)

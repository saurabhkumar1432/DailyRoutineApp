package com.dailyflow.routine.utils

import com.dailyflow.routine.data.DatabaseHelper
import com.dailyflow.routine.data.RoutineTask

object SampleDataHelper {
    
    fun addSampleTasks(dbHelper: DatabaseHelper) {
        val sampleTasks = listOf(
            RoutineTask(time = "07:00", title = "Wake Up", description = "Drink water immediately"),
            RoutineTask(time = "07:30", title = "Morning Jog", description = "5km run in the park"),
            RoutineTask(time = "08:15", title = "Breakfast", description = "Oatmeal and coffee"),
            RoutineTask(time = "09:00", title = "Deep Work", description = "Focus on main project"),
            RoutineTask(time = "12:00", title = "Lunch Break", description = "Healthy meal prep"),
            RoutineTask(time = "18:00", title = "Read 10 Pages", description = "Atomic Habits")
        )
        
        sampleTasks.forEach { task ->
            dbHelper.addTask(task)
        }
    }
}

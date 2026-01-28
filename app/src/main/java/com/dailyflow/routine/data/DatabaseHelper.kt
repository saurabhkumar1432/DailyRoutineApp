package com.dailyflow.routine.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "DailyFlow.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_TASKS = "tasks"
        private const val TABLE_HISTORY = "history"
        
        private const val COL_ID = "id"
        private const val COL_TIME = "time"
        private const val COL_TITLE = "title"
        private const val COL_DESCRIPTION = "description"
        
        private const val COL_TASK_ID = "task_id"
        private const val COL_DATE = "date"
        private const val COL_COMPLETED = "completed"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTasksTable = """
            CREATE TABLE $TABLE_TASKS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TIME TEXT NOT NULL,
                $COL_TITLE TEXT NOT NULL,
                $COL_DESCRIPTION TEXT
            )
        """.trimIndent()
        
        val createHistoryTable = """
            CREATE TABLE $TABLE_HISTORY (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TASK_ID INTEGER NOT NULL,
                $COL_DATE TEXT NOT NULL,
                $COL_COMPLETED INTEGER DEFAULT 0,
                FOREIGN KEY($COL_TASK_ID) REFERENCES $TABLE_TASKS($COL_ID)
            )
        """.trimIndent()
        
        db.execSQL(createTasksTable)
        db.execSQL(createHistoryTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    fun addTask(task: RoutineTask): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TIME, task.time)
            put(COL_TITLE, task.title)
            put(COL_DESCRIPTION, task.description)
        }
        return db.insert(TABLE_TASKS, null, values)
    }

    fun getAllTasks(): List<RoutineTask> {
        val tasks = mutableListOf<RoutineTask>()
        val db = readableDatabase
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        val query = """
            SELECT t.$COL_ID, t.$COL_TIME, t.$COL_TITLE, t.$COL_DESCRIPTION, 
                   COALESCE(h.$COL_COMPLETED, 0) as completed
            FROM $TABLE_TASKS t
            LEFT JOIN $TABLE_HISTORY h ON t.$COL_ID = h.$COL_TASK_ID AND h.$COL_DATE = ?
            ORDER BY t.$COL_TIME
        """.trimIndent()
        
        val cursor = db.rawQuery(query, arrayOf(today))
        
        if (cursor.moveToFirst()) {
            do {
                tasks.add(RoutineTask(
                    id = cursor.getLong(0),
                    time = cursor.getString(1),
                    title = cursor.getString(2),
                    description = cursor.getString(3) ?: "",
                    isCompleted = cursor.getInt(4) == 1
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return tasks
    }

    fun toggleTaskCompletion(taskId: Long, isCompleted: Boolean) {
        val db = writableDatabase
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        db.delete(TABLE_HISTORY, "$COL_TASK_ID = ? AND $COL_DATE = ?", arrayOf(taskId.toString(), today))
        
        if (isCompleted) {
            val values = ContentValues().apply {
                put(COL_TASK_ID, taskId)
                put(COL_DATE, today)
                put(COL_COMPLETED, 1)
            }
            db.insert(TABLE_HISTORY, null, values)
        }
    }

    fun deleteTask(taskId: Long) {
        val db = writableDatabase
        db.delete(TABLE_HISTORY, "$COL_TASK_ID = ?", arrayOf(taskId.toString()))
        db.delete(TABLE_TASKS, "$COL_ID = ?", arrayOf(taskId.toString()))
    }

    fun getCompletionStats(): Map<String, Int> {
        val db = readableDatabase
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        val totalCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_TASKS", null)
        val total = if (totalCursor.moveToFirst()) totalCursor.getInt(0) else 0
        totalCursor.close()
        
        val completedCursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_HISTORY WHERE $COL_DATE = ? AND $COL_COMPLETED = 1",
            arrayOf(today)
        )
        val completed = if (completedCursor.moveToFirst()) completedCursor.getInt(0) else 0
        completedCursor.close()
        
        return mapOf("total" to total, "completed" to completed)
    }
}

package com.dailyflow.routine.ui

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.dailyflow.routine.MainActivity
import com.dailyflow.routine.data.DatabaseHelper
import com.dailyflow.routine.data.RoutineTask
import com.dailyflow.routine.databinding.FragmentAddTaskBinding

class EditTaskFragment : Fragment() {
    
    private var _binding: FragmentAddTaskBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private var selectedHour: Int = 7
    private var selectedMinute: Int = 0
    private var taskToEdit: RoutineTask? = null
    
    companion object {
        private const val ARG_TASK_ID = "task_id"
        private const val ARG_TASK_TIME = "task_time"
        private const val ARG_TASK_TITLE = "task_title"
        private const val ARG_TASK_DESC = "task_desc"
        
        fun newInstance(task: RoutineTask): EditTaskFragment {
            return EditTaskFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_TASK_ID, task.id)
                    putString(ARG_TASK_TIME, task.time)
                    putString(ARG_TASK_TITLE, task.title)
                    putString(ARG_TASK_DESC, task.description)
                }
            }
        }
    }
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddTaskBinding.inflate(inflater, container, false)
        dbHelper = DatabaseHelper(requireContext())
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Load task data
        arguments?.let { args ->
            val id = args.getLong(ARG_TASK_ID)
            val time = args.getString(ARG_TASK_TIME, "07:00")
            val title = args.getString(ARG_TASK_TITLE, "")
            val desc = args.getString(ARG_TASK_DESC, "")
            
            taskToEdit = RoutineTask(id, time, title, desc)
            
            // Parse time
            val timeParts = time.split(":")
            selectedHour = timeParts[0].toIntOrNull() ?: 7
            selectedMinute = timeParts[1].toIntOrNull() ?: 0
            
            // Set values
            binding.etTime.setText(time)
            binding.etTitle.setText(title)
            binding.etDescription.setText(desc)
        }
        
        // Time picker
        binding.etTime.setOnClickListener {
            showTimePicker()
        }
        
        binding.etTime.isFocusable = false
        binding.etTime.isClickable = true
        
        binding.btnBack.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(RoutineSetupFragment())
        }
        
        binding.btnSave.text = "Update Task"
        binding.btnSave.setOnClickListener {
            updateTask()
        }
    }
    
    private fun showTimePicker() {
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedHour = hourOfDay
                selectedMinute = minute
                updateTimeDisplay()
            },
            selectedHour,
            selectedMinute,
            true
        )
        timePickerDialog.show()
    }
    
    private fun updateTimeDisplay() {
        val timeString = String.format("%02d:%02d", selectedHour, selectedMinute)
        binding.etTime.setText(timeString)
    }
    
    private fun updateTask() {
        val time = binding.etTime.text.toString().trim()
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        
        if (time.isEmpty() || title.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill in time and title", Toast.LENGTH_SHORT).show()
            return
        }
        
        taskToEdit?.let { task ->
            // Cancel old notification
            com.dailyflow.routine.notifications.NotificationScheduler.cancelNotification(
                requireContext(),
                task.id
            )
            
            // Delete old task
            dbHelper.deleteTask(task.id)
            
            // Add updated task
            val updatedTask = RoutineTask(
                time = time,
                title = title,
                description = description
            )
            val newTaskId = dbHelper.addTask(updatedTask)
            
            // Schedule new notification if enabled
            val prefs = requireContext().getSharedPreferences("DailyFlow", android.content.Context.MODE_PRIVATE)
            if (prefs.getBoolean("notifications_enabled", false)) {
                com.dailyflow.routine.notifications.NotificationScheduler.scheduleNotification(
                    requireContext(),
                    updatedTask.copy(id = newTaskId)
                )
            }
            
            Toast.makeText(requireContext(), "Task updated successfully", Toast.LENGTH_SHORT).show()
            (activity as? MainActivity)?.loadFragment(RoutineSetupFragment())
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

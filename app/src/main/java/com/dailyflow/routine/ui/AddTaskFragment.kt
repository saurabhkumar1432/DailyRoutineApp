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
import java.util.*

class AddTaskFragment : Fragment() {
    
    private var _binding: FragmentAddTaskBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private var selectedHour: Int = 7
    private var selectedMinute: Int = 0
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddTaskBinding.inflate(inflater, container, false)
        dbHelper = DatabaseHelper(requireContext())
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Set default time
        updateTimeDisplay()
        
        // Time picker on click
        binding.etTime.setOnClickListener {
            showTimePicker()
        }
        
        binding.etTime.isFocusable = false
        binding.etTime.isClickable = true
        
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        
        binding.btnSave.setOnClickListener {
            saveTask()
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
            true // 24-hour format
        )
        timePickerDialog.show()
    }
    
    private fun updateTimeDisplay() {
        val timeString = String.format("%02d:%02d", selectedHour, selectedMinute)
        binding.etTime.setText(timeString)
    }
    
    private fun saveTask() {
        val time = binding.etTime.text.toString().trim()
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        
        if (time.isEmpty() || title.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill in time and title", Toast.LENGTH_SHORT).show()
            return
        }
        
        val task = RoutineTask(
            time = time,
            title = title,
            description = description
        )
        
        val taskId = dbHelper.addTask(task)
        
        // Schedule notification if enabled
        val prefs = requireContext().getSharedPreferences("DailyFlow", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("notifications_enabled", false)) {
            com.dailyflow.routine.notifications.NotificationScheduler.scheduleNotification(
                requireContext(),
                task.copy(id = taskId)
            )
        }
        
        Toast.makeText(requireContext(), "Task added successfully", Toast.LENGTH_SHORT).show()
        (activity as? MainActivity)?.loadFragment(RoutineSetupFragment())
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

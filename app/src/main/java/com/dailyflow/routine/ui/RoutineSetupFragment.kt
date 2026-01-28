package com.dailyflow.routine.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dailyflow.routine.MainActivity
import com.dailyflow.routine.data.DatabaseHelper
import com.dailyflow.routine.databinding.FragmentRoutineSetupBinding

class RoutineSetupFragment : Fragment() {
    
    private var _binding: FragmentRoutineSetupBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: TaskSetupAdapter
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoutineSetupBinding.inflate(inflater, container, false)
        dbHelper = DatabaseHelper(requireContext())
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        updateUI()
        
        binding.btnBack.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(DashboardFragment(), addToBackStack = false)
        }
        
        binding.btnAddTask.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(AddTaskFragment())
        }
        
        binding.btnSave.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(DashboardFragment(), addToBackStack = false)
        }
        
        // Nav bar
        binding.navToday.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(DashboardFragment(), addToBackStack = false)
        }
        
        binding.navHistory.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(HistoryFragment(), addToBackStack = false)
        }
    }
    
    private fun setupRecyclerView() {
        adapter = TaskSetupAdapter(
            onEditClick = { task ->
                (activity as? MainActivity)?.loadFragment(EditTaskFragment.newInstance(task))
            },
            onDeleteClick = { task ->
                showDeleteConfirmation(task)
            }
        )
        binding.recyclerTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerTasks.adapter = adapter
    }
    
    private fun showDeleteConfirmation(task: com.dailyflow.routine.data.RoutineTask) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete '${task.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                // Cancel notification
                com.dailyflow.routine.notifications.NotificationScheduler.cancelNotification(
                    requireContext(),
                    task.id
                )
                // Delete task
                dbHelper.deleteTask(task.id)
                updateUI()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun updateUI() {
        val tasks = dbHelper.getAllTasks()
        adapter.submitList(tasks)
    }
    
    override fun onResume() {
        super.onResume()
        updateUI()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

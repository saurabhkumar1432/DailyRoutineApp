package com.dailyflow.routine.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dailyflow.routine.MainActivity
import com.dailyflow.routine.data.DatabaseHelper
import com.dailyflow.routine.databinding.FragmentDashboardBinding
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {
    
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: TaskAdapter
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        dbHelper = DatabaseHelper(requireContext())
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        updateUI()
        
        binding.fabAdd.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(AddTaskFragment())
        }
        
        binding.navSetup.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(RoutineSetupFragment(), addToBackStack = false)
        }
        
        binding.navHistory.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(HistoryFragment(), addToBackStack = false)
        }
    }
    
    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onTaskClick = { task ->
                dbHelper.toggleTaskCompletion(task.id, !task.isCompleted)
                updateUI()
            }
        )
        binding.recyclerTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerTasks.adapter = adapter
    }
    
    private fun updateUI() {
        val tasks = dbHelper.getAllTasks()
        adapter.submitList(tasks)
        
        val stats = dbHelper.getCompletionStats()
        val total = stats["total"] ?: 0
        val completed = stats["completed"] ?: 0
        val percentage = if (total > 0) (completed * 100) / total else 0
        
        binding.tvProgress.text = "$percentage% Complete"
        binding.tvStats.text = "$completed of $total habits completed"
        binding.progressBar.progress = percentage
        
        val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
        binding.tvDate.text = dateFormat.format(Date())
        
        // Schedule notifications for all tasks
        val prefs = requireContext().getSharedPreferences("DailyFlow", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("notifications_enabled", false)) {
            com.dailyflow.routine.notifications.NotificationScheduler.scheduleAllTasks(
                requireContext(),
                tasks
            )
        }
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

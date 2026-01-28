package com.dailyflow.routine.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.dailyflow.routine.MainActivity
import com.dailyflow.routine.data.DatabaseHelper
import com.dailyflow.routine.databinding.FragmentHistoryBinding

class HistoryFragment : Fragment() {
    
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        dbHelper = DatabaseHelper(requireContext())
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        updateStats()
        
        binding.btnBack.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(DashboardFragment(), addToBackStack = false)
        }
        
        binding.navToday.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(DashboardFragment(), addToBackStack = false)
        }
        
        binding.navSetup.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(RoutineSetupFragment(), addToBackStack = false)
        }
    }
    
    private fun updateStats() {
        val stats = dbHelper.getCompletionStats()
        val total = stats["total"] ?: 0
        val completed = stats["completed"] ?: 0
        val percentage = if (total > 0) (completed * 100) / total else 0
        
        binding.tvStreak.text = "1"
        binding.tvCompletion.text = "$percentage%"
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.dailyflow.routine.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dailyflow.routine.R
import com.dailyflow.routine.data.RoutineTask
import com.dailyflow.routine.databinding.ItemTaskBinding

class TaskAdapter(
    private val onTaskClick: (RoutineTask) -> Unit
) : ListAdapter<RoutineTask, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: RoutineTask) {
            binding.tvTime.text = task.time
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            
            if (task.isCompleted) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTitle.alpha = 0.5f
                binding.tvDescription.alpha = 0.5f
                binding.btnCheck.setBackgroundResource(R.drawable.checkbox_checked)
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTitle.alpha = 1.0f
                binding.tvDescription.alpha = 1.0f
                binding.btnCheck.setBackgroundResource(R.drawable.checkbox_unchecked)
            }
            
            binding.root.setOnClickListener { onTaskClick(task) }
            binding.btnCheck.setOnClickListener { onTaskClick(task) }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<RoutineTask>() {
        override fun areItemsTheSame(oldItem: RoutineTask, newItem: RoutineTask): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: RoutineTask, newItem: RoutineTask): Boolean {
            return oldItem == newItem
        }
    }
}

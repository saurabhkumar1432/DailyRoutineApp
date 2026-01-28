package com.dailyflow.routine.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dailyflow.routine.data.RoutineTask
import com.dailyflow.routine.databinding.ItemTaskSetupBinding

class TaskSetupAdapter(
    private val onEditClick: (RoutineTask) -> Unit,
    private val onDeleteClick: (RoutineTask) -> Unit
) : ListAdapter<RoutineTask, TaskSetupAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskSetupBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskSetupBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: RoutineTask) {
            binding.tvTime.text = task.time
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            
            binding.btnEdit.setOnClickListener { onEditClick(task) }
            binding.btnDelete.setOnClickListener { onDeleteClick(task) }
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

package com.example.gorevyonetimi.ui

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gorevyonetimi.R
import com.example.gorevyonetimi.data.Task
import com.example.gorevyonetimi.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class TasksAdapter(private val context: Context) : ListAdapter<Task, TasksAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        holder.bind(task)
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task) {
            binding.tvTaskTitle.text = task.title
            binding.tvTaskDesc.text = task.description
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvTaskDate.text = sdf.format(Date(task.date))

            // Color Logic
            val diff = System.currentTimeMillis() - task.date
            val daysDiff = TimeUnit.MILLISECONDS.toDays(diff)

            val colorRes = when {
                daysDiff > 60 -> R.color.task_old_2_months // Red
                daysDiff > 30 -> R.color.task_old_1_month // Yellow
                else -> R.color.task_normal // Green
            }
            
            binding.viewImportance.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, colorRes))

            binding.root.setOnClickListener {
                val intent = Intent(context, TaskDetailActivity::class.java)
                intent.putExtra("TASK_ID", task.id)
                context.startActivity(intent)
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean = oldItem == newItem
    }
}

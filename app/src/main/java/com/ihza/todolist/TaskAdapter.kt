package com.ihza.todolist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ihza.todolist.databinding.ItemTaskBinding

class TaskAdapter(
    private var tasks: List<Task>,
    private val onChecked: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onEdit: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.binding.apply {
            tvTitle.text = task.title
            tvDesc.text = task.desc
            tvDeadline.text = task.deadline

            // Checkbox status
            cbDone.isChecked = task.isDone

            // Checkbox event
            cbDone.setOnCheckedChangeListener(null)
            cbDone.isChecked = task.isDone

            cbDone.setOnCheckedChangeListener { _, isChecked ->
                task.isDone = isChecked
                onChecked(task)
            }

            // Tombol Delete
            btnDelete.setOnClickListener {
                onDelete(task)
            }

            // Tombol Edit
            btnEdit.setOnClickListener {
                onEdit(task)
            }
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun updateList(newList: List<Task>) {
        tasks = newList
        notifyDataSetChanged()
    }
}

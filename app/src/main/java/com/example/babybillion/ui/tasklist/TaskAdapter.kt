package com.example.babybillion.ui.tasklist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.babybillion.R
import com.example.babybillion.model.Task

class TaskAdapter(
    private val onToggleDone: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onEdit: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(old: Task, new: Task) = old.id == new.id
            override fun areContentsTheSame(old: Task, new: Task) = old == new
        }
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.item_title)
        val desc: TextView = view.findViewById(R.id.item_desc)
        val doneCheck: CheckBox = view.findViewById(R.id.item_done)
        val deleteBtn: ImageButton = view.findViewById(R.id.item_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val task = getItem(position)
        holder.title.text = task.title
        holder.desc.text = task.description ?: ""
        holder.doneCheck.isChecked = task.isDone

        holder.doneCheck.setOnCheckedChangeListener(null)
        holder.doneCheck.setOnCheckedChangeListener { _, _ ->
            onToggleDone(task)
        }

        holder.deleteBtn.setOnClickListener { onDelete(task) }
        holder.itemView.setOnClickListener { onEdit(task) }
    }
}

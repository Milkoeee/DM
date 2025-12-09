package com.emile.DM.list

import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.DiffUtil
import android.view.View
import android.view.ViewGroup
import android.view.LayoutInflater
import android.widget.ImageButton
import com.emile.DM.R
import android.widget.TextView

object TasksListCallback : DiffUtil.ItemCallback<Task>() {
    override fun areItemsTheSame(oldTask: Task, newTask: Task) : Boolean {
        return oldTask.id == newTask.id;
    }

    override fun areContentsTheSame(oldTask: Task, newTask: Task) : Boolean {
        return oldTask == newTask;
    }
}
class TaskListAdapter : ListAdapter<Task, TaskListAdapter.TaskViewHolder>(TasksListCallback) {

    var onClickDelete : (Task) -> Unit = {};
    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView = itemView.findViewById<TextView>(R.id.task_title);
        fun bind(task: Task) {
            // on affichera les données ici
            val text = "Task id : " + task.id + ", Title : " + task.title + "\nDescription : " + task.description;
            textView.text = text;
            val deleteButton = itemView.findViewById<ImageButton>(R.id.imageButton)
            deleteButton.setOnClickListener {onClickDelete(task)}
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(itemView);
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(currentList[position]);
    }
}
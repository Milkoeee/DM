package com.emile.DM.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.emile.DM.R
import com.google.android.material.floatingactionbutton.FloatingActionButton

class TaskListFragment : Fragment() {
    private var taskList = //listOf("A", "BB", "CCC")
        listOf(Task(1, "A", "Test"), Task(2, "BB"), Task(3, "CCC"))
    private val adapter = TaskListAdapter();

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_task_list, container, false)
        adapter.submitList(taskList);
        return rootView;
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView);
        val button = view.findViewById<FloatingActionButton>(R.id.floatingActionButton)
        button.setOnClickListener{addTask()}
        recyclerView.adapter = adapter;
    }

    fun addTask() {
        // Instanciation d'un objet task avec des données préremplies:
        val newTask = Task(id = taskList.size + 1, title = "Task ${taskList.size + 1}")
        taskList = taskList + newTask
        refreshAdapter();
    }

    fun refreshAdapter() {
        adapter.submitList(taskList);
        adapter.notifyDataSetChanged()
    }
}
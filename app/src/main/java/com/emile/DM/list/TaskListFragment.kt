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
        mutableListOf(Task(1, "A", "Test"), Task(2, "BB"), Task(3, "CCC"))
    private val adapter = TaskListAdapter();
    private var maxId = taskList.size;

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
        adapter.onClickDelete = {task ->
            taskList.remove(task);
            refreshAdapter();
        }

        recyclerView.adapter = adapter;
    }

    fun addTask() {
        // Instanciation d'un objet task avec des données préremplies:
        val newTask = Task(id = ++maxId, title = "Task ${maxId}")
        taskList.add(newTask)
        refreshAdapter();
    }

    fun refreshAdapter() {
        adapter.submitList(taskList);
        adapter.notifyDataSetChanged()
    }
}
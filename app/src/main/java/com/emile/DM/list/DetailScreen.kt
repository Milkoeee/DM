package com.emile.DM.list

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun DetailScreen(task: Task) {
    Text("Title : " + task.title)
    Text("Description : " + task.description)
}
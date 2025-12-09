package com.emile.DM

import android.os.Bundle
import com.emile.DM.list.Task
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emile.DM.ui.theme.DM_EmileTheme
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch

class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DM_EmileTheme {
                Scaffold( modifier = Modifier.fillMaxSize() ) { innerPadding ->
                    ListScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(modifier: Modifier = Modifier) {
    var items by remember { mutableStateOf(List(100) { Task(it, title = "Task #$it") }) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Test") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val newItem = Task(id = items.size, title = "Item #${items.size}")
                items = items + newItem
                coroutineScope.launch {
                    listState.animateScrollToItem(items.size - 1)
                }
            }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
            }
        }
    )  { innerPadding ->
        LazyColumn (modifier = modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            state = listState){
            items(items) { task ->
                Column {
                    Row (horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = task.title)
                            Text(text = task.description)
                        }
                        IconButton(onClick = { items = items - task
                            }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListPreview() {
    DM_EmileTheme {
        ListScreen()
    }
}
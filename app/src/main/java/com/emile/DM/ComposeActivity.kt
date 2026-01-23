package com.emile.DM

import android.annotation.SuppressLint
import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.GregorianCalendar
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.emile.DM.data.Api
import com.emile.DM.data.User
import com.emile.DM.ui.theme.DM_EmileTheme
import com.emile.DM.list.ListScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import coil3.compose.AsyncImage
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.emile.DM.data.ImageAPI
import com.emile.DM.data.ImageAPI.TOKEN
import com.emile.DM.data.Page
import com.emile.DM.list.DetailScreen
import com.emile.DM.list.Task
import kotlinx.datetime.*
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.text.DateFormatSymbols;
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.collections.*

class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DM_EmileTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {padding ->
                    App()
                }
            }
        }
    }
}

@Serializable
data class MonthScreen(val month: YearMonth) : NavKey

@Serializable
data class DetailScreen(val date: LocalDate) : NavKey

var monthsData = mutableMapOf<YearMonth, ArrayList<String>>()




@Preview(showBackground = true)
@Composable
fun ListPreview() {
    DM_EmileTheme {
        App()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    var showLegacy by remember { mutableStateOf(false) }
    if (showLegacy) {
        LegacyApp(onBackToCalendar = { showLegacy = false })
    } else {
        CalendarApp(onGoLegacy = { showLegacy = true })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegacyApp(onBackToCalendar: () -> Unit) {
    val context = LocalContext.current
    var user: User? by remember { mutableStateOf(null) }
    LaunchedEffect(Unit) { // ici on est dans un scope "suspend"
        user = Api.userWebService.fetchUser().body()!!
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackToCalendar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to new app"
                        )
                    }
                },
                title = { Text(user?.name ?: "") },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        context.startActivity(intent)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "go to classic app"
                        )
                    }
                })

        }
    ) { innerPadding ->
        ListScreen(
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun CalendarApp(onGoLegacy: () -> Unit) {
    val backStack = rememberNavBackStack(MonthScreen(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.yearMonth))

    Box(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            entryProvider = entryProvider {
                entry<MonthScreen> { MonthlyScreen(
                    month = it.month,
                    onNavBack = { backStack[backStack.lastIndex] =
                        MonthScreen(it.month.minus(1, DateTimeUnit.MONTH)) },
                    onNavForward = {backStack[backStack.lastIndex] =
                        MonthScreen(it.month.plus(1, DateTimeUnit.MONTH)) },
                    onClickDetail = { dayIndex -> 
                        val date = LocalDate(it.month.year, it.month.month, dayIndex + 1)
                        backStack.add(DetailScreen(date))
                    }
                )}
                entry<DetailScreen> { DetailsScreen(it.date, onNavBack = { backStack.removeAt(backStack.lastIndex) })}
            }
        )

        FloatingActionButton(
            onClick = onGoLegacy,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Open old version"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyScreen(month: YearMonth, onNavBack:()-> Unit, onNavForward:()-> Unit, onClickDetail:(Int)-> Unit) {

    var thumbnailsLinks = arrayListOf<String>()
    var isLoading by remember { mutableStateOf(true) }
    var percentage by remember {  mutableStateOf(0)}

    if (!monthsData.containsKey(month)) {
        LaunchedEffect(Unit) { // ici on est dans un scope "suspend"
            try {
                val l = monthDays(month.year, month.month)
                for (i in 1..l) {
                    val date = LocalDate(month.year, month.month, i)
                    try {
                        thumbnailsLinks.add(
                            ImageAPI.pageWebService.fetchPage(
                                date.year,
                                twoDigits(date.month.number),
                                twoDigits(date.day)
                            )
                                .get("image")?.jsonObject?.get("thumbnail")?.jsonObject?.get("source")?.jsonPrimitive?.content!!
                        )
                        Log.d("pages", thumbnailsLinks[i - 1])
                        Log.d("pages", i.toString())
                    } catch (e: Exception) {
                        thumbnailsLinks.add("")
                    }
                    percentage = i * 100 / l
                }
            } catch (e: Exception) {
                Log.e("Pages", "Error fetching page: ${e.message}")
            } finally {
                monthsData.put(month, thumbnailsLinks)
                isLoading = false
            }
        }
    }
    else {
        thumbnailsLinks = monthsData[month]!!
        isLoading = false
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onNavBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous month"
                        )
                    }
                },
                title = { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(capitalizeMonth(month.month) + " " + month.year)
                }},
                actions = {
                    IconButton(onClick = onNavForward ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next month"
                        )
                    }
                })

        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column() {
                    Text("Loading...", textAlign = TextAlign.Center)
                    Text(percentage.toString() + "%", textAlign = TextAlign.Center)
                }
            }
        } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(3),
                    verticalItemSpacing = 4.dp,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = {
                        items(monthDays(month.year, month.month)) { index ->
                            Column(modifier = Modifier.clickable(onClick = { onClickDetail(index) })) {
                                Text(text = index.plus(1).toString())
                                val data = thumbnailsLinks[index]
                                Log.d("source", data)
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(data)
                                            .httpHeaders(
                                                NetworkHeaders.Builder()
                                                    .add("User-Agent", "Mozilla/5.0")
                                                    .add("Authorization", "Bearer $TOKEN").build()
                                            )
                                            .build(),
                                        error = painterResource(R.drawable.ic_launcher_foreground),
                                        placeholder = painterResource(R.drawable.ic_launcher_foreground),
                                        contentDescription = "photo",
                                        modifier = Modifier.fillMaxWidth(),
                                        onError = {
                                            Log.e("source", it.toString())
                                            Log.e("source", it.result.throwable.toString())
                                        }
                                    )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                )
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(date: LocalDate, onNavBack:()-> Unit) {

    var page: JsonObject? by remember { mutableStateOf(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) { // ici on est dans un scope "suspend"
        try {
            page = ImageAPI.pageWebService.fetchPage(date.year, twoDigits(date.month.number), twoDigits(date.day))
            page?.let {
                Log.d("Page", it.get("image")?.jsonObject?.get("title")?.jsonPrimitive?.content ?: "No title")
            }
        } catch (e: Exception) {
            Log.e("Page", "Error fetching page: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onNavBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to calendar"
                        )
                    }
                },
                title = { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(date.day.toString() + " " + capitalizeMonth(date.month) + " " + date.year)
                }
                })

        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading...")
            }
        } else {
            page?.let {
                Column(modifier = Modifier.padding(innerPadding)) {
                    val data = it.get("image")?.jsonObject?.get("image")?.jsonObject?.get("source")?.jsonPrimitive?.content
                    val desc = it.get("image")?.jsonObject?.get("description")?.jsonObject?.get("text")?.jsonPrimitive?.content!!
                    Log.d("source", data ?: "No image")
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(data)
                            .httpHeaders(NetworkHeaders.Builder().add("User-Agent", "Mozilla/5.0").add("Authorization", "Bearer $TOKEN").build())
                            .build(),
                        error = painterResource(R.drawable.ic_launcher_background),
                        placeholder = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "photo",
                        modifier = Modifier.fillMaxWidth(),
                        onError = {
                            Log.e("source", it.toString())
                            Log.e("source", it.result.throwable.toString())
                        }
                    )
                    // Display your content here when page is loaded
                    Text(text = desc, textAlign = TextAlign.Center)
                }

            } ?: run {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Failed to load data")
                }
            }
        }
    }
}

fun capitalizeMonth(month: Month): String {
    return month.name.take(1) + month.name.takeLast(month.name.length-1).lowercase();
}

fun monthDays(year: Int, month: Month): Int {
    val start = LocalDate(year, month, 1)
    val end = start.plus(1, DateTimeUnit.MONTH)
    return start.until(end, DateTimeUnit.DAY).toInt()
}

fun twoDigits(int: Int): String {
    return String.format("%02d", int);
}

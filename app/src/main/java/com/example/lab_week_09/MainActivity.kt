@file:OptIn(kotlin.ExperimentalStdlibApi::class)

package com.example.lab_week_09

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.lab_week_09.ui.theme.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.adapter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class Student(val name: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LAB_WEEK_09Theme {
                val nav = rememberNavController()
                App(nav)
            }
        }
    }
}

@Composable
fun App(nav: NavHostController) {
    NavHost(nav, startDestination = "home") {
        composable("home") {
            HomeScreen { json ->
                nav.navigate("result?data=$json")
            }
        }
        composable(
            route = "result?data={data}",
            arguments = listOf(navArgument("data") { type = NavType.StringType })
        ) {
            val jsonData = it.arguments?.getString("data") ?: ""
            ResultScreen(jsonData)
        }
    }
}

@Composable
fun HomeScreen(navigate: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    val studentList = remember {
        mutableStateListOf(
            Student("Tanu"),
            Student("Tina"),
            Student("Tono")
        )
    }

    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val adapter = moshi.adapter<List<Student>>()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnBackgroundTitleText(stringResource(id = R.string.enter_item))

        TextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row {
            PrimaryTextButton(stringResource(id = R.string.button_click)) {
                if (input.isNotBlank()) {
                    studentList.add(Student(input))
                    input = ""
                }
            }

            PrimaryTextButton(stringResource(id = R.string.button_navigate)) {
                val json = adapter.toJson(studentList.toList())
                navigate(json)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(horizontalAlignment = Alignment.CenterHorizontally) {
            items(studentList) { student ->
                OnBackgroundItemText(student.name)
            }
        }
    }
}

@Composable
fun ResultScreen(jsonData: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = jsonData,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

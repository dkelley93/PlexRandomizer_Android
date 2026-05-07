package com.kelley.plexrandomizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kelley.plexrandomizer.ui.theme.BackgroundBlue
import com.kelley.plexrandomizer.ui.theme.ButtonOutlineColor
import com.kelley.plexrandomizer.ui.theme.PlexRandomizerTheme
import com.kelley.plexrandomizer.ui.theme.White
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlexRandomizerTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppView()
                }
            }
        }
    }
}

private suspend fun fetchGenres(): Result<List<String>> {
    return withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("${BuildConfig.PLEX_API_HOST}/genres")
            val connection = (url.openConnection() as HttpURLConnection)
            try {
                connection.requestMethod = "GET"
                connection.setRequestProperty("X-API-Key", BuildConfig.PLEX_API_KEY)
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000

                val responseCode = connection.responseCode
                val inputStream = if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream ?: connection.inputStream
                }

                val body = inputStream.bufferedReader().use { it.readText() }
                if (responseCode !in 200..299) {
                    throw IllegalStateException("HTTP $responseCode: $body")
                }

                val array = JSONArray(body)
                List(array.length()) { index -> array.getString(index) }
            } finally {
                connection.disconnect()
            }
        }
    }
}

@Composable
fun AppView() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var genreExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedValue by rememberSaveable { mutableIntStateOf(1) }
    var selectedGenre by rememberSaveable { mutableStateOf("Any") }
    var results by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val defaultGenres = remember {
        listOf(
            "Any",
            "Action",
            "Adventure",
            "Animation",
            "Comedy",
            "Crime",
            "Drama",
            "Family",
            "Fantasy",
            "History",
            "Horror",
            "Musical",
            "Mystery",
            "Science Fiction",
            "Sport",
            "Thriller",
            "War",
            "Western"
        )
    }
    var genres by remember { mutableStateOf(defaultGenres) }

    LaunchedEffect(Unit) {
        fetchGenres()
            .onSuccess { serverGenres ->
                val normalized = serverGenres
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                val newGenres = listOf("Any") + normalized.filter { it != "Any" }
                genres = if (newGenres.size > 1) newGenres else defaultGenres
                if (selectedGenre !in genres) {
                    selectedGenre = "Any"
                }
            }
            .onFailure {
                genres = defaultGenres
            }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBlue),
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_background), //
            contentDescription = "Background Image",
            contentScale = ContentScale.FillBounds, // Scales the image to fill the bounds of the Box
            modifier = Modifier.matchParentSize() // Makes the image match the size of the parent Box
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        border = BorderStroke(2.dp, ButtonOutlineColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = White
                        )
                    ) {
                        Text(text = selectedValue.toString())
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        (1..10).forEach { value ->
                            DropdownMenuItem(
                                text = { Text(text = value.toString()) },
                                onClick = {
                                    selectedValue = value
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box {
                    OutlinedButton(
                        onClick = { genreExpanded = true },
                        border = BorderStroke(2.dp, ButtonOutlineColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = White
                        )
                    ) {
                        Text(text = selectedGenre)
                    }

                    DropdownMenu(
                        expanded = genreExpanded,
                        onDismissRequest = { genreExpanded = false }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            genres.forEach { value ->
                                DropdownMenuItem(
                                    text = { Text(text = value) },
                                    onClick = {
                                        selectedGenre = value
                                        genreExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                OutlinedButton(
                    onClick = {
                        coroutineScope.launch {
                            isLoading = true
                            errorMessage = null
                            results = emptyList()

                            val fetchResult = fetchRandomizedItems(fileCount = selectedValue, genre = selectedGenre)
                            fetchResult
                                .onSuccess { items ->
                                    results = items
                                }
                                .onFailure { t ->
                                    errorMessage = t.message ?: "Request failed"
                                }

                            isLoading = false
                        }
                    },
                    border = BorderStroke(2.dp, ButtonOutlineColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = White
                    )
                ) {
                    Text(text = "Randomize")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                when {
                    isLoading -> {
                        Text(
                            text = "Loading...",
                            color = White,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    errorMessage != null -> {
                        Text(
                            text = "Error: $errorMessage",
                            color = White,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    results.isNotEmpty() -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(results) { item ->
                                Text(
                                    text = item,
                                    color = White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


private suspend fun fetchRandomizedItems(fileCount: Int, genre: String): Result<List<String>> {
    return withContext(Dispatchers.IO) {
        runCatching {

            var urlString = "${BuildConfig.PLEX_API_HOST}/randomize?file_count=$fileCount"
            if (genre != "Any") {
                urlString += "&genre=$genre"
            }

            val url = URL(urlString)
            val connection = (url.openConnection() as HttpURLConnection)
            try {
                connection.requestMethod = "GET"
                connection.setRequestProperty("X-API-Key", BuildConfig.PLEX_API_KEY)
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000

                val responseCode = connection.responseCode
                val inputStream = if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream ?: connection.inputStream
                }

                val body = inputStream.bufferedReader().use { it.readText() }
                if (responseCode !in 200..299) {
                    throw IllegalStateException("HTTP $responseCode: $body")
                }

                val array = JSONArray(body)
                List(array.length()) { index -> array.getString(index) }
            } finally {
                connection.disconnect()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    PlexRandomizerTheme {
        AppView()
    }
}
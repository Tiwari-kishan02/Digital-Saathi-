package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.FeedbackDialog
import com.digitalsaathi.app.ui.theme.AccentOrange
import com.digitalsaathi.app.ui.theme.PrimaryBlue
import kotlinx.coroutines.launch

/** A fake search result shown after the student "searches". */
private data class SearchResult(val title: String, val url: String)

private val FAKE_RESULTS = listOf(
    SearchResult("Rivers of India — Facts for Students", "www.kidsgeo.example"),
    SearchResult("List of Major Rivers | LearnEasy", "www.learneasy.example"),
    SearchResult("India River Map and Guide", "www.indiamaps.example")
)

/** The guided steps a student completes in the simulated browser. */
private enum class InternetStep { TYPE_SEARCH, TAP_SEARCH, PICK_RESULT, DONE }

/**
 * Module 7: Internet Basics.
 * Short lesson on the internet, browsers, websites, and search engines,
 * then a simulated search: the student types a query into a fake search
 * bar, taps Search, and picks a result — practicing the CEP brief's
 * "searching for information" objective safely, with no real internet
 * access required.
 */
@Composable
fun InternetBasicsScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var step by remember { mutableStateOf(InternetStep.TYPE_SEARCH) }
    var query by remember { mutableStateOf("") }
    var showResults by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val progressPercent = when (step) {
        InternetStep.TYPE_SEARCH -> 0
        InternetStep.TAP_SEARCH -> 33
        InternetStep.PICK_RESULT -> 66
        InternetStep.DONE -> 100
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Internet Basics", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "What is the internet?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "The internet connects computers all over " +
                                "the world so we can find information and " +
                                "talk to people. A browser is the app you " +
                                "use to visit websites. A search engine, " +
                                "like Google, helps you find information by " +
                                "typing what you want to know. Let's try a " +
                                "safe, simulated search!",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val instruction = when (step) {
                InternetStep.TYPE_SEARCH -> "Type 'rivers of India' in the search box below."
                InternetStep.TAP_SEARCH -> "Tap the 🔍 Search button."
                InternetStep.PICK_RESULT -> "Tap on any search result to open it."
                InternetStep.DONE -> "You've completed a safe web search!"
            }
            Text(text = instruction, fontWeight = FontWeight.Bold, fontSize = 15.sp)

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated browser
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { newValue ->
                            query = newValue
                            if (step == InternetStep.TYPE_SEARCH && newValue.isNotBlank()) {
                                feedback = true to "Good! Now tap Search."
                                step = InternetStep.TAP_SEARCH
                            }
                        },
                        placeholder = { Text("Search...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (step == InternetStep.TAP_SEARCH && query.isNotBlank()) {
                                showResults = true
                                feedback = true to "Here are your search results!"
                                step = InternetStep.PICK_RESULT
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = PrimaryBlue)
                    }
                }

                if (showResults) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn {
                        items(FAKE_RESULTS) { result ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (step == InternetStep.PICK_RESULT)
                                            PrimaryBlue.copy(alpha = 0.05f)
                                        else Color.Transparent
                                    )
                                    .clickable(enabled = step == InternetStep.PICK_RESULT) {
                                        feedback = true to "Nice! You opened a search result."
                                        step = InternetStep.DONE
                                    }
                            ) {
                                Text(
                                    text = result.title,
                                    color = PrimaryBlue,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                )
                                Text(
                                    text = result.url,
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (step == InternetStep.DONE) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🌐🎉", fontSize = 40.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Great job searching the web safely!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            AppProgressBar(percent = progressPercent)
        }

        Button(
            onClick = {
                scope.launch {
                    progressRepository.markModuleComplete(
                        module = ModuleId.INTERNET_BASICS,
                        xpReward = 20
                    )
                }
                onBackClick()
            },
            enabled = step == InternetStep.DONE,
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp)
        ) {
            Text(text = "Mark Module Complete", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    feedback?.let { (isSuccess, message) ->
        FeedbackDialog(
            isSuccess = isSuccess,
            message = message,
            onDismiss = { feedback = null }
        )
    }
}

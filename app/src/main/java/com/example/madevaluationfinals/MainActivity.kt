package com.example.madevaluationfinals

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.madevaluationfinals.data.UserViewModel
import com.example.madevaluationfinals.ui.theme.MADEvaluationFinalsTheme
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MADEvaluationFinalsTheme {
                var currentTab by remember { mutableStateOf(0) }
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label = { Text("Firebase") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                icon = { Icon(Icons.Default.List, contentDescription = null) },
                                label = { Text("Room & API") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            0 -> FirebaseTestScreen()
                            1 -> RoomApiTestScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirebaseTestScreen() {
    var firebaseData by remember { mutableStateOf("Fetching...") }
    var inputText by remember { mutableStateOf("") }
    val database = Firebase.database
    val myRef = database.getReference("test_message")

    LaunchedEffect(Unit) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                firebaseData = snapshot.getValue(String::class.java) ?: "No data found"
            }
            override fun onCancelled(error: DatabaseError) {
                firebaseData = "Error: ${error.message}"
            }
        }
        myRef.addValueEventListener(listener)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Firebase Live Data:", style = MaterialTheme.typography.headlineSmall)
        Text(text = firebaseData, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        TextField(value = inputText, onValueChange = { inputText = it }, label = { Text("Enter message") })
        Button(onClick = { myRef.setValue(inputText); inputText = "" }, modifier = Modifier.padding(top = 16.dp)) {
            Text("Send to Firebase")
        }
    }
}

@Composable
fun RoomApiTestScreen(userViewModel: UserViewModel = viewModel()) {
    val users by userViewModel.allUsers.collectAsState(initial = emptyList())
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Local Room Database", style = MaterialTheme.typography.headlineSmall)
        
        // Input fields for local storage
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = { userViewModel.addUser(name, email); name = ""; email = "" }) {
                Text("Add Local")
            }
            Button(onClick = { userViewModel.refreshUsers() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                Text("Fetch API")
            }
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        Text(text = "Stored Users (${users.size}):", style = MaterialTheme.typography.titleMedium)
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(users) { user ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = user.name, style = MaterialTheme.typography.bodyLarge)
                        Text(text = user.email, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
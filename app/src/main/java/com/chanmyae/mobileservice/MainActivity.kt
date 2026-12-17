package com.chanmyae.mobileservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Dashboard() }
    }
}

@Composable
fun Dashboard() {
    val blue = Color(0xFF0756B5)
    var page by remember { mutableStateOf("Dashboard") }
    val sections = listOf(
        "Phone Sales", "Phone Repair", "Accessories Sales",
        "Expenses", "Daily Reports", "Monthly Reports"
    )
    MaterialTheme {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFF2F6FC))
                .padding(16.dp)
        ) {
            Text("CHAN MYAE", color = blue, fontSize = 27.sp,
                fontWeight = FontWeight.Bold)
            Text("MOBILE SERVICE", color = blue, fontSize = 18.sp)
            Text("09693839067", color = Color.DarkGray)
            Spacer(Modifier.height(20.dp))
            Text(page, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (page == "Dashboard") {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sections) { item ->
                        Button(
                            onClick = { page = item },
                            modifier = Modifier.height(100.dp).fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = blue
                            )
                        ) { Text(item) }
                    }
                }
            } else {
                Text("Coming soon", modifier = Modifier.padding(16.dp))
                Button(onClick = { page = "Dashboard" }) {
                    Text("Back to Dashboard")
                }
            }
        }
    }
}

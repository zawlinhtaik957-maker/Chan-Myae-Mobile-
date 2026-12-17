package com.chanmyae.mobileservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF0756C9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Dashboard()
            }
        }
    }
}

@Composable
fun Dashboard() {
    var page by remember { mutableStateOf("Dashboard") }

    val items = listOf(
        "Phone Sales", "Phone Repair",
        "Accessories", "Expenses",
        "Daily Reports", "Monthly Reports"
    )

    Column(
        Modifier.fillMaxSize().background(Color(0xFFF2F6FC)).padding(16.dp)
    ) {
        Text(
            "CHAN MYAE",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Blue
        )
        Text("MOBILE SERVICE", color = Color.DarkGray)
        Spacer(Modifier.height(20.dp))

        Text(page, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(15.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items.size) { index ->
                Card(
                    modifier = Modifier
                        .height(115.dp)
                        .clickable { page = items[index] },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        Modifier.fillMaxSize().padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            items[index],
                            color = Blue,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Contact: 09693839067", color = Blue)
    }
}

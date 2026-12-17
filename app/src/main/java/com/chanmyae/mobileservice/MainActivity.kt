package com.chanmyae.mobileservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChanMyaeApp() }
    }
}

private val BrandBlue = Color(0xFF0756B5)

@Composable
fun ChanMyaeApp() {
    var page by remember { mutableStateOf("Dashboard") }
    val sections = listOf(
        "Phone Sales", "Phone Repair", "Accessories Sales",
        "Expenses", "Daily Reports", "Monthly Reports"
    )
    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.chan_myae_background),
                contentDescription = "CHAN MYAE mobile service background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(Modifier.fillMaxSize().background(Color(0x99002D78)))
            Column(
                Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    "CHAN MYAE MOBILE SERVICE",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text("09693839067", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(18.dp))
                if (page == "Dashboard") {
                    Text("Dashboard", color = Color.White, fontSize = 25.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sections) { item ->
                            Card(
                                onClick = { page = item },
                                modifier = Modifier.height(112.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xEFFFFFFF)
                                )
                            ) {
                                Box(Modifier.fillMaxSize().padding(12.dp),
                                    contentAlignment = Alignment.Center) {
                                    Text(item, color = Color(0xFF082A70),
                                        fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                }
                            }
                        }
                    }
                } else {
                    Text(page, color = Color.White, fontSize = 25.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xEFFFFFFF))
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text("$page screen", color = Color(0xFF082A70),
                                fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("This section will be connected to saved business records in the next update.",
                                color = Color.DarkGray)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { page = "Dashboard" }) {
                                Text("Back to Dashboard")
                            }
                        }
                    }
                }
                Text("Your Trusted Mobile Service", color = Color.White,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
            }
        }
    }
}

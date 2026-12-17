
package com.chanmyae.mobileservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BrandBlue = Color(0xFF0756B5)
private val LightBlue = Color(0xFFEAF3FF)
private val Gold = Color(0xFFFFC642)
private val DarkText = Color(0xFF172B4D)

data class BusinessRecord(
    val type: String,
    val title: String,
    val detail: String,
    val amount: Double,
    val cost: Double,
    val date: String,
    val status: String = ""
)

class MainActivity : ComponentActivity() {

    private val records = mutableStateListOf<BusinessRecord>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadRecords()

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = BrandBlue,
                    secondary = Gold,
                    background = Color.White,
                    surface = Color.White
                )
            ) {
                AppScreen(
                    records = records,
                    onSave = { record ->
                        records.add(record)
                        saveRecords()
                    },
                    onUpdate = {
                        saveRecords()
                    }
                )
            }
        }
    }

    private fun loadRecords() {
        val prefs = getSharedPreferences("business_data", MODE_PRIVATE)
        val json = prefs.getString("records", "[]") ?: "[]"

        try {
            val array = JSONArray(json)
            records.clear()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                records.add(
                    BusinessRecord(
                        type = item.optString("type"),
                        title = item.optString("title"),
                        detail = item.optString("detail"),
                        amount = item.optDouble("amount"),
                        cost = item.optDouble("cost"),
                        date = item.optString("date"),
                        status = item.optString("status")
                    )
                )
            }
        } catch (_: Exception) {
            records.clear()
        }
    }

    private fun saveRecords() {
        val array = JSONArray()

        records.forEach { record ->
            val item = JSONObject()
            item.put("type", record.type)
            item.put("title", record.title)
            item.put("detail", record.detail)
            item.put("amount", record.amount)
            item.put("cost", record.cost)
            item.put("date", record.date)
            item.put("status", record.status)
            array.put(item)
        }

        getSharedPreferences("business_data", MODE_PRIVATE)
            .edit()
            .putString("records", array.toString())
            .apply()
    }
}

@Composable
fun AppScreen(
    records: MutableList<BusinessRecord>,
    onSave: (BusinessRecord) -> Unit,
    onUpdate: () -> Unit
) {
    var page by remember { mutableStateOf("Dashboard") }

    when (page) {
        "Dashboard" -> DashboardScreen { page = it }

        "Phone Sales" -> EntryScreen(
            title = "Phone Sales",
            fields = listOf("Phone Model", "IMEI", "Selling Price", "Purchase Cost"),
            onBack = { page = "Dashboard" },
            onSave = { values ->
                onSave(
                    BusinessRecord(
                        "Phone Sales",
                        values[0],
                        "IMEI: ${values[1]}",
                        values[2].toDoubleOrNull() ?: 0.0,
                        values[3].toDoubleOrNull() ?: 0.0,
                        today()
                    )
                )
                page = "Dashboard"
            }
        )

        "Phone Repair" -> EntryScreen(
            title = "Phone Repair",
            fields = listOf(
                "Customer Name",
                "Phone Number",
                "Phone Model",
                "IMEI 1",
                "IMEI 2",
                "Problem Description",
                "Repair Fee"
            ),
            onBack = { page = "Dashboard" },
            onSave = { values ->
                onSave(
                    BusinessRecord(
                        "Phone Repair",
                        values[2],
                        "Customer: ${values[0]} | Phone: ${values[1]} | IMEI 1: ${values[3]} | IMEI 2: ${values[4]} | Problem: ${values[5]}",
                        values[6].toDoubleOrNull() ?: 0.0,
                        0.0,
                        today(),
                        "Received"
                    )
                )
                page = "Dashboard"
            }
        )

        "Accessories Sales" -> EntryScreen(
            title = "Accessories Sales",
            fields = listOf(
                "Accessory Name",
                "Quantity",
                "Selling Price",
                "Purchase Cost"
            ),
            onBack = { page = "Dashboard" },
            onSave = { values ->
                onSave(
                    BusinessRecord(
                        "Accessories Sales",
                        values[0],
                        "Quantity: ${values[1]}",
                        values[2].toDoubleOrNull() ?: 0.0,
                        values[3].toDoubleOrNull() ?: 0.0,
                        today()
                    )
                )
                page = "Dashboard"
            }
        )

        "Expenses" -> EntryScreen(
            title = "Expenses",
            fields = listOf("Expense Description", "Amount"),
            onBack = { page = "Dashboard" },
            onSave = { values ->
                onSave(
                    BusinessRecord(
                        "Expenses",
                        values[0],
                        values[0],
                        0.0,
                        values[1].toDoubleOrNull() ?: 0.0,
                        today()
                    )
                )
                page = "Dashboard"
            }
        )

        "Repair Records" -> RepairRecordsScreen(
            records = records,
            onBack = { page = "Dashboard" },
            onUpdate = onUpdate
        )

        "Daily Reports" -> ReportScreen(
            title = "Daily Reports",
            records = records,
            filter = today(),
            onBack = { page = "Dashboard" }
        )

        "Monthly Reports" -> ReportScreen(
            title = "Monthly Reports",
            records = records,
            filter = today().take(7),
            onBack = { page = "Dashboard" }
        )
    }
}

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(R.drawable.chan_myae_background),
            contentDescription = "CHAN MYAE Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.18f))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(25.dp))

            Text(
                "CHAN MYAE",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "MOBILE SERVICE",
                color = Gold,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "09693839067",
                color = Color.White,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(30.dp))

            val buttons = listOf(
                "Phone Sales",
                "Phone Repair",
                "Accessories Sales",
                "Expenses",
                "Repair Records",
                "Daily Reports",
                "Monthly Reports"
            )

            buttons.forEach { name ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.96f)
                    ),
                    elevation = CardDefaults.cardElevation(5.dp)
                ) {
                    Button(
                        onClick = { onNavigate(name) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = BrandBlue
                        )
                    ) {
                        Text(
                            name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(25.dp))
            Text(
                "CHAN MYAE MOBILE SERVICE",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EntryScreen(
    title: String,
    fields: List<String>,
    onBack: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val values = remember {
        mutableStateListOf<String>().apply {
            repeat(fields.size) { add("") }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlue)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        TopBar(title, onBack)

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(5.dp)
        ) {
            Column(Modifier.padding(18.dp)) {

                fields.forEachIndexed { index, label ->
                    Text(
                        label,
                        color = DarkText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(5.dp))

                    OutlinedTextField(
                        value = values[index],
                        onValueChange = { values[index] = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkText,
                            unfocusedTextColor = DarkText,
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Spacer(Modifier.height(13.dp))
                }

                Button(
                    onClick = { onSave(values.toList()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandBlue
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "SAVE",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RepairRecordsScreen(
    records: MutableList<BusinessRecord>,
    onBack: () -> Unit,
    onUpdate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlue)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TopBar("Repair Records", onBack)

        val repairRecords = records.filter {
            it.type == "Phone Repair"
        }

        if (repairRecords.isEmpty()) {
            Text(
                "No repair records",
                color = DarkText,
                modifier = Modifier.padding(20.dp)
            )
        }

        repairRecords.forEach { record ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        record.title,
                        color = BrandBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(record.detail, color = DarkText)
                    Text(
                        "Repair Fee: ${money(record.amount)}",
                        color = DarkText
                    )
                    Text(
                        "Date: ${record.date}",
                        color = DarkText
                    )

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val index = records.indexOf(record)
                            if (index >= 0) {
                                val nextStatus = when (record.status) {
                                    "Received" -> "In Progress"
                                    "In Progress" -> "Done"
                                    "Done" -> "Collected"
                                    else -> "Received"
                                }

                                records[index] = record.copy(
                                    status = nextStatus
                                )
                                onUpdate()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBlue
                        )
                    ) {
                        Text("Status: ${record.status}  -  Change")
                    }
                }
            }
        }
    }
}

@Composable
fun ReportScreen(
    title: String,
    records: List<BusinessRecord>,
    filter: String,
    onBack: () -> Unit
) {
    val filtered = records.filter {
        if (title == "Daily Reports") {
            it.date == filter
        } else {
            it.date.startsWith(filter)
        }
    }

    val phoneSales = filtered
        .filter { it.type == "Phone Sales" }
        .sumOf { it.amount }

    val accessorySales = filtered
        .filter { it.type == "Accessories Sales" }
        .sumOf { it.amount }

    val repairIncome = filtered
        .filter { it.type == "Phone Repair" }
        .sumOf { it.amount }

    val purchaseCost = filtered
        .filter {
            it.type == "Phone Sales" ||
            it.type == "Accessories Sales"
        }
        .sumOf { it.cost }

    val expenses = filtered
        .filter { it.type == "Expenses" }
        .sumOf { it.cost }

    val totalSales = phoneSales + accessorySales
    val totalIncome = totalSales + repairIncome
    val totalCost = purchaseCost + expenses
    val profit = totalIncome - totalCost

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlue)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TopBar(title, onBack)

        Spacer(Modifier.height(18.dp))

        ReportCard("Phone Sales", phoneSales)
        ReportCard("Accessories Sales", accessorySales)
        ReportCard("Repair Income", repairIncome)
        ReportCard("Total Income", totalIncome)
        ReportCard("Purchase Cost", purchaseCost)
        ReportCard("Expenses", expenses)
        ReportCard("Net Profit", profit)

        Spacer(Modifier.height(15.dp))

        Text(
            "Records: ${filtered.size}",
            color = DarkText,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ReportCard(title: String, amount: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                color = DarkText,
                fontWeight = FontWeight.Bold
            )

            Text(
                money(amount),
                color = BrandBlue,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                BrandBlue,
                RoundedCornerShape(15.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) {
            Text(
                "BACK",
                color = Gold,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            title,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun today(): String {
    return SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(Date())
}

fun money(amount: Double): String {
    return String.format(
        Locale.US,
        "%,.0f MMK",
        amount
    )
}

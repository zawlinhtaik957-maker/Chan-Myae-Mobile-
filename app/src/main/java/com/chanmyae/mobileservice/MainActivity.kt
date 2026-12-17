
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Blue = Color(0xFF0756B5)

data class BusinessRecord(
    val type: String,
    val name: String = "",
    val customer: String = "",
    val phone: String = "",
    val model: String = "",
    val imei1: String = "",
    val imei2: String = "",
    val problem: String = "",
    val cost: Double = 0.0,
    val amount: Double = 0.0,
    val qty: String = "1",
    val date: String,
    val status: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChanMyaeApp() }
    }
}

@Composable
fun ChanMyaeApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("chan_myae_records", 0)
    }

    val records = remember {
        mutableStateListOf<BusinessRecord>().apply {
            try {
                val array = JSONArray(prefs.getString("records", "[]"))
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(
                        BusinessRecord(
                            type = o.optString("type"),
                            name = o.optString("name"),
                            customer = o.optString("customer"),
                            phone = o.optString("phone"),
                            model = o.optString("model"),
                            imei1 = o.optString("imei1"),
                            imei2 = o.optString("imei2"),
                            problem = o.optString("problem"),
                            cost = o.optDouble("cost"),
                            amount = o.optDouble("amount"),
                            qty = o.optString("qty", "1"),
                            date = o.optString("date"),
                            status = o.optString("status")
                        )
                    )
                }
            } catch (_: Exception) {}
        }
    }

    fun saveRecords() {
        val array = JSONArray()
        records.forEach { r ->
            array.put(JSONObject().apply {
                put("type", r.type)
                put("name", r.name)
                put("customer", r.customer)
                put("phone", r.phone)
                put("model", r.model)
                put("imei1", r.imei1)
                put("imei2", r.imei2)
                put("problem", r.problem)
                put("cost", r.cost)
                put("amount", r.amount)
                put("qty", r.qty)
                put("date", r.date)
                put("status", r.status)
            })
        }
        prefs.edit().putString("records", array.toString()).apply()
    }

    var page by remember { mutableStateOf("Dashboard") }

    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.chan_myae_background),
                contentDescription = "Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                Modifier.fillMaxSize()
                    .background(Color(0xCC002D78))
            )

            Column(
                Modifier.fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    "CHAN MYAE MOBILE SERVICE",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text("09693839067", color = Color.White)

                Spacer(Modifier.height(20.dp))

                when (page) {
                    "Dashboard" -> {
                        Text(
                            "Dashboard",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(16.dp))

                        val buttons = listOf(
                            "Phone Sales",
                            "Phone Repair",
                            "Accessories Sales",
                            "Expenses",
                            "Daily Reports",
                            "Monthly Reports"
                        )

                        buttons.chunked(2).forEach { row ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                row.forEach { item ->
                                    Card(
                                        onClick = { page = item },
                                        modifier = Modifier.weight(1f)
                                            .height(105.dp)
                                            .padding(bottom = 8.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFFF4F8FF)
                                        )
                                    ) {
                                        Box(
                                            Modifier.fillMaxSize().padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                item,
                                                color = Blue,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { page = "All Records" },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("All Business Records")
                        }
                    }

                    "Phone Sales", "Phone Repair",
                    "Accessories Sales", "Expenses" -> {
                        RecordForm(
                            type = page,
                            onSave = {
                                records.add(0, it)
                                saveRecords()
                                page = "Dashboard"
                            },
                            onBack = { page = "Dashboard" }
                        )
                    }

                    "Daily Reports" -> {
                        ReportScreen(records, false) {
                            page = "Dashboard"
                        }
                    }

                    "Monthly Reports" -> {
                        ReportScreen(records, true) {
                            page = "Dashboard"
                        }
                    }

                    "All Records" -> {
                        Text(
                            "All Business Records",
                            color = Color.White,
                            fontSize = 24.sp
                        )
                        records.forEachIndexed { index, record ->
                            RecordCard(record) {
                                val next = when (record.status) {
                                    "Received" -> "In Progress"
                                    "In Progress" -> "Done"
                                    "Done" -> "Collected"
                                    else -> "Received"
                                }
                                records[index] = record.copy(status = next)
                                saveRecords()
                            }
                        }
                        BackButton { page = "Dashboard" }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    "Your Trusted Mobile Service",
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun RecordForm(
    type: String,
    onSave: (BusinessRecord) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var imei1 by remember { mutableStateOf("") }
    var imei2 by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var message by remember { mutableStateOf("") }

    Text(type, color = Color.White, fontSize = 25.sp)
    Spacer(Modifier.height(12.dp))

    when (type) {
        "Phone Sales" -> {
            FormField("Phone Model", model) { model = it }
            FormField("IMEI", imei1) { imei1 = it }
            FormField("Purchase Price", cost) { cost = it }
            FormField("Selling Price", amount) { amount = it }
        }

        "Accessories Sales" -> {
            FormField("Accessory Name", name) { name = it }
            FormField("Quantity", qty) { qty = it }
            FormField("Total Purchase Price", cost) { cost = it }
            FormField("Total Selling Price", amount) { amount = it }
        }

        "Phone Repair" -> {
            FormField("Customer Name", customer) { customer = it }
            FormField("Phone Number", phone) { phone = it }
            FormField("Phone Model", model) { model = it }
            FormField("IMEI 1", imei1) { imei1 = it }
            FormField("IMEI 2", imei2) { imei2 = it }
            FormField("Problem Description", problem) { problem = it }
            FormField("Repair Fee", amount) { amount = it }
        }

        "Expenses" -> {
            FormField("Expense Description", name) { name = it }
            FormField("Expense Amount", amount) { amount = it }
        }
    }

    Spacer(Modifier.height(12.dp))

    Button(
        onClick = {
            val valid = when (type) {
                "Phone Sales" ->
                    model.isNotBlank() &&
                    cost.toDoubleOrNull() != null &&
                    amount.toDoubleOrNull() != null

                "Accessories Sales" ->
                    name.isNotBlank() &&
                    (qty.toIntOrNull() ?: 0) > 0 &&
                    cost.toDoubleOrNull() != null &&
                    amount.toDoubleOrNull() != null

                "Phone Repair" ->
                    customer.isNotBlank() &&
                    model.isNotBlank() &&
                    amount.toDoubleOrNull() != null

                else ->
                    name.isNotBlank() &&
                    amount.toDoubleOrNull() != null
            }

            if (!valid) {
                message = "Please complete required fields."
            } else {
                val date = SimpleDateFormat(
                    "yyyy-MM-dd HH:mm",
                    Locale.getDefault()
                ).format(Date())

                onSave(
                    BusinessRecord(
                        type = type,
                        name = name,
                        customer = customer,
                        phone = phone,
                        model = model,
                        imei1 = imei1,
                        imei2 = imei2,
                        problem = problem,
                        cost = cost.toDoubleOrNull() ?: 0.0,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        qty = qty,
                        date = date,
                        status = if (type == "Phone Repair") "Received" else "Completed"
                    )
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Save Record")
    }

    Text(message, color = Color.White)
    BackButton(onBack)
}

@Composable
fun FormField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 4.dp),
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun RecordCard(
    record: BusinessRecord,
    onStatus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                record.type,
                color = Blue,
                fontWeight = FontWeight.Bold
            )
            Text("Name: ${record.name.ifBlank { record.customer }}")
            Text("Phone: ${record.phone}")
            Text("Model: ${record.model}")
            Text("IMEI 1: ${record.imei1}")
            Text("IMEI 2: ${record.imei2}")
            Text("Problem: ${record.problem}")
            Text("Quantity: ${record.qty}")
            Text("Cost: ${record.cost}")
            Text("Amount: ${record.amount}")
            Text("Date: ${record.date}")
            Text("Status: ${record.status}")

            if (record.type == "Phone Repair") {
                Button(onClick = onStatus) {
                    Text("Change Repair Status")
                }
            }
        }
    }
}

@Composable
fun ReportScreen(
    records: List<BusinessRecord>,
    monthly: Boolean,
    onBack: () -> Unit
) {
    val now = SimpleDateFormat(
        if (monthly) "yyyy-MM" else "yyyy-MM-dd",
        Locale.getDefault()
    ).format(Date())

    val selected = records.filter {
        if (monthly) it.date.startsWith(now)
        else it.date.startsWith(now)
    }

    val sales = selected.filter {
        it.type == "Phone Sales" ||
        it.type == "Accessories Sales"
    }.sumOf { it.amount }

    val income = selected.filter {
        it.type == "Phone Repair"
    }.sumOf { it.amount }

    val expenses = selected.filter {
        it.type == "Expenses"
    }.sumOf { it.amount }

    val purchaseCost = selected.filter {
        it.type == "Phone Sales" ||
        it.type == "Accessories Sales"
    }.sumOf { it.cost }

    val profit = sales - purchaseCost + income - expenses

    Text(
        if (monthly) "Monthly Reports" else "Daily Reports",
        color = Color.White,
        fontSize = 25.sp
    )

    Spacer(Modifier.height(12.dp))
    ReportLine("Sales Income", sales)
    ReportLine("Repair Income", income)
    ReportLine("Purchase Cost", purchaseCost)
    ReportLine("Expenses", expenses)
    Divider(color = Color.White)
    ReportLine("Net Profit", profit)

    Text(
        "Records: ${selected.size}",
        color = Color.White
    )

    BackButton(onBack)
}

@Composable
fun ReportLine(label: String, value: Double) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Blue)
            Text(
                String.format(Locale.US, "%.2f", value),
                color = Blue,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    Spacer(Modifier.height(12.dp))
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Back to Dashboard")
    }
}

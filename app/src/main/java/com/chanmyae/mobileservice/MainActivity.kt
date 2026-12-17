
package com.chanmyae.mobileservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BrandBlue = Color(0xFF0756B5)

data class RepairRecord(
    val customer: String,
    val phone: String,
    val model: String,
    val imei1: String,
    val imei2: String,
    val problem: String,
    val fee: String,
    val date: String,
    var status: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RepairApp()
        }
    }
}

@Composable
fun RepairApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("repair_data", 0)
    }

    val records = remember {
        mutableStateListOf<RepairRecord>().apply {
            try {
                val array = JSONArray(
                    prefs.getString("records", "[]")
                )
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        RepairRecord(
                            item.optString("customer"),
                            item.optString("phone"),
                            item.optString("model"),
                            item.optString("imei1"),
                            item.optString("imei2"),
                            item.optString("problem"),
                            item.optString("fee"),
                            item.optString("date"),
                            item.optString("status", "Received")
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    fun saveRecords() {
        val array = JSONArray()
        records.forEach {
            array.put(
                JSONObject().apply {
                    put("customer", it.customer)
                    put("phone", it.phone)
                    put("model", it.model)
                    put("imei1", it.imei1)
                    put("imei2", it.imei2)
                    put("problem", it.problem)
                    put("fee", it.fee)
                    put("date", it.date)
                    put("status", it.status)
                }
            )
        }
        prefs.edit().putString("records", array.toString()).apply()
    }

    var page by remember { mutableStateOf("Dashboard") }
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var imei1 by remember { mutableStateOf("") }
    var imei2 by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf("") }
    var fee by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFFEAF2FF))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "CHAN MYAE MOBILE SERVICE",
                color = BrandBlue,
                fontSize = 22.sp
            )
            Text("09693839067", color = Color.DarkGray)

            Spacer(Modifier.height(20.dp))

            if (page == "Dashboard") {
                Text("Dashboard", fontSize = 25.sp, color = BrandBlue)
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { page = "New Repair" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("New Phone Repair")
                }

                Button(
                    onClick = { page = "Repair Records" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Repair Records (${records.size})")
                }

            } else if (page == "New Repair") {
                Text("New Phone Repair", fontSize = 23.sp, color = BrandBlue)

                RepairField("Customer Name", customer) { customer = it }
                RepairField("Phone Number", phone) { phone = it }
                RepairField("Phone Model", model) { model = it }
                RepairField("IMEI 1", imei1) { imei1 = it }
                RepairField("IMEI 2", imei2) { imei2 = it }
                RepairField("Problem Description", problem) { problem = it }
                RepairField("Repair Fee", fee) { fee = it }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (customer.isBlank() || model.isBlank()) {
                            message = "Enter Customer Name and Phone Model"
                        } else {
                            val date = SimpleDateFormat(
                                "yyyy-MM-dd HH:mm",
                                Locale.getDefault()
                            ).format(Date())

                            records.add(
                                0,
                                RepairRecord(
                                    customer, phone, model, imei1,
                                    imei2, problem, fee, date, "Received"
                                )
                            )
                            saveRecords()

                            customer = ""
                            phone = ""
                            model = ""
                            imei1 = ""
                            imei2 = ""
                            problem = ""
                            fee = ""
                            message = "Repair record saved successfully"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Repair")
                }

                Text(message, color = BrandBlue)

                TextButton(onClick = { page = "Dashboard" }) {
                    Text("Back to Dashboard")
                }

            } else {
                Text("Repair Records", fontSize = 23.sp, color = BrandBlue)

                if (records.isEmpty()) {
                    Text("No repair records yet.")
                }

                records.forEach { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                record.customer,
                                fontSize = 19.sp,
                                color = BrandBlue
                            )
                            Text("Phone: ${record.phone}")
                            Text("Model: ${record.model}")
                            Text("IMEI 1: ${record.imei1}")
                            Text("IMEI 2: ${record.imei2}")
                            Text("Problem: ${record.problem}")
                            Text("Repair Fee: ${record.fee}")
                            Text("Date: ${record.date}")
                            Text("Status: ${record.status}")

                            Spacer(Modifier.height(8.dp))

                            Button(onClick = {
                                val statuses = listOf(
                                    "Received",
                                    "In Progress",
                                    "Done",
                                    "Collected"
                                )
                                val next = (statuses.indexOf(record.status) + 1) %
                                    statuses.size
                                record.status = statuses[next]
                                saveRecords()
                            }) {
                                Text("Change Status")
                            }
                        }
                    }
                }

                TextButton(onClick = { page = "Dashboard" }) {
                    Text("Back to Dashboard")
                }
            }
        }
    }
}

@Composable
fun RepairField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        singleLine = true
    )
}

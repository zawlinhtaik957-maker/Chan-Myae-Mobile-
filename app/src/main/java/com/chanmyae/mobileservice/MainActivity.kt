package com.chanmyae.mobileservice

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var currentSection: String? = null

    private val salesRecords = mutableListOf(
        "Samsung Galaxy S24 - 22/04/2025 - Ks 950,000",
        "Redmi Note 14 - 22/04/2025 - Ks 720,000",
        "iPhone 15 - 21/04/2025 - Ks 1,200,000",
        "Oppo Reno12 - 20/04/2025 - Ks 680,000"
    )
    private val salesAmounts = mutableListOf(950_000L, 720_000L, 1_200_000L, 680_000L)

    private val repairRecords = mutableListOf(
        "Redmi 14C (In Progress) - Fee: Ks 150,000",
        "Vivo Y71 (Done) - Fee: Ks 120,000",
        "Tecno Spark Go (Done) - Fee: Ks 100,000"
    )
    private val repairAmounts = mutableListOf(150_000L, 120_000L, 100_000L)

    private val accessoryRecords = mutableListOf(
        "Charger 25W - Ks 35,000",
        "USB Cable - Ks 10,000",
        "Earphones - Ks 15,000",
        "Power Bank 20000mAh - Ks 45,000"
    )
    private val accessoryAmounts = mutableListOf(35_000L, 10_000L, 15_000L, 45_000L)

    private var expensesTotal = 50_000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val dashboardView = findViewById<View>(R.id.dashboardView)
        val detailView = findViewById<View>(R.id.detailView)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val tvHeaderTitle = findViewById<TextView>(R.id.tvHeaderTitle)

        fun showDashboard() {
            currentSection = null
            detailView.visibility = View.GONE
            dashboardView.visibility = View.VISIBLE
            btnBack.visibility = View.GONE
            btnAdd.visibility = View.GONE
            tvHeaderTitle.text = "CHAN MYAE MOBILE SERVICE"
        }

        fun openSection(section: String) {
            currentSection = section
            dashboardView.visibility = View.GONE
            detailView.visibility = View.VISIBLE
            btnBack.visibility = View.VISIBLE
            btnAdd.visibility = if (section == "Reports") View.GONE else View.VISIBLE
            tvHeaderTitle.text = section
            refreshSection(section)
        }

        btnBack.setOnClickListener { showDashboard() }

        findViewById<Button>(R.id.btnSales).setOnClickListener { openSection("Mobile Sales") }
        findViewById<Button>(R.id.btnRepair).setOnClickListener { openSection("Phone Repair") }
        findViewById<Button>(R.id.btnAccessories).setOnClickListener { openSection("Accessories") }
        findViewById<Button>(R.id.btnReports).setOnClickListener { openSection("Reports") }

        btnAdd.setOnClickListener {
            val sec = currentSection ?: return@setOnClickListener
            showAddDialog(sec)
        }

        showDashboard()
    }

    private fun refreshSection(section: String) {
        val tvTotal = findViewById<TextView>(R.id.tvSectionTotal)
        val listView = findViewById<ListView>(R.id.listRecords)

        when (section) {
            "Mobile Sales" -> {
                val total = salesAmounts.sum()
                tvTotal.text = "Total Sales: Ks %,d".format(total)
                listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, salesRecords)
            }
            "Phone Repair" -> {
                val total = repairAmounts.sum()
                tvTotal.text = "Total Repair Income: Ks %,d".format(total)
                listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, repairRecords)
            }
            "Accessories" -> {
                val total = accessoryAmounts.sum()
                tvTotal.text = "Total Accessories Sales: Ks %,d".format(total)
                listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, accessoryRecords)
            }
            "Reports" -> {
                val sTotal = salesAmounts.sum()
                val rTotal = repairAmounts.sum()
                val aTotal = accessoryAmounts.sum()
                val profit = sTotal + rTotal + aTotal - expensesTotal
                tvTotal.text = "Total Profit: Ks %,d".format(profit)
                val summaryLines = listOf(
                    "Sales: Ks %,d".format(sTotal),
                    "Repair: Ks %,d".format(rTotal),
                    "Accessories: Ks %,d".format(aTotal),
                    "Expenses: Ks %,d".format(expensesTotal)
                )
                listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, summaryLines)
            }
        }
    }

    private fun showAddDialog(section: String) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 10)
        }
        val etName = EditText(this).apply { hint = "Item / Model Name" }
        val etAmount = EditText(this).apply {
            hint = "Amount (Ks)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        layout.addView(etName)
        layout.addView(etAmount)

        AlertDialog.Builder(this)
            .setTitle("Add to $section")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString().trim()
                val amt = etAmount.text.toString().toLongOrNull() ?: 0L
                if (name.isNotEmpty() && amt > 0L) {
                    when (section) {
                        "Mobile Sales" -> {
                            salesRecords.add(0, "$name - Ks %,d".format(amt))
                            salesAmounts.add(0, amt)
                        }
                        "Phone Repair" -> {
                            repairRecords.add(0, "$name (In Progress) - Fee: Ks %,d".format(amt))
                            repairAmounts.add(0, amt)
                        }
                        "Accessories" -> {
                            accessoryRecords.add(0, "$name - Ks %,d".format(amt))
                            accessoryAmounts.add(0, amt)
                        }
                    }
                    refreshSection(section)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

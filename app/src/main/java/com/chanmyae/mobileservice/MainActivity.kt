package com.chanmyae.mobileservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChanMyaeApp() }
    }
}

private val HeaderBlueStart = Color(0xFF0646C6)
private val HeaderBlueEnd = Color(0xFF1A6BF0)
private val BgSoft = Color(0xFFF3F6FB)
private val CardWhite = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF0F172A)
private val TextMuted = Color(0xFF64748B)

private val TileSalesBrush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)))
private val TileRepairBrush = Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D)))
private val TileAccBrush = Brush.linearGradient(listOf(Color(0xFFC084FC), Color(0xFF7E22CE)))
private val TileReportBrush = Brush.linearGradient(listOf(Color(0xFFFBBF24), Color(0xFFEA580C)))

enum class AppScreen {
    HOME, SALES, REPAIR, ACCESSORIES, REPORTS
}

data class SaleItem(
    val id: Long,
    val name: String,
    val date: String,
    val amount: Long,
    val isToday: Boolean = false,
    val isThisMonth: Boolean = true,
    val icon: ImageVector = Icons.Default.Smartphone
)

data class RepairItem(
    val id: Long,
    val name: String,
    val date: String,
    val fee: Long,
    val status: String // "In Progress" or "Done"
)

data class AccessoryItem(
    val id: Long,
    val name: String,
    val price: Long,
    val icon: ImageVector
)

private fun formatKs(amount: Long): String = "Ks %,d".format(amount)

@Composable
fun ChanMyaeApp(useCustomBackground: Boolean = false) {
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var showAddDialog by remember { mutableStateOf(false) }

    val salesList = remember {
        mutableStateListOf(
            SaleItem(1L, "Samsung Galaxy S24", "22 / 04 / 2025", 950_000L, isToday = true, isThisMonth = true),
            SaleItem(2L, "Redmi Note 14", "22 / 04 / 2025", 720_000L, isToday = true, isThisMonth = true),
            SaleItem(3L, "iPhone 15", "21 / 04 / 2025", 1_200_000L, isToday = false, isThisMonth = true),
            SaleItem(4L, "Oppo Reno12", "20 / 04 / 2025", 680_000L, isToday = false, isThisMonth = true)
        )
    }

    val repairList = remember {
        mutableStateListOf(
            RepairItem(1L, "Redmi 14C", "22 / 04 / 2025", 150_000L, "In Progress"),
            RepairItem(2L, "Vivo Y71", "21 / 04 / 2025", 120_000L, "Done"),
            RepairItem(3L, "Tecno Spark Go", "20 / 04 / 2025", 100_000L, "Done")
        )
    }

    val accessoriesList = remember {
        mutableStateListOf(
            AccessoryItem(1L, "Charger 25W", 35_000L, Icons.Default.Power),
            AccessoryItem(2L, "USB Cable", 10_000L, Icons.Default.Cable),
            AccessoryItem(3L, "Earphones", 15_000L, Icons.Default.Headphones),
            AccessoryItem(4L, "Power Bank 20000mAh", 45_000L, Icons.Default.BatteryChargingFull)
        )
    }

    var expensesTotal by remember { mutableLongStateOf(50_000L) }

    val totalSales = salesList.sumOf { it.amount }
    val totalRepair = repairList.sumOf { it.fee }
    val totalAccessories = accessoriesList.sumOf { it.price }
    val totalProfit = totalSales + totalRepair + totalAccessories - expensesTotal

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = HeaderBlueStart,
            onPrimary = Color.White,
            background = BgSoft,
            surface = CardWhite
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (useCustomBackground) {
                Image(
                    painter = painterResource(R.drawable.chan_myae_background),
                    contentDescription = "CHAN MYAE mobile service background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Scaffold(
                containerColor = if (useCustomBackground) Color(0xD9F3F6FB) else BgSoft,
                bottomBar = {
                    BottomAppBar(
                        containerColor = CardWhite,
                        tonalElevation = 6.dp
                    ) {
                        BottomNavItem(
                            label = "Home",
                            icon = Icons.Default.Home,
                            selected = currentScreen == AppScreen.HOME,
                            onClick = { currentScreen = AppScreen.HOME },
                            modifier = Modifier.weight(1f)
                        )
                        BottomNavItem(
                            label = "Sales",
                            icon = Icons.Default.ShoppingCart,
                            selected = currentScreen == AppScreen.SALES,
                            onClick = { currentScreen = AppScreen.SALES },
                            modifier = Modifier.weight(1f)
                        )
                        BottomNavItem(
                            label = "Repair",
                            icon = Icons.Default.Build,
                            selected = currentScreen == AppScreen.REPAIR,
                            onClick = { currentScreen = AppScreen.REPAIR },
                            modifier = Modifier.weight(1f)
                        )
                        BottomNavItem(
                            label = "More",
                            icon = Icons.Default.MoreHoriz,
                            selected = currentScreen == AppScreen.REPORTS || currentScreen == AppScreen.ACCESSORIES,
                            onClick = { currentScreen = AppScreen.REPORTS },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentScreen) {
                        AppScreen.HOME -> HomeScreen(
                            todaySales = 850_000L,
                            todayRepair = 120_000L,
                            todayProfit = 730_000L,
                            onNavigate = { currentScreen = it }
                        )

                        AppScreen.SALES -> SalesScreen(
                            items = salesList,
                            totalSales = totalSales,
                            onBack = { currentScreen = AppScreen.HOME },
                            onAddClick = { showAddDialog = true }
                        )

                        AppScreen.REPAIR -> RepairScreen(
                            items = repairList,
                            totalRepair = totalRepair,
                            onBack = { currentScreen = AppScreen.HOME },
                            onAddClick = { showAddDialog = true },
                            onToggleStatus = { target ->
                                val idx = repairList.indexOfFirst { it.id == target.id }
                                if (idx != -1) {
                                    val nextStatus = if (target.status == "In Progress") "Done" else "In Progress"
                                    repairList[idx] = target.copy(status = nextStatus)
                                }
                            }
                        )

                        AppScreen.ACCESSORIES -> AccessoriesScreen(
                            items = accessoriesList,
                            totalAccessories = totalAccessories,
                            onBack = { currentScreen = AppScreen.HOME },
                            onAddClick = { showAddDialog = true }
                        )

                        AppScreen.REPORTS -> ReportsScreen(
                            salesTotal = 950_000L,
                            repairTotal = 120_000L,
                            accessoriesTotal = totalAccessories,
                            expensesTotal = expensesTotal,
                            totalProfit = 905_000L,
                            onBack = { currentScreen = AppScreen.HOME },
                            onAddExpenseClick = { showAddDialog = true }
                        )
                    }
                }
            }

            if (showAddDialog) {
                AddEntryDialog(
                    screen = currentScreen,
                    onDismiss = { showAddDialog = false },
                    onSaveSale = { name, amount, date ->
                        salesList.add(0, SaleItem(System.currentTimeMillis(), name, date, amount, isToday = true))
                        showAddDialog = false
                    },
                    onSaveRepair = { name, fee, date, status ->
                        repairList.add(0, RepairItem(System.currentTimeMillis(), name, date, fee, status))
                        showAddDialog = false
                    },
                    onSaveAccessory = { name, price ->
                        accessoriesList.add(0, AccessoryItem(System.currentTimeMillis(), name, price, Icons.Default.DevicesOther))
                        showAddDialog = false
                    },
                    onSaveExpense = { extraExpense ->
                        expensesTotal += extraExpense
                        showAddDialog = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) HeaderBlueStart else TextMuted
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(text = label, color = tint, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun HomeScreen(
    todaySales: Long,
    todayRepair: Long,
    todayProfit: Long,
    onNavigate: (AppScreen) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Top Brand Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                .background(Brush.horizontalGradient(listOf(HeaderBlueStart, HeaderBlueEnd)))
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BuildCircle,
                            contentDescription = "Logo",
                            tint = HeaderBlueStart,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "CHAN MYAE\nMOBILE SERVICE",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "09693839067",
                            color = Color(0xFFE0F2FE),
                            fontSize = 12.sp
                        )
                    }
                }
                IconButton(onClick = { onNavigate(AppScreen.REPORTS) }) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome!",
                color = HeaderBlueStart,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Manage your business easily",
                color = TextMuted,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(14.dp))

            // Row 1: Mobile Sales & Phone Repair
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = "Mobile Sales",
                    subtitle = "Sell Phones",
                    icon = Icons.Default.Smartphone,
                    brush = TileSalesBrush,
                    onClick = { onNavigate(AppScreen.SALES) },
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    title = "Phone Repair",
                    subtitle = "Repair Records",
                    icon = Icons.Default.Build,
                    brush = TileRepairBrush,
                    onClick = { onNavigate(AppScreen.REPAIR) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Row 2: Accessories & Reports
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = "Accessories",
                    subtitle = "Accessories Sales",
                    icon = Icons.Default.Headphones,
                    brush = TileAccBrush,
                    onClick = { onNavigate(AppScreen.ACCESSORIES) },
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    title = "Reports",
                    subtitle = "View Summary",
                    icon = Icons.Default.BarChart,
                    brush = TileReportBrush,
                    onClick = { onNavigate(AppScreen.REPORTS) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Today Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Today Summary",
                        color = TextDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        SummaryStat("Sales", formatKs(todaySales), TextDark)
                        SummaryStat("Repair", formatKs(todayRepair), TextDark)
                        SummaryStat("Profit", formatKs(todayProfit), Color(0xFF16A34A))
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(132.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(brush)
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(3.dp))
        Text(text = value, color = valueColor, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun TopBlueScreenBar(
    title: String,
    onBack: () -> Unit,
    trailingIcon: ImageVector? = Icons.Default.Add,
    onTrailingClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(HeaderBlueStart, HeaderBlueEnd)))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (trailingIcon != null && onTrailingClick != null) {
            IconButton(onClick = onTrailingClick) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = "Add",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterPillsRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) HeaderBlueStart else Color(0xFFE2E8F0))
                    .clickable { onSelect(option) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    color = if (isSelected) Color.White else TextDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TotalBanner(
    label: String,
    amount: Long,
    icon: ImageVector,
    bgColor: Color = Color(0xFFE8F0FE),
    accentColor: Color = HeaderBlueStart
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(34.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(text = label, color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = formatKs(amount), color = accentColor, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun SalesScreen(
    items: List<SaleItem>,
    totalSales: Long,
    onBack: () -> Unit,
    onAddClick: () -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    val filtered = remember(items, filter) {
        when (filter) {
            "Today" -> items.filter { it.isToday }
            "This Month" -> items.filter { it.isThisMonth }
            else -> items
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopBlueScreenBar(title = "Mobile Sales", onBack = onBack, onTrailingClick = onAddClick)
        FilterPillsRow(
            options = listOf("All", "Today", "This Month"),
            selected = filter,
            onSelect = { filter = it }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { sale ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEFF6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = sale.icon,
                                contentDescription = sale.name,
                                tint = HeaderBlueStart,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sale.name, color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(sale.date, color = TextMuted, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(formatKs(sale.amount), color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }

        TotalBanner(
            label = "Total Sales",
            amount = if (filter == "All") totalSales else filtered.sumOf { it.amount },
            icon = Icons.AutoMirrored.Filled.TrendingUp
        )
    }
}

@Composable
private fun RepairScreen(
    items: List<RepairItem>,
    totalRepair: Long,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onToggleStatus: (RepairItem) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    val filtered = remember(items, filter) {
        if (filter == "All") items else items.filter { it.status == filter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopBlueScreenBar(title = "Phone Repair", onBack = onBack, onTrailingClick = onAddClick)
        FilterPillsRow(
            options = listOf("All", "In Progress", "Done"),
            selected = filter,
            onSelect = { filter = it }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { repair ->
                val isDone = repair.status == "Done"
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Smartphone,
                                contentDescription = repair.name,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(repair.name, color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(repair.date, color = TextMuted, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("Fee: ${formatKs(repair.fee)}", color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isDone) Color(0xFFDCFCE7) else Color(0xFFFFEDD5))
                                .clickable { onToggleStatus(repair) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = repair.status,
                                color = if (isDone) Color(0xFF15803D) else Color(0xFFEA580C),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        TotalBanner(
            label = "Total Repair Income",
            amount = if (filter == "All") totalRepair else filtered.sumOf { it.fee },
            icon = Icons.Default.Build
        )
    }
}

@Composable
private fun AccessoriesScreen(
    items: List<AccessoryItem>,
    totalAccessories: Long,
    onBack: () -> Unit,
    onAddClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopBlueScreenBar(title = "Accessories", onBack = onBack, onTrailingClick = onAddClick)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.id }) { acc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3E8FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = acc.icon,
                                contentDescription = acc.name,
                                tint = Color(0xFF7E22CE),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(acc.name, color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(formatKs(acc.price), color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        TotalBanner(
            label = "Total Accessories Sales",
            amount = totalAccessories,
            icon = Icons.Default.ShoppingCart
        )
    }
}

@Composable
private fun ReportsScreen(
    salesTotal: Long,
    repairTotal: Long,
    accessoriesTotal: Long,
    expensesTotal: Long,
    totalProfit: Long,
    onBack: () -> Unit,
    onAddExpenseClick: () -> Unit
) {
    var mode by remember { mutableStateOf("Daily") }
    var selectedDate by remember { mutableStateOf("22 / 04 / 2025") }

    val multiplier = when (mode) {
        "Monthly" -> 12L
        "Custom" -> 3L
        else -> 1L
    }

    val dSales = salesTotal * multiplier
    val dRepair = repairTotal * multiplier
    val dAcc = accessoriesTotal * multiplier
    val dExp = expensesTotal * multiplier
    val dProfit = if (mode == "Daily") totalProfit else (dSales + dRepair + dAcc - dExp)

    Column(modifier = Modifier.fillMaxSize()) {
        TopBlueScreenBar(
            title = "Reports",
            onBack = onBack,
            trailingIcon = Icons.Outlined.CalendarToday,
            onTrailingClick = onAddExpenseClick
        )

        FilterPillsRow(
            options = listOf("Daily", "Monthly", "Custom"),
            selected = mode,
            onSelect = { mode = it }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedCard(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        selectedDate = if (selectedDate == "22 / 04 / 2025") "21 / 04 / 2025" else "22 / 04 / 2025"
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = CardWhite)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = TextDark, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(selectedDate, color = TextDark, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextDark)
                }
            }

            Button(
                onClick = { /* Refresh view */ },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HeaderBlueStart),
                modifier = Modifier.height(48.dp)
            ) {
                Text("View", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ReportBoxCard(
                    title = "Sales",
                    amount = dSales,
                    icon = Icons.Default.ShoppingCart,
                    bg = Color(0xFFDBEAFE),
                    fg = Color(0xFF1D4ED8),
                    modifier = Modifier.weight(1f)
                )
                ReportBoxCard(
                    title = "Repair",
                    amount = dRepair,
                    icon = Icons.Default.Build,
                    bg = Color(0xFFDCFCE7),
                    fg = Color(0xFF15803D),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ReportBoxCard(
                    title = "Accessories",
                    amount = dAcc,
                    icon = Icons.Default.Inventory2,
                    bg = Color(0xFFF3E8FF),
                    fg = Color(0xFF7E22CE),
                    modifier = Modifier.weight(1f)
                )
                ReportBoxCard(
                    title = "Expenses",
                    amount = dExp,
                    icon = Icons.Default.Paid,
                    bg = Color(0xFFFFEDD5),
                    fg = Color(0xFFC2410C),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TotalBanner(
            label = "Total Profit",
            amount = dProfit,
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            bgColor = Color(0xFFDCFCE7),
            accentColor = Color(0xFF15803D)
        )
    }
}

@Composable
private fun ReportBoxCard(
    title: String,
    amount: Long,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = title, tint = fg, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(text = title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text(text = formatKs(amount), color = TextDark, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun AddEntryDialog(
    screen: AppScreen,
    onDismiss: () -> Unit,
    onSaveSale: (String, Long, String) -> Unit,
    onSaveRepair: (String, Long, String, String) -> Unit,
    onSaveAccessory: (String, Long) -> Unit,
    onSaveExpense: (Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("22 / 04 / 2025") }
    var status by remember { mutableStateOf("In Progress") }

    val dialogTitle = when (screen) {
        AppScreen.SALES -> "Add Mobile Sale"
        AppScreen.REPAIR -> "Add Phone Repair"
        AppScreen.ACCESSORIES -> "Add Accessory"
        else -> "Add Expense"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (screen == AppScreen.REPORTS) "Expense Note" else "Name / Model") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount (Ks)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (screen == AppScreen.SALES || screen == AppScreen.REPAIR) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (DD / MM / YYYY)") },
                        singleLine = true
                    )
                }
                if (screen == AppScreen.REPAIR) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("In Progress", "Done").forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (amt > 0L) {
                        when (screen) {
                            AppScreen.SALES -> if (name.isNotBlank()) onSaveSale(name.trim(), amt, date.trim())
                            AppScreen.REPAIR -> if (name.isNotBlank()) onSaveRepair(name.trim(), amt, date.trim(), status)
                            AppScreen.ACCESSORIES -> if (name.isNotBlank()) onSaveAccessory(name.trim(), amt)
                            else -> onSaveExpense(amt)
                        }
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

package com.tnexpress.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Red = Color(0xFFC62828)
private val PaleRed = Color(0xFFFFEBEE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TNExpressApp() }
    }
}

data class DemoDriver(val name: String, val vehicle: String, val status: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TNExpressApp() {
    var page by remember { mutableStateOf("Dashboard") }
    var commissionEnabled by remember { mutableStateOf(true) }
    var commissionType by remember { mutableStateOf("Percentage") }
    var commissionValue by remember { mutableStateOf("10") }
    var drivers by remember {
        mutableStateOf(listOf(
            DemoDriver("Demo Driver 1", "Tata Ace", "Pending"),
            DemoDriver("Demo Driver 2", "Auto", "Pending")
        ))
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Red, secondary = Color(0xFF424242))) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("TN EXPRESS", fontWeight = FontWeight.Black, color = Red)
                            Text("ADMIN DEMO • DINESH", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val entries = listOf("Dashboard", "Drivers", "Tracking", "Payments")
                    val icons = listOf(Icons.Default.Dashboard, Icons.Default.People, Icons.Default.LocationOn, Icons.Default.AccountBalanceWallet)
                    entries.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = page == label,
                            onClick = { page = label },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).background(Color(0xFFF7F7F7)).padding(16.dp)
            ) {
                when (page) {
                    "Dashboard" -> DashboardScreen()
                    "Drivers" -> DriversScreen(drivers) { index, status ->
                        drivers = drivers.mapIndexed { i, d -> if (i == index) d.copy(status = status) else d }
                    }
                    "Tracking" -> TrackingScreen()
                    "Payments" -> PaymentsScreen(
                        commissionEnabled, { commissionEnabled = it },
                        commissionType, { commissionType = it },
                        commissionValue, { commissionValue = it }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    Text("வணக்கம், Dinesh!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("Admin Dashboard", color = Color.Gray)
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("0", "Bookings", Modifier.weight(1f))
        StatCard("2", "Demo Drivers", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("0", "Active Trips", Modifier.weight(1f))
        StatCard("0", "Completed", Modifier.weight(1f))
    }
    Spacer(Modifier.height(18.dp))
    Card(colors = CardDefaults.cardColors(containerColor = PaleRed)) {
        Column(Modifier.padding(16.dp)) {
            Text("TN EXPRESS", color = Red, fontWeight = FontWeight.Bold)
            Text("Tamil Nadu • Tamil + English")
            Text("Cash + UPI booking model")
        }
    }
    Spacer(Modifier.height(12.dp))
    Text("குறிப்பு: இது மாதிரி Demo App. உண்மையான booking server இணைக்கப்படவில்லை.", fontSize = 12.sp, color = Color.Gray)
}

@Composable
fun StatCard(number: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(number, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Red)
            Text(label, fontSize = 12.sp, color = Color.DarkGray)
        }
    }
}

@Composable
fun DriversScreen(drivers: List<DemoDriver>, onDecision: (Int, String) -> Unit) {
    Text("Driver Approval", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("Admin மட்டுமே Approve / Reject செய்ய முடியும்.", color = Color.Gray, fontSize = 12.sp)
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(drivers) { index, driver ->
            Card {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(driver.name, fontWeight = FontWeight.Bold)
                    Text("Vehicle: ${driver.vehicle}")
                    Text("Status: ${driver.status}", color = if (driver.status == "Approved") Color(0xFF2E7D32) else Red)
                    if (driver.status == "Pending") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onDecision(index, "Approved") }) { Text("Approve") }
                            OutlinedButton(onClick = { onDecision(index, "Rejected") }) { Text("Reject") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackingScreen() {
    Text("Vehicle Tracking", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    Card {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Map, contentDescription = null, tint = Red, modifier = Modifier.size(54.dp))
            Text("Admin Live Map", fontWeight = FontWeight.Bold)
            Text("Accepted bookings only", color = Red)
            Spacer(Modifier.height(8.dp))
            Text("Booking ஏற்றுக்கொண்ட பிறகு Driver அனுமதியுடன் GPS தொடங்கும். Trip முடிந்ததும் நிறுத்தப்படும்.", fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text("இது Demo: உண்மையான GPS location காட்டப்படவில்லை.", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun PaymentsScreen(
    enabled: Boolean, onEnabled: (Boolean) -> Unit,
    type: String, onType: (String) -> Unit,
    value: String, onValue: (String) -> Unit
) {
    Text("Payment Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("Admin தேர்வு செய்யும் அமைப்புகள்", color = Color.Gray, fontSize = 12.sp)
    Spacer(Modifier.height(12.dp))
    Card {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Commission", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Switch(checked = enabled, onCheckedChange = onEnabled)
            }
            if (enabled) {
                Text("Commission Type", fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == "Percentage", onClick = { onType("Percentage") })
                    Text("Percentage")
                    Spacer(Modifier.width(8.dp))
                    RadioButton(selected = type == "Fixed", onClick = { onType("Fixed") })
                    Text("Fixed")
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = onValue,
                    label = { Text(if (type == "Percentage") "Commission %" else "Fixed amount (₹)") },
                    singleLine = true
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Text("Cash + UPI • Demo setting only", color = Color.Gray, fontSize = 12.sp)
    Text("இங்கே மாற்றும் விவரங்கள் இந்த Demo App-ல் மட்டுமே இருக்கும்; server-க்கு சேமிக்கப்படாது.", color = Color.Gray, fontSize = 12.sp)
}

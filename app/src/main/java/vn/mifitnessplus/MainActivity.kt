package vn.mifitnessplus

import android.Manifest
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.core.content.ContextCompat

private val Ink = Color(0xFF173653)
private val Blue = Color(0xFF3988C8)
private val Pale = Color(0xFFEAF3FA)
private val Page = Color(0xFFF4F7FA)
private val Muted = Color(0xFF718096)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiFitnessPlusApp(this) }
    }
}

private data class NearbyDevice(val name: String, val address: String, val rssi: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MiFitnessPlusApp(activity: MainActivity) {
    var tab by remember { mutableIntStateOf(0) }
    val found = remember { mutableStateListOf<NearbyDevice>() }
    var scanning by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Chưa quét thiết bị") }
    val manager = remember { activity.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager }
    val adapter = remember { manager.adapter }
    val scanner = remember { adapter?.bluetoothLeScanner }
    val handler = remember { Handler(Looper.getMainLooper()) }

    val callback = remember {
        object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val address = result.device.address ?: return
                val name = try { result.device.name ?: result.scanRecord?.deviceName ?: "Thiết bị Bluetooth" }
                    catch (_: SecurityException) { "Thiết bị Bluetooth" }
                val item = NearbyDevice(name, address, result.rssi)
                val index = found.indexOfFirst { it.address == address }
                if (index >= 0) found[index] = item else found.add(item)
            }
            override fun onScanFailed(errorCode: Int) {
                scanning = false
                message = "Quét thất bại (mã $errorCode)."
            }
        }
    }

    fun stopScan() {
        try { scanner?.stopScan(callback) } catch (_: SecurityException) {}
        scanning = false
    }

    fun startScan() {
        found.clear()
        if (adapter?.isEnabled != true || scanner == null) {
            message = "Hãy bật Bluetooth hoặc kiểm tra hỗ trợ BLE trên điện thoại."
            return
        }
        try {
            scanner.startScan(callback)
            scanning = true
            message = "Đang tìm thiết bị BLE trong 12 giây…"
            handler.postDelayed({
                stopScan()
                if (message.startsWith("Đang")) message =
                    if (found.isEmpty()) "Không tìm thấy thiết bị trong lần quét này."
                    else "Đã hoàn tất quét."
            }, 12_000)
        } catch (_: SecurityException) {
            message = "Chưa được cấp quyền Bluetooth."
        } catch (_: Exception) {
            message = "Không thể bắt đầu quét Bluetooth."
        }
    }

    val permissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) startScan()
        else message = "Bạn chưa cấp đủ quyền Bluetooth để quét."
    }

    fun requestScan() {
        val needed = if (Build.VERSION.SDK_INT >= 31) {
            listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        val missing = needed.filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) startScan() else permissionRequest.launch(missing.toTypedArray())
    }

    DisposableEffect(Unit) {
        onDispose { stopScan(); handler.removeCallbacksAndMessages(null) }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Ink, secondary = Blue, background = Page, surface = Color.White)) {
        Scaffold(
            containerColor = Page,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Mi Fitness Plus", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Text("THIẾT BỊ · SỨC KHỎE · HOẠT ĐỘNG", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                        }
                    },
                    actions = { IconButton(onClick = { tab = 3 }) { Icon(Icons.Default.Settings, "Cài đặt", tint = Ink) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Page)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val names = listOf("Tổng quan", "Thiết bị", "Sức khỏe", "Cài đặt")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Watch, Icons.Default.Favorite, Icons.Default.Settings)
                    names.forEachIndexed { i, name ->
                        NavigationBarItem(
                            selected = tab == i, onClick = { tab = i },
                            icon = { Icon(icons[i], name) }, label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Blue, indicatorColor = Pale)
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                0 -> Overview(Modifier.padding(padding), onScan = { tab = 1 })
                1 -> Devices(Modifier.padding(padding), found, scanning, message, ::requestScan, {
                    stopScan(); message = "Đã dừng quét."
                })
                2 -> Health(Modifier.padding(padding))
                else -> Settings(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun CardPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable
private fun Overview(modifier: Modifier, onScan: () -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Heading("Xin chào!", "Tổng quan thiết bị và hoạt động của bạn") }
        item {
            CardPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).background(Pale, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Watch, null, tint = Blue, modifier = Modifier.size(29.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Xiaomi Smart Band 9", color = Ink, fontWeight = FontWeight.Bold)
                        Text("Chưa kết nối với ứng dụng này", color = Muted, fontSize = 11.sp)
                    }
                    Text("OFFLINE", color = Color(0xFF9B741D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))
                Button(onClick = onScan, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) {
                    Icon(Icons.Default.BluetoothSearching, null)
                    Spacer(Modifier.width(7.dp))
                    Text("Tìm thiết bị ở gần")
                }
                Text("Quét BLE chỉ giúp phát hiện thiết bị, chưa đảm bảo đọc được dữ liệu vòng đeo tay.",
                    color = Muted, fontSize = 11.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metric("Số bước", Icons.Default.DirectionsWalk, Modifier.weight(1f))
                Metric("Nhịp tim", Icons.Default.Favorite, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metric("Giấc ngủ", Icons.Default.Bedtime, Modifier.weight(1f))
                Metric("Năng lượng", Icons.Default.LocalFireDepartment, Modifier.weight(1f))
            }
        }
        item {
            CardPanel {
                Text("Dữ liệu sức khỏe", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("Các chỉ số sẽ xuất hiện khi có nguồn đồng bộ hợp lệ. Ứng dụng không tự tạo số liệu giả.",
                    color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun Metric(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Blue)
            Spacer(Modifier.height(8.dp))
            Text(title, color = Muted, fontSize = 12.sp)
            Text("—", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Chưa có dữ liệu", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun Devices(
    modifier: Modifier, devices: List<NearbyDevice>, scanning: Boolean, message: String,
    onScan: () -> Unit, onStop: () -> Unit
) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { Heading("Thiết bị", "Tìm thiết bị Bluetooth Low Energy ở gần") }
        item {
            CardPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Watch, null, tint = Blue, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Xiaomi Smart Band 9", color = Ink, fontWeight = FontWeight.Bold)
                        Text("Firmware tham chiếu 2.3.98 · Mi Fitness 3.60.0i", color = Muted, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(9.dp))
                Text("Không hủy ghép nối hiện tại, không sửa firmware và không can thiệp Mi Fitness gốc.",
                    color = Muted, fontSize = 12.sp)
            }
        }
        item {
            CardPanel {
                Text("Quét thiết bị lân cận", color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(message, color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                if (scanning) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    OutlinedButton(onClick = onStop, modifier = Modifier.fillMaxWidth()) { Text("Dừng quét") }
                } else {
                    Button(onClick = onScan, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.BluetoothSearching, null)
                        Spacer(Modifier.width(7.dp))
                        Text("Quét Bluetooth")
                    }
                }
            }
        }
        if (devices.isNotEmpty()) {
            item { Text("Thiết bị tìm thấy (${devices.size})", color = Ink, fontWeight = FontWeight.Bold) }
            items(devices, key = { it.address }) { device ->
                CardPanel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bluetooth, null, tint = Blue)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(device.name, color = Ink, fontWeight = FontWeight.SemiBold)
                            Text(device.address, color = Muted, fontSize = 10.sp)
                        }
                        Text("${device.rssi} dBm", color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        item {
            CardPanel {
                Text("Giới hạn hiện tại", color = Ink, fontWeight = FontWeight.Bold)
                Text("Nhìn thấy thiết bị BLE không chứng minh thiết bị hỗ trợ ứng dụng bên thứ ba đọc dữ liệu sức khỏe. Bản này chưa ghép nối hoặc lấy dữ liệu từ Band 9.",
                    color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun Health(modifier: Modifier) {
    val metrics = listOf(
        "Nhịp tim" to Icons.Default.Favorite,
        "Nồng độ oxy SpO₂" to Icons.Default.Air,
        "Giấc ngủ" to Icons.Default.Bedtime,
        "Số bước" to Icons.Default.DirectionsWalk,
        "Mức độ căng thẳng" to Icons.Default.MonitorHeart
    )
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Heading("Sức khỏe", "Dữ liệu chỉ hiển thị khi có nguồn truy cập hợp lệ") }
        item {
            CardPanel {
                Text("Chưa có nguồn dữ liệu", color = Ink, fontWeight = FontWeight.Bold)
                Text("Mi Fitness Plus hiện chưa được cấp quyền đọc dữ liệu từ Mi Fitness. Không có chỉ số nào được tự tạo.",
                    color = Muted, fontSize = 12.sp)
            }
        }
        items(metrics) { metric ->
            CardPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(metric.second, null, tint = Blue)
                    Spacer(Modifier.width(12.dp))
                    Text(metric.first, color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("—", color = Muted, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Text("Chưa có dữ liệu đồng bộ", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun Settings(modifier: Modifier) {
    var notifications by remember { mutableStateOf(false) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { Heading("Cài đặt", "Thiết lập Mi Fitness Plus") }
        item {
            CardPanel {
                Text("Thông báo", color = Ink, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Thông báo hoạt động", color = Ink)
                        Text("Dịch vụ thông báo chưa được triển khai", color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = notifications, onCheckedChange = { notifications = it })
                }
            }
        }
        item {
            CardPanel {
                Text("Thông tin ứng dụng", color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Mi Fitness Plus · phiên bản 0.1.0", color = Ink)
                Text("Honor Magic 5 · Android 16", color = Muted, fontSize = 12.sp)
                Text("Xiaomi Smart Band 9 · Firmware 2.3.98", color = Muted, fontSize = 12.sp)
            }
        }
        item {
            CardPanel {
                Text("Quyền riêng tư và an toàn", color = Ink, fontWeight = FontWeight.Bold)
                Text("Ứng dụng độc lập. Không root, không mở khóa bootloader, không sửa firmware và không thay thế Mi Fitness chính thức. Quyền Bluetooth chỉ được hỏi khi bạn chủ động quét.",
                    color = Muted, fontSize = 12.sp)
            }
        }
    }
}

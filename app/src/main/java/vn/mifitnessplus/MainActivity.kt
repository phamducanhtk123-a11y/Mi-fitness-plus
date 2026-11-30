package vn.mifitnessplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

private val Navy = Color(0xFF153B5B)
private val Blue = Color(0xFF3C91C9)
private val Canvas = Color(0xFFF3F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiFitnessPlusApp() }
    }
}

@Composable
fun MiFitnessPlusApp() {
    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tổng quan", "Thiết bị", "Sức khỏe", "Cài đặt")
    val icons = listOf(Icons.Default.Dashboard, Icons.Default.Watch, Icons.Default.Favorite, Icons.Default.Settings)
    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Blue, background = Canvas, surface = Color.White)) {
        Scaffold(containerColor = Canvas, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(selected = selected == index, onClick = { selected = index },
                        icon = { Icon(icons[index], contentDescription = label) }, label = { Text(label, fontSize = 10.sp) })
                }
            }
        }) { padding ->
            when (selected) {
                0 -> OverviewScreen(Modifier.padding(padding))
                1 -> DeviceScreen(Modifier.padding(padding))
                2 -> HealthScreen(Modifier.padding(padding))
                else -> SettingsScreen(Modifier.padding(padding))
            }
        }
    }
}

@Composable private fun ScreenTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text(subtitle, color = Color(0xFF718096), fontSize = 13.sp)
    }
}
@Composable private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), content = content)
    }
}
@Composable private fun OverviewScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { ScreenTitle("Xin chào!", "Tổng quan thiết bị và hoạt động của bạn") }
        item {
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Watch, null, tint = Blue, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Xiaomi Smart Band 9", fontWeight = FontWeight.Bold, color = Navy)
                        Text("Chưa kết nối với Mi Fitness Plus", color = Color.Gray, fontSize = 12.sp)
                    }
                    Surface(color = Color(0xFFFFF3D6), shape = RoundedCornerShape(30.dp)) {
                        Text("Chưa xác minh", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color(0xFF946200), fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Mi Fitness gốc vẫn quản lý vòng đeo tay. Ứng dụng này chưa thay thế kết nối của Xiaomi.",
                    color = Color(0xFF596579), fontSize = 12.sp)
            }
        }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("Số bước", "—", "Chưa có dữ liệu", Modifier.weight(1f))
            MetricCard("Nhịp tim", "—", "Chưa có dữ liệu", Modifier.weight(1f))
        } }
        item { Panel {
            Text("Trạng thái phát triển", fontWeight = FontWeight.Bold, color = Navy)
            Spacer(Modifier.height(8.dp))
            StatusLine("Giao diện ứng dụng", "Đã dựng khung", true)
            StatusLine("Lưu trữ dữ liệu", "Chưa triển khai", false)
            StatusLine("Bluetooth Band 9", "Chưa kiểm chứng", false)
            StatusLine("Vela Interconnect", "Chờ xác minh quyền truy cập", false)
        } }
    }
}
@Composable private fun MetricCard(title: String, value: String, note: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Color.Gray, fontSize = 12.sp)
            Text(value, color = Navy, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(note, color = Color.Gray, fontSize = 10.sp)
        }
    }
}
@Composable private fun StatusLine(title: String, status: String, complete: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (complete) Icons.Default.CheckCircle else Icons.Default.Pending, null,
            tint = if (complete) Color(0xFF26966B) else Color(0xFFB18A36), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(9.dp))
        Text(title, Modifier.weight(1f), fontSize = 13.sp)
        Text(status, color = Color.Gray, fontSize = 11.sp)
    }
}
@Composable private fun DeviceScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenTitle("Thiết bị", "Quản lý thiết bị trong phạm vi Android cho phép")
        Panel {
            Icon(Icons.Default.Watch, null, tint = Blue, modifier = Modifier.size(42.dp))
            Spacer(Modifier.height(10.dp))
            Text("Xiaomi Smart Band 9", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
            Text("Firmware ghi nhận: 2.3.98", color = Color.Gray, fontSize = 13.sp)
            Text("Mi Fitness: 3.60.0i", color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Text("Chưa thực hiện quét hoặc ghép nối. Việc kiểm tra BLE sẽ được bổ sung sau khi hoàn thiện quyền và quy trình an toàn.",
                fontSize = 12.sp, color = Color(0xFF596579))
        }
        Panel {
            Text("Nguyên tắc an toàn", fontWeight = FontWeight.Bold, color = Navy)
            Text("Không hủy ghép nối, không sửa firmware và không can thiệp Mi Fitness gốc.", fontSize = 13.sp, color = Color(0xFF596579))
        }
    }
}
@Composable private fun HealthScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenTitle("Sức khỏe", "Dữ liệu chỉ hiển thị khi có nguồn truy cập hợp lệ")
        Panel {
            Text("Chưa có dữ liệu được đồng bộ", fontWeight = FontWeight.Bold, color = Navy)
            Spacer(Modifier.height(6.dp))
            Text("Ứng dụng chưa đọc dữ liệu sức khỏe từ Mi Fitness. Có thể bổ sung nhập dữ liệu hoặc tích hợp nguồn được Android cấp quyền.",
                color = Color(0xFF596579), fontSize = 13.sp)
        }
    }
}
@Composable private fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenTitle("Cài đặt", "Thiết lập Mi Fitness Plus")
        Panel {
            Text("Thông tin ứng dụng", fontWeight = FontWeight.Bold, color = Navy)
            Spacer(Modifier.height(8.dp))
            Text("Mi Fitness Plus · phiên bản 0.1.0", fontSize = 13.sp)
            Text("Ứng dụng độc lập, không thay thế Mi Fitness chính thức.", fontSize = 12.sp, color = Color.Gray)
        }
        Panel {
            Text("Quyền riêng tư", fontWeight = FontWeight.Bold, color = Navy)
            Text("Chưa yêu cầu quyền Bluetooth, vị trí hoặc thông báo ở phiên bản khung này.", fontSize = 13.sp, color = Color(0xFF596579))
        }
    }
}

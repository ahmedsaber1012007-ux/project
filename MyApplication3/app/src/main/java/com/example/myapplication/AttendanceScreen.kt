package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Primary = Color(0xFF4F3FF5)
private val PrimaryLight = Color(0xFFE9E7FF)
private val Green = Color(0xFF16A34A)
private val GreenLight = Color(0xFFDCFCE7)
private val Red = Color(0xFFE11D2E)
private val Amber = Color(0xFFF59E0B)
private val Bg = Color(0xFFF7F8FC)
private val Border = Color(0xFFE5E7EB)
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)

enum class Status { PRESENT, ABSENT, LATE }

private fun today(): String = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())

@Composable
fun AttendanceScreen(onNavigate: (Int) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var selectedGroup by remember { mutableStateOf(0) }
        val groups = AppData.groups
        val group = groups[selectedGroup.coerceIn(0, groups.lastIndex)]
        val students = AppData.studentsOf(group.id)
        val statuses = AppData.draft

        var date by remember { mutableStateOf(today()) }
        var title by remember(group.id, AppData.sessions.size) {
            mutableStateOf("جلسة ${AppData.sessions.count { it.groupId == group.id } + 1}")
        }

        val snackbar = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        Scaffold(
            containerColor = Bg,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = { TopHeader() },
            bottomBar = { BottomBar(2, onNavigate) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "تسجيل الحضور والغياب",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                    Text("جلسة جديدة", fontSize = 12.sp, color = TextGray)
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups.size) { i ->
                            val selected = groups[i].id == group.id
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) Primary else Color.White)
                                    .border(1.dp, if (selected) Primary else Border, RoundedCornerShape(14.dp))
                                    .clickable { selectedGroup = i }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    groups[i].title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (selected) Color.White else TextDark
                                )
                                Text(
                                    "${groups[i].code} • ${groups[i].schedule}",
                                    fontSize = 10.sp,
                                    color = if (selected) Color.White.copy(alpha = 0.85f) else TextGray
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LabeledField("التاريخ", date, { date = it }, Modifier.weight(1f))
                            LabeledField("عنوان الجلسة", title, { title = it }, Modifier.weight(1f))
                        }
                    }
                }

                item {
                    val p = students.count { (statuses[it.id] ?: Status.PRESENT) == Status.PRESENT }
                    val l = students.count { statuses[it.id] == Status.LATE }
                    val a = students.count { statuses[it.id] == Status.ABSENT }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("$p حاضر", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("$l متأخر", color = TextDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("$a غائب", color = Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "تحديد الكل حاضر",
                            color = Green,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(GreenLight)
                                .clickable { students.forEach { statuses[it.id] = Status.PRESENT } }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                items(students, key = { it.id }) { student ->
                    StudentRow(
                        student = student,
                        status = statuses[student.id] ?: Status.PRESENT,
                        onChange = { statuses[student.id] = it }
                    )
                }

                item {
                    Button(
                        onClick = {
                            val record = students.associate { s ->
                                s.id to when (statuses[s.id] ?: Status.PRESENT) {
                                    Status.PRESENT -> "P"
                                    Status.ABSENT -> "A"
                                    Status.LATE -> "L"
                                }
                            }
                            AppData.saveSession(
                                group.id,
                                title.trim().ifBlank { "جلسة" },
                                date.trim().ifBlank { today() },
                                record
                            )
                            scope.launch { snackbar.showSnackbar("تم حفظ سجل الحضور ") }
                        },
                        enabled = students.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Text("حفظ سجل الحضور", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun TopHeader() {
    Surface(color = Color.White, shadowElevation = 1.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("أهلاً، ${AppData.teacherName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
            Text(AppData.termName, fontSize = 10.sp, color = TextGray)
        }
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            shape = RoundedCornerShape(50),
            textStyle = TextStyle(fontSize = 13.sp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Border,
                focusedBorderColor = Primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StudentRow(student: AppStudent, status: Status, onChange: (Status) -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        student.name.take(1),
                        color = Primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    Text(student.id, fontSize = 10.sp, color = TextGray)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusButton("حاضر", Icons.Default.Check, status == Status.PRESENT, Green, Modifier.weight(1f)) {
                    onChange(Status.PRESENT)
                }
                StatusButton("غائب", Icons.Default.Close, status == Status.ABSENT, Red, Modifier.weight(1f)) {
                    onChange(Status.ABSENT)
                }
                StatusButton("متأخر", Icons.Outlined.AccessTime, status == Status.LATE, Amber, Modifier.weight(1f)) {
                    onChange(Status.LATE)
                }
            }
        }
    }
}

@Composable
private fun StatusButton(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (selected) color else Color.White)
            .border(1.dp, if (selected) color else Border, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else TextGray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            icon, null,
            tint = if (selected) Color.White else TextGray,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun BottomBar(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        "الرئيسية" to Icons.Outlined.Dashboard,
        "المجموعات" to Icons.Outlined.Groups,
        "الحضور" to Icons.Outlined.Checklist,
        "الدرجات" to Icons.Outlined.ShowChart,
        "الإعدادات" to Icons.Outlined.Settings,
    )
    NavigationBar(containerColor = Color.White) {
        items.forEachIndexed { index, (label, icon) ->
            NavigationBarItem(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Primary,
                    selectedTextColor = Primary,
                    indicatorColor = PrimaryLight
                )
            )
        }
    }
}
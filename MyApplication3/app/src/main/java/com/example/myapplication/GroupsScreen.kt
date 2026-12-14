package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Primary = Color(0xFF4F3FF5)
private val PrimaryLight = Color(0xFFE9E7FF)
private val Green = Color(0xFF16A34A)
private val GreenLight = Color(0xFFDCFCE7)
private val Red = Color(0xFFE11D2E)
private val RedLight = Color(0xFFFEE2E2)
private val Bg = Color(0xFFF7F8FC)
private val Border = Color(0xFFE5E7EB)
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)

@Composable
fun GroupsScreen(onNavigate: (Int) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var selectedGroup by remember { mutableStateOf(0) }
        var query by remember { mutableStateOf("") }
        var showAddStudent by remember { mutableStateOf(false) }
        var showAddGroup by remember { mutableStateOf(false) }

        val groups = AppData.groups
        val group = groups[selectedGroup.coerceIn(0, groups.lastIndex)]
        val q = query.trim()
        val filtered = AppData.studentsOf(group.id).filter { it.name.contains(q) || it.id.contains(q) }

        if (showAddStudent) {
            AddStudentDialog(
                groupTitle = group.title,
                onDismiss = { showAddStudent = false },
                onAdd = { name, id ->
                    val ok = AppData.addStudent(name, id, group.id)
                    if (ok) showAddStudent = false
                    ok
                }
            )
        }
        if (showAddGroup) {
            AddGroupDialog(
                onDismiss = { showAddGroup = false },
                onAdd = { code, title, schedule ->
                    AppData.addGroup(code, title, schedule)
                    selectedGroup = AppData.groups.lastIndex
                    showAddGroup = false
                }
            )
        }

        Scaffold(
            containerColor = Bg,
            topBar = { TopHeader() },
            bottomBar = { BottomBar(1, onNavigate) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("المجموعات والطلاب", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                    Text(
                        "${groups.size} مجموعات • ${AppData.students.size} طلاب",
                        fontSize = 12.sp, color = TextGray
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showAddStudent = true },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إضافة طالب", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Outlined.PersonAdd, null, modifier = Modifier.size(16.dp))
                        }
                        OutlinedButton(
                            onClick = { showAddGroup = true },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Border),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White, contentColor = TextDark
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إضافة مجموعة جديدة", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Outlined.CreateNewFolder, null, modifier = Modifier.size(16.dp))
                        }
                    }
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
                                    groups[i].title, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                    color = if (selected) Color.White else TextDark
                                )
                                Text(
                                    "${groups[i].code} • ${groups[i].schedule}", fontSize = 10.sp,
                                    color = if (selected) Color.White.copy(alpha = 0.85f) else TextGray
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = { Text("ابحث بالاسم أو الرقم الجامعي...", fontSize = 12.sp, color = TextGray) },
                        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = TextGray) },
                        shape = RoundedCornerShape(50),
                        textStyle = TextStyle(fontSize = 13.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            unfocusedBorderColor = Border,
                            focusedBorderColor = Primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (filtered.isEmpty()) {
                            Text("لا توجد نتائج", color = TextGray, fontSize = 13.sp, modifier = Modifier.padding(20.dp))
                        } else {
                            Column {
                                filtered.forEachIndexed { index, s ->
                                    GroupStudentRow(s)
                                    if (index != filtered.lastIndex) HorizontalDivider(color = Border)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddStudentDialog(groupTitle: String, onDismiss: () -> Unit, onAdd: (String, String) -> Boolean) {
    var name by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة طالب", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("المجموعة: $groupTitle", fontSize = 12.sp, color = TextGray)
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("اسم الطالب") }, singleLine = true
                )
                OutlinedTextField(
                    value = id, onValueChange = { id = it.filter { c -> c.isDigit() }; error = false },
                    label = { Text("الرقم الجامعي") }, singleLine = true, isError = error
                )
                if (error) Text("الرقم الجامعي موجود بالفعل", color = Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (!onAdd(name.trim(), id.trim())) error = true },
                enabled = name.isNotBlank() && id.isNotBlank()
            ) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AddGroupDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مجموعة جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("اسم المجموعة (مثال: سكشن 3 - شبكات)") }, singleLine = true
                )
                OutlinedTextField(
                    value = code, onValueChange = { code = it },
                    label = { Text("كود المادة (مثال: CS301)") }, singleLine = true
                )
                OutlinedTextField(
                    value = schedule, onValueChange = { schedule = it },
                    label = { Text("الموعد (مثال: الخميس 9:00 ص)") }, singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(code.trim(), title.trim(), schedule.trim()) },
                enabled = code.isNotBlank() && title.isNotBlank() && schedule.isNotBlank()
            ) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun GroupStudentRow(s: AppStudent) {
    val att = AppData.attendancePct(s.id)
    val gr = AppData.gradePct(s.id)
    val st = if (att == null && gr == null) null else Pair(att ?: 0, gr ?: 0)
    val needsReview = st != null && (st.first < 60 || st.second < 60)

    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(PrimaryLight),
            contentAlignment = Alignment.Center
        ) { Text(s.name.take(1), color = Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp) }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
            Text(s.id, fontSize = 10.sp, color = TextGray)
            if (st != null) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val attOk = st.first >= 60
                    val gradeOk = st.second >= 60
                    Pill("الحضور ${st.first}%", if (attOk) Green else Red, if (attOk) GreenLight else RedLight)
                    Pill("الدرجات ${st.second}%", if (gradeOk) Green else Red, if (gradeOk) GreenLight else RedLight)
                }
            }
        }

        when {
            st == null -> Pill("جديد", Primary, PrimaryLight)
            needsReview -> Pill("يحتاج مراجعة", Red, RedLight)
            else -> Pill("منتظم", Green, GreenLight)
        }
        Spacer(Modifier.width(4.dp))
        Icon(Icons.Outlined.ChevronLeft, null, tint = TextGray, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun Pill(text: String, fg: Color, bg: Color) {
    Text(
        text, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
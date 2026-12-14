package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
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
private val Amber = Color(0xFFF59E0B)
private val AmberLight = Color(0xFFFEF3C7)
private val Bg = Color(0xFFF7F8FC)
private val Border = Color(0xFFE5E7EB)
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)

private data class ActiveGroup(
    val code: String,
    val title: String,
    val schedule: String,
    val students: Int,
    val avg: Int
)

@Composable
fun HomeScreen(onNavigate: (Int) -> Unit, onOpenSession: (Int) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val casesCount = AppData.reviewCases().size
        val liveGroups = AppData.groups.map { g ->
            val ids = AppData.studentsOf(g.id).map { it.id }
            val values = ids.mapNotNull { AppData.attendancePct(it) }
            val avg = if (values.isEmpty()) 0 else values.sum() / values.size
            ActiveGroup(g.code, g.title, g.schedule, ids.size, avg)
        }
        val allValues = AppData.students.mapNotNull { AppData.attendancePct(it.id) }
        val overallAvg = if (allValues.isEmpty()) 0 else allValues.sum() / allValues.size
        val recent = AppData.sessions.sortedByDescending { it.id }.take(5)

        Scaffold(
            containerColor = Bg,
            topBar = { TopHeader() },
            bottomBar = { BottomBar(0, onNavigate) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { HeroCard(casesCount, onNavigate) }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("إجمالي المجموعات", "${AppData.groups.size}", Icons.AutoMirrored.Outlined.MenuBook, Primary, PrimaryLight, Modifier.weight(1f))
                        StatCard("إجمالي الطلاب", "${AppData.students.size}", Icons.Outlined.Groups, Green, GreenLight, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("نسبة الحضور العامة", "$overallAvg%", Icons.Outlined.EventAvailable, Amber, AmberLight, Modifier.weight(1f))
                        StatCard("حالات تحتاج مراجعة", "$casesCount", Icons.Outlined.WarningAmber, Red, RedLight, Modifier.weight(1f))
                    }
                }

                item { SectionTitle("المجموعات النشطة") }
                items(liveGroups) { group ->
                    ActiveGroupCard(group, onNavigate)
                }

                item { SectionTitle("آخر الجلسات") }
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (recent.isEmpty()) {
                            Text("لا توجد جلسات بعد", color = TextGray, fontSize = 13.sp, modifier = Modifier.padding(20.dp))
                        } else {
                            Column {
                                recent.forEachIndexed { index, s ->
                                    RecentSessionRow(s) { onOpenSession(s.id) }
                                    if (index != recent.lastIndex) {
                                        HorizontalDivider(color = Border)
                                    }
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
private fun HeroCard(casesCount: Int, onNavigate: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Primary, Color(0xFF0369A1))))
            .padding(20.dp)
    ) {
        Column {
            Text(
                AppData.termName,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "صباح الخير، ${AppData.teacherName}",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "لديك $casesCount حالات تحتاج مراجعة اليوم.",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onNavigate(2) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Primary
                    )
                ) {
                    Text("تسجيل حضور الآن", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = { onNavigate(5) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )
                ) {
                    Text("عرض الحالات", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    tintBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Border),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tintBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, fontSize = 10.sp, color = TextGray)
                Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
}

@Composable
private fun ActiveGroupCard(group: ActiveGroup, onNavigate: (Int) -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(group.code, fontSize = 10.sp, color = Primary, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${group.students}", fontSize = 11.sp, color = TextGray)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Outlined.Person, null, tint = TextGray, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(group.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text(group.schedule, fontSize = 11.sp, color = TextGray)

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("متوسط الحضور", fontSize = 11.sp, color = TextGray)
                Text("${group.avg}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { group.avg / 100f },
                color = Amber,
                trackColor = Color(0xFFF1F2F6),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton("الحضور", true, Modifier.weight(1f)) { onNavigate(2) }
                PillButton("الطلاب", false, Modifier.weight(1f)) { onNavigate(1) }
                PillButton("الدرجات", false, Modifier.weight(1f)) { onNavigate(3) }
            }
        }
    }
}

@Composable
private fun PillButton(text: String, filled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (filled) Primary else Color(0xFFF1F2F6))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (filled) Color.White else TextDark
        )
    }
}

@Composable
private fun RecentSessionRow(s: AppSession, onClick: () -> Unit) {
    val groupTitle = AppData.groups.firstOrNull { it.id == s.groupId }?.title ?: ""
    val present = s.statuses.values.count { it == "P" }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(s.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text("$groupTitle • ${s.date}", fontSize = 10.sp, color = TextGray)
        }
        Text("$present/${s.statuses.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.width(4.dp))
        Icon(Icons.Outlined.ChevronLeft, null, tint = TextGray, modifier = Modifier.size(16.dp))
    }
}
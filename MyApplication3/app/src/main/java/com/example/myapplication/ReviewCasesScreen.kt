package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RPrimary = Color(0xFF4F3FF5)
private val RPrimaryLight = Color(0xFFE9E7FF)
private val RRed = Color(0xFFE11D2E)
private val RRedLight = Color(0xFFFEE2E2)
private val RGreen = Color(0xFF16A34A)
private val RGreenLight = Color(0xFFDCFCE7)
private val RAmberLight = Color(0xFFFEF3C7)
private val RAmber = Color(0xFFF59E0B)
private val RBg = Color(0xFFF7F8FC)
private val RBorder = Color(0xFFE5E7EB)
private val RDark = Color(0xFF111827)
private val RGray = Color(0xFF6B7280)

private enum class ReviewFilter(val label: String) {
    ALL("الكل"),
    ATTENDANCE("حضور أقل من 60%"),
    GRADES("درجات أقل من 50%")
}

@Composable
fun ReviewCasesScreen(onNavigate: (Int) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var filter by remember { mutableStateOf(ReviewFilter.ALL) }

        val reviewCases = AppData.reviewCases()
        val attendanceCount = reviewCases.count { it.lowAttendance }
        val gradesCount = reviewCases.count { it.lowGrade }

        val shown = when (filter) {
            ReviewFilter.ALL -> reviewCases
            ReviewFilter.ATTENDANCE -> reviewCases.filter { it.lowAttendance }
            ReviewFilter.GRADES -> reviewCases.filter { it.lowGrade }
        }

        Scaffold(
            containerColor = RBg,
            topBar = { TopHeader() },
            bottomBar = { BottomBar(-1, onNavigate) }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text("حالات تحتاج مراجعة", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = RDark)
                    Text(
                        "حضور أقل من 60% • درجات أقل من 50%",
                        fontSize = 11.sp, color = RGray
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReviewStat("حضور منخفض", attendanceCount, Icons.Outlined.EventBusy, RRed, RRedLight, Modifier.weight(1f))
                    ReviewStat("درجات منخفضة", gradesCount, Icons.Outlined.WarningAmber, RAmber, RAmberLight, Modifier.weight(1f))
                    ReviewStat("ملاحظات", 0, Icons.Outlined.ChatBubbleOutline, RPrimary, RPrimaryLight, Modifier.weight(1f))
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ReviewFilter.values().toList()) { f ->
                        val selected = f == filter
                        val label = if (f == ReviewFilter.ALL) "الكل (${reviewCases.size})" else f.label
                        Text(
                            label,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) RPrimary else Color.White)
                                .border(1.dp, if (selected) RPrimary else RBorder, RoundedCornerShape(50))
                                .clickable { filter = f }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            color = if (selected) Color.White else RDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (shown.isEmpty()) {
                    Text("لا توجد حالات 🎉", color = RGray, fontSize = 13.sp)
                } else {
                    shown.forEach { ReviewCaseCard(it) }
                }
            }
        }
    }
}

@Composable
private fun ReviewStat(
    label: String,
    value: Int,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, RBorder),
        modifier = modifier
    ) {
        Column(Modifier.padding(12.dp)) {
            Box(
                Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(bg),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp)) }
            Spacer(Modifier.height(8.dp))
            Text("$value", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = RDark)
            Text(label, fontSize = 10.sp, color = RGray)
        }
    }
}

@Composable
private fun ReviewCaseCard(c: AppData.ReviewItem) {
    val att = c.attendance ?: 0
    val grade = c.grade ?: 0

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, RBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(RRedLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        c.student.name.split(" ").take(2).joinToString(" ") { it.take(1) },
                        color = RRed, fontWeight = FontWeight.Bold, fontSize = 12.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(c.student.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RDark)
                    Text("${c.groupCode} • ${c.student.id}", fontSize = 10.sp, color = RGray)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (c.lowAttendance) ReviewTag("حضور أقل من 60%", RRed, RRedLight)
                if (c.lowGrade) ReviewTag("درجات أقل من 50%", RRed, RRedLight)
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("الحضور:", fontSize = 11.sp, color = RDark)
                ReviewTag("$att%", if (att >= 60) RGreen else RRed, if (att >= 60) RGreenLight else RRedLight)
                Spacer(Modifier.width(8.dp))
                Text("الدرجات:", fontSize = 11.sp, color = RDark)
                ReviewTag("$grade%", if (grade >= 60) RGreen else RRed, if (grade >= 60) RGreenLight else RRedLight)
            }
        }
    }
}

@Composable
private fun ReviewTag(text: String, fg: Color, bg: Color) {
    Text(
        text,
        color = fg,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
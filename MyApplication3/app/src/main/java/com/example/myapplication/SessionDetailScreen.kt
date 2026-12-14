package com.example.myapplication

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DPrimary = Color(0xFF4F3FF5)
private val DPrimaryLight = Color(0xFFE9E7FF)
private val DGreen = Color(0xFF16A34A)
private val DGreenLight = Color(0xFFDCFCE7)
private val DRed = Color(0xFFE11D2E)
private val DRedLight = Color(0xFFFEE2E2)
private val DAmber = Color(0xFFF59E0B)
private val DAmberLight = Color(0xFFFEF3C7)
private val DBg = Color(0xFFF7F8FC)
private val DBorder = Color(0xFFE5E7EB)
private val DDark = Color(0xFF111827)
private val DGray = Color(0xFF6B7280)

@Composable
fun SessionDetailScreen(sessionId: Int, onBack: () -> Unit, onNavigate: (Int) -> Unit) {
    BackHandler { onBack() }
    val session = AppData.sessions.firstOrNull { it.id == sessionId }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = DBg,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onBack() }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = DPrimary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("رجوع", color = DPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                if (session == null) {
                    Text("الجلسة غير موجودة", color = DGray)
                    return@Column
                }

                val groupTitle = AppData.groups.firstOrNull { it.id == session.groupId }?.title ?: ""
                val p = session.statuses.values.count { it == "P" }
                val l = session.statuses.values.count { it == "L" }
                val a = session.statuses.values.count { it == "A" }

                Column {
                    Text(session.title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DDark)
                    Text("$groupTitle • ${session.date}", fontSize = 12.sp, color = DGray)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountCard("حاضر", p, DGreen, DGreenLight, Modifier.weight(1f))
                    CountCard("متأخر", l, DAmber, DAmberLight, Modifier.weight(1f))
                    CountCard("غائب", a, DRed, DRedLight, Modifier.weight(1f))
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, DBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        val entries = session.statuses.entries.toList()
                        entries.forEachIndexed { index, e ->
                            val name = AppData.students.firstOrNull { it.id == e.key }?.name ?: e.key
                            val (label, fg, bg) = when (e.value) {
                                "P" -> Triple("حاضر", DGreen, DGreenLight)
                                "L" -> Triple("متأخر", DAmber, DAmberLight)
                                else -> Triple("غائب", DRed, DRedLight)
                            }
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(36.dp).clip(CircleShape).background(DPrimaryLight),
                                    contentAlignment = Alignment.Center
                                ) { Text(name.take(1), color = DPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DDark)
                                    Text(e.key, fontSize = 10.sp, color = DGray)
                                }
                                Text(
                                    label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clip(RoundedCornerShape(50)).background(bg)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (index != entries.lastIndex) HorizontalDivider(color = DBorder)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountCard(label: String, value: Int, fg: Color, bg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(bg).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("$value", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = fg)
        Text(label, fontSize = 11.sp, color = fg)
    }
}
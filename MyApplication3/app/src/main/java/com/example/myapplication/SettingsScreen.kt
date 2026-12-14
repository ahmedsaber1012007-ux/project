package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Storage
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
import kotlinx.coroutines.launch

private val SPrimary = Color(0xFF4F3FF5)
private val SRed = Color(0xFFE11D2E)
private val SRedLight = Color(0xFFFEE2E2)
private val SBg = Color(0xFFF7F8FC)
private val SBorder = Color(0xFFE5E7EB)
private val SDark = Color(0xFF111827)
private val SGray = Color(0xFF6B7280)
private val SChip = Color(0xFFEEF1F8)

@Composable
fun SettingsScreen(onNavigate: (Int) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var name by remember { mutableStateOf(AppData.teacherName) }
        var term by remember { mutableStateOf(AppData.termName) }
        var showResetDialog by remember { mutableStateOf(false) }

        val snackbar = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("إعادة ضبط البيانات", fontWeight = FontWeight.Bold) },
                text = { Text("سيتم حذف كل التعديلات (الطلاب والمجموعات والحضور والدرجات) واستعادة البيانات الافتراضية. هل أنت متأكد؟") },
                confirmButton = {
                    TextButton(onClick = {
                        AppData.resetAll()
                        name = AppData.teacherName
                        term = AppData.termName
                        showResetDialog = false
                        scope.launch { snackbar.showSnackbar("تمت إعادة ضبط كل البيانات") }
                    }) { Text("نعم، أعد الضبط", color = SRed) }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) { Text("إلغاء") }
                }
            )
        }

        Scaffold(
            containerColor = SBg,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = { TopHeader() },
            bottomBar = { BottomBar(4, onNavigate) }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column {
                    Text("الإعدادات", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SDark)
                    Text("إعدادات التطبيق وإدارة البيانات", fontSize = 12.sp, color = SGray)
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("بيانات المعيد", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SDark)
                        Spacer(Modifier.height(12.dp))

                        Text("الاسم", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SDark)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SDark),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        Text("الفصل الدراسي", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SDark)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = term,
                            onValueChange = { term = it },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SDark),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                AppData.teacherName = name.trim()
                                AppData.termName = term.trim()
                                scope.launch { snackbar.showSnackbar("تم حفظ البيانات ") }
                            },
                            enabled = name.isNotBlank() && term.isNotBlank(),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = SPrimary)
                        ) {
                            Text("حفظ", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Outlined.Save, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Storage, null, tint = SPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("البيانات المحفوظة على هذا الجهاز", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SDark)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CountChip("${AppData.groups.size}", "مجموعات", Modifier.weight(1f))
                            CountChip("${AppData.students.size}", "طلاب", Modifier.weight(1f))
                            CountChip("${AppData.sessions.size}", "جلسات", Modifier.weight(1f))
                            CountChip("${AppData.reviewCases().size}", "حالات", Modifier.weight(1f))
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SRedLight),
                    border = BorderStroke(1.dp, SRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("إعادة ضبط البيانات", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SRed)
                        Spacer(Modifier.height(4.dp))
                        Text("سيتم حذف كل التعديلات واستعادة البيانات التجريبية الافتراضية.", fontSize = 11.sp, color = SGray)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { showResetDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = SRed)
                        ) {
                            Text("إعادة ضبط البيانات الافتراضية", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountChip(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SChip)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = SDark)
        Text(label, fontSize = 10.sp, color = SGray)
    }
}
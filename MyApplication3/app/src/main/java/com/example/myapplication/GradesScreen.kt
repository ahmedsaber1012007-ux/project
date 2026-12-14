package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class GradeStudent(val id: String, val name: String, val number: String, val sectionId: Int)
data class GradeSection(val id: Int, val title: String, val subtitle: String)
data class GradeAssessment(val id: Int, val sectionId: Int, val name: String, val max: Int)

class GradesState {
    val sections: List<GradeSection>
        get() = AppData.groups.map { GradeSection(it.id, it.title, "${it.schedule} • ${it.code}") }

    val assessments get() = AppData.assessments
    val grades get() = AppData.grades

    var selectedSectionId by mutableStateOf(1)
    var selectedAssessmentId by mutableStateOf(1)

    val selectedSection: GradeSection
        get() = sections.firstOrNull { it.id == selectedSectionId } ?: sections.first()

    init {
        AppData.syncMax()

        if (AppData.grades.isEmpty()) {
            fun put(assessmentId: Int, ids: List<String>, values: List<Int>) {
                ids.forEachIndexed { i, sid -> AppData.grades["$sid|$assessmentId"] = values[i].toString() }
            }
            val s1 = listOf("20221040", "20221047", "20221054", "20221061", "20221068")
            val s2 = listOf("20221075", "20221082", "20221089", "20221096", "20221103")
            put(1, s1, listOf(9, 4, 10, 8, 5))
            put(2, s1, listOf(17, 12, 20, 15, 9))
            put(3, s1, listOf(26, 18, 29, 22, 14))
            put(4, s2, listOf(7, 10, 6, 3, 9))
            put(5, s2, listOf(14, 19, 11, 8, 18))
            put(6, s2, listOf(21, 27, 17, 12, 25))
            put(7, s2, listOf(12, 15, 9, 7, 14))
        }
    }

    val visibleStudents: List<GradeStudent>
        get() = AppData.studentsOf(selectedSection.id).map { GradeStudent(it.id, it.name, it.id, it.groupId) }

    val visibleAssessments: List<GradeAssessment>
        get() = assessments.filter { it.sectionId == selectedSection.id }

    val selectedAssessment: GradeAssessment
        get() = visibleAssessments.firstOrNull { it.id == selectedAssessmentId } ?: visibleAssessments.first()

    fun selectSection(s: GradeSection) {
        selectedSectionId = s.id
        if (visibleAssessments.isEmpty()) addAssessment("Quiz 1", 10)
        else selectedAssessmentId = visibleAssessments.first().id
    }

    fun addAssessment(name: String, max: Int) {
        val newId = (assessments.maxOfOrNull { it.id } ?: 0) + 1
        assessments.add(GradeAssessment(newId, selectedSection.id, name, max))
        AppData.assessmentMax[newId] = max
        selectedAssessmentId = newId
    }

    fun gradeOf(studentId: String) = grades["$studentId|$selectedAssessmentId"] ?: ""

    fun setGrade(studentId: String, text: String) {
        val v = text.toIntOrNull()
        if (text.isEmpty() || (v != null && v in 0..selectedAssessment.max)) {
            AppData.grades["$studentId|$selectedAssessmentId"] = text
        }
    }
}

private val GPrimary = Color(0xFF4F3FF0)
private val GNavy = Color(0xFF0F172A)
private val GGreenBg = Color(0xFFDCFCE7)
private val GGreenFg = Color(0xFF16A34A)
private val GRedBg = Color(0xFFFEE2E2)
private val GRedFg = Color(0xFFDC2626)

@Composable
fun GradesScreen(onNavigate: (Int) -> Unit) {
    val state = remember { GradesState() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (showAddDialog) {
            AddAssessmentDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, max ->
                    state.addAssessment(name, max)
                    showAddDialog = false
                }
            )
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            containerColor = Color(0xFFF8FAFC),
            topBar = { TopHeader() },
            bottomBar = { BottomBar(3, onNavigate) }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(16.dp))
                Text("إدارة الدرجات", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = GNavy)
                Text("اختر التقييم وأدخل درجات الطلاب", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(16.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.sections) { s ->
                        val sel = s.id == state.selectedSection.id
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) GPrimary else Color.White)
                                .border(1.dp, if (sel) GPrimary else Color(0xFFE5E7EB), RoundedCornerShape(14.dp))
                                .clickable { state.selectSection(s) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(s.title, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                color = if (sel) Color.White else GNavy)
                            Text(s.subtitle, fontSize = 10.sp,
                                color = if (sel) Color.White.copy(alpha = 0.85f) else Color.Gray)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.visibleAssessments, key = { it.id }) { a ->
                        val sel = a.id == state.selectedAssessmentId
                        Text(
                            "${a.name} /${a.max}",
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (sel) GPrimary.copy(alpha = 0.1f) else Color.White)
                                .border(1.dp, if (sel) GPrimary else Color(0xFFE5E7EB), RoundedCornerShape(20.dp))
                                .clickable { state.selectedAssessmentId = a.id }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            color = if (sel) GPrimary else Color.Gray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    item {
                        Text(
                            "+ تقييم جديد",
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, GPrimary, RoundedCornerShape(20.dp))
                                .clickable { showAddDialog = true }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            color = GPrimary,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        state.visibleStudents.forEach { st ->
                            StudentGradeRow(
                                student = st,
                                grade = state.gradeOf(st.id),
                                max = state.selectedAssessment.max,
                                onChange = { state.setGrade(st.id, it) }
                            )
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { scope.launch { snackbar.showSnackbar("تم حفظ الدرجات ") } },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = GPrimary)
                ) { Text("حفظ الدرجات", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AddAssessmentDialog(onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var max by remember { mutableStateOf("") }
    val maxValue = max.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تقييم جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم التقييم (مثال: Quiz 2)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = max,
                    onValueChange = { max = it.filter { c -> c.isDigit() } },
                    label = { Text("الدرجة النهائية") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(name.trim(), maxValue!!) },
                enabled = name.isNotBlank() && maxValue != null && maxValue > 0
            ) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun StudentGradeRow(
    student: GradeStudent,
    grade: String,
    max: Int,
    onChange: (String) -> Unit
) {
    val percent = grade.toIntOrNull()?.let { it * 100 / max }

    Row(
        Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(GPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(student.name.take(1), color = GPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GNavy)
            Text(student.number, fontSize = 11.sp, color = Color.Gray)
        }

        if (percent != null) {
            val good = percent >= 60
            Text(
                "$percent%",
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (good) GGreenBg else GRedBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                color = if (good) GGreenFg else GRedFg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
        }

        OutlinedTextField(
            value = grade,
            onValueChange = onChange,
            modifier = Modifier.width(76.dp),
            singleLine = true,
            textStyle = TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp)
        )
        Text(" / $max", fontSize = 12.sp, color = Color.Gray)
    }
}
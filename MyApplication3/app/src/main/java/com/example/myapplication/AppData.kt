package com.example.myapplication

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

data class AppGroup(val id: Int, val code: String, val title: String, val schedule: String)
data class AppStudent(val id: String, val name: String, val groupId: Int)
data class AppSession(
    val id: Int,
    val groupId: Int,
    val title: String,
    val date: String,
    val statuses: Map<String, String>
)

object AppData {
    private const val DEFAULT_NAME = "م. أحمد صابر"
    private const val DEFAULT_TERM = "الفصل الدراسي الأول 2026/2027"

    private fun defaultGroups() = listOf(
        AppGroup(1, "CS202", "سكشن 1 - برمجة متقدمة", "الأحد 10:00 ص"),
        AppGroup(2, "CS201", "سكشن 2 - هياكل بيانات", "الثلاثاء 12:00 م"),
    )

    private fun defaultStudents() = listOf(
        AppStudent("20221040", "أحمد محمد علي", 1),
        AppStudent("20221047", "محمود خالد إبراهيم", 1),
        AppStudent("20221054", "ياسمين حسن", 1),
        AppStudent("20221061", "بسملة أحمد", 1),
        AppStudent("20221068", "كريم عبد الله", 1),
        AppStudent("20221075", "عمر ياسر", 2),
        AppStudent("20221082", "نور الدين", 2),
        AppStudent("20221089", "مريم سعيد", 2),
        AppStudent("20221096", "يوسف طارق", 2),
        AppStudent("20221103", "هبة محمود", 2),
    )

    private fun defaultAssessments() = listOf(
        GradeAssessment(1, 1, "Quiz 1", 10),
        GradeAssessment(2, 1, "Lab Task 1", 20),
        GradeAssessment(3, 1, "Midterm", 30),
        GradeAssessment(4, 2, "Quiz 1", 10),
        GradeAssessment(5, 2, "Lab Task 1", 20),
        GradeAssessment(6, 2, "Midterm", 30),
        GradeAssessment(7, 2, "Assignment 1", 15),
    )

    private fun g1(absent: String) = listOf("20221040", "20221047", "20221054", "20221061", "20221068")
        .associateWith { if (it == absent) "A" else "P" }

    private fun g2(absent: String) = listOf("20221075", "20221082", "20221089", "20221096", "20221103")
        .associateWith { if (it == absent) "A" else "P" }

    private fun defaultSessions() = listOf(
        AppSession(1001, 1, "المحاضرة العملية 3", "11-10-2026", g1("20221068")),
        AppSession(1002, 2, "سكشن 3", "13-10-2026", g2("20221096")),
        AppSession(1003, 1, "المحاضرة العملية 4", "18-10-2026", g1("20221047")),
        AppSession(1004, 2, "سكشن 4", "20-10-2026", g2("20221096")),
    )

    val groups = mutableStateListOf<AppGroup>().apply { addAll(defaultGroups()) }
    val students = mutableStateListOf<AppStudent>().apply { addAll(defaultStudents()) }
    val assessments = mutableStateListOf<GradeAssessment>().apply { addAll(defaultAssessments()) }
    val sessions = mutableStateListOf<AppSession>().apply { addAll(defaultSessions()) }

    // (نسبة الحضور، نسبة الدرجات) للطلاب الأصليين
    val stats = mapOf(
        "20221040" to (88 to 90), "20221047" to (25 to 40), "20221054" to (100 to 97),
        "20221061" to (88 to 80), "20221068" to (38 to 52),
        "20221075" to (92 to 85), "20221082" to (70 to 66), "20221089" to (95 to 91),
        "20221096" to (45 to 58), "20221103" to (80 to 77),
    )

    fun studentsOf(groupId: Int) = students.filter { it.groupId == groupId }

    fun addStudent(name: String, id: String, groupId: Int): Boolean {
        if (students.any { it.id == id }) return false
        students.add(AppStudent(id, name, groupId))
        return true
    }

    fun addGroup(code: String, title: String, schedule: String) {
        val newId = (groups.maxOfOrNull { it.id } ?: 0) + 1
        groups.add(AppGroup(newId, code, title, schedule))
    }

    // ---------- الحضور ----------
    val attendance = mutableStateMapOf<String, String>()

    // اختيارات الحضور اللي لسه ما اتحفظتش (بتفضل لو خرجت من الشاشة)
    val draft = mutableStateMapOf<String, Status>()

    fun saveSession(groupId: Int, title: String, date: String, statuses: Map<String, String>) {
        val id = (sessions.maxOfOrNull { it.id } ?: 0) + 1
        sessions.add(AppSession(id, groupId, title, date, statuses))
        statuses.forEach { (sid, st) -> attendance["$sid|$id"] = st }
    }

    fun attendanceOf(studentId: String): Int? {
        val records = attendance.filterKeys { it.startsWith("$studentId|") }.values
        if (records.isEmpty()) return null
        val score = records.sumOf { if (it == "P") 2 else if (it == "L") 1 else 0 }
        return score * 50 / records.size
    }

    // ---------- الدرجات ----------
    val grades = mutableStateMapOf<String, String>()
    val assessmentMax = mutableStateMapOf<Int, Int>()

    fun syncMax() {
        assessments.forEach { assessmentMax[it.id] = it.max }
    }

    fun gradeOf(studentId: String): Int? {
        var got = 0
        var total = 0
        grades.forEach { (key, value) ->
            if (key.startsWith("$studentId|")) {
                val v = value.toIntOrNull()
                val max = assessmentMax[key.substringAfter("|").toIntOrNull()]
                if (v != null && max != null && max > 0) { got += v; total += max }
            }
        }
        return if (total == 0) null else got * 100 / total
    }

    // ---------- الاسم والفصل ----------
    var teacherName: String by mutableStateOf(DEFAULT_NAME)
    var termName: String by mutableStateOf(DEFAULT_TERM)

    // ---------- حالات المراجعة ----------
    data class ReviewItem(
        val student: AppStudent,
        val groupCode: String,
        val attendance: Int?,
        val grade: Int?
    ) {
        val lowAttendance get() = attendance != null && attendance < 60
        val lowGrade get() = grade != null && grade < 50
    }

    fun attendancePct(id: String): Int? = attendanceOf(id) ?: stats[id]?.first
    fun gradePct(id: String): Int? = gradeOf(id) ?: stats[id]?.second

    fun reviewCases(): List<ReviewItem> = students.mapNotNull { s ->
        val item = ReviewItem(
            s,
            groups.firstOrNull { it.id == s.groupId }?.code ?: "",
            attendancePct(s.id),
            gradePct(s.id)
        )
        if (item.lowAttendance || item.lowGrade) item else null
    }

    // ---------- إعادة الضبط ----------
    fun resetAll() {
        teacherName = DEFAULT_NAME
        termName = DEFAULT_TERM
        groups.clear(); groups.addAll(defaultGroups())
        students.clear(); students.addAll(defaultStudents())
        assessments.clear(); assessments.addAll(defaultAssessments())
        sessions.clear(); sessions.addAll(defaultSessions())
        attendance.clear()
        grades.clear()
        draft.clear()
        assessmentMax.clear()
        syncMax()
    }

    // ---------- الحفظ الدائم ----------
    private const val PREFS = "ta_app_data"
    private const val KEY = "data"

    fun toJson(): String {
        val o = JSONObject()
        o.put("teacher", teacherName)
        o.put("term", termName)
        o.put("groups", JSONArray().also { arr ->
            groups.forEach {
                arr.put(JSONObject().put("id", it.id).put("code", it.code)
                    .put("title", it.title).put("schedule", it.schedule))
            }
        })
        o.put("students", JSONArray().also { arr ->
            students.forEach {
                arr.put(JSONObject().put("id", it.id).put("name", it.name).put("groupId", it.groupId))
            }
        })
        o.put("assessments", JSONArray().also { arr ->
            assessments.forEach {
                arr.put(JSONObject().put("id", it.id).put("sectionId", it.sectionId)
                    .put("name", it.name).put("max", it.max))
            }
        })
        o.put("sessions", JSONArray().also { arr ->
            sessions.forEach {
                arr.put(JSONObject().put("id", it.id).put("groupId", it.groupId)
                    .put("title", it.title).put("date", it.date)
                    .put("statuses", JSONObject(it.statuses)))
            }
        })
        o.put("attendance", JSONObject().also { m -> attendance.forEach { (k, v) -> m.put(k, v) } })
        o.put("grades", JSONObject().also { m -> grades.forEach { (k, v) -> m.put(k, v) } })
        return o.toString()
    }

    fun save(context: Context, json: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, json).apply()
    }

    fun load(context: Context) {
        val text = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: run { syncMax(); return }
        try {
            val o = JSONObject(text)
            teacherName = o.getString("teacher")
            termName = o.getString("term")

            val g = o.getJSONArray("groups")
            groups.clear()
            for (i in 0 until g.length()) {
                val x = g.getJSONObject(i)
                groups.add(AppGroup(x.getInt("id"), x.getString("code"), x.getString("title"), x.getString("schedule")))
            }

            val s = o.getJSONArray("students")
            students.clear()
            for (i in 0 until s.length()) {
                val x = s.getJSONObject(i)
                students.add(AppStudent(x.getString("id"), x.getString("name"), x.getInt("groupId")))
            }

            val a = o.getJSONArray("assessments")
            assessments.clear()
            for (i in 0 until a.length()) {
                val x = a.getJSONObject(i)
                assessments.add(GradeAssessment(x.getInt("id"), x.getInt("sectionId"), x.getString("name"), x.getInt("max")))
            }

            val ss = o.optJSONArray("sessions")
            if (ss != null) {
                sessions.clear()
                for (i in 0 until ss.length()) {
                    val x = ss.getJSONObject(i)
                    val st = x.getJSONObject("statuses")
                    val map = HashMap<String, String>()
                    st.keys().forEach { k -> map[k] = st.getString(k) }
                    sessions.add(AppSession(x.getInt("id"), x.getInt("groupId"), x.getString("title"), x.getString("date"), map))
                }
            }

            attendance.clear()
            val att = o.getJSONObject("attendance")
            att.keys().forEach { attendance[it] = att.getString(it) }

            grades.clear()
            val gr = o.getJSONObject("grades")
            gr.keys().forEach { grades[it] = gr.getString(it) }
        } catch (e: Exception) {
            // لو الملف المحفوظ تالف، نكمل بالبيانات الحالية
        }
        syncMax()
    }
}
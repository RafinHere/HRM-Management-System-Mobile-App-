package com.rafin.hrm

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val storageFile = "hrm_data.json"
    private var employeeId = ""
    private lateinit var root: LinearLayout
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)
    private val prettyDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        seedData()
        showLogin()
    }

    private fun seedData() {
        if (getFileStreamPath(storageFile).exists()) return
        val employees = JSONArray().put(JSONObject()
            .put("id", "EMP001").put("name", "Demo Employee").put("password", "1234"))
        val salaries = JSONArray().put(JSONObject()
            .put("employeeId", "EMP001").put("month", monthFormat.format(Date()))
            .put("amount", 25000).put("status", "Paid"))
        save(JSONObject().put("employees", employees)
            .put("attendance", JSONArray()).put("salaries", salaries))
    }

    private fun load(): JSONObject = try {
        openFileInput(storageFile).bufferedReader().use { JSONObject(it.readText()) }
    } catch (_: Exception) {
        JSONObject().put("employees", JSONArray()).put("attendance", JSONArray()).put("salaries", JSONArray())
    }

    private fun save(data: JSONObject) {
        openFileOutput(storageFile, MODE_PRIVATE).bufferedWriter().use { it.write(data.toString(2)) }
    }

    private fun showLogin() {
        root = layout()
        root.gravity = android.view.Gravity.CENTER
        root.setPadding(dp(24), dp(24), dp(24), dp(24))
        root.addView(label("HRM Management System", 25, true))
        root.addView(label("Employee Login", 17, false))
        val id = EditText(this).apply { hint = "Employee ID"; setSingleLine() }
        val password = EditText(this).apply { hint = "Password"; setSingleLine(); inputType = 129 }
        root.addView(id, params()); root.addView(password, params())
        root.addView(button("Login") {
            val employees = load().optJSONArray("employees") ?: JSONArray()
            val found = (0 until employees.length()).map { employees.getJSONObject(it) }
                .firstOrNull { it.optString("id").equals(id.text.toString().trim(), true) &&
                    it.optString("password") == password.text.toString() }
            if (found == null) toast("Invalid employee ID or password.")
            else { employeeId = found.optString("id"); showHome() }
        }, params())
        root.addView(label("Demo: EMP001  |  Password: 1234", 13, false))
        setContentView(root)
    }

    private fun navigation() {
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bar.addView(button("Home") { showHome() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        bar.addView(button("Attendance") { showAttendance() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        bar.addView(button("Salary") { showSalary() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(bar)
    }

    private fun showHome() {
        root = layout()
        val data = load()
        val employees = data.optJSONArray("employees") ?: JSONArray()
        val employee = (0 until employees.length()).map { employees.getJSONObject(it) }
            .firstOrNull { it.optString("id") == employeeId }
        root.addView(label("HRM Management System", 23, true))
        root.addView(label("Welcome, ${employee?.optString("name") ?: employeeId}", 17, false))
        navigation()
        val today = dateFormat.format(Date())
        val attendance = data.optJSONArray("attendance") ?: JSONArray()
        val marked = (0 until attendance.length()).any {
            val item = attendance.getJSONObject(it)
            item.optString("employeeId") == employeeId && item.optString("date") == today
        }
        root.addView(label("Today's Attendance", 19, true))
        root.addView(label(if (marked) "Present — attendance marked" else "Not marked yet", 15, false))
        root.addView(button(if (marked) "Already Marked" else "Mark Attendance") {
            markAttendance()
        }.apply { isEnabled = !marked })
        val salary = latestSalary(data)
        root.addView(label("Latest Salary", 19, true))
        root.addView(label(if (salary == null) "No salary record" else
            "৳${salary.optDouble("amount").toLong()} • ${salary.optString("status")}", 17, true))
        root.addView(button("Logout") { employeeId = ""; showLogin() })
        setContentView(root)
    }

    private fun showAttendance() {
        root = layout()
        root.addView(label("30-Day Attendance", 23, true))
        navigation()
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(8), dp(12), dp(8)) }
        val records = load().optJSONArray("attendance") ?: JSONArray()
        val mine = (0 until records.length()).map { records.getJSONObject(it) }
            .filter { it.optString("employeeId") == employeeId }
            .sortedByDescending { it.optString("date") }.take(30)
        if (mine.isEmpty()) list.addView(label("No attendance records yet. Mark attendance from Home.", 15, false))
        mine.forEach { item ->
            list.addView(label("${item.optString("date")}  —  ${item.optString("status")}", 16, false))
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun showSalary() {
        root = layout()
        root.addView(label("Salary Management", 23, true))
        navigation()
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(8), dp(12), dp(8)) }
        val salaries = load().optJSONArray("salaries") ?: JSONArray()
        val mine = (0 until salaries.length()).map { salaries.getJSONObject(it) }
            .filter { it.optString("employeeId") == employeeId }
            .sortedByDescending { it.optString("month") }
        if (mine.isEmpty()) list.addView(label("No salary records available.", 15, false))
        mine.forEach { item ->
            list.addView(label("${item.optString("month")}  |  ৳${item.optDouble("amount").toLong()}  |  ${item.optString("status")}", 16, true))
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun markAttendance() {
        val data = load()
        val records = data.optJSONArray("attendance") ?: JSONArray()
        val today = dateFormat.format(Date())
        val exists = (0 until records.length()).any {
            val item = records.getJSONObject(it)
            item.optString("employeeId") == employeeId && item.optString("date") == today
        }
        if (exists) { toast("Attendance already marked today."); return }
        records.put(JSONObject().put("employeeId", employeeId).put("date", today).put("status", "Present"))
        data.put("attendance", records)
        save(data)
        toast("Attendance marked successfully.")
        showHome()
    }

    private fun latestSalary(data: JSONObject): JSONObject? {
        val salaries = data.optJSONArray("salaries") ?: return null
        return (0 until salaries.length()).map { salaries.getJSONObject(it) }
            .filter { it.optString("employeeId") == employeeId }
            .maxByOrNull { it.optString("month") }
    }

    private fun layout() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(18))
        setBackgroundColor(0xFFF4F6F8.toInt())
    }

    private fun label(value: String, size: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(0xFF202A33.toInt())
        if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, dp(8), 0, dp(8))
    }

    private fun button(value: String, action: () -> Unit) = Button(this).apply {
        text = value; isAllCaps = false; setOnClickListener { action() }
    }

    private fun params() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
}

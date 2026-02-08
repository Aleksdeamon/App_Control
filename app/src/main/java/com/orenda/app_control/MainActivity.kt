package com.orenda.app_control

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var reportManager: ReportManager
    private lateinit var prefs: SharedPrefsManager
    private lateinit var spinnerEmployee: Spinner
    private lateinit var spinnerMonth: Spinner
    private lateinit var spinnerYear: Spinner
    private lateinit var tabLayout: TabLayout
    private lateinit var grid: GridLayout
    private lateinit var logAdapter: LogAdapter

    private var employees = mutableListOf<String>()
    private var appliances = mutableListOf<String>()
    private var cleaning = mutableListOf<String>()
    private var delivery = mutableListOf<String>()
    private var currentTab = 0
    private var photoPath: String? = null
    private val months = listOf("Януари", "Февруари", "Март", "Април", "Май", "Юни", "Юли", "Август", "Септември", "Октомври", "Ноември", "Декември")

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == RESULT_OK) savePhoto()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "orenda-final-v10").fallbackToDestructiveMigration().build()
        reportManager = ReportManager(this); prefs = SharedPrefsManager(this)
        loadData()
        spinnerEmployee = findViewById(R.id.spinnerEmployee)
        spinnerMonth = findViewById(R.id.spinnerMonth)
        spinnerYear = findViewById(R.id.spinnerYear)
        tabLayout = findViewById(R.id.tabLayout)
        grid = findViewById(R.id.quickButtonsGrid)
        val rv = findViewById<RecyclerView>(R.id.recyclerViewLogs)
        logAdapter = LogAdapter(emptyList())
        rv.layoutManager = LinearLayoutManager(this); rv.adapter = logAdapter
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnManage).setOnClickListener { showManage() }
        findViewById<ImageButton>(R.id.btnPrint).setOnClickListener { handleReport(true) }
        findViewById<ImageButton>(R.id.btnShare).setOnClickListener { handleReport(false) }
        findViewById<Button>(R.id.btnDeleteLast).setOnClickListener { delete() }
        setupUI()
        loadLogs()
    }

    private fun setupUI() {
        spinnerEmployee.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, if(employees.isEmpty()) listOf("Добави персонал") else employees)
        spinnerMonth.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        spinnerMonth.setSelection(Calendar.getInstance().get(Calendar.MONTH))
        spinnerYear.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, (2026..2035).map { it.toString() })
        spinnerYear.setSelection(0)

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) { loadLogs() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        spinnerMonth.onItemSelectedListener = listener; spinnerYear.onItemSelectedListener = listener
        if (tabLayout.tabCount == 0) listOf("Темп.", "Почистване", "Входящ контрол", "Хигиена").forEach { tabLayout.addTab(tabLayout.newTab().setText(it)) }
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(t: TabLayout.Tab?) { currentTab = t?.position ?: 0; updateButtons(); loadLogs() }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
        updateButtons()
    }

    private fun updateButtons() {
        grid.removeAllViews()
        if (currentTab == 2) addBtn("📷 СНИМКА НА ФАКТУРА", true) { checkCam() } 
        else {
            val items = when (currentTab) { 0 -> appliances; 1 -> cleaning; else -> employees }
            items.forEach { if (!it.contains("Добави")) addBtn(it, false) { record(it) } }
        }
    }

    private fun addBtn(label: String, full: Boolean, onClick: () -> Unit) {
        val btn = Button(this).apply {
            text = label; textSize = 14f; setPadding(10, 25, 10, 25)
            layoutParams = GridLayout.LayoutParams().apply { width = if (full) GridLayout.LayoutParams.MATCH_PARENT else 0; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); setMargins(6, 6, 6, 6) }
            setOnClickListener { onClick() }
        }
        grid.addView(btn)
    }

    private fun checkCam() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.CAMERA), 100)
        else {
            val file = File(getExternalFilesDir("Pictures"), "inv_${System.currentTimeMillis()}.jpg")
            photoPath = file.absolutePath
            cameraLauncher.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)))
        }
    }

    private fun savePhoto() {
        photoPath?.let { path ->
            lifecycleScope.launch {
                val bitmap = BitmapFactory.decodeFile(path) ?: return@launch
                val out = FileOutputStream(path)
                android.graphics.Bitmap.createScaledBitmap(bitmap, 1024, (1024 * bitmap.height / bitmap.width), true).compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, out)
                out.close()
                db.logDao().insertSupply(SupplyEntry(date = now(), supplierName = "Фактура", imagePath = path, employeeName = spinnerEmployee.selectedItem.toString()))
                loadLogs()
            }
        }
    }

    private fun record(name: String) {
        val emp = spinnerEmployee.selectedItem.toString()
        if (emp.contains("Добави")) return
        lifecycleScope.launch {
            when (currentTab) {
                0 -> db.logDao().insertTemperature(TemperatureEntry(date = now(), applianceName = name, temperature = if (name.contains("Фризер")) -18.0 else 4.0, employeeName = emp, remarks = ""))
                1 -> db.logDao().insertCleaning(CleaningEntry(date = now(), areaName = name, employeeName = emp))
                3 -> db.logDao().insertHygiene(HygieneEntry(date = now(), employeeName = name, status = "ОТГОВАРЯ НА ИЗИСКВАНИЯТА"))
            }
            loadLogs()
        }
    }

    private fun loadLogs() {
        val filter = "${spinnerYear.selectedItem}-${if (spinnerMonth.selectedItemPosition + 1 < 10) "0" else ""}${spinnerMonth.selectedItemPosition + 1}"
        lifecycleScope.launch {
            val all = when (currentTab) {
                0 -> db.logDao().getAllTemperatureLogs()
                1 -> db.logDao().getAllCleaningLogs().map { TemperatureEntry(date = it.date, applianceName = it.areaName, temperature = 0.0, employeeName = it.employeeName, remarks = "ПОЧИСТЕНО") }
                2 -> db.logDao().getAllSupplyLogs().map { TemperatureEntry(date = it.date, applianceName = it.supplierName, temperature = 0.0, employeeName = it.employeeName, remarks = "СНИМКА", imagePath = it.imagePath) }
                else -> db.logDao().getAllHygieneLogs().map { TemperatureEntry(date = it.date, applianceName = "Здравен статус", temperature = 0.0, employeeName = it.employeeName, remarks = it.status) }
            }
            logAdapter.updateData(all.filter { it.date.startsWith(filter) })
        }
    }

    private fun handleReport(isPrint: Boolean) {
        val filter = "${spinnerYear.selectedItem}-${if (spinnerMonth.selectedItemPosition + 1 < 10) "0" else ""}${spinnerMonth.selectedItemPosition + 1}"
        lifecycleScope.launch {
            val all = db.logDao().getAllTemperatureLogs().filter { it.date.startsWith(filter) }
            val title = tabLayout.getTabAt(currentTab)?.text.toString()
            if (isPrint) reportManager.print(all, title, "${spinnerMonth.selectedItem} ${spinnerYear.selectedItem}")
            else reportManager.share(all, "ОРЕНДА")
        }
    }

    private fun delete() {
        lifecycleScope.launch {
            when (currentTab) { 0 -> db.logDao().deleteLastTemperature(); 1 -> db.logDao().deleteLastCleaning(); 2 -> db.logDao().deleteLastSupply(); 3 -> db.logDao().deleteLastHygiene() }
            loadLogs()
        }
    }

    private fun showManage() {
        val opt = arrayOf("➕ Персонал", "❌ Персонал", "➕ Обект", "❌ Обект")
        AlertDialog.Builder(this).setItems(opt) { _, w ->
            when (w) {
                0 -> showInp("Име") { employees.add(it); save(); setupUI() }
                1 -> showRem(employees) { save(); setupUI() }
                2 -> showInp("Обект") { val l = if(currentTab==0) appliances else if(currentTab==1) cleaning else delivery; l.add(it); save(); updateButtons() }
                3 -> { val l = if(currentTab==0) appliances else if(currentTab==1) cleaning else delivery; showRem(l) { save(); updateButtons() } }
            }
        }.show()
    }

    private fun showInp(t: String, onR: (String) -> Unit) {
        val et = EditText(this); AlertDialog.Builder(this).setTitle(t).setView(et).setPositiveButton("ОК") { _, _ -> onR(et.text.toString()) }.show()
    }

    private fun showRem(l: MutableList<String>, onU: () -> Unit) {
        if (l.isEmpty()) return
        AlertDialog.Builder(this).setTitle("Махни").setItems(l.toTypedArray()) { _, i -> l.removeAt(i); onU() }.show()
    }

    private fun save() = prefs.save(employees, appliances, cleaning, delivery)

    private fun loadData() {
        employees = prefs.load("e", ""); appliances = prefs.load("a", "Хладилник 1|Хладилник 2|Фризер")
        cleaning = prefs.load("c", "Кухня|Склад|Тоалетна"); delivery = prefs.load("d", "Стока")
    }

    private fun now() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
}

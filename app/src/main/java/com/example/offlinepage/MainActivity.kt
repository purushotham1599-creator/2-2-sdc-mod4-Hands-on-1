package com.example.offlinepage

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import kotlinx.coroutines.*
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var dao: StudentDao

    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>

    private val dataList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val name = findViewById<EditText>(R.id.name)
        val saveBtn = findViewById<Button>(R.id.saveBtn)
        listView = findViewById(R.id.listView)

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "studentDB"
        ).build()

        dao = db.studentDao()

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, dataList)
        listView.adapter = adapter

        loadData()

        saveBtn.setOnClickListener {

            val studentName = name.text.toString().trim()

            if (studentName.isNotEmpty()) {

                CoroutineScope(Dispatchers.IO).launch {

                    // Room save
                    dao.insert(Student(name = studentName))

                    // Firebase save
                    val database = FirebaseDatabase.getInstance()
                    val ref = database.getReference("students")

                    val studentMap = mapOf(
                        "name" to studentName
                    )

                    ref.push().setValue(studentMap)

                    val students = dao.getAll()

                    dataList.clear()
                    for (s in students) {
                        dataList.add(s.name)
                    }

                    runOnUiThread {
                        adapter.notifyDataSetChanged()
                        name.text.clear()
                    }
                }

            } else {
                runOnUiThread {
                    Toast.makeText(this, "Enter name", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadData() {

        CoroutineScope(Dispatchers.IO).launch {

            val students = dao.getAll()

            dataList.clear()
            for (s in students) {
                dataList.add(s.name)
            }

            runOnUiThread {
                adapter.notifyDataSetChanged()
            }
        }
    }
}
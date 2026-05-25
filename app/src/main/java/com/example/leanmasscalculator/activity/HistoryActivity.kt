package com.example.leanmasscalculator.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.leanmasscalculator.R
import com.example.leanmasscalculator.adapter.HistoryAdapter
import com.example.leanmasscalculator.database.DatabaseHelper

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvHistory: RecyclerView
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        db = DatabaseHelper(this)

        val userId  = getSharedPreferences("LeanMassPrefs", MODE_PRIVATE)
            .getInt("userId", -1)
        val records = db.getRecords(userId).toMutableList()

        rvHistory = findViewById(R.id.rvHistory)
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = HistoryAdapter(records) { record, position ->
            db.deleteRecord(record.id)
            records.removeAt(position)
            rvHistory.adapter?.notifyItemRemoved(position)
        }
    }
}
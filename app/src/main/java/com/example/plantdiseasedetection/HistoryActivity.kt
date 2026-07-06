package com.example.plantdiseasedetection

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class HistoryActivity : AppCompatActivity() {

    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var historyAdapter: HistoryAdapter
    private val historyItems = mutableListOf<HistoryItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // --- 1. SETUP THE TOOLBAR AND BACK BUTTON ---
        val toolbar: MaterialToolbar = findViewById(R.id.toolbar_history)
        toolbar.setNavigationOnClickListener {
            finish() // Closes the current activity and returns to the previous one.
        }

        // --- 2. INITIALIZE VIEWS ---
        historyRecyclerView = findViewById(R.id.recyclerViewHistory)
        tvEmptyHistory = findViewById(R.id.tv_empty_history)
        sharedPreferences = getSharedPreferences("PlantDetectionHistory", Context.MODE_PRIVATE)

        // --- 3. SETUP THE RECYCLERVIEW AND ADAPTER ---
        // Pass all three required arguments to the adapter's constructor.
        historyAdapter = HistoryAdapter(this, historyItems) { position ->
            deleteHistoryItem(position)
        }
        historyRecyclerView.layoutManager = LinearLayoutManager(this)
        historyRecyclerView.adapter = historyAdapter

        // --- 4. LOAD DATA AND UPDATE UI ---
        loadHistory()
    }

    private fun loadHistory() {
        historyItems.clear() // Clear the list before reloading to avoid duplicates

        val historyJson = sharedPreferences.getString("history_list", "[]")

        try {
            val historyArray = JSONArray(historyJson)
            // Loop backwards to show the most recent items at the top
            for (i in historyArray.length() - 1 downTo 0) {
                val itemJson = historyArray.getJSONObject(i)
                historyItems.add(
                    HistoryItem(
                        imageUri = itemJson.getString("imageUri"),
                        disease = itemJson.getString("disease"),
                        date = itemJson.getString("date")
                    )
                )
            }
        } catch (e: JSONException) {
            // If JSON is invalid, clear corrupted data to prevent future crashes
            sharedPreferences.edit().remove("history_list").apply()
            e.printStackTrace()
        }

        historyAdapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun deleteHistoryItem(position: Int) {
        // Remove item from the local list first
        historyItems.removeAt(position)

        // Convert the updated list back to a JSON array
        val newJsonArray = JSONArray()
        for (item in historyItems) {
            val itemJson = JSONObject().apply {
                put("imageUri", item.imageUri)
                put("disease", item.disease)
                put("date", item.date)
            }
            newJsonArray.put(itemJson)
        }

        // Save the new, smaller list back to SharedPreferences
        sharedPreferences.edit().putString("history_list", newJsonArray.toString()).apply()

        // Notify the adapter that an item was removed at a specific position
        historyAdapter.notifyItemRemoved(position)
        // Notify the adapter that the positions of subsequent items have changed
        historyAdapter.notifyItemRangeChanged(position, historyItems.size)

        Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show()
        updateEmptyView() // Check if the list is now empty
    }

    private fun updateEmptyView() {
        if (historyItems.isEmpty()) {
            // If list is empty, hide RecyclerView and show the "empty" message
            historyRecyclerView.visibility = View.GONE
            tvEmptyHistory.visibility = View.VISIBLE
        } else {
            // Otherwise, show RecyclerView and hide the "empty" message
            historyRecyclerView.visibility = View.VISIBLE
            tvEmptyHistory.visibility = View.GONE
        }
    }
}

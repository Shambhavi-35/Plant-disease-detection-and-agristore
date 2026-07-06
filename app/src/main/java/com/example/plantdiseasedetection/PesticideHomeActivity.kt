package com.example.plantdiseasedetection

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.plantdiseasedetection.Pesticide

class PesticideHomeActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PesticideAdapter
    private lateinit var searchBar: EditText
    private lateinit var categoryFertilizers: LinearLayout
    private lateinit var categoryPesticides: LinearLayout
    private lateinit var categoryTools: LinearLayout

    // Full product lists
    private val pesticides = listOf(
        Pesticide("Organic Neem Spray", "₹299", R.drawable.neemspray),
        Pesticide("Eco Guard Pest Killer", "₹499", R.drawable.ecogard),
        Pesticide("CropShield Bio Protect", "₹399", R.drawable.cropshiels),
        Pesticide("SafeFarm Insect Control", "₹599", R.drawable.safefarm),
        Pesticide("Agro Defender", "₹350", R.drawable.agrodefender),
        Pesticide("BioSafe Organic Control", "₹280", R.drawable.biosage),
        Pesticide("Mancozeb", "₹299", R.drawable.download),
        Pesticide("Copper oxychloride", "₹499", R.drawable.copperoxychloride),
        Pesticide("Sulfur spray", "₹399", R.drawable.sulferspray),
        Pesticide("Myclobutanil", "₹599", R.drawable.myclobutanil),
        Pesticide("Captan", "₹350", R.drawable.captan),
        Pesticide("Azoxystrobin", "₹280", R.drawable.azoxystrobin)
    )

    private val fertilizers = listOf(
        Pesticide("Nitrogen Fertilizer", "₹200", R.drawable.nitrogen),
        Pesticide("Phosphate Fertilizer", "₹250", R.drawable.phosphate),
        Pesticide("Potash Fertilizer", "₹220", R.drawable.potash),
        Pesticide("Urea", "₹220", R.drawable.urea),
        Pesticide("Calcium Nitrate", "₹220", R.drawable.calciumnitrate),
        Pesticide("Ammonium Sulphate", "₹220", R.drawable.ammoniumsulphate)
    )

    private val tools = listOf(
        Pesticide("Garden Shovel", "₹350", R.drawable.shovel),
        Pesticide("Sprayer Pump", "₹450", R.drawable.sprayer),
        Pesticide("Pruning Shears", "₹299", R.drawable.pruning),
        Pesticide("Sickle", "₹399", R.drawable.sickle),
        Pesticide("Axe", "₹259", R.drawable.axe),
        Pesticide("Plough", "₹499", R.drawable.plough),
        Pesticide("Rake", "₹199", R.drawable.rake)
    )

    // Merge all items for initial display & search
    private val allItems = pesticides + fertilizers + tools
    private val filteredList = mutableListOf<Pesticide>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_pesticide)

        recyclerView = findViewById(R.id.rv_pesticides)
        searchBar = findViewById(R.id.et_search)
        categoryFertilizers = findViewById(R.id.category_fertilizers)
        categoryPesticides = findViewById(R.id.category_pesticides)
        categoryTools = findViewById(R.id.category_tools)

        // Initialize with all items
        filteredList.addAll(allItems)

        adapter = PesticideAdapter(filteredList) { selectedItem ->
            val intent = Intent(this, PesticideActivity::class.java)
            intent.putExtra("name", selectedItem.name)
            intent.putExtra("price", selectedItem.price)
            intent.putExtra("imageRes", selectedItem.imageRes)
            startActivity(intent)
        }

        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter

        // Search across all items
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterProducts(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Category click listeners: isolate category
        categoryFertilizers.setOnClickListener { setCategory(fertilizers) }
        categoryPesticides.setOnClickListener { setCategory(pesticides) }
        categoryTools.setOnClickListener { setCategory(tools) }
    }

    // Show only selected category items
    private fun setCategory(categoryList: List<Pesticide>) {
        filteredList.clear()
        filteredList.addAll(categoryList)
        adapter.notifyDataSetChanged()
        searchBar.text.clear()
    }

    // Search always in all items
    private fun filterProducts(query: String) {
        val lowerQuery = query.lowercase()
        filteredList.clear()

        if (query.isEmpty()) {
            filteredList.addAll(allItems)
        } else {
            filteredList.addAll(allItems.filter { it.name.lowercase().contains(lowerQuery) })
        }

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "No products found", Toast.LENGTH_SHORT).show()
        }

        adapter.notifyDataSetChanged()
    }
}

// Product model
data class Pesticide(val name: String, val price: String, val imageRes: Int)

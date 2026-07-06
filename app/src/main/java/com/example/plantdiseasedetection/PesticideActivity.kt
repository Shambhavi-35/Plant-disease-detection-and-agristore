package com.example.plantdiseasedetection

import android.graphics.Paint
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import android.content.Intent


class PesticideActivity : ComponentActivity() {

    private lateinit var imgProduct: ImageView
    private lateinit var tvProductTitle: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvMrp: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvQuantity: TextView
    private lateinit var btnIncrease: ImageButton
    private lateinit var btnDecrease: ImageButton
    private lateinit var btnAddToCart: MaterialButton
    private lateinit var btnBuyNow: MaterialButton
    private lateinit var ivFavorite: ImageView
    private lateinit var ratingBar: RatingBar
    private lateinit var tvReviews: TextView
    private lateinit var spinnerUnit: Spinner
    private lateinit var rvRelated: RecyclerView

    private var quantity = 1
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pesticide)

        // Initialize views
        imgProduct = findViewById(R.id.img_product)
        tvProductTitle = findViewById(R.id.tv_product_title)
        tvPrice = findViewById(R.id.tv_price)
        tvMrp = findViewById(R.id.tv_mrp)
        tvDescription = findViewById(R.id.tv_description)
        tvQuantity = findViewById(R.id.tv_quantity)
        btnIncrease = findViewById(R.id.btn_increase)
        btnDecrease = findViewById(R.id.btn_decrease)
        btnAddToCart = findViewById(R.id.btn_add_to_cart)
        btnBuyNow = findViewById(R.id.btn_buy_now)
        ivFavorite = findViewById(R.id.iv_favorite)
        ratingBar = findViewById(R.id.ratingBar)
        tvReviews = findViewById(R.id.tv_reviews)
        spinnerUnit = findViewById(R.id.spinner_unit)
        rvRelated = findViewById(R.id.rv_related)

        // Apply strike-through to MRP
        tvMrp.paintFlags = tvMrp.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        // ✅ Get data from Intent (make sure keys match the ones in PesticideHomeActivity)
        val name = intent.getStringExtra("name") ?: "Unknown Pesticide"
        val price = intent.getStringExtra("price") ?: "₹ 0"
        val imageRes = intent.getIntExtra("imageRes", R.drawable.ic_sample_crop)

        // ✅ Set dynamic product info
        tvProductTitle.text = name
        tvPrice.text = price
        imgProduct.setImageResource(imageRes)

        // You can customize these defaults
        tvMrp.text = "₹ 499"
        tvDescription.text =
            "Effective organic pesticide for plants. Safe for crops and the environment."
        ratingBar.rating = 4.5f
        tvReviews.text = "(120 reviews)"

        // Spinner setup
        val units = resources.getStringArray(R.array.units_array)
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, units)
        spinnerUnit.adapter = spinnerAdapter

        // Quantity controls
        btnIncrease.setOnClickListener {
            quantity++
            tvQuantity.text = quantity.toString()
        }

        btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                tvQuantity.text = quantity.toString()
            } else {
                Toast.makeText(this, "Minimum 1 item required", Toast.LENGTH_SHORT).show()
            }
        }

        // Favorite toggle
        ivFavorite.setOnClickListener {
            isFavorite = !isFavorite
            if (isFavorite) {
                ivFavorite.setImageDrawable(
                    ContextCompat.getDrawable(this, android.R.drawable.btn_star_big_on)
                )
                Toast.makeText(this, "Added to Wishlist", Toast.LENGTH_SHORT).show()
            } else {
                ivFavorite.setImageDrawable(
                    ContextCompat.getDrawable(this, android.R.drawable.btn_star_big_off)
                )
                Toast.makeText(this, "Removed from Wishlist", Toast.LENGTH_SHORT).show()
            }
        }

        // Add to Cart button
        btnAddToCart.setOnClickListener {
            Toast.makeText(this, "$quantity item(s) added to cart", Toast.LENGTH_SHORT).show()
        }

        // Buy Now button
        btnBuyNow.setOnClickListener {
            val intent = Intent(this, PlaceOrderActivity::class.java)
            intent.putExtra("name", tvProductTitle.text.toString())
            intent.putExtra("price", tvPrice.text.toString())
            intent.putExtra("imageRes", R.drawable.ic_sample_crop)
            intent.putExtra("quantity", quantity)
            startActivity(intent)
        }

        // Setup related products
        setupRelatedProductsRecycler()
    }

    private fun setupRelatedProductsRecycler() {
        rvRelated.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val products = listOf(
            RelatedProduct("Sprays Buprofezin 25% EC Insecticide", "₹ 450", R.drawable.buprofezin),
            RelatedProduct("Bio Metaz Metarhizium Anisopliae Bio Pesticide", "₹ 799", R.drawable.metaz),
            RelatedProduct("Katyayani Sarvashakti Organic Pesticide", "₹ 999", R.drawable.katyayani),
            RelatedProduct("Propargite 57% ec insecticide", "₹ 650", R.drawable.propargite)
        )

        val adapter = RelatedProductAdapter(products)
        rvRelated.adapter = adapter
    }
}

// Model class for related products
data class RelatedProduct(
    val name: String,
    val price: String,
    val imageRes: Int
)

// RecyclerView Adapter
class RelatedProductAdapter(private val productList: List<RelatedProduct>) :
    RecyclerView.Adapter<RelatedProductAdapter.ViewHolder>() {

    inner class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.img_related)
        val tvName: TextView = view.findViewById(R.id.tv_related_name)
        val tvPrice: TextView = view.findViewById(R.id.tv_related_price)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_related_product, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = productList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = productList[position]
        holder.tvName.text = product.name
        holder.tvPrice.text = product.price
        holder.imgProduct.setImageResource(product.imageRes)

        holder.itemView.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "${product.name} clicked!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

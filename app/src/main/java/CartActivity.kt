package com.example.storeonline

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import androidx.cardview.widget.CardView

class CartActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var cartRecyclerView: RecyclerView
    private lateinit var emptyCartLayout: LinearLayout
    private lateinit var continueShopping: Button
    private lateinit var subtotalTextView: TextView
    private lateinit var shippingTextView: TextView
    private lateinit var totalTextView: TextView
    private lateinit var checkoutButton: Button
    private lateinit var summaryCard: CardView

    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()
    private val shippingCost = 5.00

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        initViews()
        setupToolbar()
        setupRecyclerView()
        loadCartItems()
        setupListeners()
        updateTotals()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        cartRecyclerView = findViewById(R.id.cartRecyclerView)
        emptyCartLayout = findViewById(R.id.emptyCartLayout)
        continueShopping = findViewById(R.id.continueShopping)
        subtotalTextView = findViewById(R.id.subtotalTextView)
        shippingTextView = findViewById(R.id.shippingTextView)
        totalTextView = findViewById(R.id.totalTextView)
        checkoutButton = findViewById(R.id.checkoutButton)
        summaryCard = findViewById(R.id.summaryCard)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Mi carrito"
        }

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            cartItems,
            onQuantityChanged = { updateTotals() },
            onItemRemoved = { item ->
                removeCartItem(item)
            }
        )

        cartRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CartActivity)
            adapter = cartAdapter
        }
    }

    private fun loadCartItems() {
        cartItems.clear()
        cartItems.addAll(
            listOf(
                CartItem(Product(1, "Laptop HP", "Laptop 15.6 pulgadas, 8GB RAM", 1299.99), 1),
                CartItem(Product(2, "Audífonos Bluetooth", "Inalámbricos, con cancelación de ruido", 149.99), 2),
                CartItem(Product(3, "Teclado Mecánico RGB", "Switches azules retroiluminado", 89.99), 1)
            )
        )

        cartAdapter.notifyDataSetChanged()
        checkEmptyCart()
    }

    private fun setupListeners() {
        checkoutButton.setOnClickListener {
            if (cartItems.isNotEmpty()) {
                processCheckout()
            } else {
                Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
            }
        }

        continueShopping.setOnClickListener {
            finish()
        }
    }

    private fun removeCartItem(item: CartItem) {
        val position = cartItems.indexOf(item)
        if (position != -1) {
            cartItems.removeAt(position)
            cartAdapter.notifyItemRemoved(position)
            cartAdapter.notifyItemRangeChanged(position, cartItems.size)
            updateTotals()
            checkEmptyCart()
            Toast.makeText(this, "${item.product.name} eliminado del carrito", Toast.LENGTH_SHORT).show()
        }
    }

    private fun processCheckout() {
        val total = calculateTotal()
        Toast.makeText(this, "Procesando pago de $${String.format("%.2f", total)}...", Toast.LENGTH_LONG).show()
        // Aquí iría la lógica de pago o conexión a API
    }

    private fun updateTotals() {
        val subtotal = calculateSubtotal()
        val total = calculateTotal()

        subtotalTextView.text = String.format("$%.2f", subtotal)
        shippingTextView.text = String.format("$%.2f", shippingCost)
        totalTextView.text = String.format("$%.2f", total)
    }

    private fun calculateSubtotal(): Double {
        return cartItems.sumOf { it.product.price * it.quantity }
    }

    private fun calculateTotal(): Double {
        return calculateSubtotal() + if (cartItems.isNotEmpty()) shippingCost else 0.0
    }

    private fun checkEmptyCart() {
        if (cartItems.isEmpty()) {
            cartRecyclerView.visibility = View.GONE
            emptyCartLayout.visibility = View.VISIBLE
            summaryCard.visibility = View.GONE
        } else {
            cartRecyclerView.visibility = View.VISIBLE
            emptyCartLayout.visibility = View.GONE
            summaryCard.visibility = View.VISIBLE
        }
    }
}

// Clases de datos
data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double
)

data class CartItem(
    val product: Product,
    var quantity: Int
)
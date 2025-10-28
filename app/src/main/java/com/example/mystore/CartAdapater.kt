// File: CartAdapter.kt
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.animation.with
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.error
import androidx.recyclerview.widget.RecyclerView
import androidx.wear.compose.material.placeholder
import com.bumptech.glide.Glide // Biblioteca popular para cargar imágenes. ¡Añádela a tu build.gradle!

// 1. Define una interfaz para manejar los eventos de clic
interface CartItemListener {
    fun onIncreaseQuantity(item: CartItem)
    fun onDecreaseQuantity(item: CartItem)
    fun onDeleteItem(item: CartItem)
}

class CartAdapter(
    private val context: Context,
    private var cartItems: MutableList<CartItem>,
    private val listener: CartItemListener // Tu Activity/Fragment implementará esta interfaz
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    // 2. ViewHolder para mantener las referencias a las vistas de item_cart.xml
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val productImageView: ImageView = view.findViewById(R.id.productImageView)
        val productNameTextView: TextView = view.findViewById(R.id.productNameTextView)
        val productPriceTextView: TextView = view.findViewById(R.id.productPriceTextView)
        val quantityTextView: TextView = view.findViewById(R.id.quantityTextView)
        val increaseQuantityButton: ImageButton = view.findViewById(R.id.increaseQuantityButton)
        val decreaseQuantityButton: ImageButton = view.findViewById(R.id.decreaseQuantityButton)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)
    }

    // 3. Crea nuevas vistas (invocado por el layout manager)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Infla el layout XML para cada ítem
        val view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false)
        return ViewHolder(view)
    }

    // 4. Vincula los datos con las vistas del ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentItem = cartItems[position]

        // Asigna los datos del producto a las vistas
        holder.productNameTextView.text = currentItem.name
        holder.productPriceTextView.text = String.format("$%.2f", currentItem.price * currentItem.quantity) // Precio total por cantidad
        holder.quantityTextView.text = currentItem.quantity.toString()

        // Cargar la imagen del producto usando Glide
        Glide.with(context)
            .load(currentItem.imageUrl)
            .placeholder(R.drawable.ic_image_placeholder) // Un placeholder mientras carga
            .error(R.drawable.ic_image_error)       // Una imagen de error si falla la carga
            .into(holder.productImageView)

        // 5. Configura los listeners para los botones
        holder.increaseQuantityButton.setOnClickListener {
            listener.onIncreaseQuantity(currentItem)
        }

        holder.decreaseQuantityButton.setOnClickListener {
            // Solo disminuir si la cantidad es mayor que 1
            if (currentItem.quantity > 1) {
                listener.onDecreaseQuantity(currentItem)
            } else {
                // Si la cantidad es 1, disminuir es lo mismo que eliminar
                listener.onDeleteItem(currentItem)
            }
        }

        holder.deleteButton.setOnClickListener {
            listener.onDeleteItem(currentItem)
        }
    }

    // 6. Devuelve el número total de ítems en la lista
    override fun getItemCount(): Int {
        return cartItems.size
    }

    // 7. Método para actualizar la lista desde la Activity/Fragment
    fun updateItems(newItems: List<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newItems)
        notifyDataSetChanged() // Notifica al adaptador que los datos han cambiado
    }
}

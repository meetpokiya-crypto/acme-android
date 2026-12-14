package com.acme.shop.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.acme.shop.R
import com.acme.shop.data.Pricing
import com.acme.shop.data.Product
import com.acme.shop.databinding.ItemProductBinding

class ProductAdapter(private val onAdd: (Product) -> Unit) : RecyclerView.Adapter<ProductAdapter.Holder>() {

    private var items: List<Product> = emptyList()

    class Holder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(list: List<Product>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val product = items[position]
        val b = holder.binding
        b.productName.text = product.name
        b.productPrice.text = Pricing.money(product.price)
        b.addToCartButton.isEnabled = product.inStock
        b.addToCartButton.setText(if (product.inStock) R.string.add_to_cart else R.string.out_of_stock)
        b.addToCartButton.setOnClickListener { onAdd(product) }
    }
}

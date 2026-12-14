package com.acme.shop.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.acme.shop.data.Cart
import com.acme.shop.databinding.ItemCartBinding

class CartAdapter(
    private val onIncrease: (Int) -> Unit,
    private val onDecrease: (Int) -> Unit,
    private val onRemove: (Int) -> Unit,
) : RecyclerView.Adapter<CartAdapter.Holder>() {

    private var lines: List<Cart.Line> = emptyList()

    class Holder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(list: List<Cart.Line>) {
        lines = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = lines.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val line = lines[position]
        val b = holder.binding
        b.cartItemName.text = line.product.name
        b.cartItemQty.text = line.quantity.toString()
        b.increaseQtyButton.setOnClickListener { onIncrease(line.product.id) }
        b.decreaseQtyButton.setOnClickListener { onDecrease(line.product.id) }
        b.removeItemButton.setOnClickListener { onRemove(line.product.id) }
    }
}

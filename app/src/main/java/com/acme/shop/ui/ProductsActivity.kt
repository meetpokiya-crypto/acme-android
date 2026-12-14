package com.acme.shop.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.acme.shop.R
import com.acme.shop.data.Cart
import com.acme.shop.data.Catalog
import com.acme.shop.data.Session
import com.acme.shop.databinding.ActivityProductsBinding

class ProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding
    private val adapter = ProductAdapter { product ->
        if (Cart.add(product)) {
            binding.addedMessage.text = getString(R.string.added_to_cart, product.name)
            binding.addedMessage.visibility = View.VISIBLE
        }
        showCartSummary()
    }
    private var category = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.inflateMenu(R.menu.products_menu)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_cart -> startActivity(Intent(this, CartActivity::class.java))
                R.id.action_settings -> startActivity(Intent(this, SettingsActivity::class.java))
            }
            true
        }
        binding.welcomeText.text = getString(R.string.welcome_back, Session.firstName())
        binding.productList.layoutManager = LinearLayoutManager(this)
        binding.productList.adapter = adapter
        binding.searchInput.doAfterTextChanged { refresh() }
        binding.categoryFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                category = Catalog.CATEGORIES[position]
                refresh()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        // The list loads like a network call: the spinner first, then the products.
        binding.productList.visibility = View.GONE
        Handler(Looper.getMainLooper()).postDelayed({
            binding.loading.visibility = View.GONE
            binding.productList.visibility = View.VISIBLE
            refresh()
        }, Catalog.LOAD_DELAY_MS)
    }

    override fun onResume() {
        super.onResume()
        showCartSummary()
    }

    private fun refresh() {
        if (binding.loading.visibility == View.VISIBLE) return
        val items = Catalog.search(this, binding.searchInput.text.toString(), category)
        adapter.submit(items)
        binding.emptyResults.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showCartSummary() {
        binding.cartSummary.text = getString(R.string.cart_summary, Cart.itemCount)
    }
}

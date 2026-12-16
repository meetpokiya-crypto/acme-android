package com.acme.shop.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.acme.shop.R
import com.acme.shop.data.Cart
import com.acme.shop.data.Pricing
import com.acme.shop.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private val adapter = CartAdapter(
        onIncrease = { id ->
            if (!Cart.increase(id)) {
                binding.qtyError.text = getString(R.string.qty_limit, Cart.QTY_MAX)
                binding.qtyError.visibility = View.VISIBLE
            }
            render()
        },
        onDecrease = { id -> Cart.decrease(id); binding.qtyError.visibility = View.GONE; render() },
        onRemove = { id -> Cart.remove(id); render() },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.cartList.layoutManager = LinearLayoutManager(this)
        binding.cartList.adapter = adapter
        // The coupon is applied from the keyboard's Done key: the Apply button is gone.
        binding.couponInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { applyCoupon(); true } else false
        }
        binding.checkoutButton.setOnClickListener { startActivity(Intent(this, CheckoutActivity::class.java)) }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun applyCoupon() {
        val code = binding.couponInput.text.toString()
        val ok = Cart.applyCoupon(code)
        binding.couponMessage.text = if (ok) getString(R.string.coupon_applied, code.trim().uppercase()) else getString(R.string.coupon_invalid)
        binding.couponMessage.setTextColor(ContextCompat.getColor(this, if (ok) R.color.acme_success else R.color.acme_error))
        binding.couponMessage.visibility = View.VISIBLE
        render()
    }

    private fun render() {
        adapter.submit(Cart.lines.toList())
        val empty = Cart.lines.isEmpty()
        binding.emptyCartText.visibility = if (empty) View.VISIBLE else View.GONE
        binding.cartFooter.visibility = if (empty) View.GONE else View.VISIBLE
        val t = Cart.totals()
        binding.subtotalValue.text = getString(R.string.subtotal) + ": " + Pricing.money(t.subtotal)
        binding.discountValue.text = getString(R.string.discount) + ": -" + Pricing.money(t.discount)
        binding.discountValue.visibility = if (t.discount > 0) View.VISIBLE else View.GONE
        binding.taxValue.text = getString(R.string.tax) + ": " + Pricing.money(t.tax)
        binding.shippingValue.text = getString(R.string.shipping) + ": " +
            if (t.shipping == 0.0) getString(R.string.shipping_free) else Pricing.money(t.shipping)
        binding.totalValue.text = getString(R.string.total) + ": " + Pricing.money(t.total)
    }
}

package com.acme.shop.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.acme.shop.R
import com.acme.shop.data.Cart
import com.acme.shop.data.Orders
import com.acme.shop.data.Pricing
import com.acme.shop.data.Validators
import com.acme.shop.databinding.ActivityCheckoutBinding

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.orderTotal.text = getString(R.string.total) + ": " + Pricing.money(Cart.totals().total)
        binding.placeOrderButton.setOnClickListener { placeOrder() }
    }

    private fun placeOrder() {
        val card = Validators.digits(binding.cardNumberInput.text.toString())
        val error = when {
            binding.fullNameInput.text.isNullOrBlank() -> getString(R.string.error_name_required)
            binding.addressInput.text.isNullOrBlank() -> getString(R.string.error_address_required)
            !Validators.isCardNumber(card) -> getString(R.string.error_card_invalid)
            Validators.DECLINED_CARDS.contains(card) -> getString(R.string.error_card_declined)
            else -> null
        }
        if (error != null) {
            binding.checkoutError.text = error
            binding.checkoutError.visibility = View.VISIBLE
            return
        }
        val orderNumber = Orders.place()
        Cart.clear()
        startActivity(Intent(this, OrderConfirmationActivity::class.java).putExtra(OrderConfirmationActivity.EXTRA_ORDER, orderNumber))
        finish()
    }
}

package com.acme.shop.data

import java.util.Locale

/** Prices, coupons, tax and shipping: the same rules as the Acme web shop. */
object Pricing {
    const val TAX_RATE = 0.08
    const val FREE_SHIPPING_THRESHOLD = 100.0
    const val SHIPPING_FEE = 7.99

    /** Coupon code to percent off. */
    val COUPONS = mapOf(
        "SAVE10" to 10,
        "WELCOME5" to 5,
    )

    data class Totals(val subtotal: Double, val discount: Double, val tax: Double, val shipping: Double, val total: Double)

    fun totals(subtotal: Double, coupon: String?): Totals {
        val percent = coupon?.let { COUPONS[it] } ?: 0
        val discount = round(subtotal * percent / 100.0)
        val taxed = subtotal - discount
        val tax = round(taxed * TAX_RATE)
        val shipping = if (subtotal == 0.0 || subtotal >= FREE_SHIPPING_THRESHOLD) 0.0 else SHIPPING_FEE
        return Totals(subtotal, discount, tax, shipping, round(taxed + tax + shipping))
    }

    fun money(value: Double): String = String.format(Locale.US, "$%.2f", value)

    private fun round(v: Double) = Math.round(v * 100.0) / 100.0
}

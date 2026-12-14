package com.acme.shop.data

/** The shopping cart of this app run. */
object Cart {
    /** At most this many of one product. */
    const val QTY_MAX = 10

    data class Line(val product: Product, var quantity: Int)

    val lines = mutableListOf<Line>()
    var coupon: String? = null
        private set

    val itemCount: Int get() = lines.sumOf { it.quantity }
    val subtotal: Double get() = lines.sumOf { it.product.price * it.quantity }

    fun add(product: Product): Boolean {
        val line = lines.firstOrNull { it.product.id == product.id }
        if (line == null) {
            lines.add(Line(product, 1))
            return true
        }
        if (line.quantity >= QTY_MAX) return false
        line.quantity++
        return true
    }

    /** False when the line is already at QTY_MAX. */
    fun increase(productId: Int): Boolean {
        val line = lines.firstOrNull { it.product.id == productId } ?: return false
        if (line.quantity >= QTY_MAX) return false
        line.quantity++
        return true
    }

    fun decrease(productId: Int) {
        val line = lines.firstOrNull { it.product.id == productId } ?: return
        line.quantity--
        if (line.quantity <= 0) lines.remove(line)
    }

    fun remove(productId: Int) {
        lines.removeAll { it.product.id == productId }
    }

    /** True when the code is a known coupon. */
    fun applyCoupon(code: String): Boolean {
        val c = code.trim().uppercase()
        if (!Pricing.COUPONS.containsKey(c)) return false
        coupon = c
        return true
    }

    fun clear() {
        lines.clear()
        coupon = null
    }

    fun totals() = Pricing.totals(subtotal, coupon)
}

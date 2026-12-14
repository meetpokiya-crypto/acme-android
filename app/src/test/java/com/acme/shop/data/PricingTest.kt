package com.acme.shop.data

import org.junit.Assert.assertEquals
import org.junit.Test

class PricingTest {

    @Test
    fun taxIsAddedToTheSubtotal() {
        val t = Pricing.totals(50.0, null)
        assertEquals(4.0, t.tax, 0.001)
        assertEquals(61.99, t.total, 0.001) // 50 + 4 tax + 7.99 shipping
    }

    @Test
    fun shippingIsFreeFromOneHundredDollars() {
        assertEquals(0.0, Pricing.totals(100.0, null).shipping, 0.001)
        assertEquals(Pricing.SHIPPING_FEE, Pricing.totals(99.99, null).shipping, 0.001)
    }

    @Test
    fun save10TakesTenPercentOff() {
        val t = Pricing.totals(80.0, "SAVE10")
        assertEquals(8.0, t.discount, 0.001)
        assertEquals(5.76, t.tax, 0.001) // 8% of 72
    }
}

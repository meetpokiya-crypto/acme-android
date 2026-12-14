package com.acme.shop.data

/** Form checks. The messages are string resources, so they are translated with the app. */
object Validators {
    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun isEmail(value: String) = EMAIL.matches(value.trim())

    /** A card number: 16 digits, spaces allowed. */
    fun isCardNumber(value: String) = value.replace(" ", "").let { it.length == 16 && it.all(Char::isDigit) }

    /** Test card numbers the payment service always declines. */
    val DECLINED_CARDS = setOf("4000000000000002")

    fun digits(value: String) = value.filter(Char::isDigit)
}

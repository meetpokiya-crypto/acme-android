package com.acme.shop.data

/** Orders placed in this app run, numbered ACME-1001, ACME-1002, ... */
object Orders {
    private var next = 1001

    fun place(): String = "ACME-" + next++
}

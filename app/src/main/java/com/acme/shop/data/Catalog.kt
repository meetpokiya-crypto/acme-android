package com.acme.shop.data

import android.content.Context
import org.json.JSONObject

/**
 * The product catalog, read from assets/products.json: the same shape the Acme API returns
 * ({"products": [{"id", "name", "category", "price", "inStock"}]}).
 */
object Catalog {
    /** How long the product list takes to load, like a network call. */
    const val LOAD_DELAY_MS = 600L

    val CATEGORIES = listOf("all", "electronics", "home", "books")

    private var cache: List<Product>? = null

    fun products(context: Context): List<Product> {
        cache?.let { return it }
        val json = context.assets.open("products.json").bufferedReader().use { it.readText() }
        val items = JSONObject(json).getJSONArray("products")
        val list = (0 until items.length()).map { i ->
            val p = items.getJSONObject(i)
            Product(
                id = p.getInt("id"),
                name = p.getString("name"),
                category = p.getString("category"),
                price = p.getDouble("price"),
                inStock = p.getBoolean("inStock"),
            )
        }
        cache = list
        return list
    }

    fun find(context: Context, id: Int): Product? = products(context).firstOrNull { it.id == id }

    fun search(context: Context, query: String, category: String): List<Product> {
        val q = query.trim().lowercase()
        return products(context).filter { p ->
            (category == "all" || p.category == category) && (q.isEmpty() || p.name.lowercase().contains(q))
        }
    }
}

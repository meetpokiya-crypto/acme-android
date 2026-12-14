package com.acme.shop.data

import android.content.Context

/** Demo sign-in: one account, a lockout after too many wrong passwords, and "Keep me signed in". */
object Session {
    const val DEMO_EMAIL = "demo@acme.test"
    const val DEMO_PASSWORD = "Passw0rd!"
    const val DEMO_NAME = "Demo Shopper"
    const val MAX_ATTEMPTS = 5

    private const val PREFS = "acme_session"
    private var failedAttempts = 0
    var email: String? = null
        private set

    enum class Result { OK, WRONG, LOCKED }

    fun signIn(context: Context, email: String, password: String, remember: Boolean): Result {
        if (failedAttempts >= MAX_ATTEMPTS) return Result.LOCKED
        if (email.trim().lowercase() != DEMO_EMAIL || password != DEMO_PASSWORD) {
            failedAttempts++
            return if (failedAttempts >= MAX_ATTEMPTS) Result.LOCKED else Result.WRONG
        }
        failedAttempts = 0
        this.email = DEMO_EMAIL
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("remember", remember).putString("email", DEMO_EMAIL).apply()
        return Result.OK
    }

    /** Signed in from an earlier run with "Keep me signed in". */
    fun restore(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("remember", false)) return false
        email = prefs.getString("email", null)
        return email != null
    }

    fun signOut(context: Context) {
        email = null
        Cart.clear()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun firstName(): String = DEMO_NAME.substringBefore(' ')
}

package com.acme.shop.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.acme.shop.R
import com.acme.shop.data.Session
import com.acme.shop.data.Validators
import com.acme.shop.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Session.restore(this)) {
            openProducts()
            return
        }
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.loginButton.setOnClickListener { signIn() }
    }

    private fun signIn() {
        val email = binding.emailInput.text.toString()
        val password = binding.passwordInput.text.toString()
        val error = when {
            email.isBlank() -> getString(R.string.error_email_required)
            !Validators.isEmail(email) -> getString(R.string.error_email_invalid)
            password.isEmpty() -> getString(R.string.error_password_required)
            else -> null
        }
        if (error != null) {
            showError(error)
            return
        }
        when (Session.signIn(this, email, password, binding.rememberSwitch.isChecked)) {
            Session.Result.OK -> openProducts()
            Session.Result.WRONG -> showError(getString(R.string.error_wrong_credentials))
            Session.Result.LOCKED -> showError(getString(R.string.error_locked))
        }
    }

    private fun showError(message: String) {
        binding.loginError.text = message
        binding.loginError.visibility = View.VISIBLE
    }

    private fun openProducts() {
        startActivity(Intent(this, ProductsActivity::class.java))
        finish()
    }
}

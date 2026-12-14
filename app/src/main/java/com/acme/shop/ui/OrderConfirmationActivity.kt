package com.acme.shop.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.acme.shop.R

/**
 * Built with Jetpack Compose. testTagsAsResourceId makes each testTag the element's resource-id for Appium
 * (as "confirmation_title", without the package).
 */
class OrderConfirmationActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ORDER = "order_number"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val order = intent.getStringExtra(EXTRA_ORDER).orEmpty()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                    Column(
                        modifier = Modifier.safeDrawingPadding().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.order_thanks),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.testTag("confirmation_title"),
                        )
                        Text(
                            text = stringResource(R.string.order_number, order),
                            modifier = Modifier.testTag("order_number"),
                        )
                        Button(
                            onClick = { continueShopping() },
                            modifier = Modifier.testTag("continue_shopping"),
                        ) {
                            Text(stringResource(R.string.continue_shopping))
                        }
                    }
                }
            }
        }
    }

    private fun continueShopping() {
        startActivity(Intent(this, ProductsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        finish()
    }
}

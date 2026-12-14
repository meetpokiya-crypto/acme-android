# Test cases for the Android app

Create these in TestGrid (scriptless) for the project version that uses the **Acme Shop** build (com.acme.shop).
The ids (AUTH-01, CART-03, ...) are the ones the answer keys in [CODE_CHANGE_SCENARIOS.md](CODE_CHANGE_SCENARIOS.md) use.

* **Main locator** is what the step finds the element by. **Fallback** goes in the element's auto-heal locators.
  Keep them as written: some scenarios rename only the main locator, and the answer key says what auto-heal does then.
* Every test case starts at step 0, Launch the app (com.acme.shop), with the app freshly installed (signed out, empty cart).
* Demo account: `demo@acme.test` / `Passw0rd!`.

## Test function: Sign in

The test cases marked *signs in first* call this function as step 1, so its steps are 1.1 to 1.4.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 1 | Type | Email field | resource id `com.acme.shop:id/email_input` | xpath `//android.widget.EditText[@text='Email']` | "demo@acme.test" |
| 2 | Type | Password field | resource id `com.acme.shop:id/password_input` | xpath `//android.widget.EditText[@text='Password']` | "Passw0rd!" |
| 3 | Tap | Sign in button | resource id `com.acme.shop:id/login_button` | xpath `//android.widget.Button[@text='Sign in']` |  |
| 4 | Wait for visible | Welcome text | resource id `com.acme.shop:id/welcome_text` |  |  |

## AUTH-01: Sign in with the demo account

Starts on the sign-in screen.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 1 | Type | Email field | resource id `com.acme.shop:id/email_input` | xpath `//android.widget.EditText[@text='Email']` | "demo@acme.test" |
| 2 | Type | Password field | resource id `com.acme.shop:id/password_input` |  | "Passw0rd!" |
| 3 | Tap | Sign in button | resource id `com.acme.shop:id/login_button` | xpath `//android.widget.Button[@text='Sign in']` |  |
| 4 | Check text = | Welcome text | resource id `com.acme.shop:id/welcome_text` |  | "Welcome back, Demo" |

## AUTH-02: A wrong password shows an error

Starts on the sign-in screen.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 1 | Type | Email field | resource id `com.acme.shop:id/email_input` |  | "demo@acme.test" |
| 2 | Type | Password field | resource id `com.acme.shop:id/password_input` |  | "wrong-password" |
| 3 | Tap | Sign in button | resource id `com.acme.shop:id/login_button` | xpath `//android.widget.Button[@text='Sign in']` |  |
| 4 | Check text = | Login error | resource id `com.acme.shop:id/login_error` |  | "Wrong email or password." |

## AUTH-03: An empty email is refused

Starts on the sign-in screen.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 1 | Tap | Sign in button | resource id `com.acme.shop:id/login_button` | xpath `//android.widget.Button[@text='Sign in']` |  |
| 2 | Check text = | Login error | resource id `com.acme.shop:id/login_error` |  | "Email is required." |

## AUTH-04: "Keep me signed in" survives a relaunch

Starts on the sign-in screen.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 1 | Type | Email field | resource id `com.acme.shop:id/email_input` |  | "demo@acme.test" |
| 2 | Type | Password field | resource id `com.acme.shop:id/password_input` |  | "Passw0rd!" |
| 3 | Tap | Keep me signed in switch | resource id `com.acme.shop:id/remember_switch` | xpath `//android.widget.Switch[@text='Keep me signed in']` |  |
| 4 | Tap | Sign in button | resource id `com.acme.shop:id/login_button` | xpath `//android.widget.Button[@text='Sign in']` |  |
| 5 | Wait for visible | Welcome text | resource id `com.acme.shop:id/welcome_text` |  |  |
| 6 | Relaunch app |  |  |  |  |
| 7 | Check text contains | Welcome text | resource id `com.acme.shop:id/welcome_text` |  | "Welcome back" |

## PROD-01: Search finds a product

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Type | Search field | resource id `com.acme.shop:id/search_input` | xpath `//android.widget.EditText[@text='Search products']` | "lamp" |
| 3 | Check text = | Product name | resource id `com.acme.shop:id/product_name` |  | "Desk Lamp" |

## PROD-02: Filter by category

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Tap | Category filter | resource id `com.acme.shop:id/category_filter` |  |  |
| 3 | Tap | Books option | xpath `//android.widget.TextView[@text='Books']` |  |  |
| 4 | Check text = | Product name | resource id `com.acme.shop:id/product_name` |  | "Kotlin in Action" |

## PROD-03: An out-of-stock product cannot be added

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Type | Search field | resource id `com.acme.shop:id/search_input` | xpath `//android.widget.EditText[@text='Search products']` | "blanket" |
| 3 | Check text = | Add to cart button | resource id `com.acme.shop:id/add_to_cart_button` |  | "Out of stock" |

## CART-01: Add to cart updates the cart count

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Tap | Add to cart button (first product) | resource id `com.acme.shop:id/add_to_cart_button` | xpath `(//android.widget.Button[@text='Add to cart'])[1]` |  |
| 3 | Check text = | Added message | resource id `com.acme.shop:id/added_message` |  | "Wireless Headphones added to cart." |
| 4 | Check text = | Cart summary | resource id `com.acme.shop:id/cart_summary` |  | "Cart (1)" |

## CART-02: Cart totals: tax and shipping

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Type | Search field | resource id `com.acme.shop:id/search_input` |  | "mug" |
| 3 | Tap | Add to cart button | resource id `com.acme.shop:id/add_to_cart_button` |  |  |
| 4 | Tap | Cart (toolbar) | resource id `com.acme.shop:id/action_cart` | xpath `//android.widget.Button[@text='CART']` |  |
| 5 | Check text = | Subtotal | resource id `com.acme.shop:id/subtotal_value` |  | "Subtotal: $12.00" |
| 6 | Check text = | Tax | resource id `com.acme.shop:id/tax_value` |  | "Tax: $0.96" |
| 7 | Check text = | Shipping | resource id `com.acme.shop:id/shipping_value` |  | "Shipping: $7.99" |
| 8 | Check text = | Total | resource id `com.acme.shop:id/total_value` |  | "Total: $20.95" |

## CART-03: Coupon SAVE10 takes 10% off

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Type | Search field | resource id `com.acme.shop:id/search_input` |  | "watch" |
| 3 | Tap | Add to cart button | resource id `com.acme.shop:id/add_to_cart_button` |  |  |
| 4 | Tap | Cart (toolbar) | resource id `com.acme.shop:id/action_cart` |  |  |
| 5 | Type | Coupon field | resource id `com.acme.shop:id/coupon_input` |  | "SAVE10" |
| 6 | Tap | Apply button | xpath `//android.widget.Button[@text='Apply']` | resource id `com.acme.shop:id/apply_coupon_button` |  |
| 7 | Check text = | Coupon message | resource id `com.acme.shop:id/coupon_message` |  | "Coupon SAVE10 applied." |
| 8 | Check text = | Total | resource id `com.acme.shop:id/total_value` |  | "Total: $144.83" |

## CART-04: Shipping is free from $100

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Type | Search field | resource id `com.acme.shop:id/search_input` |  | "watch" |
| 3 | Tap | Add to cart button | resource id `com.acme.shop:id/add_to_cart_button` |  |  |
| 4 | Tap | Cart (toolbar) | resource id `com.acme.shop:id/action_cart` |  |  |
| 5 | Check text = | Shipping | resource id `com.acme.shop:id/shipping_value` |  | "Shipping: Free" |

## CART-05: At most 10 of one product

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Type | Search field | resource id `com.acme.shop:id/search_input` |  | "mug" |
| 3 | Tap | Add to cart button | resource id `com.acme.shop:id/add_to_cart_button` |  |  |
| 4 | Tap | Cart (toolbar) | resource id `com.acme.shop:id/action_cart` |  |  |
| 5 | Tap 10 times | Increase quantity button | resource id `com.acme.shop:id/increase_qty_button` | accessibility id `Increase quantity` |  |
| 6 | Check text = | Quantity | resource id `com.acme.shop:id/cart_item_qty` |  | "10" |
| 7 | Check text = | Quantity error | resource id `com.acme.shop:id/qty_error` |  | "You can buy at most 10 of one product." |

## CHK-01: Place an order

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Tap | Add to cart button (first product) | resource id `com.acme.shop:id/add_to_cart_button` |  |  |
| 3 | Tap | Cart (toolbar) | resource id `com.acme.shop:id/action_cart` |  |  |
| 4 | Tap | Proceed to checkout | resource id `com.acme.shop:id/checkout_button` | xpath `//android.widget.Button[@text='Proceed to checkout']` |  |
| 5 | Type | Full name | resource id `com.acme.shop:id/full_name_input` |  | "Demo Shopper" |
| 6 | Type | Address | resource id `com.acme.shop:id/address_input` |  | "1 Main St" |
| 7 | Type | Card number | resource id `com.acme.shop:id/card_number_input` |  | "4242424242424242" |
| 8 | Tap | Place order | resource id `com.acme.shop:id/place_order_button` | xpath `//android.widget.Button[@text='Place order']` |  |
| 9 | Check text = | Confirmation title (Compose) | resource id `confirmation_title` |  | "Thank you! Your order is placed." |
| 10 | Check text contains | Order number (Compose) | resource id `order_number` |  | "ACME-" |

## CHK-02: A declined card is refused

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Tap | Add to cart button (first product) | resource id `com.acme.shop:id/add_to_cart_button` |  |  |
| 3 | Tap | Cart (toolbar) | resource id `com.acme.shop:id/action_cart` |  |  |
| 4 | Tap | Proceed to checkout | resource id `com.acme.shop:id/checkout_button` |  |  |
| 5 | Type | Full name | resource id `com.acme.shop:id/full_name_input` |  | "Demo Shopper" |
| 6 | Type | Address | resource id `com.acme.shop:id/address_input` |  | "1 Main St" |
| 7 | Type | Card number | resource id `com.acme.shop:id/card_number_input` |  | "4000000000000002" |
| 8 | Tap | Place order | resource id `com.acme.shop:id/place_order_button` |  |  |
| 9 | Check text = | Checkout error | resource id `com.acme.shop:id/checkout_error` |  | "Your card was declined. Try another card." |

## SET-01: Sign out

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Tap | Settings (toolbar) | resource id `com.acme.shop:id/action_settings` | xpath `//android.widget.Button[@text='SETTINGS']` |  |
| 3 | Tap | Sign out | resource id `com.acme.shop:id/sign_out_button` | xpath `//android.widget.Button[@text='Sign out']` |  |
| 4 | Check text = | Login title | resource id `com.acme.shop:id/login_title` |  | "Sign in to Acme" |

## SET-02: Settings show the signed-in account

Signs in first: step 1 is **Call test function: Sign in**.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 2 | Tap | Settings (toolbar) | resource id `com.acme.shop:id/action_settings` |  |  |
| 3 | Check text = | Signed in as | resource id `com.acme.shop:id/signed_in_as` |  | "Signed in as demo@acme.test" |

## EXT-01: Another app: Android Settings search

Tests a different app, not this repository. Git Code Impact must never report it as failing.

| # | Action | Element | Main locator | Fallback | Value |
|---|---|---|---|---|---|
| 1 | Activate app |  |  |  | "com.android.settings" |
| 2 | Tap | Search settings | xpath `//android.widget.TextView[@text='Search settings']` |  |  |
| 3 | Type | Search field | resource id `android:id/search_src_text` |  | "Wi-Fi" |

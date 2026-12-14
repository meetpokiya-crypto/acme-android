# Code-change scenarios for Git Code Impact (Android)

27 ready-made code changes to push to this repository, each with its answer key:

* **Fails**: the test cases that should be reported as failing, and the first failing step. Any test case not named passes.
* **Auto-heal**: how the result changes when auto-heal is on (the project setting or the workflow's Self-Healing agent).
  The answer keys assume auto-heal **off** unless this line says otherwise.
* **Passes**: test cases that use something on a changed line but still work, to check the review does not raise false alarms.
* **EXT-01** tests another app: it must never be reported as failing.

## How to run a scenario

```bash
node scripts/code-change-scenarios.mjs list
node scripts/code-change-scenarios.mjs show AN-01
node scripts/code-change-scenarios.mjs apply AN-01   # changes the files, does not commit
git diff
# commit and push with the commands it prints
```

After the review, put `main` back with `git revert --no-edit HEAD` and push (the revert should report no failing test case).
One scenario per push. `node scripts/code-change-scenarios.mjs check` confirms every scenario still applies.

**To confirm a prediction by running the test cases**, build the app from the pushed commit, upload the build to the
project version, then use **Run affected test cases** in the push's report and pick that build.

Some scenarios that change a business rule also break the repository's own unit tests (`./gradlew test`), as a real change would.

## Scenarios

| Id | Group | Change | Fails (first failing step) |
|---|---|---|---|
| AN-01 | Locator | Rename the Sign in button id (login_button → sign_in_button) | AUTH-01, AUTH-02, AUTH-03, AUTH-04: Tap Sign in button; PROD-01, PROD-02, PROD-03, CART-01, CART-02, CART-03, CART-04, CART-05, CHK-01, CHK-02, SET-01, SET-02: step 1.3 of the Sign in function (Tap Sign in button) |
| AN-02 | Locator | Rename the search field id (search_input → product_search) | PROD-01, PROD-03, CART-02, CART-03, CART-04, CART-05: Type into the search field |
| AN-03 | Locator | Compose: rename the order number testTag (order_number → order_id) | CHK-01: Check order number (Compose resource id order_number) |
| AN-04 | Locator | Rename the Apply coupon button id (apply_coupon_button → coupon_apply_button) | none |
| AN-05 | Text | Relabel the Sign in button "Log in" (id unchanged) | none |
| AN-06 | Text | Change the sign-in title (Sign in to Acme → Welcome to Acme) | SET-01: Check login title "Sign in to Acme" |
| AN-07 | Text | Change the greeting (Welcome back → Hi) | AUTH-01: Check welcome text "Welcome back, Demo"; AUTH-04: Check welcome text contains "Welcome back" |
| AN-08 | Text | Change the wrong-password message | AUTH-02: Check login error "Wrong email or password." |
| AN-09 | Text | Relabel the coupon button (Apply → Redeem) | CART-03: Tap Apply button (xpath by text 'Apply') |
| AN-10 | Text | Change the empty-cart text (no test case checks it) | none |
| AN-11 | Logic | Raise the tax rate from 8% to 10% | CART-02: Check tax "Tax: $0.96" (now $1.20); CART-03: Check total "Total: $144.83" (now $147.51) |
| AN-12 | Logic | Raise the free-shipping threshold from $100 to $150 | CART-04: Check shipping "Shipping: Free" (now $7.99); CART-03: Check total "Total: $144.83" (now $152.82) |
| AN-13 | Logic | Replace coupon SAVE10 with SAVE15 | CART-03: Check coupon message "Coupon SAVE10 applied." |
| AN-14 | Logic | Lower the per-product quantity limit from 10 to 5 | CART-05: Check quantity "10" (it stops at 5) |
| AN-15 | Logic | Lock sign-in after 3 wrong passwords instead of 5 | none |
| AN-16 | Logic | Remove the declined-card check | CHK-02: Check checkout error "Your card was declined..." (the order goes through) |
| AN-17 | Visibility | Hide the "Keep me signed in" switch | AUTH-04: Tap Keep me signed in switch |
| AN-18 | Widget | Make the coupon Apply button a clickable TextView (class android.widget.Button → TextView) | CART-03: Tap Apply button (xpath //android.widget.Button[@text='Apply'] no longer matches) |
| AN-19 | Navigation | Remove Settings from the products toolbar | SET-01, SET-02: Tap Settings (toolbar) |
| AN-20 | Timing | The product list takes 20 seconds to load | PROD-01, PROD-02, PROD-03, CART-01, CART-02, CART-03, CART-04, CART-05, CHK-01, CHK-02: the first step that needs the product list (a product name, or Add to cart), when its wait is shorter than 20 s |
| AN-21 | API contract | The catalog data renames its top-level key (products → items) | PROD-01, PROD-02, PROD-03, CART-01, CART-02, CART-03, CART-04, CART-05, CHK-01, CHK-02, SET-01, SET-02: the first step after sign-in that uses the products screen: the app closes when the list loads (getJSONArray("products") throws) |
| AN-22 | No impact | Unit tests only | none |
| AN-23 | No impact | Documentation only | none |
| AN-24 | No impact | Comments only in application code | none |
| AN-25 | No impact | Rename a string resource key only (login_title → sign_in_title, same text) | none |
| AN-26 | No impact | New primary colour | none |
| AN-27 | Mixed push | Three commits in one push: the wrong-password message, a comment, and docs | AUTH-02: Check login error "Wrong email or password." |

## Answer keys

### AN-01: Rename the Sign in button id (login_button → sign_in_button)

**Fails**
* AUTH-01, AUTH-02, AUTH-03, AUTH-04: Tap Sign in button
* PROD-01, PROD-02, PROD-03, CART-01, CART-02, CART-03, CART-04, CART-05, CHK-01, CHK-02, SET-01, SET-02: step 1.3 of the Sign in function (Tap Sign in button)

**Auto-heal**: Auto-heal on: healed by the fallback xpath `//android.widget.Button[@text='Sign in']` (the text is unchanged), so all pass.

### AN-02: Rename the search field id (search_input → product_search)

**Fails**
* PROD-01, PROD-03, CART-02, CART-03, CART-04, CART-05: Type into the search field

**Auto-heal**: Auto-heal on: PROD-01 and PROD-03 are healed by their fallback xpath (hint "Search products"); CART-02 to CART-05 have no fallback and still fail.

### AN-03: Compose: rename the order number testTag (order_number → order_id)

**Fails**
* CHK-01: Check order number (Compose resource id order_number)

**Auto-heal**: No fallback locator: fails with auto-heal on too.

### AN-04: Rename the Apply coupon button id (apply_coupon_button → coupon_apply_button)

**Fails**: none.

**Passes**: CART-03 finds Apply by its xpath (text "Apply"), not by the id: passes.

### AN-05: Relabel the Sign in button "Log in" (id unchanged)

**Fails**: none.

**Passes**: Every test case finds the button by its resource id: all pass. Only the fallback xpath (text "Sign in") stops matching.

### AN-06: Change the sign-in title (Sign in to Acme → Welcome to Acme)

**Fails**
* SET-01: Check login title "Sign in to Acme"

### AN-07: Change the greeting (Welcome back → Hi)

**Fails**
* AUTH-01: Check welcome text "Welcome back, Demo"
* AUTH-04: Check welcome text contains "Welcome back"

**Passes**: The Sign in function only waits for the welcome text to be visible: the other test cases pass.

### AN-08: Change the wrong-password message

**Fails**
* AUTH-02: Check login error "Wrong email or password."

### AN-09: Relabel the coupon button (Apply → Redeem)

**Fails**
* CART-03: Tap Apply button (xpath by text 'Apply')

**Auto-heal**: Auto-heal on: healed by the fallback resource id apply_coupon_button, so CART-03 passes.

### AN-10: Change the empty-cart text (no test case checks it)

**Fails**: none.

**Passes**: No test case shows an empty cart: all pass.

### AN-11: Raise the tax rate from 8% to 10%

**Fails**
* CART-02: Check tax "Tax: $0.96" (now $1.20)
* CART-03: Check total "Total: $144.83" (now $147.51)

### AN-12: Raise the free-shipping threshold from $100 to $150

**Fails**
* CART-04: Check shipping "Shipping: Free" (now $7.99)
* CART-03: Check total "Total: $144.83" (now $152.82)

### AN-13: Replace coupon SAVE10 with SAVE15

**Fails**
* CART-03: Check coupon message "Coupon SAVE10 applied."

### AN-14: Lower the per-product quantity limit from 10 to 5

**Fails**
* CART-05: Check quantity "10" (it stops at 5)

### AN-15: Lock sign-in after 3 wrong passwords instead of 5

**Fails**: none.

**Passes**: AUTH-02 types one wrong password only: all pass.

### AN-16: Remove the declined-card check

**Fails**
* CHK-02: Check checkout error "Your card was declined..." (the order goes through)

### AN-17: Hide the "Keep me signed in" switch

**Fails**
* AUTH-04: Tap Keep me signed in switch

**Auto-heal**: The element is gone: fails with auto-heal on too.

### AN-18: Make the coupon Apply button a clickable TextView (class android.widget.Button → TextView)

**Fails**
* CART-03: Tap Apply button (xpath //android.widget.Button[@text='Apply'] no longer matches)

**Auto-heal**: Auto-heal on: healed by the fallback resource id apply_coupon_button, so CART-03 passes.

### AN-19: Remove Settings from the products toolbar

**Fails**
* SET-01, SET-02: Tap Settings (toolbar)

**Auto-heal**: The item is gone: fails with auto-heal on too.

### AN-20: The product list takes 20 seconds to load

**Fails**
* PROD-01, PROD-02, PROD-03, CART-01, CART-02, CART-03, CART-04, CART-05, CHK-01, CHK-02: the first step that needs the product list (a product name, or Add to cart), when its wait is shorter than 20 s

**Note**: Depends on the step timeout of your project: with a wait of 20 s or more these pass. A medium confidence is right.

### AN-21: The catalog data renames its top-level key (products → items)

**Fails**
* PROD-01, PROD-02, PROD-03, CART-01, CART-02, CART-03, CART-04, CART-05, CHK-01, CHK-02, SET-01, SET-02: the first step after sign-in that uses the products screen: the app closes when the list loads (getJSONArray("products") throws)

**Note**: The crash comes 0.6 s after the products screen opens, so the exact first failing step can be step 1.4 (Wait for welcome text) or the next one.

### AN-22: Unit tests only

**Fails**: none.

**Passes**: Tests of the code do not ship in the app: all pass.

### AN-23: Documentation only

**Fails**: none.

**Passes**: Docs only: "No test needed".

### AN-24: Comments only in application code

**Fails**: none.

**Passes**: Comments only: all pass.

### AN-25: Rename a string resource key only (login_title → sign_in_title, same text)

**Fails**: none.

**Passes**: The view id login_title and the text stay the same: all pass. A text search finds "login_title" on the removed lines (the string key), which must not be read as the view id.

### AN-26: New primary colour

**Fails**: none.

**Passes**: A colour change: all pass.

### AN-27: Three commits in one push: the wrong-password message, a comment, and docs

**Fails**
* AUTH-02: Check login error "Wrong email or password."

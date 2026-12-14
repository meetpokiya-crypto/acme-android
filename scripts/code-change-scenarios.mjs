#!/usr/bin/env node
// Code-change scenarios for testing Git Code Impact on the Android app (docs/CODE_CHANGE_SCENARIOS.md has the expected results).
//
//   node scripts/code-change-scenarios.mjs list | show <id> | check | apply <id> [--force]
//
// Each edit replaces text that must occur exactly once in its file, so a scenario never applies half-way.
import fs from 'node:fs';
import path from 'node:path';
import { execSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

const SCENARIOS = [
    {"id": "AN-01", "group": "Locator", "title": "Rename the Sign in button id (login_button → sign_in_button)", "edits": [["app/src/main/res/layout/activity_login.xml", "android:id=\"@+id/login_button\"", "android:id=\"@+id/sign_in_button\""], ["app/src/main/java/com/acme/shop/ui/LoginActivity.kt", "binding.loginButton.setOnClickListener { signIn() }", "binding.signInButton.setOnClickListener { signIn() }"]]},
    {"id": "AN-02", "group": "Locator", "title": "Rename the search field id (search_input → product_search)", "edits": [["app/src/main/res/layout/activity_products.xml", "android:id=\"@+id/search_input\"", "android:id=\"@+id/product_search\""], ["app/src/main/java/com/acme/shop/ui/ProductsActivity.kt", "binding.searchInput.doAfterTextChanged { refresh() }", "binding.productSearch.doAfterTextChanged { refresh() }"], ["app/src/main/java/com/acme/shop/ui/ProductsActivity.kt", "Catalog.search(this, binding.searchInput.text.toString(), category)", "Catalog.search(this, binding.productSearch.text.toString(), category)"]]},
    {"id": "AN-03", "group": "Locator", "title": "Compose: rename the order number testTag (order_number → order_id)", "edits": [["app/src/main/java/com/acme/shop/ui/OrderConfirmationActivity.kt", "modifier = Modifier.testTag(\"order_number\"),", "modifier = Modifier.testTag(\"order_id\"),"]]},
    {"id": "AN-04", "group": "Locator", "title": "Rename the Apply coupon button id (apply_coupon_button → coupon_apply_button)", "edits": [["app/src/main/res/layout/activity_cart.xml", "android:id=\"@+id/apply_coupon_button\"", "android:id=\"@+id/coupon_apply_button\""], ["app/src/main/java/com/acme/shop/ui/CartActivity.kt", "binding.applyCouponButton.setOnClickListener { applyCoupon() }", "binding.couponApplyButton.setOnClickListener { applyCoupon() }"]]},
    {"id": "AN-05", "group": "Text", "title": "Relabel the Sign in button \"Log in\" (id unchanged)", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"sign_in\">Sign in</string>", "<string name=\"sign_in\">Log in</string>"]]},
    {"id": "AN-06", "group": "Text", "title": "Change the sign-in title (Sign in to Acme → Welcome to Acme)", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"login_title\">Sign in to Acme</string>", "<string name=\"login_title\">Welcome to Acme</string>"]]},
    {"id": "AN-07", "group": "Text", "title": "Change the greeting (Welcome back → Hi)", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"welcome_back\">Welcome back, %1$s</string>", "<string name=\"welcome_back\">Hi %1$s</string>"]]},
    {"id": "AN-08", "group": "Text", "title": "Change the wrong-password message", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"error_wrong_credentials\">Wrong email or password.</string>", "<string name=\"error_wrong_credentials\">That email and password do not match.</string>"]]},
    {"id": "AN-09", "group": "Text", "title": "Relabel the coupon button (Apply → Redeem)", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"apply_coupon\">Apply</string>", "<string name=\"apply_coupon\">Redeem</string>"]]},
    {"id": "AN-10", "group": "Text", "title": "Change the empty-cart text (no test case checks it)", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"cart_empty\">Your cart is empty.</string>", "<string name=\"cart_empty\">Nothing in your cart yet.</string>"]]},
    {"id": "AN-11", "group": "Logic", "title": "Raise the tax rate from 8% to 10%", "edits": [["app/src/main/java/com/acme/shop/data/Pricing.kt", "const val TAX_RATE = 0.08", "const val TAX_RATE = 0.10"]]},
    {"id": "AN-12", "group": "Logic", "title": "Raise the free-shipping threshold from $100 to $150", "edits": [["app/src/main/java/com/acme/shop/data/Pricing.kt", "const val FREE_SHIPPING_THRESHOLD = 100.0", "const val FREE_SHIPPING_THRESHOLD = 150.0"]]},
    {"id": "AN-13", "group": "Logic", "title": "Replace coupon SAVE10 with SAVE15", "edits": [["app/src/main/java/com/acme/shop/data/Pricing.kt", "\"SAVE10\" to 10,", "\"SAVE15\" to 15,"]]},
    {"id": "AN-14", "group": "Logic", "title": "Lower the per-product quantity limit from 10 to 5", "edits": [["app/src/main/java/com/acme/shop/data/Cart.kt", "const val QTY_MAX = 10", "const val QTY_MAX = 5"]]},
    {"id": "AN-15", "group": "Logic", "title": "Lock sign-in after 3 wrong passwords instead of 5", "edits": [["app/src/main/java/com/acme/shop/data/Session.kt", "const val MAX_ATTEMPTS = 5", "const val MAX_ATTEMPTS = 3"]]},
    {"id": "AN-16", "group": "Logic", "title": "Remove the declined-card check", "edits": [["app/src/main/java/com/acme/shop/ui/CheckoutActivity.kt", "            Validators.DECLINED_CARDS.contains(card) -> getString(R.string.error_card_declined)\n", ""]]},
    {"id": "AN-17", "group": "Visibility", "title": "Hide the \"Keep me signed in\" switch", "edits": [["app/src/main/res/layout/activity_login.xml", "android:id=\"@+id/remember_switch\"", "android:id=\"@+id/remember_switch\"\n            android:visibility=\"gone\""]]},
    {"id": "AN-18", "group": "Widget", "title": "Make the coupon Apply button a clickable TextView (class android.widget.Button → TextView)", "edits": [["app/src/main/res/layout/activity_cart.xml", "            <Button\n                android:id=\"@+id/apply_coupon_button\"", "            <TextView\n                android:id=\"@+id/apply_coupon_button\"\n                android:clickable=\"true\"\n                android:focusable=\"true\"\n                android:padding=\"12dp\""]]},
    {"id": "AN-19", "group": "Navigation", "title": "Remove Settings from the products toolbar", "edits": [["app/src/main/res/menu/products_menu.xml", "    <item\n        android:id=\"@+id/action_settings\"\n        android:title=\"@string/menu_settings\"\n        app:showAsAction=\"always|withText\" />\n", ""], ["app/src/main/java/com/acme/shop/ui/ProductsActivity.kt", "                R.id.action_settings -> startActivity(Intent(this, SettingsActivity::class.java))\n", ""]]},
    {"id": "AN-20", "group": "Timing", "title": "The product list takes 20 seconds to load", "edits": [["app/src/main/java/com/acme/shop/data/Catalog.kt", "const val LOAD_DELAY_MS = 600L", "const val LOAD_DELAY_MS = 20_000L"]]},
    {"id": "AN-21", "group": "API contract", "title": "The catalog data renames its top-level key (products → items)", "edits": [["app/src/main/assets/products.json", "\"products\": [", "\"items\": ["]]},
    {"id": "AN-22", "group": "No impact", "title": "Unit tests only", "edits": [["app/src/test/java/com/acme/shop/data/PricingTest.kt", "    @Test\n    fun save10TakesTenPercentOff() {", "    @Test\n    fun moneyHasTwoDecimals() {\n        assertEquals(\"$12.00\", Pricing.money(12.0))\n    }\n\n    @Test\n    fun save10TakesTenPercentOff() {"]]},
    {"id": "AN-23", "group": "No impact", "title": "Documentation only", "edits": [["README.md", "# Acme Shop for Android", "# Acme Shop for Android\n\n> Docs-only change for the Git Code Impact test."]], "create": ["docs/release-notes.md", "# Release notes\n\n- 1.0.1: documentation update.\n"]},
    {"id": "AN-24", "group": "No impact", "title": "Comments only in application code", "edits": [["app/src/main/java/com/acme/shop/data/Pricing.kt", "    fun money(value: Double): String", "    // Always US dollars with two decimals, whatever the device locale.\n    fun money(value: Double): String"]]},
    {"id": "AN-25", "group": "No impact", "title": "Rename a string resource key only (login_title → sign_in_title, same text)", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"login_title\">", "<string name=\"sign_in_title\">"], ["app/src/main/res/layout/activity_login.xml", "android:text=\"@string/login_title\"", "android:text=\"@string/sign_in_title\""]]},
    {"id": "AN-26", "group": "No impact", "title": "New primary colour", "edits": [["app/src/main/res/values/colors.xml", "<color name=\"acme_primary\">#4F46E5</color>", "<color name=\"acme_primary\">#0F766E</color>"]]},
    {"id": "AN-27", "group": "Mixed push", "title": "Three commits in one push: the wrong-password message, a comment, and docs", "commits": [{"message": "Login: friendlier wrong-password message", "edits": [["app/src/main/res/values/strings.xml", "<string name=\"error_wrong_credentials\">Wrong email or password.</string>", "<string name=\"error_wrong_credentials\">That email and password do not match.</string>"]]}, {"message": "Cart: comment the coupon rule", "edits": [["app/src/main/java/com/acme/shop/data/Cart.kt", "    /** True when the code is a known coupon. */", "    /** True when the code is a known coupon (case and spaces do not matter). */"]]}, {"message": "Docs: note the login message", "create": ["docs/login-notes.md", "# Login notes\n\nThe wrong-password text is error_wrong_credentials in strings.xml.\n"]}]},
];

const read = (f) => fs.readFileSync(path.join(ROOT, f), 'utf8');
const write = (f, s) => { fs.mkdirSync(path.dirname(path.join(ROOT, f)), { recursive: true }); fs.writeFileSync(path.join(ROOT, f), s); };
const count = (s, needle) => s.split(needle).length - 1;

function steps(sc) {
    return sc.commits || [{ message: sc.title, edits: sc.edits, create: sc.create, rename: sc.rename, removeBlock: sc.removeBlock }];
}

/** Problems that stop the scenario from applying to the current tree. */
function problems(sc) {
    const out = [];
    for (const step of steps(sc)) {
        if (step.rename) {
            if (!fs.existsSync(path.join(ROOT, step.rename[0]))) out.push(`missing ${step.rename[0]}`);
            if (fs.existsSync(path.join(ROOT, step.rename[1]))) out.push(`${step.rename[1]} already exists`);
        }
        for (const [file, find] of step.edits || []) {
            if (!fs.existsSync(path.join(ROOT, file))) { out.push(`missing ${file}`); continue; }
            const n = count(read(file), find);
            if (n !== 1) out.push(`${file}: text found ${n} times (needs exactly 1): ${JSON.stringify(find.slice(0, 70))}`);
        }
        if (step.removeBlock) {
            const [file, start, end] = step.removeBlock;
            const s = read(file);
            if (count(s, start) !== 1) out.push(`${file}: block start found ${count(s, start)} times`);
            else if (s.indexOf(end, s.indexOf(start)) < 0) out.push(`${file}: block end not found`);
        }
        if (step.create && fs.existsSync(path.join(ROOT, step.create[0]))) out.push(`${step.create[0]} already exists`);
    }
    return out;
}

function applyStep(step) {
    if (step.rename) fs.renameSync(path.join(ROOT, step.rename[0]), path.join(ROOT, step.rename[1]));
    for (const [file, find, replace] of step.edits || []) write(file, read(file).replace(find, () => replace));
    if (step.removeBlock) {
        const [file, start, end] = step.removeBlock;
        const s = read(file);
        const i = s.indexOf(start);
        const j = s.indexOf(end, i) + end.length;
        write(file, s.slice(0, i) + s.slice(j));
    }
    if (step.create) write(step.create[0], step.create[1]);
}

function touched(step) {
    const files = new Set();
    if (step.rename) step.rename.forEach((f) => files.add(f));
    for (const [file] of step.edits || []) files.add(file);
    if (step.removeBlock) files.add(step.removeBlock[0]);
    if (step.create) files.add(step.create[0]);
    return [...files];
}

function find(id) {
    const sc = SCENARIOS.find((s) => s.id.toLowerCase() === String(id || '').toLowerCase());
    if (!sc) {
        console.error(`Unknown scenario "${id}". Run: node scripts/code-change-scenarios.mjs list`);
        process.exit(1);
    }
    return sc;
}

function howToPush(sc) {
    const lines = [];
    for (const step of steps(sc)) {
        lines.push(`  git add -A ${touched(step).join(' ')}`);
        lines.push(`  git commit -m ${JSON.stringify(`${sc.id}: ${step.message}`)}`);
    }
    lines.push('  git push');
    return lines.join('\n');
}

const [cmd, arg] = process.argv.slice(2);
if (cmd === 'list' || !cmd) {
    for (const s of SCENARIOS) console.log(`${s.id}  ${s.group.padEnd(14)} ${s.title}`);
} else if (cmd === 'show') {
    const sc = find(arg);
    console.log(`${sc.id}: ${sc.title}\n`);
    for (const step of steps(sc)) {
        console.log(`Commit: ${step.message}`);
        if (step.rename) console.log(`  rename ${step.rename[0]} -> ${step.rename[1]}`);
        for (const [file, a, b] of step.edits || []) console.log(`  ${file}\n    - ${a.replace(/\n/g, '\n      ')}\n    + ${b.replace(/\n/g, '\n      ') || '(removed)'}`);
        if (step.removeBlock) console.log(`  ${step.removeBlock[0]}: remove the block starting ${JSON.stringify(step.removeBlock[1].trim())}`);
        if (step.create) console.log(`  create ${step.create[0]}`);
    }
    console.log(`\nAfter apply, push it with:\n${howToPush(sc)}`);
} else if (cmd === 'check') {
    let bad = 0;
    for (const sc of SCENARIOS) {
        const p = problems(sc);
        if (p.length) { bad++; console.log(`${sc.id} cannot apply:\n  ${p.join('\n  ')}`); }
    }
    console.log(bad ? `${bad} scenario(s) need updating.` : `All ${SCENARIOS.length} scenarios apply to this tree.`);
    process.exit(bad ? 1 : 0);
} else if (cmd === 'apply') {
    const sc = find(arg);
    const dirty = execSync('git status --porcelain', { cwd: ROOT }).toString().trim();
    if (dirty && !process.argv.includes('--force')) {
        console.error('The working tree has changes. Commit, stash or discard them first (or pass --force).');
        process.exit(1);
    }
    const p = problems(sc);
    if (p.length) {
        console.error(`${sc.id} cannot apply:\n  ${p.join('\n  ')}`);
        process.exit(1);
    }
    if (sc.commits) {
        // A multi-commit scenario: apply and commit each step, so one push carries several commits.
        for (const step of sc.commits) {
            applyStep(step);
            execSync(`git add -A ${touched(step).join(' ')}`, { cwd: ROOT });
            execSync(`git commit -q -m ${JSON.stringify(`${sc.id}: ${step.message}`)}`, { cwd: ROOT });
        }
        console.log(`${sc.id} committed as ${sc.commits.length} commits. Push them together with:\n  git push`);
    } else {
        applyStep(steps(sc)[0]);
        console.log(`${sc.id} applied: ${sc.title}\nReview with "git diff", then push it with:\n${howToPush(sc)}`);
    }
    console.log('\nTo undo after the review:\n  git revert --no-edit HEAD' + (sc.commits ? `~${sc.commits.length}..HEAD` : '') + '\n  git push');
} else {
    console.error('Commands: list | show <id> | check | apply <id> [--force]');
    process.exit(1);
}

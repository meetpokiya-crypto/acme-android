# Acme Shop for Android

A small shop app (sign in, products, cart, checkout, settings) for testing **Git Code Impact** on Android. It needs no
server: the catalog is bundled in `app/src/main/assets/products.json`, in the same shape the Acme API returns.

* Kotlin, XML layouts with view binding (`com.acme.shop:id/...` resource ids), texts in `res/values/strings.xml`.
* The order confirmation screen is Jetpack Compose, with `testTagsAsResourceId` (resource ids like `order_number`).
* Unit tests: `app/src/test` (`./gradlew test`).

## Build the APK

JDK 17 or newer and the Android SDK (`local.properties` with `sdk.dir=...`, or `ANDROID_HOME`):

```bash
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
```

Upload that APK to the TestGrid project version (Android). Demo account: `demo@acme.test` / `Passw0rd!`.

## Test with Git Code Impact

1. Push this repository to GitHub and connect it in the workflow's **Git Configure** agent (same steps as acme-workspace).
2. Create the test cases in [docs/TEST_CASES.md](docs/TEST_CASES.md) in the workflow's project version.
3. Push one scenario from [docs/CODE_CHANGE_SCENARIOS.md](docs/CODE_CHANGE_SCENARIOS.md) and compare the report with its answer key.
4. To confirm by a run: build the APK from the pushed commit, upload it, and use **Run affected test cases** with that build.

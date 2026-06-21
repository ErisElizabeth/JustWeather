# Just Weather

Just Weather is a deliberately simple native Android app for seniors and anyone who wants a clear answer to “What is the weather?” It has no ads, analytics, accounts, news, banners, location permission, or tracking SDKs.

## What it does

- Accepts a ZIP code or city and state typed by the user.
- Shows current temperature and conditions, today’s high and low, a large five-day forecast, today by hour, and a nine-day extended forecast.
- Saves only the last typed location and most recent successful forecast on the device.
- Shows the saved forecast with a clear notice when the network is unavailable.
- Uses large scalable type, high-contrast light/dark themes, large labeled controls, and spoken descriptions for forecast cards.

## Technology and project structure

- Kotlin, Jetpack Compose, coroutines/Flow, and an MVVM-style UI layer.
- Retrofit, OkHttp, and kotlinx.serialization.
- Preferences DataStore for the last location and cached forecast.
- Minimum Android 8.0 (API 26), target API 35, compile API 36.

The app code is organized under `app/src/main/java/com/justweather/app/`:

```text
data/api          Open-Meteo Retrofit services and wire models
data/model        Cached app forecast models
data/repository   Repository, offline fallback, and DataStore
domain            Forecast mapping, condition labels, and use case
ui/screens        ViewModel, UI state, and home screen
ui/components     Large reusable search, status, and forecast cards
ui/theme          High-contrast color and type systems
```

## Weather service

The project uses [Open-Meteo](https://open-meteo.com/) for city geocoding and weather data, plus the keyless [Zippopotam.us](https://www.zippopotam.us/) service for 5-digit ZIP-code coordinates. The endpoints are set in `data/api/NetworkModule.kt`:

- `https://geocoding-api.open-meteo.com/`
- `https://api.open-meteo.com/`
- `https://api.zippopotam.us/`

No setup is needed. If a future deployment uses a paid Open-Meteo plan or a different provider, change the base URLs in `NetworkModule.kt` and update the Retrofit response models. Do not put private keys in source control; inject them from `local.properties` or CI secrets.

Open-Meteo attribution is shown at the bottom of the forecast. Review its current license and usage terms before publication.

## Run in Android Studio

1. Install a current stable Android Studio with JDK 17 support.
2. Open the `JustWeather` folder, not the parent workspace.
3. Let Gradle sync and install Android SDK 36 if prompted.
4. Choose the `app` run configuration and an Android 8.0 or newer device/emulator.
5. Run the app and enter a ZIP code such as `10001`, or a city and state such as `Boston, MA`.

From a terminal, run unit tests with:

```powershell
.\gradlew.bat testDebugUnitTest
```

Build a debug APK with:

```powershell
.\gradlew.bat assembleDebug
```

## Build a signed release App Bundle

The release build enables R8 code shrinking and resource shrinking. Android Studio’s **Build > Generate Signed Bundle / APK > Android App Bundle** wizard is the simplest signing path.

For command-line signing:

1. Create a private upload keystore and store it securely outside source control.
2. Copy `keystore.properties.example` to `keystore.properties`.
3. Fill in the keystore path and credentials. Both `keystore.properties` and keystore files are ignored by Git.
4. Run:

```powershell
.\gradlew.bat bundleRelease
```

The signed bundle is written to `app/build/outputs/bundle/release/app-release.aab`. When `keystore.properties` is absent, Gradle can still compile the release variant, but the resulting bundle is unsigned and cannot be uploaded to Google Play.

Before each Play release, increment `versionCode`, update `versionName`, verify the latest required target SDK, run all tests, and test the signed bundle through an internal testing track.

## Permissions

The manifest declares exactly one permission:

- `android.permission.INTERNET` — needed to contact the geocoding and weather APIs.

The app does **not** request precise or approximate location, contacts, files, camera, microphone, notifications, advertising ID, or background access.

## Privacy notes for Google Play

- No personal account or login exists.
- No analytics, advertising, crash-reporting, social, or tracking SDK is included.
- A typed City, State is sent to Open-Meteo’s geocoding service. A typed ZIP code is sent to Zippopotam.us, with Open-Meteo used only as a fallback when no postal record is returned. The resulting coordinates are then sent to Open-Meteo’s forecast service.
- The typed location and most recent forecast are stored locally in Android DataStore. App cloud backup is disabled, so Android does not copy this data to cloud backup or device transfer.
- No data is sold or used for advertising.
- Complete Google Play’s Data safety form based on the published build and Open-Meteo’s current terms and privacy policy. The store privacy policy should plainly disclose the network transfer of the user-entered location to Open-Meteo.
- The app contains a visible Open-Meteo attribution and no hidden telemetry.

## Release checklist

- Confirm the latest Google Play target SDK requirement.
- Review Open-Meteo’s current service limits, license, attribution, and privacy terms.
- Test TalkBack, dark mode, display size, and font sizes up to the largest supported system setting.
- Test first launch, invalid locations, airplane mode with and without cache, rotation, and process recreation.
- Upload an `.aab` to Play internal testing and review the generated pre-launch report.

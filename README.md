# Sandhya — native apps

Sandhya is a Hindu Panchang and spiritual companion: a calendar of tithis, festivals and vrats, devotional alarms, rashi guidance, a fasting tracker and an assistant for puja questions.

## `android-app/`

Native Android app in Kotlin + Jetpack Compose (package `com.sandhya.app`).

- **Welcome:** ASCII goddess rendered and animated on the device, email or phone sign-up.
- **Home:** month calendar with tithi, moon phases and observance dots; a pull-up sheet with the day's full Panchang (tithi, nakshatra, yoga, karana, lunar month, Samvat, sunrise and sunset, Brahma muhurta, Abhijit, Rahu kaal).
- **Panchang engine:** sidereal Sun/Moon positions (Meeus) with Lahiri ayanamsha, udaya tithi, amānta/pūrṇimānta months with adhika detection, and about 45 festivals placed by kāla rules. Computed on the device, no network.
- **Sidebar:** Alarms (spiritual wake-up tones, Brahma muhurta / sunrise presets), Astro planning, Fasting tracker, Sandhya AI (offline, with guardrails), Settings (profile, theme, location, socials).

All user data stays on the phone.

### Build

Requires JDK 17 and the Android SDK (`ANDROID_HOME` or a `local.properties` with `sdk.dir`).

```bash
cd android-app
./gradlew assembleDebug        # debug APK
./gradlew testDebugUnitTest    # Panchang tests
./gradlew bundleRelease        # Play Store bundle (needs a signing config)
```

### Before publishing

- Add an upload key and release signing config (keep the keystore out of git).
- Host a privacy policy and link it in the Play listing.
- Replace the placeholder alarm tracks with licensed recordings.
- Have the festival rules reviewed for regional traditions.

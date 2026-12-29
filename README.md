# TreadmillSync 🏃‍♂️⌚

**TreadmillSync** is an Android utility that turns your smartphone into a virtual **BLE (Bluetooth Low Energy) Foot Pod**. It broadcasts speed and cadence data directly to your Garmin, COROS, Suunto, or Apple Watch, allowing you to sync indoor treadmill runs without extra hardware.

<p align="center">
  <img src="app_screenshot.png" alt="TreadmillSync App Preview" width="320" />
</p>

---

## ✨ Features

* **Virtual Foot Pod:** Implements the standard Bluetooth RSC (Running Speed and Cadence) profile.
* **Garmin Optimized:** Includes specific GATT configurations (Appearance 1088, specific descriptors) to ensure stable pairing with picky sports watches.
* **Foreground Service:** Stays active and broadcasts with a persistent notification even when the app is minimized or the screen is locked.
* **Speed Gauge & Fine Controls:** Circular strain arc gauge (visually scaled to 20 km/h while allowing speeds up to 25 km/h), real-time pace calculation (`min/km` or `min/mi`), and `-1` / `-0.1` / `+0.1` / `+1` stepper buttons.
* **Target Strain Presets:** 9 customizable speed preset buttons for intervals and tempo changes, with separate metric and imperial preset lists in Settings.
* **Metric & Imperial Support:** Toggle between KM/H and MPH with automatic pace conversion.
* **High-Contrast Dark UI:** Obsidian dark-mode interface with a cyan-to-volt gradient arc and a `LIVE` broadcast indicator for easy visibility while running.

---

## 🛠 Tech Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose (Material 3) |
| **Bluetooth** | Android BLE Peripheral API |
| **Architecture** | MVVM + Foreground Services |
| **Min SDK** | Android 7.0 (API 24) |
| **Target SDK** | Android 16 (API 36) |

---

## 🚀 How to Use

1. **Install the APK** on your Android device.
2. **Grant Permissions:** Allow Bluetooth Advertise/Connect and Post Notifications (for background stability).
3. **Start Broadcasting:** Advertising starts automatically once permissions are granted (indicated by the **LIVE** badge).
4. **Pair your Watch:**
   * On your watch, go to **Sensors & Accessories > Add New**.
   * Select **Foot Pod**.
   * Find **Foot Pod** and pair. (Disconnect the watch from your phone if needed.)
5. **Run:** Adjust the speed with the stepper buttons or presets; your watch updates your pace in real time. Tap the settings icon to switch between KM/H and MPH or customize the 9 preset speeds.

---

## 🔧 Project Structure

* `BleManager.kt`: Core Bluetooth engine handling GATT services, RSC measurements, and advertising packets.
* `BleService.kt`: Manages the foreground service, wake lock, and ongoing notification so broadcasting stays alive in the background.
* `MainActivity.kt`: Jetpack Compose UI for the main speed control screen and settings screen.
* `MainViewModel.kt`: Manages speed state (clamped to `0–25 km/h`), unit conversions, and metric/imperial presets.
* `ui/theme/`: Dark theme palette (`WhoopObsidian`, `WhoopVolt`, `WhoopCyan`), shapes, and typography.

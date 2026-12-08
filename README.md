<img src="fastlane/metadata/android/en-US/images/icon.png" width="160" alt="App icon" align="left" style="border: solid 1px #ddd;"/>

<div>
<h3 style="font-size: 2.2rem; letter-spacing: 1px;">Nope Remote</h3>
<p style="font-size: 1.15rem; font-weight: 500;">
    <strong>Universal Remote for Android (IR & Wi-Fi)</strong><br>
    Nope Remote is an open-source Android application that turns your smartphone into a powerful universal remote control for Infrared (IR) devices and Android TV / Google TV. Built with modern Android technologies, it offers a sleek Material You interface, automated network discovery, and advanced features like Custom Macros to automate your home entertainment system.
  </p>


<div align="center">

[![GitHub License](https://img.shields.io/github/license/monuk7735/nope-remote)](LICENSE)
  [![Issues](https://img.shields.io/github/issues/monuk7735/nope-remote.svg)](https://github.com/monuk7735/nope-remote/issues)
  [![Pull Requests](https://img.shields.io/github/issues-pr/monuk7735/nope-remote.svg)](https://github.com/monuk7735/nope-remote/pulls)
  [![Android Version](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://www.android.com)
  
  <a href="https://f-droid.org/packages/com.monuk7735.nope.remote/">
    <img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" width="200">
  </a>
  <a href="https://apt.izzysoft.de/fdroid/index/apk/com.monuk7735.nope.remote">
    <img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png" alt="Get it on IzzyOnDroid" width="200">
  </a>
</div>

## Features

- **Android TV & Google TV Wi-Fi Remote** - Discover and control Android TV / Google TV devices over Wi-Fi with secure PIN pairing, navigation D-pad, media controls, app shortcuts, and text input.
- **Saved Wi-Fi Remotes & VLAN Support** - Keep paired and manually added Android TVs saved on your home screen for instant access. Easily connect by IP address or hostname to control TVs across separate VLANs or subnets without relying on mDNS.
- **Network Change Auto-Refresh** - Wi-Fi device discovery automatically refreshes upon network changes (connecting to Wi-Fi, switching networks, or roaming) and when returning to the app.
- **Universal IR Compatibility** - Control TVs, Set-Top Boxes, ACs, and more using your phone's built-in IR blaster.
- **Custom Remote Creation** - Build completely custom remotes from scratch tailored to your exact devices and layout preferences.
- **Custom Button Support** - Add and configure custom keys and buttons on your remotes with custom labels, icons, frequencies, and IR patterns.
- **Hardware Volume Keys Integration** - Conveniently control TV volume using your smartphone's physical volume buttons.
- **Custom Macros** - Create "Macros" to chain multiple commands together. Turn on your TV, Set-Top Box, and Soundbar with a single tap!
- **Offline Database** - Direct database downloads for seamless offline access without reliance on third-party CDNs.
- **Enhanced Repository Support** - Expanded support for multiple community IR repositories and improved setup process.
- **Expanded Protocol Support** - Added JVC, Denon, Mitsubishi, RC6, Nokia32, Samsung20/36, Pioneer, and Aiwa IR protocols for broader device compatibility.
- **Unsupported Protocol Errors** - Clear, friendly in-page error shown when a device's protocol is not yet supported instead of silently failing.
- **Performance** - Optimized internal architecture for smoother operation and better maintainability.
- **Material You Design** - A beautiful, modern UI that adapts to your wallpaper's colors (on supported devices).
- **Dark/Light Mode** - Fully supports system-wide dark and light themes.
- **Database Support** - Stores your remotes and macros locally using Room Database.
- **Haptic Feedback** - Get tactile confirmation for button presses with customizable vibration settings.
- **Toggle Icons** - Tap "Show/Hide Icons" in the remote preview to switch between icon and text label views.


## Supported IR Repositories

Nope Remote supports downloading and importing codes from the following community databases:

- **[IRDB by Probonopd](https://github.com/probonopd/irdb)** - Massive community-driven database.
- **[IRDB by IREXT](https://github.com/irext/database)** - Extensive commercial device database.
- **[Mi Remote Database](https://github.com/ysard/mi_remote_database)** - Extracted database from Xiaomi's Mi Remote app.
- **[Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB)** - A comprehensive database of infrared remote codes for Flipper Zero, converted for use.
- **[Flipper Devices IRDB](https://github.com/flipperdevices/IRDB)** - The official Flipper Devices repository of infrared remote codes.

## Tech Stack

- **Language** - [Kotlin](https://kotlinlang.org/)
- **UI Framework** - [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Architecture** - MVVM (Model-View-ViewModel)
- **Dependency Injection** - [Dagger Hilt](https://dagger.dev/hilt/)
- **Local Database** - [Room](https://developer.android.com/training/data-storage/room)
- **Networking** - [Retrofit](https://square.github.io/retrofit/) & NSD (Network Service Discovery)
- **Asynchronous Processing** - Coroutines & Flow

## Getting Started

### Prerequisites

- **For Android TV**: Connected to the local network as your Android TV / Google TV (supports automated mDNS discovery on the same Wi-Fi or manual IP connection across VLANs/subnets; no IR blaster required).
- **For Infrared**: An Android device with a built-in **IR Blaster**.
- Android SDK 36 installed.
- Minimum Android version: 6.0 (API Level 23).

## Installation

Download the latest APK from the [Releases](https://github.com/monuk7735/NopeRemote/releases) page.

## Build from Source

1. **Clone the repository:**
   ```bash
   git clone https://github.com/monuk7735/NopeRemote.git
   ```
2. **Open in Android Studio:**
   - Launch Android Studio.
   - Select "Open" and navigate to the cloned directory.
3. **Build and Run:**
   - Let Gradle sync the dependencies.
   - Connect your Android device or start an emulator (Note: Emulators do not support IR transmission).
   - Click the **Run** button (green arrow).

## Usage

1. Launch **Nope Remote**.
2. Tap the **"+"** button on the home screen to add a remote.
3. Select your device type and brand.
4. Test the buttons to find the working configuration and save.
5. Go to the **Macros** tab to create sequences like "Watch Movie" (TV On + Soundbar On + Dim Lights).

## Contributing

Contributions are welcome! Please see our **[Contributing Guidelines](CONTRIBUTING.md)** to set up your environment with `mise`, run checks, and submit pull requests.

## Security

Please review our **[Security Policy](SECURITY.md)** for supported versions and instructions on how to report vulnerabilities responsibly.


## License

This project is licensed under the [GPLv3 License](LICENSE).

## Acknowledgments

- **irdb** - Contains/accesses irdb by Simon Peter and contributors, used under permission. For licensing details and for information on how to contribute to the database, see https://github.com/probonopd/irdb
- **mildsunrise** - For IR protocol implementation insights.
- **pyIRDecoder** - For protocol reference patterns.

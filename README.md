# 🎵 SonicGraph

**Math in. Music out.**

SonicGraph is a cross-platform algorithmic music composer built with Kotlin Multiplatform (KMP). It allows users to visualize mathematical functions and generate audio frequencies in real-time, bridging the gap between math and music.

## Features

*   **Pure Kotlin DSP Engine**: The audio synthesis and mathematical parsing logic are written entirely in Kotlin (CommonMain), ensuring >90% code sharing across platforms.
*   **Real-time Visualization**: Visualizes waveforms (Sine, Square, Sawtooth, Triangle) and custom mathematical functions dynamically using Compose Multiplatform.
*   **Math-to-Audio Parser**: A custom recursive descent parser allows users to type mathematical equations (e.g., `sin(440 * t * PI)`) and hear the resulting sound instantly.
*   **Cross-Platform**: Runs natively on Android, iOS, and Desktop (macOS/Linux/Windows).
*   **Modern UI**: Features a clean, "Apple-style" minimalist design with smooth spring animations and adaptive layouts.

## 🎮 How to Use

1.  **Launch the App**: Open the app on your preferred platform.
2.  **Basic Tone**:
    *   Select **Simple** mode.
    *   Click the **Play** button to hear a standard 440Hz Sine wave.
    *   Adjust the **Frequency Slider** to change pitch.
    *   Switch waveforms (Square, Sawtooth, Triangle).
3.  **Algorithmic Composition**:
    *   Switch to **Equation** mode using the segmented control.
    *   Tap the text field.
    *   **Try typing**: `sin(440 * t * PI) * sin(5 * t)` (AM Synthesis)
    *   **Try typing**: `sin(440 * t * PI) + sin(550 * t * PI)` (Chord)
    *   **Try typing**: `sign(sin(440 * t * PI))` (Manual Square Wave)
4.  **Visualize**: Watch the graph react in real-time as you change the equation.

## Architecture

SonicGraph follows a strict **Clean Architecture** with **MVI (Model-View-Intent)** pattern:

*   **Domain Layer**: Pure Kotlin. Contains the `Oscillator`, `EquationParser`, and business logic entities. No platform dependencies.
*   **Data Layer**: Implementation of audio players using platform-specific APIs (AudioTrack for Android, Clip for Desktop) hidden behind a common interface.
*   **Presentation Layer**: Shared Compose UI code using `ViewModel` and `StateFlow` to drive the UI state.
*   **Dependency Injection**: Uses **Koin** for dependency injection across all platforms.

## How to Run

### Prerequisites
*   JDK 11 or higher (JDK 17+ recommended).
*   Android Studio (latest version).
*   Xcode (for iOS target).

### Android
Run the following command in the terminal to build and install the debug APK on a connected device or emulator:
```bash
./gradlew :composeApp:installDebug
```

### Desktop (macOS/Linux/Windows)
Run the desktop application using the Gradle task:
```bash
./gradlew :composeApp:run
```

### iOS
1.  Open the `iosApp/iosApp.xcodeproj` in Xcode.
2.  Ensure the build phase script is configured to run the Gradle task `:composeApp:embedAndSignAppleFrameworkForXcode`.
3.  Select a simulator and press Run (Cmd+R).

## License
This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

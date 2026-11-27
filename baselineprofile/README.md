# Android performance checks

Generate profiles on a connected Android 13+ device or emulator.

```sh
./gradlew :androidApp:generateBaselineProfile
./gradlew :androidApp:assembleRelease
```

The generator records startup separately from navigation and scrolling. It uses the English demo UI and requires at least one session in the selected period.

Generated text profiles are stored in `androidApp/src/main/generated/baselineProfiles`. Commit these files when the recorded journeys change. Regular release builds package the saved profiles without requiring a connected device.

Run the navigation frame benchmark on a physical device.

```sh
./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.fitfat.user.baselineprofile.NavigationBenchmark
```

Benchmark results and traces are written under `baselineprofile/build/outputs`. Compare runs on the same device and build configuration. Emulator timings are useful for finding regressions, while physical devices establish release performance.

The currently saved profile records startup. Navigation recording stopped when the emulator disconnected. Regenerate the profiles once a device is available to add the full navigation and scrolling journey.

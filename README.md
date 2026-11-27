This is a Kotlin Multiplatform project targeting Android, iOS.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
    - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
    - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
      For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
      the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
      Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
      folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and
options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
### Impact Details

Tapping a session's impact row, a single timeline dot, or an item in the grouped/all-impacts list opens the same Impact Details destination. Navigation passes the session and impact IDs. Phone layouts stack the metrics, session, head, chart, and notes. Wide layouts place the head beside the metrics and session information.

The feature lives under `shared/src/commonMain/kotlin/com/fitfat/user/features/impact/`.

- `model/ImpactDetail.kt` defines measurements, waveform samples, feelings, and the reported note.
- `service/ImpactDetailService.kt` is the API boundary for loading one impact and reading/saving its note.
- `service/DemoImpactDetailService.kt` supplies synthetic OBLS/AUC values and acceleration curves for existing demo impacts. Edit this file to change demo measurements or waveform shapes. These fixtures are not a clinical scoring algorithm.
- `viewmodel/ImpactDetailViewModel.kt` loads off the UI thread and manages draft, dirty, saving, success, and failure states. Failed saves retain the draft. Edits made during a save remain dirty afterward.
- `viewmodel/SpikeSeries.kt` filters invalid samples and bounds the plotted curve to 256 points while retaining bucket minima/maxima and the overall peak. Supply the full waveform to the service model; the view does not process the full data on every frame.
- `view/` contains the responsive screen, summary cards, cached chart drawing, and note form. Text edits only update the notes and save controls.

Selecting **Other** makes the Notes box editable and focuses it. Preset choices use the same box as a summary. The custom input supports multiple lines, a Done action, scrolling above the keyboard, and retained draft text during rotation. Android explicitly uses `adjustResize`; iOS delegates keyboard avoidance to Compose insets instead of also panning the whole controller. Saved Other notes reopen without automatically showing the keyboard.

Visible text is in `shared/src/commonMain/composeResources/values/strings.xml`. Search for `impact_details`, `head_gestures`, `notes`, `feeling_headache`, or `save_note`. The app name and common labels use the same resource file.

Session counts and per-impact events still come from `features/home/service/DemoSessions.kt` and `features/session/service/DemoSessionDetail.kt`. Preserve each impact's ID when editing its sample values so its stored note stays attached to the same event. Use new IDs for genuinely new events.

Saved notes are local to this installation. Android uses private SharedPreferences and iOS uses NSUserDefaults through `ImpactNoteStore` platform implementations in `shared/src/androidMain/` and `shared/src/iosMain/`. Each record is keyed by both session ID and impact ID. To add server persistence, inject another `ImpactDetailService` through `core/dependencyinjection/AppDependencies.kt`; keep device/API parsing and scoring in that service, outside the views. Load history summaries in pages and fetch an individual impact's waveform on demand rather than returning every session's waveforms in the dashboard response.

The head renderer is shared at `ui/components/head/ImpactHead.kt`. Pass one selected direction for Impact Details or multiple directions for a session preview. `zoomEnabled` enables pinch zoom and `styledReset` selects the dark reset control. `rememberHeadCameraState()` can be hoisted when an adaptive layout moves the viewer, preserving pose and zoom. Zoom and viewport resizing use drawing transforms; camera projection runs on the background dispatcher. The session preview keeps its existing behavior with no Reset button and an inactive location-map label.

Feature checks are in `shared/src/androidHostTest/kotlin/com/fitfat/user/features/impact/ImpactDetailsTest.kt`.

### Head rendering performance

Both the session preview and Impact Details use `ui/components/head/ImpactHead.kt`. Keep using this shared component for future head views.

- Camera updates are conflated and follow the display frame clock. One projection runs per viewer at a time, using the latest pose, rather than cancelling work for every touch event.
- Impact ray intersection and heat-map preparation use scalar calculations, with sampling capped at 180 surface directions.
- `HeadProjection.kt` uses primitive buffers and stable radix ordering. Published vertex arrays are never modified, so cached projections can serve multiple viewers safely.
- `HeadLightingPalette.kt` shares a small material table instead of converting every vertex colour through Oklab for each frame. Lighting uses 8-bit shades and 128 heat intervals. The original head mesh and triangle ordering remain intact.
- Mesh drawing is isolated in a viewport-sized graphics layer. Zoom changes the layer transform. Page movement and zoom do not re-record the mesh drawing instructions.
- Each camera retains one immutable prepared frame across layout moves and scrolling. Only pose and zoom enter saved state. Session previews hoist the camera above the lazy list so scrolling them offscreen does not discard the prepared frame.
- The shared preview cache remains limited to four entries. There is no continuous render loop while idle and no bitmap readback on the UI thread.

`HeadRenderingTest.kt` checks depth ordering, tied triangles, concurrent projection, and immutability of published frames. Runtime smoothness should be measured with release builds on the target devices; desktop renderer benchmarks do not establish mobile frame rates.

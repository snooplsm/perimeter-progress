# Perimeter Progress Bar

Reusable SwiftUI and Jetpack Compose progress components for wrapping progress around content.

Includes seekable rounded-rectangle perimeter progress bars and simple linear fill bars.
Pass `inset` to draw the perimeter progress further inside an existing border or shape.
When pairing with seekable perimeter progress, pass the same `inset` to keep taps and drags aligned with the visible path.

## Repository Structure

- `Package.swift` - root Swift Package manifest for the iOS/macOS library product `AdverseProgress`.
- `build.gradle.kts`, `settings.gradle.kts`, `gradlew` - root Android publishing project; the Android library is exposed as Gradle module `:android`.
- `library/android` - Android library source, package `one.adverse.progress`.
- `library/android/src/test` - Android unit tests for seekable perimeter behavior.
- `library/ios/Sources/AdverseProgress` - SwiftUI library source.
- `library/ios/Tests/AdverseProgressTests` - Swift Package tests for seekable perimeter behavior.
- `sample/android` - runnable Android sample app that consumes `library/android` as a local module.
- `sample/ios` - runnable iOS SwiftUI sample app that compiles the local library sources.
- `docs/media` - README demo videos and GIF previews.

## Components

- Android `Modifier.perimeterProgress` - Jetpack Compose rounded-rectangle progress drawn around any composable.
- Android `Modifier.progressBorder` - alias for `perimeterProgress` when the border language fits the UI.
- Android `PerimeterProgressBar` - standalone Jetpack Compose rounded-rectangle perimeter progress.
- Android `RectProgressBar` - Jetpack Compose rounded horizontal fill progress.
- Android `Modifier.seekablePerimeterProgress` - tap and drag seeking around the perimeter.
- iOS `View.perimeterProgress` - SwiftUI rounded-rectangle progress drawn around any view.
- iOS `View.progressBorder` - alias for `perimeterProgress` when the border language fits the UI.
- iOS `PerimeterProgressBar` - standalone SwiftUI rounded-rectangle perimeter progress.
- iOS `LinearFillProgressBar` - SwiftUI rounded horizontal fill progress.
- iOS `View.seekablePerimeterProgress` - tap and drag seeking around the perimeter.

## Demos

The sample apps support tap and drag seeking on the perimeter and linear bars. These previews show dragging around the perimeter path.

### Android

![Android perimeter drag demo](docs/media/android-perimeter-drag.gif)

[Full Android mp4](docs/media/android-perimeter-drag.mp4)

### iOS

![iOS perimeter drag demo](docs/media/ios-perimeter-drag.gif)

[Full iOS mp4](docs/media/ios-perimeter-drag.mp4)

## Android

After the Android artifact is published to Maven Central:

```kotlin
repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation("one.adverse:perimeter-progress:1.0.0")
}
```

Use the components from package `one.adverse.progress`.

```kotlin
import one.adverse.progress.RectProgressBar
import one.adverse.progress.perimeterProgress
import one.adverse.progress.seekablePerimeterProgress

Box(
    modifier = Modifier
        .fillMaxWidth()
        .height(420.dp)
        .perimeterProgress(
            progress = progress,
            strokeWidth = 8.dp,
            cornerRadius = 32.dp,
            color = Color(0xFF10A37F),
            trackColor = Color.Black.copy(alpha = 0.12f),
            inset = 4.dp,
            perimeterStart = 0.66f
        )
        .seekablePerimeterProgress(
            progress = progress,
            strokeWidth = 8.dp,
            cornerRadius = 32.dp,
            inset = 4.dp,
            perimeterStart = 0.66f,
            onSeek = { progress = it }
        )
)

RectProgressBar(
    progress = 0.72f,
    color = Color(0xFF10A37F),
    modifier = Modifier
        .fillMaxWidth()
        .height(12.dp)
)
```

Run the Android sample:

```sh
cd sample/android
./gradlew :app:installDebug
```

## iOS

Add the Swift package from GitHub:

```swift
.package(url: "https://github.com/snooplsm/perimeter-progress.git", from: "1.0.0")
```

Then import the product:

```swift
import SwiftUI
import AdverseProgress

RoundedRectangle(cornerRadius: 24, style: .continuous)
    .fill(.black)
    .overlay {
        Text("Perimeter")
            .foregroundStyle(.white)
    }
    .perimeterProgress(
        progress: progress,
        color: Color(red: 0.0627, green: 0.6392, blue: 0.498),
        trackColor: .black.opacity(0.12),
        lineWidth: 8,
        cornerRadius: 32,
        inset: 4
    )
    .seekablePerimeterProgress(
        progress: $progress,
        lineWidth: 8,
        cornerRadius: 32,
        inset: 4,
        perimeterStart: 0
    )
    .frame(height: 420)

LinearFillProgressBar(
    progress: 0.72,
    color: Color(red: 0.0627, green: 0.6392, blue: 0.498)
)
.frame(height: 12)
```

Run the iOS sample:

```sh
open sample/ios/AdverseProgressSample.xcodeproj
```

Then choose an iOS simulator and run the `AdverseProgressSample` scheme from Xcode.

From the command line:

```sh
xcodebuild \
  -project sample/ios/AdverseProgressSample.xcodeproj \
  -scheme AdverseProgressSample \
  -configuration Debug \
  -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' \
  build
```

## Notes

- `progress` is clamped to `0...1` on both platforms.
- Perimeter progress supports wraparound when `perimeterStart + progress > 1`.
- Seekable perimeter progress clamps drag gestures at the wrap seam so a held drag cannot jump from `>=90%` to `0%`, or from `<10%` to `100%`.
- The perimeter path starts on the right edge by default on iOS. Android follows Compose `Path.addRoundRect` path ordering and exposes `perimeterStart` for positioning.
- The components are standalone and do not include app-specific state, warning logic, video timers, or theme dependencies.

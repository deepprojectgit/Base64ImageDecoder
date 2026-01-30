# Base64 Image Viewer Demo

An Android demo app built with **Kotlin** and **Jetpack Compose** that loads and displays images from Base64 strings. It supports **JPG**, **PNG**, **JPEG**, and **SVG** formats with automatic type detection, MVVM, and Clean Architecture.

---

## Features

- **One main screen** with a 5-button grid: PNG, JPG, JPEG, SVG, and Clear
- **Image preview** in a Card; tap a format button to load the corresponding sample
- **Automatic type detection** (raster vs vector) and decoding
- **Custom SVG decoder** (no external libraries) using `XmlPullParser` and Canvas
- **Loading progress dialog** while heavy Base64 is decoded
- **Error handling** with clear messages
- **Large samples** (PNG, JPG, JPEG) loaded from raw resource files to avoid JVM “UTF8 string too large” limits

---

## Tech Stack

- **Kotlin** 1.x
- **Jetpack Compose** (Material 3)
- **MVVM** + Clean Architecture
- **minSdk 24**, **compileSdk / targetSdk 36**
- No third-party image/SVG libraries

---

## How to Run the Demo

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (Hedgehog or newer recommended)
- JDK 11+
- Android SDK with API 36

### Steps

1. **Clone or open the project** in Android Studio.
2. **Sync Gradle** (File → Sync Project with Gradle Files).
3. **Connect a device or start an emulator** (API 24+).
4. **Run the app**: click **Run** (green play) or press `Shift+F10`.
5. On the device:
   - Tap **PNG**, **JPG**, **JPEG**, or **SVG** to load the sample image.
   - Tap **Clear** to reset the preview.

---

## Project Structure

```
app/src/main/
├── java/com/demo/app/
│   ├── MainActivity.kt              # Compose UI: 5 buttons + image preview
│   ├── data/
│   │   ├── decoder/
│   │   │   ├── Base64ImageDecoder.kt   # Type detection, raster/SVG decode → ImageBitmap
│   │   │   └── CustomSvgRenderer.kt    # Custom SVG parser (no libs)
│   │   └── sample/
│   │       └── SampleBase64.kt         # Sample type enum + getBase64ForType()
│   └── ui/
│       ├── state/ImageUiState.kt        # Idle | Loading | Success | Error
│       └── viewmodel/ImageViewModel.kt  # loadSample(), loadImage(), reset()
└── res/
    └── raw/
        ├── sample_png_base64.txt    # PNG Base64 (large samples go here)
        ├── sample_jpg_base64.txt   # JPG Base64
        └── sample_jpeg_base64.txt   # JPEG Base64
```

- **SVG** sample is kept as a `const val` in `SampleBase64.kt` (short enough).
- **PNG / JPG / JPEG** samples are read at runtime from `res/raw/*.txt` to avoid compiler “UTF8 string too large” errors.

---

## Architecture

- **UI**: Single Compose screen; state from ViewModel via `collectAsState()`.
- **ViewModel**: `loadSample(type, context)` loads Base64 (from raw or constant), then `loadImage(base64)` decodes on a background dispatcher and updates `ImageUiState`.
- **Decoder**: `Base64ImageDecoder` detects format (magic bytes / XML), decodes raster with `BitmapFactory` or vector with `CustomSvgRenderer`, then converts to `ImageBitmap` for Compose `Image()`.

---

## Adding Your Own Base64 Samples

### Small strings (e.g. short SVG)

- Add a new `const val` in `SampleBase64.kt` and use it in `getBase64ForType()` for a new `Type` if needed.

### Large strings (PNG, JPG, JPEG)

To avoid **“UTF8 string too large”** when compiling:

1. Put the **raw Base64 string** (no `data:image/...;base64,` prefix, or strip it) in a `.txt` file under `app/src/main/res/raw/`.
2. Name it (e.g. `sample_png_base64.txt`) and reference it in `SampleBase64.getBase64ForType()` via `R.raw.sample_png_base64` (or add a new `Type` and raw resource).
3. Keep the file content as a single line or use `.trim().replace(Regex("\\s"), "")` when reading so newlines/spaces are removed.

Example: replace the contents of `sample_png_base64.txt` with your full PNG Base64 to use your own PNG sample.

---

## Build Commands

```bash
# Debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Clean
./gradlew clean
```

On Windows use `gradlew.bat` instead of `./gradlew`.

---

## License

This project is for demo/educational use.

# Sticker Picker

A simple and modern Android application built with Jetpack Compose that allows users to select a set of images and randomly pick a subset from that collection. The app is designed for persistence, remembering the last selected images for future use.

## Features

* **Image Selection:** Easily select multiple images from your device's gallery using the native system pickers.
* **Random Draw:** Specify the number of images to draw and get a random selection from your chosen set.
* **Persistence:** The last-selected image collection is saved locally using Android DataStore, ensuring it's available even after the app is closed.
* **Full-Screen Preview:** Tap on any image to view it in full-screen mode.
* **Backwards Compatibility:** Utilizes the new Photo Picker API for Android 13+ devices while gracefully falling back to a permission-based approach for older versions.
* **Default Images:** Includes a set of default images for a ready-to-use experience on the first run.


## Technologies Used

* **Kotlin:** The primary programming language.
* **Jetpack Compose:** For building a declarative and reactive user interface.
* **Android DataStore:** For asynchronous and durable data storage.
* **Coil:** An efficient image loading library for Jetpack Compose.
* **AndroidX Activity:** For handling modern activity results contracts.

## Getting Started

To run this project, you need to have Android Studio installed.

1.  Clone the repository:
    ```bash
    git clone [https://github.com/YOUR_USERNAME/YOUR_REPO.git](https://github.com/YOUR_USERNAME/YOUR_REPO.git)
    ```
2.  Open the project in Android Studio.
3.  Build and run the app on a physical device or emulator. The app supports Android 8.0 (Oreo) and above.

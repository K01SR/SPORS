
# APkARiS

APkARiS is an Android application that provides real-time location tracking and chat functionality. It utilizes Bluetooth beacons to monitor the proximity of other devices and displays their location on a map. The app also includes a chat feature for users to communicate with each other.

## Features

*   **User Authentication**: Secure login and registration system.
*   **Real-time Location Tracking**: See the location of other users on a map in real-time.
*   **Bluetooth Beacon Integration**: The app uses Bluetooth beacons to detect nearby devices.
*   **Chat**: Communicate with other users through the in-app chat.
*   **Background Service**: The app can run in the background to continuously monitor for nearby devices.
*   **Forgot Password**: Users can reset their password if they forget it.

## Permissions

The app requests the following permissions to function correctly:

*   **Bluetooth**: To scan for and connect to Bluetooth beacons.
*   **Location**: To access the device's location and show it on the map.
*   **Internet**: To communicate with the server for authentication and chat.
*   **Foreground Service**: To run the beacon scanning service in the background.
*   **Boot Completed**: To start the beacon service automatically when the device boots up.

## Getting Started

To get started with the project, clone the repository and open it in Android Studio. You will need to have the Android SDK installed and configured.

```bash
git clone https://github.com/your-username/apkaris.git
```

Once the project is open in Android Studio, you can build and run it on an Android device or emulator.

## Dependencies

The project uses the following libraries and dependencies:

*   [Retrofit](https://square.github.io/retrofit/): A type-safe HTTP client for Android and Java.
*   [Gson](https://github.com/google/gson): A Java library that can be used to convert Java Objects into their JSON representation.
*   [AltBeacon](https://altbeacon.github.io/android-beacon-library/): An Android library for detecting and interacting with Bluetooth beacons.
*   [Google Maps Services](https://github.com/googlemaps/google-maps-services-java): Java client library for Google Maps API Web Services.


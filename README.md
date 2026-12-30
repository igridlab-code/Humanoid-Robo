# Robot Voice Remote for Android

## Install and connect
1. Download `RobotVoiceRemote.apk` to your Android phone and open it. If Android asks, allow your browser or file manager to install this APK.
2. Pair the servo ESP32 named `ESP32_Robot` in Android Bluetooth settings.
3. Flash `motor_voice_control_bluetooth.ino` to the movement ESP32. It advertises as `ESP32_Motor`.
4. Open Robot Voice Remote and allow microphone and Bluetooth permissions. Connect each ESP32 in the app.
5. Paste your Gemini API key into the app to use natural-language task matching. The app supports voice commands, manual motor and servo buttons, and 50 sequenced tasks.

Your servo sketch can stay unchanged. The movement board must use the included Bluetooth sketch. Motor commands are F/B/L/R/S; the firmware automatically stops motion if commands stop arriving.

## Package
`RobotVoiceRemote.apk` is a debug-signed APK built successfully from this source on Windows. It has not been installed on a phone or tested with the physical robot yet. The source project is included in this folder and ZIP.

The app sends spoken text and the entered API key to Google's Gemini API over HTTPS for task selection. Keep the key private and do not paste it into chat.

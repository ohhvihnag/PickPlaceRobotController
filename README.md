# Pick & Place Robot Controller (Android)

This Android project mirrors the supplied ESP32 + Blynk guide:
- Direction buttons: Forward V1, Left V2, Right V3, Backward V4
- Servo sliders: Base V5, Shoulder V6, Elbow V7, Gripper V8
- Blynk Cloud External API over HTTPS
- Enter the Blynk device Auth Token in the app

## Build APK on GitHub (no Android Studio required)

1. Sign in to GitHub and create a **new empty repository**.
2. Extract this ZIP on your computer.
3. Upload all files and folders inside the extracted `PickPlaceRobotController` folder to the repository root. Make sure `.github/workflows/build-apk.yml` is included.
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab.
6. Select **Build Android APK** and click **Run workflow** (or wait for the automatic build after pushing).
7. Open the completed workflow run. Under **Artifacts**, download `PickPlaceRobotController-debug-apk`.
8. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Transfer it to your Android phone and install it.

The workflow uses JDK 17 and Gradle 8.7, then runs `assembleDebug` and uploads the APK as a GitHub Actions artifact.

## Before controlling the robot

- ESP32 firmware must already be programmed and connected to Blynk Cloud.
- Configure V1–V8 datastreams as in the project guide.
- The app sends direction values 1/0 and servo angles 0–180.
- The ESP32 firmware and physical wiring must match the pin mapping in the guide.
- Keep the Blynk Auth Token private. Do not commit it into GitHub.

## Important

This project ZIP contains Android source code and a GitHub Actions workflow, not a prebuilt APK. GitHub builds the APK after you upload the project and run the workflow.

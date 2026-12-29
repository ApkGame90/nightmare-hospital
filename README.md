# NIGHTMARE HOSPITAL (Android 3D Survival Horror)

A native Android 3D survival horror escape game built with **Kotlin**, **OpenGL ES 3.0**, **Gradle**, and **Java 17**. No third-party game engine (Unity/Unreal) is used.

## Build via GitHub Actions (Recommended)
1. Push this repository to GitHub (`main` or `master` branch).
2. Open the **Actions** tab and run **Build Nightmare Hospital APK** (runs automatically on push).
3. Download the `NightmareHospital-debug-apk` artifact and install `app-debug.apk` on any Android 7.0+ (API 24+) device supporting OpenGL ES 3.0.

## Build Locally
```bash
gradle :app:assembleDebug
```
Requires JDK 17 and Android SDK Platform 34 (`build-tools;34.0.0`).

## Controls
- **Left side drag**: Virtual movement joystick
- **Right side drag**: First-person camera look
- **USE**: Pick up items, open/unlock doors, hide under beds/inside wardrobes, interact with generator/terminals/exits
- **LIGHT**: Toggle flashlight (battery drains while active; collect batteries to recharge)
- **CROUCH**: Quieter movement
- **RUN**: Sprint (drains stamina and attracts the killer with loud footsteps)
- **DROP**: Drop the last inventory item to distract the killer with noise
- **BAG**: Inspect collected items and secret documents

## Escape Routes & Secret Ending
1. **Ending 1 — Ambulance Escape**: Find **Insulated Pliers** (Operating Room) and **Ambulance Key** (Storage Room), repair and start the ambulance in the **Parking Garage**.
2. **Ending 2 — Main Entrance Escape**: Collect **Screwdriver** (Storage), **High-Voltage Fuse** (Laboratory), and **Security Keycard** (Security Room). Restore power at the **Generator Room**, disable locks in the **Security Room**, and exit through **Reception**.
3. **Ending 3 — Rooftop Rescue**: Find the **Rooftop Access Key** (Laboratory) and **Radio Flare Kit** (Basement), unlock the **Rooftop**, and trigger the beacon on the helipad.
4. **Secret Ending — The Truth**: Escape through any route after collecting all **4 Secret Documents** hidden across the hospital.

## Difficulty & Graphics
- **Difficulty**: `EASY`, `NORMAL`, `HARD` (changes killer patrol/chase speed, vision/hearing radius, hiding grace period, battery drain, and HUD hints).
- **Graphics**: `LOW`, `MEDIUM`, `HIGH` (controls shader normal mapping, dynamic point light count, specular reflections, fog density, and dust particle count).

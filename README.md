# RD-Jarvis

Privacy-first Android family safety dashboard.

## Current Android app
- Family-safety dashboard UI with device pairing, permissions, location, camera/microphone session, activity log, and service-status sections.
- Runtime permission status for camera, microphone, and location.
- Shortcut to Android app settings.
- Clear indication when backend services are not connected.

## Not connected yet
- Secure account and device-pairing backend.
- Consent approval handshake between devices.
- WebRTC signaling/media service.
- Live location synchronization and foreground location service.
- Auditable session lifecycle and revocation.

These services must be implemented around explicit approval on the device being shared. Camera, microphone, and location sessions must be visible and stoppable locally. Do not hide Android privacy indicators or collect private call/message content.

## Build
Use JDK 17 and Gradle 8.9:
```bash
gradle assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds a debug APK on pushes and pull requests to `main`.

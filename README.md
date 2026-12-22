# RD-Jarvis

Privacy-first Android companion app.

## Current build
- Runtime permission controls for camera, microphone, and foreground location access.
- Permission status display.
- Shortcuts to Android app settings.
- Clear disclosure that secure pairing, remote streaming, and live location sync are not implemented yet.

## Required architecture for full consent-based sharing
- A secure backend for authenticated device pairing, expiring one-time codes, session authorization, and revocation.
- WebRTC signaling and encrypted media transport for user-approved live camera/audio sessions.
- Android foreground services and persistent notifications for any ongoing camera, microphone, or location session.
- A stop-sharing control available on the device being shared.

## Privacy constraints
The app must not secretly activate sensors, suppress Android privacy indicators, capture calls, read private messages, or bypass OS permissions.

## Build
Use JDK 17 and Gradle 8.9:
```bash
gradle assembleDebug
```

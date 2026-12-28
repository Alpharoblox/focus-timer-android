# NEXUS AI

An independent Android companion prototype for Roblox. It does not modify or inject into the Roblox client.

## Current prototype
- Android MediaProjection consent flow.
- Foreground service with persistent notification.
- Local frame acquisition to verify screen capture.
- No frame storage, upload, AI connection, or game-input automation yet.

## Build
Run `gradle --no-daemon assembleDebug` from this directory. The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Planned stages
1. Validate screen capture on-device.
2. Add an opt-in, authenticated frame relay to a user-controlled backend.
3. Connect an AI interface through a remote MCP-compatible service.
4. Add explicitly user-triggered accessibility controls, with visible status and a kill switch.

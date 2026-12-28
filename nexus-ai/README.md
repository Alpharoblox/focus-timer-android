# NEXUS AI
Android Roblox companion prototype. No injection into or modification of Roblox.

## Opt-in screen relay
- Requires Android MediaProjection permission.
- Frames are scaled to at most 640 px wide, JPEG encoded, and posted about every 2 seconds.
- Nothing is sent until the user enters a relay URL and starts capture.
- HTTPS is required except localhost/private LAN.
- Optional bearer token is sent in Authorization.
- POST body is raw JPEG; Content-Type: image/jpeg; X-NEXUS-Frame-Time is Unix milliseconds.
- Stop in the app ends capture and queued transmission.

The Android sender is implemented. A hosted AI/MCP server is not deployed; ChatGPT cannot receive frames until the user configures a server they control. Protect the endpoint with TLS, authentication and rate limits.

Build: run gradle --no-daemon assembleDebug from this directory.
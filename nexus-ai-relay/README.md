# NEXUS AI Relay

A small authenticated relay for the NEXUS Android screen-capture sender. It accepts JPEG frames at `POST /frame` and exposes the newest frame to MCP clients over Streamable HTTP at `/mcp`.

## What it does

- Accepts only authenticated JPEG uploads.
- Keeps only the newest frame in process memory; it does not write frames to disk.
- Rejects frames larger than 2 MiB.
- Exposes MCP tools:
  - `get_latest_frame` — returns the latest JPEG as an MCP image block, if it is no more than 60 seconds old.
  - `get_frame_status` — reports whether a recent frame exists.
- Requires the same Bearer token for Android uploads and MCP requests.

## Run locally

Requires Node.js 22+.

```sh
cd nexus-ai-relay
npm install
cp .env.example .env
# Set NEXUS_RELAY_TOKEN to a private random value (32+ characters).
# Set ALLOWED_HOST=localhost for local testing.
npm start
```

Health check: `GET http://localhost:3000/health`

Android relay URL: `http://<LAN-IP>:3000/frame` for local-network testing, or an HTTPS URL for a public deployment. Enter the token without the `Bearer ` prefix in NEXUS AI. For internet deployment, use HTTPS and set ALLOWED_HOST to the exact public hostname.

MCP endpoint: `https://<your-host>/mcp` (or local `http://localhost:3000/mcp`). Configure the MCP client with the same Bearer token.

## Deployment to Render (free test instance)

The repository root contains a Render Blueprint. Open the [one-click deploy page](https://render.com/deploy?repo=https://github.com/Alpharoblox/focus-timer-android), sign in to Render, review the generated service, and select Apply. Render generates `NEXUS_RELAY_TOKEN` automatically. The service uses Render's `RENDER_EXTERNAL_HOSTNAME` for Host validation and provisions HTTPS.

After deployment:

1. Open the service in Render and wait until its deploy is Live.
2. Copy its public URL. Android relay URL is `https://YOUR-SERVICE.onrender.com/frame`; MCP URL is `https://YOUR-SERVICE.onrender.com/mcp`.
3. In Render > Environment, reveal/copy `NEXUS_RELAY_TOKEN`. Enter that same secret in the NEXUS AI app's token field and save settings.
4. Start screen capture in NEXUS AI. The service health endpoint is `https://YOUR-SERVICE.onrender.com/health`.

The free Render instance sleeps after 15 minutes without inbound traffic and may take about a minute to wake. It remains awake while NEXUS sends frames every few seconds. The latest frame is held only in memory and is lost after a restart/sleep; this is suitable for testing, not production.

A hosting account and the user's approval of the deployment are required; ChatGPT cannot create or accept a Render account on the user's behalf. The MCP endpoint uses Bearer-token authentication; configure a compatible MCP client with that token. ChatGPT custom MCP connections are currently limited to Business and Enterprise/Edu workspaces, and setup is web-only, so they are not available from a Free account or the Android app.

## Privacy and limitations

Screen frames are transmitted only after the user starts Android screen capture and configures this relay. The relay retains only the latest frame in memory and overwrites it when a new frame arrives. Stop screen capture in the Android app to stop sending frames.

This relay does not inject code into Roblox, bypass Roblox protections, or control the game. It only transports user-authorized screen images to an MCP client. It is a relay, not an AI model: the connected MCP host must call `get_latest_frame` and provide the returned image to a vision-capable model.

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

## Deployment

The repository includes a Dockerfile. Deploy the `nexus-ai-relay` directory to a Node.js 22 container host and configure:

- `NEXUS_RELAY_TOKEN`: a long random secret (never commit it).
- `ALLOWED_HOST`: the exact hostname used to reach the service.
- `PORT`: normally supplied by the hosting platform.

The service is not deployed automatically by GitHub Actions. A hosting account and deployment configuration are still required. The in-memory latest frame is lost when the process restarts, and multiple replicas need shared storage before they can be used together.

## Privacy and limitations

Screen frames are transmitted only after the user starts Android screen capture and configures this relay. The relay retains only the latest frame in memory and overwrites it when a new frame arrives. Stop screen capture in the Android app to stop sending frames.

This relay does not inject code into Roblox, bypass Roblox protections, or control the game. It only transports user-authorized screen images to an MCP client. It is a relay, not an AI model: the connected MCP host must call `get_latest_frame` and provide the returned image to a vision-capable model.

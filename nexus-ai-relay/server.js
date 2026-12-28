import crypto from "node:crypto";
import { createMcpExpressApp } from "@modelcontextprotocol/express";
import { toNodeHandler } from "@modelcontextprotocol/node";
import { createMcpHandler, McpServer } from "@modelcontextprotocol/server";
import * as z from "zod/v4";

const PORT = Number(process.env.PORT || 3000);
const TOKEN = process.env.NEXUS_RELAY_TOKEN || "";
const ALLOWED_HOST = process.env.ALLOWED_HOST || process.env.RENDER_EXTERNAL_HOSTNAME || "localhost";
const MAX_FRAME_BYTES = 2 * 1024 * 1024;
const MAX_FRAME_AGE_MS = 60_000;

if (TOKEN.length < 32) {
  throw new Error("NEXUS_RELAY_TOKEN must be at least 32 characters.");
}

let latestFrame = null;

function tokenMatches(header) {
  if (!header?.startsWith("Bearer ")) return false;
  const supplied = Buffer.from(header.slice(7));
  const expected = Buffer.from(TOKEN);
  return supplied.length === expected.length && crypto.timingSafeEqual(supplied, expected);
}

function requireToken(req, res, next) {
  if (!tokenMatches(req.headers.authorization)) {
    res.status(401).json({ error: "Unauthorized" });
    return;
  }
  next();
}

const app = createMcpExpressApp({
  host: "0.0.0.0",
  allowedHosts: [ALLOWED_HOST]
});

app.get("/health", (_req, res) => {
  res.json({ ok: true, service: "nexus-ai-relay", frameAvailable: Boolean(latestFrame) });
});

app.post(
  "/frame",
  requireToken,
  (req, res, next) => {
    const chunks = [];
    let size = 0;
    req.on("data", (chunk) => {
      size += chunk.length;
      if (size > MAX_FRAME_BYTES) {
        res.status(413).json({ error: "Frame too large (max 2 MiB)." });
        req.destroy();
        return;
      }
      chunks.push(chunk);
    });
    req.on("end", () => {
      if (res.headersSent) return;
      const frame = Buffer.concat(chunks);
      const isJpeg = frame.length > 3 &&
        frame[0] === 0xff && frame[1] === 0xd8 &&
        frame[frame.length - 2] === 0xff && frame[frame.length - 1] === 0xd9;
      if (!isJpeg) {
        res.status(415).json({ error: "Expected a complete JPEG image." });
        return;
      }
      latestFrame = { data: frame, receivedAt: Date.now(), bytes: frame.length };
      res.status(202).json({ accepted: true, bytes: frame.length, receivedAt: latestFrame.receivedAt });
    });
    req.on("error", next);
  }
);

const mcpHandler = createMcpHandler(() => {
  const server = new McpServer({ name: "nexus-ai-relay", version: "1.0.0" });

  server.registerTool(
    "get_latest_frame",
    {
      description: "Retrieve the latest screen image explicitly shared by the user's NEXUS Android app. Returns a JPEG image and capture metadata.",
      inputSchema: z.object({})
    },
    async () => {
      if (!latestFrame) {
        return { content: [{ type: "text", text: "No screen frame has been received yet. Start screen capture in NEXUS AI." }], isError: true };
      }
      if (Date.now() - latestFrame.receivedAt > MAX_FRAME_AGE_MS) {
        return { content: [{ type: "text", text: "The latest frame is stale. Ask the user to keep screen sharing active." }], isError: true };
      }
      return {
        content: [
          { type: "image", data: latestFrame.data.toString("base64"), mimeType: "image/jpeg" },
          { type: "text", text: JSON.stringify({ receivedAt: new Date(latestFrame.receivedAt).toISOString(), ageMs: Date.now() - latestFrame.receivedAt, bytes: latestFrame.bytes }) }
        ]
      };
    }
  );

  server.registerTool(
    "get_frame_status",
    {
      description: "Check whether NEXUS has recently sent a screen frame.",
      inputSchema: z.object({})
    },
    async () => ({
      content: [{
        type: "text",
        text: JSON.stringify({
          available: Boolean(latestFrame && Date.now() - latestFrame.receivedAt <= MAX_FRAME_AGE_MS),
          receivedAt: latestFrame ? new Date(latestFrame.receivedAt).toISOString() : null,
          ageMs: latestFrame ? Date.now() - latestFrame.receivedAt : null,
          bytes: latestFrame?.bytes ?? null
        })
      }]
    })
  );

  return server;
});

const nodeMcpHandler = toNodeHandler(mcpHandler);
app.all("/mcp", requireToken, (req, res) => {
  void nodeMcpHandler(req, res, req.body);
});

app.listen(PORT, "0.0.0.0", () => {
  console.log(`NEXUS AI Relay listening on port ${PORT}`);
});

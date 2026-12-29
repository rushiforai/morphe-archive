/**
 * Minimal Cloudflare Worker + Durable Object WebSocket relay for MaterialTidal Jam Sessions
 * (Variant B over the Internet / mobile networks).
 *
 * Deploy with Wrangler:
 *   1. Create wrangler.toml binding `JAM_ROOMS` to Durable Object class `JamRoom`.
 *   2. Run `wrangler deploy`.
 *   3. Enter `wss://<your-worker>.workers.dev/ws` in TIDAL -> Settings -> MaterialTidal -> Jam Session.
 */
export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname !== "/ws") {
      return new Response("MaterialTidal Jam Relay OK", { status: 200 });
    }
    const room = (url.searchParams.get("room") || "").toUpperCase().replace(/[^A-Z0-9-]/g, "");
    if (!room) {
      return new Response("Missing room", { status: 400 });
    }
    const id = env.JAM_ROOMS.idFromName(room);
    return env.JAM_ROOMS.get(id).fetch(request);
  },
};

export class JamRoom {
  constructor(state) {
    this.state = state;
    this.hostSocket = null;
    this.hostToken = null;
    this.lastStateJson = null;
    this.guests = new Map(); // guestId -> WebSocket
  }

  async fetch(request) {
    if (request.headers.get("Upgrade") !== "websocket") {
      return new Response("Expected WebSocket", { status: 426 });
    }
    const url = new URL(request.url);
    const role = url.searchParams.get("role") || "guest";
    const token = url.searchParams.get("token") || "";

    const pair = new WebSocketPair();
    const [client, server] = Object.values(pair);
    server.accept();

    if (role === "host") {
      if (this.hostSocket) {
        try { this.hostSocket.close(1000, "Replaced by host"); } catch {}
      }
      this.hostSocket = server;
      this.hostToken = token;
      server.addEventListener("message", (ev) => this.onHostMessage(ev.data));
      server.addEventListener("close", () => {
        if (this.hostSocket === server) {
          this.hostSocket = null;
          this.lastStateJson = null;
        }
      });
    } else {
      if (!this.hostSocket || (token && this.hostToken && this.hostToken !== token)) {
        server.close(1008, "Invalid room or token");
        return new Response(null, { status: 101, webSocket: client });
      }
      const guestId = crypto.randomUUID();
      this.guests.set(guestId, server);
      if (this.lastStateJson) {
        try { server.send(this.lastStateJson); } catch {}
      }
      server.addEventListener("message", (ev) => this.onGuestMessage(guestId, ev.data));
      server.addEventListener("close", () => {
        this.guests.delete(guestId);
      });
    }

    return new Response(null, { status: 101, webSocket: client });
  }

  onHostMessage(raw) {
    try {
      const msg = JSON.parse(raw);
      if (msg.type === "state") {
        this.lastStateJson = raw;
        for (const ws of this.guests.values()) {
          try { ws.send(raw); } catch {}
        }
      } else if (msg.type === "rpc_resp" && msg._to) {
        const guest = this.guests.get(msg._to);
        if (guest) {
          delete msg._to;
          try { guest.send(JSON.stringify(msg)); } catch {}
        }
      }
    } catch {}
  }

  onGuestMessage(guestId, raw) {
    if (!this.hostSocket) return;
    try {
      const msg = JSON.parse(raw);
      if (msg.type === "rpc") {
        msg._from = guestId;
        this.hostSocket.send(JSON.stringify(msg));
      }
    } catch {}
  }
}

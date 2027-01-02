# sf-bridge

Lets the patched Chess.com app on your phone run Game Review on **Stockfish 19 running on your PC or remote Node.js host** instead of your phone's CPU. It is the server paired with *Game Review on your computer* in [Showshin's Patches](../README.md).

Zero dependencies, zero telemetry, UCI over TLS 1.2+ with HMAC-SHA256 challenge-response auth and certificate fingerprint pinning — tuned for maximum speed on any host:
- **Pre-warmed & recycled engine pool (`SF_SPARES`)**: defaults to 2 warm Stockfish processes on ≥8-core hosts (1 otherwise) with NNUE, default `Threads`, `Hash=64MB`, and `MultiPV=2` already applied; recycles clean engines on disconnect so startup drops to ~10ms on LAN.
- **In-memory LRU eval cache (`SF_CACHE_MAX=4096`)**: keyed by exact `(position, nodes, multiPv)` to serve Fishnet's ~17% chunk-overlap duplicates and repeated openings in <0.1ms.
- **Review UCI output compaction**: collapses node-bounded review searches (`go nodes` / `batch`) to only the final `info` per `MultiPV` slot + `bestmove` in one TCP write (~88% less traffic and client parsing overhead); `go depth` / `go movetime` / `go nodes ... searchmoves ...` still stream uncached and uncompacted; `go infinite` is rejected.
- **WAN chunk batching (`batch 1`)**: searches up to 6 positions per chunk back-to-back on the server with zero per-move network round-trips (automatically enabled by the app when RTT ≥ 10ms).
- **Panel / VPS ready**: automatically reads `SERVER_PORT` / `PORT` / `TCP_PORT`, auto-detects Windows/Linux/macOS Stockfish binaries, fixes executable permissions (`chmod +x` or `noexec` temp-dir fallback), and caps reported cores on shared containers.

## Requirements

- **Node.js 18+** (<https://nodejs.org>)
- **Stockfish 17+** (<https://stockfishchess.org/download/> — Stockfish 19 recommended)

## Option 1 — Run on your PC (LAN Wi-Fi)

1. Copy the `bridge/` folder to your PC (e.g. `C:\sf-bridge`).
2. Put `stockfish.exe` (Windows) or `stockfish` (macOS/Linux) next to `server.js` (or set `SF_PATH`).
3. Allow TCP port `7892` through your firewall once:
   - **Windows (Admin PowerShell):**
     ```powershell
     netsh advfirewall firewall add rule name="sf-bridge" dir=in action=allow protocol=TCP localport=7892 profile=any remoteip=localsubnet
     ```
   - **Linux:**
     ```bash
     sudo ufw allow 7892/tcp
     ```
4. Start the bridge:
   ```bash
   node server.js
   ```
   First run generates `token.txt`, `bridge-cert.pem`, and `bridge-key.pem` next to `server.js`.
5. On your phone, open **More → Showshin's Patches → Game Review on your computer**:
   - Enter the **Computer address** (e.g. `192.168.1.10:7892`, or tap **Find on the network**).
   - Paste the **Token** from `token.txt`.
   - Tap **Test the connection**.

## Option 2 — Run on a Node.js host (Pterodactyl / Altare / VPS)

1. Upload `server.js` (rename to `index.js` if your panel starts `node index.js`) and the Linux Stockfish binary (`stockfish/stockfish-linux-x86-64-universal` or set `SF_PATH`).
2. Start the server — `server.js` automatically binds `SERVER_PORT` / `PORT` and ensures the Stockfish binary is executable.
3. Put `<host>:<port>` and the token from `token.txt` into **More → Showshin's Patches → Game Review on your computer**.

## Environment variables (all optional)

| Variable | Default | Purpose |
|---|---|---|
| `SERVER_PORT` / `PORT` / `TCP_PORT` | `7892` | TCP port to listen on |
| `SF_PATH` | auto-detected | Path to Stockfish binary |
| `SF_CORES` | host cores (capped at 8 on panels) | Core count advertised to the app for *Auto* threads |
| `SF_SPARES` | `2` (≥8 cores) / `1` | Pre-warmed & recycled Stockfish processes (`0` disables) |
| `SF_CACHE_MAX` | `4096` | Max cached node-bounded evals in RAM (`0` disables) |
| `SF_MAX_CONNS` | `16` | Maximum simultaneous client connections |
| `SF_MAX_HASH_MB` | `1024` | Upper bound for the `Hash` option (MB) |
| `SF_TLS_CERT` / `SF_TLS_KEY` | `bridge-cert.pem` / `bridge-key.pem` | Optional custom TLS certificate and key paths |
| `SF_INSECURE_TCP` | off | Set to `1` only for plain-TCP testing; not supported by the app |

## Testing & benchmarking

While `node server.js` is running:

```bash
node test-tcp.mjs    # verifies auth rejection, pipelined UCI handshake, single search, and batch 1
node bench-tcp.mjs   # times 100k / 300k / 1M / 5M nodes per move
```

## Protocol

```text
TLS 1.2+ (self-signed ECDSA P-256 certificate; app pins its SHA-256 fingerprint)
server: sf-bridge 2 cores 12 batch 1 nonce <32 hex>
client: auth hmac <HMAC-SHA256(token, "sf-bridge:" + nonce) as hex>
server: auth ok            (or "auth fail" and disconnect)
... whitelisted UCI in both directions, plus:
client: batch <nodes>\t<position 1>\t<position 2>...
```

The app auto-pins the certificate fingerprint on the first manual connection; auto-scan only connects to an already pinned fingerprint. The raw token never travels over the wire. `setoption` is limited to `Threads`/`Hash`/`MultiPV` (clamped) and `go` to bounded `nodes`/`depth`/`movetime` commands.

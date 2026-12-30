# Beginner's Guide: Setting Up Withheld Bypass (No VPN Needed)

`NewX: Bypass withheld restrictions` lets you view country-withheld accounts, posts, replies, search results, media, and X Spaces without turning on a system-wide VPN.

## Stock-first defaults & privacy

- **Opt-in by default:** This feature is **OFF** after patching. Enable **Bypass withheld restrictions** in **X Enhanced Settings → Content → Withheld bypass** and restart X when you want to use it.
- **No third-party relay by default:** Relayed requests carry your X session headers (`authorization`, `cookie`). For privacy and security, **API relay URL is left blank by default** — no traffic is ever routed through an unknown third-party relay unless you explicitly configure your own URL.
- **Without a relay:** Turning on **Bypass withheld restrictions** strips client-side `withheld_scope` / `withheld_in_countries` flags and uses the fallback API (`https://api.fxtwitter.com`) to recover withheld post tombstones and profile bios.
- **Full bypass (timelines, profiles, replies, searches, media, and X Spaces):** Deploy your own private free **API Relay** (~2 minutes) using Step 1 below and paste your URL into **X Enhanced Settings** or the Morphe patch options.

> 💡 **Don't worry about hitting free limits:** **Selective on-demand relay** is enabled by default. Normal browsing goes directly to X (`0` relay requests). Only withheld posts, withheld profiles, blocked searches, blocked media, and blocked Spaces are sent through your relay — saving ~95% of your free quota.

---

## Step 1: Pick & Deploy Your Own Free US Relay (Choose ONE)

### Option A — Cloudflare Workers (Easiest, Free 100,000 requests/day)

No terminal or coding tools needed — you can do everything in your browser:

1. Create or log in to a free account at [dash.cloudflare.com](https://dash.cloudflare.com).
2. In the left menu, open **Compute (Workers) → Workers & Pages → Create → Start with Hello World!**.
3. Give it a name (e.g. `x-relay-withheld`) and click **Deploy**.
4. Click **Edit code**, delete the sample code inside `worker.js`, and paste the contents of [`cloudflare_worker.js`](../scripts/withheld-relay/cloudflare_worker.js). Click **Deploy** in the top right.
5. ⚠️ **Important — Pin to the US region:**
   - If you deploy from the terminal with [`wrangler.jsonc`](../scripts/withheld-relay/wrangler.jsonc) (`npx wrangler deploy`), US placement (`aws:us-east-1`) is configured automatically.
   - If using the web dashboard, go to your Worker's **Settings → Placement → Edit**, choose an explicit region (or deploy via `npx wrangler deploy` from `scripts/withheld-relay/` so `"placement": { "region": "aws:us-east-1" }` is applied). Without US placement, Cloudflare runs in the nearest local data center, which may still be restricted.
6. Test your URL in a browser by opening `https://<your-worker>.<your-subdomain>.workers.dev/__relay_health` — you should see `{"ok":true,...}`.
7. Copy your base URL (without `/__relay_health`, e.g. `https://x-relay-withheld.yourname.workers.dev`).

<details>
<summary>Alternative: 2-command Cloudflare CLI deploy with US pinning pre-configured</summary>

```bash
cd scripts/withheld-relay
npx wrangler login
npx wrangler deploy
```

</details>

---

### Option B — Deno Deploy (Browser-only, Free)

1. Sign in at [dash.deno.com](https://dash.deno.com) and click **New Playground**.
2. Paste the contents of [`deno_relay.ts`](../scripts/withheld-relay/deno_relay.ts) and click **Save & Deploy**.
3. Deno Deploy uses US/EU egress automatically for this relay. Copy your `https://<project>.deno.dev` URL.

---

### Option C — AWS Lambda (1-command script, Free 1,000,000 requests/month)

If you already have [AWS CLI v2](https://aws.amazon.com/cli/) logged in (`aws login` or `aws configure`):

**Windows (PowerShell):**
```powershell
.\scripts\withheld-relay\deploy_aws_lambda.ps1 -Region us-east-1
```

**Linux / macOS:**
```bash
chmod +x scripts/withheld-relay/deploy_aws_lambda.sh
./scripts/withheld-relay/deploy_aws_lambda.sh us-east-1
```

Copy the printed `https://...lambda-url.us-east-1.on.aws` URL.

---

### Option D — Already have a SOCKS5 or HTTP proxy?

If you don't want to deploy a serverless relay, you can paste a `socks5://user:pass@host:port` or `http://host:port` proxy into **Per-app proxy URL** instead. It only tunnels X domains, leaving every other app on your phone untouched.

---

## Step 2: Enable & Paste Your URL in X

You can configure the relay in **either** place:

### Method 1 — Inside the X app (After patching)
1. Open the patched X app and tap your profile picture → **Settings & privacy → X Enhanced Settings**.
2. Tap **Content → Withheld bypass**.
3. Turn **Bypass withheld restrictions** **ON** and make sure **Selective on-demand relay** is **ON**.
4. Tap **API relay URL** and paste your self-hosted relay URL (example: `https://x-relay-withheld.yourname.workers.dev`).
5. **Force-close and reopen X** so the new settings and relay URL take effect.

### Method 2 — Inside Morphe Manager (Before patching)
1. When selecting patches for X in Morphe Manager, tap the ⚙️ settings icon next to **NewX: Bypass withheld restrictions**.
2. Paste your self-hosted relay URL into **API relay URL (optional)** before starting the patch.
3. After installing, open **X Enhanced Settings → Content → Withheld bypass**, turn **Bypass withheld restrictions** **ON**, and restart X.

---

## Step 3: Verify it works

1. Open a country-withheld X account or post in X — timelines, replies, profiles, searches, media, and X Spaces should now load normally.
2. Normal accounts and timelines still load straight from X without touching your relay.

---

## Troubleshooting & Privacy

- **Profile still says withheld or posts show empty?** Check that **Bypass withheld restrictions** is ON, verify your Worker is placed in a US region (`__relay_health` shows response header `Cf-Placement: remote-IAD`), and restart X completely after pasting your URL.
- **Audio Spaces live chat (`wss://`)**: WebSocket chat streams bypass serverless HTTP relays cleanly. If Space chat itself is blocked in your region, add a `socks5://` proxy in **Per-app proxy URL**.
- **Supported relayed domains**: `*.x.com`, `*.twitter.com`, `*.pscp.tv`, `*.periscope.tv`, `video.twimg.com`, `pbs.twimg.com`, and `ton.twimg.com`. All other requests return `403`.
- **Keep your relay URL private!** Requests carry your X session headers (`authorization`, `cookie`). Never share your personal Worker/Lambda URL with anyone else.

<details>
<summary>Technical details: headers & selective routing behavior</summary>

- Client IP and edge-forwarding headers (`host`, `x-relay-target-host`, `cf-*`, `x-forwarded-*`, `x-amzn-*`, `cloudfront-*`, `true-client-ip`, `x-real-ip`) are stripped before forwarding upstream.
- **Selective on-demand relay** inspects GraphQL/REST responses on demand for active withheld signals (`withheld_in_countries`, `withheld_scope`, `is_withheld_for_profile_policy`, withheld `TweetTombstone`/`TweetUnavailable`/`UserUnavailable`), blocked Spaces HTTP codes (`403`/`404`/`405`/`451` on `*.pscp.tv`, `*.periscope.tv`, `/1.1/live_video_stream/`, `/1.1/broadcasts/`), and blocked `video.twimg.com` (`403`/`405`/`451`) before failing over to your relay.

</details>

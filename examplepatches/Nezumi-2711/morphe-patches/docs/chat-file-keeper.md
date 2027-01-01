# Chat File Keeper — setup and usage guide

> **Before you start:** this guide assumes you already know how to deploy and run your own services:
> Docker and docker-compose, reverse proxies and HTTPS certificates, DNS, S3 storage, and patching and
> installing Android apps. It is written for people with that technical background, so it focuses on
> what is specific to Chat File Keeper and does not cover these basics or every step in between. If something
> here is unfamiliar, the official documentation of each tool is the best place to start. You run your
> server and your data at your own risk.

Chat File Keeper backs up the photos, videos, files and voice messages in your Zalo chats to your own S3
server, **encrypted on the phone** before anything is sent. When Zalo deletes media from its servers
(usually after 14 days, 7 days for files of 100 MB or more), you can still open it in the chat as
usual: Chat File Keeper fetches the copy from the vault, decrypts it and hands it back to Zalo to display.

- Supports **Zalo 26.12.01** only.
- Chat File Keeper is **not** related to zCloud (Zalo's paid service) and sends nothing to Zalo.
- The server only sees encrypted data and hashed object names; no file names, user IDs or content
  in readable form.

## Contents

1. [How it works](#1-how-it-works)
2. [Prepare the S3 server](#2-prepare-the-s3-server)
3. [Patch Zalo](#3-patch-zalo)
4. [Set up in the app](#4-set-up-in-the-app)
5. [Phone settings for background work](#5-phone-settings-for-background-work)
6. [Everyday use](#6-everyday-use)
7. [Moving to a new phone](#7-moving-to-a-new-phone)
8. [Running the server](#8-running-the-server)
9. [Troubleshooting](#9-troubleshooting)
10. [Known limitations](#10-known-limitations)

---

## 1. How it works

**Backup**

1. When Zalo receives a message with a photo, video, file or voice message, Chat File Keeper adds it to a
   queue stored on the phone (it survives closing the app and rebooting the phone).
2. If the file is not on the phone yet, Chat File Keeper asks Zalo itself to download it (like auto-download).
3. The file is encrypted (AES-256-GCM, with a key derived from the vault passphrase using Argon2id)
   and uploaded to the bucket.
4. If the file was downloaded only for the backup (you never opened it), the local copy is deleted
   again after the upload to save space. Files you have opened are never deleted.
5. When Zalo is not running, Android periodically starts Zalo in the background to work through the
   queue (every hour on Wi‑Fi). These runs are only scheduled while the queue has files that are not
   backed up yet.

**Restore**

When Zalo considers a media item "deleted on the server" (expired, or the server returns 404) and
that item is in the vault, Chat File Keeper tells Zalo the media is still available, then, when you open it,
downloads the vault copy to exactly the place Zalo expects. You don't need to do anything.

**Scope**

- Types: photos, videos, files, voice messages. Stickers and GIFs are not backed up.
- Conversations: all, except Official Accounts (OA), groups above the member limit (100 by default)
  and conversations you turn off yourself. You can also turn a large group on (section 4.4).
- Only media received **after** Chat File Keeper is turned on is protected. Older media is not backfilled.

**Messages** (optional, off by default)

With **"Back up messages"** on, Zalo's own message rows (every type: text, stickers, calls, and the
message part of photos and files) are backed up too, including the history already on the phone. The first
run uploads everything; after that, new and changed messages go out about once an hour, together with a note of
the messages and conversations you deleted. A full re-check runs once a week.

- Same server, passphrase and conversations as media. Also left out: self-destructing messages, Zalo's
  hidden chats, and messages that were never sent.
- Every account and every installed app (Zalo, its clone, another phone) writes its own backup, so they do
  not overwrite each other in the same bucket.
- **"Restore messages from S3"** adds the backed-up messages Zalo does not have, from every log of this account in the
  bucket. Zalo's own copy is never changed. It also runs by itself after Zalo has restored its own backup, once
  "Back up messages" is on (on Wi-Fi only, if you chose that). An interrupted restore continues by itself.
- Messages and conversations you deleted while "Back up messages" was on do not come back. Messages their sender
  recalled come back, with their label, only while "Keep recalled messages" is on. If Zalo itself already shows
  "Message recalled" in the chat, that line stays: it is Zalo's copy.
- Restored photos and files are only the message part; the files come from the media backup or from Zalo.

---

## 2. Prepare the S3 server

You need an S3-compatible service with:

- an HTTPS address reachable from the phone;
- **path-style** addressing (`https://s3.example.com/<bucket>/<object>`);
- a bucket dedicated to Chat File Keeper;
- an access key with **read + write** permission on that bucket only (no owner/admin rights).

Backups and restores only use three single-object S3 calls: `HEAD`, `GET` and a single `PUT` (no multipart).
**Backup vault** (section 4.5) also uses `ListObjectsV2` to show what is in the bucket and `DELETE` for the files you
choose to delete; a key without these permissions still backs up and restores. Requests are signed with AWS Signature
V4 and sent with `UNSIGNED-PAYLOAD` for uploads.

Pick one:

- **[2.1. Cloudflare R2](#21-cloudflare-r2-recommended-free-no-server-to-run)**: the easiest start. A
  hosted bucket with a permanent free tier and free downloads; nothing to deploy.
- **[2.2. Other hosted providers](#22-other-hosted-providers-with-a-free-tier)**: alternatives with a
  free tier, and what to check before using them.
- **[2.3. Self-hosted Garage](#23-self-hosted-garage)**: full control on your own server.

### 2.1. Cloudflare R2 (recommended: free, no server to run)

R2 is compatible with everything Chat File Keeper uses (path-style addressing, SigV4, `UNSIGNED-PAYLOAD`,
`HEAD`/`GET`/`PUT` on single objects; a single `PUT` can be up to about 5 GB, well above Chat File Keeper's
2048 MB maximum). No server to run, and downloads (restores) cost nothing.

1. In the Cloudflare dashboard, create an R2 bucket used **only** for Chat File Keeper (for example `chat-files`).
   Do not share it with other backups: the app key can also delete objects.
2. R2 → **Manage API tokens** → create a token with **Object Read & Write**, limited to **that bucket
   only**. Copy the **Access Key ID** and **Secret Access Key** (the secret is shown once).
3. In the app (section 4.1), enter:

   | Field | Value |
   |---|---|
   | Endpoint | `https://<ACCOUNT_ID>.r2.cloudflarestorage.com` (EU jurisdiction buckets: `https://<ACCOUNT_ID>.eu.r2.cloudflarestorage.com`) |
   | Region | **`auto`** (the default) |
   | Bucket | your bucket name |
   | Access key / Secret key | from the R2 API token |

Notes:

- The endpoint must be the **S3 API** address above. A public `*.r2.dev` URL or a custom domain
  attached to the bucket only serves public reads and does not accept signed uploads.
- Free tier (at the time of writing): 10 GB storage, 1 million Class A (`PUT`) and 10 million Class B
  (`HEAD`/`GET`) operations per month, no egress fees. Each backed-up file costs one `HEAD` and one
  `PUT`; for personal use the storage size is usually the only limit you reach.
- R2 lifecycle rules can expire old objects, but must **never** match `chat-file-keeper/salt` (section 8.3).
- Moving from another server to R2 starts a **new vault**: existing backups are not copied over, and
  the passphrase creates a new salt in the new bucket.
- Quick check with the AWS CLI works the same as in section 2.3 (*Quick check*), with
  `--endpoint-url https://<ACCOUNT_ID>.r2.cloudflarestorage.com --region auto`.

### 2.2. Other hosted providers with a free tier

Free tiers change often; check each provider's pricing page before relying on these figures
(researched November 2026). All of them document an S3 API with path-style addressing and SigV4,
which is what Chat File Keeper needs, but none has been tested with Chat File Keeper yet (Garage has been tested on a
device; R2 has been checked against its documentation). Test with a small file first (section 2.3,
*Quick check*) and watch the Backup vault row in the app after the first upload.

| Provider | Free allowance | Endpoint / region in Chat File Keeper | Notes |
|---|---|---|---|
| [Backblaze B2](https://www.backblaze.com/cloud-storage/pricing) | First 10 GB storage, free downloads up to 3× stored data per month | `https://s3.<region>.backblazeb2.com`, region e.g. `us-west-004` (shown on the bucket page) | Create an *application key* limited to the bucket with read + write. Daily free quota of read calls; each backup uses one `HEAD`. |
| [Oracle Cloud (Always Free)](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm) | 20 GB object storage, 50,000 API requests per month | `https://<namespace>.compat.objectstorage.<region>.oraclecloud.com`, region e.g. `ap-singapore-1` ([S3 compatibility](https://docs.oracle.com/en-us/iaas/Content/Object/Tasks/s3compatibleapi.htm)) | Uses a *Customer Secret Key* as the S3 access key. Each backup costs two requests (`HEAD` + `PUT`), so about 25,000 files a month. If a Free Trial account ends above 20 GB, its objects are deleted. |
| [IDrive e2](https://www.idrive.com/e2/pricing) | First 10 GB storage | Endpoint and region shown per bucket region in the e2 console | Reportedly billed in whole-TB steps once you go over the free 10 GB; check the pricing page. |
| [Filebase](https://filebase.com/docs/account/pricing) | 5 GB storage, 5 GB downloads per month | `https://s3.filebase.com`, region `us-east-1` | The account becomes read-only when a limit is exceeded, so backups stop until you free space or upgrade. |

Not recommended for Chat File Keeper:

- **Supabase Storage**: 1 GB on the free plan and a 50 MB per-file limit, too small for videos.
- **Storj**: only a 30-day trial, then paid with a monthly minimum.
- **Tebi**: reported as closed in 2026.

### 2.3. Self-hosted Garage

The steps below use [Garage](https://garagehq.deuxfleurs.fr/) (lightweight; a single node is enough).
MinIO or another S3 server also works if it meets the requirements above.

#### docker-compose

Create a folder, for example `chat-file-keeper-garage/`, with the two files below.

`.env` (generate random values; do **not** share or commit this file):

```bash
GARAGE_RPC_SECRET=<openssl rand -hex 32>
GARAGE_ADMIN_TOKEN=<openssl rand -base64 32>
```

`docker-compose.yml`:

```yaml
services:
  garage-config:
    image: alpine:3.20
    restart: "no"
    volumes:
      - garage-config:/cfg
    entrypoint: ["/bin/sh", "-c"]
    command:
      - |
        cat > /cfg/garage.toml <<'EOF'
        metadata_dir = "/var/lib/garage/meta"
        data_dir = "/var/lib/garage/data"
        db_engine = "lmdb"
        replication_factor = 1
        rpc_bind_addr = "[::]:3901"
        rpc_public_addr = "127.0.0.1:3901"

        [s3_api]
        s3_region = "garage"
        api_bind_addr = "[::]:3900"

        [admin]
        api_bind_addr = "[::]:3903"
        EOF

  garage:
    image: dxflrs/garage:v2.6.0
    restart: unless-stopped
    command: ["/garage", "-c", "/etc/garage/garage.toml", "server"]
    environment:
      GARAGE_RPC_SECRET: ${GARAGE_RPC_SECRET}
      GARAGE_ADMIN_TOKEN: ${GARAGE_ADMIN_TOKEN}
    depends_on:
      garage-config:
        condition: service_completed_successfully
    volumes:
      - garage-config:/etc/garage:ro
      - garage-meta:/var/lib/garage/meta
      - garage-data:/var/lib/garage/data
    ports:
      - "127.0.0.1:3900:3900"   # S3 API, exposed through an HTTPS reverse proxy
    # Do not expose port 3903 (admin API).

volumes:
  garage-config:
  garage-meta:
  garage-data:
```

Start it:

```bash
docker compose up -d
```

#### Initialise the node, bucket and key

Run once (using the CLI inside the container):

```bash
# Get the node id (hex string at the start of the line)
docker compose exec garage /garage -c /etc/garage/garage.toml status

# Assign capacity to the node and apply the layout (adjust <node_id> and the size)
docker compose exec garage /garage -c /etc/garage/garage.toml layout assign -z dc1 -c 100G <node_id>
docker compose exec garage /garage -c /etc/garage/garage.toml layout apply --version 1

# Bucket and key for the app
docker compose exec garage /garage -c /etc/garage/garage.toml bucket create chat-files
docker compose exec garage /garage -c /etc/garage/garage.toml key create chat-files-app
docker compose exec garage /garage -c /etc/garage/garage.toml bucket allow --read --write chat-files --key chat-files-app
```

`key create` prints the **Key ID** (`GK…`) and the **Secret key**. The secret is shown only once:
copy it straight into a password manager; don't paste it into chats or save it in repository files.

> Do not grant `--owner` to the app key. Note that Garage's "write" permission also allows deleting
> objects, so if the key leaks, rotate it (section 8.1), and keep volume backups (section 8.2).

#### HTTPS

Expose port 3900 through a reverse proxy with a certificate (Caddy, Traefik, Nginx + Let's Encrypt).
For example with Caddy:

```
s3.example.com {
    reverse_proxy 127.0.0.1:3900
}
```

No CORS or virtual-host domain setup is needed; Chat File Keeper only uses path-style addressing.

#### Quick check (optional)

With the AWS CLI on a computer:

```bash
export AWS_ACCESS_KEY_ID=GK...           # the app key
export AWS_SECRET_ACCESS_KEY=...         # type it in; keep it out of shell history if possible
echo test > /tmp/ck.txt
aws --endpoint-url https://s3.example.com --region garage s3 cp /tmp/ck.txt s3://chat-files/ck-test.txt
aws --endpoint-url https://s3.example.com --region garage s3 rm s3://chat-files/ck-test.txt
```

---

## 3. Patch Zalo

You need: the **Zalo 26.12.01** `.apkm` (APKMirror), Java 17+, `morphe-cli.jar` and the `.mpp` patch
bundle.

```bash
java -jar morphe-cli.jar patch \
  --patches patches-<version>.mpp \
  --enable "Chat File Keeper" \
  --out zalo-chat-file-keeper.apk \
  zalo.apkm
```

- The **Chat File Keeper patch is off by default**; `--enable "Chat File Keeper"` is required.
- To install alongside the original Zalo, add `--enable "Clone package"` (the new app's package is
  `com.zing.zalo.clone`).
- Morphe Manager on the phone works too instead of the CLI: pick Zalo 26.12.01 and enable Chat File Keeper.

Install the patched APK:

```bash
adb install -r zalo-chat-file-keeper.apk
```

`-r` keeps your data if a patched build signed with the same key is already installed. If the
signature differs, uninstall the old build first (chat data not synced on that phone is lost).

---

## 4. Set up in the app

Open Zalo → **Settings → Nezumi's Settings → Chat File Keeper**.

### 4.1. Server

Tap **Server** and fill in:

| Field | Value |
|---|---|
| Endpoint | for example `https://s3.example.com` (must start with `https://`; empty until you set it) |
| Region | `auto` for Cloudflare R2 (the default), `garage` for Garage, or the region of your S3 service |
| Bucket | `chat-files` |
| Access key | The `GK…` Key ID |
| Secret key | That key's secret. When editing later, leaving it empty keeps the old secret |

The keys are stored only in the app's private storage on this phone.

### 4.2. Vault passphrase

Tap **Vault passphrase** and enter it twice (at least 10 characters).

- First time: Chat File Keeper creates a new vault (it writes a `chat-file-keeper/salt` object to the
  bucket) and shows "New vault created".
- From then on every file is encrypted with a key derived from this passphrase. The passphrase itself
  is **not** stored; only the derived key is kept on the phone.
- **Losing the passphrase means losing every backup.** Nobody, not even the server owner, can recover
  it. Keep it somewhere safe.

The server must be set up before the passphrase can be set.

### 4.3. Turn on backups

Turn on **"Back up chat media"**. To back up messages as well, turn on **"Back up messages"** below it.

### 4.4. Options

| Option | Default | Meaning |
|---|---|---|
| Wi-Fi only | on | Upload only on Wi‑Fi. Files that have waited more than **3 days** (2 days for files ≥ 100 MB) may use mobile data so they get out before Zalo deletes them. Also applies to automatic restores of autoplaying videos (see section 6). |
| Back up messages | off | Also backs up the messages themselves, about once an hour (section 1). With Wi-Fi only on, they use mobile data after waiting 3 days. |
| Restore messages from S3 | – | Adds the backed-up messages Zalo does not have (section 1). Safe to run again. |
| Max file size | 100 MB | Larger files are skipped. |
| Group size limit | 100 | Larger groups are skipped. Groups whose size is unknown are still backed up. |
| Per-conversation settings | none | Conversations with their own setting, shown as "Not backed up" or "Always backed up", each with a **Remove** button. Settings are made in the conversation itself (below). OA chats are always skipped. |

**Per conversation.** Open a conversation, tap the options button, and use the switch
**"Back up media with Chat File Keeper"** (vi: *"Sao lưu file bằng Chat File Keeper"*). It is shown in
one-to-one chats and groups (not in OA chats, My Documents or disbanded groups), also while backups are
off. The switch shows whether this conversation is backed up:

- Turning it off stops backups for that conversation. Media still waiting in the queue is dropped right
  away; files already uploaded stay in the vault.
- Turning it on for a group above the member limit backs that group up anyway.
- Setting it back to what the conversation would do without a setting removes its own setting.

The line under the switch says why: backups are off, the group is above the limit, or the conversation
was turned off on its own. Conversations with their own setting are listed under
**Per-conversation settings**, by name (refreshed from Zalo when the list opens).
Conversations excluded with the old "Excluded conversations" ID field are moved to this list on update.

### 4.5. Backup vault

The **Backup vault** row shows in a few words whether the backup is healthy, and how much is on the server. Tap it for
the dashboard, which never shows keys or passphrases:

- **Overview**: whether something is wrong and what to do about it, server and bucket, network (red when it holds uploads back), files this phone uploaded and messages
  backed up, each with its last time. **Gone before backup** counts files queued in the last 30 days that Zalo expired
  before they could be uploaded (green 0 when there are none), and **Missed scan** the files the last scan added ("—"
  before the first scan). **Back up now** does a whole run at once: it backs up messages (when **Back up
  messages** is on), looks for missed files since Chat File Keeper was turned on (30 days at most), retries every
  waiting file and asks Zalo again for downloads that stopped. The button counts the files left, for up to an hour, and
  a message says how it ended while the page is open. With "Wi-Fi only" on and no Wi-Fi it asks whether this run may
  use mobile data; files that arrive later still wait for Wi-Fi.
- **Storage on S3**: the real size of everything in the bucket, by type. Message backups have their own colour.
- **Waiting for backup**: what the waiting files wait for (Zalo's download, Wi-Fi or a connection, the next try after
  an error).
- **Uploaded per month**, **Largest conversations**, **Largest files**. Months go by upload date.

The state updates while the page is open. The bucket is listed when you open it; **Refresh** lists it again and also
searches your Zalo messages again for files of unknown origin.

**Files on S3.** Tap a type, a conversation or **See all**. Documents have the name they were sent with; photos, videos
and voice messages have none, so they are named after the date. Filter by type and conversation, sort by size or age, and
tap a file to open it: it is downloaded, decrypted and removed from the phone again when you close it. Pinch or double-tap
a photo to zoom, and swipe sideways for the next photo in the list. **Save to phone** puts a copy in Downloads; photos in
Zalo's JPEG XL format are saved as JPG.

Groups you left or deleted keep the last name Zalo has for them; without one, their number is shown.

**Deleting.** Tick files and tap **Delete**. This deletes the backup from the server for good. Messages and files on the
phone stay, and this phone does not upload the deleted files again. If Zalo no longer has the file either, it cannot be
opened any more. Other phones that use the same vault lose the backup too, and one that still has the file in its queue
may upload it again.

**Unknown origin.** The server only has hashed names. Files are matched with the messages on this phone; the rest belong
to deleted messages, hidden chats, another account or another phone. Before one of them is deleted, its first megabyte
is downloaded and decrypted, and it is kept if it is, or might be, part of a message backup.

---

## 5. Phone settings for background work

Some manufacturers (vivo, Oppo, Xiaomi, Huawei, …) restrict background apps aggressively. For Chat File Keeper
to back up in time when you rarely open Zalo:

1. **Allow auto-start / background activity** for Zalo (or Zalo Clone). The menu name depends on the
   manufacturer; on vivo, for example: *Settings → Battery → Background power consumption management →
   Zalo → Allow*, and *Apps → Autostart*.
2. Set the app's battery mode to **Unrestricted / Don't optimise**.
3. **Don't use "Force stop"**: Android then cancels the scheduled background runs until you open the
   app again. Swiping the app away from recents is fine.
4. Allow the app's notifications if you want the alerts in section 6.

Note: Chat File Keeper only learns about a new message once Zalo actually receives it. If the system blocks
push notifications while the app is closed, the message arrives when you next open Zalo and Chat File Keeper
backs it up right after. Since Zalo keeps media for about 7–14 days, opening Zalo at least every few
days is enough to stay safe.

---

## 6. Everyday use

- Nothing to do: use Zalo as usual.
- When you open media that Zalo has deleted from its servers, Chat File Keeper fetches it from the vault. For
  videos you may see a short "Restoring video from Chat File Keeper…" toast before playback starts.
- A video that **autoplays** in the chat while you are on mobile data (with "Wi-Fi only" on) is not
  restored automatically, to save data; tap the video to restore it.
- Restored files stay on the phone and are trimmed once they exceed about 200 MB in total (least
  recently used first; opening one again downloads it from the vault again).

Chat File Keeper sends only two kinds of notification:

- some media will be deleted by Zalo within the **next 24 hours** and is still not backed up (the
  number of days comes from Zalo's real server settings, counted in calendar days in Vietnam time,
  like Zalo does);
- the server has failed (wrong keys or no connection) continuously for **more than 6 hours**.

---

## 7. Moving to a new phone

1. Patch and install Zalo as in section 3, and sign in to your Zalo account.
2. In Chat File Keeper, enter the **same server** and the **same vault passphrase**. The app shows "Existing
   vault unlocked". A wrong passphrase gives a "wrong passphrase" error; it never creates a new vault
   over the old one.
3. Turn on backups. For messages, let Zalo restore its own backup first, then turn on **"Back up messages"** and tap
   **"Restore messages from S3"** to add what is still missing.

On the new phone, Chat File Keeper checks the vault when you open media that has expired on Zalo's servers; if
it is in the vault it is restored as usual. A "not in the vault" answer is remembered for 24 hours.

---

## 8. Running the server

### 8.1. Rotating the key (when it has leaked)

On Cloudflare R2: create a new API token for the bucket, enter it in the app (step 2 below), then
delete the old token in the dashboard. For Garage:

1. Create a new key and grant it access:
   ```bash
   docker compose exec garage /garage -c /etc/garage/garage.toml key create chat-files-app-2
   docker compose exec garage /garage -c /etc/garage/garage.toml bucket allow --read --write chat-files --key chat-files-app-2
   ```
2. On the phone: Chat File Keeper → **Server**, replace the Access key and Secret key. Check that the Backup vault
   shows a new upload and no error.
3. Delete the old key (cannot be undone):
   ```bash
   docker compose exec garage /garage -c /etc/garage/garage.toml key delete --yes <old GK… id>
   ```

The vault passphrase and the backed-up data do not change when the key is rotated.

### 8.2. Backing up the server

(Garage and other self-hosted servers. On R2, Cloudflare keeps the data; there is no volume to back up.)

Back up **both** volumes regularly: `garage-meta` (metadata, LMDB) and `garage-data` (the data). Stop
the `garage` container while copying so LMDB is consistent, for example:

```bash
docker compose stop garage
docker run --rm -v chat-file-keeper-garage_garage-meta:/v:ro -v "$PWD":/out alpine \
  tar -C /v -cf /out/garage-meta-$(date +%F).tar .
docker run --rm -v chat-file-keeper-garage_garage-data:/v:ro -v "$PWD":/out alpine \
  tar -C /v -cf /out/garage-data-$(date +%F).tar .
docker compose start garage
```

(Volume names are prefixed with the folder / compose project name; see `docker volume ls`.) Store the
`.tar` files somewhere other than the server. On Dokploy you can use **Volume Backups** with the option
to stop the container during the backup.

The vault data is encrypted, so the backups are unreadable without the vault passphrase as well.

### 8.3. Storage and retention

Chat File Keeper never deletes anything on the server by itself: files are kept until you delete them in **Backup
vault** (section 4.5). To clean up automatically, use your S3 service's lifecycle rules (for example, delete objects
older than N days). They cannot tell media from message backups, so do not use them with "Back up messages" on. **Never delete the
`chat-file-keeper/salt` object**; without it the vault can no longer be opened. Vaults created by
earlier builds also keep their original salt object under an older name ending in `/salt`; keep any
object whose name ends in `/salt`. Lifecycle rules should only match the hex-named media objects.

---

## 9. Troubleshooting

| Symptom | Usual cause | Fix |
|---|---|---|
| Status shows "access denied (403)" | Wrong access key/secret, the key was deleted, or it lacks permission on the bucket | Re-enter the keys; check `bucket allow --read --write`. |
| "access denied (403)" right after setting up R2 | Region is not `auto`, the endpoint is an `r2.dev` / custom-domain URL, or the token is not scoped to this bucket | Use the `<ACCOUNT_ID>.r2.cloudflarestorage.com` endpoint and region `auto` (section 2.1). |
| "server not found" / "cannot connect" / "TLS error" | Wrong endpoint, DNS, HTTPS certificate, or the server is down | Open the endpoint in the phone's browser; check the reverse proxy. |
| "wrong passphrase" when setting the passphrase | The bucket already holds a vault with a different passphrase | Enter the old passphrase, or use another bucket for a new vault. |
| "Pending" count does not go down | No Wi‑Fi (with Wi‑Fi only on), the app is blocked in the background, or it was force-stopped | Open **Backup vault**, tap **Back up now** at the top and see what the files still wait for; review section 5. |
| Backup vault shows "Could not list the server: access denied (403)" | The key may not list the bucket | Give the key permission to list the bucket (R2: *Object Read & Write*; Garage: `bucket allow --read --write`). Backups work without it. |
| Media older than the moment Chat File Keeper was turned on won't open | No backfill | Works as designed. |
| Media in a large group is not backed up | Groups above "Group size limit" are skipped by default | Turn on **"Back up media with Chat File Keeper"** in that group's options, or raise "Group size limit". |
| Media in an OA chat is not backed up | OA chats are always skipped | Works as designed; OA chats have no switch. |
| A conversation is not backed up although backups are on | It was turned off on its own | Check **Per-conversation settings** or the switch in the conversation's options. |
| Autoplaying video doesn't play on mobile data | Wi‑Fi only is on | Tap the video to restore it. |

---

## 10. Known limitations

- Zalo 26.12.01 only; other Zalo versions need an updated patch.
- Media received before Chat File Keeper was turned on is not backed up.
- Keep Zalo's own backup on as well: let it restore first on a new phone, then restore messages from S3.
- One user / one vault per configuration; sharing a vault between accounts is not supported.
- Videos are downloaded in full before playback (no streaming from the vault yet).
- The S3 keys and the vault key are kept in the app's private storage (no Android Keystore yet). A
  rooted phone or a full app backup can read them.
- If the vault passphrase is lost, the backups cannot be decrypted.

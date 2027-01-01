# Aethric Battle Log receiver

Phones running the Quick Hacks mod send their new Battle Log fights here (**Filters > Battle Log > Send To Server**), so the log no longer has to be copied out in parts. Meant for the home network only.

- **Data:** `~/.local/share/aethric-logs/<hero>-<uuid8>/rows.jsonl` (one fight per line, the same rows as Download JSON) and `meta.json`. `tools/aethric-fight-model/train.py` reads `rows.jsonl` as it is: one file per hero.
- **One hero, several devices** (the phone, then the test bed): rows go to the hero's folder whichever device sends them. A row is stored once, matched by its start time `ts` together with its Battle Log `id`: the id alone repeats (every device numbers its fights from 1), and the time alone does too (rewards claimed together share one time).
- **Phone side:** every 5 minutes the mod sends the fights logged since the last confirmed send, in batches of 500 (the whole log the first time, about 90 s for 20,000 fights). A fight counts as sent only once the receiver answers `ok`; away from home it retries every 10 minutes. Only fight rows go out, with the character's name and uuid; never the login or e-mail.

## Run

```bash
install -m 755 tools/aethric-log-server/server.py ~/.local/opt/aethric-log/server.py
systemctl --user enable --now aethric-log.service   # unit below
python3 ~/.local/opt/aethric-log/server.py pair 60   # let new phones register for 60 minutes
python3 ~/.local/opt/aethric-log/server.py status    # phones, heroes, row counts
python3 -m unittest tools/aethric-log-server/test_server.py
```

`~/.config/systemd/user/aethric-log.service`:

```ini
[Service]
Slice=hermes.slice
ExecStart=/usr/bin/python3 %h/.local/opt/aethric-log/server.py serve --host 0.0.0.0 --port 8791
Restart=on-failure
MemoryMax=150M
```

About 12 MB idle, 45 MB holding the ids of 20,000 rows.

## HTTPS through Nginx Proxy Manager

The game app blocks plain-http requests (`usesCleartextTraffic="false"`) and loads its page from `file:///android_asset/`, so the phone must reach the receiver over HTTPS with a valid certificate. On the existing proxy host (here `hermes.luckshadow.pl`, wildcard Let's Encrypt certificate, home DNS only) add a **Custom Location**:

| Field | Value |
|---|---|
| Location | `/aethric-log` |
| Scheme | `http` |
| Forward Hostname / IP | the receiver's LAN address (`192.168.1.172`) |
| Forward Port | `8791` |

The receiver accepts paths with or without the `/aethric-log` prefix. On the phone, Send To Server is then `https://hermes.luckshadow.pl/aethric-log/`.

## Security

- Each phone makes a random 32-character key and sends it with every upload; the receiver stores only its SHA-256 (`devices.json`).
- A new key is accepted only while pairing is open (`pair`), and at most 3 phones. Paired phones keep working after pairing closes.
- HTTP can only append rows: no reads of stored data, no deletes. Requests are capped at 8 MB and 2,000 rows; the folder at 2 GB.
- Bodies are plain-text JSON (no CORS preflight from the `file://` page); answers carry `Access-Control-Allow-Origin: *`.

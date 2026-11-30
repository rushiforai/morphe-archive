# Measurements

Dated results behind the design choices. Phone: vivo V2417A (OriginOS, Android 16), YouTube 21.16.256 with official Morphe Patches 1.45.0, Spoof video streams = visionOS, home Wi-Fi, unless noted. Raw data in `.local/results/`. The network changes minute to minute: one run is one sample.

## Buffer without preload (2026-10-03)

DEFAULT buffer, 4K, 3x: the app is byte-limited, not time-limited. Its limit is about 20.8 MiB, and the buffer cycles 10–25 s of media (3–8 s real time at 3x).

## Preload (2026-10-03)

- 90 s / 250 MiB: the buffer reaches 90 s within about 6 s of playback and stays at 68–102 s; allocator up to about 190 MiB, Java heap up to about 300 of 512 MiB.
- 4K 3x with 300 MiB (about 150 s of media): allocator 312 MiB, Java heap peak 417 of 512 MiB in the first minute and 464 MiB later (318 MiB allocator), no crash. 250 MiB holds about 120 s of 4K.
- With 300 s / 250 MiB, whichever limit comes first (4K hits memory first): first byte 145 ms, first 1 MiB chunk 0.65 s after open, playback 5 s after app launch. Stalls in the first 30 s still happen when total throughput drops (12–14 Mbps over 8 connections for about 28 s) before the buffer has built up; 4K at 3x consumes about 50 Mbps.

## Buffer ceilings on the emulator (2026-10-03)

Paused, so only the LoadControl decision limits the buffer (`.local/results/bufexp-1003`):

- 1080p: Default 117 s (the app's time target starts near 20 s and grows about 10 s every 30–40 s for 5 min, then the 20.8 MiB limit); official Maximum 657 s (starts at 174 s, grows about 10 s every 4 s, stops at 128 MiB); preload 300 s / 250 MiB 309 s.
- 4K: Default 10 s, Maximum 63 s (128 MiB).

## Startup

- With equal-priority chunks a slow first segment (13 Mbps) delayed playback to 11 s vs 4.5 s native (one cold start each). After `Session` lowered Cronet priority with distance from the read position, the next cold start played at 4.2 s (first segment 40 Mbps, so not a clean comparison).
- Phone cold start (Maximum, 1080p, 3x, `debug.tr.log` Startup lines): about 3 s from `am start` to PLAYING, of which about 1.3 s is app start before the first media request; MediaSession PLAYING matched the first moving frame within 0.5 s.

## Network

DNS was ruled out for the slow window seen on 2026-10-03: the same node and answers from every resolver; the China ROM itself appends 114.114.114.114 to DHCP DNS.

## WireGuard (2026-10-09)

`WireGuard`, `Blake2s` and `X25519` were verified on the PC against RFC 7693/7748 vectors and a live WARP handshake (wgcf-registered device, ICMP to 1.1.1.1, 12 ms).

## WARP start: connections opened before the VPN (2026-11-11)

Phone, cold starts (`am force-stop`, launch, screenshot after 10 s), modes interleaved. Grey home feed (skeleton placeholders) after 10 s:

| Round | Mode | Grey feed |
|---|---|---|
| 1, no router limit | WARP off | 0/5 |
| 1, no router limit | WARP on | 2/5 |
| 2, router limit ~3.2 MB/s | WARP on, stray packets forwarded (old behaviour) | 1/8 |
| 2, router limit ~3.2 MB/s | WARP on, stray packets answered | 0/8 |

Every WARP start had 2-6 flows still using the Wi-Fi source address after the VPN came up (TCP to 443 with data, FIN, ICMP); forwarded, they retransmitted for 2-7 s without an answer, and in the grey launch a TCP flow with data retransmitted until +6.8 s. Answered, each such flow sent one packet and stopped. The microG update check (`GmsCoreSupportPatch`, plain HTTPS at app start) timed out in all 5 WARP-on launches of round 1 and in none with WARP off. 0/8 against a 3/13 failure rate is not proof on its own (about 12 % by chance); the case rests on the mechanism: the answered packets could never have reached the server.


## WARP handshake refusals (2026-11-29)

Phone on mobile data (Taiwan Mobile LTE), cold starts with `warp=true`. Before the fix the first session came 10.4 s and 7.5 s after the VPN came up: each refused handshake (`PortUnreachableException` on the connected socket, matched one to one by the ICMP `InDestUnreachs` counter in `/proc/net/snmp`) waited for the next retry, 5 s (1 s in a trial build). Junk UDP from `adb shell nc` to 162.159.192.10:2408 drew ICMP port unreachable for 6/10 and 8/10 new source ports; from the PC on home Wi-Fi a freshly registered free device was refused, refused, then answered (1276 ms). Other addresses are no way out: 162.159.193.10 sent no ICMP for junk but never answered a free device's handshake (0/3), 188.114.97.10 answered 1/3. Retrying on a new socket at most every 250 ms: 3 refusals, connected at handshake 4, 0.8 s after start, the floor being the wait (the first refusal came back after 70 ms). Retrying the moment the refusal arrives: 1 refusal, connected at handshake 2, 0.47 s after start, of which 0.40 s was the answered handshake itself. Once connected, ranges came at 10–23 Mbps and no UDP receive-buffer drops (`RcvbufErrors`) were counted.

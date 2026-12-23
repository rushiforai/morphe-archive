# x2rf

Inspect the learning messages a SofaBaton X2 sends over the LAN, or test a
manually specified A-OK AC123 waveform. The two workflows are independent.
There are no pairing, save, or configuration sync commands. Only `test`
without `--dry-run` and the separate, explicitly armed Airspy bench ask the
hub to transmit RF.

`monitor` actively arms the X2's 433 MHz learner. It **cannot** show raw
radio samples, RSSI, or pulses that the firmware never forwards. A timeout
with no signal pages says nothing about whether the receiver heard a press.

## Installation

From the repository root, use `nix develop` for Python and uv, or supply
Python 3.11+ and uv yourself. No APK, reference clones, Broadlink device,
Home Assistant or cloud account is needed.

```sh
cd tools/x2rf
uv sync --locked
source .venv/bin/activate
x2rf --help
pytest -q
```

Alternatively, `python -m pip install ./tools/x2rf` from the repository
root installs the command into an active virtual environment without uv.
Run the examples below from `tools/x2rf`.

For live commands, close the SofaBaton app and pause integrations that
control the hub. Set the X2's LAN IPv4 address, or pass `--hub IP` after
the subcommand to override it. The X2 must be able to connect back to this
computer (UDP 8102 to the hub, TCP 8200–8263 back to the client).

```sh
export X2RF_HUB=192.168.1.50  # replace with your hub's address
```

## Inspect a press

```sh
x2rf monitor --band 433 --verbose
# Stop the monitor with Ctrl-C before starting another live operation.
x2rf learn --band 433 --keep-partial
x2rf decode --protocol aok capture.json
```

- Monitor repeats learning windows until Ctrl-C. `--timeout 30` sets an
  overall listening deadline. `--output capture-monitor.json` retains
  separate attempts for offline decode. Without `--output` nothing is saved.
- Learn waits up to 60 seconds by default (`--timeout SECONDS`). Without
  `--keep-partial`, only a structurally complete timing record is written.
  With it, even an empty timeout or interrupted attempt is useful evidence.
  Use `--output capture-stop.json` to change the filename. Existing regular
  files require `--force`; a failed attempt without retained evidence
  leaves the previous file untouched.
- Progress goes to stderr. `ack` (`0x03`) is control traffic, not a signal.
  `page` (`0x06`) contains learning data. `--verbose` includes those bytes.
  Expiry (`0x05`) and failure (`0x68`) are handled by the upstream engine
  but were not observed in its published RF bench run. Unrelated traffic
  can interrupt a window. Malformed or truncated frames are diagnostic only.
- `decode` runs offline, never edits a profile and never transmits.
  `VERIFIED` means a complete timing record with valid transport frames,
  A-OK header and 64-bit checksum, **not** proof of pairing. After sync and
  header, 32 bits suffice to display a candidate ID, 48 for the raw mask
  and 56 for the button. These are `UNVERIFIED` until the whole frame checks
  out. No gaps are filled or pages combined across presses. No pages means
  the ID cannot be recovered through this interface.

Treat capture files, verbose logs, dry-run hex and filled profiles as
private: they can identify and reproduce a remote. Use the ignored local
`aok.yaml` and `capture*.json` filenames here, not tracked examples.
Captures are written via a private temporary file and published on close.
`x2rf.capture` v1 JSON contains `started_utc`, band, and ordered `attempts`
with terminal state, elapsed milliseconds, overflow flag, event counts,
events (milliseconds relative to that attempt) and record diagnostics.
Only learning frames include raw hex. Decode recomputes transport integrity
and record fields from those bytes, not the stored summary. Limit: 4096
events per attempt, 64 MiB per decode input. Use short monitoring sessions.

## Test a specification without learning

Copy [examples/aok.yaml](examples/aok.yaml) to `aok.yaml`. Set
`frame.remote_id` (24-bit integer) and `frame.channels` (nonzero 16-bit
**mask**, not an ordinal channel). They must match settings recognized by
your motor; the protocol itself does not supply them. For an **offline-only**
reference vector, use `remote_id: 0x465016` and `channels: 0x0100`.
These are example values, not your remote's ID.

```sh
x2rf test aok.yaml stop --dry-run
x2rf test aok.yaml up --dry-run
x2rf test aok.yaml down --dry-run
```

With the example identity, Stop yields `a3 46 50 16 01 00 23 d0`.
Up and Down end in `0b b8` and `43 f0`. The default timings yield 131
durations, a 67,840 µs nominal period, and a 267-byte payload beginning
`01 09 83 88 13`. Preview requires no hub address.

The profile uses AC123's `0xA3` header, ID, mask, command, and 8-bit sum
of the six bytes between header and checksum, MSB first. Edit `timings_us`
to try another specification: `sync`, `zero`, `one` are ON/OFF pairs,
`trailer` is a single final ON, and `gap` is the OFF interval. Each duration
is 1–65535 µs. `frequency: 433.92`, `modulation: OOK` describe the intended
signal; the API only selects the 433 band. `release: 0x24` is optional
metadata, never appended. Offline decode uses the default timing bands
with ±25% tolerance; it does not load the transmission YAML.

The proposed X2 encoding is a big-endian byte length excluding itself,
one duration count, then the gap and durations as little-endian 16-bit
microseconds. See the upstream [bench parser](https://github.com/m3tac0de/home-assistant-sofabaton-x1s/blob/2bc990c6/scripts/hub-bench/rf_bench_codec.py)
and [433 MHz observations](https://github.com/m3tac0de/home-assistant-sofabaton-x1s/blob/2bc990c6/docs/protocol/live-hub-testing.md#L2799).
Upstream verified a shorter 32-bit signal. The X2's ability to play the
longer AC123 waveform, repeat count and release requirements are unconfirmed.

## Supervised hardware check

1. With other controllers closed, compare idle monitoring, a known working
   433 remote if available, and AC123 Stop. Try a separate `learn` for
   Stop and decode its file. Skip this step if using known settings.
2. Fill the YAML with **your** settings, preview all three commands and
   verify the ID, mask and timings. Keep the original remote ready and
   the blind's entire travel clear.
3. Run one command at a time, starting with `x2rf test aok.yaml stop`.
   A stationary blind cannot confirm Stop. If appropriate, try
   `x2rf test aok.yaml up` or `x2rf test aok.yaml down` for supervised
   motion. Be ready to stop with the original remote immediately; a fresh
   CLI connection takes time. Check Stop during controlled movement.
4. Record motor response separately from the ACK. Each live test makes one
   play request, not necessarily one on-air frame. A missing ACK leaves the
   result uncertain; there is no automatic retry. If available, independently
   measure the emitted waveform and repeat timing. Automated tests use
   simulated traffic only.

Exit codes: `0` success (including a normal monitor deadline), `2` invalid
arguments/input or file error, `3` hub/control failure, `4` no complete
capture or verified decode, `130` Ctrl-C. A retained partial file can be
useful even when `learn` returns `4`.

## Airspy bench (optional)

From `tools/x2rf`, run `uv sync --locked --extra bench`, activate `.venv`,
and install `airspy_rx` for live use. On NixOS, enter `nix-shell -p airspy uv
python313 stdenv.cc.cc.lib` and set the NumPy wheel's runtime library path:

```sh
export LD_LIBRARY_PATH="$(dirname "$(gcc -print-file-name=libstdc++.so.6)")${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"
```

First compare a filled profile with three **original remote** recordings,
in STOP, UP, DOWN order. This is offline. Use signed 16-bit interleaved I/Q,
3 MSPS at 433.92 MHz, 2–60 s per file, with quiet time before the first tap.
It checks the first matching seven-pair lead-in, six complete frames, and
six `0x24` follow-ups for movement only, including spacing and checksum.

```sh
python -m x2rf.bench aok.yaml ../../out/remote-check --references stop.cs16 up.cs16 down.cs16
```

**Disconnect power from the screen**, close the app, keep the receiver
beside the X2, and leave other 433 MHz devices idle. The command run tests
STOP, UP, DOWN and `0x24` **individually**, each once between 32-bit controls.
It does not recreate a complete tap, hold, enter pairing, or save commands.
Supply `--lengths` to substitute synthetic patterns (unique sizes 24–65 bits).
Long patterns have produced extended repeats and a lost hub connection on
firmware 9. Run commands first. Use a fresh private directory for each run.

```sh
python -m x2rf.bench aok.yaml ../../out/commands --hub "$X2RF_HUB" --screen-off
python -m x2rf.bench aok.yaml ../../out/lengths --lengths 48 56 57 63 64 --hub "$X2RF_HUB" --screen-off
# Reanalyze the saved IQ and request log without contacting the hub:
python -m x2rf.bench aok.yaml ../../out/commands
python -m x2rf.bench aok.yaml ../../out/lengths --lengths 48 56 57 63 64
```

Budget 12 MB/s (about 420 MB per command run). Requests are spaced 5 s
apart. The bench stops on a missing opening RF control, stalled recording,
ongoing strong RF, or missing ACK, without retrying. Keep `airspy.cs16`,
`requests.jsonl` and `results.json` private. An interrupted run can be
analyzed offline if it recorded requests; missing controls are inconclusive.
`matches` counts complete frames with the expected bits and pulse widths
within 25%. `gap_ok` checks the median inter-frame gap within 25%. The
reported dB rise compares binned I/Q power to idle, not calibrated RSSI.
Exit `0` requires verified references or both controls and acknowledged,
repeated matching frames with a valid gap in every slot. `4` means missing
or inconclusive evidence, `3` a setup or recording failure. Neither
an ACK nor a matching RF frame proves motor response.

"""Opt-in Airspy bench. Never use the live sweep with the motor powered."""

import argparse
import json
import os
import shutil
import subprocess
import sys
import time
from collections import Counter
from dataclasses import dataclass
from ipaddress import IPv4Address
from pathlib import Path

import numpy as np

from . import aok, hub, spec
from .timings import Signal, strict_unpack

RATE = 3_000_000
SLOT = 5
CONTROL = "control-32"
END = "final-32"


@dataclass(frozen=True)
class Case:
    name: str
    bits: str
    signal: Signal
    ac123: bool = False


def synthetic(n: int, name: str | None = None) -> Case:
    # Fixed prefix across lengths. No A-OK start pulse or device identity.
    bits = f"{0xA5963C69:032b}" * 3
    bits = bits[:n]
    widths = tuple(t for b in bits for t in ((1044, 348) if b == "1" else (348, 1044)))
    return Case(name or f"pwm-{n}", bits, Signal(7656, widths + (348,)))


def cases(profile: Path, lengths: tuple[int, ...] = ()) -> list[Case]:
    if len(set(lengths)) != len(lengths):
        raise ValueError("duplicate synthetic lengths are not allowed")
    doc = spec.load(profile)
    doc["commands"].setdefault("release", aok.COMMANDS["release"])
    tests = [synthetic(32, CONTROL)]
    tests.extend(synthetic(n) for n in lengths)
    for name in () if lengths else ("stop", "up", "down", "release"):
        frame, signal = spec.render(doc, name)
        tests.append(Case(name, f"{int.from_bytes(frame, 'big'):064b}", signal, True))
    tests.append(synthetic(32, END))
    for test in tests:
        if strict_unpack(test.signal.pack()) != test.signal:
            raise ValueError(f"{test.name}: invalid timing encoding")
        if sum(test.signal.durations) + test.signal.gap > 105_000:
            raise ValueError("profile too long for the bench's isolated recording slots")
    return tests


def envelope(raw: np.ndarray) -> np.ndarray:
    """Mean I/Q power per 10 us, processing one slot at a time."""
    return np.square(raw[: raw.size // 60 * 60].reshape(-1, 60), dtype=np.float32).mean(axis=1)


def measure(power: np.ndarray, case: Case, noise: float) -> dict:
    peak = float(np.percentile(power, 99.8))
    result = {
        "rise_db": round(10 * np.log10(max(peak, 1) / max(noise, 1)), 1).item(),
        "matches": 0,
        "observed_lengths": [],
        "status": "no strong burst",
    }
    if peak < max(1, noise) * 10:
        return result
    result["status"] = "unmatched burst"
    on = power > noise + 0.15 * (peak - noise)
    edges = np.flatnonzero(on[1:] != on[:-1]) + 1
    if on[0]:
        edges = edges[1:]
    edges = edges[: len(edges) // 2 * 2]
    if not len(edges):
        return result
    # Split at long OFF intervals, not long marks (AC123's sync is a 5 ms mark).
    # The hub can prepend/append an isolated mark; it isn't a data bit.
    splits = 2 * (np.flatnonzero(edges[2::2] - edges[1:-1:2] > 250) + 1)
    starts, widths, observed, preambles = [], [], [], []
    expected = np.asarray(case.signal.durations)
    for group in np.split(edges, splits):
        d = np.diff(group) * 10
        if len(d) < 3:
            continue
        result["observed_lengths"].append(len(d))
        offset = 0
        if case.ac123:
            frames = list(aok.decode(d))
            observed.extend(f.data.hex() for f in frames if f.header_ok and f.checksum_ok)
            # A short press starts with seven zero pairs before the first sync.
            if len(d) == len(expected) + 14 and np.all(abs(d[:14] - np.tile([285, 600], 7)) <= 70):
                offset = 14
                group = group[14:]
                d = d[14:]
            if not any(f.offset == offset and f.checksum_ok and f.header_ok for f in frames):
                continue
        if len(d) != len(expected):
            continue
        data = d[2:-1] if case.ac123 else d[:-1]
        bits = "".join("1" if a > b else "0" for a, b in data.reshape(-1, 2))
        if bits != case.bits or np.any(abs(d - expected) > expected * 0.25):
            continue
        starts.append(int(group[0]) * 10)
        if offset:
            preambles.append(starts[-1])
        widths.append(d)
    result["decoded_ac123"] = dict(Counter(observed))
    if starts:
        result.update(
            matches=len(starts),
            status="matched",
            starts_us=starts,
            preambles_us=preambles,
            median_widths_us=np.median(widths, axis=0).tolist(),
        )
        if len(starts) > 1:
            result["period_us"] = float(np.median(np.diff(starts)))
            result["gap_us"] = float(np.median(np.diff(starts) - np.sum(widths[:-1], axis=1)))
            result["gap_ok"] = abs(result["gap_us"] - case.signal.gap) <= case.signal.gap * 0.25
    return result


def reference(power: np.ndarray, command: Case, release: Case) -> dict:
    """Check the first short tap in a remote recording, not every subsequent press."""
    noise = float(np.median(power))
    found = measure(power, command, noise)
    if not found.get("preambles_us"):
        return {"verified": False, "reason": "no matching initial frame with preamble"}
    start = found["preambles_us"][0]
    period = sum(command.signal.durations) + command.signal.gap
    # End before any subsequent press. Keep a little idle before the preamble.
    begin = max(0, start // 10 - 1000)
    end = min(
        (start + 13 * period) // 10,
        next((t // 10 - 1000 for t in found["preambles_us"] if t > start), len(power)),
    )
    tap = power[begin:end]
    main = measure(tap, command, noise)
    follow = measure(tap, release, noise)
    expected = main.get("starts_us", []) + follow.get("starts_us", [])
    required = 6 if command.name == "stop" else 12
    valid = (
        main["matches"] == 6
        and len(expected) == required
        and sum(main.get("decoded_ac123", {}).values()) == required
        and np.all(abs(np.diff(expected) - period) <= period * 0.05)
        and main.get("gap_ok")
        and (required == 6 or follow.get("gap_ok"))
    )
    return {"verified": bool(valid), "command": main, "release": follow}


def references(folder: Path, tests: list[Case], paths: list[Path]) -> bool:
    folder.mkdir(mode=0o700, parents=True, exist_ok=False)
    results = {}
    for command, path in zip(tests[1:4], paths, strict=True):
        raw = np.memmap(path, dtype="<i2", mode="r")
        if not RATE * 4 <= len(raw) <= RATE * 120:
            raise ValueError("expected 2–60 seconds of 3 MSPS CS16 I/Q per button")
        power = np.concatenate(
            [envelope(raw[i : i + RATE * 2]) for i in range(0, len(raw), RATE * 2)]
        )
        report = reference(power, command, tests[-2])
        results[command.name] = report
        print(
            f"{command.name}: verified={report['verified']}, "
            f"frames={report.get('command', {}).get('matches', 0)}, "
            f"follow-up={report.get('release', {}).get('matches', 0)}"
        )
    (folder / "references.json").write_text(json.dumps(results, indent=2))
    return all(item["verified"] for item in results.values())


def check_receiver(path: Path, index: int, control: Case) -> None:
    """Stop if the control is missing or a previous burst is still in progress."""
    raw = np.memmap(path, dtype="<i2", mode="r")
    if raw.size < (1 + index * SLOT) * 2 * RATE:
        raise RuntimeError("Airspy recording stalled")
    noise = float(np.median(envelope(raw[RATE : 2 * RATE])))
    if index == 1 and measure(envelope(raw[RATE * 2 :]), control, noise)["matches"] < 2:
        raise RuntimeError("missing RF control; no further tests sent")
    if np.percentile(envelope(raw[-RATE // 2 :]), 99) > 10 * noise:
        raise RuntimeError("radio still active; stopping before the next request")


def record(folder: Path, host: str, tests: list[Case]) -> None:
    receiver = shutil.which("airspy_rx")
    if not receiver:
        raise ValueError("airspy_rx is not on PATH")
    folder.mkdir(mode=0o700, parents=True, exist_ok=False)
    seconds = int(SLOT * len(tests)) + 5
    if shutil.disk_usage(folder).free < (seconds + 1) * RATE * 4:
        raise ValueError("insufficient recording space")
    args = [
        receiver,
        "-r",
        str(folder / "airspy.cs16"),
        "-f",
        "433.92",
        "-a",
        str(RATE),
        "-t",
        "2",
        "-b",
        "0",
        "-g",
        "15",
        "-n",
        str(seconds * RATE),
    ]
    with hub.connection(host) as proxy, (folder / "requests.jsonl").open("x") as log:
        start = time.monotonic()
        with subprocess.Popen(args) as rx:
            try:
                for index, case in enumerate(tests):
                    due = 1.7 + index * SLOT
                    delay = start + due - time.monotonic()
                    if delay <= 0:
                        raise RuntimeError("missed time slot; refusing overlapping requests")
                    try:
                        rx.wait(timeout=delay)
                    except subprocess.TimeoutExpired:
                        pass
                    else:
                        raise RuntimeError("Airspy stopped early")
                    check_receiver(folder / "airspy.cs16", index, tests[0])
                    if rx.poll() is not None or not proxy.can_issue_commands():
                        raise RuntimeError("receiver or X2 unavailable")
                    blob = case.signal.pack()
                    sent = time.monotonic() - start
                    ok = proxy.play_rf_blob(blob, band=433, ack_timeout=2.0)
                    row = {
                        "name": case.name,
                        "at": sent,
                        "ack": bool(ok),
                        "elapsed": time.monotonic() - start - sent,
                        "blob": blob.hex(),
                    }
                    print(json.dumps(row), file=log, flush=True)
                    print(f"{sent:.2f}s {case.name}: {len(blob)} bytes, ACK={ok}", flush=True)
                    if not ok:
                        raise RuntimeError("missing ACK or rejection; stopping without retries")
                if rx.wait(timeout=10):
                    raise RuntimeError("Airspy recording failed")
            finally:
                if rx.poll() is None:
                    rx.terminate()


def analyze(folder: Path, tests: list[Case]) -> bool:
    raw = np.memmap(folder / "airspy.cs16", dtype="<i2", mode="r")
    requests = [json.loads(line) for line in (folder / "requests.jsonl").read_text().splitlines()]
    if not requests:
        raise ValueError("no playback requests recorded")
    noise = float(np.median(envelope(raw[RATE : 2 * RATE])))
    results = {}
    for index, (row, case) in enumerate(zip(requests, tests)):
        blob = case.signal.pack()
        if case.name != row["name"] or row["blob"] != blob.hex():
            raise ValueError("capture does not match this profile and sweep")
        begin = round((row["at"] - 0.15) * 100_000) * 60
        end = begin + SLOT * RATE * 2
        if index + 1 < len(requests):
            end = min(end, round((requests[index + 1]["at"] - 0.15) * 100_000) * 60)
        if begin >= raw.size:
            raise ValueError(f"no recording for {case.name}")
        stats = measure(envelope(raw[begin:end]), case, noise)
        stats.update(
            ack=row["ack"],
            durations=len(case.signal.durations),
            bytes=len(blob),
            pages=(len(blob) + 13 + 246) // 247,
        )
        results[case.name] = stats
        print(
            f"{case.name:12} {stats['pages']}p {stats['rise_db']:5.1f} dB "
            f"{stats['matches']} matches, {stats.get('period_us', '-')} us, "
            f"lengths={dict(Counter(stats['observed_lengths']))} {stats['status']}"
        )
    controls = len(requests) == len(tests) and all(
        results.get(k, {}).get("matches", 0) >= 2 for k in (CONTROL, END)
    )
    if not controls:
        print("Inconclusive: missing opening or closing control.", file=sys.stderr)
    (folder / "results.json").write_text(
        json.dumps({"controls": controls, "cases": results}, indent=2)
    )
    return controls and all(r["ack"] and r.get("gap_ok", False) for r in results.values())


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("profile", type=Path)
    parser.add_argument("folder", type=Path, help="new recording directory or existing offline run")
    parser.add_argument("--hub", type=IPv4Address, help="live sweep only")
    parser.add_argument(
        "--lengths",
        type=int,
        choices=range(24, 66),
        nargs="+",
        metavar="BITS",
        help="test these synthetic bit lengths instead of screen commands",
    )
    parser.add_argument(
        "--references",
        type=Path,
        nargs=3,
        metavar=("STOP", "UP", "DOWN"),
        help="offline: check three original 3 MSPS CS16 captures",
    )
    parser.add_argument("--screen-off", action="store_true", help="confirm motor disconnected")
    args = parser.parse_args()
    if bool(args.hub) != args.screen_off:
        parser.error("live playback requires both --hub IP and --screen-off")
    if args.references and (args.hub or args.lengths):
        parser.error("reference recordings are for offline command checks only")
    os.umask(0o077)
    try:
        tests = cases(args.profile, tuple(args.lengths or ()))
        if args.references:
            return 0 if references(args.folder, tests, args.references) else 4
        if args.hub:
            record(args.folder, str(args.hub), tests)
        return 0 if analyze(args.folder, tests) else 4
    except (OSError, ValueError, RuntimeError, hub.HubError, subprocess.TimeoutExpired) as exc:
        print(f"bench: {exc}", file=sys.stderr)
        return 3


if __name__ == "__main__":
    raise SystemExit(main())

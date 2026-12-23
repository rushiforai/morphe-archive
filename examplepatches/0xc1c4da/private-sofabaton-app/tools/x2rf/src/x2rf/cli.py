"""Command-line boundary. Only live operations open an X2 connection."""

import argparse
import math
import os
import sys
from ipaddress import IPv4Address
from pathlib import Path

from . import aok, capture, hub, spec


def positive_seconds(value: str) -> float:
    seconds = float(value)
    if not math.isfinite(seconds) or seconds <= 0:
        raise argparse.ArgumentTypeError("expected a positive number of seconds")
    return seconds


def parser() -> argparse.ArgumentParser:
    root = argparse.ArgumentParser(prog="x2rf", description=__doc__)
    commands = root.add_subparsers(dest="command", required=True)
    monitor = commands.add_parser("monitor", help="repeat X2 learning windows, not raw RF sampling")
    learn = commands.add_parser("learn", help="capture one X2 learning attempt")
    decode = commands.add_parser("decode", help="inspect a capture offline")
    test = commands.add_parser("test", help="preview or send a single unsaved A-OK command")
    for cmd in (monitor, learn, test):
        cmd.add_argument("--hub", metavar="IP", help="X2 IPv4 address (default: X2RF_HUB)")
    for cmd in (monitor, learn):
        cmd.add_argument("--band", type=int, choices=[433], default=433)
        cmd.add_argument(
            "--timeout",
            type=positive_seconds,
            metavar="SECONDS",
            help="overall listening time (monitor: unlimited; learn: 60 s)",
        )
        cmd.add_argument("--output", type=Path, help="capture JSON (learn: capture.json)")
        cmd.add_argument("--force", action="store_true", help="allow replacing the output file")
        cmd.add_argument("--verbose", action="store_true", help="include learning frame hex")
    learn.add_argument(
        "--keep-partial", action="store_true", help="also save unsuccessful attempts"
    )
    learn.set_defaults(timeout=60, output=Path("capture.json"))
    decode.add_argument("--protocol", choices=["aok"], required=True)
    decode.add_argument("file", type=Path)
    test.add_argument("file", type=Path)
    test.add_argument("button", choices=["stop", "up", "down"])
    test.add_argument(
        "--dry-run", action="store_true", help="show waveform data without connecting"
    )
    return root


def address(args: argparse.Namespace) -> str:
    value = args.hub or os.environ.get("X2RF_HUB")
    if not value:
        raise ValueError("specify --hub IP or export X2RF_HUB=<X2 IPv4 address>")
    return str(IPv4Address(value))


def run(args: argparse.Namespace) -> int:
    if args.command == "decode":
        return 0 if aok.report(capture.read(args.file)) else 4
    if args.command == "test":
        frame, signal = spec.generate(args.file, args.button)
        blob = signal.pack()
        print(
            f"{args.button}: frame={frame.hex(' ')} checksum=0x{frame[-1]:02X} "
            f"durations={len(signal.durations)} gap={signal.gap}us "
            f"period={sum(signal.durations) + signal.gap}us blob={len(blob)}B"
        )
        if args.dry_run:
            print(blob.hex(" "))
            return 0
        hub.play(address(args), blob)
        print("Hub accepted; RF output and motor response unverified.")
        return 0

    monitor = args.command == "monitor"
    if args.force and args.output is None:
        raise ValueError("--force requires --output for monitor")
    host = address(args)
    with capture.Output(args.output, args.force) as output:

        def finish(attempt: dict) -> bool:
            results = capture.analyze(attempt)
            valid = any(result.clean for result in results)
            print(capture.summary(attempt, results), flush=True)
            if attempt["state"] != "arm_failed" and (monitor or args.keep_partial or valid):
                output.append(attempt, results)
            return valid

        complete = hub.observe(host, monitor, args.timeout, args.verbose, finish)
    return 0 if monitor or complete else 4


def main(argv: list[str] | None = None) -> int:
    args = parser().parse_args(argv)
    try:
        return run(args)
    except KeyboardInterrupt:
        print("Cancelled.", file=sys.stderr)
        return 130
    except hub.HubError as exc:
        print(f"x2rf: {exc}", file=sys.stderr)
        return 3
    except (ValueError, OSError) as exc:
        print(f"x2rf: {exc}", file=sys.stderr)
        return 2

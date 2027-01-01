"""Observe named TLS endpoint contacts on an isolated test-emulator interface.

No traffic is decrypted, stored as packets, or uploaded. A ClientHello is NOT
proof that an analytics event was transmitted or that none were transmitted.
"""
import argparse
import json
import hashlib
from pathlib import Path
import re
import subprocess
import sys

from live_features import VERSION, Blocked

GROUPS = ("usage_analytics", "marketing_attribution", "control")
DOMAIN = re.compile(r"(?=.{1,253}$)(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}")


def endpoint_groups(value):
    if not isinstance(value, dict) or set(value) != set(GROUPS):
        raise ValueError("Invalid endpoint groups")
    used = set()
    result = {}
    for group in GROUPS:
        names = value[group]
        if not isinstance(names, list) or not 1 <= len(names) <= 20:
            raise ValueError("Invalid endpoint list")
        for name in names:
            if not isinstance(name, str) or not DOMAIN.fullmatch(name) or name in used:
                raise ValueError("Invalid or overlapping endpoint")
            used.add(name)
        result[group] = frozenset(names)
    return result


def counts(output, groups):
    result = dict.fromkeys(GROUPS, 0)
    for line in output.splitlines():
        name = line.strip().lower()
        matches = [group for group, names in groups.items() if name in names]
        if len(matches) != 1:
            raise Blocked("Unexpected endpoint observation")
        result[matches[0]] += 1
    return result


def capture(interface, groups, duration):
    if not re.fullmatch(r"[A-Za-z0-9_.-]{1,15}", interface) or interface in {"any", "lo"}:
        raise ValueError("Use a dedicated emulator-only interface")
    names = sorted(set().union(*groups.values()))
    expression = " || ".join(f'tls.handshake.extensions_server_name == "{name}"' for name in names)
    # Only return allowlisted SNI field values. No PCAP, raw packet output,
    # service payload, HTTP headers, DNS logs, TLS keys or certificate changes.
    cmd = ["tshark", "-n", "-l", "-i", interface, "-a", f"duration:{duration}",
           "-f", "tcp dst port 443 or udp dst port 443", "-Y", f"tls.handshake.type == 1 && ({expression})",
           "-T", "fields", "-e", "tls.handshake.extensions_server_name", "-E", "occurrence=f"]
    try:
        p = subprocess.run(cmd, capture_output=True, text=True, timeout=duration + 20, check=True)
    except (OSError, subprocess.SubprocessError):
        raise Blocked("Network metadata capture unavailable") from None
    if len(p.stdout) > 1_000_000:
        raise Blocked("Unexpected network observation volume")
    return counts(p.stdout, groups)


def fingerprint(groups):
    canonical = json.dumps({k: sorted(v) for k, v in groups.items()}, sort_keys=True, separators=(",", ":"))
    return hashlib.sha256(canonical.encode()).hexdigest()


def validate_record(value):
    if not isinstance(value, dict) or set(value) != {"version", "mode", "round", "counts", "endpoint_set", "seconds"}:
        raise ValueError("Invalid observation")
    if not isinstance(value["version"], str) or not VERSION.fullmatch(value["version"]):
        raise ValueError("Invalid version")
    if value["mode"] not in {"stock", "patched"} or type(value["round"]) is not int or value["round"] not in {1, 2}:
        raise ValueError("Invalid observation mode")
    if not isinstance(value["endpoint_set"], str) or not re.fullmatch(r"[a-f0-9]{64}", value["endpoint_set"]) or type(value["seconds"]) is not int or not 30 <= value["seconds"] <= 180:
        raise ValueError("Invalid observation configuration")
    c = value["counts"]
    if not isinstance(c, dict) or set(c) != set(GROUPS) or any(type(n) is not int or not 0 <= n <= 100000 for n in c.values()):
        raise ValueError("Invalid counters")
    return value


def compare(records):
    if len(records) != 4:
        raise ValueError("Two stock and two patched observations required")
    indexed = {}
    versions = set()
    configurations = set()
    for record in records:
        r = validate_record(record)
        key = (r["mode"], r["round"])
        if key in indexed:
            raise ValueError("Duplicate observation")
        indexed[key] = r["counts"]
        versions.add(r["version"])
        configurations.add((r["endpoint_set"], r["seconds"]))
    if len(versions) != 1 or len(configurations) != 1 or set(indexed) != {(mode, n) for mode in ("stock", "patched") for n in (1, 2)}:
        raise ValueError("Observation version or round mismatch")
    result = {}
    for group in GROUPS[:-1]:
        if any(c["control"] == 0 for c in indexed.values()) or any(indexed["stock", n][group] == 0 for n in (1, 2)):
            result[group] = "blocked"
        elif all(indexed["patched", n][group] > 0 for n in (1, 2)):
            result[group] = "contacts-observed"
        elif all(indexed["patched", n][group] == 0 for n in (1, 2)):
            result[group] = "contacts-not-observed"
        else:
            result[group] = "blocked"
    return versions.pop(), result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="action", required=True)
    collect = commands.add_parser("observe")
    collect.add_argument("--interface", required=True)
    collect.add_argument("--endpoints", type=Path, required=True)
    collect.add_argument("--version", required=True)
    collect.add_argument("--mode", choices=("stock", "patched"), required=True)
    collect.add_argument("--round", type=int, choices=(1, 2), required=True)
    collect.add_argument("--seconds", type=int, choices=range(30, 181), default=90)
    collect.add_argument("--authorized-isolated-network", action="store_true", required=True)
    aggregate = commands.add_parser("compare")
    aggregate.add_argument("records", nargs=4, type=Path)
    args = parser.parse_args()
    try:
        if args.action == "observe":
            if not VERSION.fullmatch(args.version):
                raise ValueError("Invalid version")
            groups = endpoint_groups(json.loads(args.endpoints.read_text(encoding="utf-8")))
            record = validate_record({"version": args.version, "mode": args.mode, "round": args.round,
                                      "counts": capture(args.interface, groups, args.seconds),
                                      "endpoint_set": fingerprint(groups), "seconds": args.seconds})
            print(json.dumps(record, separators=(",", ":")))
            return 0
        version, result = compare([json.loads(p.read_text(encoding="utf-8")) for p in args.records])
        for group, status in result.items():
            print(f"VSCO {version} live {group}: {status}")
        print("Endpoint contacts only; not a proof of analytics event delivery or suppression.")
        return 1 if any(status == "blocked" for status in result.values()) else 0
    except (Blocked, OSError, ValueError):
        print("Analytics observation blocked: invalid data or unavailable isolated capture.", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())

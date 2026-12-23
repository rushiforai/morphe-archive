"""Versioned RF evidence. Derived fields are never trusted during offline decode."""

import json
import os
import tempfile
from collections import Counter, defaultdict
from collections.abc import Iterator
from dataclasses import dataclass
from datetime import UTC, datetime
from pathlib import Path

from .timings import Signal, unpack
from .wire import event

SCHEMA = {"schema": "x2rf.capture", "version": 1, "band": 433}
HEADER = 72
MAX_PAGES = 256
STATES = {
    "learned",
    "timed_out",
    "failed",
    "expired",
    "cancelled",
    "interrupted",
    "overflow",
    "disconnected",
    "arm_failed",
    "worker_error",
}


@dataclass
class Evidence:
    key: int
    signal: Signal
    issues: list[str]
    missing: list[int]
    conflicts: list[int]

    @property
    def clean(self) -> bool:
        return not self.issues

    def diagnostics(self) -> dict:
        return {
            "key": self.key,
            "missing": self.missing,
            "conflicts": self.conflicts,
            "issues": self.issues,
            "durations": len(self.signal.durations),
        }


def _page(item: dict) -> tuple[int, int, bytes, bool]:
    text = item.get("hex")
    if not isinstance(text, str) or len(text) > 520 or len(text) % 2:
        raise ValueError("invalid learning frame hex length")
    raw = bytes.fromhex(text)
    if len(raw) * 2 != len(text) or not raw.startswith(b"\xa5\x5a") or raw[3:4] != b"\x06":
        raise ValueError("not an X2 learning frame")
    size = raw[2] + 5
    if len(raw) > size:
        raise ValueError("oversized learning frame")
    intact = len(raw) == size and sum(raw[:-1]) & 255 == raw[-1]
    if item.get("integrity") not in ("ok", "bad_sum", "truncated"):
        raise ValueError("invalid frame integrity label")
    # Re-read key and page number. Never promote a damaged frame based on
    # a JSON flag, even if a caller edited the derived fields.
    parsed = event(raw, item["integrity"])
    body = raw[7:-1] if len(raw) == size else raw[7:]
    return (
        parsed.get("key", -1),
        parsed.get("page", 0),
        body,
        intact and parsed["integrity"] == "ok",
    )


def _assemble(key: int, pages: dict, overflow: bool) -> Evidence:
    issues = ["observer overflow"] if overflow else []
    conflicts = sorted(n for n, values in pages.items() if len(values) > 1)
    if conflicts:
        issues.append(f"conflicting pages {conflicts}")
    if any(not valid for values in pages.values() for valid in values.values()):
        issues.append("invalid transport data")
    if any(not data for values in pages.values() for data in values):
        issues.append("empty page")

    first = next(iter(pages.get(1, {})), b"")
    total = int.from_bytes(first[1:3], "big") if len(first) >= 3 and 1 not in conflicts else 0
    if not 1 <= total <= MAX_PAGES:
        issues.append("missing page 1" if 1 not in pages else "invalid page count")
        total = 0
    if any(n < 1 or n > (total or MAX_PAGES) for n in pages):
        issues.append("invalid page number")
    missing = [n for n in range(1, total + 1) if n not in pages]
    if missing:
        issues.append(f"missing pages {missing}")

    prefix = bytearray()
    for n in range(1, total + 1):
        if n in conflicts or n not in pages:
            break
        data, valid = next(iter(pages[n].items()))
        prefix.extend(data)
        if not valid or not data:
            break
    # Only a complete record has a known final persist byte. The last byte
    # of a partial page may be the upper half of a perfectly good timing.
    blob = prefix[HEADER:] if issues else prefix[HEADER:-1]
    if len(prefix) < HEADER:
        issues.append("short record header")
    signal, errors = unpack(blob)
    return Evidence(key, signal, issues + errors, missing, conflicts)


def analyze(attempt: dict) -> list[Evidence]:
    groups = defaultdict(lambda: defaultdict(dict))
    for item in attempt["events"]:
        if item["kind"] == "page":
            key, number, body, valid = _page(item)
            variants = groups[key][number]
            variants[body] = valid or variants.get(body, False)
    return [_assemble(key, pages, attempt["overflow"]) for key, pages in groups.items()]


def summary(attempt: dict, results: list[Evidence]) -> str:
    state = attempt["state"]
    if not results:
        return f"{state}: no signal pages; no ID recoverable"
    lines = []
    for result in results:
        info = "; ".join(result.issues) or "complete capture"
        lines.append(f"key {result.key}: {len(result.signal.durations)} durations, {info}")
    return f"{state}: " + " | ".join(lines)


class Output:
    """Stream completed attempts to a private sibling; publish atomically on exit."""

    def __init__(self, path: Path | None, force: bool):
        self.path = path
        self.force = force
        self.file = None
        self.count = 0

    def __enter__(self):
        if self.path is not None:
            if self.path.is_symlink() or (
                self.path.exists() and (not self.force or not self.path.is_file())
            ):
                raise ValueError(
                    f"{self.path} exists; choose --output or --force for a regular file"
                )
            self.file = tempfile.NamedTemporaryFile(
                mode="w",
                encoding="utf8",
                delete=False,
                dir=self.path.parent,
                prefix=".x2rf-",
                suffix=".tmp",
            )
            header = dict(SCHEMA, started_utc=datetime.now(UTC).isoformat())
            self.file.write(json.dumps(header)[:-1] + ', "attempts": [\n')
        return self

    def append(self, attempt: dict, results: list[Evidence]) -> None:
        if not self.file:
            return
        counts = Counter(item["kind"] for item in attempt["events"])
        row = dict(attempt, counts=counts, records=[r.diagnostics() for r in results])
        self.file.write((",\n" if self.count else "") + json.dumps(row))
        self.file.flush()
        self.count += 1

    def __exit__(self, exc_type, exc, traceback):
        if not self.file:
            return
        tmp = Path(self.file.name)
        try:
            with self.file:
                self.file.write("\n]}\n")
            if self.count and not isinstance(exc, OSError):
                if self.force:
                    os.replace(tmp, self.path)
                else:
                    os.link(tmp, self.path)  # no clobber even if created while listening
                print(f"Saved {self.path}")
        finally:
            tmp.unlink(missing_ok=True)


def read(path: Path) -> Iterator[dict]:
    with path.open("rb") as stream:
        limit = 64 * 1024 * 1024
        data = stream.read(limit + 1)
    if len(data) > limit:
        raise ValueError("capture exceeds the 64 MiB decode limit")
    try:
        doc = json.loads(data)
    except RecursionError as exc:
        raise ValueError("capture is too deeply nested") from exc
    if (
        not isinstance(doc, dict)
        or type(doc.get("version")) is not int
        or any(doc.get(k) != v for k, v in SCHEMA.items())
    ):
        raise ValueError("expected x2rf.capture v1, band 433")
    attempts = doc.get("attempts")
    if not isinstance(attempts, list) or not attempts:
        raise ValueError("expected a nonempty attempts array")
    for attempt in attempts:
        if (
            not isinstance(attempt, dict)
            or not isinstance(attempt.get("state"), str)
            or attempt["state"] not in STATES
            or type(attempt.get("elapsed_ms")) is not int
            or attempt["elapsed_ms"] < 0
            or not isinstance(attempt.get("overflow"), bool)
            or not isinstance(attempt.get("events"), list)
            or len(attempt["events"]) > 4096
        ):
            raise ValueError("invalid attempt")
        last = -1
        for item in attempt["events"]:
            if (
                not isinstance(item, dict)
                or item.get("kind") not in ("page", "junk", "expired", "failed", "ack", "other")
                or type(item.get("at_ms")) is not int
                or not max(0, last) <= item["at_ms"] <= attempt["elapsed_ms"]
            ):
                raise ValueError("invalid or unordered capture event")
            last = item["at_ms"]
        yield attempt

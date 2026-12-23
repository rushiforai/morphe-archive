"""Candidate SofaBaton RF timing layout, independent of the A-OK protocol."""

import struct
from dataclasses import dataclass


@dataclass(frozen=True)
class Signal:
    gap: int
    durations: tuple[int, ...]

    def pack(self) -> bytes:
        n = len(self.durations)
        if not 1 <= n <= 255 or n % 2 == 0:
            raise ValueError("expected an odd number of durations (1..255)")
        if any(type(x) is not int or not 1 <= x <= 65535 for x in (self.gap, *self.durations)):
            raise ValueError("gap and durations must be integers in 1..65535 us")
        return struct.pack(">HB", 3 + 2 * n, n) + struct.pack(
            f"<{n + 1}H", self.gap, *self.durations
        )


def unpack(blob: bytes) -> tuple[Signal, list[str]]:
    """Return only available timing words and all known structural problems."""
    if len(blob) < 5:
        return Signal(0, ()), ["short timing header"]
    length, n = struct.unpack_from(">HB", blob)
    gap = int.from_bytes(blob[3:5], "little")
    issues = []
    if n % 2 == 0:
        issues.append("invalid duration count")
    if length != 3 + 2 * n or len(blob) != length + 2:
        issues.append(f"timing length mismatch ({len(blob)} bytes, count {n})")
    if (len(blob) - 5) % 2:
        issues.append("dangling timing byte")
    available = min(n, (len(blob) - 5) // 2)
    durations = struct.unpack_from(f"<{available}H", blob, 5)
    if not gap or 0 in durations:
        issues.append("zero gap or duration")
    return Signal(gap, durations), issues


def strict_unpack(blob: bytes) -> Signal:
    signal, issues = unpack(blob)
    if issues:
        raise ValueError("; ".join(issues))
    return signal

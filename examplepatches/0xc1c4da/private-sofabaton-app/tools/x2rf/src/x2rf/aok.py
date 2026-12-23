"""Classic A-OK AC123: MSB-first bytes, short/long pulse pairs."""

from collections.abc import Iterable, Iterator
from dataclasses import dataclass

from . import capture

COMMANDS = {"up": 0x0B, "down": 0x43, "stop": 0x23, "release": 0x24}
NAMES = {code: name for name, code in COMMANDS.items()}


def encode(remote_id: int, channels: int, command: int) -> bytes:
    fields = remote_id.to_bytes(3, "big") + channels.to_bytes(2, "big") + bytes([command])
    return b"\xa3" + fields + bytes([sum(fields) & 255])


@dataclass(frozen=True)
class Candidate:
    offset: int
    bits: int
    data: bytes  # complete bytes only; never zero-pad a partial field

    @property
    def checksum_ok(self) -> bool:
        return self.bits == 64 and sum(self.data[1:7]) & 255 == self.data[7]

    @property
    def header_ok(self) -> bool:
        return self.data.startswith(b"\xa3")

    def fields(self) -> str:
        parts = [f"bits={self.bits}", f"frame={self.data.hex(' ') or '-'}"]
        if not self.header_ok:
            return " ".join(parts + ["missing/invalid header"])
        if self.bits >= 32:
            parts.append(f"remote_id=0x{self.data[1:4].hex().upper()}")
        if self.bits >= 48:
            parts.append(f"channels=0x{self.data[4:6].hex().upper()}")
        if self.bits >= 56:
            code = self.data[6]
            parts.append(f"command={NAMES.get(code, 'unknown')} (0x{code:02X})")
        if self.bits == 64:
            parts.append(f"checksum=0x{self.data[7]:02X} {'ok' if self.checksum_ok else 'bad'}")
        else:
            parts.append("checksum=incomplete")
        return " ".join(parts)


def _near(value: int, expected: int) -> bool:
    return abs(value - expected) * 4 <= expected


def decode(durations: tuple[int, ...]) -> Iterator[Candidate]:
    for pos in range(0, len(durations) - 1, 2):
        if not (_near(durations[pos], 5000) and _near(durations[pos + 1], 600)):
            continue
        bits = value = 0
        for i in range(pos + 2, min(pos + 130, len(durations) - 1), 2):
            mark, space = durations[i : i + 2]
            zero = _near(mark, 285) and _near(space, 600)
            one = _near(mark, 600) and _near(space, 285)
            if zero == one:
                break
            value = (value << 1) | int(one)
            bits += 1
        yield Candidate(pos, bits, (value >> (bits % 8)).to_bytes(bits // 8, "big"))


def report(attempts: Iterable[dict]) -> bool:
    identities = set()
    verified = 0
    for index, attempt in enumerate(attempts, 1):
        results = capture.analyze(attempt)
        print(f"Attempt {index}: {capture.summary(attempt, results)}")
        for result in results:
            durations = result.signal.durations
            frames = list(decode(durations))
            if not frames:
                print(f"  key {result.key}: no A-OK sync")
            for frame in frames:
                good = result.clean and frame.header_ok and frame.checksum_ok
                sync = durations[frame.offset : frame.offset + 2]
                print(
                    f"  key {result.key} offset={frame.offset} "
                    f"{'VERIFIED' if good else 'UNVERIFIED'} {frame.fields()}"
                )
                samples = durations[frame.offset + 2 : frame.offset + 2 + frame.bits * 2]
                pulse_range = f"{min(samples)}..{max(samples)}" if samples else "-"
                print(f"  observed us: sync={sync}, data={pulse_range}, gap={result.signal.gap}")
                if good:
                    identities.add((frame.data[1:4], frame.data[4:6]))
                    verified += 1
    print(f"Verified frames: {verified}")
    if len(identities) > 1:
        print("Multiple verified ID/mask combinations; no automatic selection.")
    for remote_id, channels in sorted(identities):
        print("Verified YAML values for frame:")
        print(f"  remote_id: 0x{remote_id.hex().upper()}\n  channels: 0x{channels.hex().upper()}")
    return bool(verified)

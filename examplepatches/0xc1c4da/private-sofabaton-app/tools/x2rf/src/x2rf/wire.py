"""Passive copy of X2 framing for learning diagnostics, never for proxy dispatch."""

from collections.abc import Iterator

SYNC = b"\xa5\x5a"
KINDS = {3: "ack", 5: "expired", 6: "page", 0x68: "failed"}


def event(raw: bytes, integrity: str) -> dict:
    family = raw[3]
    result = {"kind": KINDS.get(family, "other"), "family": family, "integrity": integrity}
    if family == 6:
        result["hex"] = raw.hex()
        if len(raw) >= 7:
            result.update(key=raw[4], page=int.from_bytes(raw[5:7], "big"))
            if result["page"] == 1 and len(raw) >= 10:
                result["total"] = int.from_bytes(raw[8:10], "big")
    elif family == 3 and len(raw) == 6 and integrity == "ok":
        result["status"] = raw[4]
    return result


class Framer:
    """Handle arbitrary TCP chunk boundaries. Never persist unrelated message bodies."""

    def __init__(self):
        self.buffer = bytearray()

    def feed(self, data: bytes, *, final: bool = False) -> Iterator[dict]:
        buf = self.buffer
        buf.extend(data)
        while buf:
            if not buf.startswith(SYNC):
                start = buf.find(SYNC)
                if start < 0:
                    start = len(buf) - int(not final and buf.endswith(SYNC[:1]))
                if not start:
                    break
                yield {"kind": "junk", "bytes": start}
                del buf[:start]
                continue
            size = buf[2] + 5 if len(buf) >= 3 else 5
            if len(buf) < size and not final:
                break
            raw = bytes(buf[:size])
            if len(raw) == size and sum(raw[:-1]) & 255 == raw[-1]:
                yield event(raw, "ok")
                del buf[:size]
                continue

            # A corrupt length can overlap the next message. Don't leak its
            # contents into the diagnostic page. Rescan starting at its sync.
            next_sync = buf.find(SYNC, 2)
            stop = min(size, next_sync) if next_sync >= 0 else min(size, len(buf))
            integrity = "truncated" if stop < size else "bad_sum"
            if stop >= 4:
                yield event(bytes(buf[:stop]), integrity)
            else:
                yield {"kind": "junk", "bytes": stop}
            if next_sync < 0 and not final and buf[stop - 1] == SYNC[0]:
                stop -= 1
            del buf[:stop]


def describe(item: dict, verbose: bool) -> str:
    fields = [f"+{item['at_ms'] / 1000:.3f}s", item["kind"]]
    if "family" in item:
        fields.append(f"0x{item['family']:02X}")
    for key in ("status", "key", "page", "total", "bytes"):
        if key in item:
            fields.append(f"{key}={item[key]}")
    if item.get("integrity", "ok") != "ok":
        fields.append(item["integrity"])
    if verbose and "hex" in item:
        fields.append(item["hex"])
    return " ".join(fields)

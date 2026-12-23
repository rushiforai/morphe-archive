"""Validate an AC123 specification before allowing any hub operation."""

from pathlib import Path

import yaml

from . import aok
from .timings import Signal, strict_unpack


class SpecLoader(yaml.SafeLoader):
    def construct_mapping(self, node, deep=False):
        seen = set()
        for key, _ in node.value:
            if not isinstance(key, yaml.ScalarNode) or key.tag != "tag:yaml.org,2002:str":
                raise ValueError("YAML keys must be plain strings")
            if key.value in seen:
                raise ValueError(f"duplicate YAML key: {key.value}")
            seen.add(key.value)
        return super().construct_mapping(node, deep)


def _keys(section, value, required, optional=()):
    if not isinstance(value, dict) or not value:
        raise ValueError(f"{section} must be a nonempty mapping")
    missing = set(required) - value.keys()
    extra = value.keys() - set(required) - set(optional)
    if missing or extra:
        raise ValueError(f"{section}: missing {sorted(missing)}, unknown {sorted(extra)}")


def _integer(name, value, low, high):
    if type(value) is not int or not low <= value <= high:
        raise ValueError(f"{name} must be an integer in {low}..{high}")


def _validate(doc: dict) -> None:
    _keys(
        "spec",
        doc,
        ("name", "frequency", "modulation", "bit_order", "timings_us", "frame", "commands"),
    )
    if not isinstance(doc["name"], str) or not doc["name"].strip():
        raise ValueError("name must be a nonempty string")
    if (doc["frequency"], doc["modulation"], doc["bit_order"]) != (433.92, "OOK", "msb"):
        raise ValueError("expected 433.92 MHz, OOK, msb")

    frame = doc["frame"]
    _keys("frame", frame, ("header", "remote_id", "channels", "checksum"))
    _integer("frame.remote_id", frame["remote_id"], 0, 0xFFFFFF)
    _integer("frame.channels", frame["channels"], 1, 0xFFFF)
    if (
        type(frame["header"]) is not int
        or frame["header"] != 0xA3
        or (frame["checksum"] != "sum8_excluding_header")
    ):
        raise ValueError("expected header 0xA3 and checksum sum8_excluding_header")

    commands = doc["commands"]
    _keys("commands", commands, ("stop", "up", "down"), ("release",))
    for name, code in commands.items():
        if type(code) is not int or code != aok.COMMANDS[name]:
            raise ValueError(f"expected commands.{name}: 0x{aok.COMMANDS[name]:02X}")

    timing = doc["timings_us"]
    _keys("timings_us", timing, ("sync", "zero", "one", "trailer", "gap"))
    _integer("timings_us.gap", timing["gap"], 1, 65535)
    for name in ("sync", "zero", "one", "trailer"):
        count = 1 if name == "trailer" else 2
        if not isinstance(timing[name], list) or len(timing[name]) != count:
            raise ValueError(f"timings_us.{name} must contain {count} durations")
        for value in timing[name]:
            _integer(f"timings_us.{name}", value, 1, 65535)
    if timing["zero"] == timing["one"]:
        raise ValueError("zero and one timings must differ")


def load(path: Path) -> dict:
    with path.open("rb") as source:
        raw = source.read(65537)
    if len(raw) > 65536:
        raise ValueError("YAML exceeds 64 KiB")
    try:
        doc = yaml.load(raw, Loader=SpecLoader)
    except (yaml.YAMLError, RecursionError) as exc:
        raise ValueError(f"invalid specification: {exc}") from exc
    _validate(doc)
    return doc


def generate(path: Path, button: str) -> tuple[bytes, Signal]:
    if button not in ("stop", "up", "down"):
        raise ValueError("only stop, up and down can be tested")
    return render(load(path), button)


def render(doc: dict, button: str) -> tuple[bytes, Signal]:
    """Render a validated profile; the bench can also check the release frame."""
    fields = doc["frame"]
    frame = aok.encode(fields["remote_id"], fields["channels"], doc["commands"][button])
    timings = doc["timings_us"]
    pulses = list(timings["sync"])
    for byte in frame:
        for bit in range(7, -1, -1):
            pulses.extend(timings["one" if byte & (1 << bit) else "zero"])
    pulses.extend(timings["trailer"])
    signal = Signal(timings["gap"], tuple(pulses))
    if strict_unpack(signal.pack()) != signal:
        raise ValueError("RF timing round-trip failed")
    return frame, signal

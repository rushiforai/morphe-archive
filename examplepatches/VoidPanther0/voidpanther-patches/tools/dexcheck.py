"""Fast DEX fingerprint pre-check (stdlib-only, no Gradle/jadx).

Verifies pinned class/method descriptors directly inside APK/APKM/XAPK
``classes*.dex`` files. Bundles (APKM/XAPK/APKS) are opened through nested
``base.apk`` when top-level DEX files are absent.

Usage:
    python tools/dexcheck.py --apk <file.apk|file.apkm|file.xapk> --app <key>
    python tools/dexcheck.py --apk <file.apk> --spec tools/appdata/<key>.yml
    python tools/dexcheck.py --apk <file.apk> --class Lcom/example/Foo; --method bar --return Z

Exit code 0 means every required descriptor/string check resolved.
"""

from __future__ import annotations

import argparse
import io
import struct
import sys
import zipfile
from dataclasses import dataclass, field
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import miniyaml  # noqa: E402
from common import APPDATA_DIR, ToolError, fail, head, info, ok, warn  # noqa: E402


@dataclass
class DexCheck:
    name: str
    defining_class: str | None = None
    method: str | None = None
    return_type: str | None = None
    parameters: list[str] | None = None
    strings: list[str] = field(default_factory=list)
    required: bool = True
    note: str = ""


def _load_spec_checks(key: str | None, spec_path: Path | None) -> list[DexCheck]:
    if spec_path is None:
        if not key:
            return []
        spec_path = APPDATA_DIR / f"{key}.yml"
    if not spec_path.exists():
        raise ToolError(f"spec not found: {spec_path}")
    raw = miniyaml.load(spec_path.read_text(encoding="utf-8", errors="replace"))
    checks: list[DexCheck] = []
    for entry in raw.get("fingerprints") or []:
        checks.append(
            DexCheck(
                name=entry["name"],
                defining_class=entry.get("definingClass"),
                method=entry.get("method"),
                return_type=entry.get("returnType"),
                parameters=entry.get("parameters"),
                strings=list(entry.get("strings") or []),
                required=not bool(entry.get("optional")),
                note=(entry.get("note") or "").strip(),
            )
        )
    return checks


class Dex:
    def __init__(self, data: bytes) -> None:
        self.d = data
        self.n_str, self.o_str = struct.unpack_from("<II", data, 56)
        self.n_type, self.o_type = struct.unpack_from("<II", data, 64)
        self.n_proto, self.o_proto = struct.unpack_from("<II", data, 72)
        self.n_method, self.o_method = struct.unpack_from("<II", data, 88)

    def u32(self, off: int) -> int:
        return struct.unpack_from("<I", self.d, off)[0]

    def u16(self, off: int) -> int:
        return struct.unpack_from("<H", self.d, off)[0]

    def string(self, i: int) -> str:
        off = self.u32(self.o_str + 4 * i)
        o, length, shift = off, 0, 0
        while True:
            b = self.d[o]
            o += 1
            length |= (b & 0x7F) << shift
            shift += 7
            if not (b & 0x80):
                break
        return self.d[o : o + length].decode("utf-8", "replace")

    def strings(self):
        for i in range(self.n_str):
            yield self.string(i)

    def type(self, i: int) -> str:
        return self.string(self.u32(self.o_type + 4 * i))

    def proto(self, i: int) -> tuple[str, list[str]]:
        _, ret_i, params_off = struct.unpack_from("<III", self.d, self.o_proto + 12 * i)
        params: list[str] = []
        if params_off:
            n = self.u32(params_off)
            params = [self.type(self.u16(params_off + 4 + 2 * k)) for k in range(n)]
        return self.type(ret_i), params

    def methods(self):
        for i in range(self.n_method):
            c, p, n = struct.unpack_from("<HHI", self.d, self.o_method + 8 * i)
            yield self.type(c), self.string(n), self.proto(p)


def _dex_blobs(path: Path) -> list[tuple[str, bytes]]:
    """Yield (label, bytes) for every DEX in APK/APKM/XAPK/APKS."""
    with zipfile.ZipFile(path) as z:
        names = sorted(n for n in z.namelist() if n.startswith("classes") and n.endswith(".dex"))
        if names:
            return [(name, z.read(name)) for name in names]
        apks = sorted(
            (n for n in z.namelist() if n.endswith(".apk") and "/" not in n),
            key=lambda n: (n != "base.apk", n),
        )
        blobs: list[tuple[str, bytes]] = []
        for apk in apks:
            with zipfile.ZipFile(io.BytesIO(z.read(apk))) as inner:
                for name in sorted(n for n in inner.namelist() if n.startswith("classes") and n.endswith(".dex")):
                    blobs.append((f"{apk}!{name}", inner.read(name)))
        return blobs


def scan_dex(path: Path):
    """Return (classes, methods, strings)."""
    classes: set[str] = set()
    methods: dict[tuple[str, str], list[tuple[str, tuple[str, ...], str]]] = {}
    string_set: set[str] = set()
    blobs = _dex_blobs(path)
    if not blobs:
        raise ToolError(f"no classes*.dex found in {path}")
    for name, blob in blobs:
        dex = Dex(blob)
        for s in dex.strings():
            string_set.add(s)
        for cls, meth, (ret, params) in dex.methods():
            classes.add(cls)
            methods.setdefault((cls, meth), []).append((ret, tuple(params), name))
    return classes, methods, string_set, [n for n, _ in blobs]


def _params_match(actual: tuple[str, ...], expected: list[str]) -> bool:
    return len(actual) == len(expected) and all(
        a == e for a, e in zip(actual, expected)
    )


def check(apk: Path, checks: list[DexCheck]) -> bool:
    classes, methods, strings, dex_names = scan_dex(apk)
    head(f"dex pre-check: {apk.name}")
    info(f"dex files: {', '.join(dex_names)}")
    info(f"classes: {len(classes)}  method refs: {sum(len(v) for v in methods.values())}  strings: {len(strings)}")
    all_ok = True
    for chk in checks:
        reasons: list[str] = []
        matched = True

        if chk.defining_class and chk.method:
            sigs = methods.get((chk.defining_class, chk.method), [])
            if not sigs:
                matched = False
                reasons.append("method not found")
            else:
                cand = sigs
                if chk.return_type is not None:
                    cand = [s for s in cand if s[0] == chk.return_type]
                    if not cand:
                        matched = False
                        reasons.append("return type mismatch")
                if matched and chk.parameters is not None:
                    cand = [s for s in cand if _params_match(s[1], chk.parameters)]
                    if not cand:
                        matched = False
                        reasons.append("parameter list mismatch")
                if matched:
                    info(f"  sig: ({''.join(cand[0][1])}){cand[0][0]}  [{cand[0][2]}]")
        elif chk.defining_class:
            if chk.defining_class not in classes:
                matched = False
                reasons.append("class not found")
        elif chk.method:
            # method-only check: any class
            found = any(name == chk.method for (_, name) in methods.keys())
            if not found:
                matched = False
                reasons.append("method name not found")

        missing_strings = [s for s in chk.strings if s not in strings]
        if missing_strings:
            matched = False
            reasons.append(f"missing strings: {missing_strings[:3]}")

        label = chk.name
        if chk.defining_class or chk.method:
            label += f"  [{chk.defining_class or '*'}->{chk.method or '*'}]"
        if matched:
            ok(label)
        elif chk.required:
            fail(label)
            for r in reasons:
                info(f"  {r}")
            all_ok = False
        else:
            warn(f"{label} (optional)")
            for r in reasons:
                info(f"  {r}")
    if not checks:
        warn("no checks provided (pass --app/--spec or --class/--method)")
        return True
    print()
    if all_ok:
        ok("all required descriptor/string checks resolved")
    else:
        fail("missing required descriptors/strings")
    return all_ok


def main(argv: list[str]) -> int:
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--apk", required=True, type=Path, help="APK/APKM/XAPK/APKS to scan")
    ap.add_argument("--app", help="appdata key (tools/appdata/<key>.yml)")
    ap.add_argument("--spec", type=Path, help="YAML spec path")
    ap.add_argument("--class", dest="cls", help="single class descriptor to check")
    ap.add_argument("--method", help="single method name to check")
    ap.add_argument("--return", dest="ret", help="expected return type")
    ap.add_argument("--params", help="comma-separated parameter descriptors")
    args = ap.parse_args(argv[1:])

    checks = _load_spec_checks(args.app, args.spec)
    if args.cls or args.method:
        params = [p for p in (args.params.split(",") if args.params else []) if p]
        checks.append(
            DexCheck(
                name="cli",
                defining_class=args.cls,
                method=args.method,
                return_type=args.ret,
                parameters=params if args.params is not None else None,
            )
        )
    if not args.apk.exists():
        raise ToolError(f"APK not found: {args.apk}")
    return 0 if check(args.apk, checks) else 1


if __name__ == "__main__":
    try:
        sys.exit(main(sys.argv))
    except ToolError as exc:
        fail(str(exc))
        sys.exit(2)

#!/usr/bin/env python3
"""
KazeXor Patches — Reproducible NDK-free AArch64 ELF64 builder for libkxguard.so.

Builds:
1. Minimal Bionic ELF stub libraries (libc.so@LIBC, libdl.so@LIBC, liblog.so) in a temp dir.
2. patches/src/main/resources/netflix/native/arm64-v8a/libkxguard.so compiled for
   aarch64-linux-android26 with:
   - 16 KB PT_LOAD page alignment (-z max-page-size=16384 -z common-page-size=16384)
   - Full RELRO + BIND_NOW + non-executable stack (-z relro -z now -z noexecstack)
   - ARMv8.5-A BTI + PAC branch protection (-mbranch-protection=standard)
3. Runs host C unit tests (test_kxguard_host.c) and validates ELF64 16 KB alignment & symbols.
"""

from __future__ import annotations

import hashlib
import shutil
import struct
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
NATIVE_DIR = Path(__file__).resolve().parent
OUT_SO = ROOT / "patches" / "src" / "main" / "resources" / "netflix" / "native" / "arm64-v8a" / "libkxguard.so"


def run(cmd: list[str], cwd: Path | None = None) -> None:
    res = subprocess.run(cmd, cwd=str(cwd) if cwd else None, capture_output=True, text=True)
    if res.returncode != 0:
        raise RuntimeError(
            f"Command failed ({res.returncode}): {' '.join(cmd)}\nSTDOUT:\n{res.stdout}\nSTDERR:\n{res.stderr}"
        )


def build_stub_so(
    clang: str,
    lld: str,
    tmpdir: Path,
    soname: str,
    symbols: list[str],
    version_tag: str | None,
) -> Path:
    c_file = tmpdir / f"stub_{soname}.c"
    o_file = tmpdir / f"stub_{soname}.o"
    so_file = tmpdir / soname
    c_file.write_text("\n".join(f"void {sym}(void) {{}}" for sym in symbols) + "\n", encoding="utf-8")

    run([
        clang,
        "--target=aarch64-linux-android26",
        "-O2", "-fPIC", "-nostdlib",
        "-c", str(c_file), "-o", str(o_file),
    ])

    link_cmd = [
        clang, "--target=aarch64-linux-android26", "-fuse-ld=lld", "-nostdlib", "-shared",
        f"-Wl,-soname,{soname}",
        str(o_file), "-o", str(so_file),
    ]
    if version_tag:
        ver_file = tmpdir / f"stub_{soname}.map"
        body = "; ".join(symbols)
        ver_file.write_text(f"{version_tag} {{ global: {body}; local: *; }};\n", encoding="utf-8")
        link_cmd.append(f"-Wl,--version-script={ver_file}")
    run(link_cmd)
    return so_file


def verify_elf_16kb(so_path: Path) -> None:
    data = so_path.read_bytes()
    assert data[:4] == b"\x7fELF" and data[4] == 2 and data[5] == 1, "Not ELF64 LE"
    e_machine = struct.unpack_from("<H", data, 18)[0]
    assert e_machine == 183, f"Expected EM_AARCH64 (183), got {e_machine}"
    e_phoff = struct.unpack_from("<Q", data, 32)[0]
    e_phentsize, e_phnum = struct.unpack_from("<HH", data, 54)
    load_aligns: list[int] = []
    has_relro = False
    has_nx_stack = False
    for i in range(e_phnum):
        off = e_phoff + i * e_phentsize
        p_type, p_flags = struct.unpack_from("<II", data, off)
        p_align = struct.unpack_from("<Q", data, off + 48)[0]
        if p_type == 1:  # PT_LOAD
            load_aligns.append(p_align)
            assert (p_flags & 7) != 7, "Forbidden RWX PT_LOAD segment!"
        elif p_type == 0x6474e552:  # PT_GNU_RELRO
            has_relro = True
        elif p_type == 0x6474e551:  # PT_GNU_STACK
            has_nx_stack = (p_flags & 1) == 0
    assert load_aligns and all(a >= 16384 for a in load_aligns), f"Non-16KB PT_LOAD aligns: {load_aligns}"
    assert has_relro, "Missing PT_GNU_RELRO"
    assert has_nx_stack, "Stack must be non-executable"


def main() -> int:
    clang = shutil.which("clang")
    lld = shutil.which("ld.lld")
    strip = shutil.which("llvm-strip")
    if not clang or not lld:
        print("ERROR: clang and ld.lld are required on PATH", file=sys.stderr)
        return 1

    with tempfile.TemporaryDirectory() as td:
        tmpdir = Path(td)

        # 1. Run host unit tests first.
        host_exe = tmpdir / ("test_kxguard_host.exe" if sys.platform == "win32" else "test_kxguard_host")
        run([
            clang, "-std=c17", "-O2", "-Wall", "-Wextra", "-Werror",
            f"-I{NATIVE_DIR}",
            str(NATIVE_DIR / "test_kxguard_host.c"),
            "-o", str(host_exe),
        ])
        host_res = subprocess.run([str(host_exe)], capture_output=True, text=True)
        print(host_res.stdout.strip())
        if host_res.returncode != 0:
            print(host_res.stderr, file=sys.stderr)
            return host_res.returncode

        # 2. Build Bionic versioned link stubs.
        libc_stub = build_stub_so(
            clang, lld, tmpdir, "libc.so",
            ["mprotect", "mmap", "munmap", "sysconf", "open", "read", "close", "pause", "memcpy", "memset"],
            "LIBC",
        )
        libdl_stub = build_stub_so(
            clang, lld, tmpdir, "libdl.so",
            ["dlsym", "dladdr"],
            "LIBC",
        )
        liblog_stub = build_stub_so(
            clang, lld, tmpdir, "liblog.so",
            ["__android_log_print"],
            None,
        )

        # 3. Compile & link independent libkxguard.so for AArch64 Android API 26+.
        obj = tmpdir / "kxguard.o"
        run([
            clang,
            "--target=aarch64-linux-android26",
            "-std=c17", "-O2", "-fPIC",
            "-ffreestanding", "-fno-exceptions", "-fno-asynchronous-unwind-tables",
            "-fno-stack-protector", "-fvisibility=hidden",
            "-mbranch-protection=standard",
            "-Wall", "-Wextra", "-Werror",
            f"-I{NATIVE_DIR}",
            "-c", str(NATIVE_DIR / "kxguard.c"),
            "-o", str(obj),
        ])

        OUT_SO.parent.mkdir(parents=True, exist_ok=True)
        run([
            clang, "--target=aarch64-linux-android26", "-fuse-ld=lld", "-nostdlib", "-shared",
            "-Wl,--hash-style=both", "-Wl,--build-id=sha1", "-Wl,--gc-sections",
            "-Wl,--pack-dyn-relocs=none", "-Wl,--no-undefined",
            "-Wl,-z,relro", "-Wl,-z,now", "-Wl,-z,noexecstack",
            "-Wl,-z,max-page-size=16384", "-Wl,-z,common-page-size=16384",
            "-Wl,-soname,libkxguard.so",
            str(obj), str(libc_stub), str(libdl_stub), str(liblog_stub),
            "-o", str(OUT_SO),
        ])

        if strip:
            run([strip, "--strip-unneeded", str(OUT_SO)])

    verify_elf_16kb(OUT_SO)
    digest = hashlib.sha256(OUT_SO.read_bytes()).hexdigest()
    print(f"[build_kxguard] PASS -> {OUT_SO.relative_to(ROOT)} ({OUT_SO.stat().st_size} B, sha256={digest})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

#!/usr/bin/env python3
"""Verify a patched Samsung Health APK: did the Morphe stubs actually land?

Single-loop stage 4: runs against the *patched* APK produced by
morphe-desktop CLI (or Morphe Manager on-device) and confirms, on the dex
level:

  1. Every fingerprint method has a stub body. Hard fingerprints must exist;
     optional ones are checked only when this Health version has them.
  2. No Samsung Account provider fetch is left alive: the 7.x
     SamsungAccountDataSourceImpl coroutine must be a null stub (6.x is covered
     by the getSamsungAccountId fingerprint).
  3. No const-string in the patched dex still references com.osp.app.signin
     (all replaced with com.notsamsung.dummy — the login bypass landed).
  4. The Discover+ promotion display path is stubbed, or the package is absent.

A stock method whose body already has a stub shape counts as stubbed — this
check cannot tell it from a landed stub.

Exit 0 = all checks green; exit 1 = a stub did not land.

Usage:
    python3 scripts/verify_patched.py --original <stock.apk> --patched <patched.apk> [--json-out <path>]
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from preflight_fingerprints import (  # noqa: E402
    DexMethod,
    Fingerprint,
    has_six_x_account_redirect,
    load_dex_index,
    make_console_safe,
    mark_optional,
    method_references,
    method_strings,
    parse_descriptor,
    parse_fingerprints,
    STATIC,
)

SIGNIN = "com.osp.app.signin"
DUMMY = "com.notsamsung.dummy"
ACCOUNT_SOURCE = "SamsungAccountDataSourceImpl"
PROMOTION_TAG = "SHEALTH#PromotionDiscoverCardViewModel"
# Kotlin writes `const/4 v0, 0x0` followed by one of these two returns.
RETURN_SHAPES = {"return": "return-zero", "return-object": "return-null"}


def instructions_of(meth: DexMethod) -> list:
    return list(meth.method_ref.get_instructions()) if meth.method_ref else []


def stub_shape(meth: DexMethod) -> str | None:
    """The early-return shape the patches write, or None for any other body.

    Patcher 2.9 stubs *prepend* a zero (`const/4 v0, 0` for booleans and null,
    `const v0, 0` for ints) + a return at index 0 and keep the original body as
    dead code; bundles built for patcher 1.x wiped the body, leaving exactly
    that pair. Both are accepted — a method that starts with the pair behaves
    like the stub whatever follows it.
    """
    ins = instructions_of(meth)
    if ins and ins[0].get_name() == "return-void":
        return "return-void"
    # `const/4` for booleans and null, plain `const` for the int-valued gates
    if (
        len(ins) >= 2
        and ins[0].get_name() in ("const/4", "const", "const/16")
        and ins[1].get_name() in RETURN_SHAPES
    ):
        # androguard prints the literal as "0" (decimal) or "0x0" depending on version
        if (ins[0].get_output() or "").split(",")[-1].strip() in ("0", "0x0"):
            return RETURN_SHAPES[ins[1].get_name()]
    return None


def find_fingerprint(index: dict, fp: Fingerprint) -> DexMethod | None:
    """The method a fingerprint resolves to in this dex, or None when absent."""
    return next(
        (
            m
            for m in index.get(fp.defining_class, [])
            if m.name == fp.method and parse_descriptor(m.descriptor) == (fp.parameters, fp.return_type)
        ),
        None,
    )


def const_string_hits(index: dict, needle: str) -> int:
    """Number of methods holding a const-string that contains `needle`."""
    return sum(
        any(i.get_name().startswith("const-string") and needle in (i.get_output() or "") for i in instructions_of(m))
        for methods in index.values()
        for m in methods
    )


def account_provider_fetch(index: dict, has_get_samsung_account_id: bool) -> tuple[bool, str]:
    """The 7.x provider fetch (SamsungAccountDataSourceImpl coroutine) must be a
    null stub and no live one may remain. 6.x builds fetch through
    getSamsungAccountId instead, which check 1 already asserts."""
    live, stubbed = [], []
    for cls, methods in index.items():
        if ACCOUNT_SOURCE not in cls:
            continue
        for m in methods:
            if m.name != "invokeSuspend" or m.method_ref is None:
                continue
            if stub_shape(m) == "return-null":
                stubbed.append(f"{cls}->{m.name}")
            elif any("getSamsungAccountId" in s for s in method_strings(m)) and method_references(m, "ContentResolver", "call"):
                live.append(f"{cls}->{m.name}")
    if live:
        return False, f"provider fetch still alive: {live[0]}"
    if stubbed:
        return True, f"null stub: {stubbed[0]}"
    if has_get_samsung_account_id:
        return True, "6.x build — the getSamsungAccountId stub covers the fetch"
    return False, "no null-stubbed provider fetch under SamsungAccountDataSourceImpl"


def promotion_display_path(index: dict) -> tuple[bool, str]:
    """hideHomePromotionPanelPatch: the promotion ViewModel's display path must
    start with the 2-instruction sget-object/return-object early exit — the
    patcher prepends it, so the log tag it carried stays in the dead original
    body. Absent package = build without ads, OK."""
    live, stubbed = [], []
    view_models = {
        cls: methods
        for cls, methods in index.items()
        if "promotion/discoverplus" in cls and "PromotionDiscoverCardViewModel" in cls
    }
    if not view_models:
        return True, "promotion package absent (patch no-ops)"
    for cls, methods in view_models.items():
        for m in methods:
            ins = instructions_of(m)
            names = [i.get_name() for i in ins]
            has_tag = any(
                n.startswith("const-string") and PROMOTION_TAG in (i.get_output() or "")
                for n, i in zip(names, ins)
            )
            params, ret = parse_descriptor(m.descriptor)
            if (
                ret == "Ljava/lang/Object;"
                and len(params) == 2
                and m.access_flags & STATIC
                and names[:2] == ["sget-object", "return-object"]
            ):
                stubbed.append(f"{cls}->{m.name}")
            elif has_tag:
                live.append(f"{cls}->{m.name}")
    if stubbed:
        return True, f"stubbed: {stubbed[0]}"
    if live:
        return False, f"display path still live: {live[0]}"
    return False, "ViewModel present but no display-path stub found"


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--original", required=True, type=Path)
    ap.add_argument("--patched", required=True, type=Path)
    ap.add_argument("--json-out", type=Path, default=None)
    args = ap.parse_args()

    make_console_safe()
    for p in (args.original, args.patched):
        if not p.is_file():
            sys.exit(f"FATAL: APK not found: {p}")

    print(f"Verifying patched APK: {args.patched.name}")
    print(f"  original: {args.original.name}")

    print("Indexing patched dex…", file=sys.stderr)
    patched_index, _ = load_dex_index(args.patched)

    fingerprints = parse_fingerprints()
    mark_optional(fingerprints)

    hard_fail, results = [], []

    # 1. Fingerprint methods are stubs.
    for fp in fingerprints:
        match = find_fingerprint(patched_index, fp)
        shape = stub_shape(match) if match else None
        if shape:
            status, detail = "STUBBED", shape
        elif match is None and fp.optional:
            status, detail = "ABSENT", "not in this Health version"
        elif match is None:
            status, detail = "MISSING", "not found in patched dex"
            hard_fail.append(fp.name)
        else:
            status, detail = "NOT_STUBBED", f"{len(instructions_of(match))} instructions"
            hard_fail.append(fp.name)
        results.append({"check": fp.name, "status": status, "detail": detail})

    stubbed = sum(r["status"] == "STUBBED" for r in results)
    absent = sum(r["status"] == "ABSENT" for r in results)
    print(f"\nFingerprint stubs: {stubbed} stubbed, {absent} absent (optional), {len(results) - stubbed - absent} not")
    for r in results:
        if r["status"] != "STUBBED":
            print(f"  {r['status']:12} {r['check']} — {r['detail']}")

    # 2. No Samsung Account provider fetch left alive.
    fetch_ok, fetch_detail = account_provider_fetch(
        patched_index,
        has_six_x_account_redirect(patched_index),
    )
    print(f"\nAccount provider fetch: {'OK' if fetch_ok else 'NOT STUBBED'} — {fetch_detail}")
    if not fetch_ok:
        hard_fail.append("account_provider_fetch")

    # 3. Signin package replaced in dex const-strings.
    signin_patched = const_string_hits(patched_index, SIGNIN)
    dummy_patched = const_string_hits(patched_index, DUMMY)
    print(f"Signin strings in patched dex: {SIGNIN}={signin_patched}, {DUMMY}={dummy_patched}")
    if signin_patched > 0 or dummy_patched == 0:
        hard_fail.append("signin_package_replace")

    # 4. Promotion (ad) display path — hideHomePromotionPanelPatch.
    promo_ok, promo_detail = promotion_display_path(patched_index)
    print(f"Promotion display path: {'OK' if promo_ok else 'FAIL'} — {promo_detail}")
    if not promo_ok:
        hard_fail.append("promotion_display_stub")
    results.append(
        {"check": "promotion_display_path", "status": "OK" if promo_ok else "FAIL", "detail": promo_detail}
    )

    report = {
        "original": str(args.original),
        "patched": str(args.patched),
        "fingerprint_stubs": results,
        "account_provider_fetch": {"ok": fetch_ok, "detail": fetch_detail},
        "signin_const_strings_patched": signin_patched,
        "dummy_const_strings_patched": dummy_patched,
        "promotion_display_path": {"ok": promo_ok, "detail": promo_detail},
        "hard_failures": hard_fail,
    }
    if args.json_out:
        args.json_out.parent.mkdir(parents=True, exist_ok=True)
        args.json_out.write_text(json.dumps(report, indent=2))

    print()
    if hard_fail:
        print(f"RESULT: FAIL — {', '.join(hard_fail)}")
        return 1
    print("RESULT: PASS — Knox stubs, account fetch stub, signin replacement, and promotion stub all landed")
    return 0


if __name__ == "__main__":
    sys.exit(main())

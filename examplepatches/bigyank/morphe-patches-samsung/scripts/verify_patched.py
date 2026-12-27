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
  5. The Samsung Analytics collector host is null-routed to *.invalid and the
     eligible DiagMon writers start with a prepended return-void (or their
     anchors are absent).
  6. Every sharing-gate method's device-maker check reads Samsung (or the
     sharing log-line anchor is absent).
  7. The browser sign-in's redirect receiver brings the waiting sign-in
     screen back to the front after handing it the result (or the build has
     no browser sign-in hand-off).

A stock method whose body already has a stub shape counts as stubbed — this
check cannot tell it from a landed stub.

Exit 0 = all checks green; exit 1 = a stub did not land.

Usage:
    python3 scripts/verify_patched.py --original <stock.apk> --patched <patched.apk> [--json-out <path>]
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from preflight_fingerprints import (  # noqa: E402
    DexMethod,
    Fingerprint,
    FUNCTION1_INVOKE,
    RESPONSE_ACTIVITY,
    SIGNIN_ACTIVITY,
    has_six_x_account_redirect,
    load_dex_index,
    make_console_safe,
    mark_optional,
    method_references,
    method_strings,
    parse_descriptor,
    parse_fingerprints,
    registers,
    registers_before_ref,
    STATIC,
)

SIGNIN = "com.osp.app.signin"
DUMMY = "com.notsamsung.dummy"
ACCOUNT_SOURCE = "SamsungAccountDataSourceImpl"
PROMOTION_TAG = "SHEALTH#PromotionDiscoverCardViewModel"
# Kotlin writes `const/4 v0, 0x0` followed by one of these two returns.
RETURN_SHAPES = {"return": "return-zero", "return-object": "return-null"}
# DiagnosticsPatch.kt anchors.
ATLAS_HOST = "di.atlas.samsung.com"
DEAD_SUFFIX = ".invalid"
DIAGMON_AUTHORITY = "com.sec.android.log.diagmonagent"
# HealthSharingPatch.kt anchors.
SHARE_LOG = "isHealthSharingAvailable: Not Samsung Device"
BUILD_MANUFACTURER = "Landroid/os/Build;->MANUFACTURER"
# SignInReturnPatch.kt: the block it injects after the redirect receiver's
# callback dispatch — (opcode, text the rendering must contain). androguard
# separates parameters with ", ".
RETURN_FLAGS = 0x64000000  # FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP
REFRONT_BLOCK = [
    ("instance-of", None),  # the function's base class, which declares the accessor
    ("if-eqz", None),
    ("invoke-virtual", "()Ljava/lang/Object;"),  # the accessor for the bound sign-in screen
    ("move-result-object", None),
    ("instance-of", SIGNIN_ACTIVITY),
    ("if-eqz", None),
    ("new-instance", "Landroid/content/Intent;"),
    ("const-class", SIGNIN_ACTIVITY),
    ("invoke-direct", f"Landroid/content/Intent;-><init>(Landroid/content/Context; Ljava/lang/Class;)V"),
    ("const/high16", None),
    ("invoke-virtual", "Landroid/content/Intent;->addFlags(I)"),
    ("invoke-virtual", "Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V"),
    ("invoke-virtual", "->finish()V"),  # the block's own finish — the stock one follows
    ("return-void", None),
]
FINISH = ("invoke-virtual", "->finish()V")
RETURN = ("return-void", None)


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


def string_value(ins) -> str | None:
    """The string a const-string instruction loads, unquoted.

    androguard renders `v2, "https://…"`; the tests' fakes render `"…"`.
    """
    out = ins.get_output() or ""
    start, end = out.find('"'), out.rfind('"')
    if start == -1 or end <= start:
        return None
    return out[start + 1 : end]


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


def host_is_null_routed(value: str) -> bool:
    """True when every occurrence of the SA host in `value` carries the dead
    suffix — the patch rewrites the *host*, so a path may follow it
    (`https://dls.di.atlas.samsung.com.invalid/v3/sdk/stream`)."""
    return ATLAS_HOST not in value.replace(ATLAS_HOST + DEAD_SUFFIX, "")


def atlas_null_routed(index: dict) -> tuple[bool, str]:
    """disableSamsungDiagnosticsPatch: every const-string carrying the SA
    collector host must have it null-routed to the reserved .invalid TLD, so
    uploads fail DNS. A method carrying both a routed and a live host counts as
    live. Absent anchor = build without the SA SDK, OK."""
    live, routed = [], []
    for cls, methods in index.items():
        for m in methods:
            values = [
                v
                for v in (string_value(i) for i in instructions_of(m) if i.get_name().startswith("const-string"))
                if v and ATLAS_HOST in v
            ]
            if not values:
                continue
            who = f"{cls}->{m.name}"
            (routed if all(host_is_null_routed(v) for v in values) else live).append(who)
    if live:
        return False, f"SA collector still reachable: {live[0]}"
    if routed:
        return True, f"null-routed in {len(routed)} methods"
    return True, "SA collector anchor absent (patch no-ops)"


def diagmon_writers_stubbed(index: dict) -> tuple[bool, str]:
    """disableSamsungDiagnosticsPatch: void methods referencing the DiagMon
    authority must start with the prepended return-void. Non-void methods and
    constructors/initializers are exempt by design (a return inside <init>
    before the superclass call is a VerifyError). Absent anchor = OK."""
    live, stubbed, found_authority = [], [], False
    for cls, methods in index.items():
        for m in methods:
            if not any(DIAGMON_AUTHORITY in s for s in method_strings(m)):
                continue
            found_authority = True
            _, ret = parse_descriptor(m.descriptor)
            if ret != "V" or m.name in ("<init>", "<clinit>"):
                continue
            if stub_shape(m) == "return-void":
                stubbed.append(f"{cls}->{m.name}")
            else:
                live.append(f"{cls}->{m.name}")
    if live:
        return False, f"DiagMon writer still live: {live[0]}"
    if stubbed:
        return True, f"stubbed: {stubbed[0]}"
    if found_authority:
        return True, "authority present but no eligible void writers"
    return True, "DiagMon anchor absent (patch no-ops)"


def maker_check_methods(index: dict) -> set[tuple[str, str]]:
    """The app-wide device-maker checks: static `()Z` methods reading
    Build.MANUFACTURER and comparing against exactly "samsung" — the shape
    HealthSharingPatch leaves untouched but rewrites the results of."""
    makers = set()
    for cls, methods in index.items():
        for m in methods:
            if m.descriptor != "()Z" or not m.access_flags & STATIC or m.method_ref is None:
                continue
            ins_list = instructions_of(m)
            if not any(i.get_name() == "sget-object" and BUILD_MANUFACTURER in (i.get_output() or "") for i in ins_list):
                continue
            if any(
                string_value(i) == "samsung"
                for i in ins_list
                if i.get_name().startswith("const-string")
            ):
                makers.add((cls, m.name))
    return makers


def _static_callee(out: str) -> tuple[str, str] | None:
    """The (class, name) an invoke-static call refers to. Handles androguard's
    `{ v0 }, Lcls;->name(...)` rendering and bare `Lcls;->name(...)` fakes."""
    ref = out.split("}, ")[-1].strip()
    if "->" not in ref:
        return None
    cls, rest = ref.split("->", 1)
    return cls, rest.split("(", 1)[0]


def health_sharing_forced(index: dict) -> tuple[bool, str]:
    """enableHealthDataSharingPatch: in every method carrying the sharing log
    line, each call to a maker check must be followed by `const/16 vN, 0x1`
    (the forced result) instead of a move-result. Absent log line = build
    without the sharing checks, OK."""
    gates = [
        (cls, m)
        for cls, methods in index.items()
        for m in methods
        if any(SHARE_LOG in s for s in method_strings(m))
    ]
    if not gates:
        return True, "no sharing checks (patch no-ops)"
    makers = maker_check_methods(index)
    live, forced, call_sites = 0, 0, 0
    for cls, m in gates:
        ins_list = instructions_of(m)
        for i, ins in enumerate(ins_list):
            if not ins.get_name().startswith("invoke-static"):
                continue
            callee = _static_callee(ins.get_output() or "")
            if callee not in makers:
                continue
            call_sites += 1
            nxt = ins_list[i + 1] if i + 1 < len(ins_list) else None
            # androguard prints the literal as "1" (decimal) or "0x1" depending on version
            literal = (nxt.get_output() or "").split(",")[-1].strip() if nxt is not None else ""
            if nxt is not None and nxt.get_name() == "const/16" and literal in ("1", "0x1"):
                forced += 1
            else:
                live += 1
    if live:
        return False, f"{live} maker check result(s) still live"
    if forced:
        return True, f"forced ({forced} maker results read Samsung)"
    if call_sites:
        return False, "sharing gates found but maker checks were neither live nor forced"
    return False, f"sharing gates present but no maker check call sites found ({len(makers)} maker methods)"


def _literal(out: str) -> int | None:
    """The numeric literal of a const rendering: decimal (`1677721600`) or hex (`0x64000000`)."""
    token = out.split(",")[-1].strip()
    try:
        return int(token, 16) if token.lower().startswith(("0x", "-0x")) else int(token)
    except ValueError:
        return None


def _branch_offset(out: str) -> int | None:
    """The relative code-unit offset of an `if` rendering (`+0012h`), or None."""
    m = re.search(r"([+-]?)([0-9a-f]+)h\s*$", out)
    return (-1 if m.group(1) == "-" else 1) * int(m.group(2), 16) if m else None


def _matches(ins, want) -> bool:
    name, needle = want
    return ins.get_name() == name and (not needle or needle in (ins.get_output() or ""))


def _regs(out: str, invoke: bool) -> list[int]:
    return registers(out) if invoke else registers_before_ref(out)


def signin_return_refront(index: dict) -> tuple[bool, str]:
    """returnToAppAfterWebSignInPatch: after the redirect receiver's callback
    dispatch must sit the injected block that brings the sign-in screen back to
    the front, then the stock finish(). Checked: opcodes in order; each
    register keeps one category (ints in one, references in the others) and
    the roles line up; CLEAR_TOP | SINGLE_TOP; and the three branches land
    where they must (both skips on the block's own finish, the stock
    no-callback skip on the stock finish). A build without the browser
    sign-in hand-off is OK: the patch no-ops there."""
    on_create = next(
        (
            m
            for m in index.get(RESPONSE_ACTIVITY, [])
            if m.name == "onCreate" and m.descriptor == "(Landroid/os/Bundle;)V"
        ),
        None,
    )
    ins_list = instructions_of(on_create) if on_create else []
    dispatch = next(
        (
            i
            for i, ins in enumerate(ins_list)
            if ins.get_name() == "invoke-interface" and FUNCTION1_INVOKE in (ins.get_output() or "")
        ),
        None,
    )
    if dispatch is None:
        return True, "no browser sign-in hand-off (patch no-ops)"

    names = [i.get_name() for i in ins_list]
    outs = [i.get_output() or "" for i in ins_list]
    start, own_finish, stock_finish = dispatch + 1, dispatch + 1 + 12, dispatch + 1 + 14
    if (
        len(ins_list) < stock_finish + 2
        or names[stock_finish] != FINISH[0]
        or FINISH[1] not in outs[stock_finish]
        or names[stock_finish + 1] != RETURN[0]
    ):
        return False, "the redirect receiver still only finishes after the callback"
    block = ins_list[start:stock_finish]
    for k, want in enumerate(REFRONT_BLOCK):
        if not _matches(block[k], want):
            return False, f"the re-front block differs at instruction {k} ({names[start + k]})"

    def one(k: int, invoke: bool, position: int = 0) -> int:
        return _regs(outs[start + k], invoke)[position]

    accessor_out = outs[start + 2].split(", ", 1)[-1]
    function = registers(outs[dispatch])[0]
    int_register = one(0, False)  # instance-of destination
    reference_roles = {function, one(2, True), one(3, False), one(4, False, 1), one(7, False)}
    int_roles = {int_register, one(1, False), one(4, False), one(5, False), one(9, False), one(10, True, 1)}
    owner = registers(outs[stock_finish])[0]
    intent = one(6, False)
    owner_roles = {owner, one(8, True, 1), one(11, True), one(12, True)}
    intent_roles = {intent, one(8, True), one(10, True), one(11, True, 1)}
    if len(reference_roles) != 1 or len(int_roles) != 1 or len(owner_roles) != 1 or len(intent_roles) != 1:
        return False, "the re-front block's registers do not keep their roles"
    if len({next(iter(reference_roles)), next(iter(int_roles)), next(iter(owner_roles)), next(iter(intent_roles))}) != 4:
        return False, "the re-front block's register roles overlap"
    if _literal(outs[start + 9]) != RETURN_FLAGS:
        return False, "the re-front flags are not CLEAR_TOP | SINGLE_TOP"

    # Where the branches land. Real dex carries instruction lengths; the tests'
    # fakes do not and skip this part.
    lengths = [getattr(ins, "get_length", lambda: None)() for ins in ins_list]
    if all(isinstance(n, int) for n in lengths):
        offsets = [sum(lengths[:i]) // 2 for i in range(len(ins_list))]
        for k in (1, 5):  # both skips → the block's own finish
            rel = _branch_offset(outs[start + k])
            if rel is None or offsets[start + k] + rel != offsets[own_finish]:
                return False, "a skip in the re-front block does not jump to the block's finish()"
        stock_skips = [
            i
            for i in range(dispatch)
            if names[i] == "if-eqz"
            and (rel := _branch_offset(outs[i])) is not None
            and offsets[i] + rel == offsets[stock_finish]
        ]
        if not stock_skips:
            return False, "the stock no-callback skip no longer lands on the stock finish()"
    return True, f"re-front block in place ({accessor_out})"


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

    # 5. Diagnostics — disableSamsungDiagnosticsPatch.
    atlas_ok, atlas_detail = atlas_null_routed(patched_index)
    diag_ok, diag_detail = diagmon_writers_stubbed(patched_index)
    diagnostics_ok = atlas_ok and diag_ok
    diagnostics_detail = f"SA: {atlas_detail}; DiagMon: {diag_detail}"
    print(f"Samsung diagnostics: {'OK' if diagnostics_ok else 'FAIL'} — {diagnostics_detail}")
    if not diagnostics_ok:
        hard_fail.append("diagnostics_null_route")
    results.append(
        {"check": "diagnostics_null_route", "status": "OK" if diagnostics_ok else "FAIL", "detail": diagnostics_detail}
    )

    # 6. Health sharing maker checks — enableHealthDataSharingPatch.
    share_ok, share_detail = health_sharing_forced(patched_index)
    print(f"Health sharing: {'OK' if share_ok else 'FAIL'} — {share_detail}")
    if not share_ok:
        hard_fail.append("health_sharing_forced")
    results.append(
        {"check": "health_sharing_forced", "status": "OK" if share_ok else "FAIL", "detail": share_detail}
    )

    # 7. Sign-in return — returnToAppAfterWebSignInPatch.
    return_ok, return_detail = signin_return_refront(patched_index)
    print(f"Sign-in return: {'OK' if return_ok else 'FAIL'} — {return_detail}")
    if not return_ok:
        hard_fail.append("signin_return_refront")
    results.append(
        {"check": "signin_return_refront", "status": "OK" if return_ok else "FAIL", "detail": return_detail}
    )

    report = {
        "original": str(args.original),
        "patched": str(args.patched),
        "fingerprint_stubs": results,
        "account_provider_fetch": {"ok": fetch_ok, "detail": fetch_detail},
        "signin_const_strings_patched": signin_patched,
        "dummy_const_strings_patched": dummy_patched,
        "promotion_display_path": {"ok": promo_ok, "detail": promo_detail},
        "diagnostics_null_route": {"ok": diagnostics_ok, "sa": atlas_detail, "diagmon": diag_detail},
        "health_sharing_forced": {"ok": share_ok, "detail": share_detail},
        "signin_return_refront": {"ok": return_ok, "detail": return_detail},
        "hard_failures": hard_fail,
    }
    if args.json_out:
        args.json_out.parent.mkdir(parents=True, exist_ok=True)
        args.json_out.write_text(json.dumps(report, indent=2))

    print()
    if hard_fail:
        print(f"RESULT: FAIL — {', '.join(hard_fail)}")
        return 1
    print("RESULT: PASS — Knox stubs, account fetch stub, signin replacement, promotion stub,")
    print("          diagnostics null-route, health sharing checks, and sign-in return all landed")
    return 0


if __name__ == "__main__":
    sys.exit(main())

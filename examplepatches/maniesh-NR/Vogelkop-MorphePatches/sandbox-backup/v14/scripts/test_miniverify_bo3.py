#!/usr/bin/env python3
"""Regression test for the bo3 VerifyError class (Issue #4 / PT.1/PT.3 history).

This test does NOT need an Android device, the Opera APK, baksmali, or any
Morphe tooling. It builds three tiny synthetic smali classes that model the
exact register-type-flow defect that killed v11/v12/v13, and asserts that
`miniverify.py` reproduces ART's verdict on each:

  1. bo3_stock.smali   — the unpatched form (consts + invoke present).
                         miniverify must PASS (ART accepts stock bo3).
  2. bo3_broken.smali  — the v11-v13 PT.1/PT.3 form: the const redefinition
                         of v7 is DELETED, so v7 carries the prologue's
                         `Lng;` reference into the range-invoke that expects
                         an int. miniverify must REJECT with the same
                         register/expected-type fields as ART's VerifyError.
  3. bo3_fixed.smali   — the v14 verifier-safe form: the const is KEPT as a
                         dead store and ONLY the invoke line is removed.
                         miniverify must PASS (type state is stock-identical
                         at every program point).

The test is a static, host-only gate. It guards against any future patch
that reintroduces the "delete a const definition that a downstream consumer
relies on for its register category" defect — the class of bug that every
prior structural audit missed because those audits checked anchor presence,
register allocation widths and branch targets, but NOT register type flow
across a linear path.

Run:  python3 test_miniverify_bo3.py
Exit 0 = all three verdicts match ART; non-zero = regression.
"""
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
MINIVERIFY = os.path.join(HERE, "miniverify.py")

# A minimal smali class header. miniverify only needs .class/.super/.method/
# .registers/.end method; offset markers (#@<hex>) are optional (used only for
# error-message offsets) so we omit them and rely on the type-flow analysis.
_HEADER = """.class public Lbo3;
.super Ljava/lang/Object;

.method public invoke(Ljava/lang/Object;)Ljava/lang/Object;
    .registers 8

    sget-object v7, Lng;->a:Lng;
"""

# The range-invoke that consumes v7 as an int (the 0x1D2 site in real bo3).
# Descriptor: Ln6j;->c(Ln6j;IIIILjava/util/List;I)V — v7 maps to the last I.
_INVOKE = "    invoke-static/range {v1 .. v7}, Ln6j;->c(Ln6j;IIIILjava/util/List;I)V\n"
# return-object v0: v0 is never assigned (UNK), which miniverify treats as
# lenient for a REF consumer. Using p1 would collide with v7 (p1 == v7 under
# .registers 8 + 2 param slots), which would conflate the return-type check
# with the invoke-arg check we actually want to isolate.
_RETURN = "    return-object v0\n.end method\n"

# The const that redefines v7 from the prologue's `Lng;` reference to an int.
# This is the line PT.1/PT.3 deleted in v11-v13 (the root cause) and that v14
# keeps as a dead store (the fix).
_CONST_V7 = "    const/16 v7, 0x38\n"

STOCK = _HEADER + _CONST_V7 + _INVOKE + _RETURN
BROKEN = _HEADER + _INVOKE + _RETURN          # const deleted -> v7 stays REF ng
FIXED = _HEADER + _CONST_V7 + _RETURN          # invoke deleted, const kept (dead store)


def _run_miniverify(smali_text):
    """Write smali_text to a temp tree, run miniverify, return (rc, stdout)."""
    tree = tempfile.mkdtemp(prefix="mv_tree_")
    path = os.path.join(tree, "bo3.smali")
    with open(path, "w", encoding="utf-8") as f:
        f.write(smali_text)
    r = subprocess.run(
        [sys.executable, MINIVERIFY, "--tree", tree, path],
        capture_output=True, text=True,
    )
    return r.returncode, (r.stdout + r.stderr)


def main():
    failures = []

    # 1. stock form — must PASS
    rc, out = _run_miniverify(STOCK)
    if rc == 0:
        print("PASS  bo3_stock   -> miniverify accepts (matches ART)")
    else:
        failures.append("bo3_stock: expected PASS, miniverify REJECT (regression)")
        print("FAIL  bo3_stock   -> miniverify REJECT (expected PASS)")
        print("      output:", out.strip().replace("\n", "\n      "))

    # 2. broken form — must REJECT, and the message must cite v7 + Reference
    #    + the int-category expectation (miniverify prints "expected I" for an
    #    invoke-arg category mismatch, not the t_str name "Integer").
    rc, out = _run_miniverify(BROKEN)
    if rc != 0 and "v7" in out and "Reference" in out and "expected I" in out:
        print("PASS  bo3_broken  -> miniverify REJECT (v7 Reference vs I, matches ART)")
    elif rc != 0:
        failures.append("bo3_broken: miniverify REJECTED but message lacks expected fields")
        print("FAIL  bo3_broken  -> REJECTED but message missing v7/Reference/Integer")
        print("      output:", out.strip().replace("\n", "\n      "))
    else:
        failures.append("bo3_broken: expected REJECT, miniverify PASS (REGRESSION — the gate would ship the v12 defect)")
        print("FAIL  bo3_broken  -> miniverify PASS (expected REJECT — REGRESSION)")

    # 3. fixed form — must PASS
    rc, out = _run_miniverify(FIXED)
    if rc == 0:
        print("PASS  bo3_fixed   -> miniverify accepts (verifier-safe, matches v14)")
    else:
        failures.append("bo3_fixed: expected PASS, miniverify REJECT (regression)")
        print("FAIL  bo3_fixed   -> miniverify REJECT (expected PASS)")
        print("      output:", out.strip().replace("\n", "\n      "))

    if failures:
        print("\n" + str(len(failures)) + " regression(s):")
        for f in failures:
            print("  -", f)
        sys.exit(1)
    print("\nAll 3 verdicts match ART. bo3 register-type regression gate GREEN.")
    sys.exit(0)


if __name__ == "__main__":
    main()

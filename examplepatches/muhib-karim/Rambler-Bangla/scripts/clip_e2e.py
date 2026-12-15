#!/usr/bin/env python3
"""Clipboard pinned-clip reorder end-to-end check (emulator only).

Flow: open a text field, copy three clips, pin all three, then verify:
  1. hold still -> stock Pin/Delete menu appears
  2. hold + move to another row -> menu closes, pinned order changes
  3. close and reopen clipboard -> new pinned order persists
  4. no FATAL/ANR/ART errors in logcat
Exit codes: 0 pass, 1 assertion failed, 2 could not drive UI.
"""
import os
import pathlib
import sys
import time

_HERE = str(pathlib.Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

import orb_e2e as _e2e  # noqa: E402
from orb_e2e import (  # noqa: E402
    ART_ERROR_RE,
    ART_SCOPE_RE,
    adb,
    find_node as find,
    parse_nodes as nodes,
    scan_logcat_errors,
    sh,
)

PKG = os.environ.get("PACKAGE_NAME", "com.aidev2024.ramblerbangla")
OUT = "clip-artifacts"
STEP = [0]
RESULTS = {}
CLIPS = ["alphaclip", "bravoclip", "charlieclip"]


def log(*args):
    _e2e.log(*args, out_dir=OUT)


def snap(name):
    return _e2e.snap(name, out_dir=OUT, step_ref=STEP)


def tap(x, y):
    _e2e.tap(x, y, wait=1.0)


def hold(x, y, secs, to=None, steps=8):
    tx, ty = to or (x, y)
    _e2e.radial_wheel_gesture(x, y, tx, ty, hold_secs=secs, steps=steps, step_sleep=0.08, end_sleep=0.4)
    time.sleep(1.2)


def fail(code, why):
    log("RESULT FAIL:", why)
    RESULTS["failure"] = why
    finish(code)


def finish(code):
    _e2e.finish_run(
        code, out_dir=OUT, results=RESULTS, pkg=PKG,
        notice_title="clipboard-e2e results", log_tag="RamblerClip", log_filter=" RamblerClip: ",
    )


def ime_nodes():
    return [n for n in nodes(snap("ime")) if n["pkg"] == PKG]


def open_field():
    return _e2e.open_text_field(pkg=PKG, out_dir=OUT, step_ref=STEP)


def open_clipboard(field):
    tap(field["cx"], field["cy"])
    time.sleep(1.0)
    ns = ime_nodes()
    if not ns:
        fail(2, "IME window not visible in UI dump")
    if find(ns, r"^hide clipboard$", pkg=PKG):
        return ns
    clip = find(ns, r"^clipboard$", pkg=PKG)
    if not clip and (more := find(ns, r"open features menu", pkg=PKG)):
        tap(more["cx"], more["cy"])
        clip = find(ime_nodes(), r"^clipboard$", pkg=PKG)
    if not clip:
        fail(2, "clipboard entry point not found")
    tap(clip["cx"], clip["cy"])
    return ime_nodes()


def pinned_order(ns=None):
    ns = ns if ns is not None else ime_nodes()
    hits = [n for n in ns if n["pkg"] == PKG and (n["text"] in CLIPS or n["desc"] in CLIPS)]
    hits.sort(key=lambda n: (n["b"][1] // 40, n["b"][0]))
    return list(dict.fromkeys(n["text"] if n["text"] in CLIPS else n["desc"] for n in hits))


def main():
    os.makedirs(OUT, exist_ok=True)
    if not _e2e.wait_and_enable_ime(PKG):
        fail(2, "IME not registered")
    field = open_field() or fail(2, "no text field found")

    ns = open_clipboard(field)
    if (on := find(ns, r"^turn on clipboard$", ("text",), PKG) or find(ns, r"turn on clipboard", pkg=PKG)):
        tap(on["cx"], on["cy"])
        RESULTS["clipboard_enabled_by_driver"] = True
        ns = ime_nodes()
    if (hide := find(ns, r"^hide clipboard$", pkg=PKG)):
        tap(hide["cx"], hide["cy"])

    for c in CLIPS:
        adb("shell input text " + c)
        time.sleep(0.5)
        adb("shell input keycombination 113 29")  # ctrl+A
        time.sleep(0.4)
        adb("shell input keycombination 113 52")  # ctrl+X
        time.sleep(1.5)
    snap("after-seed")

    ns = open_clipboard(field)
    if find(ns, r"turn on clipboard", pkg=PKG):
        fail(2, "clipboard still off after enabling")
    present = [c for c in CLIPS if find(ns, f"^{c}$", pkg=PKG)]
    RESULTS["clips_seen"] = present
    if len(present) < 3:
        fail(2, "not all seeded clips visible in clipboard")

    for c in CLIPS:
        n = find(ime_nodes(), f"^{c}$", pkg=PKG) or fail(2, "clip not found before pinning: " + c)
        hold(n["cx"], n["cy"], 1.2)
        m = find(ime_nodes(), r"^pin$", pkg=PKG) or fail(2, "Pin menu item not found for " + c)
        tap(m["cx"], m["cy"])

    order = pinned_order()
    RESULTS["pinned_order_initial"] = order
    if len(order) != 3:
        fail(2, "expected 3 pinned clips, saw %r" % order)

    # Check 1: hold still shows stock menu, then dismiss scrim.
    n = find(ime_nodes(), f"^{order[0]}$", pkg=PKG) or fail(2, "pinned clip not found: " + order[0])
    hold(n["cx"], n["cy"], 1.2)
    RESULTS["hold_still_menu"] = bool(find(ime_nodes(), r"^(unpin|delete)$", pkg=PKG))
    if not RESULTS["hold_still_menu"]:
        fail(1, "hold-still did not show stock menu")
    if (scrim := find(ime_nodes(), r"hide detailed information", pkg=PKG)):
        tap(scrim["b"][0] + 200, scrim["b"][3] - 150)
    if find(ime_nodes(), r"^(unpin|delete)$", pkg=PKG):
        fail(2, "could not dismiss stock menu after hold-still")

    # Check 2: hold + move first pinned clip onto last pinned clip.
    ns = ime_nodes()
    a, z = find(ns, f"^{order[0]}$", pkg=PKG), find(ns, f"^{order[-1]}$", pkg=PKG)
    if not a or not z:
        fail(2, "pinned clips not visible before drag")
    hold(a["cx"], a["cy"], 0.9, to=(z["cx"], z["cy"] + 5), steps=12)
    ns = ime_nodes()
    RESULTS["menu_after_drag"] = bool(find(ns, r"^(unpin|delete)$", pkg=PKG))
    RESULTS["pinned_order_after_drag"] = new = pinned_order(ns)
    if RESULTS["menu_after_drag"]:
        fail(1, "stock menu stayed open after hold+move")
    if new == order or sorted(new) != sorted(order):
        fail(1, "order did not change after drag: %r -> %r" % (order, new))

    # Check 3: persistence across close/reopen.
    adb("shell input keyevent 4")
    time.sleep(1.5)
    open_clipboard(field)
    RESULTS["pinned_order_after_reopen"] = again = pinned_order()
    if again != new:
        fail(1, "order not persisted: %r -> %r" % (new, again))
    log("RESULT PASS")
    finish(0)


if __name__ == "__main__":
    try:
        main()
    except SystemExit:
        raise
    except Exception as exc:
        import traceback
        log("DRIVER EXCEPTION", traceback.format_exc())
        RESULTS["failure"] = "driver exception: %r" % exc
        finish(2)

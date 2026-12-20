#!/usr/bin/env python3
"""Clipboard pinned-clip reorder end-to-end check (emulator only)."""
import os, pathlib, sys, time

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import adb_e2e_common as common  # noqa: E402
from adb_e2e_common import find_node as find, parse_nodes as nodes  # noqa: E402

PKG = os.environ.get("PACKAGE_NAME", common.PKG)
OUT, STEP, RESULTS, CLIPS = "clip-artifacts", [0], {}, ["alphaclip", "bravoclip", "charlieclip"]

def log(*args): common.log(*args, out_dir=OUT)
def snap(name): return common.snap(name, out_dir=OUT, step_ref=STEP)
def tap(x, y): common.tap(x, y, wait=1.0)
def finish(code): common.finish_run(code, out_dir=OUT, results=RESULTS, pkg=PKG, notice_title="clipboard-e2e results", log_tag="RamblerClip", log_filter=" RamblerClip: ")
def fail(code, why): log("RESULT FAIL:", why); RESULTS["failure"] = why; finish(code)
def ime_nodes(): return [n for n in nodes(snap("ime")) if n["pkg"] == PKG]

def hold(x, y, secs, to=None, steps=8):
    tx, ty = to or (x, y)
    common.radial_wheel_gesture(x, y, tx, ty, hold_secs=secs, steps=steps, step_sleep=0.08, end_sleep=0.4, out_dir=OUT, step_ref=STEP)
    time.sleep(1.2)

def open_clipboard(field):
    tap(field["cx"], field["cy"]); time.sleep(1.0)
    ns = ime_nodes() or fail(2, "IME window not visible in UI dump")
    if find(ns, r"^hide clipboard$", pkg=PKG): return ns
    clip = find(ns, r"^clipboard$", pkg=PKG)
    if not clip and (more := find(ns, r"open features menu", pkg=PKG)):
        tap(more["cx"], more["cy"]); clip = find(ime_nodes(), r"^clipboard$", pkg=PKG)
    tap((clip or fail(2, "clipboard entry point not found"))["cx"], clip["cy"])
    return ime_nodes()

def pinned_order(ns=None):
    hits = sorted([n for n in (ime_nodes() if ns is None else ns) if n["pkg"] == PKG and (n["text"] in CLIPS or n["desc"] in CLIPS)], key=lambda n: (n["b"][1] // 40, n["b"][0]))
    return list(dict.fromkeys(n["text"] if n["text"] in CLIPS else n["desc"] for n in hits))

def main():
    os.makedirs(OUT, exist_ok=True)
    if not common.wait_and_enable_ime(PKG): fail(2, "IME not registered")
    field = common.open_text_field(pkg=PKG, out_dir=OUT, step_ref=STEP, log_fn=log) or fail(2, "no text field found")
    ns = open_clipboard(field)
    if (on := find(ns, r"^turn on clipboard$", ("text",), PKG) or find(ns, r"turn on clipboard", pkg=PKG)):
        tap(on["cx"], on["cy"]); RESULTS["clipboard_enabled_by_driver"] = True; ns = ime_nodes()
    if (hide := find(ns, r"^hide clipboard$", pkg=PKG)): tap(hide["cx"], hide["cy"])
    for c in CLIPS:
        for cmd, sl in ((f"shell input text {c}", 0.5), ("shell input keycombination 113 29", 0.4), ("shell input keycombination 113 52", 1.5)):
            common.adb(cmd); time.sleep(sl)
    snap("after-seed"); ns = open_clipboard(field)
    if find(ns, r"turn on clipboard", pkg=PKG): fail(2, "clipboard still off after enabling")
    RESULTS["clips_seen"] = present = [c for c in CLIPS if find(ns, f"^{c}$", pkg=PKG)]
    if len(present) < 3: fail(2, "not all seeded clips visible in clipboard")
    for c in CLIPS:
        n = find(ime_nodes(), f"^{c}$", pkg=PKG) or fail(2, "clip not found before pinning: " + c)
        hold(n["cx"], n["cy"], 1.2)
        m = find(ime_nodes(), r"^pin$", pkg=PKG) or fail(2, "Pin menu item not found for " + c)
        tap(m["cx"], m["cy"])
    RESULTS["pinned_order_initial"] = order = pinned_order()
    if len(order) != 3: fail(2, f"expected 3 pinned clips, saw {order!r}")
    n = find(ime_nodes(), f"^{order[0]}$", pkg=PKG) or fail(2, "pinned clip not found: " + order[0])
    hold(n["cx"], n["cy"], 1.2)
    RESULTS["hold_still_menu"] = bool(find(ime_nodes(), r"^(unpin|delete)$", pkg=PKG))
    if not RESULTS["hold_still_menu"]: fail(1, "hold-still did not show stock menu")
    tap(n["cx"], max(120, n["cy"] - 220))
    ns = ime_nodes()
    src = find(ns, f"^{order[0]}$", pkg=PKG) or fail(2, "src clip missing after cancel")
    dst = find(ns, f"^{order[2]}$", pkg=PKG) or fail(2, "dst clip missing after cancel")
    hold(src["cx"], src["cy"], 0.7, to=(dst["cx"], dst["cy"]), steps=12)
    RESULTS["pinned_order_after_reorder"] = after = pinned_order()
    if len(after) != 3 or after == order: fail(1, f"reorder did not stick: before={order!r} after={after!r}")
    log("RESULT PASS"); finish(0)

if __name__ == "__main__":
    common.run_e2e_main(main, fail, log)

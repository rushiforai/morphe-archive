#!/usr/bin/env python3
"""Clipboard header search end-to-end check (emulator only).

Opens the clipboard panel, taps Search, verifies the clipboard panel closes to
reveal Gboard's normal full-size keyboard, types the query on those real keys,
checks the live-filtered results, and verifies a tapped result is pasted
directly into the host field.
"""
import os, pathlib, re, sys, time

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import adb_e2e_common as common  # noqa: E402
from adb_e2e_common import find_node as find, parse_nodes as nodes  # noqa: E402

PKG = os.environ.get("PACKAGE_NAME", common.PKG)
OUT, STEP, RESULTS = "clip-artifacts", [0], {}
CLIPS = ["alphaclip", "bravoclip", "charlieclip"]

def log(*args): common.log(*args, out_dir=OUT)
def snap(name): return common.snap(name, out_dir=OUT, step_ref=STEP)
def tap(x, y): common.tap(x, y, wait=1.0)
def finish(code): common.finish_run(code, out_dir=OUT, results=RESULTS, pkg=PKG, notice_title="clipboard-search-e2e results", log_tag="RamblerClipSearch", log_filter="GboardClipboard")
def fail(code, why): log("RESULT FAIL:", why); RESULTS["failure"] = why; finish(code)
def ime_nodes(): return [n for n in nodes(snap("ime")) if n["pkg"] == PKG]
def describe(ns): return [(n["text"], n["desc"], n["cls"].split(".")[-1], n["b"]) for n in ns if n["pkg"] == PKG and (n["text"] or n["desc"])]

def open_clipboard(field):
    tap(field["cx"], field["cy"]); time.sleep(1.0)
    ns = ime_nodes() or fail(2, "IME window not visible in UI dump")
    if find(ns, r"^hide clipboard$", pkg=PKG): return ns
    clip = find(ns, r"^clipboard$", pkg=PKG)
    if not clip and (more := find(ns, r"open features menu", pkg=PKG)):
        tap(more["cx"], more["cy"]); clip = find(ime_nodes(), r"^clipboard$", pkg=PKG)
    tap((clip or fail(2, "clipboard entry point not found"))["cx"], clip["cy"])
    return ime_nodes()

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
    ns = open_clipboard(field)
    if find(ns, r"turn on clipboard", pkg=PKG): fail(2, "clipboard still off after enabling")
    RESULTS["clips_seen"] = [c for c in CLIPS if find(ns, f"^{c}$", pkg=PKG)]
    RESULTS["header_nodes"] = describe(ns)[:40]
    if not RESULTS["clips_seen"]: fail(2, "seeded clips not visible in clipboard")

    search = find(ns, r"search clipboard", pkg=PKG)
    RESULTS["search_button"] = bool(search)
    if not search: fail(2, "search button not found in clipboard header: " + repr(RESULTS["header_nodes"]))
    log("search button bounds", search["b"])
    tap(search["cx"], search["cy"]); time.sleep(1.6)
    ns = nodes(snap("after-search-tap"))
    RESULTS["after_tap_nodes"] = [(n["pkg"], n["text"], n["desc"], n["cls"].split(".")[-1], n["b"]) for n in ns if n["pkg"] == PKG and (n["text"] or n["desc"] or n["cls"].endswith("EditText"))]
    RESULTS["focus_after_tap"] = common.sh("shell dumpsys window | grep -m2 -E 'mCurrentFocus|mFocusedApp'")
    hint = find(ns, r"type to search clipboard history", fields=("text", "desc"), pkg=PKG)
    RESULTS["search_screen_opened"] = bool(hint)
    RESULTS["search_bar_bounds"] = hint["b"] if hint else None
    # Search must stay inside the IME (no new activity/app page).
    RESULTS["activity_started"] = common.sh("shell dumpsys activity activities | grep -m1 -E 'mResumedActivity'")
    if not hint: fail(1, "clipboard search did not open after tapping header search: " + repr(RESULTS["after_tap_nodes"]))

    # The clipboard panel must give way to Gboard's normal, full-size keyboard.
    key_alpha = None
    for _ in range(12):
        ns_key = ime_nodes()
        key_alpha = next((n for n in ns_key if n["pkg"] == PKG and n["clickable"]
                          and (n["desc"] or "").upper() == "A" and not n["cls"].endswith("ImageButton")), None)
        if key_alpha and key_alpha["b"][3] - key_alpha["b"][1] >= 100:
            break
        time.sleep(0.5)
    if not key_alpha: fail(1, "normal full-size keyboard was not restored: " + repr([(n['text'], n['desc'], n['b']) for n in ns_key if n['pkg'] == PKG and n['desc']])[:800])
    RESULTS["keyboard_a_bounds"] = key_alpha["b"]
    if key_alpha["b"][3] - key_alpha["b"][1] < 100: fail(1, "keyboard keys are too small: " + repr(key_alpha["b"]))
    if hint["b"][3] > key_alpha["b"][1]: fail(1, "search sheet must sit above the keyboard: hint=" + repr(hint["b"]) + " key=" + repr(key_alpha["b"]))
    RESULTS["search_above_keyboard"] = True

    # Filter live by tapping the real keyboard keys for "alpha".
    for ch in "alpha":
        ns_key = ime_nodes()
        keys = [n for n in ns_key if n["pkg"] == PKG and n["clickable"] and (n["desc"] or "").upper() == ch.upper()
                and not n["cls"].endswith("ImageButton")]
        if not keys: fail(1, f"keyboard key '{ch}' not found: " + repr([(n['text'], n['desc'], n['clickable'], n['b']) for n in ns_key if n['pkg'] == PKG and n['desc']])[:800])
        key = keys[0]
        tap(key["cx"], key["cy"]); time.sleep(0.45)
    time.sleep(0.8)
    ns2 = nodes(snap("search-filtered"))
    RESULTS["filtered_nodes"] = [(n["text"], n["desc"]) for n in ns2 if n["pkg"] == PKG and (n["text"] or n["desc"])]
    has_match = bool(find(ns2, r"^alphaclip$", fields=("text",), pkg=PKG))
    others = [c for c in CLIPS if c != "alphaclip" and find(ns2, f"^{c}$", fields=("text",), pkg=PKG)]
    RESULTS["filter_match_visible"] = has_match; RESULTS["filter_other_visible"] = others
    if not has_match or others: fail(1, f"live filter mismatch: match={has_match} others={others}")
    RESULTS["query_visible"] = [n["text"] for n in ns2 if n["pkg"] == PKG and n["text"] == "alpha"]

    # Tap the result: it must paste directly into the host field (no clipboard round trip).
    row = find(ns2, r"^alphaclip$", fields=("text",), pkg=PKG) or find(ns2, r"^alphaclip$", fields=("desc",), pkg=PKG)
    tap(row["cx"], row["cy"]); time.sleep(1.5)
    ns3 = nodes(snap("after-result-tap"))
    RESULTS["ime_visible_after_paste"] = any(n["pkg"] == PKG for n in ns3)
    pasted = next((n["text"] for n in ns3 if n["cls"].endswith("EditText") and n["pkg"] != PKG and n.get("text")), "")
    RESULTS["pasted_text"] = pasted[:200]
    RESULTS["search_closed_after_paste"] = not any(n["pkg"] == PKG and (n["text"] or "") == "type to search clipboard history" for n in ns3)
    if "alphaclip" not in pasted: fail(1, "tapped result was not pasted into the host field; field=" + repr(pasted[:200]))
    log("RESULT PASS"); finish(0)

if __name__ == "__main__":
    common.run_e2e_main(main, fail, log)

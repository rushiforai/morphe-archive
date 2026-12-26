#!/usr/bin/env python3
"""Clipboard header search end-to-end check (emulator only).

Opens the clipboard panel, taps the Search button in the header, verifies the
search screen opens, filters live while typing, and copies a tapped result back
to the clipboard.
"""
import os, pathlib, sys, time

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
    tap(search["cx"], search["cy"]); time.sleep(2.0)
    ns = nodes(snap("after-search-tap"))
    RESULTS["after_tap_nodes"] = [(n["pkg"], n["text"], n["desc"], n["cls"].split(".")[-1], n["b"]) for n in ns if n["pkg"] == PKG and (n["text"] or n["desc"] or n["cls"].endswith("EditText"))]
    RESULTS["focus_after_tap"] = common.sh("shell dumpsys window | grep -m2 -E 'mCurrentFocus|mFocusedApp'")
    query = next((n for n in ns if n["pkg"] == PKG and n["cls"].endswith("EditText")), None) or find(ns, r"type to search clipboard history", fields=("text", "desc"), pkg=PKG) or find(ns, r"^search clipboard$", fields=("text",), pkg=PKG)
    RESULTS["search_screen_opened"] = bool(query)
    if not query: fail(1, "search screen did not open after tapping header search: " + repr(RESULTS["after_tap_nodes"]))

    # Filter live: type a query and verify only the matching clip remains.
    tap(query["cx"], query["cy"]); time.sleep(0.6)
    common.adb("shell input text alpha"); time.sleep(1.5)
    ns2 = nodes(snap("search-filtered"))
    RESULTS["filtered_nodes"] = [(n["text"], n["desc"]) for n in ns2 if n["pkg"] == PKG and (n["text"] or n["desc"])]
    has_match = bool(find(ns2, r"^alphaclip$", pkg=PKG))
    others = [c for c in CLIPS if c != "alphaclip" and find(ns2, f"^{c}$", pkg=PKG)]
    RESULTS["filter_match_visible"] = has_match; RESULTS["filter_other_visible"] = others
    if not has_match or others: fail(1, f"live filter mismatch: match={has_match} others={others}")

    # Tap the result: it must copy and return to the app.
    row = find(ns2, r"^alphaclip$", pkg=PKG)
    tap(row["cx"], row["cy"]); time.sleep(1.5)
    ns3 = nodes(snap("after-result-tap"))
    ime_back = any(n["pkg"] == PKG for n in ns3)
    RESULTS["ime_visible_after_copy"] = ime_back
    # Confirm the tap copied the result: paste it back into the app field.
    field2 = find(ns3, r"^first name$", fields=("text",), pkg=None) or next((n for n in ns3 if n["cls"].endswith("EditText") and n["pkg"] != PKG), None)
    if field2: tap(field2["cx"], field2["cy"])
    common.adb("shell input keycombination 113 50"); time.sleep(1.2)  # Ctrl+V paste
    ns4 = nodes(snap("after-paste"))
    pasted = next((n["text"] for n in ns4 if n["cls"].endswith("EditText") and n["pkg"] != PKG and n.get("text")), "")
    RESULTS["pasted_text"] = pasted[:200]
    if "alphaclip" not in pasted: fail(1, "tapped result was not copied to the clipboard; pasted=" + repr(pasted[:200]))
    log("RESULT PASS"); finish(0)

if __name__ == "__main__":
    common.run_e2e_main(main, fail, log)

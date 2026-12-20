#!/usr/bin/env python3
"""Live Android 15 KVM emulator E2E verification for Bangla (Bangladesh) Akkhor layout."""
import os, re, sys, time, xml.etree.ElementTree as ET

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adb_e2e_common as common  # noqa: E402
import orb_e2e  # noqa: E402

PKG = os.environ.get("GBOARD_PKG", orb_e2e.PKG)
OUT = os.environ.get("AKKHOR_E2E_OUT", "akkhor-artifacts")
orb_e2e.OUT, orb_e2e.PKG, RESULTS = OUT, PKG, {}

AKKHOR_LABEL_RE, BANGLA_STOCK_LABEL_RE = re.compile(r"^(Akkhor|অক্ষর)$", re.I), re.compile(r"^(Bangla|বাংলা)$")
PAGE1_CONSONANTS = ("ধ", "থ", "র", "ত", "প", "আ", "স", "দ", "গ", "জ", "ক", "ল", "ই", "উ", "য", "ষ", "চ", "ভ", "ব", "ন", "ম", "এ", "ও")
PAGE2_CONSONANTS = ("ঢ", "ঠ", "ট", "ঞ", "ফ", "ঋ", "অ", "শ", "ড", "ঘ", "হ", "ঝ", "খ", "ৎ", "ঈ", "ঊ", "ঙ", "ছ", "ণ", "ঐ", "ঔ")

def _log(*args): common.log(*args, out_dir=OUT)
def _snap(name): xml = common.snap(name, out_dir=OUT, step_ref=orb_e2e.STEP); return xml, orb_e2e.parse_nodes(xml)
def _snap_ns(name, anr_prefix=None): return common.dismiss_system_dialogs(_snap(name)[1], prefix=anr_prefix or name, snap_fn=lambda an: _snap(an)[1])
def _finish(code): common.finish_run(code, out_dir=OUT, results=RESULTS, pkg=PKG, notice_title="akkhor-e2e results", log_tag="RamblerAkkhor", log_filter="AndroidRuntime")
def _fail(code, why): _log("RESULT FAIL:", why); RESULTS["failure"] = why; _finish(code)
def _check(key, cond, msg, code=1): RESULTS[key] = bool(cond); cond or _fail(code, msg)
def _res_suffix(node): return (node.get("res") or "").split("/")[-1]
def collect_visible_chars(ns, candidates, pkg=PKG): return [ch for ch in candidates if common.find_node(ns, f"^{re.escape(ch)}$", ("desc", "text"), pkg)]
def find_key_node(ns, ch, pkg=PKG): return common.find_node(ns, f"^{re.escape(ch)}$", ("desc", "text"), pkg)

def parse_layout_card_states(xml, screen_w=1080):
    if not xml or "<hierarchy" not in xml: return None, None
    xml = xml[xml.index("<"):]
    if (end := xml.rfind(">")) < 0: return None, None
    root = ET.fromstring(xml[: end + 1])
    parent_of = {c: p for p in root.iter() for c in p}
    bof = lambda el: tuple(map(int, b)) if len(b := re.findall(r"-?\d+", el.get("bounds", ""))) == 4 else None
    def find_card(pat):
        for el in root.iter("node"):
            lbl = (el.get("text") or el.get("content-desc") or "").strip()
            if not lbl or not pat.search(lbl) or not (b := bof(el)): continue
            card = cur = el
            for _ in range(5):
                if (p := parent_of.get(cur)) is None or p.tag != "node" or not (pb := bof(p)) or (pb[2] - pb[0]) >= int(screen_w * 0.72): break
                card = cur = p
            checked, selected = any(n.get("checked") == "true" for n in card.iter("node")), any(n.get("selected") == "true" for n in card.iter("node"))
            return {"label": lbl, "checked": checked, "selected": selected, "active": checked or selected,
                    "b": b, "card_b": bof(card) or b, "cx": (b[0] + b[2]) // 2, "cy": (b[1] + b[3]) // 2}
        return None
    return find_card(AKKHOR_LABEL_RE), find_card(BANGLA_STOCK_LABEL_RE)

def find_shift_node(ns, pkg=PKG):
    if (n := common.find_node(ns, r"key_pos_shift", ("res",), pkg)): return n
    if (n := common.find_node(ns, r"^(shift|caps\s*lock)$|\bshift\b", ("desc", "text"), pkg)) and n["cy"] > 800: return n
    if (b01 := find_key_node(ns, "য", pkg) or find_key_node(ns, "।", pkg) or find_key_node(ns, "ঙ", pkg)):
        return {"cx": max(20, b01["b"][0] - max(45, b01["w"] // 2)), "cy": b01["cy"], "fallback": True}
    return None

def verify_akkhor_settings_and_enable():
    _, _, err = common.open_gboard_bangla_layouts(PKG, _snap_ns, prefix="settings")
    if err: _fail(1 if "Bangla" in err else 2, err)
    xml, _ = _snap("01_bangla_layouts_default"); sw, sh = common.get_screen_size()
    akkhor_card, bangla_card = parse_layout_card_states(xml, screen_w=sw)
    for attempt in range(3):
        if akkhor_card: break
        sy = bangla_card["cy"] if bangla_card else int(sh * 0.28)
        common.fast_drag(int(sw * 0.85), sy, int(sw * 0.15), sy, duration_ms=300, wait=1.0)
        akkhor_card, ba = parse_layout_card_states(_snap(f"01_bangla_layouts_default_scroll_{attempt}")[0], screen_w=sw)
        bangla_card = bangla_card or ba
    _check("akkhor_option_present", akkhor_card is not None, "Akkhor layout option missing under Bangla (Bangladesh)")
    RESULTS["akkhor_default_active"], RESULTS["bangla_default_active"] = akkhor_card["active"], (bangla_card["active"] if bangla_card else None)
    _check("akkhor_unchecked_by_default", not akkhor_card["active"], f"Akkhor layout MUST be unchecked by default, got {akkhor_card}")
    common.tap(akkhor_card["cx"], akkhor_card["cy"], wait=1.0)
    xml_en, ns_en = _snap("02_akkhor_enabled")
    akkhor_after, _ = parse_layout_card_states(xml_en, screen_w=sw)
    _check("akkhor_toggled_on", akkhor_after is not None and akkhor_after["active"], f"Tapping Akkhor card did not select/check it: {akkhor_after}")
    done = common.find_node(ns_en, r"^Done$", ("text", "desc")) or _fail(1, "Done button missing on layout picker")
    common.tap(done["cx"], done["cy"], wait=1.5); _snap_ns("settings-languages-after")

def is_akkhor_page1(ns, pkg=PKG):
    if any((not pkg or n["pkg"] == pkg) and _res_suffix(n) in ("F01", "E01") for n in ns): return False
    exp = {"D01": "ধ", "D02": "থ", "D11": "আ"}
    if sum(1 for rid, ch in exp.items() if any((not pkg or n["pkg"] == pkg) and _res_suffix(n) == rid and ch in ((n.get("desc") or "") + (n.get("text") or "")) for n in ns)) == len(exp):
        return True
    if any((not pkg or n["pkg"] == pkg) and _res_suffix(n) in exp for n in ns) or find_shift_node(ns, pkg=pkg) is None: return False
    vis = collect_visible_chars(ns, PAGE1_CONSONANTS, pkg=pkg)
    return all(ch in vis for ch in ("ধ", "থ", "আ", "এ", "ও", "ক", "ল", "ম")) and not collect_visible_chars(ns, ("ঢ", "ঠ", "ট", "খ", "ঙ"), pkg=pkg)

def dismiss_gboard_promos(ns, label_prefix="promo"):
    for attempt in range(2):
        has_kb = any((not PKG or n["pkg"] == PKG) and _res_suffix(n) in ("key_pos_space", "D01") for n in ns)
        no_thanks = common.find_node(ns, r"^No thanks$", ("text", "desc"), PKG)
        if not common.find_node(ns, r"Just speak naturally", ("text", "desc"), PKG) and not (no_thanks and not has_kb): break
        btn = no_thanks or common.find_node(ns, r"^Close$", ("text", "desc"), PKG)
        common.tap(btn["cx"], btn["cy"], wait=1.0) if btn else common.press_back(1.0)
        ns = _snap_ns(f"{label_prefix}-{attempt}")
    return ns

def switch_to_akkhor_keyboard():
    sw, sh = common.get_screen_size(); ns = dismiss_gboard_promos(_snap_ns("kb-initial"), "kb-promo")
    if is_akkhor_page1(ns): return ns
    for idx in range(6):
        lb = common.find_node(ns, r"key_pos_switch_to_next_language", ("res",), PKG) or common.find_node(ns, r"switch to next language|next language", ("desc",), PKG)
        if not lb: break
        common.tap(lb["cx"], lb["cy"], wait=1.1)
        if is_akkhor_page1(ns := dismiss_gboard_promos(_snap_ns(f"cycle-lang-{idx}"), f"cycle-promo-{idx}")): return ns
    space = next((n for n in ns if n["pkg"] == PKG and n["cy"] > int(sh * 0.78) and n["w"] >= int(sw * 0.22) and any(k in (n["res"] + " " + n["desc"]).lower() for k in ("space", "english", "bangla", "বাংলা"))), None)
    if space:
        common.adb(f"shell input swipe {space['cx']} {space['cy']} {space['cx']} {space['cy']} 900"); time.sleep(1.2)
        nsp = _snap_ns("subtype-picker")
        if (item := common.find_node(nsp, r"Akkhor|অক্ষর")):
            common.tap(item["cx"], item["cy"], wait=1.5); return dismiss_gboard_promos(_snap_ns("after-subtype-pick"), "after-subtype-promo")
        if common.find_node(dismiss_gboard_promos(nsp, "picker-promo"), r"Change keyboard|Choose input method|English"): common.press_back(0.8)
        ns = dismiss_gboard_promos(_snap_ns("after-picker-back"), "after-picker-promo")
    return ns

def main():
    os.makedirs(OUT, exist_ok=True)
    if not common.wait_and_enable_ime(PKG): _fail(2, f"IME {PKG} not registered")
    verify_akkhor_settings_and_enable()
    field = common.open_text_field(pkg=PKG, out_dir=OUT, step_ref=orb_e2e.STEP, log_fn=_log) or _fail(2, "No EditText field found")
    field_res = field["res"]; switch_to_akkhor_keyboard(); _, ns = _snap("03_akkhor_page1")
    RESULTS["page1_visible_consonants"] = p1 = collect_visible_chars(ns, PAGE1_CONSONANTS)
    _check("akkhor_page1_rendered", is_akkhor_page1(ns) and all(ch in p1 for ch in ("ধ", "থ", "ক", "ল", "ম", "ব", "আ", "এ", "ও")), f"Akkhor Page 1 keys missing (found {p1})")
    for ch in ("ক", "ল", "ম"):
        kn = find_key_node(ns, ch) or _fail(1, f"Page 1 key {ch!r} node not found")
        common.tap(kn["cx"], kn["cy"], wait=0.45)
    time.sleep(0.5); ns = _snap_ns("03b_after_type_kolom")
    RESULTS["typed_page1_text"] = tp1 = common.read_first_edit_text(ns, field_res, PKG)
    _check("akkhor_page1_typing_kolom", "কলম" in tp1, f"Expected 'কলম' in EditText, got {tp1!r}")
    shift = find_shift_node(ns) or _fail(1, "Shift key not found on Akkhor Page 1")
    common.tap(shift["cx"], shift["cy"], wait=0.8); _, ns_p2 = _snap("04_akkhor_page2_shifted")
    RESULTS["page2_visible_consonants"] = p2 = collect_visible_chars(ns_p2, PAGE2_CONSONANTS)
    _check("akkhor_page2_rendered", all(ch in p2 for ch in ("ঢ", "ঠ", "অ", "খ", "ঙ", "ঐ", "ঔ")), f"Akkhor Page 2 shifted keys missing (found {p2})")
    ko = find_key_node(ns_p2, "অ") or _fail(1, "Page 2 key 'অ' node not found")
    common.tap(ko["cx"], ko["cy"], wait=0.7); _, ns_after = _snap("05_akkhor_after_shifted_char")
    RESULTS["typed_after_shifted_char"] = ta = common.read_first_edit_text(ns_after, field_res, PKG)
    _check("akkhor_shifted_char_typed", "কলমঅ" in ta, f"Expected 'কলমঅ' in EditText, got {ta!r}")
    p1r = collect_visible_chars(ns_after, PAGE1_CONSONANTS)
    _check("akkhor_auto_unshift", is_akkhor_page1(ns_after) and all(ch in p1r for ch in ("ধ", "থ", "ক", "ব")), f"Keyboard did not auto-unshift to Page 1 (found {p1r})")
    s2 = find_shift_node(ns_after) or shift
    common.adb(f"shell 'input tap {s2['cx']} {s2['cy']}; sleep 0.08; input tap {s2['cx']} {s2['cy']}'"); time.sleep(0.8)
    _, ns_lock = _snap("06_akkhor_shift_lock")
    RESULTS["shift_lock_visible_consonants"] = p2l = collect_visible_chars(ns_lock, PAGE2_CONSONANTS)
    _check("akkhor_shift_lock", all(ch in p2l for ch in ("ঢ", "অ", "খ", "ঙ")), f"Shift lock did not show Page 2 keys (found {p2l})")
    _log("RESULT PASS"); _finish(0)

if __name__ == "__main__":
    common.run_e2e_main(main, _fail, _log)

#!/usr/bin/env python3
"""Live Android 15 KVM emulator E2E verification for Bangla (Bangladesh) Akkhor layout."""
import json
import os
import re
import sys
import time
import xml.etree.ElementTree as ET

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import orb_e2e  # noqa: E402

PKG = os.environ.get("GBOARD_PKG", orb_e2e.PKG)
OUT = os.environ.get("AKKHOR_E2E_OUT", "akkhor-artifacts")
orb_e2e.OUT = OUT
orb_e2e.PKG = PKG

RESULTS = {}

AKKHOR_LABEL_RE = re.compile(r"^(Akkhor|অক্ষর)$", re.IGNORECASE)
BANGLA_STOCK_LABEL_RE = re.compile(r"^(Bangla|বাংলা)$")
PAGE1_CONSONANTS = ("ধ", "থ", "র", "ত", "প", "আ", "স", "দ", "গ", "জ", "ক", "ল", "ই", "উ", "য", "ষ", "চ", "ভ", "ব", "ন", "ম", "এ", "ও")
PAGE2_CONSONANTS = ("ঢ", "ঠ", "ট", "ঞ", "ফ", "ঋ", "অ", "শ", "ড", "ঘ", "হ", "ঝ", "খ", "ৎ", "ঈ", "ঊ", "ঙ", "ছ", "ণ", "ঐ", "ঔ")


def _log(*args):
    orb_e2e.log(*args, out_dir=OUT)


def _snap(name):
    xml = orb_e2e.snap(name, out_dir=OUT)
    return xml, orb_e2e.parse_nodes(xml)


def _snap_ns(name, anr_prefix=None):
    _, ns = _snap(name)
    for idx in range(4):
        btn = orb_e2e.find_system_anr_action(ns)
        if not btn:
            break
        _log("dismissing system dialog:", btn["text"])
        orb_e2e.tap(btn["cx"], btn["cy"], wait=1.5)
        _, ns = _snap(f"{anr_prefix or name}-{idx}")
    return ns


def _finish(code):
    orb_e2e.finish_run(
        code,
        out_dir=OUT,
        results=RESULTS,
        pkg=PKG,
        notice_title="akkhor-e2e results",
        log_tag="RamblerAkkhor",
        log_filter="AndroidRuntime",
    )


def _fail(code, why):
    _log("RESULT FAIL:", why)
    RESULTS["failure"] = why
    _finish(code)


def _check(key, cond, msg, code=1):
    RESULTS[key] = bool(cond)
    if not cond:
        _fail(code, msg)


def parse_layout_card_states(xml, screen_w=1080):
    """Inspect Gboard horizontal layout picker XML and return (akkhor_card, bangla_card) metadata.

    Each entry is None or dict(label, checked, selected, active, cx, cy, bounds).
    Walks up to the compact horizontal card subtree so checked/selected attributes placed on
    an ancestor container or sibling checkmark view are detected accurately.
    """
    if not xml or "<hierarchy" not in xml:
        return None, None
    xml = xml[xml.index("<"):]
    end = xml.rfind(">")
    if end < 0:
        return None, None
    root = ET.fromstring(xml[: end + 1])
    parent_of = {child: parent for parent in root.iter() for child in parent}

    def bounds_of(el):
        b = re.findall(r"-?\d+", el.get("bounds", ""))
        return tuple(map(int, b)) if len(b) == 4 else None

    def find_card_for_pattern(pat):
        for el in root.iter("node"):
            label = (el.get("text") or el.get("content-desc") or "").strip()
            if not label or not pat.search(label):
                continue
            b = bounds_of(el)
            if not b:
                continue
            card = el
            cur = el
            for _ in range(5):
                p = parent_of.get(cur)
                if p is None or p.tag != "node":
                    break
                pb = bounds_of(p)
                if not pb:
                    break
                # Stop before ascending into the full-width RecyclerView/ScrollView
                if (pb[2] - pb[0]) >= int(screen_w * 0.72):
                    break
                card = p
                cur = p
            checked = any(n.get("checked") == "true" for n in card.iter("node"))
            selected = any(n.get("selected") == "true" for n in card.iter("node"))
            cb = bounds_of(card) or b
            return {
                "label": label,
                "checked": checked,
                "selected": selected,
                "active": checked or selected,
                "b": b,
                "card_b": cb,
                "cx": (b[0] + b[2]) // 2,
                "cy": (b[1] + b[3]) // 2,
            }
        return None

    return find_card_for_pattern(AKKHOR_LABEL_RE), find_card_for_pattern(BANGLA_STOCK_LABEL_RE)


def collect_visible_chars(ns, candidates, pkg=PKG):
    found = []
    for ch in candidates:
        pat = f"^{re.escape(ch)}$"
        if orb_e2e.find_node(ns, pat, ("desc", "text"), pkg):
            found.append(ch)
    return found


def find_key_node(ns, ch, pkg=PKG):
    pat = f"^{re.escape(ch)}$"
    return orb_e2e.find_node(ns, pat, ("desc", "text"), pkg)


def find_shift_node(ns, pkg=PKG):
    node = orb_e2e.find_node(ns, r"key_pos_shift", ("res",), pkg)
    if node:
        return node
    node = orb_e2e.find_node(ns, r"^(shift|caps\s*lock)$|\bshift\b", ("desc", "text"), pkg)
    if node and node["cy"] > 800:
        return node
    # Geometric fallback: directly to the left of B01 ('য' on P1 or '।'/'ঙ' on P2)
    b01 = find_key_node(ns, "য", pkg) or find_key_node(ns, "।", pkg) or find_key_node(ns, "ঙ", pkg)
    if b01:
        sx = max(20, b01["b"][0] - max(45, b01["w"] // 2))
        return {"cx": sx, "cy": b01["cy"], "fallback": True}
    return None


def verify_akkhor_settings_and_enable():
    orb_e2e.adb(f"shell am start -W --activity-clear-task -n {PKG}/com.google.android.libraries.inputmethod.launcher.LauncherActivity")
    time.sleep(3.0)
    ns = _snap_ns("settings-home", "home-anr")
    for _ in range(4):
        if orb_e2e.find_node(ns, r"^Languages$"):
            break
        btn = orb_e2e.find_node(ns, r"^(Done|Skip|Get started|Continue|Allow|Next)$")
        if not btn:
            break
        orb_e2e.tap(btn["cx"], btn["cy"], wait=2.0)
        ns = _snap_ns("settings-post-onboard", "onboard-anr")

    for pat, sname, missing in (
        (r"^Languages$", "settings-languages", "Languages row"),
        (r"Add keyboard", "settings-add-keyboard", "Add keyboard button"),
    ):
        row = orb_e2e.find_node(ns, pat) or _fail(2, f"{missing} not visible in Gboard settings")
        orb_e2e.tap(row["cx"], row["cy"], wait=1.5)
        ns = _snap_ns(sname, sname + "-anr")

    search = (
        orb_e2e.find_node(ns, r"search\s+language|^search$", ("text", "desc"), PKG)
        or orb_e2e.find_node(ns, r"search", ("text", "desc", "res"), PKG)
        or _fail(2, "Language search box not visible")
    )
    orb_e2e.tap(search["cx"], search["cy"], wait=1.0)
    orb_e2e.adb("shell input text Bangla")
    time.sleep(1.5)
    ns = _snap_ns("settings-search-bangla", "search-anr")

    bn_re = r"বাংলা\s*\(বাংলাদেশ\)|Bangla\s*\(Bangladesh\)|Bengali\s*\(Bangladesh\)"
    bn_bd = orb_e2e.find_node(ns, bn_re, pkg=PKG)
    if not bn_bd:
        orb_e2e.adb("shell input keyevent 4")
        time.sleep(1.0)
        bn_bd = orb_e2e.find_node(_snap_ns("settings-search-bangla-back"), bn_re, pkg=PKG)
    bn_bd = bn_bd or _fail(1, "Bangla (Bangladesh) not found in language list")

    orb_e2e.tap(bn_bd["cx"], bn_bd["cy"], wait=2.0)
    xml, ns = _snap("01_bangla_layouts_default")
    sw, sh = orb_e2e.get_screen_size()

    akkhor_card, bangla_card = parse_layout_card_states(xml, screen_w=sw)
    for attempt in range(3):
        if akkhor_card:
            break
        strip_y = bangla_card["cy"] if bangla_card else int(sh * 0.28)
        orb_e2e.fast_drag(int(sw * 0.85), strip_y, int(sw * 0.15), strip_y, duration_ms=300, wait=1.0)
        xml, ns = _snap(f"01_bangla_layouts_default_scroll_{attempt}")
        akkhor_card, bangla_after = parse_layout_card_states(xml, screen_w=sw)
        bangla_card = bangla_card or bangla_after

    _check("akkhor_option_present", akkhor_card is not None, "Akkhor layout option missing under Bangla (Bangladesh)")
    RESULTS["akkhor_default_active"] = akkhor_card["active"]
    RESULTS["bangla_default_active"] = bangla_card["active"] if bangla_card else None
    _check(
        "akkhor_unchecked_by_default",
        not akkhor_card["active"],
        f"Akkhor layout MUST be unchecked by default, got {akkhor_card}",
    )

    # Enable Akkhor and verify state flips active
    orb_e2e.tap(akkhor_card["cx"], akkhor_card["cy"], wait=1.0)
    xml_en, ns_en = _snap("02_akkhor_enabled")
    akkhor_after, _ = parse_layout_card_states(xml_en, screen_w=sw)
    _check(
        "akkhor_toggled_on",
        akkhor_after is not None and akkhor_after["active"],
        f"Tapping Akkhor card did not select/check it: {akkhor_after}",
    )

    done_btn = orb_e2e.find_node(ns_en, r"^Done$", ("text", "desc")) or _fail(1, "Done button missing on layout picker")
    orb_e2e.tap(done_btn["cx"], done_btn["cy"], wait=1.5)
    _snap_ns("settings-languages-after")


def _res_suffix(node):
    return (node.get("res") or "").split("/")[-1]


def is_akkhor_page1(ns, pkg=PKG):
    """Return True only when the 11-column Akkhor Page 1 layout is active (not stock Bangla)."""
    if any((not pkg or n["pkg"] == pkg) and _res_suffix(n) in ("F01", "E01") for n in ns):
        return False
    expected = {"D01": "ধ", "D02": "থ", "D11": "আ"}
    matched_slots = 0
    for rid, ch in expected.items():
        slot_nodes = [n for n in ns if (not pkg or n["pkg"] == pkg) and _res_suffix(n) == rid]
        if slot_nodes and any(ch in ((n.get("desc") or "") + (n.get("text") or "")) for n in slot_nodes):
            matched_slots += 1
    if matched_slots == len(expected):
        return True
    has_slot_ids = any((not pkg or n["pkg"] == pkg) and _res_suffix(n) in expected for n in ns)
    if has_slot_ids:
        return False
    if find_shift_node(ns, pkg=pkg) is None:
        return False
    visible = collect_visible_chars(ns, PAGE1_CONSONANTS, pkg=pkg)
    p2_only = collect_visible_chars(ns, ("ঢ", "ঠ", "ট", "খ", "ঙ"), pkg=pkg)
    return (
        all(ch in visible for ch in ("ধ", "থ", "আ", "এ", "ও", "ক", "ল", "ম"))
        and not any(ch in p2_only for ch in ("ঢ", "ঠ", "ট", "খ", "ঙ"))
    )


def dismiss_gboard_promos(ns, label_prefix="promo"):
    """Dismiss one-time Gboard voice/dictation promo modals (e.g., 'Just speak naturally')."""
    for attempt in range(2):
        has_kb_keys = any(
            (not PKG or n["pkg"] == PKG) and _res_suffix(n) in ("key_pos_space", "D01")
            for n in ns
        )
        promo_title = orb_e2e.find_node(ns, r"Just speak naturally", ("text", "desc"), PKG)
        no_thanks = orb_e2e.find_node(ns, r"^No thanks$", ("text", "desc"), PKG)
        if not promo_title and not (no_thanks and not has_kb_keys):
            break
        dismiss_btn = no_thanks or orb_e2e.find_node(ns, r"^Close$", ("text", "desc"), PKG)
        if dismiss_btn:
            _log("dismissing Gboard promo via", dismiss_btn["text"] or dismiss_btn["desc"])
            orb_e2e.tap(dismiss_btn["cx"], dismiss_btn["cy"], wait=1.0)
        else:
            _log("dismissing Gboard promo via Back keyevent")
            orb_e2e.adb("shell input keyevent 4")
            time.sleep(1.0)
        ns = _snap_ns(f"{label_prefix}-{attempt}")
    return ns


def switch_to_akkhor_keyboard(field_res):
    sw, sh = orb_e2e.get_screen_size()
    ns = dismiss_gboard_promos(_snap_ns("kb-initial"), "kb-promo")
    if is_akkhor_page1(ns):
        return ns

    # Strategy A (primary): tap next-language / globe button repeatedly
    for idx in range(6):
        lang_btn = (
            orb_e2e.find_node(ns, r"key_pos_switch_to_next_language", ("res",), PKG)
            or orb_e2e.find_node(ns, r"switch to next language|next language", ("desc",), PKG)
        )
        if not lang_btn:
            break
        orb_e2e.tap(lang_btn["cx"], lang_btn["cy"], wait=1.1)
        ns = dismiss_gboard_promos(_snap_ns(f"cycle-lang-{idx}"), f"cycle-promo-{idx}")
        if is_akkhor_page1(ns):
            return ns

    # Strategy B (fallback): long-press spacebar to open "Change keyboard" subtype picker dialog
    space = next(
        (
            n for n in ns
            if n["pkg"] == PKG
            and n["cy"] > int(sh * 0.78)
            and n["w"] >= int(sw * 0.22)
            and ("space" in n["res"].lower() or "space" in n["desc"].lower() or "english" in n["desc"].lower() or "bangla" in n["desc"].lower() or "বাংলা" in n["desc"])
        ),
        None,
    )
    if space:
        _log("long-pressing spacebar at", space["cx"], space["cy"])
        orb_e2e.adb(f"shell input swipe {space['cx']} {space['cy']} {space['cx']} {space['cy']} 900")
        time.sleep(1.2)
        ns_picker = _snap_ns("subtype-picker")
        akkhor_item = orb_e2e.find_node(ns_picker, r"Akkhor|অক্ষর")
        if akkhor_item:
            orb_e2e.tap(akkhor_item["cx"], akkhor_item["cy"], wait=1.5)
            ns = dismiss_gboard_promos(_snap_ns("after-subtype-pick"), "after-subtype-promo")
            if is_akkhor_page1(ns):
                return ns
        else:
            ns_picker = dismiss_gboard_promos(ns_picker, "picker-promo")
            if orb_e2e.find_node(ns_picker, r"Change keyboard|Choose input method|English"):
                orb_e2e.adb("shell input keyevent 4")
                time.sleep(0.8)
            ns = dismiss_gboard_promos(_snap_ns("after-picker-back"), "after-picker-promo")

    return ns


def main():
    os.makedirs(OUT, exist_ok=True)
    if not orb_e2e.wait_and_enable_ime(PKG):
        _fail(2, f"IME {PKG} not registered")

    verify_akkhor_settings_and_enable()

    field = orb_e2e.open_text_field(pkg=PKG, out_dir=OUT) or _fail(2, "No EditText field found")
    field_res = field["res"]

    ns = switch_to_akkhor_keyboard(field_res)
    _, ns = _snap("03_akkhor_page1")
    p1_chars = collect_visible_chars(ns, PAGE1_CONSONANTS)
    RESULTS["page1_visible_consonants"] = p1_chars
    _check(
        "akkhor_page1_rendered",
        is_akkhor_page1(ns) and all(ch in p1_chars for ch in ("ধ", "থ", "ক", "ল", "ম", "ব", "আ", "এ", "ও")),
        f"Akkhor Page 1 keys missing (found {p1_chars})",
    )

    # Tap ক + ল + ম -> কলম
    for ch in ("ক", "ল", "ম"):
        knode = find_key_node(ns, ch) or _fail(1, f"Page 1 key {ch!r} node not found")
        orb_e2e.tap(knode["cx"], knode["cy"], wait=0.45)

    time.sleep(0.5)
    ns = _snap_ns("03b_after_type_kolom")
    typed_p1 = orb_e2e.read_first_edit_text(ns, field_res)
    RESULTS["typed_page1_text"] = typed_p1
    _check("akkhor_page1_typing_kolom", "কলম" in typed_p1, f"Expected 'কলম' in EditText, got {typed_p1!r}")

    # Tap Shift -> verify Page 2 shifted layout
    shift = find_shift_node(ns) or _fail(1, "Shift key not found on Akkhor Page 1")
    orb_e2e.tap(shift["cx"], shift["cy"], wait=0.8)
    _, ns_p2 = _snap("04_akkhor_page2_shifted")
    p2_chars = collect_visible_chars(ns_p2, PAGE2_CONSONANTS)
    RESULTS["page2_visible_consonants"] = p2_chars
    _check(
        "akkhor_page2_rendered",
        all(ch in p2_chars for ch in ("ঢ", "ঠ", "অ", "খ", "ঙ", "ঐ", "ঔ")),
        f"Akkhor Page 2 shifted keys missing (found {p2_chars})",
    )

    # Tap shifted key অ -> verify typed + automatic unshift back to Page 1
    k_o = find_key_node(ns_p2, "অ") or _fail(1, "Page 2 key 'অ' node not found")
    orb_e2e.tap(k_o["cx"], k_o["cy"], wait=0.7)
    _, ns_after = _snap("05_akkhor_after_shifted_char")
    typed_after = orb_e2e.read_first_edit_text(ns_after, field_res)
    RESULTS["typed_after_shifted_char"] = typed_after
    _check("akkhor_shifted_char_typed", "কলমঅ" in typed_after, f"Expected 'কলমঅ' in EditText, got {typed_after!r}")

    p1_restored = collect_visible_chars(ns_after, PAGE1_CONSONANTS)
    _check(
        "akkhor_auto_unshift",
        is_akkhor_page1(ns_after) and all(ch in p1_restored for ch in ("ধ", "থ", "ক", "ব")),
        f"Keyboard did not auto-unshift to Page 1 after shifted char (found {p1_restored})",
    )

    # Double-tap Shift for Shift Lock -> Page 2
    shift2 = find_shift_node(ns_after) or shift
    orb_e2e.adb(f"shell 'input tap {shift2['cx']} {shift2['cy']}; sleep 0.08; input tap {shift2['cx']} {shift2['cy']}'")
    time.sleep(0.8)
    _, ns_lock = _snap("06_akkhor_shift_lock")
    p2_lock = collect_visible_chars(ns_lock, PAGE2_CONSONANTS)
    RESULTS["shift_lock_visible_consonants"] = p2_lock
    _check(
        "akkhor_shift_lock",
        all(ch in p2_lock for ch in ("ঢ", "অ", "খ", "ঙ")),
        f"Shift lock did not show Page 2 keys (found {p2_lock})",
    )

    _log("RESULT PASS")
    _finish(0)


if __name__ == "__main__":
    try:
        main()
    except SystemExit:
        raise
    except Exception as exc:
        import traceback
        _log("DRIVER EXCEPTION", traceback.format_exc())
        RESULTS["failure"] = f"driver exception: {exc!r}"
        _finish(2)

#!/usr/bin/env python3
"""Live Android 15 KVM emulator E2E verification for Avro Phonetic geometry, composing, and suggestions."""
import os
import re
import sys
import time
import xml.etree.ElementTree as ET

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adb_e2e_common as common  # noqa: E402
import orb_e2e  # noqa: E402

PKG = os.environ.get("GBOARD_PKG", orb_e2e.PKG)
OUT = os.environ.get("RIDMIK_E2E_OUT", "ridmik-artifacts")
orb_e2e.OUT, orb_e2e.PKG, RESULTS = OUT, PKG, {}

AVRO_LABEL_RE = re.compile(r"^(Avro|অভ্র)$", re.I)
BANGLA_STOCK_LABEL_RE = re.compile(r"^(Bangla|বাংলা)$")
BENGALI_RE = re.compile(r"[\u0980-\u09ff]")
KEY_TOLERANCE_PX = 4


def _log(*args):
    common.log(*args, out_dir=OUT)


def _snap(name):
    xml = common.snap(name, out_dir=OUT, step_ref=orb_e2e.STEP)
    return xml, orb_e2e.parse_nodes(xml)


def _snap_ns(name, anr_prefix=None):
    return common.dismiss_system_dialogs(
        _snap(name)[1], prefix=anr_prefix or name, snap_fn=lambda an: _snap(an)[1]
    )


def _finish(code):
    common.finish_run(
        code,
        out_dir=OUT,
        results=RESULTS,
        pkg=PKG,
        notice_title="ridmik-e2e results",
        log_tag="RamblerRidmik",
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


def _res_suffix(node):
    return (node.get("res") or "").split("/")[-1]


def find_key_node(ns, ch, pkg=PKG):
    n = common.find_node(ns, f"^{re.escape(ch)}$", ("desc", "text"), pkg)
    if n:
        return n
    return common.find_node(ns, f"^{re.escape(ch.upper())}$", ("desc", "text"), pkg)


def find_space_node(ns, sw, sh, pkg=PKG):
    by_res = common.find_node(ns, r"key_pos_space", ("res",), pkg)
    if by_res:
        return by_res
    for n in ns:
        if n["pkg"] == pkg and n["cy"] > int(sh * 0.78) and n["w"] >= int(sw * 0.22):
            meta = (n.get("res", "") + " " + n.get("desc", "") + " " + n.get("text", "")).lower()
            if any(k in meta for k in ("space", "স্পেস", "english", "bangla", "বাংলা", "avro", "অভ্র")):
                return n
    return None


def get_space_label(ns, sw, sh, pkg=PKG):
    sp = find_space_node(ns, sw, sh, pkg)
    if not sp:
        return ""
    x0, y0, x1, y1 = sp["b"]
    parts = []
    for n in ns:
        if n["pkg"] == pkg and x0 <= n["cx"] <= x1 and y0 <= n["cy"] <= y1:
            for field in ("desc", "text"):
                val = (n.get(field) or "").strip()
                if val:
                    parts.append(val)
    return " ".join(parts)


def find_backspace_node(ns, sh, pkg=PKG):
    return (
        common.find_node(ns, r"key_pos_del", ("res",), pkg)
        or common.find_node(ns, r"^(delete|backspace)$", ("desc", "text"), pkg)
        or next((n for n in ns if n["pkg"] == pkg and n["cy"] > int(sh * 0.65) and "del" in n.get("res", "").lower()), None)
    )


def is_english_qwerty(ns, sw, sh):
    q = find_key_node(ns, "q")
    if not q:
        return False
    return "english" in get_space_label(ns, sw, sh).lower()


BN_EN_SPACE_RE = re.compile(r"bn\s*[•·]\s*en|abc\s*[→\-]", re.I)


def is_avro_active(ns, sw, sh):
    q = find_key_node(ns, "q")
    a = find_key_node(ns, "a")
    z = find_key_node(ns, "z")
    if not (q and a and z):
        return False
    lbl = get_space_label(ns, sw, sh)
    return bool(re.search(r"Avro|অভ্র|Bangla|বাংলা", lbl, re.I)) and not BN_EN_SPACE_RE.search(lbl)


def is_bn_xu_active(ns, sw, sh):
    latin = {
        (n.get(f) or "").strip().lower()
        for n in ns
        if n["pkg"] == PKG
        for f in ("text", "desc")
        if len((n.get(f) or "").strip()) == 1 and (n.get(f) or "").strip().lower() in common.QWERTY_LETTERS
    }
    return len(latin) >= 15 and bool(BN_EN_SPACE_RE.search(get_space_label(ns, sw, sh)))


def find_period_or_dari_key(ns, sw, sh, prefer_dari=False, pkg=PKG):
    pats = (
        (r"^(\u0964|dari|danda)$", r"^(\.|period|full stop)$")
        if prefer_dari
        else (r"^(\.|period|full stop)$", r"^(\u0964|dari|danda)$")
    )
    for pat in pats:
        n = common.find_node(ns, pat, ("text", "desc"), pkg)
        if n:
            return n
    space = find_space_node(ns, sw, sh, pkg)
    if space:
        sy0, sy1 = space["b"][1] - 12, space["b"][3] + 12
        sx1 = space["b"][2]
        cands = [
            n
            for n in ns
            if n["pkg"] == pkg
            and sy0 <= n["cy"] <= sy1
            and sx1 - 4 <= n["cx"] < int(sw * 0.88)
            and n["w"] >= 40
            and ("period" in (n.get("res") or "").lower() or "symbol" in (n.get("res") or "").lower() or (n.get("desc") or "").strip() in (".", "\u0964") or (n.get("text") or "").strip() in (".", "\u0964"))
        ]
        if cands:
            cands.sort(key=lambda x: x["cx"])
            return cands[0]
        # Fallback: leftmost key directly to the right of the spacebar in the same row
        right_keys = [
            n
            for n in ns
            if n["pkg"] == pkg
            and sy0 <= n["cy"] <= sy1
            and n["cx"] > sx1
            and n["cx"] < int(sw * 0.86)
            and n["w"] >= 40
        ]
        if right_keys:
            right_keys.sort(key=lambda x: x["cx"])
            return right_keys[0]
    return None


def measure_keys(ns, chars=("q", "a", "z")):
    out = {}
    for ch in chars:
        n = find_key_node(ns, ch)
        if not n:
            return None
        out[ch] = {"w": n["w"], "h": n["h"], "bounds": n["b"]}
    return out


def extract_strip_chip_nodes(ns, top_key_y, sh, sw):
    band_top = max(0, top_key_y - int(sh * 0.16))
    chips = []
    seen = set()
    for n in ns:
        if n["pkg"] != PKG:
            continue
        if not (band_top <= n["cy"] < top_key_y - 2):
            continue
        if n["cx"] < 120 or n["cx"] > sw - 120:
            continue
        txt = (n.get("text") or n.get("desc") or "").strip()
        if not txt or txt in seen:
            continue
        if n["w"] < 16 or n["h"] < 16:
            continue
        res = (n.get("res") or "").lower()
        if any(
            skip in res
            for skip in (
                "access_points",
                "toolbar_key",
                "voice_dictation",
                "mic",
                "header_power_key",
                "power_key",
                "key_pos_header",
            )
        ):
            continue
        seen.add(txt)
        chips.append((txt, n))
    return chips


def extract_strip_chips(ns, top_key_y, sh, sw):
    return [txt for txt, _ in extract_strip_chip_nodes(ns, top_key_y, sh, sw)]


def dismiss_gboard_promos(ns, label_prefix="promo"):
    for attempt in range(2):
        has_kb = any(n["pkg"] == PKG and _res_suffix(n) in ("key_pos_space", "D01") for n in ns)
        no_thanks = common.find_node(ns, r"^(No thanks|না থাক)$", ("text", "desc"), PKG)
        has_voice_promo = common.find_node(ns, r"Just speak naturally|স্বাভাবিকভাবে কথা বলুন", ("text", "desc"), PKG)
        if not has_voice_promo and not (no_thanks and not has_kb):
            break
        btn = no_thanks or common.find_node(ns, r"^(Close|বন্ধ করুন)$", ("text", "desc"), PKG)
        common.tap(btn["cx"], btn["cy"], wait=1.0) if btn else common.press_back(1.0)
        ns = _snap_ns(f"{label_prefix}-{attempt}")
    return ns


TRANSLIT_LABEL_RE = re.compile(r"abc\s*→\s*বাংলা|abc\s*->\s*বাংলা|Transliteration", re.I)


def parse_card_state(xml, pat, screen_w=1080):
    if not xml or "<hierarchy" not in xml:
        return None
    xml = xml[xml.index("<"):]
    if (end := xml.rfind(">")) < 0:
        return None
    root = ET.fromstring(xml[: end + 1])
    parent_of = {c: p for p in root.iter() for c in p}
    bof = lambda el: tuple(map(int, b)) if len(b := re.findall(r"-?\d+", el.get("bounds", ""))) == 4 else None
    for el in root.iter("node"):
        lbl = (el.get("text") or el.get("content-desc") or "").strip()
        if not lbl or not pat.search(lbl) or not (b := bof(el)):
            continue
        card = cur = el
        for _ in range(5):
            p = parent_of.get(cur)
            if p is None or p.tag != "node" or not (pb := bof(p)) or (pb[2] - pb[0]) >= int(screen_w * 0.72):
                break
            card = cur = p
        checked = any(n.get("checked") == "true" for n in card.iter("node"))
        selected = any(n.get("selected") == "true" for n in card.iter("node"))
        return {
            "label": lbl,
            "checked": checked,
            "selected": selected,
            "active": checked or selected,
            "b": b,
            "cx": (b[0] + b[2]) // 2,
            "cy": (b[1] + b[3]) // 2,
        }
    return None


def parse_layout_card_states(xml, screen_w=1080):
    return parse_card_state(xml, AVRO_LABEL_RE, screen_w), parse_card_state(xml, BANGLA_STOCK_LABEL_RE, screen_w)


def find_pref_switch_state(xml, title_pat, screen_w=1080):
    if not xml or "<hierarchy" not in xml:
        return None
    xml = xml[xml.index("<"):]
    if (end := xml.rfind(">")) < 0:
        return None
    root = ET.fromstring(xml[: end + 1])
    parent_of = {c: p for p in root.iter() for c in p}
    bof = lambda el: tuple(map(int, b)) if len(b := re.findall(r"-?\d+", el.get("bounds", ""))) == 4 else None
    for el in root.iter("node"):
        lbl = (el.get("text") or el.get("content-desc") or "").strip()
        if not lbl or not title_pat.search(lbl) or not (b := bof(el)):
            continue
        row = cur = el
        switches = []
        for _ in range(5):
            p = parent_of.get(cur)
            if p is None or p.tag != "node" or p.get("scrollable") == "true":
                break
            row = cur = p
            switches = [n for n in row.iter("node") if n.get("checkable") == "true" or "Switch" in (n.get("class") or "")]
            if switches:
                break
        rb = bof(row) or b
        checked = any(n.get("checked") == "true" for n in switches) if switches else (row.get("checked") == "true")
        return {
            "label": lbl,
            "checked": checked,
            "has_switch": bool(switches),
            "cx": (rb[0] + rb[2]) // 2,
            "cy": (rb[1] + rb[3]) // 2,
        }
    return None


def enable_autospace_after_punctuation():
    ns = common.launch_gboard_home(
        PKG,
        lambda name, _aud: _snap_ns(name, f"{name}-anr"),
        label="prefs-home",
        tap_fn=lambda b, _l: common.tap(b["cx"], b["cy"], wait=1.8),
        sleep_s=2.4,
    )
    pref_row = common.find_node(ns, r"^Preferences$", ("text", "desc"), PKG) or _fail(
        1, "Preferences row not found on Gboard home"
    )
    common.tap(pref_row["cx"], pref_row["cy"], wait=1.6)
    sw, sh = common.get_screen_size()
    title_pat = re.compile(r"Auto-space after punctuation", re.I)
    xml, _ = _snap("prefs_top")
    state = find_pref_switch_state(xml, title_pat, sw)
    for idx in range(8):
        if state:
            break
        common.adb(f"shell input swipe {int(sw * 0.5)} {int(sh * 0.78)} {int(sw * 0.5)} {int(sh * 0.25)} 400")
        time.sleep(0.8)
        xml, _ = _snap(f"prefs_scroll_{idx}")
        state = find_pref_switch_state(xml, title_pat, sw)
    _check("autospace_pref_found", state is not None, "Auto-space after punctuation toggle not found in Preferences")
    if not state["checked"]:
        common.tap(state["cx"], state["cy"], wait=0.9)
        xml_after, _ = _snap("prefs_autospace_toggled")
        state = find_pref_switch_state(xml_after, title_pat, sw)
    RESULTS["autospace_pref_enabled"] = bool(state and state["checked"])
    _check(
        "autospace_pref_enabled",
        bool(state and state["checked"]),
        f"Could not enable Auto-space after punctuation: {state}",
    )


def verify_avro_settings_and_enable():
    _, _, err = common.open_gboard_bangla_layouts(PKG, _snap_ns, prefix="settings")
    if err:
        _fail(1 if "Bangla" in err else 2, err)
    xml, ns = _snap("01_bangla_layouts_default")
    sw, sh = common.get_screen_size()
    bangla_card = parse_card_state(xml, BANGLA_STOCK_LABEL_RE, screen_w=sw)

    # Enable abc → বাংলা (bn-XU) FIRST while it is visible on the initial page (before scrolling right to Avro).
    translit_card = parse_card_state(xml, TRANSLIT_LABEL_RE, screen_w=sw)
    for attempt in range(4):
        if translit_card:
            break
        sy = bangla_card["cy"] if bangla_card else int(sh * 0.28)
        common.fast_drag(int(sw * 0.85), sy, int(sw * 0.15), sy, duration_ms=300, wait=0.9)
        xml, ns = _snap(f"01_scroll_xu_{attempt}")
        translit_card = parse_card_state(xml, TRANSLIT_LABEL_RE, screen_w=sw)
        bangla_card = bangla_card or parse_card_state(xml, BANGLA_STOCK_LABEL_RE, screen_w=sw)
    if translit_card and not translit_card["active"]:
        common.tap(translit_card["cx"], translit_card["cy"], wait=1.0)
        xml, ns = _snap("02_bn_xu_enabled")
        translit_card = parse_card_state(xml, TRANSLIT_LABEL_RE, screen_w=sw)
    RESULTS["bn_xu_enabled"] = bool(translit_card and translit_card["active"])
    _check("bn_xu_enabled", bool(translit_card and translit_card["active"]), f"Could not enable abc → বাংলা: {translit_card}")

    # Scroll right from the updated screen to locate and enable Avro (অভ্র).
    avro_card = parse_card_state(xml, AVRO_LABEL_RE, screen_w=sw)
    for attempt in range(5):
        if avro_card:
            break
        sy = bangla_card["cy"] if bangla_card else int(sh * 0.28)
        common.fast_drag(int(sw * 0.85), sy, int(sw * 0.15), sy, duration_ms=300, wait=1.0)
        xml, ns = _snap(f"02_scroll_avro_{attempt}")
        avro_card = parse_card_state(xml, AVRO_LABEL_RE, screen_w=sw)
    _check("avro_option_present", avro_card is not None, "Avro layout option missing under Bangla (Bangladesh)")
    RESULTS["avro_default_active"] = avro_card["active"]
    _check("avro_unchecked_by_default", not avro_card["active"], f"Avro layout MUST be unchecked by default: {avro_card}")
    common.tap(avro_card["cx"], avro_card["cy"], wait=1.0)
    xml_en, ns_en = _snap("02_avro_enabled")
    avro_after = parse_card_state(xml_en, AVRO_LABEL_RE, screen_w=sw)
    _check("avro_toggled_on", avro_after is not None and avro_after["active"], f"Tapping Avro card did not enable it: {avro_after}")

    done = common.find_node(ns_en, r"^Done$", ("text", "desc")) or _fail(1, "Done button missing on layout picker")
    common.tap(done["cx"], done["cy"], wait=1.5)
    _snap_ns("settings-languages-after")
    enable_autospace_after_punctuation()


def pick_subtype(pattern, label, ns, sw, sh):
    space = find_space_node(ns, sw, sh)
    if not space:
        return ns
    common.adb(f"shell input swipe {space['cx']} {space['cy']} {space['cx']} {space['cy']} 900")
    time.sleep(1.2)
    nsp = _snap_ns(f"picker-{label}")
    item = common.find_node(nsp, pattern)
    if item:
        common.tap(item["cx"], item["cy"], wait=1.4)
        return dismiss_gboard_promos(_snap_ns(f"after-pick-{label}"), f"promo-{label}")
    if common.find_node(dismiss_gboard_promos(nsp, f"picker-promo-{label}"), r"Change keyboard|Choose input method"):
        common.press_back(0.8)
    return dismiss_gboard_promos(_snap_ns(f"picker-back-{label}"), f"back-{label}")


def switch_to_layout(pred, picker_regex, label):
    sw, sh = common.get_screen_size()
    ns = dismiss_gboard_promos(_snap_ns(f"init-{label}"), f"promo-init-{label}")
    if pred(ns, sw, sh):
        return ns
    for idx in range(6):
        lb = common.find_node(ns, r"key_pos_switch_to_next_language", ("res",), PKG) or common.find_node(
            ns, r"switch to next language|next language|পরবর্তী ভাষা", ("desc",), PKG
        )
        if not lb:
            break
        common.tap(lb["cx"], lb["cy"], wait=1.1)
        ns = dismiss_gboard_promos(_snap_ns(f"cycle-{label}-{idx}"), f"promo-cycle-{label}-{idx}")
        if pred(ns, sw, sh):
            return ns
    return pick_subtype(picker_regex, label, ns, sw, sh)


def tap_word(ns, word, wait=0.35):
    for ch in word:
        kn = find_key_node(ns, ch) or _fail(1, f"Key {ch!r} not found while typing {word!r}")
        common.tap(kn["cx"], kn["cy"], wait=wait)


def main():
    os.makedirs(OUT, exist_ok=True)
    if not common.wait_and_enable_ime(PKG):
        _fail(2, f"IME {PKG} not registered")
    verify_avro_settings_and_enable()

    sw, sh = common.get_screen_size()
    field = common.open_text_field(pkg=PKG, out_dir=OUT, step_ref=orb_e2e.STEP, log_fn=_log) or _fail(2, "No EditText field found")
    field_res = field["res"]

    # 1. Measure English QWERTY key sizes as baseline.
    ns_en = switch_to_layout(is_english_qwerty, r"English", "en")
    en_sizes = measure_keys(ns_en)
    RESULTS["en_key_sizes"] = en_sizes
    _check("english_qwerty_measured", en_sizes is not None, "Could not measure English QWERTY q/a/z keys")

    # 2. Switch to Avro and compare q/a/z key geometry (<= 4px tolerance).
    ns_avro = switch_to_layout(is_avro_active, r"Avro|অভ্র", "avro")
    avro_sizes = measure_keys(ns_avro)
    RESULTS["avro_key_sizes"] = avro_sizes
    _check("avro_keys_measured", avro_sizes is not None, "Could not measure Avro q/a/z keys")
    for ch in ("q", "a", "z"):
        dw = abs(avro_sizes[ch]["w"] - en_sizes[ch]["w"])
        dh = abs(avro_sizes[ch]["h"] - en_sizes[ch]["h"])
        RESULTS[f"delta_{ch}"] = {"dw": dw, "dh": dh}
        _check(
            f"avro_geometry_{ch}",
            dw <= KEY_TOLERANCE_PX and dh <= KEY_TOLERANCE_PX,
            f"Avro key {ch!r} size {avro_sizes[ch]} differs from English QWERTY {en_sizes[ch]} (dw={dw}, dh={dh})",
        )

    top_key_y = min(find_key_node(ns_avro, ch)["b"][1] for ch in ("q", "w", "e"))
    bs = find_backspace_node(ns_avro, sh) or _fail(1, "Backspace key not found on Avro")
    space = find_space_node(ns_avro, sw, sh) or _fail(1, "Spacebar not found on Avro")

    # 3. Type 'e' -> expect 'এ' in EditText + all 3 slots of fixed strip populated with Bengali chips.
    tap_word(ns_avro, "e", wait=0.9)
    ns_e = _snap_ns("03_avro_after_e")
    RESULTS["text_after_e"] = txt_e = common.read_first_edit_text(ns_e, field_res, PKG)
    chips_e = extract_strip_chips(ns_e, top_key_y, sh, sw)
    bn_chips_e = [c for c in chips_e if BENGALI_RE.search(c)]
    RESULTS["chips_after_e"] = chips_e
    _check("avro_e_composing", "এ" in txt_e, f"Expected 'এ' in EditText after typing 'e', got {txt_e!r}")
    _check("avro_e_bengali_chips", len(bn_chips_e) >= 3, f"Expected >=3 Bengali chips after 'e', got {chips_e}")

    # Clear 'e'
    common.tap(bs["cx"], bs["cy"], wait=0.5)

    # 4. Type 'a', 'm', 'i' slowly so Android's async onSelectionChanged(IME) echo fires between keys.
    tap_word(ns_avro, "ami", wait=0.35)
    time.sleep(0.7)
    ns_ami = _snap_ns("04_avro_after_ami")
    RESULTS["text_after_ami"] = txt_ami = common.read_first_edit_text(ns_ami, field_res, PKG)
    chips_ami = extract_strip_chips(ns_ami, top_key_y, sh, sw)
    RESULTS["chips_after_ami"] = chips_ami
    _check("avro_ami_composing", "আমি" in txt_ami, f"Expected 'আমি' in EditText after 'ami', got {txt_ami!r}")
    _check("avro_ami_strip_has_ami", any("আমি" in c for c in chips_ami), f"Expected 'আমি' chip in strip, got {chips_ami}")

    # 5. Backspace pops 1 Roman char ('i') -> 'আম'; retype 'i' -> 'আমি'.
    common.tap(bs["cx"], bs["cy"], wait=0.6)
    ns_am = _snap_ns("05_avro_after_backspace")
    RESULTS["text_after_backspace"] = txt_am = common.read_first_edit_text(ns_am, field_res, PKG)
    _check("avro_backspace_pops_roman", "আম" in txt_am and "আমি" not in txt_am, f"Expected 'আম' after Backspace, got {txt_am!r}")
    tap_word(ns_am, "i", wait=0.5)

    # 6. Space commits and shows next-word Bengali predictions.
    common.tap(space["cx"], space["cy"], wait=0.8)
    ns_space = _snap_ns("06_avro_after_space_next_words")
    RESULTS["text_after_space"] = txt_sp = common.read_first_edit_text(ns_space, field_res, PKG)
    chips_next = extract_strip_chips(ns_space, top_key_y, sh, sw)
    bn_chips_next = [c for c in chips_next if BENGALI_RE.search(c)]
    RESULTS["next_word_chips"] = chips_next
    _check("avro_space_commits_ami", "আমি" in txt_sp, f"Expected 'আমি' committed after Space, got {txt_sp!r}")
    _check("avro_next_word_chips", len(bn_chips_next) >= 2, f"Expected >=2 next-word Bengali chips after Space, got {chips_next}")

    # 7. Type 'bhalo' -> expect 'ভালো' in EditText or strip.
    tap_word(ns_space, "bhalo", wait=0.35)
    time.sleep(0.8)
    ns_bhalo = _snap_ns("07_avro_after_bhalo")
    RESULTS["text_after_bhalo"] = txt_bhalo = common.read_first_edit_text(ns_bhalo, field_res, PKG)
    chips_bhalo = extract_strip_chips(ns_bhalo, top_key_y, sh, sw)
    RESULTS["chips_after_bhalo"] = chips_bhalo
    _check(
        "avro_bhalo_present",
        "ভালো" in txt_bhalo or any("ভালো" in c for c in chips_bhalo),
        f"Expected 'ভালো' in EditText ({txt_bhalo!r}) or chips ({chips_bhalo})",
    )

    # 8. Commit 'ভালো' with Space, type non-autocorrect English word 'garden' -> expect 'garden' promoted into 3-slot strip.
    common.tap(space["cx"], space["cy"], wait=0.6)
    tap_word(ns_bhalo, "garden", wait=0.30)
    time.sleep(0.8)
    ns_garden = _snap_ns("08_avro_after_garden")
    chips_garden = extract_strip_chips(ns_garden, top_key_y, sh, sw)
    RESULTS["chips_after_garden"] = chips_garden
    _check("avro_english_word_chip", "garden" in chips_garden, f"Expected raw English chip 'garden' in strip, got {chips_garden}")

    # 9. Tap the 'garden' suggestion chip -> must commit 'garden ' WITH trailing space (LatinIme.t selectTextCandidate).
    garden_node = next((n for txt, n in extract_strip_chip_nodes(ns_garden, top_key_y, sh, sw) if txt == "garden"), None)
    _check("avro_garden_chip_node", garden_node is not None, f"Could not find tappable node for 'garden' in {chips_garden}")
    if garden_node is not None:
        common.tap(garden_node["cx"], garden_node["cy"], wait=0.7)
        ns_tapped = _snap_ns("09_avro_after_tap_garden_chip")
        txt_tapped = common.read_first_edit_text(ns_tapped, field_res, PKG)
        RESULTS["text_after_tap_garden"] = txt_tapped
        _check(
            "avro_chip_tap_commits_with_space",
            txt_tapped.endswith("garden "),
            f"Expected EditText to end with 'garden ' after tapping chip, got {txt_tapped!r}",
        )

    # 10. Type 'ami', tap the 'আমি' suggestion chip -> must commit 'আমি ' WITH trailing space AND show next-word predictions!
    tap_word(ns_garden, "ami", wait=0.35)
    time.sleep(0.7)
    ns_ami2 = _snap_ns("10_avro_ami_for_chip_tap")
    ami_node = next((n for txt, n in extract_strip_chip_nodes(ns_ami2, top_key_y, sh, sw) if "আমি" in txt), None)
    _check("avro_ami_chip_node", ami_node is not None, f"Could not find tappable 'আমি' chip in {extract_strip_chips(ns_ami2, top_key_y, sh, sw)}")
    if ami_node is not None:
        common.tap(ami_node["cx"], ami_node["cy"], wait=0.7)
        ns_ami_tapped = _snap_ns("11_avro_after_tap_ami_chip")
        txt_ami_tapped = common.read_first_edit_text(ns_ami_tapped, field_res, PKG)
        chips_after_ami_tap = extract_strip_chips(ns_ami_tapped, top_key_y, sh, sw)
        bn_after_tap = [c for c in chips_after_ami_tap if BENGALI_RE.search(c)]
        RESULTS["text_after_tap_ami"] = txt_ami_tapped
        RESULTS["next_word_chips_after_tap"] = chips_after_ami_tap
        _check(
            "avro_bn_chip_tap_commits_with_space",
            txt_ami_tapped.endswith("আমি "),
            f"Expected EditText to end with 'আমি ' after tapping 'আমি' chip, got {txt_ami_tapped!r}",
        )
        _check(
            "avro_bn_chip_tap_shows_next_words",
            len(bn_after_tap) >= 2,
            f"Expected >=2 next-word Bengali chips after tapping 'আমি' chip, got {chips_after_ami_tap}",
        )

        # 11. Tap next-word Bengali chip -> verify trailing space (proves real afterCursor=gg works).
        nw_entry = next(((txt, n) for txt, n in extract_strip_chip_nodes(ns_ami_tapped, top_key_y, sh, sw) if BENGALI_RE.search(txt)), None)
        _check("avro_next_word_node", nw_entry is not None, f"No tappable next-word Bengali chip in {chips_after_ami_tap}")
        nw_text, nw_node = nw_entry
        common.tap(nw_node["cx"], nw_node["cy"], wait=0.7)
        ns_nw = _snap_ns("12_avro_after_tap_next_word")
        txt_nw = common.read_first_edit_text(ns_nw, field_res, PKG)
        RESULTS["text_after_tap_next_word"] = txt_nw
        _check(
            "avro_next_word_commits_with_space",
            txt_nw.endswith(f"{nw_text} "),
            f"Expected EditText to end with '{nw_text} ' after next-word tap, got {txt_nw!r}",
        )

        # 12. Tap '.' right after next-word chip -> trims auto-space before '।' AND adds auto-space after '।'.
        avro_dot = find_period_or_dari_key(ns_nw, sw, sh, prefer_dari=False) or _fail(1, "Period key not found on Avro")
        common.tap(avro_dot["cx"], avro_dot["cy"], wait=0.7)
        ns_nw_dot = _snap_ns("13_avro_after_chip_period")
        txt_nw_dot = common.read_first_edit_text(ns_nw_dot, field_res, PKG)
        RESULTS["text_after_chip_period"] = txt_nw_dot
        _check(
            "avro_chip_period_trims_and_autospaces",
            txt_nw_dot.endswith(f"{nw_text}\u0964 "),
            f"Expected EditText to end with '{nw_text}। ' after '.' on chip tap, got {txt_nw_dot!r}",
        )

        # 13. Single Space right after '। ' is absorbed (no double space).
        common.tap(space["cx"], space["cy"], wait=0.6)
        ns_nw_sp = _snap_ns("14_avro_after_period_space")
        txt_nw_sp = common.read_first_edit_text(ns_nw_sp, field_res, PKG)
        RESULTS["text_after_period_space"] = txt_nw_sp
        _check(
            "avro_period_single_space_absorbed",
            txt_nw_sp.endswith(f"{nw_text}\u0964 ") and not txt_nw_sp.endswith("\u0964  "),
            f"Expected single Space after '। ' to be absorbed, got {txt_nw_sp!r}",
        )

        # 14. Type 'ami' + '.' -> 'আমি। ', then tap '.' again -> double-tap escape collapses to 'আমি.'.
        tap_word(ns_nw_sp, "ami", wait=0.35)
        time.sleep(0.5)
        common.tap(avro_dot["cx"], avro_dot["cy"], wait=0.7)
        ns_ami_dot = _snap_ns("15_avro_ami_period")
        txt_ami_dot = common.read_first_edit_text(ns_ami_dot, field_res, PKG)
        RESULTS["text_after_ami_period"] = txt_ami_dot
        _check(
            "avro_ami_period_autospaces",
            txt_ami_dot.endswith("আমি\u0964 "),
            f"Expected EditText to end with 'আমি। ', got {txt_ami_dot!r}",
        )
        common.tap(avro_dot["cx"], avro_dot["cy"], wait=0.7)
        ns_ami_dd = _snap_ns("16_avro_ami_double_period_escape")
        txt_ami_dd = common.read_first_edit_text(ns_ami_dd, field_res, PKG)
        RESULTS["text_after_ami_double_period"] = txt_ami_dd
        _check(
            "avro_double_period_escape",
            txt_ami_dd.endswith("আমি."),
            f"Expected double-tap '.' to replace '। ' with '.', got {txt_ami_dd!r}",
        )

    # 15. Switch to abc → বাংলা (bn-XU) and verify Dari '।' auto-spaces + absorbs single Space.
    ns_xu = switch_to_layout(is_bn_xu_active, r"abc\s*→\s*বাংলা|abc\s*->\s*বাংলা", "bn-xu")
    _check("switched_to_bn_xu", is_bn_xu_active(ns_xu, sw, sh), "Could not switch to abc → বাংলা (bn-XU)")
    xu_space = find_space_node(ns_xu, sw, sh) or _fail(1, "Spacebar not found on bn-XU")
    xu_dari = find_period_or_dari_key(ns_xu, sw, sh, prefer_dari=True) or _fail(1, "Dari key not found on bn-XU")
    tap_word(ns_xu, "ami", wait=0.35)
    time.sleep(0.5)
    common.tap(xu_dari["cx"], xu_dari["cy"], wait=0.8)
    ns_xu_dari = _snap_ns("17_bn_xu_after_dari")
    txt_xu_dari = common.read_first_edit_text(ns_xu_dari, field_res, PKG)
    RESULTS["text_bn_xu_after_dari"] = txt_xu_dari
    _check(
        "bn_xu_dari_autospaces",
        txt_xu_dari.endswith("\u0964 "),
        f"Expected bn-XU EditText to end with '। ' after Dari key, got {txt_xu_dari!r}",
    )
    common.tap(xu_space["cx"], xu_space["cy"], wait=0.6)
    ns_xu_sp = _snap_ns("18_bn_xu_after_dari_space")
    txt_xu_sp = common.read_first_edit_text(ns_xu_sp, field_res, PKG)
    RESULTS["text_bn_xu_after_dari_space"] = txt_xu_sp
    _check(
        "bn_xu_dari_single_space_absorbed",
        txt_xu_sp.endswith("\u0964 ") and not txt_xu_sp.endswith("\u0964  "),
        f"Expected single Space after bn-XU '। ' to be absorbed, got {txt_xu_sp!r}",
    )

    _log("RESULT PASS")
    _finish(0)


if __name__ == "__main__":
    common.run_e2e_main(main, _fail, _log)

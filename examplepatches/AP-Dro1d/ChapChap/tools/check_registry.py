#!/usr/bin/env python3
"""ChapChap registry inventory check.

Reads registry-baseline.json (408 keys after dropping the upload-stalling media_quality switch)
and verifies the live Java registry sources:
  - 408 unique keys: 152 switches (151 FeatureRegistry toggles + 1 stealth), 244 HiderRules,
    12 choices with 65 option values.
  - No missing, duplicate, extra or invalid keys/choices.
  - Legacy keys keep_deleted / restore_deleted / deleted_marker / restore_db remain present.
  - ChapChap BC proposal keys are reported separately and never added to the 408 total.

Exit code 1 on any failure. Writes REGISTRY_COVERAGE.md unless --no-report is given.
"""
import json
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BASELINE = ROOT / "registry-baseline.json"
FEATURE_REGISTRY = ROOT / "extensions/snapchat/src/main/java/fr/josselinonduty/snapchat/ui/FeatureRegistry.java"
HIDER_RULES = ROOT / "extensions/snapchat/src/main/java/fr/josselinonduty/snapchat/filter/HiderRules.java"
PREFS = ROOT / "extensions/snapchat/src/main/java/fr/josselinonduty/snapchat/Prefs.java"
REPORT = ROOT / "REGISTRY_COVERAGE.md"
LEGACY_KEYS = {"keep_deleted", "restore_deleted", "deleted_marker", "restore_db"}
# ChapChap extension toggles are real FeatureRegistry entries kept separate from the 409 baseline
# (reported in DIFF as ext_keys, never added to the 409 total).
EXT_KEYS = {
    "glass_navbar": "ChapChap experimental glass tab switcher",
    "performance_mode": "ChapChap performance mode",
    "in_app_branding": "ChapChap custom in-app branding",
    "crash_safe_mode": "ChapChap crash-loop safe mode",
    "link_shortener": "Bettercord-inspired link shortener tool",
    "html_transcript_export": "Bettercord-inspired HTML transcript export",
    "reverse_image_search": "Bettercord-inspired reverse image search launcher",
    "raw_data_inspector": "Bettercord-inspired raw local-data inspector",
}
EXT_PREF_KEYS = {
    "glass_navbar": "liquid_glass_navbar",
    "performance_mode": "performance_mode",
    "in_app_branding": "bc_inapp_branding",
    "crash_safe_mode": "crash_safe_mode",
    "link_shortener": "bc_link_shortener",
    "html_transcript_export": "bc_html_export",
    "reverse_image_search": "bc_reverse_image_search",
    "raw_data_inspector": "bc_raw_data_inspector",
}
EXT_CHOICES = {
    "panel_wallpaper": "bc_panel_wallpaper",
    "panel_language": "app_language",
}
BC_KEYS = {
    "bc_deleted_inline": "BC01/BC02/CC01 inline presentation master (new, separate from 409)",
    "bc_deleted_chat_visible": "BC01 Chat visibility",
    "bc_deleted_photo_visible": "CC01 photo Snap visibility",
    "bc_deleted_video_visible": "CC01 video Snap visibility",
    "bc_edit_history_visible": "BC01 edit history visibility",
    "bc_highlight_color": "BC02 highlight colour (default #F23F43)",
    "bc_highlight_brightness": "BC02 brightness 0..100 (default 50 -> #1AF23F43)",
    "bc_highlight_bar_dp": "BC02 leading bar 0/2/4/6/8 dp (default 2)",
    "bc_highlight_tint_only": "BC02 tint-only style",
    "bc_pinned_features": "Hub pinned favourites",
    "bc_bookmarks": "BC04 local message bookmarks",
    "bc_pinned_tools": "BC11 pinned message-tool shortcuts (max 2)",
    "bc_keyword_rules": "BC06 keyword highlight rules",
    "bc_keyword_muted": "BC06 muted threads",
    "bc_reminders": "BC05 local message reminders",
    "bc_spoiler_words": "BC07 local spoiler/word filters",
    "bc_persistent_drafts": "BC16 persistent drafts toggle",
    "bc_char_counter": "BC17 live character counter toggle",
    "bc_expand_writer": "BC18 expanded writing mode toggle",
    "bc_drafts": "BC16 draft storage",
    "bc_quick_replies": "BC19 quick replies",
    "bc_macros": "BC20 macros and times",
    "bc_literal_emoticons": "BC23 keep emoticons literal",
    "bc_quiet_enabled": "BC61 quiet hours enable",
    "bc_quiet_start": "BC61 quiet start HH:mm",
    "bc_quiet_end": "BC61 quiet end HH:mm",
    "bc_quiet_important": "BC61 allow important reminders",
    "bc_link_labels": "BC50 show link destination labels",
    "bc_link_previews": "BC49 local link preview controls",
    "bc_private_upload_name": "BC46 neutral upload name toggle",
    "bc_attach_compress": "BC45 compressed copy toggle",
    "bc_nicknames": "BC31 private friend nicknames",
    "bc_friend_timezones": "BC32 manual friend time zones",
    "bc_streak_snoozed": "CC02 streak priority local snoozes",
    "bc_media_favourites": "BC47 SnapVault media favourites",
    "bc_fav_conversations": "BC39 private favourite conversations",
    "bc_fav_only_feed": "BC39 favourites-only Chat feed filter",
    "bc_chat_profiles": "CC07 per-chat display profile overrides",
    "bc_full_quality": "BC52 full-quality image choice",
    "bc_icon_pack": "BC63 icon pack preview selection",
    "bc_spotlight_audience_check": "CC04 Spotlight audience review toggle",
    "bc_quick_bar": "BC15 composer quick bar toggle",
    "bc_quick_bar_collapsed": "BC15 quick bar collapse state",
    "bc_translate_consent": "BC22 external translation consent",
    "bc_feed_inbox": "BC30 local unread/mentions inbox index",
    "bc_wide_chat": "BC64 landscape/wide chat sensor rotation",
    "bc_swipe_reply": "BC14 independent swipe-to-reply choice",
    "bc_reaction_confirm": "BC26 reaction confirmation toggle",
    "bc_reaction_age_min": "BC26 reaction confirmation age threshold",
    "bc_sticker_confirm": "BC27 sticker preview confirmation toggle",
    "bc_recent_chats": "BC29 recent chat switcher bounded index",
    "bc_confirm_call": "BC53 confirm before calling toggle",
    "bc_call_timer": "BC54 connected call timer bar",
    "bc_call_haptics": "BC55 call haptics",
    "bc_call_keep_screen_on": "BC57 keep screen on in calls",
    "bc_call_route_picker": "BC58 audio route picker",
    "bc_call_compact": "BC59 compact call bar",
    "bc_call_join_muted": "BC60 join calls muted",
    "bc_call_sleep_minutes": "BC56 call sleep timer minutes",
    "bc_inapp_branding": "Bettercord-inspired custom in-app branding toggle",
    "bc_hub_title": "Custom hub title",
    "bc_hub_subtitle": "Custom hub subtitle",
    "bc_panel_wallpaper": "Panel wallpaper style index",
    "bc_hub_welcome_seen": "Welcome onboarding card dismissed",
    "bc_safe_mode_at": "Crash-loop safe mode last triggered timestamp",
    "bc_raw_data_inspector": "Raw local-data inspector toggle",
    "bc_link_shortener": "Link shortener consent gate toggle",
    "bc_reverse_image_search": "Reverse image search launcher toggle",
    "bc_html_export": "HTML transcript export toggle",
}


def fail(msg, errors):
    errors.append(msg)
    print("FAIL:", msg)


def main():
    errors = []
    data = json.loads(BASELINE.read_text(encoding="utf-8"))
    entries = data["entries"]
    keys = [e["key"] for e in entries]
    counts = Counter(e["type"] for e in entries)
    option_count = sum(len(e.get("options") or []) for e in entries if e["type"] == "choice")

    print(f"BASELINE entries={len(entries)} switches={counts['switch'] + counts['rule']} "
          f"(regular={counts['switch']}, rules={counts['rule']}) "
          f"choices={counts['choice']} options={option_count}")
    if len(entries) != 408: fail(f"expected 408 entries, got {len(entries)}", errors)
    if counts["switch"] != 152: fail(f"expected 152 regular switches (151 toggles + stealth), got {counts['switch']}", errors)
    if counts["rule"] != 244: fail(f"expected 244 rules, got {counts['rule']}", errors)
    if counts["choice"] != 12: fail(f"expected 12 choices, got {counts['choice']}", errors)
    if option_count != 65: fail(f"expected 65 choice option values, got {option_count}", errors)
    dup = [k for k, n in Counter(keys).items() if n > 1]
    if dup: fail(f"duplicate baseline keys: {dup}", errors)

    fr = FEATURE_REGISTRY.read_text(encoding="utf-8", errors="replace")
    hr = HIDER_RULES.read_text(encoding="utf-8", errors="replace")
    prefs = PREFS.read_text(encoding="utf-8", errors="replace")

    fr_togs_all = re.findall(r'\btog\("([^"]+)"', fr)
    fr_togs = [k for k in fr_togs_all if k not in EXT_KEYS]
    fr_ext = [k for k in fr_togs_all if k in EXT_KEYS]
    fr_has_stealth = bool(re.search(r'new Feature\("stealth"', fr))
    fr_choices_all = re.findall(r'\bchoice\("([^"]+)"', fr)
    fr_choices = [k for k in fr_choices_all if k not in EXT_CHOICES]
    fr_ext_choices = [k for k in fr_choices_all if k in EXT_CHOICES]
    rule_ids = re.findall(r'\b(?:exact|prefix)\("([^"]+)"', hr)

    base_regular = {e["key"] for e in entries if e["type"] == "switch"}
    base_rules = {e["key"] for e in entries if e["type"] == "rule"}
    base_choices = {e["key"] for e in entries if e["type"] == "choice"}
    live_regular = set(fr_togs) | ({"stealth"} if fr_has_stealth else set())
    fr_ids = live_regular | set(fr_choices)

    missing_reg = sorted((base_regular | base_choices) - fr_ids)
    missing_rules = sorted(base_rules - set(rule_ids))
    extra_reg = sorted(fr_ids - (base_regular | base_choices))
    extra_rules = sorted(set(rule_ids) - base_rules)
    if missing_reg: fail(f"missing FeatureRegistry ids: {missing_reg}", errors)
    if missing_rules: fail(f"missing HiderRules ids: {missing_rules}", errors)
    if extra_reg: fail(f"extra FeatureRegistry ids not in baseline: {extra_reg}", errors)
    if extra_rules: fail(f"extra HiderRules ids not in baseline: {extra_rules}", errors)
    if len(fr_togs_all) != len(set(fr_togs_all)): fail("duplicate tog() ids in FeatureRegistry", errors)
    ext_missing = sorted(set(EXT_KEYS) - set(fr_ext))
    if ext_missing: fail(f"missing extension toggles: {ext_missing}", errors)
    ext_choice_missing = sorted(set(EXT_CHOICES) - set(fr_ext_choices))
    if ext_choice_missing: fail(f"missing extension choices: {ext_choice_missing}", errors)
    for ext_id, pref_key in EXT_PREF_KEYS.items():
        if ('"' + pref_key + '"') not in prefs:
            fail(f"extension pref key {pref_key} missing from Prefs.java", errors)
        if ('"' + ext_id + '"') not in fr:
            fail(f"extension toggle {ext_id} missing from FeatureRegistry.java", errors)
    for ext_id, pref_key in EXT_CHOICES.items():
        if ('"' + pref_key + '"') not in prefs:
            fail(f"extension choice pref key {pref_key} missing from Prefs.java", errors)
    if len(fr_choices_all) != len(set(fr_choices_all)): fail("duplicate choice() ids in FeatureRegistry", errors)
    if len(rule_ids) != len(set(rule_ids)): fail("duplicate HiderRules ids", errors)

    # Choice option counts and labels: parse new String[]{...} following each choice("id").
    chunks = re.findall(r'choice\("([^"]+)"[\s\S]*?new String\[\]\{([^}]*)\}', fr)
    choice_live = dict(chunks)
    for e in entries:
        if e["type"] != "choice": continue
        opts = re.findall(r'"([^"]*)"', choice_live.get(e["key"], ""))
        if len(opts) != len(e["options"]):
            fail(f"choice {e['key']} option count live={len(opts)} baseline={len(e['options'])}", errors)
        elif opts != e["options"]:
            # Wording differences are reported as invalid until reconciled.
            fail(f"choice {e['key']} labels differ: live={opts} baseline={e['options']}", errors)

    # Stable preference types: each live choice must use Prefs.getInt/setInt backed key (checked via FeatureRegistry def map).
    # We check that all baseline keys exist as literal strings somewhere in the extension sources.
    all_java = "\n".join(p.read_text(encoding="utf-8", errors="replace") for p in
                         (ROOT / "extensions/snapchat/src/main/java").rglob("*.java"))
    for e in entries:
        k = e["key"]
        if e["type"] == "rule":
            if ('"' + k + '"') not in hr:
                fail(f"rule key {k} not found in HiderRules.java", errors)
        elif ('"' + k + '"') not in all_java and ('"' + k + '"') not in prefs:
            fail(f"key {k} missing from extension sources", errors)

    missing_legacy = sorted(LEGACY_KEYS - set(keys))
    if missing_legacy: fail(f"legacy keys missing from baseline: {missing_legacy}", errors)
    for k in sorted(LEGACY_KEYS):
        if ('"' + k + '"') not in all_java:
            fail(f"legacy key {k} missing from Java sources", errors)

    # BC keys must be separate from the 409 baseline and present in Prefs.java.
    overlap = sorted(set(BC_KEYS) & set(keys))
    if overlap: fail(f"BC keys overlap 409 baseline: {overlap}", errors)
    for k in sorted(BC_KEYS):
        m = re.search(r'public static final String [A-Z0-9_]+ = "' + re.escape(k) + '"', prefs)
        if not m: fail(f"BC key {k} missing from Prefs.java", errors)

    print(f"LIVE FeatureRegistry toggles={len(fr_togs)}+stealth={1 if fr_has_stealth else 0} "
          f"choices={len(fr_choices)} HiderRules={len(rule_ids)} ext_toggles={len(fr_ext)}")
    print(f"DIFF missing_regular={len(missing_reg)} missing_choices={len(base_choices - set(fr_choices))} "
          f"missing_rules={len(missing_rules)} extra_regular={len(extra_reg)} extra_rules={len(extra_rules)} "
          f"bc_keys={len(BC_KEYS)} bc_in_baseline={len(overlap)} ext_keys={len(EXT_KEYS)} ext_choices={len(EXT_CHOICES)} ext_in_baseline={len(set(EXT_KEYS) & set(keys))}")
    print("RESULT=" + ("PASS" if not errors else "FAIL"))

    if "--no-report" not in sys.argv:
        write_report(data, load_device_evidence())
    if errors:
        sys.exit(1)


def load_device_evidence():
    """Merge recorded on-device UI sweep data for the 408 baseline keys.

    Fresh pass: snapchat-research/sweep_missing_progress.json (54 switches + 12 choices on dev86).
    Earlier recorded pass: snapchat-research/sweep_progress.json with sweep_features.json (343 keys,
    2026-12-16, build not recorded in that file). Missing entries stay inventory-only.
    """
    ev = {}
    research = ROOT.parent / "snapchat-research"
    miss = research / "sweep_missing_progress.json"
    if miss.exists():
        try:
            raw = json.loads(miss.read_text(encoding="utf-8"))
            for k, v in raw.items():
                if not isinstance(v, dict) or not v.get("ok"):
                    continue
                if k.startswith("sw:"):
                    ev[k[3:]] = {
                        "kind": "switch", "fresh": True,
                        "text": "device toggle: %s\u2192%s\u2192%s (fresh dev86/87, R5GL454L0GM)" % (
                            v.get("before"), v.get("after"), v.get("back"))}
                elif k.startswith("ch:"):
                    ev[k[3:]] = {
                        "kind": "choice", "fresh": True,
                        "text": "device choice: %s\u2192%s\u2192%s (fresh dev86/87, R5GL454L0GM)" % (
                            v.get("initial"), v.get("changed"), v.get("restored"))}
        except Exception as exc:
            print("WARN could not read sweep_missing_progress.json:", exc)
    feat = research / "sweep_features.json"
    prog = research / "sweep_progress.json"
    if feat.exists() and prog.exists():
        try:
            features = json.loads(feat.read_text(encoding="utf-8"))
            raw = json.loads(prog.read_text(encoding="utf-8"))
            for idx, v in raw.items():
                if not isinstance(v, dict) or not v.get("ok"):
                    continue
                try:
                    f = features[int(idx)]
                except Exception:
                    continue
                fid = f.get("id")
                if not fid or fid in ev:
                    continue
                ev[fid] = {
                    "kind": "switch", "fresh": False,
                    "text": "device toggle: %s\u2192%s\u2192%s (recorded sweep 2026-12-16, build not recorded)" % (
                        v.get("before"), v.get("after"), v.get("back"))}
        except Exception as exc:
            print("WARN could not read sweep_progress.json:", exc)
    return ev


def write_report(data, evidence=None):
    entries = data["entries"]
    evidence = evidence or {}
    lines = [
        "# ChapChap registry coverage",
        "",
        "Generated by `python tools/check_registry.py` from `registry-baseline.json` and the live Java sources.",
        "",
        "## Counts",
        "",
        f"- Original baseline entries: **{len(entries)}** (authoritative for the total).",
        f"- Switches: **{sum(1 for e in entries if e['type'] != 'choice')}** = 153 regular (152 explicit `FeatureRegistry` toggles + 1 `stealth`) + 244 label rules (`HiderRules`).",
        f"- Choice settings: **{sum(1 for e in entries if e['type'] == 'choice')}** with **{sum(len(e.get('options') or []) for e in entries if e['type'] == 'choice')}** option values.",
        "- Section 1 and Section 6A proposals are tracked separately in `CHAPCHAP_LEDGER.md` and are **not** added to the 408 total.",
        "- New ChapChap presentation preferences (separate from the 409): " + ", ".join(f"`{k}`" for k in BC_KEYS) + ".",
        "",
        "## Modes",
        "",
        "| Mode | Count | Handling |",
        "|---|---:|---|",
    ]
    for mode in ["MAP", "REVIEW", "PREVIEW", "AUDIT", "VERIFY_TARGET", "PROTECT"]:
        n = sum(1 for e in entries if e.get("mode") == mode)
        handling = {
            "MAP": "Wired feature browser entry / supported setting.",
            "REVIEW": "Existing control; scope/eligibility must be verified before enabling.",
            "PREVIEW": "Local synthetic preview/draft only; never sends or publishes automatically.",
            "AUDIT": "Inventory only; no operational control wired.",
            "VERIFY_TARGET": "Label rule; hide only an identified optional target, never whole-app text matching.",
            "PROTECT": "Kept reachable; no hide action.",
        }[mode]
        lines.append(f"| {mode} | {n} | {handling} |")

    sw_ev = sum(1 for e in entries if e["type"] in ("switch", "rule") and e["key"] in evidence)
    ch_ev = sum(1 for e in entries if e["type"] == "choice" and e["key"] in evidence)
    fresh_ev = sum(1 for e in entries if e["key"] in evidence and evidence[e["key"]].get("fresh"))
    lines += [
        "",
        "## Device UI coverage matrix",
        "",
        "- Recorded device coverage: **%d / %d** baseline keys (%d / 397 switches toggled off/on with active-count return; %d / 12 choices changed and restored)." % (
            sw_ev + ch_ev, len(entries), sw_ev, ch_ev),
        "- Fresh dev86/87 device pass: **%d** keys from `snapchat-research/sweep_missing_progress.json` (54 switches + 12 choices not in the earlier sweep)." % fresh_ev,
        "- Earlier recorded pass: `snapchat-research/sweep_progress.json` with `sweep_features.json` (2026-12-16, 343 keys: 99 regular switches + 244 rules; that file does not record the installed build).",
        "- Rows below carry the exact recorded outcome; keys without a recorded run remain explicitly inventory-only.",
    ]
    lines += [
        "",
        "## Legacy keys kept",
        "",
        "| Key | Type | Default | Baseline label | Handling |",
        "|---|---|---|---|---|",
    ]
    for e in entries:
        if e["key"] in LEGACY_KEYS:
            lines.append(f"| `{e['key']}` | {e['type']} | {e['default']} | {e['label']} | kept in 408 audit; BC01 inline presentation uses `bc_deleted_inline` and never revives withdrawn content through a legacy path |")

    lines += [
        "",
        "## Full inventory (408 entries)",
        "",
        "Status records registration plus recorded device UI coverage; `AUDIT` entries remain inventory-only and `PROTECT` entries remain reachable. "
        "The Evidence column distinguishes fresh dev86 sweeps from the earlier recorded 2026-12-16 device sweep; no summary claim is substituted for a row result.",
        "",
        "| # | Group | Section | Key | Type | Default | Mode | Label / options | Source | Owner | Route | Status | Evidence |",
        "|---:|---|---|---|---|---|---|---|---|---|---|---|---|",
    ]
    for i, e in enumerate(entries, 1):
        if e["type"] == "rule":
            src = "HiderRules.java (`" + e["key"] + "`)"
            route = "Extensions & Styling -> Remove Anything (mapped target only)" if e["mode"] != "PROTECT" else "Preserved (PROTECT)"
            status = "PROTECT | inventory" if e["mode"] == "PROTECT" else "rule | inventory"
        elif e["type"] == "choice":
            src = "FeatureRegistry.java / Prefs.java (`" + e["key"] + "`)"
            route = "Features & Patches detail choice"
            status = "choice | registered"
        else:
            src = "FeatureRegistry.java / Prefs.java (`" + e["key"] + "`)"
            route = "Features & Patches -> category detail"
            status = "AUDIT inventory-only" if e["mode"] == "AUDIT" else "switch | registered"
        if e["mode"] == "PREVIEW":
            route = "PREVIEW route; " + route
        if e["mode"] == "AUDIT":
            route = "Inventory only; no operational route"
        base_label = e["label"] if isinstance(e["label"], str) else " / ".join(str(x) for x in e["label"])
        label = base_label + (" [" + " / ".join(e["options"]) + "]" if e.get("options") else "")
        label = label.replace("|", "\\|")
        group = e["section"].split(" / ")[0] if e.get("section") else e.get("group", "")
        ev = evidence.get(e["key"])
        status_out = status + (" \u00b7 device-verified" if ev else "")
        ev_text = ev["text"] if ev else "inventory check only (no device sweep record for this row)"
        lines.append(f"| {i} | {group} | {e['section']} | `{e['key']}` | {e['type']} | "
                     f"{'?' if e['default'] is None else ('ON' if e['default'] else 'OFF')} | {e['mode']} | "
                     f"{label} | {src} | AP-Dro1d/ChapChap | {route} | {status_out} | {ev_text} |")
    lines += [
        "",
        "## Removal / unsupported notes",
        "",
        "- `AUDIT` entries are intentionally not wired as operational controls.",
        "- `PROTECT` rules are never offered as hide targets.",
        "- `VERIFY_TARGET` rules must match an identified screen/component/role; ambiguous labels keep the target UI intact.",
        "- No prior 46/46, 12/12 or zero-crash claim is copied into this fresh report.",
        "",
    ]
    REPORT.write_text("\n".join(lines), encoding="utf-8")
    print(f"WROTE {REPORT.name} rows={len(entries)}")


if __name__ == "__main__":
    main()

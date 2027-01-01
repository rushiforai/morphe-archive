#!/usr/bin/env python3
"""Cloud Android 15 KVM E2E verification for Offline Voice v2, real-audio ASR/NMT & Bangla AI (#191)."""
import argparse, json, os, pathlib, re, shlex, shutil, subprocess, sys, time, zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adb_e2e_common as common  # noqa: E402
from adb_e2e_common import compute_crop_diff, parse_meminfo_total_pss_kb  # noqa: E402

PKG = os.environ.get("PACKAGE_NAME", common.PKG)
MAIN_PKG = "com.aidev2024.ramblerbangla"
MAX_PSS_KB = 512_000
MIN_DATA_FREE_KB = 800_000

VISIBLE_ASR_PACKS = (
    "TinyASR Bangla",
    "Parakeet English",
    "Whisper Small (99 Languages)",
)
NMT_SECTION_TITLE = "On-Device NMT packs (optional)"
NMT_BN_EN_TITLE = "Offline NMT: Bangla -> English"
ADVANCED_SECTION_TITLE = "Advanced options"
PRIMARY_PACK_TITLE = "TinyASR Bangla"
PRIMARY_PACK_ID = "tinyasr-bn-int4"
SELFTEST_OUT_NAME = "offline-selftest-result.json"
SELFTEST_PREFIX = "dev.abotmaker.ramblerenhancements.OFFLINE_SELFTEST_"
LLM_SELFTEST_OUT_NAME = "selftest_llm_result.json"
EXTRA_SELFTEST_LLM_PACK = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_PACK"
EXTRA_SELFTEST_LLM_MODE = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_MODE"
EXTRA_SELFTEST_LLM_TEXT = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_TEXT"
EXTRA_SELFTEST_LLM_CONTEXT = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_CONTEXT"
EXTRA_SELFTEST_CHECK_CONTEXT_SERVICES = "dev.abotmaker.ramblerenhancements.SELFTEST_CHECK_CONTEXT_SERVICES"
LLM_PACK_QWEN3_06B_ID = "bangla-llm-qwen3-0.6b-q4km"
LLM_PACK_QWEN3_17B_ID = "bangla-llm-qwen3-1.7b-q4km"
LLM_PACK_06B_LABEL = "Qwen3 0.6B"
LLM_PACK_17B_LABEL = "Qwen3 1.7B"
NLS_COMPONENT_SUFFIX = "dev.abotmaker.ramblerenhancements.RamblerBanglaNotificationListenerService"
A11Y_COMPONENT_SUFFIX = "dev.abotmaker.ramblerenhancements.RamblerBanglaContextAccessibilityService"
HEX_LLM_ASSET_NAME = "libhexllm.so.gz"
BN_DIGITS = ("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০")
BANGLA_CHAR_RE = re.compile(r"[\u0980-\u09FF]")
OTP_SENSITIVE_RE = re.compile(
    r"(?:\b(?:otp|one[-\s]?time|verification|verify|passcode|password|passwd|pin|cvv|cvc|2fa|mfa)\b|"
    r"ওটিপি|ভেরিফিকেশন|পাসওয়ার্ড).{0,24}[0-9\u09E6-\u09EF]{4,8}|^\s*[0-9\u09E6-\u09EF]{4,8}\s*$",
    re.I,
)
LLM_SELFTEST_SPECS = (
    ("formal", "তুমি কেমন আছো? কালকে একটু আসো।", ""),
    ("summarize", "আজ অফিসে নতুন প্রজেক্ট নিয়ে আলোচনা হয়েছে। সবাই সময়মতো কাজ শেষ করবে।", ""),
    ("draft_reply", "", "আজকে কখন মিটিং হবে?"),
)
TEST_BN_NOTIF_TEXT = "আজকে কখন মিটিং হবে?"
TEST_OTP_NOTIF_TEXT = "Your OTP is 482910"
ENGINE_SPECS = (
    # (label, pack_title, is_nmt, engine_id, lang, wav_name, accuracy_mode, translate_src, translate_dst, timeout_s)
    ("tinyasr_bn", PRIMARY_PACK_TITLE, False, "tinyasr_bn", "bn", "bn_test.wav", "bn", None, None, 180.0),
    ("parakeet_en", "Parakeet English", False, "parakeet_tdt_v2", "en", "en_test.wav", "en", None, None, 180.0),
    ("whisper_small_en", "Whisper Small (99 Languages)", False, "hex_whisper_small", "en", "en_test.wav", "en", None, None, 240.0),
    ("whisper_small_es", "Whisper Small (99 Languages)", False, "hex_whisper_small", "es", "es_test.wav", "es", None, None, 240.0),
    ("nmt_bn_en", NMT_BN_EN_TITLE, True, "tinyasr_bn", "bn", "bn_test.wav", "nmt", "bn", "en", 180.0),
)
EN_KEYWORDS = ("hello", "test", "offline", "voice", "typing")
ES_KEYWORDS = ("hola", "esta", "prueba", "dictado", "conex")
BN_KEYWORDS = ("বাংলা", "কথা", "আমি", "সোনার", "ভালোবাসি")
BN_ROMANIZED_KEYWORDS = ("ami", "bangla", "amar", "shonar", "sonar", "tomai", "balu", "bhalo", "bolchi", "bolci", "kotha")

OFFLINE_OVERLAY_RE = re.compile(
    r"Listening offline|Formatting locally|Cancel offline dictation|Finish offline dictation|Download Model|Open Hex voice menu|Configure offline translation|Offline dictation|Mic is muted or in use",
    re.I,
)
CLUTTER_PILL_RE = re.compile(
    r"Listening offline|Cancel offline dictation|Finish offline dictation|Configure offline translation|Translate",
    re.I,
)
MIC_ICON_DESC_RE = re.compile(r"^(Use voice typing|Voice input|Voice typing)$", re.I)
HEX_MENU_RE = re.compile(r"^Hex menu$", re.I)
HEX_MENU_DONE_RE = re.compile(r"^Done$", re.I)
SPACEBAR_DESC_RE = re.compile(r"^(space|space\s*bar|spacebar)$", re.I)
SPACEBAR_RES_RE = re.compile(r"(key_pos_space|space_bar)", re.I)
OFFLINE_NATIVE_LIB_RE = re.compile(r"(libonnxruntime|libsherpa|libhexspeech|libhexllm|libtinyasr|rambler_shobdo|offline_voice)", re.I)
UNSATISFIED_LINK_RE = re.compile(r"\bUnsatisfiedLinkError\b")
BENIGN_STOCK_UNSATISFIED_RE = re.compile(r"NativeLibHelper\b.*\b(?:lib)?dictation_jni(?:\.so)?\b", re.I)
NATIVE_CRASH_RE = re.compile(r"\b(SIGSEGV|SIGILL|SIGABRT|Fatal signal)\b")


def format_remote_shell_cmd(args: list[str]) -> str:
    return " ".join(shlex.quote(str(a)) for a in args)


def mic_wheel_sector_target(screen_w: int, mic_cx: int, mic_cy: int, density: float, sector: str) -> tuple[int, int]:
    """Compute screen target coordinates for a Mic Radial Wheel sector matching RamblerRadialWheelView."""
    import math
    angles = {"rambler_plus": 210.0, "standard": 270.0, "offline": 330.0, "translate": 45.0, "settings": 135.0}
    pad = 126.0 * density
    wc_x = max(pad, min(float(screen_w) - pad, float(mic_cx)))
    wc_y = float(mic_cy)
    rad = math.radians(angles[sector])
    r = 85.0 * density
    return (int(round(wc_x + math.cos(rad) * r)), int(round(wc_y + math.sin(rad) * r)))


def await_waveform_header_diff(
    idle_png: str,
    listen_png: str,
    listen_nodes: list[dict],
    hdr_box: tuple[int, int, int, int],
    pkg: str,
    snap_retry_fn,
    *,
    diff_fn=compute_crop_diff,
    sleep_fn=time.sleep,
    max_retries: int = 3,
    retry_wait_s: float = 0.7,
) -> tuple[str, list[dict], dict | None, dict | None]:
    muted_banner = common.find_node(listen_nodes, r"Mic is muted or in use", ("text", "desc"), pkg)
    if muted_banner:
        return listen_png, listen_nodes, muted_banner, None
    wave_diff = diff_fn(idle_png, listen_png, hdr_box)
    for attempt in range(1, max_retries + 1):
        if wave_diff["changed_pixels"] > 0:
            return listen_png, listen_nodes, None, wave_diff
        sleep_fn(retry_wait_s)
        listen_png, listen_nodes = snap_retry_fn(f"offline-normal-listening-retry-{attempt}")
        muted_banner = common.find_node(listen_nodes, r"Mic is muted or in use", ("text", "desc"), pkg)
        if muted_banner:
            return listen_png, listen_nodes, muted_banner, wave_diff
        wave_diff = diff_fn(idle_png, listen_png, hdr_box)
    return listen_png, listen_nodes, None, wave_diff


def find_nav_bar_top(nodes: list[dict], screen_h: int) -> int:
    min_y = int(screen_h * 0.85)
    tops = [
        n["b"][1] for n in nodes
        if n["b"][1] >= min_y and n["b"][3] > n["b"][1] and (n.get("pkg") or "") == "com.android.systemui"
        and (
            "navigation" in (r := n.get("res") or "") or "navbar" in r
            or r.endswith((":id/back", ":id/home", ":id/recent_apps"))
            or (n.get("desc") or "").lower() in ("back", "home", "overview", "recents")
        )
    ]
    return min(tops) if tops else max(0, screen_h - 120)


def assert_no_navbar_overlap(nodes: list[dict], screen_h: int, pkg: str = PKG) -> tuple[int, list[dict]]:
    nav_top = find_nav_bar_top(nodes, screen_h)
    overlaps = [
        {"label": lbl, "bounds": list(n["b"]), "nav_top": nav_top}
        for n in nodes
        if n.get("pkg") == pkg and n.get("w", 0) > 0 and n.get("h", 0) > 0
        and OFFLINE_OVERLAY_RE.search(lbl := f"{n.get('text') or ''} {n.get('desc') or ''}".strip())
        and n["b"][3] > nav_top + 4
    ]
    return nav_top, overlaps


def parse_df_avail_kb(output: str) -> int | None:
    data_lines = [ln for ln in (output or "").splitlines()[1:] if ln.strip()]
    for ln in data_lines:
        parts = ln.split()
        if len(parts) >= 5 and parts[1].isdigit() and parts[2].isdigit() and parts[3].isdigit():
            return int(parts[3])
    tokens = [t for ln in data_lines for t in ln.split()]
    if len(tokens) >= 5 and tokens[1].isdigit() and tokens[2].isdigit() and tokens[3].isdigit():
        return int(tokens[3])
    return None


def find_spacebar_node(nodes: list[dict], screen_w: int, screen_h: int, pkg: str = PKG) -> dict | None:
    labeled = [
        n for n in nodes
        if n.get("pkg") == pkg and n.get("w", 0) >= int(screen_w * 0.20) and n.get("h", 0) >= 30
        and (SPACEBAR_RES_RE.search(n.get("res") or "") or SPACEBAR_DESC_RE.search((n.get("desc") or "").strip()) or SPACEBAR_DESC_RE.search((n.get("text") or "").strip()))
    ]
    if labeled:
        return max(labeled, key=lambda n: n["w"])
    geo = [
        n for n in nodes
        if n.get("pkg") == pkg and n.get("w", 0) >= int(screen_w * 0.25)
        and 40 <= n.get("h", 0) <= int(screen_h * 0.14)
        and n.get("cy", 0) >= int(screen_h * 0.72)
        and int(screen_w * 0.25) <= n.get("cx", 0) <= int(screen_w * 0.75)
    ]
    return max(geo, key=lambda n: (n["w"], n["cy"])) if geo else None


def find_selector_radio(nodes: list[dict], mode_regex: str, pkg: str = PKG) -> dict | None:
    direct = next(
        (n for n in nodes if n.get("pkg") == pkg and (n.get("cls") or "").endswith("RadioButton")
         and re.search(mode_regex, f"{n.get('text') or ''} {n.get('desc') or ''}".strip(), re.I)),
        None,
    )
    if direct is not None:
        return direct
    label = common.find_node(nodes, mode_regex, ("text", "desc"), pkg=pkg)
    if not label:
        return None
    max_dy = max(180, int(label.get("h") or 0) * 3)
    radios = [
        n for n in nodes
        if n.get("pkg") == pkg and (n.get("cls") or "").endswith("RadioButton")
        and abs(int(n.get("cy") or 0) - int(label.get("cy") or 0)) <= max_dy
    ]
    return min(radios, key=lambda n: abs(int(n.get("cy") or 0) - int(label.get("cy") or 0))) if radios else None


def pack_row_pattern(pack_title: str) -> str:
    return r"^" + re.escape(pack_title) + r"[^,]*,\s*(?:installed|tap to download)"


def is_pack_installed_in_nodes(nodes: list[dict], pack_title: str, pkg: str = PKG) -> bool:
    pat = r"^" + re.escape(pack_title) + r"[^,]*,\s*installed"
    return bool(common.find_node(nodes, pat, ("desc",), pkg=pkg))


def validate_selftest_result(label: str, data: dict, mode: str) -> None:
    if not isinstance(data, dict):
        raise ValueError(f"[{label}] selftest payload is not a JSON object: {type(data).__name__}")
    ping = data.get("ping") if isinstance(data.get("ping"), dict) else {}
    if ping.get("ok") is not True or ping.get("nativeLoaded") is not True or ping.get("hexSpeechLoaded") is not True:
        raise AssertionError(f"[{label}] ping health check failed: {ping!r}")
    if ping.get("process") != ":offline_voice":
        raise AssertionError(f"[{label}] expected isolated process ':offline_voice', got {ping.get('process')!r}")
    if not str(ping.get("ortVersion") or "").strip():
        raise AssertionError(f"[{label}] missing ping.ortVersion: {ping!r}")
    if data.get("ok") is not True or data.get("error"):
        raise AssertionError(f"[{label}] selftest failed: ok={data.get('ok')!r} error={data.get('error')!r}")

    transcript = str(data.get("formattedTranscript") or data.get("rawTranscript") or data.get("transcript") or "").strip()
    if label.startswith("dual_"):
        if data.get("engine") != "auto" or data.get("packId") not in (PRIMARY_PACK_ID, "zipformer-bn-v2-int8"):
            raise AssertionError(f"[{label}] expected Auto with TinyASR/Zipformer primary, got {data.get('engine')}/{data.get('packId')}")
    if mode == "en":
        low = transcript.lower()
        hits = [w for w in EN_KEYWORDS if w in low]
        if len(hits) < 3:
            raise AssertionError(f"[{label}] English accuracy too low (hits={hits}): {transcript!r}")
    elif mode == "es":
        low = transcript.lower()
        hits = [w for w in ES_KEYWORDS if w in low]
        if len(hits) < 2:
            raise AssertionError(f"[{label}] Spanish accuracy too low (hits={hits}): {transcript!r}")
    elif mode == "bn":
        if label == "tinyasr_bn" and data.get("packId") not in (None, "", PRIMARY_PACK_ID):
            raise AssertionError(f"[{label}] expected {PRIMARY_PACK_ID} pack, got {data.get('packId')!r}")
        if label == "zipformer_bn" and data.get("packId") not in (None, "", "zipformer-bn-v2-int8"):
            raise AssertionError(f"[{label}] expected zipformer-bn-v2-int8 pack, got {data.get('packId')!r}")
        bn_chars = re.findall(r"[\u0980-\u09FF]", transcript)
        hits = [w for w in BN_KEYWORDS if w in transcript]
        if len(bn_chars) < 6 or not hits:
            raise AssertionError(f"[{label}] Bangla accuracy too low (bn_chars={len(bn_chars)}, hits={hits}): {transcript!r}")
    elif mode == "bn_or_romanized":
        bn_chars = re.findall(r"[\u0980-\u09FF]", transcript)
        bn_hits = [w for w in BN_KEYWORDS if w in transcript]
        rom_hits = [w for w in BN_ROMANIZED_KEYWORDS if w in transcript.lower()]
        if not ((len(bn_chars) >= 6 and bn_hits) or len(rom_hits) >= 3):
            raise AssertionError(
                f"[{label}] Bangla/romanized accuracy too low (bn_chars={len(bn_chars)}, bn_hits={bn_hits}, rom_hits={rom_hits}): {transcript!r}"
            )
    elif mode == "bn_mix":
        bn_chars = re.findall(r"[\u0980-\u09FF]", transcript)
        en_words = re.findall(r"[A-Za-z]{3,}", transcript)
        if not bn_chars or not en_words:
            raise AssertionError(
                f"[{label}] Mix BN+EN fusion must contain both Bengali and English words (bn_chars={len(bn_chars)}, en_words={en_words}): {transcript!r}"
            )
        # A bilingual-looking result can still drop a whole word at a switch.
        if label == "dual_mix_bn_en" and not re.search(r"আজকে.*office.*নতুন.*project.*নিয়ে.*meeting.*আছে.*final\s+file\s*টা.*email.*করে.*দিও", transcript, re.I):
            raise AssertionError(f"[{label}] missing or reordered mixed words: {transcript!r}")
        if label == "dual_switch" and not re.search(r"আমি.*আজকে.*office.*যাব.*তারপর.*online.*meeting.*কর", transcript, re.I):
            raise AssertionError(f"[{label}] native words lost around switches: {transcript!r}")
    elif mode == "bn_phonetic":
        bn_chars = re.findall(r"[\u0980-\u09FF]", transcript)
        if len(bn_chars) < 4:
            raise AssertionError(
                f"[{label}] English-on-Bangla phonetic output must contain Bengali Unicode (bn_chars={len(bn_chars)}): {transcript!r}"
            )
    elif mode == "nmt":
        translated = data.get("translatedText") if data.get("translatedText") is not None else (data.get("translated_text") or "")
        translated_s = str(translated).strip()
        if not re.search(r"[A-Za-z]{2,}", translated_s):
            raise AssertionError(f"[{label}] Offline NMT did not produce ASCII English output: {translated_s!r}")


def has_bangla_unicode(text: str, min_chars: int = 2) -> bool:
    return len(BANGLA_CHAR_RE.findall(str(text or ""))) >= min_chars


def is_otp_or_sensitive_text(text: str) -> bool:
    return bool(OTP_SENSITIVE_RE.search(str(text or "").strip()))


def validate_llm_selftest_result(label: str, data: dict) -> str:
    if not isinstance(data, dict):
        raise ValueError(f"[{label}] LLM selftest payload is not a JSON object: {type(data).__name__}")
    ping = data.get("ping") if isinstance(data.get("ping"), dict) else {}
    hex_ok = (data.get("hexLlmAvailable") is True) or (ping.get("hexLlmAvailable") is True)
    if not hex_ok:
        raise AssertionError(
            f"[{label}] hexLlmAvailable must be true (top-level or ping), got "
            f"hexLlmAvailable={data.get('hexLlmAvailable')!r} ping={ping!r}"
        )
    if ping.get("process") not in (None, "", ":offline_voice"):
        raise AssertionError(f"[{label}] expected ':offline_voice' process, got {ping.get('process')!r}")
    if data.get("ok") is not True or data.get("error"):
        raise AssertionError(f"[{label}] LLM selftest failed: ok={data.get('ok')!r} error={data.get('error')!r}")
    if data.get("usedLlm") is not True:
        raise AssertionError(f"[{label}] expected usedLlm=true, got {data.get('usedLlm')!r}")
    output = str(
        data.get("output") or data.get("rewritten") or data.get("text") or data.get("result") or ""
    ).strip()
    if not has_bangla_unicode(output, min_chars=2):
        raise AssertionError(f"[{label}] LLM output lacks genuine Bengali Unicode text: {output!r}")
    return output


def validate_context_services_result(
    data: dict,
    *,
    expect_a11y_granted: bool = False,
    expect_bn_snippet: str = "",
    reject_otp_token: str = "482910",
) -> None:
    if not isinstance(data, dict):
        raise ValueError(f"context services payload is not a JSON object: {type(data).__name__}")
    if data.get("ok") is False or data.get("error"):
        raise AssertionError(f"context services check failed: ok={data.get('ok')!r} error={data.get('error')!r}")
    captured = str(
        data.get("notifContext")
        or data.get("recentNotification")
        or data.get("notificationContext")
        or data.get("capturedNotification")
        or ""
    ).strip()
    if expect_bn_snippet:
        if data.get("notifGranted") is False:
            raise AssertionError(f"Expected notifGranted=true when checking Bangla notification, got {data!r}")
        if not has_bangla_unicode(captured, min_chars=2) or expect_bn_snippet not in captured:
            raise AssertionError(f"Expected Bangla notification {expect_bn_snippet!r} to be captured, got {captured!r}")
    if reject_otp_token and (reject_otp_token in captured or is_otp_or_sensitive_text(captured)):
        raise AssertionError(f"Sensitive/OTP notification leaked into captured context: {captured!r}")
    if expect_a11y_granted and data.get("a11yGranted") is not True:
        raise AssertionError(f"Expected a11yGranted=true, got {data!r}")


def apk_contains_asset(apk_path: str, asset_suffix: str = HEX_LLM_ASSET_NAME) -> bool:
    if not apk_path or not os.path.isfile(apk_path):
        return False
    with zipfile.ZipFile(apk_path) as zf:
        return any(name.endswith(asset_suffix) for name in zf.namelist())


def is_main_offline_unlocked(main_release_tag: str = "", main_apk_path: str = "") -> bool:
    raw = str(main_release_tag or "").strip()
    if raw:
        if raw.lower() == "latest":
            return True
        m = re.search(r"(\d+)\.(\d+)\.(\d+)", raw)
        return True if not m else tuple(map(int, m.groups())) >= (42, 0, 0)
    base = os.path.basename(str(main_apk_path or ""))
    m = re.search(r"v?(\d+)\.(\d+)\.(\d+)", base)
    return True if not m else tuple(map(int, m.groups())) >= (42, 0, 0)


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    ap = argparse.ArgumentParser(description="Run Offline Voice v2 & Bangla AI Android 15 KVM E2E.")
    ap.add_argument("--out-dir", default="offline-voice-ai-artifacts")
    ap.add_argument("--package", default=os.environ.get("PACKAGE_NAME", PKG))
    ap.add_argument("--audio-dir", default="", help="Directory containing 16 kHz mono PCM16 en_test.wav, bn_test.wav, and es_test.wav")
    ap.add_argument("--verify-all-engines", action="store_true", help="Download and run real-audio selftest across all offline ASR/NMT engines")
    ap.add_argument("--verify-bangla-llm", action="store_true", help="Verify optional Bangla LLM (llama.cpp + Qwen3 0.6B GGUF) and NLS/A11y context services")
    ap.add_argument("--apk-path", default="", help="Optional local APK path for static asset checks (e.g. libhexllm.so.gz)")
    ap.add_argument("--coexist-main-apk", default="", help="Optional path to main com.aidev2024.ramblerbangla APK for side-by-side coexistence check")
    ap.add_argument("--coexist-main-tag", default="", help="Optional release tag of the main coexistence APK (v42.0.0+ has Offline unlocked; <v42 stays Coming soon)")
    return ap.parse_args(argv)


def scan_offline_logcat_errors(logcat_text: str, pkg: str = PKG) -> dict:
    scan = common.scan_logcat_errors(logcat_text, pkg)
    lines = (logcat_text or "").splitlines()
    esc = re.escape(pkg)
    pkg_pids = (
        set(re.findall(r"Start proc (\d+):" + esc + r"(?::[^\s/]+)?\b", logcat_text or ""))
        | set(re.findall(r"Process:\s*" + esc + r"(?::[^\s,]+)?,\s*PID:\s*(\d+)", logcat_text or ""))
    )
    art_hits = [ln for ln in (scan.get("art_errors") or []) if not BENIGN_STOCK_UNSATISFIED_RE.search(ln)]
    seen_art = set(art_hits)
    native_hits: list[str] = []
    seen_native: set[str] = set()
    pid_mention_re = re.compile(r"\bpid[: ]+(" + "|".join(re.escape(p) for p in sorted(pkg_pids)) + r")\b", re.I) if pkg_pids else None

    for idx, line in enumerate(lines):
        if UNSATISFIED_LINK_RE.search(line) and not BENIGN_STOCK_UNSATISFIED_RE.search(line):
            m = common.LOGCAT_PID_RE.match(line)
            pid = m.group(1) if m else None
            raw_w = lines[max(0, idx - 2) : min(len(lines), idx + 8)]
            w = "\n".join(wl for wl in raw_w if pid is None or (m2 := common.LOGCAT_PID_RE.match(wl)) is None or m2.group(1) == pid)
            if (pid is not None and pid in pkg_pids) or pkg in w or OFFLINE_NATIVE_LIB_RE.search(w):
                s = line.strip()
                if s not in seen_art:
                    seen_art.add(s); art_hits.append(s)
        if NATIVE_CRASH_RE.search(line):
            w = "\n".join(lines[max(0, idx - 4) : min(len(lines), idx + 20)])
            m = common.LOGCAT_PID_RE.match(line)
            pid = m.group(1) if m else None
            if (pid is not None and pid in pkg_pids) or pkg in w or OFFLINE_NATIVE_LIB_RE.search(w) or (pid_mention_re and pid_mention_re.search(w)):
                s = line.strip()
                if s not in seen_native:
                    seen_native.add(s); native_hits.append(s)

    scan["art_errors"] = art_hits[:20]
    scan["native_crashes"] = native_hits[:20]
    return scan


class OfflineVoiceAiDriver:
    def __init__(
        self,
        out_dir: str,
        pkg: str = PKG,
        *,
        audio_dir: str = "",
        verify_all_engines: bool = False,
        verify_bangla_llm: bool = False,
        apk_path: str = "",
        coexist_main_apk: str = "",
        coexist_main_tag: str = "",
    ) -> None:
        self.out_dir, self.pkg, self.step = os.path.abspath(out_dir), pkg, 0
        self.audio_dir = os.path.abspath(audio_dir) if audio_dir else ""
        self.verify_all_engines = verify_all_engines
        self.verify_bangla_llm = verify_bangla_llm
        self.apk_path = os.path.abspath(apk_path) if apk_path else ""
        self.coexist_main_apk = os.path.abspath(coexist_main_apk) if coexist_main_apk else ""
        self.coexist_main_tag = str(coexist_main_tag or "").strip()
        self._installed_non_shobdo: list[tuple[str, bool]] = []
        self.screens_dir = os.path.join(self.out_dir, "screenshots")
        os.makedirs(self.screens_dir, exist_ok=True)
        self.results = {"package": pkg, "passed": False, "checks": {}, "screenshots": [], "errors": []}
        self.screen_w, self.screen_h = common.get_screen_size()

    def log(self, msg: str) -> None:
        common.log(msg, out_dir=self.out_dir, console_prefix="[offline-voice-ai-e2e] ")

    def adb(self, args: str, timeout: int = 45) -> str:
        rc, out, err = common.sh_raw(f"adb {args}", timeout=timeout)
        if rc != 0 and err.strip():
            self.log(f"adb rc={rc}: {args} -> {err.strip()[:200]}")
        return out

    def capture_screencap_only(self, name: str) -> str:
        self.step += 1; fname = f"{self.step:02d}-{name}.png"
        png = os.path.join(self.screens_dir, fname)
        common.sh_raw(f"adb exec-out screencap -p > {shlex.quote(png)}", timeout=25)
        self.results["screenshots"].append(fname)
        return png

    def snap(self, name: str, *, return_xml: bool = False) -> tuple[str, list[dict]]:
        png = self.capture_screencap_only(name)
        xml = common.dump_uiautomator_xml(remote="/sdcard/ov_dump.xml", adb_fn=self.adb)
        pathlib.Path(png).with_suffix(".xml").write_text(xml, encoding="utf-8")
        return (xml if return_xml else png), common.parse_nodes(xml)

    def tap(self, x: int, y: int, wait: float = 1.1) -> None:
        common.tap(x, y, wait=wait, adb_fn=self.adb)

    def tap_node(self, node: dict, wait: float = 1.1) -> None:
        self.tap(node["cx"], node["cy"], wait=wait)

    def swipe(self, x1: int, y1: int, x2: int, y2: int, dur: int = 320, wait: float = 0.9) -> None:
        common.fast_drag(x1, y1, x2, y2, duration_ms=dur, wait=wait, adb_fn=self.adb)

    def press_back(self, wait: float = 1.0) -> None:
        common.press_back(wait=wait, adb_fn=self.adb)

    def fail(self, msg: str) -> None:
        self.results["errors"].append(msg); self.log(f"FAIL: {msg}"); raise RuntimeError(msg)

    def scroll_find(self, pattern: str, label: str, max_scrolls: int = 6, pkg: str | None = None):
        return common.scroll_find(
            lambda n, _a: self.snap(n)[1],
            lambda: self.swipe(self.screen_w // 2, int(self.screen_h * 0.78), self.screen_w // 2, int(self.screen_h * 0.28)),
            pattern, label, max_scrolls=max_scrolls, pkg=pkg,
        )

    def enable_ime_and_grant_mic(self) -> str:
        ime_id = common.wait_and_enable_ime(self.pkg, retries=10, interval=2.0, clear_logcat=False) or self.fail(f"No IME registered for {self.pkg}")
        self.adb(f"shell pm grant {self.pkg} android.permission.RECORD_AUDIO")
        self.results["checks"].update({"ime_id": ime_id, "mic_permission_granted": True})
        return ime_id

    def launch_gboard_home(self, snap_label: str = "gboard-home", pkg: str | None = None) -> list[dict]:
        return common.launch_gboard_home(
            pkg or self.pkg, lambda n, _a: self.snap(n)[1], label=snap_label,
            ready_re=r"^Voice typing$|^Languages$|^Patches$",
            onboard_re=r"^(Done|Skip|Get started|Continue|Allow|Next|While using the app|Close app)$",
            adb_fn=self.adb, tap_fn=lambda b, _l: self.tap_node(b, wait=1.5), sleep_s=2.4,
        )

    def select_voice_mode(self, mode_regex: str, radio_name: str) -> list[dict]:
        self.launch_gboard_home("gboard-home")
        vt_row, _ = self.scroll_find(r"^Voice typing$", "find-voice-typing", max_scrolls=5)
        self.tap_node(vt_row or self.fail("'Voice typing' row missing in Gboard Settings"), wait=1.4)
        vt_nodes = self.snap("voice-typing-selector")[1]
        if common.find_node(vt_nodes, r"Coming soon", pkg=self.pkg):
            self.fail("Unexpected 'Coming soon' text still shown inside Voice typing selector")
        self.tap_node(common.find_node(vt_nodes, mode_regex, pkg=self.pkg) or self.fail(f"Voice typing option {mode_regex!r} missing"), wait=1.0)
        after = self.snap(f"voice-mode-{radio_name}")[1]
        if radio_name == "offline" and common.find_node(after, r"^Download TinyASR Bangla\?$", ("text", "desc"), pkg=self.pkg):
            dl_btn = common.find_node(after, r"^Download \(34\.2 MB\)$", ("text", "desc"), pkg=self.pkg)
            later_btn = common.find_node(after, r"^Later$", ("text", "desc"), pkg=self.pkg)
            if not dl_btn or not later_btn:
                self.fail(f"First-time TinyASR download dialog missing expected buttons: dl={dl_btn!r} later={later_btn!r}")
            self.results["checks"]["first_time_download_dialog_shown"] = True
            self.tap_node(later_btn, wait=0.8)
            after = self.snap(f"voice-mode-{radio_name}-after-dismiss")[1]
        radio = find_selector_radio(after, mode_regex, self.pkg)
        if not radio or not radio.get("checked"):
            self.fail(f"RadioButton for {radio_name} did not become checked after tap: {radio!r}")
        return after

    def launch_rambler_hub(self, snap_label: str = "rambler-hub", pkg: str | None = None) -> list[dict]:
        target_pkg = pkg or self.pkg
        out, ns = common.launch_rambler_hub(target_pkg, lambda n, _a: self.snap(n)[1], label=snap_label, adb_fn=self.adb, sleep_s=2.2)
        if "SecurityException" in out or "Permission Denial" in out:
            for pat, lbl, w in ((r"^Patches$", "fallback-find-patches", 1.4), (r"Rambler & Voice", "fallback-rambler-voice", 1.4), (r"Rambler Bangla & Voice", "fallback-rambler-hub", 1.8)):
                if not (row := self.scroll_find(pat, lbl, max_scrolls=5, pkg=target_pkg)[0]):
                    break
                self.tap_node(row, wait=w)
            ns = self.snap(snap_label)[1]
        return ns

    def open_hub_section(self, pattern: str, label: str, *, wait: float = 1.4, reject_coming_soon: bool = False) -> tuple[dict, list[dict]]:
        self.launch_rambler_hub(f"hub-{label}")
        row, hub_nodes = self.scroll_find(pattern, f"find-{label}", max_scrolls=5, pkg=self.pkg)
        if not row:
            self.fail(f"{pattern!r} row missing on Rambler Hub")
        if reject_coming_soon and common.find_node(hub_nodes, r"Coming soon", pkg=self.pkg):
            self.fail(f"{pattern!r} row still shows 'Coming soon'")
        self.tap_node(row, wait=wait)
        return row, self.snap(label)[1]

    def inflate_normal_keyboard(self, label: str) -> tuple[str, list[dict], dict]:
        for _ in range(2):
            cur = self.snap(f"{label}-precheck")[1]
            if (tb := common.find_node(cur, common.TOOLBAR_DESC_RE, ("desc",), self.pkg)):
                self.tap(*common.toolbar_button_center(tb["b"], tb["h"] > tb["w"], "keyboard"), wait=1.1)
            elif (orb := common.find_node(cur, common.ORB_DESC_RE, ("desc",), self.pkg)):
                common.radial_wheel_gesture(orb["cx"], orb["cy"], orb["cx"], orb["cy"] + max(160, int(round(orb["w"] * 1.15))), hold_secs=0.45); time.sleep(1.2)
            else:
                break
        if not common.open_text_field(pkg=self.pkg, attempts=8, sleep_s=2.2, clear_task=True, tap_wait=1.8, snap_fn=lambda n: self.snap(f"{label}-{n}")[1]):
            self.fail("Could not locate EditText field to inflate IME")
        png, kb_nodes = self.snap(label)
        if (keys := common.count_qwerty_keys(kb_nodes, pkg=self.pkg)) < 15:
            self.fail(f"Expected full keyboard (>=15 QWERTY keys) for {label}, got {keys}")
        mic_btn = common.find_node(kb_nodes, MIC_ICON_DESC_RE.pattern, ("desc", "text"), self.pkg)
        if not mic_btn:
            cands = [
                n for n in kb_nodes
                if n["pkg"] == self.pkg and n.get("clickable") and n["w"] > 20 and n["h"] > 20
                and n["b"][0] >= int(self.screen_w * 0.78) and n["b"][1] <= int(self.screen_h * 0.72)
            ]
            mic_btn = max(cands, key=lambda n: (n["cx"], -n["cy"])) if cands else None
        return png, kb_nodes, (mic_btn or self.fail(f"Could not find keyboard voice mic button on {label}"))

    def _open_studio_and_maybe_expand_nmt(self, label: str, expand_nmt: bool = False) -> list[dict]:
        section_re = r"^Auto Translation$" if expand_nmt else r"^Offline Voice Studio$"
        _, nodes = self.open_hub_section(section_re, label, wait=2.0, reject_coming_soon=not expand_nmt)
        if not expand_nmt:
            return nodes
        nmt_row, nodes = self.scroll_find(re.escape(NMT_SECTION_TITLE), f"{label}-find-nmt", max_scrolls=10, pkg=self.pkg)
        if not nmt_row:
            self.fail(f"'{NMT_SECTION_TITLE}' row missing in Auto Translation settings")
        if "collapsed" in (nmt_row.get("desc") or "").lower() or (
            "expanded" not in (nmt_row.get("desc") or "").lower()
            and not common.find_node(nodes, re.escape(NMT_SECTION_TITLE) + r",\s*expanded", ("desc",), pkg=self.pkg)
        ):
            self.tap_node(nmt_row, wait=1.2)
            nodes = self.snap(f"{label}-nmt-expanded")[1]
        return nodes

    def _ensure_data_space(self, min_kb: int = MIN_DATA_FREE_KB) -> None:
        avail_kb = parse_df_avail_kb(self.adb("shell df -k /data"))
        self.log(f"/data free space: {avail_kb} KB (min {min_kb} KB)")
        while avail_kb is not None and avail_kb < min_kb and self._installed_non_shobdo:
            title, is_nmt = self._installed_non_shobdo.pop(0)
            self._delete_studio_pack(title, is_nmt=is_nmt)
            avail_kb = parse_df_avail_kb(self.adb("shell df -k /data"))
            self.log(f"/data free space after deleting {title}: {avail_kb} KB")

    def _delete_studio_pack(self, pack_title: str, is_nmt: bool = False) -> None:
        if pack_title == PRIMARY_PACK_TITLE:
            return
        self._open_studio_and_maybe_expand_nmt("studio-delete-open", expand_nmt=is_nmt)
        row, nodes = self.scroll_find(pack_row_pattern(pack_title), "studio-delete-find", max_scrolls=10, pkg=self.pkg)
        if not row or not is_pack_installed_in_nodes(nodes, pack_title, self.pkg):
            return
        self.tap_node(row, wait=1.0)
        dlg_nodes = self.snap("studio-delete-dialog")[1]
        del_btn = common.find_node(dlg_nodes, r"^Delete$", ("text", "desc"), pkg=self.pkg) or self.fail(f"Delete button missing for {pack_title}")
        self.tap_node(del_btn, wait=1.4)
        self.snap("studio-delete-done")

    def _ensure_studio_pack_installed(self, pack_title: str, is_nmt: bool = False, timeout_s: float = 300.0) -> None:
        self._open_studio_and_maybe_expand_nmt("studio-pack-open", expand_nmt=is_nmt)
        row, nodes = self.scroll_find(pack_row_pattern(pack_title), "studio-find-pack", max_scrolls=10, pkg=self.pkg)
        if not row:
            self.fail(f"Pack row '{pack_title}' not found in Offline Voice Studio")
        if is_pack_installed_in_nodes(nodes, pack_title, self.pkg):
            self.log(f"Pack already installed: {pack_title}")
            return
        if pack_title != PRIMARY_PACK_TITLE:
            self._ensure_data_space()
            self._open_studio_and_maybe_expand_nmt("studio-pack-reopen", expand_nmt=is_nmt)
            row, nodes = self.scroll_find(pack_row_pattern(pack_title), "studio-find-pack2", max_scrolls=10, pkg=self.pkg)
            if not row:
                self.fail(f"Pack row '{pack_title}' disappeared after space cleanup")
            if is_pack_installed_in_nodes(nodes, pack_title, self.pkg):
                return

        self.log(f"Downloading pack in Offline Voice Studio: {pack_title} (timeout {int(timeout_s)}s)...")
        self.tap_node(row, wait=2.0)
        deadline = time.time() + timeout_s
        idle_polls = 0
        while time.time() < deadline:
            cur = self.snap("studio-download-poll")[1]
            if is_pack_installed_in_nodes(cur, pack_title, self.pkg):
                break
            if (err_node := common.find_node(cur, r"Download failed", ("text", "desc"), pkg=self.pkg)):
                self.fail(f"Download failed for {pack_title}: {err_node.get('text') or err_node.get('desc')}")
            in_progress = bool(common.find_node(cur, r"Cancel active model download|Downloading |Preparing ", ("text", "desc"), pkg=self.pkg))
            if in_progress:
                idle_polls = 0
            else:
                idle_polls += 1
                if idle_polls >= 2:
                    idle_polls = 0
                    self._open_studio_and_maybe_expand_nmt("studio-poll-recheck", expand_nmt=is_nmt)
                    _, recheck_nodes = self.scroll_find(pack_row_pattern(pack_title), "studio-poll-find", max_scrolls=10, pkg=self.pkg)
                    if is_pack_installed_in_nodes(recheck_nodes, pack_title, self.pkg):
                        break
            time.sleep(4.0)
        else:
            self.fail(f"Pack '{pack_title}' did not reach Installed state within {int(timeout_s)}s")
        self.snap("studio-pack-installed")
        if pack_title != PRIMARY_PACK_TITLE and (pack_title, is_nmt) not in self._installed_non_shobdo:
            self._installed_non_shobdo.append((pack_title, is_nmt))

    def verify_offline_studio_and_download_primary(self) -> None:
        _, top_nodes = self.open_hub_section(r"^Offline Voice Studio$", "offline-studio-top", wait=2.2, reject_coming_soon=True)
        texts: list[str] = []
        for idx in range(10):
            cur = top_nodes if idx == 0 else self.snap(f"offline-studio-scroll-{idx}")[1]
            texts.extend(t for n in cur if n["pkg"] == self.pkg and (t := (n["text"] or n["desc"] or "").strip()))
            if common.find_node(cur, re.escape(ADVANCED_SECTION_TITLE), pkg=self.pkg):
                break
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.76), self.screen_w // 2, int(self.screen_h * 0.34))
        joined = "\n".join(texts)
        for bad, msg in (
            ("Voice typing mode", "Redundant 'Voice typing mode' 3-way selector reappeared in Offline Voice Studio"),
            ("ortVersion", "Raw JSON 'Offline Native Runtime Status' dialog text appeared in Studio"),
            ("nativeLoaded", "Raw JSON 'Offline Native Runtime Status' dialog text appeared in Studio"),
            ("Remove fillers & stutters", "Power-user option 'Remove fillers & stutters' should be collapsed under Advanced options"),
            ("Shobdo Ear FC22", "Legacy model 'Shobdo Ear FC22' should not clutter the 3-model Studio catalog"),
            ("Hex Whisper Tiny Q5_1", "Legacy model 'Hex Whisper Tiny Q5_1' should not clutter the 3-model Studio catalog"),
            ("Hex Whisper Base Q5_1", "Legacy model 'Hex Whisper Base Q5_1' should not clutter the 3-model Studio catalog"),
            ("Offline translation packs", "Translation packs should be in separate Auto Translation section, not Offline Voice Studio"),
            (NMT_SECTION_TITLE, f"'{NMT_SECTION_TITLE}' should be in separate Auto Translation section, not Offline Voice Studio"),
        ):
            if bad in joined:
                self.fail(msg)
        for req, msg in (
            (("Native runtime ready", "Yes"), "Offline Studio Readiness card missing 'Native runtime ready: Yes'"),
            (("Granted",), "Offline Studio Readiness card did not show Microphone permission Granted"),
            (VISIBLE_ASR_PACKS, f"Expected exact 3 visible ASR packs in Studio: {VISIBLE_ASR_PACKS}"),
            (("Active model", "Dictation language", "Auto (Keyboard)"), "Missing clean Essentials rows (Active model / Dictation language / Auto (Keyboard))"),
            ((ADVANCED_SECTION_TITLE,), f"Missing collapsible '{ADVANCED_SECTION_TITLE}' row in Studio"),
        ):
            if (missing := [r for r in req if r not in joined]):
                self.fail(f"{msg} (missing: {missing})")
        self.results["checks"].update({"studio_clean_3_pack_catalog": True, "studio_advanced_collapsed": True, "native_runtime_ready": True})
        self._ensure_studio_pack_installed(PRIMARY_PACK_TITLE, is_nmt=False, timeout_s=300.0)
        self.results["checks"]["primary_pack_downloaded"] = True

    def _push_selftest_audio(self, wav_name: str) -> None:
        local_wav = os.path.join(self.audio_dir, wav_name)
        if not os.path.isfile(local_wav):
            self.fail(f"Real-audio WAV file missing: {local_wav}")
        common.ensure_adb_root(adb_fn=self.adb)
        files_dir = f"/data/data/{self.pkg}/files"
        audio_dest_dir = f"{files_dir}/e2e-audio"
        owner = self.adb(f"shell stat -c %u:%g {shlex.quote(files_dir)}").strip()
        if not re.fullmatch(r"\d+:\d+", owner):
            owner = self.adb(f"shell stat -c %u:%g {shlex.quote(f'/data/data/{self.pkg}')}").strip()
        if not re.fullmatch(r"\d+:\d+", owner):
            self.fail(f"Could not determine package UID:GID for {self.pkg}: {owner!r}")
        tmp_path = f"/data/local/tmp/{wav_name}"
        dest_path = f"{audio_dest_dir}/{wav_name}"
        self.adb(f"shell mkdir -p {shlex.quote(audio_dest_dir)}")
        rc, _, err = common.sh_raw(f"adb push {shlex.quote(local_wav)} {shlex.quote(tmp_path)}", timeout=60)
        if rc != 0:
            self.fail(f"adb push failed for {local_wav}: {err.strip()[:200]}")
        self.adb(f"shell cp -f {shlex.quote(tmp_path)} {shlex.quote(dest_path)}")
        self.adb(f"shell rm -f {shlex.quote(tmp_path)}")
        self.adb(f"shell chown {owner} {shlex.quote(files_dir)} {shlex.quote(audio_dest_dir)} {shlex.quote(dest_path)}")
        self.adb(f"shell chmod 600 {shlex.quote(dest_path)}")
        self.adb(f"shell restorecon -RF {shlex.quote(audio_dest_dir)}")

    def _run_engine_selftest(
        self,
        label: str,
        engine_id: str,
        lang: str,
        wav_name: str,
        mode: str,
        translate_src: str | None = None,
        translate_dst: str | None = None,
        timeout_s: float = 180.0,
    ) -> None:
        out_path = f"/data/data/{self.pkg}/files/{SELFTEST_OUT_NAME}"
        self.adb(f"shell rm -f {shlex.quote(out_path)}")
        cmd = (
            f"shell am start -W -n {self.pkg}/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
            f" --es {SELFTEST_PREFIX}WAV {shlex.quote('e2e-audio/' + wav_name)}"
            f" --es {SELFTEST_PREFIX}ENGINE {shlex.quote(engine_id)}"
            f" --es {SELFTEST_PREFIX}LANG {shlex.quote(lang)}"
            f" --es {SELFTEST_PREFIX}OUT {SELFTEST_OUT_NAME}"
        )
        if translate_src and translate_dst:
            cmd += (
                f" --es {SELFTEST_PREFIX}TRANSLATE_SRC {shlex.quote(translate_src)}"
                f" --es {SELFTEST_PREFIX}TRANSLATE_DST {shlex.quote(translate_dst)}"
            )
        self.log(f"Launching selftest '{label}' (engine={engine_id}, lang={lang}, wav={wav_name})...")
        self.adb(cmd, timeout=60)
        deadline = time.time() + timeout_s
        parsed: dict | None = None
        while time.time() < deadline:
            rc, out, _ = common.sh_raw(f"adb shell test -s {shlex.quote(out_path)} && adb shell cat {shlex.quote(out_path)}", timeout=20)
            raw = out.strip()
            if rc == 0 and raw.startswith("{"):
                try:
                    parsed = json.loads(raw)
                    break
                except json.JSONDecodeError:
                    pass
            time.sleep(2.5)
        if parsed is None:
            self.fail(f"[{label}] selftest result not written to {out_path} within {int(timeout_s)}s")
        self.results["checks"].setdefault("engines", {})[label] = parsed
        validate_selftest_result(label, parsed, mode)
        self.log(f"Selftest '{label}' PASSED")

    def verify_all_real_audio_engines(self) -> None:
        if not self.verify_all_engines:
            return
        if not self.audio_dir:
            self.log("Skipping --verify-all-engines real-audio matrix because --audio-dir was not provided")
            self.results["checks"]["engines_skipped"] = "no --audio-dir provided"
            return
        for wav_name in ("en_test.wav", "bn_test.wav", "es_test.wav"):
            self._push_selftest_audio(wav_name)
        for label, pack_title, is_nmt, engine_id, lang, wav_name, mode, t_src, t_dst, timeout_s in ENGINE_SPECS:
            self._ensure_studio_pack_installed(pack_title, is_nmt=is_nmt, timeout_s=300.0)
            self._run_engine_selftest(label, engine_id, lang, wav_name, mode, t_src, t_dst, timeout_s=timeout_s)
        # Ensure Parakeet English is installed so interactive English QWERTY mic testing and dual-engine fusion work.
        self._ensure_studio_pack_installed("Parakeet English", is_nmt=False, timeout_s=300.0)
        self._push_selftest_audio("mix_test.wav")
        self._push_selftest_audio("switch_test.wav")
        self._run_engine_selftest("dual_mix_bn_en", "auto", "bn-mix", "mix_test.wav", "bn_mix")
        self._run_engine_selftest("dual_switch", "auto", "bn-mix", "switch_test.wav", "bn_mix")
        self._run_engine_selftest("dual_mix_english", "auto", "bn-mix", "en_test.wav", "en")
        self._run_engine_selftest("dual_mix_bangla", "auto", "bn-mix", "bn_test.wav", "bn")
        self._run_engine_selftest("auto_en", "auto", "en", "en_test.wav", "en")
        self._run_engine_selftest("dual_bn", "auto", "bn-dual", "bn_test.wav", "bn")
        self._run_engine_selftest("dual_en_on_bangla", "auto", "bn-dual", "en_test.wav", "bn_phonetic", None, None, timeout_s=180.0)

    def _wait_offline_process(self, timeout_s: float = 2.0) -> bool:
        target = f"{self.pkg}:offline_voice"
        deadline = time.time() + timeout_s
        while time.time() < deadline:
            if target in self.adb("shell ps -A"):
                return True
            time.sleep(0.5)
        return target in self.adb("shell ps -A")

    def _open_voice_translate_sheet_from_drawer(self, nodes: list[dict], label: str) -> list[dict]:
        more_btn = common.find_node(nodes, r"open features menu", ("desc", "text"), self.pkg) or self.fail("'open features menu' not found")
        self.tap_node(more_btn, wait=1.2)
        vt_btn = common.find_node(self.snap(f"{label}-drawer")[1], r"^Voice Translate$", pkg=self.pkg)
        for _ in range(3):
            if vt_btn:
                break
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.85), self.screen_w // 2, int(self.screen_h * 0.62), 300, 0.9)
            vt_btn = common.find_node(self.snap(f"{label}-drawer-scroll")[1], r"^Voice Translate$", pkg=self.pkg)
        self.tap_node(vt_btn or self.fail("'Voice Translate' access point not found in 4-square menu"), wait=1.1)
        sheet_nodes = self.snap(f"{label}-sheet")[1]
        if not common.find_node(sheet_nodes, r"Dictation Translation", ("text", "desc"), self.pkg):
            self.fail(f"'Dictation Translation' sheet did not open for {label}")
        nav_top, overlaps = assert_no_navbar_overlap(sheet_nodes, self.screen_h, self.pkg)
        if overlaps:
            self.fail(f"Voice Translate sheet overlapped bottom nav bar ({nav_top}): {overlaps}")
        return sheet_nodes

    def verify_offline_normal_and_floating_ui(self) -> None:
        idle_png, idle_nodes, mic_btn = self.inflate_normal_keyboard("offline-normal-ready"); time.sleep(1.2)
        more_idle = common.find_node(idle_nodes, r"open features menu", ("desc", "text"), self.pkg)
        if more_idle:
            hdr_box = (
                min(self.screen_w - 4, more_idle["b"][2] + 4),
                max(0, min(more_idle["b"][1], mic_btn["b"][1])),
                max(more_idle["b"][2] + 12, mic_btn["b"][0] - 4),
                max(more_idle["b"][3], mic_btn["b"][3]),
            )
        else:
            hdr_box = (int(self.screen_w * 0.16), mic_btn["b"][1], max(int(self.screen_w * 0.25), mic_btn["b"][0] - 4), mic_btn["b"][3])

        self.tap_node(mic_btn, wait=0.45); listen_png, listen_nodes = self.snap("offline-normal-listening")
        nav_top, overlaps = assert_no_navbar_overlap(listen_nodes, self.screen_h, self.pkg)
        self.results["checks"].update({"nav_bar_top_px": nav_top, "offline_navbar_overlaps": overlaps})
        if overlaps:
            self.fail(f"Offline voice overlay overlapped bottom nav bar: {overlaps}")
        proc_alive = self._wait_offline_process()
        self.results["checks"]["offline_voice_process_seen"] = proc_alive
        if not proc_alive:
            self.fail(f"Isolated worker process {self.pkg}:offline_voice not alive after tapping Offline mic")

        listen_png, listen_nodes, muted_banner, wave_diff = await_waveform_header_diff(
            idle_png, listen_png, listen_nodes, hdr_box, self.pkg, self.snap
        )
        if not muted_banner:
            clutter = [
                f"{n.get('text') or ''} {n.get('desc') or ''}".strip()
                for n in listen_nodes
                if n.get("pkg") == self.pkg and CLUTTER_PILL_RE.search(f"{n.get('text') or ''} {n.get('desc') or ''}".strip())
            ]
            if clutter:
                self.fail(f"Unexpected cluttered overlay pill(s) rendered over Offline waveform: {clutter}")
            self.results["checks"]["offline_waveform_header_diff"] = wave_diff
            if not wave_diff or wave_diff["changed_pixels"] <= 0:
                self.fail(f"Offline header waveform did not visibly animate/change over idle header: {wave_diff}")
            self.results["checks"]["offline_clean_waveform_verified"] = True
            # Wait for -noaudio emulator SilencedTracker banner (~2.25s) so we can verify banner & Cancel dismissal.
            deadline = time.time() + 4.5
            while time.time() < deadline:
                time.sleep(0.7)
                listen_nodes = self.snap("offline-wait-silenced-banner")[1]
                muted_banner = common.find_node(listen_nodes, r"Mic is muted or in use", ("text", "desc"), self.pkg)
                if muted_banner:
                    break
        else:
            self.results["checks"]["offline_clean_waveform_verified"] = True

        cancel_btn = common.find_node(listen_nodes, r"Cancel offline dictation", ("desc",), self.pkg)
        if cancel_btn:
            self.tap_node(cancel_btn, wait=0.9)
        else:
            self.tap_node(mic_btn, wait=0.9)
        after_cancel = self.snap("offline-after-cancel")[1]
        if common.find_node(after_cancel, r"Cancel offline dictation", ("desc",), self.pkg):
            self.fail("Offline dictation banner stayed active after tapping Cancel")
        self.results["checks"]["offline_cancel_verified"] = True

        sheet_nodes = self._open_voice_translate_sheet_from_drawer(after_cancel, "offline-voice-translate")
        sheet_text = "\n".join(f"{n.get('text') or ''} {n.get('desc') or ''}".strip() for n in sheet_nodes if n.get("pkg") == self.pkg)
        if "Google Translate" not in sheet_text or "Google (Offline blocked)" in sheet_text or "Settings" not in sheet_text:
            self.fail(f"Offline Voice Translate sheet missing decoupled Google Translate / Settings controls: {sheet_text[:300]}")
        if "Bidirectional" not in sheet_text:
            self.fail(f"Offline Voice Translate sheet missing Bidirectional toggle: {sheet_text[:300]}")
        self.results["checks"]["voice_translate_bidirectional_ui_verified"] = True
        off_pill = common.find_node(sheet_nodes, r"^Off$", ("text", "desc"), self.pkg)
        if off_pill:
            self.tap_node(off_pill, wait=0.5)
            sheet_nodes = self.snap("offline-voice-translate-on")[1]
        done_vt = common.find_node(sheet_nodes, r"^Done$", ("text", "desc"), self.pkg) or self.fail("Voice Translate 'Done' button missing")
        self.tap_node(done_vt, wait=0.9)
        badge_png, badge_nodes = self.snap("offline-translate-mic-badge")
        if common.find_node(badge_nodes, r"\u21c4\s*[A-Z]{2,3}", ("text", "desc"), self.pkg):
            self.fail("Obsolete overlapping inline translate pill (⇄ <LANG>) must not appear beside mic")
        tinted_mic = common.find_node(badge_nodes, r"key_pos_header_power_key", ("res",), self.pkg)
        if not tinted_mic or "Translate active" not in str(tinted_mic.get("desc") or ""):
            self.fail(f"Header mic button missing 'Translate active' tint state when Voice Translate is ON: {tinted_mic!r}")
        mic_tint_diff = compute_crop_diff(idle_png, badge_png, tuple(tinted_mic["b"]))
        self.results["checks"]["offline_mic_translate_tint_pixel_diff"] = mic_tint_diff
        if mic_tint_diff["changed_pixels"] <= 0:
            self.fail(f"Header mic icon did not visibly change color when Voice Translate is ON: {mic_tint_diff}")
        self.results["checks"]["offline_mic_translate_tint_no_overlap_verified"] = True
        # Test live Mic long-press radial wheel direct Translate OFF toggle (drag straight down into Translate 0..90 deg sector).
        live_mic = tinted_mic
        wheel_step_ref = [self.step]
        common.radial_wheel_gesture(
            live_mic["cx"], live_mic["cy"], live_mic["cx"], live_mic["cy"] + 180,
            hold_secs=0.85, capture_name="offline-mic-wheel-open",
            out_dir=self.screens_dir, step_ref=wheel_step_ref,
        )
        self.step = wheel_step_ref[0]
        self.results["screenshots"].append(f"{self.step:02d}-offline-mic-wheel-open.png")
        time.sleep(0.9)
        after_wheel = self.snap("offline-mic-wheel-direct-toggle")[1]
        after_mic = common.find_node(after_wheel, r"key_pos_header_power_key", ("res",), self.pkg)
        if after_mic and "Translate active" in str(after_mic.get("desc") or ""):
            common.radial_wheel_gesture(after_mic["cx"], after_mic["cy"], after_mic["cx"], after_mic["cy"] + 200, hold_secs=0.50)
            time.sleep(0.9)
            after_wheel = self.snap("offline-mic-wheel-direct-toggle-retry")[1]
            after_mic = common.find_node(after_wheel, r"key_pos_header_power_key", ("res",), self.pkg)
        if common.find_node(after_wheel, r"Dictation Translation", ("text", "desc"), self.pkg):
            self.fail("Mic radial wheel Translate sector opened a sheet instead of directly toggling Translate OFF")
        if not after_mic or "Translate active" in str(after_mic.get("desc") or ""):
            self.fail(f"Mic long-press radial wheel did not directly toggle Translate OFF: {after_mic!r}")
        self.results["checks"]["mic_radial_wheel_direct_toggle_verified"] = True
        # Exercise selecting Rambler+ and Standard directly via Mic long-press wheel, then returning to Offline.
        dens_out = self.adb("shell wm density")
        dm = re.search(r"Override density:\s*(\d+)", dens_out) or re.search(r"Physical density:\s*(\d+)", dens_out)
        density = (int(dm.group(1)) / 160.0) if dm else 2.625

        def _wheel_select(sector: str, capture_lbl: str):
            cur_nodes = self.snap(f"before-wheel-{sector}")[1]
            m_node = common.find_node(cur_nodes, r"key_pos_header_power_key", ("res",), self.pkg)
            if m_node is None:
                _, cur_nodes, m_node = self.inflate_normal_keyboard(f"reopen-for-wheel-{sector}")
            tx, ty = mic_wheel_sector_target(self.screen_w, m_node["cx"], m_node["cy"], density, sector)
            ref = [self.step]
            common.radial_wheel_gesture(
                m_node["cx"], m_node["cy"], tx, ty,
                hold_secs=0.85, capture_name=capture_lbl,
                out_dir=self.screens_dir, step_ref=ref,
            )
            self.step = ref[0]
            self.results["screenshots"].append(f"{self.step:02d}-{capture_lbl}.png")
            time.sleep(1.0)
            return self.snap(f"after-wheel-{sector}")

        # 1. Wheel -> Rambler+: tap mic, clear any first-run consent sheet, and confirm live listening waveform.
        rp_idle_png, rp_idle_nodes = _wheel_select("rambler_plus", "wheel-pick-rambler-plus")
        rp_mic = common.find_node(rp_idle_nodes, r"key_pos_header_power_key", ("res",), self.pkg) or self.fail("Mic missing after wheel -> Rambler+")
        self.tap_node(rp_mic, wait=0.7)
        rp_listen_png, rp_listen_nodes = self.snap("rambler-plus-after-wheel-listening")
        get_started = common.find_node(rp_listen_nodes, r"^Get started$", ("text", "desc"))
        if get_started:
            self.tap_node(get_started, wait=1.2)
            rp_listen_png, rp_listen_nodes = self.snap("rambler-plus-after-get-started")
            rp_retry_mic = common.find_node(rp_listen_nodes, r"key_pos_header_power_key", ("res",), self.pkg)
            rp_already_listening = bool(common.find_node(rp_listen_nodes, r"Stop|Cancel|Exit|Listening|Dismiss|Done|Finish|Close|Tap", ("desc", "text"), self.pkg)) or compute_crop_diff(rp_idle_png, rp_listen_png, hdr_box)["changed_pixels"] > 0
            if rp_retry_mic and not rp_already_listening:
                rp_idle_png = rp_listen_png
                self.tap_node(rp_retry_mic, wait=0.7)
                rp_listen_png, rp_listen_nodes = self.snap("rambler-plus-after-wheel-listening")
        rp_listen_png, rp_listen_nodes, _, rp_wave_diff = await_waveform_header_diff(
            rp_idle_png, rp_listen_png, rp_listen_nodes, hdr_box, self.pkg, self.snap, max_retries=5, retry_wait_s=0.7
        )
        self.results["checks"]["rambler_plus_waveform_header_diff"] = rp_wave_diff
        if not rp_wave_diff or rp_wave_diff["changed_pixels"] <= 0:
            self.fail(f"Rambler+ mic tap after radial wheel selection did not activate listening UI/waveform: {rp_wave_diff}")
        self.results["checks"]["mic_wheel_rambler_plus_dictation_verified"] = True
        rp_stop = common.find_node(rp_listen_nodes, r"Cancel|Dismiss|Close|Stop|Exit|Done|Finish|key_pos_header_power_key", ("desc", "text", "res"), self.pkg)
        if rp_stop:
            self.tap_node(rp_stop, wait=0.8)
        else:
            self.adb("shell input keyevent 4"); time.sleep(0.7)
        _, after_rp_stop = self.snap("after-rambler-plus-stop")
        if not common.find_node(after_rp_stop, r"open features menu", ("desc", "text"), self.pkg):
            rp_stop2 = common.find_node(after_rp_stop, r"Cancel|Dismiss|Close|Stop|Exit|Done|Finish|key_pos_header_power_key", ("desc", "text", "res"), self.pkg)
            if rp_stop2:
                self.tap_node(rp_stop2, wait=0.8)
            else:
                self.adb("shell input keyevent 4"); time.sleep(0.8)

        # 2. Wheel -> Standard: rapid screencap-only burst across the ~2.8s emulator SBG window
        # (SwiftShader's first animated frame arrives around ~1.8s, before uiautomator dump would time out).
        std_idle_png, std_idle_nodes = _wheel_select("standard", "wheel-pick-standard")
        std_mic = common.find_node(std_idle_nodes, r"key_pos_header_power_key", ("res",), self.pkg) or self.fail("Mic missing after wheel -> Standard")
        before_std_ud = len(re.findall(r"ON_VOICE_START \[UD\]|VoiceInputManager\.startVoiceInput", self.adb("shell logcat -d")))

        def _rapid_std_burst(tag: str) -> tuple[str, dict, list[dict] | None]:
            time.sleep(0.45)
            last_png = ""
            last_diff = {"crop_bounds": list(hdr_box), "pixels": 0, "changed_pixels": 0, "changed_fraction": 0.0, "mean_abs_delta": 0.0}
            for i in range(1, 9):
                probe_png = self.capture_screencap_only(f"standard-after-wheel-waveform-{tag}-probe-{i}")
                last_png = probe_png
                last_diff = compute_crop_diff(std_idle_png, probe_png, hdr_box)
                if last_diff["changed_pixels"] > 0:
                    self.step += 1
                    wf_fname = f"{self.step:02d}-standard-after-wheel-waveform.png"
                    wf_dst = os.path.join(self.screens_dir, wf_fname)
                    shutil.copy2(probe_png, wf_dst)
                    self.results["screenshots"].append(wf_fname)
                    nodes_now = common.parse_nodes(common.dump_uiautomator_xml(remote="/sdcard/ov_dump.xml", adb_fn=self.adb))
                    return wf_dst, last_diff, nodes_now
                if i < 8:
                    time.sleep(0.2)
            return last_png, last_diff, None

        self.tap_node(std_mic, wait=0.0)
        std_listen_png, std_wave_diff, std_listen_nodes = _rapid_std_burst("b1")
        if std_wave_diff["changed_pixels"] <= 0:
            std_listen_nodes = common.parse_nodes(common.dump_uiautomator_xml(remote="/sdcard/ov_dump.xml", adb_fn=self.adb))
            std_consent = common.find_node(std_listen_nodes, r"^(Got it|Continue|OK|Allow)$", ("text", "desc"))
            if std_consent:
                self.tap_node(std_consent, wait=1.0)
                std_listen_png, std_listen_nodes = self.snap("standard-after-consent")
                std_idle_png = std_listen_png
            re_mic = common.find_node(std_listen_nodes, r"key_pos_header_power_key", ("res",), self.pkg)
            if re_mic:
                self.tap_node(re_mic, wait=0.0)
                std_listen_png, std_wave_diff, burst2_nodes = _rapid_std_burst("b2")
                if burst2_nodes is not None:
                    std_listen_nodes = burst2_nodes
        if std_listen_nodes is None:
            std_listen_nodes = common.parse_nodes(common.dump_uiautomator_xml(remote="/sdcard/ov_dump.xml", adb_fn=self.adb))
        self.results["checks"]["standard_waveform_header_diff"] = std_wave_diff
        if not std_wave_diff or std_wave_diff["changed_pixels"] <= 0:
            self.fail(f"Standard voice mode after radial wheel selection did not display animated waveform: {std_wave_diff}")
        after_std_ud = len(re.findall(r"ON_VOICE_START \[UD\]|VoiceInputManager\.startVoiceInput", self.adb("shell logcat -d")))
        std_logcat_ok = after_std_ud > before_std_ud
        self.results["checks"]["standard_mode_logcat_verified"] = std_logcat_ok
        if not std_logcat_ok:
            self.fail(f"Standard voice mode did not fire ON_VOICE_START [UD] / VoiceInputManager.startVoiceInput (before={before_std_ud}, after={after_std_ud})")
        std_header_text_hits = [
            (n.get("text") or n.get("desc") or "").strip()
            for n in std_listen_nodes
            if n.get("pkg") == self.pkg
            and re.search(r"^(Speak now|Listening\.\.\.|Listening…)$", (n.get("text") or n.get("desc") or "").strip(), re.I)
            and n.get("b") and n["b"][1] < hdr_box[3] + 40 and n["b"][3] > hdr_box[1] - 40
        ]
        self.results["checks"]["standard_header_clean_no_speak_now"] = not std_header_text_hits
        if std_header_text_hits:
            self.fail(f"Standard voice header still exposes overlapping notice text: {std_header_text_hits}")
        self.results["checks"]["mic_wheel_standard_waveform_verified"] = True
        std_stop = common.find_node(std_listen_nodes, r"exit_dictation_mode|key_pos_header_power_key|Stop|Back", ("res", "desc", "text"), self.pkg)
        if std_stop:
            self.tap_node(std_stop, wait=0.8)
        else:
            self.adb("shell input keyevent 4"); time.sleep(0.7)

        # 3. Wheel -> Offline: restore Offline mode before floating toolbar/orb tests.
        _, after_vt = _wheel_select("offline", "wheel-pick-offline")
        self.results["checks"]["offline_translate_sheet_verified"] = True

        more_btn = common.find_node(after_vt, r"open features menu", ("desc", "text"), self.pkg) or self.fail("'open features menu' not found")
        self.tap_node(more_btn, wait=1.2)
        vt_ap = common.find_node(self.snap("features-menu-offline")[1], r"^Voice Toolbar$", pkg=self.pkg)
        for _ in range(3):
            if vt_ap:
                break
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.85), self.screen_w // 2, int(self.screen_h * 0.62), 300, 0.9)
            vt_ap = common.find_node(self.snap("features-menu-offline-scroll")[1], r"^Voice Toolbar$", pkg=self.pkg)
        self.tap_node(vt_ap or self.fail("'Voice Toolbar' access point not found in 4-square menu"), wait=1.4)
        toolbar = common.find_node(self.snap("offline-floating-toolbar")[1], common.TOOLBAR_DESC_RE, ("desc",), self.pkg) or self.fail("Floating Voice Toolbar did not appear in Offline mode")
        tb_vert = toolbar["h"] > toolbar["w"]; mx, my = common.toolbar_button_center(toolbar["b"], tb_vert, "mic")
        self.tap(mx, my, wait=0.9); self.snap("offline-floating-toolbar-listening"); self.tap(mx, my, wait=0.8)
        self.tap(*common.toolbar_button_center(toolbar["b"], tb_vert, "shrink"), wait=0.8)
        orb = common.find_node(self.snap("offline-circular-orb")[1], common.ORB_DESC_RE, ("desc",), self.pkg) or self.fail("Circular Rambler+ Orb did not appear")
        self.tap_node(orb, wait=0.9); self.snap("offline-orb-listening"); self.tap_node(orb, wait=0.8)
        common.radial_wheel_gesture(orb["cx"], orb["cy"], orb["cx"], orb["cy"] + max(160, int(round(orb["w"] * 1.15))), hold_secs=0.45)
        time.sleep(1.3); restored_nodes = self.snap("offline-restored-full-keyboard")[1]
        self.results["checks"]["offline_floating_and_orb_verified"] = True

        if common.count_qwerty_keys(restored_nodes, pkg=self.pkg) < 15:
            _, restored_nodes, _ = self.inflate_normal_keyboard("offline-spacebar-ready")
        space_node = find_spacebar_node(restored_nodes, self.screen_w, self.screen_h, self.pkg) or self.fail("Could not find Spacebar node for long-press test")
        self.adb(f"shell input swipe {space_node['cx']} {space_node['cy']} {space_node['cx']} {space_node['cy']} 500")
        time.sleep(0.5); sp_png, sp_nodes = self.snap("offline-spacebar-longpress")
        sp_diff = compute_crop_diff(idle_png, sp_png, hdr_box)
        sp_banner = common.find_node(sp_nodes, OFFLINE_OVERLAY_RE.pattern, ("text", "desc"), self.pkg)
        if not sp_banner and sp_diff["changed_pixels"] <= 0:
            self.adb(f"shell input swipe {space_node['cx']} {space_node['cy']} {space_node['cx']} {space_node['cy']} 620")
            time.sleep(0.5); sp_png, sp_nodes = self.snap("offline-spacebar-longpress-retry")
            sp_diff = compute_crop_diff(idle_png, sp_png, hdr_box)
            sp_banner = common.find_node(sp_nodes, OFFLINE_OVERLAY_RE.pattern, ("text", "desc"), self.pkg)
        if not sp_banner and sp_diff["changed_pixels"] <= 0:
            self.fail("Spacebar long-press in Offline mode did not start clean waveform or banner")
        sp_cancel = common.find_node(sp_nodes, r"Cancel offline dictation", ("desc",), self.pkg)
        if sp_cancel:
            self.tap_node(sp_cancel, wait=0.9)
        else:
            self.tap_node(mic_btn, wait=0.9)
        self.snap("offline-spacebar-cancelled")
        self.results["checks"]["spacebar_longpress_verified"] = True

    def verify_bangla_ai_section(self) -> None:
        _, ai_nodes = self.open_hub_section(r"^On-Device Bangla AI$", "bangla-ai-default-off", wait=1.4)
        if not common.find_node(ai_nodes, r"100% Local On-Device Bangla AI", pkg=self.pkg):
            self.fail("Bangla AI privacy header card missing")
        if (checked := [n for n in ai_nodes if n["pkg"] == self.pkg and n["cls"].endswith("Switch") and n.get("checked")]):
            self.fail(f"Expected all Bangla AI toggles OFF by default, found {len(checked)} checked")
        if common.find_node(ai_nodes, r"Offline Bangla Rewrite & Summarize", pkg=self.pkg):
            self.open_hub_section(r"^On-Device Bangla AI$", "bangla-ai-reopen", wait=1.2)
            if (rw := common.find_node(self.snap("bangla-ai-reopen-2")[1], r"Offline Bangla Rewrite & Summarize", pkg=self.pkg)):
                self.tap_node(rw, wait=1.0)
        sl_row, _ = self.scroll_find(r"Personal Writing-Style Learning", "find-style-learning-toggle", max_scrolls=4, pkg=self.pkg)
        self.tap_node(sl_row or self.fail("'Personal Writing-Style Learning' toggle missing"), wait=1.0); self.snap("bangla-ai-enabled")
        view_btn, _ = self.scroll_find(r"View & remove phrases", "find-view-phrases", max_scrolls=3, pkg=self.pkg)
        self.tap_node(view_btn or self.fail("'View & remove phrases' button missing in Bangla AI section"), wait=1.0)
        dlg_nodes = self.snap("bangla-ai-phrases-dialog")[1]
        if not common.find_node(dlg_nodes, r"Learned phrases|No promoted phrases"):
            self.fail("Learned phrases inspector dialog did not open")
        self.tap_node(c, wait=0.8) if (c := common.find_node(dlg_nodes, r"^Close$")) else self.press_back()
        self.open_hub_section(r"^On-Device Bangla AI$", "bangla-ai-cleanup", wait=1.2)
        if (rb := self.scroll_find(r"Reset writing profile", "find-reset-profile", max_scrolls=4, pkg=self.pkg)[0]):
            self.tap_node(rb, wait=1.0)
            if (confirm := common.find_node(self.snap("bangla-ai-reset-confirm")[1], r"^Reset$")):
                self.tap_node(confirm, wait=0.9)
        self.results["checks"]["bangla_ai_default_off_and_inspector_ok"] = True

    def _poll_json_file(self, out_path: str, timeout_s: float, label: str) -> dict:
        deadline = time.time() + timeout_s
        while time.time() < deadline:
            rc, out, _ = common.sh_raw(f"adb shell test -s {shlex.quote(out_path)} && adb shell cat {shlex.quote(out_path)}", timeout=20)
            raw = out.strip()
            if rc == 0 and raw.startswith("{"):
                try:
                    return json.loads(raw)
                except json.JSONDecodeError:
                    pass
            time.sleep(2.0)
        self.fail(f"[{label}] result not written to {out_path} within {int(timeout_s)}s")
        raise RuntimeError("unreachable")

    def _verify_hex_llm_asset_present(self) -> None:
        if self.apk_path:
            if not apk_contains_asset(self.apk_path, HEX_LLM_ASSET_NAME):
                self.fail(f"{HEX_LLM_ASSET_NAME} missing from APK {self.apk_path}")
        else:
            pm_line = self.adb(f"shell pm path {self.pkg}").strip()
            remote_apk = pm_line.splitlines()[0].removeprefix("package:").strip() if pm_line else ""
            if not remote_apk:
                self.fail(f"Could not locate installed APK path for {self.pkg}")
            listing = self.adb(f"shell unzip -l {shlex.quote(remote_apk)}")
            if HEX_LLM_ASSET_NAME not in listing:
                self.fail(f"{HEX_LLM_ASSET_NAME} missing from installed APK {remote_apk}")
        self.results["checks"]["hex_llm_asset_present"] = True

    def _adb_shell_argv(self, remote_args: list[str], timeout: int = 60) -> str:
        p = subprocess.run(
            ["adb", "shell", format_remote_shell_cmd(remote_args)],
            capture_output=True,
            text=True,
            timeout=timeout,
        )
        return p.stdout or ""

    def _post_test_notification(self, tag: str, title: str, text: str) -> None:
        cmds = (
            ["su", "2000", "cmd", "notification", "post", "-t", title, tag, text],
            ["su", "shell", "cmd", "notification", "post", "-t", title, tag, text],
        )
        details: list[str] = []
        for argv in cmds:
            p = subprocess.run(
                ["adb", "shell", format_remote_shell_cmd(argv)],
                capture_output=True,
                text=True,
                timeout=30,
            )
            out = (p.stdout or "").strip()
            err = (p.stderr or "").strip()
            combined = f"{out}\n{err}".strip()
            self.log(f"Post notification ({argv[1]} {tag}): rc={p.returncode} out={out[:120]!r} err={err[:120]!r}")
            if p.returncode == 0 and not re.search(r"\b(?:Exception|Error)\b", combined):
                return
            details.append(f"user={argv[1]} rc={p.returncode} out={out[:200]!r} err={err[:200]!r}")
        self.fail(f"Failed to post test notification {tag!r}: {' | '.join(details)}")

    def _run_llm_selftest(self, mode: str, text: str, context: str, timeout_s: float = 240.0) -> dict:
        out_path = f"/data/data/{self.pkg}/files/{LLM_SELFTEST_OUT_NAME}"
        self.adb(f"shell rm -f {shlex.quote(out_path)}")
        argv = [
            "am", "start", "-W", "-n",
            f"{self.pkg}/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity",
            "--es", EXTRA_SELFTEST_LLM_PACK, LLM_PACK_QWEN3_06B_ID,
            "--es", EXTRA_SELFTEST_LLM_MODE, mode,
        ]
        if text:
            argv.extend(["--es", EXTRA_SELFTEST_LLM_TEXT, text])
        if context:
            argv.extend(["--es", EXTRA_SELFTEST_LLM_CONTEXT, context])
        self.log(f"Launching Bangla LLM selftest (mode={mode}, pack={LLM_PACK_QWEN3_06B_ID})...")
        self._adb_shell_argv(argv, timeout=60)
        parsed = self._poll_json_file(out_path, timeout_s, f"llm_{mode}")
        self.results["checks"].setdefault("bangla_llm_selftests", {})[mode] = parsed
        output = validate_llm_selftest_result(f"llm_{mode}", parsed)
        self.log(f"Bangla LLM selftest '{mode}' PASSED: {output[:80]!r}")
        return parsed

    def _run_context_services_selftest(self, label: str, target_pkg: str = "com.android.shell", timeout_s: float = 45.0) -> dict:
        out_path = f"/data/data/{self.pkg}/files/{LLM_SELFTEST_OUT_NAME}"
        self.adb(f"shell rm -f {shlex.quote(out_path)}")
        self.log(f"Checking context services ({label}, pkg={target_pkg})...")
        self._adb_shell_argv(
            [
                "am", "start", "-W", "-n",
                f"{self.pkg}/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity",
                "--es", EXTRA_SELFTEST_CHECK_CONTEXT_SERVICES, target_pkg,
            ],
            timeout=45,
        )
        return self._poll_json_file(out_path, timeout_s, label)

    def _expand_bangla_ai_section_if_collapsed(self, a11y_prefix: str, label: str) -> None:
        row, _ = self.scroll_find(rf"^{re.escape(a11y_prefix)},\s*(?:collapsed|expanded)$", f"expand-{label}", max_scrolls=10, pkg=self.pkg)
        if row and "collapsed" in (row.get("desc") or "").lower():
            self.tap_node(row, wait=0.9)

    def _download_llm_pack_06b(self, timeout_s: float = 420.0) -> None:
        self.open_hub_section(r"^On-Device Bangla AI$", "bangla-ai-llm-dl-open", wait=1.6)
        self._expand_bangla_ai_section_if_collapsed("On-Device Small Bangla LLM", "llm-dl")
        row, nodes = self.scroll_find(re.escape(LLM_PACK_06B_LABEL), "bangla-ai-find-qwen-06b", max_scrolls=10, pkg=self.pkg)
        if not row:
            self.fail(f"Download card for '{LLM_PACK_06B_LABEL}' missing in On-Device Bangla AI")
        if re.search(r"installed|active|manage|delete", f"{row.get('text') or ''} {row.get('desc') or ''}", re.I):
            self.log(f"LLM pack already installed: {LLM_PACK_06B_LABEL}")
            return
        self.log(f"Downloading optional LLM pack: {LLM_PACK_06B_LABEL} ({LLM_PACK_QWEN3_06B_ID})...")
        self.tap_node(row, wait=2.0)
        deadline = time.time() + timeout_s
        while time.time() < deadline:
            cur = self.snap("bangla-ai-llm-dl-poll")[1]
            if common.find_node(cur, re.escape(LLM_PACK_06B_LABEL) + r".*(?:installed|active|manage|delete)", ("text", "desc"), pkg=self.pkg):
                self.snap("bangla-ai-llm-installed")
                return
            if (err := common.find_node(cur, r"Download failed", ("text", "desc"), pkg=self.pkg)):
                self.fail(f"LLM download failed: {err.get('text') or err.get('desc')}")
            time.sleep(5.0)
        self.fail(f"LLM pack '{LLM_PACK_06B_LABEL}' did not finish downloading within {int(timeout_s)}s")

    def _set_bangla_ai_toggle(self, row_regex: str, label: str, target_state: bool, section_a11y: str = "Automatic Incoming Context") -> None:
        self.open_hub_section(r"^On-Device Bangla AI$", f"bangla-ai-open-{label}", wait=1.4)
        self._expand_bangla_ai_section_if_collapsed(section_a11y, f"ctx-{label}")
        row, nodes = self.scroll_find(row_regex, f"find-{label}", max_scrolls=10, pkg=self.pkg)
        if not row:
            self.fail(f"Toggle row matching {row_regex!r} missing in On-Device Bangla AI")
        sw_list = [n for n in nodes if n.get("pkg") == self.pkg and (n.get("cls") or "").endswith("Switch")
                   and abs(int(n.get("cy") or 0) - int(row.get("cy") or 0)) <= max(140, int(row.get("h") or 0) * 2)]
        sw = min(sw_list, key=lambda n: abs(int(n.get("cy") or 0) - int(row.get("cy") or 0))) if sw_list else None
        cur_state = bool(sw.get("checked")) if sw else bool(row.get("checked"))
        if cur_state != target_state:
            self.tap_node(row, wait=1.0)
            self.snap(f"bangla-ai-toggle-{label}-{'on' if target_state else 'off'}")

    def verify_bangla_llm_and_context_services(self) -> None:
        if not self.verify_bangla_llm:
            return
        self._verify_hex_llm_asset_present()
        self.open_hub_section(r"^On-Device Bangla AI$", "bangla-ai-llm-top", wait=1.6)
        self._expand_bangla_ai_section_if_collapsed("On-Device Small Bangla LLM", "llm-ui")
        self._expand_bangla_ai_section_if_collapsed("Automatic Incoming Context", "ctx-ui")
        for _ in range(4):
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.30), self.screen_w // 2, int(self.screen_h * 0.80))
        top_nodes = self.snap("bangla-ai-llm-expanded")[1]
        texts: list[str] = []
        checked_switches: list[dict] = []
        for idx in range(12):
            cur = top_nodes if idx == 0 else self.snap(f"bangla-ai-llm-scroll-{idx}")[1]
            checked_switches.extend(n for n in cur if n["pkg"] == self.pkg and n["cls"].endswith("Switch") and n.get("checked"))
            texts.extend(t for n in cur if n["pkg"] == self.pkg and (t := (n["text"] or n["desc"] or "").strip()))
            if idx >= 4 and LLM_PACK_17B_LABEL in "\n".join(texts) and re.search(r"restricted\s+settings", "\n".join(texts), re.I):
                break
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.78), self.screen_w // 2, int(self.screen_h * 0.30))
        if checked_switches:
            self.fail(f"Expected all Bangla AI/LLM toggles OFF by default, found {len(checked_switches)} checked")
        joined = "\n".join(texts)
        for req, msg in (
            (LLM_PACK_06B_LABEL, f"Missing download card for {LLM_PACK_06B_LABEL}"),
            (LLM_PACK_17B_LABEL, f"Missing download card for {LLM_PACK_17B_LABEL}"),
        ):
            if req not in joined:
                self.fail(msg)
        if not re.search(r"restricted\s+settings", joined, re.I):
            self.fail("Missing Restricted Settings tip in On-Device Bangla AI")
        if not re.search(r"bank(?:ing)?|bkash|nagad|financial", joined, re.I):
            self.fail("Missing banking/sensitive-app warning in On-Device Bangla AI")
        self.results["checks"]["bangla_llm_ui_verified"] = True

        self._download_llm_pack_06b()
        for mode, text, context in LLM_SELFTEST_SPECS:
            self._run_llm_selftest(mode, text, context)
        self.results["checks"]["bangla_llm_selftests_passed"] = True

        nls_comp = f"{self.pkg}/{NLS_COMPONENT_SUFFIX}"
        self.adb(f"shell cmd notification allow_listener {shlex.quote(nls_comp)}")
        self._set_bangla_ai_toggle(r"Read incoming notifications", "notif-context", True)
        self._post_test_notification("rambler_e2e_bn", "Bangla Chat", TEST_BN_NOTIF_TEXT)
        time.sleep(2.0)
        bn_ctx = self._run_context_services_selftest("ctx_notif_bangla")
        self.results["checks"]["ctx_notif_bangla"] = bn_ctx
        validate_context_services_result(bn_ctx, expect_bn_snippet=TEST_BN_NOTIF_TEXT)
        self._post_test_notification("rambler_e2e_otp", "Bank Alert", TEST_OTP_NOTIF_TEXT)
        time.sleep(2.0)
        otp_ctx = self._run_context_services_selftest("ctx_notif_otp")
        self.results["checks"]["ctx_notif_otp"] = otp_ctx
        validate_context_services_result(otp_ctx, expect_bn_snippet=TEST_BN_NOTIF_TEXT, reject_otp_token="482910")
        self.results["checks"]["bangla_nls_context_verified"] = True

        a11y_comp = f"{self.pkg}/{A11Y_COMPONENT_SUFFIX}"
        self.adb(f"shell settings put secure enabled_accessibility_services {shlex.quote(a11y_comp)}")
        self.adb("shell settings put secure accessibility_enabled 1")
        self._set_bangla_ai_toggle(r"Read visible chat text", "screen-context", True)
        time.sleep(2.0)
        a11y_ctx = self._run_context_services_selftest("ctx_a11y")
        self.results["checks"]["ctx_a11y"] = a11y_ctx
        validate_context_services_result(a11y_ctx, expect_a11y_granted=True)
        self.results["checks"]["bangla_a11y_context_verified"] = True

        # Restore opt-in toggles OFF so subsequent default-OFF checks stay clean.
        self._set_bangla_ai_toggle(r"Use downloaded Bangla LLM", "use-llm-restore", False, section_a11y="On-Device Small Bangla LLM")
        self._set_bangla_ai_toggle(r"Read incoming notifications", "notif-context-restore", False)
        self._set_bangla_ai_toggle(r"Read visible chat text", "screen-context-restore", False)

    def verify_coexistence_with_main_app(self) -> None:
        if not self.coexist_main_apk:
            return
        if self.pkg == MAIN_PKG:
            self.log(f"Skipping coexistence check because --package already equals {MAIN_PKG}")
            self.results["checks"]["coexistence"] = {"skipped": "package equals main package"}
            return
        if not os.path.isfile(self.coexist_main_apk):
            self.fail(f"--coexist-main-apk does not exist: {self.coexist_main_apk}")
        rc, out, err = common.sh_raw(f"adb install --no-streaming -r -t {shlex.quote(self.coexist_main_apk)}", timeout=180)
        if rc != 0 or "Success" not in out:
            self.fail(f"Failed installing main coexistence APK: rc={rc} out={out.strip()[:200]} err={err.strip()[:200]}")
        pkgs = self.adb("shell pm list packages")
        both_ok = {f"package:{MAIN_PKG}", f"package:{self.pkg}"}.issubset(pkgs.splitlines())
        if not both_ok:
            self.fail(f"Expected both {MAIN_PKG} and {self.pkg} installed side by side")
        if not common.wait_and_enable_ime(pkg=MAIN_PKG, retries=20, interval=2.0, clear_logcat=False, post_set_sleep=1.5):
            self.fail(f"Could not enable main app IME for {MAIN_PKG}")

        main_offline_unlocked = is_main_offline_unlocked(self.coexist_main_tag, self.coexist_main_apk)
        self.launch_gboard_home("coexist-main-gboard-home", pkg=MAIN_PKG)
        vt_row, _ = self.scroll_find(r"^Voice typing$", "coexist-main-find-vt", max_scrolls=5, pkg=MAIN_PKG)
        self.tap_node(vt_row or self.fail(f"'Voice typing' row missing in {MAIN_PKG}"), wait=1.4)
        vt_nodes = self.snap("coexist-main-vt-selector")[1]
        if main_offline_unlocked:
            if not common.find_node(vt_nodes, r"^Offline(?:\s*\(Beta\))?$", ("text", "desc"), pkg=MAIN_PKG):
                self.fail(f"Main app {MAIN_PKG} ({self.coexist_main_tag or 'v42+'}) Voice typing selector missing unlocked 'Offline' option")
            if common.find_node(vt_nodes, r"Coming soon", ("text", "desc"), pkg=MAIN_PKG):
                self.fail(f"Main app {MAIN_PKG} ({self.coexist_main_tag or 'v42+'}) Voice typing selector unexpectedly showed 'Coming soon'")
        else:
            if not common.find_node(vt_nodes, r"Coming soon", ("text", "desc"), pkg=MAIN_PKG):
                self.fail(f"Main app {MAIN_PKG} Voice typing selector did NOT stay grayed out / 'Coming soon'")

        self.launch_rambler_hub("coexist-main-hub", pkg=MAIN_PKG)
        row, hub_nodes = self.scroll_find(r"^Offline Voice Studio$", "coexist-main-find-studio", max_scrolls=5, pkg=MAIN_PKG)
        if main_offline_unlocked:
            if not row:
                self.fail(f"Main app {MAIN_PKG} ({self.coexist_main_tag or 'v42+'}) Rambler Hub missing 'Offline Voice Studio' row")
            if common.find_node(hub_nodes, r"Coming soon", ("text", "desc"), pkg=MAIN_PKG):
                self.fail(f"Main app {MAIN_PKG} ({self.coexist_main_tag or 'v42+'}) Rambler Hub Offline Voice Studio unexpectedly showed 'Coming soon'")
            self.results["checks"]["coexistence"] = {
                "main_package": MAIN_PKG,
                "dev_package": self.pkg,
                "main_release_tag": self.coexist_main_tag,
                "main_offline_unlocked": True,
                "both_installed": True,
                "main_voice_selector_offline_visible": True,
                "main_hub_studio_unlocked": True,
                "dev_unlocked": True,
            }
        else:
            if not row or not common.find_node(hub_nodes, r"Coming soon", ("text", "desc"), pkg=MAIN_PKG):
                self.fail(f"Main app {MAIN_PKG} Rambler Hub Offline Voice Studio did NOT stay 'Coming soon'")
            self.results["checks"]["coexistence"] = {
                "main_package": MAIN_PKG,
                "dev_package": self.pkg,
                "main_release_tag": self.coexist_main_tag,
                "main_offline_unlocked": False,
                "both_installed": True,
                "main_voice_selector_coming_soon": True,
                "main_hub_studio_coming_soon": True,
                "dev_unlocked": True,
            }

    def check_currency_keys(self, nodes: list[dict], panel: str, symbols: str) -> list[dict]:
        labels = {(n.get(field) or "").strip() for n in nodes if n.get("pkg") == self.pkg for field in ("text", "desc")}
        if "₹" in labels or not set(symbols).issubset(labels):
            self.fail(f"{panel} must show {symbols} and no ₹: {sorted(labels)}")
        for symbol in symbols:
            key = common.find_node(nodes, rf"^\s*{re.escape(symbol)}\s*$", ("text", "desc"), self.pkg)
            if not key:
                self.fail(f"{panel} missing key {symbol!r}")
            before = common.read_first_edit_text(nodes, pkg=self.pkg)
            self.tap_node(key, wait=0.5)
            nodes = self.snap(f"{panel}-typed-{ord(symbol)}")[1]
            after = common.read_first_edit_text(nodes, pkg=self.pkg)
            # The first keystroke may replace a field hint rather than append to it.
            replaced_hint = panel == "bn-BD-primary" and after == symbol and before != after
            if not replaced_hint and after != before + symbol:
                self.fail(f"{panel} tapping {symbol!r} did not commit the expected character")
        return nodes

    def find_secondary_symbols_key(self, nodes: list[dict]) -> dict | None:
        for pattern, fields in (
            (r"^=\\?<$", ("text", "desc")),
            (r"more symbols|secondary symbols|more symbol|আরও প্রতীক|অতিরিক্ত প্রতীক", ("desc", "text")),
            (r"key_pos_.*(?:more_symbol|secondary_symbol)|switch_to_more", ("res",)),
        ):
            node = common.find_node(nodes, pattern, fields, self.pkg)
            if node:
                return node
        # The glyph can be drawn without an accessibility label. Fall back to the
        # leftmost clickable key in the row directly above the bottom keyboard row
        # (excluding the nav bar below the keyboard).
        keys = [n for n in nodes if n.get("pkg") == self.pkg and n["w"] > 0 and n["h"] > 0
                and self.screen_h * 0.70 < n["cy"] < self.screen_h * 0.95]
        if not keys:
            return None
        bottom = max(n["cy"] for n in keys)
        row = [n for n in keys if 40 < bottom - n["cy"] < 230]
        clickable = [n for n in row if n.get("clickable")]
        row = clickable or row
        return sorted(row, key=lambda n: n["cx"])[0] if row else None

    def verify_bangla_localized_keypad(self) -> None:
        _, _, err = common.open_gboard_bangla_layouts(self.pkg, lambda name, _anr=None: self.snap(name)[1], prefix="bn-keypad-lang")
        if err:
            self.fail(f"Failed opening Bangla (Bangladesh) layouts for keypad check: {err}")
        layout_xml, layout_nodes = self.snap("bn-keypad-layout-done", return_xml=True)
        def find_translit_card(xml_txt: str) -> dict | None:
            if not xml_txt or "<hierarchy" not in xml_txt:
                return None
            import xml.etree.ElementTree as ET
            sub = xml_txt[xml_txt.index("<"):]
            end = sub.rfind(">")
            if end < 0:
                return None
            root = ET.fromstring(sub[: end + 1])
            parent_of = {c: p for p in root.iter() for c in p}
            pat = re.compile(r"abc\s*→\s*বাংলা|abc\s*->\s*বাংলা|Transliteration", re.I)
            for el in root.iter("node"):
                lbl = (el.get("text") or el.get("content-desc") or "").strip()
                if not lbl or not pat.search(lbl):
                    continue
                nums = [int(x) for x in re.findall(r"-?\d+", el.get("bounds", ""))]
                if len(nums) != 4:
                    continue
                card = cur = el
                for _ in range(5):
                    p = parent_of.get(cur)
                    if p is None or p.tag != "node":
                        break
                    pb = [int(x) for x in re.findall(r"-?\d+", p.get("bounds", ""))]
                    if len(pb) != 4 or (pb[2] - pb[0]) >= int(self.screen_w * 0.72):
                        break
                    card = cur = p
                active = any(n.get("checked") == "true" or n.get("selected") == "true" for n in card.iter("node"))
                return {"label": lbl, "active": active, "cx": (nums[0] + nums[2]) // 2, "cy": (nums[1] + nums[3]) // 2}
            return None
        translit = find_translit_card(layout_xml)
        if not translit:
            for _ in range(2):
                common.fast_drag(int(self.screen_w * 0.85), int(self.screen_h * 0.28), int(self.screen_w * 0.15), int(self.screen_h * 0.28), duration_ms=300, wait=0.9)
                layout_xml, layout_nodes = self.snap("bn-keypad-layout-scroll", return_xml=True)
                translit = find_translit_card(layout_xml)
                if translit:
                    break
        if not translit:
            self.fail("Missing abc → বাংলা layout; cannot verify bn-XU currency keys")
        if not translit["active"]:
            self.tap_node(translit, wait=0.9)
            layout_xml, layout_nodes = self.snap("bn-keypad-layout-after-xu", return_xml=True)
            translit = find_translit_card(layout_xml)
            if not translit or not translit["active"]:
                self.fail("abc → বাংলা layout was not selected after tapping its card")
        done = common.find_node(layout_nodes, r"^Done$", ("text", "desc"))
        if done:
            self.tap_node(done, wait=1.2)
        if not common.open_text_field(pkg=self.pkg, attempts=8, sleep_s=2.2, clear_task=True, tap_wait=1.8, snap_fn=lambda n: self.snap(f"bn-keypad-open-{n}")[1]):
            self.fail("Could not locate EditText field to open Bangla keypad")
        nodes = self.snap("bn-keypad-open")[1]

        def node_labels(cur_nodes: list[dict]) -> set[str]:
            # Gboard exposes key labels through content-desc on the emulator, not text.
            return {(n.get(field) or "").strip() for n in cur_nodes if n.get("pkg") == self.pkg
                    for field in ("text", "desc")}

        def has_bangla_prime(cur_nodes: list[dict]) -> bool:
            labels = node_labels(cur_nodes)
            return ("?১২৩" in labels or bool(labels & {"ক", "আ", "ধ", "র"})
                    or any(any("\u0980" <= ch <= "\u09FF" for ch in v) for v in labels if 1 <= len(v) <= 2))

        def has_pure_bangla_prime(cur_nodes: list[dict]) -> bool:
            labels = node_labels(cur_nodes)
            bengali = {v for v in labels if 1 <= len(v) <= 2 and all("\u0980" <= ch <= "\u09FF" for ch in v)}
            latin = {v.lower() for v in labels if len(v) == 1 and v.lower() in common.QWERTY_LETTERS}
            return len(bengali) >= 10 and len(latin) < 15

        def has_bn_xu_prime(cur_nodes: list[dict]) -> bool:
            # count_qwerty_keys also counts Bengali letters, so it can't distinguish these layouts.
            latin = {v.lower() for v in node_labels(cur_nodes)} & common.QWERTY_LETTERS
            return len(latin) >= 15 and any(
                n.get("pkg") == self.pkg and ("?১২৩" in (n.get("text") or "") or "?১২৩" in (n.get("desc") or ""))
                for n in cur_nodes
            )

        if common.count_qwerty_keys(nodes, pkg=self.pkg) < 15 and not has_bangla_prime(nodes):
            self.fail("Keyboard did not open to either QWERTY or Bangla layout for keypad verification")

        if not has_pure_bangla_prime(nodes):
            for idx in range(6):
                lb = (
                    common.find_node(nodes, r"key_pos_switch_to_next_language", ("res",), self.pkg)
                    or common.find_node(nodes, r"switch to next language|next language", ("desc",), self.pkg)
                )
                if not lb:
                    break
                self.tap_node(lb, wait=1.1)
                nodes = self.snap(f"bn-keypad-lang-cycle-{idx}")[1]
                if has_pure_bangla_prime(nodes):
                    break

        if not has_pure_bangla_prime(nodes):
            space = find_spacebar_node(nodes, self.screen_w, self.screen_h, self.pkg)
            if space:
                self.adb(f"shell input swipe {space['cx']} {space['cy']} {space['cx']} {space['cy']} 900")
                time.sleep(1.2)
                picker = self.snap("bn-keypad-subtype-picker")[1]
                if (item := common.find_node(picker, r"Bangla|বাংলা")):
                    self.tap_node(item, wait=1.3)
                    nodes = self.snap("bn-keypad-after-pick")[1]

        if not has_pure_bangla_prime(nodes):
            self.fail("Could not switch keyboard to Bangla (bn-BD) to verify localized keypad")
        self.snap("bangla-prime-switch-key")
        sym_key = common.find_node(nodes, r"\?১২৩", ("text", "desc"), self.pkg)
        if not sym_key:
            self.fail("Bangla prime keyboard missing localized '?১২৩' switch key")
        self.tap_node(sym_key, wait=1.0)
        sym_nodes = self.snap("bangla-symbols-panel")[1]
        sym_labels = {(n.get("text") or "").strip() for n in sym_nodes if n.get("pkg") == self.pkg}
        sym_labels |= {(n.get("desc") or "").strip() for n in sym_nodes if n.get("pkg") == self.pkg}
        missing_sym_digits = [d for d in BN_DIGITS if d not in sym_labels]
        if missing_sym_digits:
            self.fail(f"Bangla Symbols panel missing Bengali digits: {missing_sym_digits}")
        sym_nodes = self.check_currency_keys(sym_nodes, "bn-BD-primary", "৳")
        sec_key = self.find_secondary_symbols_key(sym_nodes)
        if not sec_key:
            self.fail("Bangla Symbols panel missing '=\\<' secondary switch key")
        self.tap_node(sec_key, wait=0.9)
        sym2_nodes = self.snap("bangla-symbols-secondary")[1]
        sym2_nodes = self.check_currency_keys(sym2_nodes, "bn-BD-secondary", "৳$")
        back_sym1 = (
            common.find_node(sym2_nodes, r"\?১২৩|\?123", ("text", "desc"), self.pkg)
            or common.find_node(sym2_nodes, r"^(?:কখগ|ABC|abc)$", ("text", "desc"), self.pkg)
        )
        if not back_sym1:
            self.fail("Bangla secondary Symbols panel missing '?১২৩' return key")
        self.tap_node(back_sym1, wait=0.9)
        sym_nodes = self.snap("bangla-symbols-panel-return")[1]
        if not common.find_node(sym_nodes, r"12\s*34|১২\s*৩৪|Numbers|Number pad|Digits|Numeric|সংখ্যা", ("text", "desc"), self.pkg):
            reopen = common.find_node(sym_nodes, r"\?১২৩", ("text", "desc"), self.pkg)
            if reopen:
                self.tap_node(reopen, wait=0.9)
                sym_nodes = self.snap("bangla-symbols-panel-reopen")[1]

        digit_btn = (
            common.find_node(sym_nodes, r"(?:^(?:12\s*34|১২\s*৩৪|Numbers|Number pad|Digits|Numeric|সংখ্যা)|switch to digits|number pad)", ("desc", "text"), self.pkg)
            or common.find_node(sym_nodes, r"key_pos_0_1|digit", ("res",), self.pkg)
        )
        if not digit_btn:
            # Bottom-row digit switch button sits directly beside কখগ / ABC (0x7f0b0003).
            abc_btn = common.find_node(sym_nodes, r"^(?:কখগ|ABC|abc)$", ("text", "desc"), self.pkg)
            if abc_btn:
                row_btns = sorted(
                    [n for n in sym_nodes if n.get("pkg") == self.pkg and n.get("clickable")
                     and abs(n["cy"] - abc_btn["cy"]) <= 80 and n["cx"] > abc_btn["cx"] + 20
                     and (n.get("text") or "").strip() not in (",", ".", "।")
                     and (n.get("desc") or "").strip() not in (",", ".", "।")],
                    key=lambda n: n["cx"],
                )
                digit_btn = row_btns[0] if row_btns else None
        if not digit_btn:
            self.fail("Could not find '1234' digit keypad switch button on Bangla Symbols panel")
        self.tap_node(digit_btn, wait=1.0)
        pad_nodes = self.snap("bangla-digits-keypad")[1]
        pad_texts = {(n.get("text") or "").strip() for n in pad_nodes if n.get("pkg") == self.pkg}
        pad_descs = {(n.get("desc") or "").strip() for n in pad_nodes if n.get("pkg") == self.pkg}
        pad_all = pad_texts | pad_descs
        missing_pad = [d for d in BN_DIGITS if d not in pad_all]
        if missing_pad:
            self.fail(f"Bangla 1234 digit keypad missing Bengali digits: {missing_pad} (saw {sorted(pad_texts)})")
        leaked_ascii = [d for d in "0123456789" if d in pad_texts]
        if leaked_ascii:
            self.fail(f"Bangla 1234 digit keypad leaked ASCII digit keys: {leaked_ascii}")

        typed_seq = ("১", "২", "৩", "০")
        for d in typed_seq:
            key = common.find_node(pad_nodes, f"^{re.escape(d)}$", ("text", "desc"), self.pkg)
            if not key:
                self.fail(f"Could not find Bengali digit key {d!r} to tap")
            self.tap_node(key, wait=0.35)
        time.sleep(0.5)
        after_type = self.snap("bangla-digits-typed")[1]
        committed = "".join(typed_seq)
        found_committed = any(committed in (n.get("text") or "") for n in after_type if n.get("pkg") != self.pkg)
        self.results["checks"]["bangla_digits_typed_seen"] = found_committed
        if not found_committed:
            self.fail(f"Expected typed Bengali digits {committed!r} in EditText")

        abc_back = common.find_node(after_type, r"^(?:কখগ|ABC|abc)$", ("text", "desc"), self.pkg)
        if not abc_back:
            self.fail("Cannot leave Bangla digit keypad to check bn-XU currency keys")
        self.tap_node(abc_back, wait=0.7)
        cur_nodes = self.snap("bn-keypad-back-prime")[1]
        for idx in range(6):
            if has_bn_xu_prime(cur_nodes):
                break
            lb = (
                common.find_node(cur_nodes, r"key_pos_switch_to_next_language", ("res",), self.pkg)
                or common.find_node(cur_nodes, r"switch to next language|next language", ("desc",), self.pkg)
            )
            if not lb:
                break
            self.tap_node(lb, wait=0.9)
            cur_nodes = self.snap(f"bn-xu-lang-cycle-{idx}")[1]
        if not has_bn_xu_prime(cur_nodes):
            self.fail("Could not switch keyboard to abc -> Bangla (bn-XU) to verify currency keys")
        xu_sym_key = common.find_node(cur_nodes, r"\?১২৩", ("text", "desc"), self.pkg)
        if not xu_sym_key:
            self.fail("bn-XU keyboard missing '?১২৩' switch key")
        self.tap_node(xu_sym_key, wait=0.9)
        xu_sym1 = self.check_currency_keys(self.snap("bn-xu-symbols-primary")[1], "bn-XU-primary", "৳")
        xu_sec_key = self.find_secondary_symbols_key(xu_sym1)
        if not xu_sec_key:
            self.fail("bn-XU Symbols panel missing '=\\<' secondary switch key")
        self.tap_node(xu_sec_key, wait=0.9)
        xu_sym2 = self.check_currency_keys(self.snap("bn-xu-symbols-secondary")[1], "bn-XU-secondary", "৳$")
        self.results["checks"]["bn_xu_currency_verified"] = True
        xu_back = (
            common.find_node(xu_sym2, r"\?১২৩|\?123", ("text", "desc"), self.pkg)
            or common.find_node(xu_sym2, r"^(?:ABC|abc|কখগ)$", ("text", "desc"), self.pkg)
        )
        if not xu_back:
            self.fail("Cannot return from the bn-XU Symbols panel")
        self.tap_node(xu_back, wait=0.7)
        en_nodes = self.snap("bn-xu-back-prime")[1]
        if common.find_node(en_nodes, r"সংখ্যা|12\s*34|Numbers|Number pad|Digits|Numeric", ("text", "desc"), self.pkg):
            letters_back = common.find_node(en_nodes, r"key_pos_back_to_prime|^(?:কখগ|ABC|abc)$", ("res", "text", "desc"), self.pkg)
            if letters_back:
                self.tap_node(letters_back, wait=0.7)
                en_nodes = self.snap("bn-xu-back-letters")[1]
        for idx in range(6):
            if common.count_qwerty_keys(en_nodes, pkg=self.pkg) >= 15 and not has_bangla_prime(en_nodes):
                break
            lb = (
                common.find_node(en_nodes, r"key_pos_switch_to_next_language", ("res",), self.pkg)
                or common.find_node(en_nodes, r"switch to next language|next language", ("desc",), self.pkg)
            )
            if not lb:
                break
            self.tap_node(lb, wait=0.8)
            en_nodes = self.snap(f"bn-keypad-return-en-{idx}")[1]
        self.results["checks"]["bangla_localized_keypad_verified"] = True
        guard_lc = getattr(self, "_xml_cache_guard_log", "") or self.adb("shell logcat -d -s RamblerXmlCacheGuard:I")
        guard_ok = bool(re.search(r"RamblerXmlCacheGuard.*Purged stale Gboard XML caches for\s+\S+", guard_lc))
        self.results["checks"]["xml_cache_guard_verified"] = guard_ok
        if not guard_ok:
            self.fail(f"RamblerXmlCacheGuard startup log missing from logcat: {guard_lc[-300:]!r}")

    def run(self) -> int:
        try:
            common.ensure_adb_root(adb_fn=self.adb)
            self.adb("logcat -c")
            self.enable_ime_and_grant_mic()
            self.select_voice_mode(r"^Offline(?:\s*\(Beta\))?$", "offline")
            off_png, _, off_mic = self.inflate_normal_keyboard("ime-offline-mic-icon")
            self._xml_cache_guard_log = self.adb("shell logcat -d -s RamblerXmlCacheGuard:I")
            self.results["checks"]["offline_mic_bounds"] = list(off_mic["b"])
            self.verify_offline_studio_and_download_primary()
            self.verify_all_real_audio_engines()
            self.verify_offline_normal_and_floating_ui()
            self.verify_bangla_localized_keypad()
            self.verify_bangla_llm_and_context_services()
            self.verify_bangla_ai_section()
            self.select_voice_mode(r"^Rambler(?:\+)?$", "rambler-plus")
            rp_png, rp_nodes, rp_mic = self.inflate_normal_keyboard("ime-rambler-plus-mic-icon")
            self.results["checks"]["rambler_plus_mic_bounds"] = list(rp_mic["b"])
            box = (
                min(off_mic["b"][0], rp_mic["b"][0]), min(off_mic["b"][1], rp_mic["b"][1]),
                max(off_mic["b"][2], rp_mic["b"][2]), max(off_mic["b"][3], rp_mic["b"][3]),
            )
            self.results["checks"]["mic_icon_pixel_diff"] = diff = compute_crop_diff(off_png, rp_png, box)
            if diff["changed_pixels"] <= 0 or diff["mean_abs_delta"] < 1.5:
                self.fail(f"Keyboard mic icon did not visibly change between Offline and Rambler+: {diff}")
            online_sheet = self._open_voice_translate_sheet_from_drawer(rp_nodes, "rambler-voice-translate")
            online_sheet_text = "\n".join(f"{n.get('text') or ''} {n.get('desc') or ''}".strip() for n in online_sheet if n.get("pkg") == self.pkg)
            if "Auto" not in online_sheet_text or "Google Translate" not in online_sheet_text or "Settings" not in online_sheet_text:
                self.fail(f"Rambler+ Voice Translate sheet missing Google Translate / Settings labels: {online_sheet_text[:300]}")
            done_on = common.find_node(online_sheet, r"^Done$", ("text", "desc"), self.pkg) or self.fail("Online Voice Translate 'Done' button missing")
            self.tap_node(done_on, wait=0.7)
            self.results["checks"]["online_translate_google_verified"] = True
            mem = self.adb(f"shell dumpsys meminfo {self.pkg}")
            pathlib.Path(self.out_dir, "meminfo.txt").write_text(mem, encoding="utf-8")
            self.results["checks"]["total_pss_kb"] = pss = parse_meminfo_total_pss_kb(mem)
            ov_mem = self.adb(f"shell dumpsys meminfo {self.pkg}:offline_voice")
            pathlib.Path(self.out_dir, "meminfo-offline-voice.txt").write_text(ov_mem, encoding="utf-8")
            self.results["checks"]["offline_voice_pss_kb"] = parse_meminfo_total_pss_kb(ov_mem)
            if pss is None or pss > MAX_PSS_KB:
                self.fail(f"TOTAL PSS {pss} KB invalid or exceeds {MAX_PSS_KB} KB")
            self.verify_coexistence_with_main_app()
            self.results["passed"] = True
        except Exception as exc:
            self.log(f"E2E error: {exc!r}")
            if str(exc) not in self.results["errors"]:
                self.results["errors"].append(str(exc))
        finally:
            lc = self.adb("logcat -d -t 25000 -v threadtime", timeout=45)
            pathlib.Path(self.out_dir, "logcat.txt").write_text(lc, encoding="utf-8")
            self.results["logcat"] = scan = scan_offline_logcat_errors(lc, self.pkg)
            if scan["fatal"] or scan["anr"] or scan["art_errors"] or scan.get("native_crashes"):
                self.results["passed"] = False
                self.results["errors"].append(f"Logcat errors detected: {scan}")
            common.write_json(os.path.join(self.out_dir, "report.json"), self.results)
            self.log(f"Finished: passed={self.results['passed']} checks={self.results['checks']}")
        return 0 if self.results["passed"] else 1


def main() -> int:
    args = parse_args()
    return OfflineVoiceAiDriver(
        args.out_dir,
        pkg=args.package,
        audio_dir=args.audio_dir,
        verify_all_engines=args.verify_all_engines,
        verify_bangla_llm=args.verify_bangla_llm,
        apk_path=args.apk_path,
        coexist_main_apk=args.coexist_main_apk,
        coexist_main_tag=args.coexist_main_tag,
    ).run()


if __name__ == "__main__":
    raise SystemExit(main())

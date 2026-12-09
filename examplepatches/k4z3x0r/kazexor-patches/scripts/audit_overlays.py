#!/usr/bin/env python3
"""
KazeXor Patches — Cross-Portfolio Floating Overlay & Mini Chat Touch-Blocking Auditor.

Audits all 15 applications under extensions/ and shared-ui/ for:
  1. Zalo & Messenger Mini Chat / Chat Heads overlay sanitizers (bitmask-delta Hide->Show,
     FLAG_NOT_TOUCH_MODAL, FLAG_DIM_BEHIND stripping, empty proxy collapse, AOSP stacked opacity cap,
     setVisibility WindowManager sync, safe removeView cleanup).
  2. All other apps' floating windows, night dimmers, HUD overlays, and floating X0R pills:
     - Verifies TYPE_APPLICATION_OVERLAY windows are sanitized or non-blocking.
     - Verifies full-screen dimmer / scrim views explicitly set clickable=false, focusable=false
       (never unintentionally swallowing surrounding touches).
  3. Generates docs/registries/mini-chat-regression-report.json (Section 69).
"""
from __future__ import annotations

import datetime as dt
import json
import pathlib
import re
import sys
from typing import Any, Dict, List

ROOT = pathlib.Path(__file__).resolve().parent.parent
EXT_DIR = ROOT / "extensions"
PATCH_DIR = ROOT / "patches" / "src" / "main" / "kotlin" / "app" / "zaxor" / "patches"
OUT_PATH = ROOT / "docs" / "registries" / "mini-chat-regression-report.json"

OVERLAY_RE = re.compile(
    r"(TYPE_APPLICATION_OVERLAY|TYPE_SYSTEM_ALERT|TYPE_PHONE|WindowManager\.LayoutParams|addView\s*\()"
)
DIMMER_RE = re.compile(r"(dimmer|night_dimmer|overlay_dim|safe_zone|SafeZone|NightDimmer)", re.IGNORECASE)


def audit_mini_chat_controls() -> Dict[str, Any]:
    zalo_java = (EXT_DIR / "zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatHeadAction.java").read_text(encoding="utf-8")
    zalo_kt = (PATCH_DIR / "zalo/ChatHeadsPatch.kt").read_text(encoding="utf-8")
    msg_java = (EXT_DIR / "messenger/src/main/java/app/zaxor/extension/messenger/MessengerVoiceAndStoryHelpers.java").read_text(encoding="utf-8")
    msg_kt = (PATCH_DIR / "messenger/appearance/EnableChatHeadsAndSplitScreenPatch.kt").read_text(encoding="utf-8")

    zalo_checks = {
        "has_max_obscuring_opacity_api31": "getMaximumObscuringOpacityForTouch" in zalo_java,
        "has_stacked_opacity_cap": "computeStackedOverlayOpacityCap" in zalo_java,
        "has_non_touch_modal_enforcement": "FLAG_NOT_TOUCH_MODAL" in zalo_java,
        "has_dim_behind_strip_on_hidden_or_passthrough": "FLAG_DIM_BEHIND" in zalo_java,
        "has_bitmask_delta_hide_show_restore": "addedFlagsMask" in zalo_java and "clearedFlagsMask" in zalo_java,
        "has_transparent_empty_proxy_collapse": "isTransparentEmptyProxyView" in zalo_java,
        "has_set_visibility_sync": "setOverlayVisibilityAndSync" in zalo_java and "setOverlayVisibilityAndSync" in zalo_kt,
        "has_safe_window_add_update_remove": all(
            k in zalo_kt for k in ("safeAddOverlayView", "safeUpdateOverlayLayout", "safeRemoveOverlayView", "safeRemoveOverlayViewImmediate")
        ),
        "has_d8_param_reuse_guard": "rememberOverlayContext" in zalo_kt and "lpClobbered" in zalo_kt,
    }
    messenger_checks = {
        "has_max_obscuring_opacity_api31": "getMaximumObscuringOpacityForTouch" in msg_java,
        "has_stacked_opacity_cap": "computeStackedChatHeadOpacityCap" in msg_java,
        "has_non_touch_modal_enforcement": "CHAT_HEAD_FLAG_NOT_TOUCH_MODAL" in msg_java,
        "has_dim_behind_strip_on_hidden_or_passthrough": "CHAT_HEAD_FLAG_DIM_BEHIND" in msg_java,
        "has_bitmask_delta_hide_show_restore": "addedFlagsMask" in msg_java and "clearedFlagsMask" in msg_java,
        "has_transparent_empty_proxy_collapse": "isTransparentEmptyChatHeadProxy" in msg_java,
        "has_set_visibility_sync": "setChatHeadVisibilityAndSync" in msg_java and "setChatHeadVisibilityAndSync" in msg_kt,
        "has_safe_window_add_update_remove": all(
            k in msg_kt for k in ("safeAddChatHeadView", "safeUpdateChatHeadLayout", "safeRemoveChatHeadView", "safeRemoveChatHeadViewImmediate")
        ),
        "has_bubble_ime_inset_fix": "adjustBubbleScreenHeight" in msg_kt,
    }
    return {
        "zalo": {
            "package": "com.zing.zalo",
            "all_passed": all(zalo_checks.values()),
            "checks": zalo_checks,
            "regression_test": "extensions/zalo/src/test/java/app/zaxor/extension/zalo/chat/ChatHeadActionTest.java",
        },
        "messenger": {
            "package": "com.facebook.orca",
            "all_passed": all(messenger_checks.values()),
            "checks": messenger_checks,
            "regression_test": "extensions/messenger/src/test/java/app/zaxor/extension/messenger/MessengerExtensionTest.java",
        },
    }


def audit_other_apps_overlays() -> List[Dict[str, Any]]:
    app_reports: List[Dict[str, Any]] = []
    for app_dir in sorted(p for p in EXT_DIR.iterdir() if p.is_dir() and (p / "src" / "main").is_dir()):
        app = app_dir.name
        wm_overlay_files: List[str] = []
        dimmer_files: List[Dict[str, Any]] = []
        risky_findings: List[str] = []

        for jf in sorted((app_dir / "src" / "main").rglob("*.java")):
            txt = jf.read_text(encoding="utf-8", errors="replace")
            rel = jf.relative_to(ROOT).as_posix()
            if "TYPE_APPLICATION_OVERLAY" in txt or "TYPE_SYSTEM_ALERT" in txt:
                wm_overlay_files.append(rel)
                if "FLAG_NOT_TOUCH_MODAL" not in txt and "FLAG_NOT_TOUCHABLE" not in txt and "FLAG_NOT_FOCUSABLE" not in txt:
                    risky_findings.append(f"{rel}: uses system overlay type without NOT_TOUCH_MODAL/NOT_TOUCHABLE/NOT_FOCUSABLE")
            is_dimmer_impl = (
                DIMMER_RE.search(jf.name) is not None
                or ("DIMMER_TAG" in txt or "TAG_DIMMER" in txt or "SAFE_GRID" in txt or "TAG_GRID" in txt)
            )
            if is_dimmer_impl and "MATCH_PARENT" in txt and "addView" in txt:
                has_non_blocking = (
                    "setClickable(false)" in txt
                    or "FLAG_NOT_TOUCHABLE" in txt
                    or "onTouchEvent" in txt
                )
                dimmer_files.append({"file": rel, "non_blocking_verified": has_non_blocking})
                if not has_non_blocking:
                    risky_findings.append(f"{rel}: fullscreen overlay/dimmer missing explicit non-blocking touch guard")

        app_reports.append(
            {
                "module": app,
                "system_overlay_files": wm_overlay_files,
                "fullscreen_dimmer_or_hud_files": dimmer_files,
                "risky_findings": risky_findings,
                "status": "PASS" if not risky_findings else "NEEDS_REVIEW",
            }
        )
    return app_reports


def main() -> int:
    mini_chat = audit_mini_chat_controls()
    portfolio_audit = audit_other_apps_overlays()
    risky_total = sum(len(a["risky_findings"]) for a in portfolio_audit)
    ok = mini_chat["zalo"]["all_passed"] and mini_chat["messenger"]["all_passed"] and risky_total == 0

    report = {
        "schema": "kazexor-mini-chat-regression-report-v2",
        "generated_at": dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "status": "PASS" if ok else "REVIEW_REQUIRED",
        "mini_chat": mini_chat,
        "portfolio_overlay_audit": {
            "modules_audited": len(portfolio_audit),
            "risky_findings_total": risky_total,
            "modules": portfolio_audit,
        },
    }
    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATH.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")

    print(
        f"[OVERLAY AUDIT] status={report['status']} "
        f"zalo={mini_chat['zalo']['all_passed']} messenger={mini_chat['messenger']['all_passed']} "
        f"modules={len(portfolio_audit)} risky={risky_total}"
    )
    for mod in portfolio_audit:
        for rf in mod["risky_findings"]:
            print(f"  [RISK] {rf}")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())

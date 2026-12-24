#!/usr/bin/env python3
"""Verify the Lurk settings registry of a patched Rumble APK, or the stored copy of it.

Checks that the registry names Rumble, that keys are unique, that each setting's section is one of the
screen's sections, and that every setting starts at the default written down here: off for everything except
privacy, lockout protection, nags, restoring expected behavior and the chat features that match Twitch's. A
setting without a line here fails, so a new switch gets its default decided on purpose.

Usage: python3 -I tests/rumble/verify_settings.py [patched.apk | registry.json]
Without an argument it checks tests/shared/registry/rumble.json (bin/test-host); bin/test-rumble gives it the APK.
"""
import importlib.util
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
STORED = HERE.parent / "shared" / "registry" / "rumble.json"

SECTIONS = {"Privacy", "Interface", "Playback", "Chat", "Premium", "Advanced"}

# Where each setting starts with the patches' default options: off for new behavior, on for privacy,
# lockout protection, nags, restoring expected behavior and the chat features that match Twitch's.
DEFAULTS = {
    "block_ads": "true",
    "block_cookie_notice": "true",
    "disable_analytics": "true",
    "keep_watch_progress": "false",
    "clean_share_links": "true",
    "hide_premium_upsells": "true",
    "hide_shorts": "false",
    "hide_tipping": "false",
    "video_quality": "0",
    "autoplay_next_video_off": "false",
    "feed_previews_off": "false",
    "background_audio": "false",
    "default_speed": "0",
    "hide_join_button": "false",
    "hide_shop_button": "false",
    "hide_comments": "false",
    "hide_related_videos": "false",
    "hide_premium_only": "false",
    "player_gestures": "false",
    "remote_keys": "true",
    "unlock_premium": "true",
    "block_update_prompts": "true",
    "exact_counts": "false",
    "video_quality_live": "false",
    "video_quality_mobile": "0",
    "chat_hide_pinned": "false",
    "chat_hide_raid_notices": "false",
    "chat_hide_gift_notices": "false",
    "chat_hide_sponsor_reads": "false",
    "chat_hide_badges": "false",
    "chat_hide_all": "false",
    "show_deleted_messages": "true",
    "chat_timestamps": "true",
    "chat_keywords": "true",
    "chat_highlight_mentions": "true",
    "chat_highlight_vibrate": "false",
    "chat_highlight_words": "",
    "chat_blocked_words": "",
    "chat_blocked_users": "",
    "no_search_history": "true",
    "resume_signed_out": "true",
    "remember_speed": "false",
    "fill_screen": "false",
    "audio_focus": "0",
    "keep_screen_on_paused": "false",
    "sleep_timer": "0",
    "startup_tab": "-1",
    "hide_create_tab": "false",
    "my_feed_list": "false",
    "home_hide_categories": "false",
    "home_hide_creators": "false",
    "home_hide_playlists": "false",
    "home_hide_titles": "",
    "refresh_stream": "true",
    "seek_seconds": "0",
    "amoled_black": "false",
    "amoled_near_black": "false",
    "video_stats": "false",
    "chat_anonymous": "false",
    "remote_paused_info": "false",
    "tabletop_mode": "false",
    "app_font": "0",
    "emoji_font": "0",
    "black_video_bars": "false",
    "hold_speed": "false",
    "force_landscape": "false",
    "stream_filter": "false",
    "stream_blocked_channels": "",
    "stream_blocked_categories": "",
    "stream_blocked_words": "",
    "app_icon": "0",
    "debug_logging": "false",
    "language": "system",
}


def registry(source):
    if source.suffix == ".json":
        return json.loads(source.read_text())
    spec = importlib.util.spec_from_file_location("expected_hooks", HERE / "expected_hooks.py")
    hooks = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(hooks)
    found = hooks.registry(source)
    assert found, f"{source} has no Lurk settings registry for Rumble"
    return found


def main():
    if len(sys.argv) > 2:
        sys.exit(__doc__)
    reg = registry(Path(sys.argv[1]) if len(sys.argv) == 2 else STORED)
    assert reg["app"] == "Rumble", "Wrong app in the registry"
    settings = reg["settings"]
    keys = [s["key"] for s in settings]
    assert len(keys) == len(set(keys)), "Duplicate setting keys"
    for s in settings:
        assert s["section"] in SECTIONS, f"{s['key']}: unknown section {s['section']}"
        if s["key"] == "block_cookie_notice":
            assert s["restart"] is True, "cookie blocking must offer restart after either toggle"
        if s["type"] == "choice":
            assert s["default"] in [v for _, v in s["choices"]], f"{s['key']}: default is not a choice"
        if s["parent"] is not None:
            assert s["parent"] in keys, f"{s['key']}: missing parent {s['parent']}"
    for s in settings:
        assert s["key"] in DEFAULTS, f"{s['key']}: no default written down in tests/rumble/verify_settings.py"
        assert s["default"] == DEFAULTS[s["key"]], f"{s['key']}: default {s['default']!r}, expected {DEFAULTS[s['key']]!r}"
    print(f"PASS Rumble settings registry: {len(keys)} settings start at their defaults")


if __name__ == "__main__":
    main()

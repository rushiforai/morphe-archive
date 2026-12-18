# Engineering Checkpoint — Zalo 26.12.02 Full REA & Hidden Client Flags Sweep (2026-12-17)

- **Date:** 2026-12-17 (UTC+7)
- **Branch:** `dev`
- **Target Application:** Zalo (`com.zing.zalo`, `26.12.02` / `261202901`, `apks/zalo/base.apk` + `split_config.arm64_v8a.apk` + `split_config.xxhdpi.apk`)

## 1. Full REA Baseline (`26.12.02`)
- Executed `python scripts/rea_pipeline.py --app zalo --force` (`72.28s`, `PASS`):
  - `54,556` classes (`obfuscationRatio: 71.3%`), `259,192` methods, `282,855` fields, `6,217` indexed strings, `38,969` resources, `40` native `.so` libraries (`arm64-v8a`), `106` entry points, `182` dependencies.
  - Compatibility cross-reference: `153/153` Zalo patch files (`70` `VERIFIED_SYMBOLS_PRESENT`, `83` `RUNTIME_OR_CONFIG_ONLY`), `184/184` referenced classes matched (`missingUniqueClassesCount: 0`, `optionalLegacyFallbackCount: 0`, `compatibilityRisk: LOW`).
- Regenerated REA deliverables via `python scripts/rea_generate_reports.py`.

## 2. DEX Hidden Feature & Legacy Flag Sweep (`26.12.02`)
Swept all `874` `@`-delimited remote config keys and `247` unhandled `CONFIG_ENABLE_*` / `ENABLE_*` legacy keys in `apks/zalo/base.apk` DEX pools, traced their exact DEX reader signatures (`Le3m;->f:I`, `Lpzy;->i:I`, `Lx4m;->s:J`, `Lc8k;->V:I`, `Lc8k;->U:Z`), and wired **17 verified client-side flags** (excluding server/zCloud-subscription-gated and promo/feedback keys) into `ZaloRemoteConfig`:

- **Toggle 1 (`FLAG_HIDDEN_CHAT_UX`):**
  - `chat_animated_content@enable` (`int -> 1`)
  - `chat_thumb_generate@enable` (`int -> 1`)
  - `chat@message@wrong_message_timestamp@enable` (`int -> 1`)
  - `ENABLE_CHAT_BUBBLES_ANDROID_11` (`legacyInt -> 1`)
  - `ENABLE_COMMENT_PHOTO_STICKER` (`legacyBool -> true`)
  - `ENABLE_AUTO_PLAY_STICKER_IN_STICKER_POPUP` (`legacyBool -> true`)
- **Toggle 2 (`FLAG_HIDDEN_MEDIA_READER`):**
  - `media_picker@pick_quality@using_remember_quality` (`int -> 1`)
  - `media_picker@pick_quality@show_beta_badge` (`int -> 0`)
- **Toggle 3 (`FLAG_HIDDEN_NETWORK_CAMERA`):**
  - `cache_manager@enable` (`int -> 1`)
  - `platform@webview@preinit@enable` (`int -> 1`)
- **Toggle 4 (`FLAG_HIDDEN_SOCIAL_BEAUTY`):**
  - `social@emoji_status@anim_tab_me@enable` (`int -> 1`)
  - `features@profile_music@suggest_music@enable` (`int -> 1`)
  - `friend_profile@enable` (`int -> 1`)
- **Toggle 5 (`FLAG_HIDDEN_TOOLS_CLEANUP`):**
  - `safety@zinstant@security_hub@enable` (`int -> 1`)
  - `friend@relation_cleanup@filter_chat@enable` (`long -> 1L`)
  - `friend@relation_cleanup@suggest_from_delete_friend@enable` (`long -> 1L`)
  - `ENABLE_BIOMETRIC_SETTING_2FA_LOGIN` (`legacyInt -> 1`)
  - `ENABLE_BIG_OLD_FILE_TOOL` (`legacyBool -> true`)
- **Toggle 6 (`FLAG_HIDDEN_SPEECH_TRANSLATE_CALL`):**
  - `ENABLE_CALL_TEXT_SUPPORT` (`legacyInt -> 1`)

## 3. Verification
- `ZaloRemoteConfigTest` (`zalo261202SweepUnlocksAll17VerifiedClientFlags` + all existing tests): `PASS`
- `portfolio_quality_gate.py --root . --strict-warnings`: `PASS` (`blockers=0, warnings=0`)
- `bytecode_safety_gate.py --strict`: `PASS` (`HIGH=0, MEDIUM=0, LOW=0`)
- `REAL_DEVICE_TEST_REQUIRED` for live UI/runtime verification on Android 11+ / API 35.

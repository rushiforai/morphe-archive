# Quiz study helper

- **Patch name:** `Quiz study helper`
- **Category:** `Learning`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`quizStudyHelper`, enabled by default when built into the APK)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`QuizStudyHelperPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/learning/QuizStudyHelperPatch.kt)

## What It Does

Unlocks W3Schools' built-in study assistance controls across all quiz question types:

- **Before submitting (`disabled` / `enabled` footer state):** Renders subtle **Fill answer** and **Learn why** (`ExplanationDrawer`) buttons above the main **Check** button when you get stuck. Tapping **Fill answer** populates the real React answer state without marking `isAnswerRevealed`, so you can review the answer and tap **Check** normally.
- **After a wrong answer (`wrong` footer state):** Unlocks the native **Show answer / Hide answer** toggle across all 5 question types instead of restricting it to optionless `fill-in-blank` steps:
  - `fill-in-blank` (typed & chip-based)
  - `multiple-choice` (single-select & multi-select)
  - `locate-error-line`
  - `spot-the-error`
  - `put-in-order`

## How It Works

1. `QUIZ_FOOTER_PRE_SUBMIT_REGEX` injects the pre-submit action row into the quiz footer (`eT`) in `ebc310b7b0a41358.js` (`1.0.11`) / `9db896816db97f70.js` (`1.0.8`).
2. `QUIZ_RESET_SETTERS_REGEX` registers `__akiraFill(question, fillBlanksFn)` alongside the player's state setters (`setSingle`, `setMulti`, `setOrder`, `setBlanks`).
3. `QUIZ_ON_SHOW_ANSWER_REGEX` routes `onShowAnswer` through `__akiraFill` when `quizStudyHelper` is enabled, preserving exact stock behavior when toggled off in **Settings → Akira patches**.

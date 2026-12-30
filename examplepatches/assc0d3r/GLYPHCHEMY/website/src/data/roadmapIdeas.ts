export type RoadmapSubsystem =
  | 'typing'
  | 'suggestions'
  | 'clipboard'
  | 'voice'
  | 'visuals'
  | 'privacy';

export type RoadmapStage = 'backlog' | 'exploring' | 'planned' | 'prototyping';

export type RoadmapEffort = 'quick-win' | 'medium' | 'deep-hook';

export interface RoadmapIdea {
  id: string;
  title: string;
  summary: string;
  subsystem: RoadmapSubsystem;
  stage: RoadmapStage;
  effort: RoadmapEffort;
  baseVotes: number;
  buildsOn: string[];
  hookNotes: string;
  quickWin?: boolean;
  userSubmitted?: boolean;
  createdAt?: string;
}

export const ROADMAP_SUBSYSTEMS: ReadonlyArray<{
  id: RoadmapSubsystem;
  label: string;
  shortLabel: string;
}> = [
  { id: 'typing', label: 'Typing & Gestures', shortLabel: 'Typing' },
  { id: 'suggestions', label: 'Suggestion Strip', shortLabel: 'Suggestions' },
  { id: 'clipboard', label: 'Clipboard & Productivity', shortLabel: 'Clipboard' },
  { id: 'voice', label: 'Voice & OCR', shortLabel: 'Voice & OCR' },
  { id: 'visuals', label: 'Visuals & Haptics', shortLabel: 'Visuals' },
  { id: 'privacy', label: 'Privacy & Architecture', shortLabel: 'Privacy' },
];

export const ROADMAP_STAGES: ReadonlyArray<{
  id: RoadmapStage;
  label: string;
  description: string;
}> = [
  { id: 'prototyping', label: 'Prototyping', description: 'Active hook exploration' },
  { id: 'planned', label: 'Planned', description: 'High-value next targets' },
  { id: 'exploring', label: 'Exploring', description: 'Feasibility & UX design' },
  { id: 'backlog', label: 'Idea Backlog', description: 'Community & brainstorm concepts' },
];

export const ROADMAP_EFFORT_LABELS: Record<RoadmapEffort, string> = {
  'quick-win': 'Quick win',
  medium: 'Medium',
  'deep-hook': 'Deep hook',
};

export const INITIAL_ROADMAP_IDEAS: RoadmapIdea[] = [
  // 1. Typing, Gestures & Cursor Precision
  {
    id: 'smart-pair-auto-close',
    title: 'Smart Pair Auto-Close & Wrap Selection',
    summary:
      'Typing (, [, {, ", or ` with text selected wraps the selection; with no selection, inserts the pair and steps the cursor left once. Backspacing between an empty pair deletes both.',
    subsystem: 'typing',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 42,
    buildsOn: ['Toolbar Text Action Service Capture'],
    hookNotes:
      'Pure InputConnection commit/selection hook inspired by expressive smart_quotes.js; guards password and numeric input types.',
    quickWin: true,
  },
  {
    id: 'shift-spacebar-select',
    title: 'Shift + Spacebar Drag to Select Text',
    summary:
      'Hold Shift while sliding across the spacebar to highlight characters or words instead of merely moving the cursor—desktop-style Shift+Arrow selection on mobile.',
    subsystem: 'typing',
    stage: 'prototyping',
    effort: 'medium',
    baseVotes: 51,
    buildsOn: ['Samsung Spacebar Gestures', 'Toolbar Text Action Service Capture'],
    hookNotes:
      'Pairs the spacebar gesture/cursortrackpad delta emitter with setSelection(anchor, focus) while Shift is latched or held.',
    quickWin: true,
  },
  {
    id: 'spacebar-word-acceleration',
    title: 'Word-Jump & Line-Edge Spacebar Acceleration',
    summary:
      'Fast drags during spacebar cursor scrubbing snap word-by-word (or to line start/end on a flick), with distinct subtle haptic ticks for char, word, and line boundaries.',
    subsystem: 'typing',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 28,
    buildsOn: ['Samsung Spacebar Gestures', 'Keypress Vibration Intensity Control'],
    hookNotes:
      'Adds a velocity threshold inside GboardSpacebarCursorSender and dispatches graduated VibrationEffect amplitudes.',
  },
  {
    id: 'accidental-send-guard',
    title: 'Accidental Enter / Send Guard',
    summary:
      'In chat and form apps, require a double-tap or brief hold on the Send IME action when a draft exceeds N characters or ends mid-sentence (trailing comma or conjunction).',
    subsystem: 'typing',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 24,
    buildsOn: ['Per-app profiles', 'Enter Key Tasker Event'],
    hookNotes:
      'Intercepts performEditorAction(IME_ACTION_SEND) using surrounding text checks and an optional per-app profile toggle.',
  },
  {
    id: 'backspace-unautocorrect-lock',
    title: 'Smart Backspace Un-Autocorrect Lock',
    summary:
      'Pressing backspace right after an auto-correction reverts it and temporarily blacklists that replacement for the rest of the session so slang or handles stop getting overwritten.',
    subsystem: 'typing',
    stage: 'exploring',
    effort: 'deep-hook',
    baseVotes: 37,
    buildsOn: ['Swipe Right to Undo', 'Learn typed words'],
    hookNotes:
      'Tracks the last committed autocorrect pair per editor session and suppresses identical replacement candidates until input finishes.',
  },
  {
    id: 'number-row-math-flick',
    title: 'Number-Row Flick for Math & Units',
    summary:
      'Quick-swipe down on the number row for superscripts, fractions, and symbols (², ³, ½, °, ±, ×, ÷) without switching to the symbol pages.',
    subsystem: 'typing',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 19,
    buildsOn: ['Custom Hold Popups', 'Custom Symbols'],
    hookNotes:
      'Extends soft-key flick mappings for the dedicated number row while preserving existing long-press popups.',
  },
  {
    id: 'adaptive-edge-mistap-guard',
    title: 'Adaptive Edge-Mistap Guard',
    summary:
      'Shrinks accidental period taps in URL/search bars (ending the classic how.are.you typo) and adds an optional ignore-interval on Enter right after fast Backspace repeats.',
    subsystem: 'typing',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 33,
    buildsOn: ['Field adaptation', 'Backspace Repeat Haptic Feedback'],
    hookNotes:
      'Mirrors GboardLatinGlobeKeyIgnoreIntervalRuntime with a configurable post-backspace cooldown and search-field period bias.',
  },

  // 2. Suggestion Strip & Inline Intelligence
  {
    id: 'inline-unit-timezone-converter',
    title: 'Inline Unit, Currency & Timezone Converter',
    summary:
      'Typing 72f, 15kg, 140usd, or 3pm est surfaces a one-tap converted chip (22.2 °C, 33.1 lb, 12:00 PM local) directly inside Gboard’s native suggestion strip.',
    subsystem: 'suggestions',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 56,
    buildsOn: ['Simple Calculator'],
    hookNotes:
      'Plugs deterministic unit/timezone parsers straight into GboardCalculatorEngine and GboardCalculatorSuggestionView.',
    quickWin: true,
  },
  {
    id: 'inline-date-resolver',
    title: 'Inline Date & Relative-Time Resolver',
    summary:
      'Typing next fri, +3d, now, or iso suggests formatted dates (Fri, Dec 11 · 2026-12-04 · 11:01 AM) inline without opening a popup panel.',
    subsystem: 'suggestions',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 39,
    buildsOn: ['Simple Calculator', 'Snippets & Scripts'],
    hookNotes:
      'Reuses expressive datetime.json formatting rules via the suggestion-strip candidate pipeline; zero network access required.',
  },
  {
    id: 'universal-slash-commands',
    title: 'Universal Slash-Commands & Trigger Expansion',
    summary:
      'Typing ;addr, /shrug, or ::sig displays a native suggestion-strip chip backed by Snippets & Scripts (including dynamic QuickJS transforms) without tapping a toolbar icon.',
    subsystem: 'suggestions',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 44,
    buildsOn: ['Snippets & Scripts', 'At-Mention & Email Strip Suggestions'],
    hookNotes:
      'Matches user-defined prefixes in the composing token and invokes QuickJsScriptEvaluator lazily when the chip is tapped.',
  },
  {
    id: 'code-identifier-suggestions',
    title: 'Code & Identifier Strip Suggestions',
    summary:
      'In terminal, IDE, and code fields, tokenize camelCase, snake_case, CLI flags (--verbose), and #hex colors instead of fighting them with prose spellcheck.',
    subsystem: 'suggestions',
    stage: 'backlog',
    effort: 'medium',
    baseVotes: 26,
    buildsOn: ['Field adaptation', 'Learn typed words'],
    hookNotes:
      'Switches WordIndex tokenization mode when the active editor matches a code/terminal profile.',
  },
  {
    id: 'duplicate-word-bracket-chip',
    title: 'Live Duplicate-Word & Unclosed-Bracket Chip',
    summary:
      'Quietly offers a one-tap fix chip in the suggestion strip when you type repeated words ("the the") or leave an unmatched parenthesis or quote in the current sentence.',
    subsystem: 'suggestions',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 21,
    buildsOn: ['Spell Checker Chips', 'Grammar Checker'],
    hookNotes:
      'Lightweight regex scan over the last 120 chars before the cursor with zero latency or cloud requests.',
  },
  {
    id: 'bilingual-autolearn-expansion',
    title: 'Multi-Locale Auto-Learn Expansion',
    summary:
      'Expand local on-device word learning beyond Arabic and English to any installed Gboard language, with one-tap sync to Gboard’s personal dictionary and Rambler voice dictionary.',
    subsystem: 'suggestions',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 29,
    buildsOn: ['Learn typed words', 'Rambler personal dictionary'],
    hookNotes:
      'Generalizes WordText script filters in learnwords and adds a shared JSON export adapter for WordBackup.',
  },

  // 3. Clipboard & Productivity
  {
    id: 'clipboard-filter-tabs',
    title: 'Clipboard Auto-Categorization & Filter Tabs',
    summary:
      'Compact filter row above the clipboard grid (All, Links, OTP / Codes, Images, Pinned, Long) classified locally via regex—no cloud calls. Also extracts entity sub-chips (W11): copied text like “Your code is 482910… Call +91 98765 43210” offers OTP, phone, URL and email as separate one-tap paste chips.',
    subsystem: 'clipboard',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 47,
    buildsOn: ['Clipboard history', 'Clear Unpinned Clipboard Button', 'Smart OTP Auto-Expire'],
    hookNotes:
      'Injects a lightweight tab strip via GboardClipboardHeaderLayout and filters items inside GboardClipboardLoaderHookAdapter. Entity extraction reads clip factory Lfsl;->b (2048-char cap) and skips sensitive clip extras.',
    quickWin: true,
  },
  {
    id: 'smart-otp-auto-expire',
    title: 'Smart OTP Auto-Expire',
    summary:
      'Detects 4–8 digit verification codes copied to clipboard, pins them to the first suggestion slot for 2 minutes, then auto-purges them immediately after paste or expiry.',
    subsystem: 'clipboard',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 53,
    buildsOn: ['Clipboard history', 'Hidden Flags Override'],
    hookNotes:
      'Extends GboardClipboardRetentionFeature and GboardClipboardCountdownFeature with a short-TTL OTP classifier.',
    quickWin: true,
  },
  {
    id: 'paste-with-transform',
    title: 'Paste-With-Transform Long-Press Menu',
    summary:
      'Long-pressing a clipboard card offers quick transforms before pasting: plain single-line text, Title/lower/UPPER case, Markdown link, quote (> ), or a custom QuickJS script.',
    subsystem: 'clipboard',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 36,
    buildsOn: ['Clipboard Drag-to-Reorder', 'Snippets & Scripts'],
    hookNotes:
      'Extends the stationary long-press popup menu preserved by Clipboard Drag-to-Reorder without disrupting drag ordering.',
  },
  {
    id: 'deep-link-cleaner-rules',
    title: 'Custom Link Cleaner Rules & Preview Diff',
    summary:
      'Add user-editable regex/domain rules (e.g., x.com → fxtwitter.com, trim Amazon URLs to /dp/ID, strip amp) plus a subtle diff note with a one-tap "paste raw" fallback.',
    subsystem: 'clipboard',
    stage: 'exploring',
    effort: 'quick-win',
    baseVotes: 31,
    buildsOn: ['Clean clipboard links'],
    hookNotes:
      'Wraps GboardClipboardTrackingUrlCleaner with an ordered user rule table and stores the raw copy in transient memory.',
  },
  {
    id: 'sensitive-clipboard-masking',
    title: 'Sensitive Clipboard Masking (Blur-Until-Tap)',
    summary:
      'Automatically blurs clipboard grid previews matching API keys, card numbers, or passwords so shoulder-surfers cannot read them when opening clipboard history. Also checks at paste time (W16): a clip marked sensitive asks for a second tap within 4 seconds before it pastes into a non-password field.',
    subsystem: 'clipboard',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 38,
    buildsOn: ['Clipboard history', 'Field adaptation'],
    hookNotes:
      'Builds directly on GboardClipboardSensitiveContentFeature and GboardClipboardCardPreviewFeature with tap-to-reveal. Two-pass hygiene tags copy-time hashes in RAM via Lfsl;->b and guards paste dispatch in Lfsp;->m.',
  },
  {
    id: 'multi-item-batch-paste',
    title: 'Multi-Item Batch Paste',
    summary:
      'In clipboard multi-select mode, add a "Paste combined" action with a selectable join separator (newline, comma, space, or Markdown bullet list).',
    subsystem: 'clipboard',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 23,
    buildsOn: ['Clipboard history', 'Toolbar Editing Buttons'],
    hookNotes:
      'Hooks into GboardClipboardSelectionBinding and GboardClipboardSelectAllRuntime header actions.',
  },
  {
    id: 'clipboard-search-bar',
    title: 'Inline Clipboard Search Bar',
    summary:
      'Adds a compact filter input inside the clipboard panel header so users keeping long or permanent history can locate older clips instantly.',
    subsystem: 'clipboard',
    stage: 'backlog',
    effort: 'medium',
    baseVotes: 41,
    buildsOn: ['Clipboard history', 'Web Clipboard'],
    hookNotes:
      'Requires focus-safe inline filtering inside the IME window without stealing editor InputConnection focus.',
  },

  // 4. Voice Typing (Rambler) & OCR
  {
    id: 'voice-instruction-presets',
    title: 'Voice Instruction Presets (Quick Tone Chips)',
    summary:
      'One-tap chips on the Rambler listening bar (Concise, Formal, Bullets, Code comment, Translate → EN) that append to custom instructions for a single utterance.',
    subsystem: 'voice',
    stage: 'planned',
    effort: 'medium',
    baseVotes: 34,
    buildsOn: ['Rambler custom instructions', 'Rambler Toolbar & Revert Extras'],
    hookNotes:
      'Injects temporary instruction modifiers inside StartMessageBuilder / Rambler session payload and clears on commit.',
  },
  {
    id: 'adaptive-silence-threshold',
    title: 'Ambient Noise Auto-Calibration',
    summary:
      'Samples ambient noise during the first 300ms of recording so Stop after silence works cleanly both in noisy cars/cafés and during quiet late-night whispers.',
    subsystem: 'voice',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 27,
    buildsOn: ['Rambler stop after silence', 'Rambler Custom Endpoint'],
    hookNotes:
      'Computes a dynamic RMS noise floor inside SilenceDetector and GboardRamblerSilenceRuntime.',
  },
  {
    id: 'dictation-rollback-diff-strip',
    title: 'Instant Dictation Rollback & Diff Strip',
    summary:
      'After a cursor-aware voice edit replaces a paragraph, show a 5-second inline Keep | Undo | Diff strip so you can verify what the model changed before continuing.',
    subsystem: 'voice',
    stage: 'backlog',
    effort: 'medium',
    baseVotes: 30,
    buildsOn: ['Rambler cursor-aware editing', 'Rambler Toolbar & Revert Extras'],
    hookNotes:
      'Snapshots the pre-edit text span prior to replacement and renders compact actions in the suggestion bar.',
  },
  {
    id: 'offline-endpoint-fallback',
    title: 'Offline Fallback Router for Custom Endpoint',
    summary:
      'When Rambler Custom Endpoint fails a fast health check or times out (airplane mode or away from LAN), seamlessly fall back to on-device Parakeet dictation.',
    subsystem: 'voice',
    stage: 'prototyping',
    effort: 'quick-win',
    baseVotes: 35,
    buildsOn: ['Rambler Custom Endpoint', 'Rambler voice typing'],
    hookNotes:
      'Uses existing HealthChecker with a tight timeout inside SessionController before falling through to stock routing.',
  },
  {
    id: 'ocr-post-actions',
    title: 'OCR Quick Post-Actions',
    summary:
      'Instant filter chips on Scan Text results: Numbers only, Single line, Extract URLs/emails, or forward straight into Translate or Simple Calculator.',
    subsystem: 'voice',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 18,
    buildsOn: ['Enable OCR / Scan Text', 'Simple Calculator'],
    hookNotes:
      'Post-processes recognized Latin text inside GboardOcrRuntime prior to InputConnection commit.',
  },

  // 5. Visuals, Ergonomics, Audio & Haptics
  {
    id: 'per-key-class-haptics',
    title: 'Per-Key-Class Haptic Profiles',
    summary:
      'Assign distinct vibration amplitudes/waveforms to letters, Space, Backspace, Enter, and Shift (e.g., crisp light tick for letters, deeper thock for Space and Enter).',
    subsystem: 'visuals',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 43,
    buildsOn: ['Keypress Vibration Intensity Control', 'Backspace Repeat Haptic Feedback'],
    hookNotes:
      'Branches on keycode class inside GboardKeypressHapticsRuntime using Android VibrationEffect primitives where available.',
  },
  {
    id: 'dynamic-pitch-key-sounds',
    title: 'Dynamic Pitch & Velocity Key Sounds',
    summary:
      'Adds subtle ±4–8% random pitch/gain micro-variation per tap (plus a slightly firmer tone during fast WPM bursts) so custom mechanical sound packs feel natural.',
    subsystem: 'visuals',
    stage: 'exploring',
    effort: 'quick-win',
    baseVotes: 25,
    buildsOn: ['Custom Key Sounds'],
    hookNotes:
      'Modulates SoundPool playback rate and volume parameters inside GboardKeySoundsEngine.',
  },
  {
    id: 'frosted-glass-auto-contrast',
    title: 'Auto-Contrast Keycap Legibility for Glass',
    summary:
      'Adapts keycap fill and label opacity to light/dark host apps and underlying luminance so frosted glass keys stay crisp over bright white pages or busy photos.',
    subsystem: 'visuals',
    stage: 'exploring',
    effort: 'deep-hook',
    baseVotes: 32,
    buildsOn: ['Frosted Glass', 'Glass Panel', 'Theme Follows Dark Mode'],
    hookNotes:
      'Adjusts GboardFrostedGlassLayerDrawable alpha curves using host window system-bar appearance hints.',
  },
  {
    id: 'auto-posture-layout-switch',
    title: 'Auto Split / One-Handed Switch by Posture',
    summary:
      'Automatically flips between split keyboard (landscape or unfolded), one-handed (portrait or edge-swipe), and standard layout with independent height memory per posture.',
    subsystem: 'visuals',
    stage: 'backlog',
    effort: 'medium',
    baseVotes: 29,
    buildsOn: ['Enable split keyboard', 'Per-app profiles'],
    hookNotes:
      'Listens to configuration/fold-state changes using GboardFoldFrame helpers and restores per-state layout prefs.',
  },
  {
    id: 'state-rim-glow',
    title: 'Caps-Lock & Incognito Subtle Rim Glow',
    summary:
      'Draws a thin accent perimeter or spacebar underline whenever Caps Lock, Manual Incognito, or a temporary per-app profile override is active—clear without swapping themes.',
    subsystem: 'visuals',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 22,
    buildsOn: ['Rounded Keyboard Panel', 'Per-app profiles'],
    hookNotes:
      'Reuses GboardFrostedGlassShape / rounded panel outline paths for a low-cost border stroke draw.',
  },
  {
    id: 'typing-heatmap-mistap-lab',
    title: 'On-Device Typing Heatmap & Mistap Lab',
    summary:
      'Opt-in local visualizer of tap offsets relative to key centers (never active in password or incognito fields) to spot consistent thumb drift on edge keys.',
    subsystem: 'visuals',
    stage: 'backlog',
    effort: 'deep-hook',
    baseVotes: 31,
    buildsOn: ['SwiftKey Mode', 'Key Press Visual Effects'],
    hookNotes:
      'Records aggregated 2D bucket counters per SoftKeyDef bounding box; strict fail-closed incognito/password guard.',
  },

  // 6. Privacy, Architecture & Quality-of-Life
  {
    id: 'patch-synergy-advisor',
    title: 'Patch Conflict & Synergy Advisor',
    summary:
      'In-settings diagnostics panel highlighting missing companion patches (e.g., SwiftKey Mode + At-Mention strip), overlapping gestures, and recommended pairings.',
    subsystem: 'privacy',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 49,
    buildsOn: ['Developer options', 'SwiftKey Mode', 'At-Mention & Email Strip Suggestions'],
    hookNotes:
      'Static rule matrix evaluated against GboardPatchesFeatureAvailability at settings launch with one-tap jump links.',
    quickWin: true,
  },
  {
    id: 'safe-mode-crash-guard',
    title: 'Safe-Mode Boot Trigger',
    summary:
      'If Gboard crashes twice within 10 seconds, automatically relaunch with experimental visual/shader overlays paused so you are never locked out of typing your PIN.',
    subsystem: 'privacy',
    stage: 'prototyping',
    effort: 'quick-win',
    baseVotes: 46,
    buildsOn: ['Expressive Keyboard', 'Key Press Visual Effects', 'Crash reporter (debug)'],
    hookNotes:
      'Extends GboardRestartCrashRecoveryGuard with a rolling 10s timestamp window and a one-tap banner to re-enable overlays.',
    quickWin: true,
  },
  {
    id: 'scheduled-focus-profiles',
    title: 'Scheduled & Focus-Mode Profiles',
    summary:
      'Tie per-app keyboard profiles to time-of-day or Do Not Disturb (e.g., pure AMOLED + muted key sounds at night; work snippets and second toolbar row during daytime).',
    subsystem: 'privacy',
    stage: 'backlog',
    effort: 'medium',
    baseVotes: 24,
    buildsOn: ['Per-app profiles', 'AMOLED dark keyboard', 'Custom Key Sounds'],
    hookNotes:
      'Evaluates local time window and NotificationManager interruption filter on keyboard startInputView.',
  },
  {
    id: 'shareable-recipe-export',
    title: 'Sanitized Shareable Recipe Export',
    summary:
      'Export non-sensitive preset bundles (theme, key shape, toolbar layout, sound pack ref, public snippets) as compact JSON/QR without leaking learned words or clipboard data.',
    subsystem: 'privacy',
    stage: 'exploring',
    effort: 'quick-win',
    baseVotes: 28,
    buildsOn: ['Backup & Restore', 'Suggested Settings'],
    hookNotes:
      'Adds an allowlist profile filter to GboardPatchesBackupManager and GboardRestoreKeyFilter.',
  },
  {
    id: 'keyword-force-incognito',
    title: 'Force-Incognito by Field Hint & Host',
    summary:
      'Automatically engages incognito mode on banking/medical browser hosts or any input field whose hint/label contains sensitive terms (otp, cvv, seed, recovery).',
    subsystem: 'privacy',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 39,
    buildsOn: ['Per-app profiles', 'Field adaptation'],
    hookNotes:
      'Checks EditorInfo.hintText, autofillHints, and package rules inside GboardManualIncognitoSessionPolicy.',
  },

  // 7. Round three — wmkeyboard port suite (W01–W18)
  {
    id: 'wm-autocorrect-preview',
    title: 'W01 Autocorrect Preview on Spacebar',
    summary:
      'Shows the exact word that pressing Space is about to commit right on the spacebar label. It clears on declined fixes, selections, modifiers or incognito fields.',
    subsystem: 'typing',
    stage: 'planned',
    effort: 'medium',
    baseVotes: 46,
    buildsOn: ['Toolbar Text Action Service Capture', 'Learn typed words'],
    hookNotes:
      'Binds the spacebar SoftKeyView from Lpcu;->e(), reads the highlighted strip candidate in Leyo;/Leyj;->b, restores the original label on SPACE/ENTER/window hide.',
  },
  {
    id: 'wm-remember-numbers',
    title: 'W02 Remember Standalone Numbers',
    summary:
      'Learns standalone 3–20 digit runs you type (phone, tracking ID, zip) and offers them as completions from the first two digits. Skips passwords, incognito, dates, decimals and card-number Luhn matches; keeps an LRU of 100.',
    subsystem: 'suggestions',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 38,
    buildsOn: ['Learn typed words', 'Suggestion Strip Slots'],
    hookNotes:
      'Tracks digit runs in Lpki;->onUpdateSelection with strict boundary checks (start, space, + ( # only) and injects matches through the strip Leyo;->b.',
  },
  {
    id: 'wm-numbers-from-letters',
    title: 'W03 Numbers From Letter Keys',
    summary:
      'Typing purely on digit-hinted top-row keys (qwertyuiop → 1234567890) offers the spelled number in the last strip slot. Needs 2+ letters and is never auto-committed.',
    subsystem: 'suggestions',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 27,
    buildsOn: ['Hide Top Row Number Hints', 'Suggestion Strip Slots'],
    hookNotes:
      'Reads keycodes in Lhva;->m, maps the active top-row hint table, and appends a synthetic candidate in the last slot of Leyo;->b.',
  },
  {
    id: 'wm-typing-rhythm-guard',
    title: 'W04 Typing-Rhythm Autocorrect Guard',
    summary:
      'Tracks mean inter-key gap (ignoring pauses over 2 seconds). Fast bursts keep autocorrect; slow deliberate typing for names, slang or Hinglish keeps the typed word instead of the replacement.',
    subsystem: 'typing',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 36,
    buildsOn: ['Smart Backspace Un-Autocorrect Lock', 'Learn typed words'],
    hookNotes:
      'Times key events in Lhva;->m and filters the committed text in Lpez;->p when the mean gap reaches the configurable threshold; glide input bypasses.',
  },
  {
    id: 'wm-tremor-debounce',
    title: 'W05 Tremor Debounce (Accessibility)',
    summary:
      'Drops accidental repeat taps of the same key within N ms (0–300 ms). Scoped per key, so fast alternating two-thumb typing is not delayed.',
    subsystem: 'typing',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 22,
    buildsOn: ['Keypress Vibration Intensity Control'],
    hookNotes:
      'Consumes duplicate keycodes in Lpki;->ay(ojj) with a per-key timestamp map; Backspace, Delete, DPAD and modifier keys are never dropped.',
  },
  {
    id: 'wm-volume-cursor',
    title: 'W06 Volume Keys as Cursor Arrows',
    summary:
      'While Gboard is visible, Volume Down and Volume Up move the caret left and right, with an optional swap. Off by default; can skip when media is playing.',
    subsystem: 'typing',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 44,
    buildsOn: ['Enable cursor trackpad mode'],
    hookNotes:
      'Intercepts VOLUME_DOWN/UP in Lpki;->onKeyDown and onKeyUp, sends DPAD_LEFT/RIGHT to the InputConnection (Shift meta while sticky selection is armed) and swallows the matching key-up.',
  },
  {
    id: 'wm-back-hides-first',
    title: 'W07 Back Closes Keyboard First (Android 13+)',
    summary:
      'Registers a priority overlay Back callback while the keyboard is showing, so the first Back closes an open panel or the keyboard instead of the app behind it.',
    subsystem: 'typing',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 41,
    buildsOn: ['Swipe Down to Dismiss Keyboard'],
    hookNotes:
      'API 33+ OnBackInvokedDispatcher PRIORITY_OVERLAY callback registered in Lpki;->onStartInputView and removed in onWindowHidden; calls requestHideSelf after overlays close.',
  },
  {
    id: 'wm-sticky-selection',
    title: 'W08 Sticky Selection-Mode Toggle',
    summary:
      'A toolbar toggle arms selection mode: every caret move and arrow key then extends the selection until the toggle is tapped again or text is typed.',
    subsystem: 'typing',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 29,
    buildsOn: ['Samsung Spacebar Gestures', 'Toolbar Editing Buttons'],
    hookNotes:
      'Toolbar access-point contribution on Lmyl; and an armed-state check in Lpki;->ay that routes arrow keys through setSelection with the W09 direction tracker.',
  },
  {
    id: 'wm-selection-direction-fix',
    title: 'W09 Left-Growing Selection Direction Fix',
    summary:
      'Keeps the anchor and focus direction when Chromium or Jetpack Compose swap a left-growing selection into normalised bounds, so extending the left edge no longer collapses.',
    subsystem: 'typing',
    stage: 'exploring',
    effort: 'quick-win',
    baseVotes: 31,
    buildsOn: ['Shift + Spacebar Drag to Select Text', 'Selection Caps Cycling'],
    hookNotes:
      'Tracks anchor/focus across Lpki;->onUpdateSelection and preserves direction when the echoed (min, max) bounds match the internal pair.',
  },
  {
    id: 'wm-selection-macros',
    title: 'W10 Context-Aware Selection Macros',
    summary:
      'Shows a compact action bar tailored to the selected text: phone → Call / SMS / WhatsApp, link → Open / Clean / QR, email → Mail, prose → case, format and Read Back.',
    subsystem: 'clipboard',
    stage: 'backlog',
    effort: 'medium',
    baseVotes: 34,
    buildsOn: ['Toolbar Text Action Buttons', 'Toolbar Text Action Service Capture'],
    hookNotes:
      'Debounced 180 ms selection classifier on Lpki;->onUpdateSelection renders chips in WmOverlayHost and reuses W12, W13 and W14 actions; skipped in sensitive fields.',
  },
  {
    id: 'wm-indic-script-converter',
    title: 'W12 Indic Script Converter (Devanagari ↔ Gujarati ↔ Roman)',
    summary:
      'One-tap offline conversion of selected text between Devanagari, Gujarati, IAST and ITRANS. Pairs with Hindi, Hinglish and Gujarati typing.',
    subsystem: 'typing',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 33,
    buildsOn: ['Rambler custom instructions', 'Toolbar Text Action Buttons'],
    hookNotes:
      'Pure Java offset map (+0x0180) plus a longest-match transliteration trie; applies with beginBatchEdit / commitText, needs no new DEX hook.',
  },
  {
    id: 'wm-read-back-tts',
    title: 'W13 Read Back (Offline TTS Proofread)',
    summary:
      'A toolbar action that reads the selected text, or the whole field, aloud through Android TextToSpeech so you can hear typos before sending. Tap again to stop.',
    subsystem: 'voice',
    stage: 'backlog',
    effort: 'quick-win',
    baseVotes: 30,
    buildsOn: ['Toolbar Text Action Buttons'],
    hookNotes:
      'Lazy TextToSpeech created only on first tap with application context, auto-shutdown after 60 s idle; bypassed in sensitive fields, no new DEX hook.',
  },
  {
    id: 'wm-qr-tool',
    title: 'W14 In-Keyboard QR Generator / Scanner',
    summary:
      'Shows a QR code popup for a selected or copied link, or starts a QR/barcode scan straight into the text field.',
    subsystem: 'clipboard',
    stage: 'backlog',
    effort: 'medium',
    baseVotes: 28,
    buildsOn: ['Enable OCR / Scan Text', 'Clean clipboard links'],
    hookNotes:
      'Bundled pure-Java QR encoder draws into an overlay; scanning reuses the existing OCR camera flow (Ljob; / Ljor;), no native library.',
  },
  {
    id: 'wm-broadcast-macro-keys',
    title: 'W15 Broadcast / Tasker Macro Keys',
    summary:
      'User-authored toolbar keys that send a custom Android broadcast Intent for Tasker, MacroDroid or Home Assistant without typing any text.',
    subsystem: 'clipboard',
    stage: 'exploring',
    effort: 'quick-win',
    baseVotes: 26,
    buildsOn: ['Enter Key Tasker Event', 'Toolbar Editing Buttons'],
    hookNotes:
      'Config list in WmPrefs plus toolbar access points on Lmyl;; rejects system actions and requires a custom action and target package.',
  },
  {
    id: 'wm-encrypted-backups',
    title: 'W17 Passphrase-Encrypted & Scheduled Backups',
    summary:
      'Upgrades Backup & Restore with optional AES-256-GCM passphrase-encrypted .glyphbak files and scheduled unattended exports to a chosen folder.',
    subsystem: 'privacy',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 32,
    buildsOn: ['Backup & Restore', 'Scheduled & Focus-Mode Profiles'],
    hookNotes:
      'PBKDF2-HMAC-SHA256 (210k+ iterations) and AES-GCM with header AAD in pure Java; scheduling uses WorkManager or JobScheduler with SAF tree URI, no new DEX hook.',
  },
  {
    id: 'wm-biometric-lock',
    title: 'W18 Biometric Settings App Lock',
    summary:
      'Optional biometric or device-PIN gate in front of the GLYPHCHEMY settings screen and destructive reset/backup actions, with a short grace window.',
    subsystem: 'privacy',
    stage: 'exploring',
    effort: 'quick-win',
    baseVotes: 37,
    buildsOn: ['Backup & Restore'],
    hookNotes:
      'BiometricPrompt with BIOMETRIC_STRONG | DEVICE_CREDENTIAL inside the owned settings activity onCreate/onResume; fails open when no credential is enrolled, no new DEX hook.',
  },
  // 8. Round four — GboardSamsung v4.22.0 port suite (GS01–GS06)
  {
    id: 'gs-text-shortcuts',
    title: 'GS01 Samsung-Style Case-Sensitive Text Shortcuts',
    summary:
      'Case-sensitive shortcuts (for example omw → On my way) expand on Space, show a one-tap pill above the suggestion strip, and have a quick-access toolbar tile. Backspace right after expansion undoes it.',
    subsystem: 'suggestions',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 40,
    buildsOn: ['Snippets & Scripts', 'At-Mention & Email Strip Suggestions', 'Toolbar Round Chips'],
    hookNotes:
      'Case-sensitive shortcut table checked on the Space commit hook; expansions go through InputConnection.commitText and the suggestion pill reuses the strip candidate slots. No new DEX hook.',
    quickWin: true,
  },
  {
    id: 'gs-play-store-lock',
    title: 'GS02 Play Store Update Lock',
    summary:
      'Optional patch option that sets the patched app versionCode to 2147483647, so the Play Store stops offering updates when you keep the official Gboard package name. Does not help with root mounting.',
    subsystem: 'privacy',
    stage: 'exploring',
    effort: 'quick-win',
    baseVotes: 25,
    buildsOn: ['Change package name', 'Install a Copy'],
    hookNotes:
      'Manifest-level versionCode rewrite plus a patch option (default off), applied only when the official package name is kept.',
    quickWin: true,
  },
  {
    id: 'gs-rambler-beep-silence',
    title: 'GS03 Silence Rambler Voice Start/Stop Beep',
    summary:
      'Mutes the start and stop beep of the Rambler voice microphone at any system volume or ringer mode, with one toggle.',
    subsystem: 'voice',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 37,
    buildsOn: ['Advanced Voice Typing', 'Voice & Rambler Flags (18.8.3)'],
    hookNotes:
      'Suppresses the Rambler voice start/stop audio playback in the voice-typing runtime, independent of the stock sound settings.',
    quickWin: true,
  },
  {
    id: 'gs-whole-block-clipboard',
    title: 'GS04 Whole-Block Clipboard & Floating Backspace',
    summary:
      'Keeps each copied text as one clean clipboard card instead of splitting it into URL, date, phone and address cards, and adds a floating hold-to-repeat Backspace button inside the clipboard panel.',
    subsystem: 'clipboard',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 33,
    buildsOn: ['Clipboard Enhancements', 'Clear Unpinned Clipboard Button', 'Clipboard Drag-to-Reorder'],
    hookNotes:
      'Disables Gboard clipboard entity fragmentation at the clipboard item builder and adds an adaptive floating Backspace view over the clipboard panel with hold-to-repeat.',
  },
  {
    id: 'gs-spacebar-2d-cursor',
    title: 'GS05 Samsung Spacebar 2D Cursor & Swipe Modes',
    summary:
      'Adds three language-swipe modes (fixed One UI 1→2→3→4 cycle, Gboard recent order, free direction with 5-second rollback), hybrid 2D cursor control on long-press, and optional < Language > chevrons.',
    subsystem: 'typing',
    stage: 'exploring',
    effort: 'medium',
    baseVotes: 35,
    buildsOn: ['Samsung Spacebar Gestures', 'Swipe Space to Switch Language'],
    hookNotes:
      'Extends the spacebar gesture runtime with a mode switch and vertical delta handling for 2D cursor movement, plus optional chevron labels around the spacebar language hint.',
  },
  {
    id: 'gs-cursor-veil-translate',
    title: 'GS06 Full-Bottom Cursor Veil & Translate Cursor Routing',
    summary:
      'Dims the keyboard and navigation bar area to the bottom during cursor control with a small One UI-style veil, and sends spacebar slides inside Gboard Translate straight to the translation box without dimming.',
    subsystem: 'visuals',
    stage: 'planned',
    effort: 'medium',
    baseVotes: 30,
    buildsOn: ['Samsung Spacebar Gestures', 'Frosted Glass', 'Remove Translate Limit'],
    hookNotes:
      'Overlay draws a dimmed veil to the bottom inset while the long-press cursor session is active; spacebar delta events route to the Translate input connection when the Translate bar is open.',
  },
];

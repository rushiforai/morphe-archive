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
      'Compact filter row above the clipboard grid (All, Links, OTP / Codes, Images, Pinned, Long) classified locally via regex—no cloud calls.',
    subsystem: 'clipboard',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 47,
    buildsOn: ['Clipboard history', 'Clear Unpinned Clipboard Button'],
    hookNotes:
      'Injects a lightweight tab strip via GboardClipboardHeaderLayout and filters items inside GboardClipboardLoaderHookAdapter.',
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
      'Automatically blurs clipboard grid previews matching API keys, card numbers, or passwords so shoulder-surfers cannot read them when opening clipboard history.',
    subsystem: 'clipboard',
    stage: 'planned',
    effort: 'quick-win',
    baseVotes: 38,
    buildsOn: ['Clipboard history'],
    hookNotes:
      'Builds directly on GboardClipboardSensitiveContentFeature and GboardClipboardCardPreviewFeature with tap-to-reveal.',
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
    buildsOn: ['Expressive Keyboard (Beta)', 'Key Press Visual Effects', 'Crash reporter (debug)'],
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
];

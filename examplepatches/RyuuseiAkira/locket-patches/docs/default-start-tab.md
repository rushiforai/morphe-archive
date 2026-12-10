# Default start tab

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`MainActivity.onCreate` plain-launcher classifier) + `LocketPatchesRuntime` + Hermes HBC v96 (`HomeTabs` `Navigator` props, `Home` mount `useEffect`)

## Mechanism

1. **Plain Cold-Launcher Classification (`LocketPatchesSettings.recordLaunchIntent`):**
   - Classifies `MainActivity.onCreate(Bundle)` as a plain cold launcher start only when `savedInstanceState == null`, `ACTION_MAIN` + `CATEGORY_LAUNCHER`, `data == null`, and no widget/notification/deep-link extras are present.
   - Publishes `coldStart` alongside `initialRoute` (feature active) and `initialPage` (`camera` / `history` / `chat`) through `ReactNativeFirebaseConfigModule.getConstants()`.
   - Widget taps, push notifications, and deep links always follow Locket's stock routing.
2. **Chat Start (`HomeTabs` `Navigator`):**
   - Sets `initialRouteName = "ConversationStack"` on `HomeTabs`'s `MaterialTopTabNavigator.Navigator` props once on startup when configured for `chat`.
3. **History Start (`Home` mount `useEffect`):**
   - Schedules a one-shot `setTimeout(scrollToHistory, 120)` inside `Home`'s mount-only `useEffect([], ...)` when configured for `history`.

## Options

- **`defaultTab`** (`camera` / `history` / `chat`, default: `camera`): Tab opened on a plain launcher cold start (`Restart` to apply).

## Notes

- Enabled by default (`default: true`) with `camera` as the stock-matching initial value; switch to **History feed** or **Chat** anytime in **Akira Patches → APPEARANCE**.

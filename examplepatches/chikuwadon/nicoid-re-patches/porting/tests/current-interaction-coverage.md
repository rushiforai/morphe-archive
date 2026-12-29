# Current interaction regression coverage

These host tests read the actual helper DEX from the current MPP. Android, UI
or transport boundary doubles still delimit the JVM tests; this is not device
coverage. The rows below explain which historical runners have full replacements, which tests intentionally changed, and which remain independent.

| Historical runner | Current actual-code equivalent | Still distinct / retained |
|---|---|---|
| `regression136.py` | Dev117 3,013 cache/index checks (3,000 rows/read counts and thread isolation); unchanged PlaylistUrlParser fixture; all 16 screen-off truth-table cases | Current DEX adds all 5 Dev118 action paths, WeakReference routing and shared-dialog wiring. Old compile runner is retired from automatic dev/main. |
| `regression141.py` | Actual Dev121, CommentRow267 and batch policy: existing 46 assertions, 20,000-item hydration, strong/weak reference and normal/exceptional cleanup, snapshot→Cast/UI and three native control callbacks; real backup/playlist tests also run | Only historical 1.10.1 to 1.10.4 staged hooks, exact original register/catch ranges and method-delta reproducibility; retain independent fixtures |
| `regression155.py` | Real PopupTouch125/Policy, 55 shared native/foreground assertions plus 8 specific edge cases: double-tap only on release, distance at UP even without MOVE, pointer change and cancellation. | The previous Java-only runner's immediate single-tap expectation is obsolete; the actual confirmed-tap delay is intentional. |
| `retained-notification-regression.py` | 17 real Dev140 return checks (including the original 12), actual inline notification dispatch / fallback/exception cleanup, ten call-site checks including token retirement. | A real Android notification, inline Surface and decoder handover are not reproduced on a JVM. |
| `tap-regions-regression.py` | All 55 original assertions executed on actual TapRegions141/TapControls141/PopupTouch125/PopupTouchPolicy125 bytecode including confirmed tap, physical region bounds and opening-only modes | Retired the duplicate historical Java compilation. The Android SharedPreferences/Editor fixtures now expose actual interface descriptors; overlay inertia and embedded Activity are outside this fixture. |
| `tap-region-ui-regression.py` | Current actual DEX: all five stored preset IDs, rounded anchored PopupWindow, selection/dismissal order, padding/margins/minimum hit sizes, standard main dialog | Exact old dp literals belong to the original screen; its layout fixture remains on manual historical validation. Screenshot/TalkBack/rotation on physical devices are not proven. |
| `v2.0.6-dev.11/tests/run_resume_test.py` | Actual AppResume253 + nested callbacks, ResumeModes272 + actual preference-change listener, ResumeGuard273: 305 checks. All eight legacy migration combinations per app mode (including invalid and fullscreen flag), independent background/popup values, single observer, row order, persistence, Japanese/English/Chinese summary, retry, retained player reuse, fullscreen/normal/keep Intent, manual/other-owner isolation, replaced owner rejection, mini owner and disabled-switch behavior. | The current design deliberately keeps the two settings independently editable when app-switch playback is disabled; automatic return is disabled at runtime. Original runner remains for historical source reproduction, not normal CI. Actual Android decoder/Activity/Surface transitions still require a device. |
| `v2.0.6-dev.13/tests/menu_test.py` | Existing default/custom order, visibility, paired action callbacks, disabled behavior, contextual filtering; now executes actual ListActions$Action constructor. Current native id aliases tested: 7→9, 9/order5→0x46e4, other 9→7 | Original aliases 9→9 and 9/order5→0x46e0 are historical. Current MenuOptions119 assigns 0x46e4 to とりあえずマイリストに追加 and 0x46e0 to マイリストから削除. Keep the original runner for historical source compatibility, not as a claim about current ID behavior. |

Current JVM support projection limits the large helper classes to the methods
called by these deterministic fixtures. No method bodies are replaced.
The two old source-only resume/menu runners now have full current behavior
replacements, with intentional changed expectations recorded above. Remove
their duplicate routine CI job, not the historical source/fixtures. Current
NicoLive always requires lifecycle-owned scheduling; version-specific legacy
redraw compatibility belongs to historical reproducibility, not this suite.
The current cumulative comment verifier uses public v2.6.6 as its immutable
arithmetic baseline: the only previously private-parent-dependent class
(ScrollingTimeline267$Entry) is exactly the same accepted dev.1 class.

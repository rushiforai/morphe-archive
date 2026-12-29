# Exoty Belote

Select the full APKPure XAPK for `com.gampark.belote`. The 7.6.0 build (7823)
contains the base APK and `config.arm64_v8a.apk`. Both are required.
The patches have been tested on the package only. Sign-in, rewards and game
sessions still need testing on Android. Back up guest progress before reinstalling.

## Defaults

- **Hide purchase promotions** suppresses automatic starter packs and sales,
  post-game ad, slot and scratch card prompts, and the unseen promotion count.
  The lobby hides regular, special, progressive and mini progressive promotions,
  starter packs and the piggy bank. Opening the shop manually, redeeming codes
  and confirming purchases still use the original paths.
- **Skip first-run tutorial** sets the local SkippedTutorial flag during
  TutorialController construction. The welcome panel and guided game use
  the existing skip path. Account setup and game counters stay unchanged.

- **Claim daily login automatically** checks the current login info after a successful
  load. When CanReceive is true it calls Receive instead of scheduling the default
  reminder. Otherwise the game keeps its reminder path. This selects the standard
  reward before you can choose a video multiplier.
- **Claim completed quests automatically** requests the normal reward after
  CheckQuestComplete emits OnComplete for a quest. It preserves the event and
  resumes the original loop. Quests already completed before launch may still
  need manual collection. Both automatic patches disable the associated claim
  analytics method and use the space after its return for the extra instructions.
- **Speed up reward animations** shortens two DOTween counter animations to 0.25 s.
- **Remove full-screen ads** disables interstitial loading and readiness in MAX
  and PeakBid. **Disable rewarded videos** is a separate, opt-in patch.
- **Disable analytics and tracking** disables Adjust startup, GameAnalytics
  startup and selected event methods, applies Firebase and Facebook privacy flags
  and removes advertising ID permissions. Ad SDKs, login, push and game servers
  can still communicate.
- **Rotate in both landscape directions** and **Keep the game connection in the
  background** reuse the Unity patches. The latter runs a foreground service
  for up to five minutes. The server can still time out a table.

**MicroG support** is optional. Choose MicroG-Morphe 8+ (default) or MicroG-RE 7.6 under **MicroG provider** before patching.
There is no port of Belote.com's trick browser or seat statistics. Exoty uses
different table views. No purchases, video completions or rescue actions are automated.

## Checking a new build

From the repository root with the usual Android build environment, run

```sh
python3 tools/check_exoty.py "/path/to/new build.xapk"
```

The script builds a temporary test APK by combining the base with the ARM64
libraries. It runs each patch, the defaults and all patches together. The
test runner also checks the emitted daily and quest branches. The temporary
APK is for tests only. Use the original XAPK in Morphe.

New versions are experimental. The native code in
[ExotyPatch.kt](../patches/src/main/kotlin/app/smtgpm/patches/exoty/ExotyPatch.kt)
resolves methods by class, name and argument count. Update names or instruction
patterns there if a test fails. For metadata layout changes, check the record
widths in the shared IL2CPP reader and rerun Belote.com tests too.
Before listing a new stable build, verify its signing certificate, version code
and ABI, then check on a device with and without a pending daily reward, a newly
completed quest, an interstitial placement and a background/resume cycle.

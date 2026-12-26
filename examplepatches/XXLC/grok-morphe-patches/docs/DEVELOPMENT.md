# Development

## Architecture and patch targets

The twenty-one public bytecode patches share the app target
in [Compatibility.kt](../patches/src/main/kotlin/io/github/xxlc/patches/grok/Compatibility.kt):
`ai.x.grok` **1.2.66-release.00**, versionCode **11266200**, `minSdk` **29**,
with `.apkm` input.
Sources are in [patches/grok](../patches/src/main/kotlin/io/github/xxlc/patches/grok).

The method names and descriptors below come from `Fingerprints.kt` and the Kotlin
injections. Roles assigned to obfuscated classes describe their use by these
patches; they are inferred from the source, not original xAI class names or an
independent verification of the APK at runtime.

### Bypass license check

`LicensePatch.kt` makes the static method
`Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V`
return immediately. This Pairip class is not an obfuscated Grok class; its
fingerprint also checks for the string `LicenseClient`.

### Download all (post)

`PostDownloadAllPatch.kt` depends on the unnamed `PostActionFlagsPatch.kt`. This
infrastructure adds public boolean fields `b` and `c` to `Lh8/s0;` once, for
Download all and Copy prompt respectively. Each starts false.

| Modified method | Role and injected behavior |
| --- | --- |
| `Lh8/s0;->equals(Ljava/lang/Object;)Z` | Shared action equality: compare both flags once, then continue the original status comparison. Unequal actions may retain equal hash codes, which respects the equality contract. |
| `Lb80/g1;->N(Ld8/nb;)Ljava/util/List;` (static) | Post menu builder: copy the menu list and insert an action with `b = true` after Download, or at the end if Download is absent. |
| `Lb80/pf;->e(Lh8/h1;)Llc/a;` (static) | Menu label mapping: substitute the shared Download all string ID and icon (`v8`, following `Llc/a`'s `(int, int, int, Integer, Icon)` constructor order with `Lni0/b;`; the method has 9 locals / 10 registers) when the download action has `b = true`. |
| `Leb/d3;->p0(Lh8/h1;Lu8/u1;La3/s;)Ljava/lang/Object;` | Post action handler: when `b` is set, iterate the post's media and dispatch downloads for the other items; the current item continues through the original path. |

The post handler obtains the post through `Leb/d3;->f0()Ll8/i;` and its media
through `Ll8/i;->d()Ljava/util/List;`. It skips the current item by object identity
or equal media identifiers, and creates `Lc3/d2;` coroutine callbacks with
discriminator `0x14` for the remaining items. These methods and the callback
constructor are referenced by the injected code, not modified by this patch.

### Download all (library)

`LibraryDownloadAllPatch.kt` adds a separate button and includes
`extensions/extension.mpe` through `extendWith`.

| Modified method | Role and injected behavior |
| --- | --- |
| `Ljc/f1;->invoke()Ljava/lang/Object;` | Click dispatcher: handle discriminator `0x7f` before the original packed switch, set the extension flag and invoke the existing download action. The original Download branch clears the flag. |
| `La7/y;->invoke(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;` | Library button rendering: add Download all after the existing Download button (`Lkc/b;->c`, discriminator `0x1b`), reusing the layout and enabled state. |
| `Lpf/v2;->s(Ljava/lang/Object;)Ljava/lang/Object;` | Selection processing: when the action is Download and the extension flag is set, create a `Ld8/b1;` download request for each media item in each selected post, then advance to the next post. Clear the flag at the reset point. |

`Ld8/o0;->a` identifies the existing library download action. The patch uses
discriminator `0x7f`, which is outside this dispatcher's packed-switch range
`0x0..0x1c`; the injected branch handles it before the switch, while the
original Download button uses discriminator `0x1b`. Neither `Ld8/o0;` nor the
`Ld8/b1;` request constructor is modified.

### Telemetry, upgrade prompts and delete confirmation

The following targets were originally inspected in the decoded 1.2.57 smali and
re-mapped through 1.2.59, 1.2.62 and 1.2.65 to 1.2.66. Public patch names and descriptions are
English and match the README exactly. All three expose the shared patch-time
`enabled` option, defaulting to true even when the patch is not selected by
default. Skip delete confirmation (`DeleteGuard`), Auto retry busy generations
(`AutoRetry`), Move usage quota chip (`QuotaChip`), Move post like and share to overflow menu (`OverflowActionsHelper`), Video
playback speed (`VideoSpeedHelper`) and Persistent media zoom
(`MediaZoomHelper`) use the extension without a resource dependency.

| Patch / selected by default | Class and method | Role and reason for choosing it |
| --- | --- | --- |
| Disable telemetry / enabled | `TelemetryPatch.kt`: `Lo/c1;->x(Ljava/lang/Double;Ljava/lang/String;Ljava/util/Map;)V` | Internal fire-and-forget analytics entry; anchored by `GrokAnalyticsImpl` and `trackEvent: `. Return immediately before queuing analytics work. Its void callers do not await a result. |
| Disable telemetry / enabled | `Ljf0/x;->g()Z` | Mixpanel opt-out getter; anchored by its call to `Ljf0/c0;->e(Ljava/lang/String;)V`, which must also match `opt_out_` and `MixpanelAPI.PIdentity`. Return true before taking a monitor. Both `m` and `n` skip event submission when it returns true. |
| Disable telemetry / enabled | `Lte0/c;->b(Lue0/a;)V` | Hightouch/Segment payload dispatcher; anchored by `opt-out`, `Created payload %s.` and `Running payload %s.`. Return before payload creation and dispatch. Its Runnable callers do not receive a result or require a completion signal from this method. |
| Disable telemetry / enabled | `Lai/x/grok/GrokApplication;->c(Z)V` | Crashlytics collection setter; anchored by `firebase_crashlytics_collection_enabled`. Force `p0` false at entry and keep the original setter, preference update and balanced monitors. |
| Hide upgrade prompts / disabled | `HideUpsellPatch.kt`: `La3/p4;->c(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;` (private; called from `invoke`) | After the unique `Ld8/c5;->s:Ld8/b5;` read, set only `v7` to null. It becomes the animated target state (the first argument of the `AnimatedContent` call; with 31 locals / 35 total registers); the `Lob/h;` content lambda returns Unit for null. The source state and server limits are untouched. Note: a second `AnimatedContent` immediately afterward reads `Ld8/c5;->I:Ld8/pb;`; it is a usage-limit card (`Ld8/pb;`) that mixes reset-time notices with upgrade actions, so it is left untouched to keep quota information visible. |
| Hide upgrade prompts / disabled | `Llf/a;->s(Lse/d;Llf/j0;ZLlf/w;Llf/s;Ljo/p0;I)V` | After `Llf/j0;->c:Z` is read into `v14`, force that local boolean false. The existing `if-ne v14, v13` (with `v13 = 1`) selects `v2 = 0`. The `SubscriptionCard` builder only shows the upsell when this flag is true and the management name is null. A non-null management name and the separate Usage item remain available. The title helper `Llf/a;->C(Ljo/p0;)Ljava/lang/String;` must match `grok_settings_upsell_title`. |
| Skip delete confirmation / disabled | `SkipDeleteConfirmPatch.kt`: `Lvb/c;->h(Lh8/m1;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Ljo/p0;I)V`, `Lkc/b;->d(ILkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Ljo/p0;I)V` | Single-item delete is anchored by `grok_image_delete_post_confirm_action` and library bulk delete by `grok_imagine_bulk_delete_dialog_title`/`_description`, both with the `Lvb/g;->b(...)V` dialog call. Inside the branch permitted by the composer execution check (`executeFlagReg = 2` in both methods in 1.2.66), create `Lae/k0(p1, p2, 0x7)` (its `invoke` calls confirm `p1`, then dismiss `p2`), schedule it with `Ljo/i;->O` (Compose `SideEffect`, run after the composition commits) and jump to the original restart-group end. Conversation deletion and the separate chat conversation deletion dialog are intentionally untouched. Scratch registers `v0` and `v1` are dead at the insertion; register totals are 14 and 16. |

Register counts are guarded at patch time: 14, 3, 12 and 5 for the four telemetry
targets; 35 and 25 for the two UI edits; 14 and 16 for deletion. The opt-out
preference reader and upsell title helper are also resolved and checked (5 and 7
registers), without modifying them. No `.locals` changes are needed. All newly
emitted non-range register operands are at most `v15`.

The Imagine banner edit preserves its existing labels and changes `v7` only
between the `Ld8/c5;->s:Ld8/b5;` field read and the `AnimatedContent` call (leaving
`v1` intact). Immediately after that `AnimatedContent`, 1.2.66 has a second
`AnimatedContent` reading `Ld8/c5;->I:Ld8/pb;` (through `Lob/h;` -> `Lvb/c;->f`);
`Ld8/pb;` is a usage-limit card with reset-time notices and upgrade actions, so
it remains unchanged. The Settings edit preserves the existing `cond_f` and
`goto_a` paths: it changes only `v14` before the comparison, leaving the
management name in `v10`, original parameters and usage data intact.
Tracing `Llf/a;->s` through `Laf/z;`, `Llf/g0;` and further helpers in `Llf/a;`
leads to the title helper (`Llf/a;->C`) and a button/description helper
using `grok_settings_upsell_*` resources. Do not confuse
`CursorAccountUnificationCard` (also in `Llf/a;`) with this upsell.

Deletion retains the original skip-recomposition path. The inserted `SideEffect`
block uses dead scratch registers `v0` and `v1` together with `p1`, `p2` and
`p3` (`v10..v12` for single-item deletion; `v12..v14` for bulk deletion), while
the original `p0..p4` remain live for the restart callback. The patch checks the
unique group start (`j0`), execution gate (`X`) and end (`w`), and requires the
original `goto` after the dialog call to target that end.
`addInstructionsWithLabels` and an `ExternalLabel` preserve that target,
including the original restart callback registration.

These are source-reviewed changes, not device-tested behavior. Telemetry coverage
is limited to the identified paths: SDK startup, old queues and other telemetry
are not proven blocked, and Crashlytics can initialize before the app calls its
setter. No authentication, Castle, Pairip, payment, push, chat or media API path
is changed by these three patches. The risky Compose changes are opt-in;
`Lu60/i0;` (a 1.2.56 class name, not re-mapped here) is deliberately not
modified.

Imagine image/video deletion is permanent on the server, with no Undo. Resource
inspection found permanent-deletion descriptions; the Undo labels found concern
bots or drawing strokes, not recovery of deleted Imagine media. The patch does
not implement recovery. It runs the callbacks in a Compose `SideEffect` after
composition commits; repeated recomposition before dismissal could still invoke
them again, so `DeleteGuard` ignores repeat runs within 500 ms. Device testing must
cover first composition, skipped and repeated recompositions, dismissal,
subscription management, usage rendering and the null banner state.

### Shared resources and extension

Both download patches depend on `DownloadResourcesPatch.kt`, an unnamed internal
resource patch that does not appear as a separate choice in Morphe Manager. It
adds `grok_imagine_post_download_all` to `res/values/strings.xml` as `Download all`
and to `res/values-vi/strings.xml` as `Tải tất cả`. `PublicXmlManager` allocates the
public string ID used by the bytecode injections.

`StringResources.kt` defines the shared `XxlcString(name, en, vi)` catalog. It also
reserves labels for copy prompt, copy seed, select all, queued
downloads and copied notifications; copy seed and select all are unused and do not
enable those features.
The resource patch writes both locales and exposes `stringId(name)` after its
execution. Keep Download all first in the catalog to preserve its allocation
order; existing public IDs are reused. The numbered `%1$d` placeholder is valid
Android formatting and remains unchanged in XML. Only the dollar sign in the
Kotlin source is escaped; `formatted="false"` is unnecessary.

[DownloadAllState.java](../extensions/extension/src/main/java/io/github/xxlc/extension/grok/DownloadAllState.java)
contains the static boolean `all` used by the library patch. It is an in-memory
flag, not a persisted preference. The post patch uses the action's `b` field
instead of this extension flag.

`Notify.queued(context, count)` is an extension utility for a short English or
Vietnamese toast on the main looper. The library handler supplies its public
`Lm9/i;->l:Landroid/content/Context;` field through `v8`, which the original code
immediately overwrites after loading the processor into `v5`. Neither register
counts nor coroutine state change. If that Context is null, the utility tries
`ActivityThread.currentApplication()`, then `AppGlobals.getInitialApplication()`
through reflection, with a separate try/catch for each attempt. It silently
ignores notification failures; the toast may not appear on some Android versions.
Until resource IDs are passed into
the extension, it formats its own text using the default locale. Library Download
all calls it before clearing its flag, using the size of the prepared request
list, guarded by the original Download action and a positive size. This is a
queue-preparation count, not a completion or successful-download count. The post
loop has no added notification: an exact count would require changing its loop
or introducing additional state.

### Video quality, file organization, Imagine visibility and post actions

The following additions were written for 1.2.57, re-mapped through 1.2.59, 1.2.62
and 1.2.65, and re-mapped to 1.2.66 with offline `dexlib2`/`smali` binary
round-trip verification and phone testing on `v1.5.0-dev.4` (see the README). For 1.2.62, prerelease `v1.3.0-dev.1` built in GitHub
Actions, Morphe Desktop CLI v2.6.3 (`--validate`) applied all 13/13 patches
(including all 4 disabled-by-default patches) to the 1.2.62 `.apkm` input and
rebuilt and signed the APK with no patch failures, and the maintainer confirmed
patching on a phone and reported it working without per-patch coverage records.
`v1.3.0-dev.2` added `minSdk = 29`, applied cleanly with the same CLI, and was
also tested on a phone and reported working without per-patch coverage records
(see the README verification section). The table shows
whether each public patch is selected by default; every `enabledOption` defaults
to true. Resource and flag dependencies may still run when a selected public
patch has its option disabled.

| Patch / selected by default | Class and method | Role, reason and risk |
| --- | --- | --- |
| Download best video quality / enabled | `BestVideoQualityPatch.kt`: `Lm9/u0;->j(Lh8/c0;Lh8/l2;Lqq0/c;)Ljava/lang/Object;` | Immediately before `Lh8/h3;->b()`, call `Landroidx/glance/appwidget/protobuf/j1;->n(Ll8/t;Lh8/s3;String;String)String` with `Lh8/s3;->e` (BestPossible), the original caption and music fields. A non-null URL goes to the existing `Li9/d;` constructor; null uses the original call. Only server-provided video variants are selected. There is one image URL, so no higher-quality image variant or image-processing change is implemented. |
| Download file names / enabled | `DownloadNamesPatch.kt`: `Lqc/h;->c()String`, `Lqc/i;-><clinit>()V` | Replace the video prefix and formatter constants; append a shared atomic sequence to the formatted timestamp. Names are `Grok_yyyyMMdd_HHmmss_SSS_sequence.mp4`. The sequence prevents simultaneous saves colliding within a process; it resets on app restart. |
| Download file names / enabled | `Log0/x;->d(Context,InputStream,String,String,String)Object`, `Lro0/c;->d(String,Uri,String,Context)String`, `->e(File,String,String)String` | Rename the file name in `Log0/x;->d` and the result of `URLUtil.guessFileName` (`p0` in `d`, `p1` in `e`) before the existing MediaStore/filesystem deduplication. `DownloadNameHelper` preserves the extension and ignores non-image/non-video MIME types. Both modern and legacy media paths are covered; the video saver before Android 10 still lacks a cross-restart no-overwrite guarantee. |
| Download folders / enabled | `Log0/x;->d(Context,InputStream,String,String,String)Object` | Common MediaStore saver used by the video service, the library handler (`Lm9/i`), base64 downloads and GrokBot image saves. Before the first branch, `p4 = DownloadFolderHelper.resolveFolder(mime p2, fileName p3)`: `Download/Grok/Pictures` for `image/*` or image extensions, `Download/Grok/Videos` for `video/*` or video extensions, otherwise `Download/Grok`. The collection selector uses the first path component, so all three select MediaStore Downloads; before Android 10 the existing `getExternalStoragePublicDirectory` + `mkdirs` path creates the folders. Library downloads reached this saver with the root `Download` folder, which is why they were not in `Download/Grok` before. |
| Download folders / enabled | `Lzh0/k;->a(Uri,String,String,Z)DownloadManager$Request` | `DownloadManager` saves: set the title first, then use `resolveDownloadManagerSubPath` as the sub-path under the public Download directory. |
| Download folders / enabled | `Lro0/a;->invokeSuspend(Object)Object`, `Lro0/c;->g(Context,String,String)V`, `->f(String,String,Context,String)V` | Media viewer saves. The video and image branches used `MediaStore.Video`/`Images` with Movies/Pictures; they now use `MediaStore.Downloads` with `Download/Grok/Videos` and `Download/Grok/Pictures`, because Video/Images collections reject a `Download/...` relative path with `IllegalArgumentException`. `Lro0/c;->g` (Files collection) and `->f` (pre-Android 10) resolve the folder with the helper; `mkdir` becomes `mkdirs` so nested folders can be created. |
| Copy prompt / enabled | `CopyPromptPatch.kt`, `PostMenuActions.kt`: `Lb80/g1;->N(Ld8/nb;)List`, `Lb80/pf;->e(Lh8/h1;)Llc/a;`, `Leb/d3;->p0(Lh8/h1;Lu8/u1;La3/s;)Object` | Append action flag c only when `Lb80/g1;->T(Ld8/nb;)Ll8/o;` is non-null (the current media is a finished image/video, not a held/failed or loading `Ll8/n;`) and `nb.o` is nonempty; use the app's own copy icon `Lmh/n;->k` (`ic_copy`; `N` is `ic_heart_filled`) in `v8`, with `v7` set to null (`Llc/a`'s `(Integer, Icon)` order), rather than the Download icon; resolve `grok_xxlc_copy_prompt` through the resource dependency. The handler checks that `l0()` is non-null before reading its latest `.o` and Context `p`, rechecks that `Lb80/g1;->T` is non-null and `Ll8/o;->j()` is false (media that became moderated or unfinished after the menu was built is a no-op, not a Download), calls `ClipboardHelper`, then returns Unit; a null state falls through with the original `v0` intact. The helper rejects null/blank text, posts clipboard/Toast work to the main looper and resolves the copied string by name. No seed field is available in the 1.2.66 model. |
| Ignore Team/Org Imagine lock / disabled | `ImagineOrgLockPatch.kt`: `Loa0/c;->l()Z` | Return `false` (`0`) at entry so synchronous callers treat Imagine as allowed when Team/Org settings (`Lv6/d;->f` / `Lv6/b;->d`) disable it. App UI only; server-side enforcement is unchanged. Risk: reactive `Flow<Boolean>` observers compute `(isTeam && !enableImagine) || disableImagine` without going through `Loa0/c;->l()Z`, so reactive observers may still hide Imagine entry points on a Team/Org account when state updates. |
| Show Imagine tab / enabled | `ImagineTabPatch.kt`: `Lu7/e;->a(Lqq0/c;)Ljava/lang/Object;` | Return `Boolean.FALSE` at entry so the home-layout v2 flag does not hide the Imagine tab for new accounts or accounts that have not used Imagine recently. Does not override Team/Org admin locks. |
| Retry moderated generations / enabled | `RetryModeratedEditPatch.kt`: `Lb80/ed;->k(Lai/x/grok/image/api/error/ImagineGenerationException;Ld8/ea;)Z` (static, 3 locals / 5 registers) | The failed-placeholder overlay already renders a localized Retry button (`grok_imagine_generation_retry`) when `canRetry` is true, wired to `Leb/d3;->X0` and the existing retrier that re-sends the stored request. `Lb80/ed;->k` is that `canRetry` policy and returns false whenever `Ld8/ea;->f:Ld8/db;` (`moderatedPrompt`) is non-null, which is why moderated edits show only Copy prompt and Dismiss. After `iget-object p1, p1, Ld8/ea;->f:Ld8/db;` the patch inserts `const/4 p1, 0x0`, so moderated items continue to the original checks; `needsUpgradeToRetry` and the non-retryable exception types still return false. No new UI, string or lambda is added. Not tested on a device. |
| Auto retry busy generations / enabled | `AutoRetryBusyPatch.kt`: `Lpa/h;->i(Lu8/j1;Lu8/q1;Lai/x/grok/image/api/error/ImagineGenerationException;Loq0/a;)Ljava/lang/Object;` (suspend, 10 locals / 15 registers) and the `Leb/d3;-><init>` constructor | `Lpa/h;->i` converts a loading placeholder into a held failed placeholder (`Ll8/l`) that keeps the original request, and returns `Boolean.TRUE` after the map update succeeds. Just before `new-instance v1, Lpa/a;` (with `p1` = exception, `p2` = `Lu8/q1;` placeholder id still live) the patch calls `AutoRetry.onHeld(postId, exception)`. The extension acts only when the class name ends with `.ConcurrencyLimitException`. Retrying calls `Leb/d3;->X0(Lu8/q1;)V` by reflection on the main thread across every live weak-referenced `Leb/d3` instance captured after `Ljava/lang/Object;-><init>()V`. It logs under the tag `GrokAutoRetry`. Checked on a phone with 1.2.66. |
| Move usage quota chip / enabled | `QuotaChipPatch.kt`: `Lic/k;->d` (media viewer composer), `Lqb/s;->invoke(Object,Object,Object)` (Imagine feed composer), `Loj/x;->o(Object x5)` (library header actions) | The chip is `Ltb/a;->f(Ld8/k6;Lra/h;Function1;Lzo/p;Ljo/p0;I)V`; `Ld8/k6` is the usage state (6-argument constructor `v0..v6` in 1.2.66) built by `Lb80/f1;->m(Ld8/c5;)` (feed) and `Lb80/g1;->a0(Ld8/nb;)` (media viewer), `Lra/h` is the surface enum (`b` = "feed", `c` = "lightbox"). `QuotaChip.captureState(v0)` is inserted right after `Ld8/k6;-><init>` in both state builders, `Lic/k;->d` captures `(p5, p6)` at index 0 and replaces its `Ltb/a;->f` call with `nop`, `Lqb/s;->invoke` captures `(e, f)` at index 1, and `Loj/x;->o` renders the chip inside its own replace group (`Ljo/p0;->i0(0x2d5f2530)` / `s(false)`). |
| Keep screen on / disabled | `KeepScreenOnPatch.kt`: `Lai/x/grok/main/GrokActivity;->onResume()V`, `->onPause()V` | Add/clear window flag 0x80 after invoke-super and before the existing try block. Covers the entire resumed Activity, not just generation; consumes battery. Existing catch handlers and try labels stay attached to the original instructions. |
| Download all notification / enabled with library patch | `LibraryDownloadAllPatch.kt`: `Lpf/v2;->s(Object)Object` | Insert a separate notification block at the reset boundary before clearing the all flag. `v3` is the complete request `ArrayList`; `v5` holds its size and `v8` receives the handler's Context (`Lm9/i;->l`), and `v5`/`v8` are the scratch registers that the original reads of `Lm9/i;->m`/`->n` overwrite immediately after the block. Gate by `v0` being the original Download action. No suspension or extra counter is added. |

Register counts (locals / total): video `Lm9/u0;->j` 28 / 32; menu `Lb80/g1;->N`
26 / 27; label `Lb80/pf;->e` 9 / 10; handler `Leb/d3;->p0` 18 / 22; action equals `Lh8/s0;->equals` 3 / 5;
library click `Ljc/f1;->invoke` 3 / 4, buttons `La7/y;->invoke` 36 / 40 (was 37 / 41 in 1.2.65),
selection `Lpf/v2;->s` 47 / 49; Imagine org lock `Loa0/c;->l` 4 / 5; Imagine tab
`Lu7/e;->a` 13 / 15; the Activity methods each have
3 / 4. The video insertion uses dead v13..v15, with v12 holding the video post;
the enclosing handlers use the preserved v0, v3 and v5..v9 instead. New menu
blocks preserve v0, p0, v10 and v24 and use v1..v6 as scratch. Copy sets its own
enabled flag. Handler insertions use only dead v5/v6 before the original media
lookup. Label insertions either return with fully initialized v3..v8 or fall
through with p0 intact.

The shared flag patch is a dependency of both post actions, so either can
be selected alone. It changes equality once and supplies both actual DEX
fields with ImmutableField. Each public patch creates only its own flagged
actions. Fingerprint match indices refer to original bytecode. Download all
therefore takes the Save resource ID from its fingerprint and finds that literal
again in the current mutable instructions before inserting its label block.
The extra actions find methods by signature and insert at entry or at a freshly
located mutable instruction. Each menu block makes its
own list copy and preserves inputs needed by the other blocks; Copy returns
early before the Download all handler. Both application orders of the two post
patches were modeled at source level; this does not replace executing Morphe
Patcher against the APK.

The three retained post Download all smali blocks and all five original library
blocks keep the 1.2.56 logic, re-mapped through 1.2.57, 1.2.59 and 1.2.62 to the 1.2.65
names, parameter orders, discriminators and registers (`Lpf/r;->s` also keeps
`v10` untouched because `Lt7/r;->M` remains live after the selection loop). The
old equals block is replaced by the shared two-flag check; the library
notification is a separate additional block. Internal label names are unique
across the patch sources.

Select all is deferred: `Lt7/r;->M` keeps the library state `Ly7/x0;`, whose
`d` list (`tags`) contains `MediaTag` entries (class not re-mapped for 1.2.65), not container IDs
(previously observed as `Lub/j.b` / `y0.d` / `La8/b` in earlier versions).
`Lpf/r;` handles library selection into `Ly7/x0;->e:Ld8/l1;`
(`Ld8/l1;->b:Ljava/util/Set;`); the 50-item (`0x32`) limit seen in earlier versions
was not re-checked for 1.2.65, and the
loaded container list, selection callback and a safe action-bar insertion have
not all been verified. The Download callback is not an interchangeable selection
callback. No new selection action, seed option, provider or permission is added.

### Imagine viewer controls, prompt bar layout and single-media keyframe modes

Five public patches added for 1.2.66 target Imagine media viewer controls,
Imagine prompt bar chrome and video-creation attachment modes. None increases
any method's `.registers` count or modifies existing resource tables.

| Patch / selected by default | Class and method | Role, register count and injected behavior |
| --- | --- | --- |
| Move post like and share to overflow menu / enabled | `MovePostActionsPatch.kt`, `OverflowActionsHelper.java`: `Lb80/g1;->N(Ld8/nb;)Ljava/util/List;` (27 regs), `Lb80/g1;->Q(Ld8/nb;)Lh8/b3;` (19 regs) | Both the primary action bar pill (`N`) and the 3-dots sheet (`Q`) consume `Lh8/h1;` actions already labeled by `Lb80/pf;->e` and handled by `Leb/d3;->p0`. Right before `filled-new-array/range {v19 .. v25}, [Lh8/m2;` in `N`, when `Lb80/g1;->T(p0)` is non-null, extract and clear `v19` (Heart `Lh8/u0;`) and `v24` (Share `Lh8/d1;`) individually only when `.b == true` (keeping disabled slots in place), record them only while an active overflow collection is open, and keep `v10`, `p0` (`v26`) and the trailing `return-object` intact for `PostDownloadAllPatch` and `CopyPromptPatch`. Before both non-empty `new-instance ..., Lh8/b3;` builders in `Q` (non-owner `f0 == false` and owner `f0 == true`), run `beginCollect -> Lb80/g1;->N(p0) -> finishCollect` (which calls `ThreadLocal.remove()` immediately) and prepend `new Lh8/c3(movedList, null, 0x6)` at index `0`. |
| Video playback speed / enabled | `VideoSpeedPatch.kt`, `VideoSpeedHelper.java`: `Ljc/e;->z` (33 regs), `Lij0/o;->invoke` (7 regs), `Ljc/q1;->invoke` (22 regs), `Lbk/u;->invoke` (5 regs), `Lbk/a0;->dispose` (5 regs) | Enable compact frosted-glass pill mode in `Ljc/e;->z` whenever `p3` (`Lzo/p;`) is non-null and not `Lzo/m;->a` (preserving `p3` in the `Lh1/t8` recomposition scope, using `p3` for box dimensions, `10.dp` horizontal padding and `Lch0/b0;->j` `12.sp` typography). Handle unused discriminator `0x7f` at entry of `Lij0/o;->invoke` to cycle `1x -> 1.25x -> 1.5x -> 2x -> 0.5x -> 0.75x -> 1x` on `Lak/j;->b()` via Media3 `Lpu/g1;->b(new Lpu/a1(speed))` and update `Ljo/l1`. Replace the 11 seekbar instructions inside replace group `-0x7196740d` of `Ljc/q1;->invoke` with a horizontal `Row` hosting the compact speed pill (`42.dp` min width, `26.dp` height) to the left of the weighted `Ljc/e;->B` progress bar. Track active `Lak/j;` controllers weakly across `Ljc/q1;->invoke`, `Lbk/u;->invoke` (`a == 1`), and the first `return-void` of `Lbk/a0;->dispose` (`a == 1`) so outgoing seekbar disposals during video-to-video swipes do not clobber the incoming video's speed, while closing the last active video seekbar resets the Activity-wide `ExoPlayer` singleton to `Lpu/a1;->d` (`1.0f`). |
| Persistent media zoom / enabled | `MediaZoomPatch.kt`, `MediaZoomHelper.java`: `Ljc/r0;->invokeSuspend` (26 regs), `Lh1/ov;->invoke` (11 regs), `Ljc/e;->x` (63 regs), `Ljc/t0;->d` (4 regs), `Lip0/i;->invoke` (18 regs) | Intercept discriminator `0` at entry of `Ljc/r0;->invokeSuspend` (leaving discriminator `1` region-edit drawing untouched) with a `try/catchall` covering all four coroutine states so disposal/cancellation always resets `Ljc/q0;->e` and `Ljc/t0;->c`. Delegate pinch-to-zoom (`1x..5x`), centroid+pan math clamped to viewport `Lvp/m0;->y` bounds, 1-finger pan while zoomed, and double-tap detection while zoomed to `MediaZoomHelper` (keyed weakly by `Ljc/q0;`), reusing `Ljc/q0;->e` (`true` while zoomed) so Grok's own `Lg3/p2;`/`Lco/c2;` `collectLatest` spring animation resets smoothly on double-tap, pinch-back to `<= 1.02x`, or Back. Handle unused discriminator `0x7f` at entry of `Lh1/ov;->invoke` as the zoom-reset `Function0`. In `Ljc/e;->x`, gate `pinchEnabled` (`v20`) on active page `p8` and register `BackHandler` (`Lda0/b;->a`) inside replace group `0x6d7a6f6d` enabled when `v20 && q0.e.value`. Lock `HorizontalPager` in `Ljc/t0;->d` and `VerticalPager`/pull-to-generate-more in `Lip0/i;->invoke` (case 7) whenever `Ljc/t0;->c` is true. |
| Compact Imagine prompt controls / enabled | `CompactImaginePromptControlsPatch.kt`, `AllowImagePostVideoModePatch.kt`: `Lqb/m;->d` (28 regs), `Lic/k;->e` (90 regs), `Lic/k;->d` (47 regs), `Lqb/q1;->a` (34 regs), `Ll9/c;->g` (43 regs), `La3/s;->x` (46 regs), `Lqb/m;->x` (69 regs), plus shared `Lb80/g1;->s` (21 regs), `Lb80/g1;->B` (3 regs), `Lb80/g1;->i` (17 regs) | Exposes `compactAgentIcon` and `alwaysShowMediaTypeToggle` boolean options alongside `enabled`, and depends on the unnamed `AllowImagePostVideoModePatch.kt` (shared with `ForceMultiMediaImageModesPatch.kt`, relaxing `Lb80/g1;->s` and `Lb80/g1;->B` from `Lb80/g1;->H` to `!Lb80/g1;->i0` on finished non-moderated `Ll8/f` images including `AssetView`, without touching `Lb80/g1;->H` itself, and skipping duplicate `Lb80/ch;->d` quota deduction in `Lb80/g1;->i` when `PreSeed` is already in `nb.y`). Part A edits 5 instructions in place in `Lqb/m;->d` (`0.dp` padding, `Ldn/t2;->q` `36.dp` square size, `0xf60` default mask, `contentDescription = "Agent"` in `v8`, `text = null` in `v2`). Part B leaves `Ljc/n;->invoke` untouched so passive `[<-]` Media Viewer (`Ljc/t0;->a == false`) keeps its stock `Lic/a;->a` (`Collapsed`) pill and full media height; in `[X]` Expanded mode (`Lic/k;->e`), synthesizes a lightweight `Ld8/gb` carrier for `Ld8/lb` and fallback `Ld8/ib` (keeping `null` as the active-Agent sentinel), renders `Lqb/q1;->a` unconditionally in `Lic/k;->d` with clean `$changed` dirty bits (order-independent with `QuotaChipPatch`), honors `isAgentSelected` in `Lqb/q1;->a` with a clamped non-negative float and transparent `0x0L` marker in `Ll9/c;->g` when `selectedIndex < 0`, extends the `Ld8/s8` handler in `La3/s;->x` to exit Agent (`Leb/d3;->X1()V`) and switch video containers to their associated image item (matching `Lb80/g1;->A0` post/asset reference IDs or `Ll8/t;->s` input image IDs against sibling `Ll8/f` items, falling back deterministically to the first `Ll8/f`, and leaving standalone video-only containers on `Video`), and keeps the Imagine feed bottom tabs row visible when unfocused in `Lqb/m;->x`. |
| Unlock all image modes for single media / enabled | `ForceMultiMediaImageModesPatch.kt`, `AllowImagePostVideoModePatch.kt`: `Lk8/a0;-><init>` (10 regs), `Lqb/m;->w0` (18 regs), `Lb80/y0;->o` (10 regs), `Lh1/p2;->invoke` (45 regs), `Lb80/y0;->m` (5 regs), `Lp9/c;->d` (22 regs), `Leb/h4;->c` (10 regs), `Leb/d1;->emit` (77 regs), `Lnf/i;->O` (27 regs), `Leb/d3;->w1` (75 regs) | Clear `p9` (`Lk8/a0;->i`, `feedUseFirstFrame`) at entry of `Lk8/a0;-><init>` so Imagine feed never overlays the legacy 2-option (`First frame` / `Reference`) `Lqb/m;->U` menu on top of the 5-option `Lqb/m;->W` menu or overrides keyframe modes with a stale `Boolean.FALSE`. Force `p3 = true` at entry of `Lqb/m;->w0` so `Reference` (`Lb8/l0;->a`) is always enabled alongside `First frame`, `Intermediate frame`, `Last frame` and `Loop`. In `Lb80/y0;->o` (`forcesR2v`), return `true` when no keyframe marks exist (`v3.isEmpty()`) and `Lj9/a;->o(p1) > 0`, and check `Lb80/y0;->o(nb.z, fb.b)` in `Lh1/p2;->invoke` so aspect-ratio chips unlock for single-image `Reference` on both Imagine feed and Media Viewer. Allow seeded `PreSeed` images (`Lb8/c`/`Lb8/d`) in `Lb80/y0;->m` to auto-initialize to `First frame` whenever `Lp9/c;->d` sees a new image ID (`!oldIds.containsAll(newIds)`, covering `0 -> 1` attach/seed and multi-image swipes while preserving `Reference` across `2+ -> 1` deletions and restoring saved marks on existing R2V video posts via `Lp9/c;->j`). Seed the viewed `Ll8/f` image via `Lb80/ch;->d` into `Lv8/d;->j` in `Leb/h4;->c` and `Leb/d1;->emit` when Media Viewer is in `Video` mode (`nb.r == Lh8/m1;->b`) and clear it in `Image` mode. Route single-image `Last frame`, `Loop`, `Intermediate frame`, and `AssetView` (`Leb/d3;->V1 == null`) submissions through `Lo9/q` (`Lnf/i;->O`) and `Leb/c3` (`Leb/d3;->w1`) instead of First-frame-only `Lu8/h2` / `Lh8/y`. |

### Patch-time choices

Morphe Manager selects which patches to apply. The two Download all patches and
the additions above expose an `enabled` boolean option through `PatchOptions.kt`, using the
[`PatchBuilder.booleanOption` API in Morphe Patcher 2.1.0](https://github.com/MorpheApp/morphe-patcher/blob/v2.1.0/src/main/kotlin/app/morphe/patcher/patch/Option.kt).
Patch selection is the effective on/off switch: selecting a patch applies its
edits because every `enabled` option defaults to true. Setting the option to
false skips that patch's bytecode edits while retaining its selection. Shared
resource and action-flag dependencies and the library extension may still run or
be included when the patch is selected. Bypass license check uses Manager's
patch selection and its existing `default = true` declaration.

These are patch-time choices, remembered by Manager, not runtime settings stored
by this extension. There is no in-app settings screen. Patches with destructive,
battery-draining, or org-policy risk declare `default = false`
so they are not selected automatically, while non-destructive UI and download
enhancements default to `true` (exercised through `dev` prereleases before
merging to `main`); if they use the helper, keep `enabledOption(default = true)`
so selecting them applies their edits. Manager persistence has not been tested
as part of this source-only infrastructure change.

## Supporting a new Grok version

Fingerprints pin the obfuscated classes, method signatures and instruction
patterns of **1.2.66-release.00**. They are not version-independent lookups.
Changing the supported version alone is insufficient.

Version-specific descriptors, member references and callback discriminators are
centralized in `GrokNames.kt`. Keep them there rather than embedding obfuscated
names in fingerprints or injections. A version update starts with this catalog
and `Compatibility.kt`, followed by register and control-flow checks; structural
changes in a new release can still require changes to the patches themselves.

1. Decode a lawfully obtained new app version with apktool and inspect its smali
   and resources, including the relevant splits when starting from `.apkm`.
2. Find equivalent methods using the strings, resource names, opcodes and
   references in `Fingerprints.kt`: for example `LicenseClient`, `VideoDownload`,
   `grok_media_action_save`, `listOfNotNull` and the library packed switch.
3. Recheck control flow, register allocation, fields, constructors and callback
   discriminators. Update fingerprints and every affected injected reference;
   obfuscated names can change between releases.
4. Update `Compatibility.kt` only after confirming the new package, version,
   versionCode and input format against the patch targets. Have CI build the
   bundle, then verify patching and behavior on a device, including both original
   Download actions and the two Download all actions.

`BytecodeChecks.kt` provides patch-time guards for total register counts, the
registers used at insertion points, and unique opcode/reference matches. The
patches also check selected return and branch instructions. These checks reject
some incompatible bytecode layouts; compilation alone does not exercise them
against an APK or prove runtime behavior.

Injected smali with internal labels must use `addInstructionsWithLabels`, or
`addInstructionsAtControlFlowLabel` when existing branch-target labels must be
preserved at the insertion point. Plain `addInstructions` only handles internal
labels correctly at index 0. Morphe Patcher does not verify DEX by default during
patching, so label errors may only surface on a device. After generating a new
APK, inspect the branch targets in every modified method.

## Build and validation

Use GitHub Actions for builds; do not run Gradle locally for this repository's
maintenance workflow. Local builds require an Android SDK and authenticated
access to GitHub Packages, which are not available in the documented local setup.
`settings.gradle.kts` resolves the Morphe plugin from GitHub Packages using
`GITHUB_ACTOR` / `GITHUB_TOKEN`, with `gpr.user` / `gpr.key` Gradle properties as
overrides. Keep credential values out of the repository and logs.

The [Release workflow](../.github/workflows/release.yml) uses Java 21 and Node.js.
It runs semantic-release on pushes or manual dispatch. When a release is created,
the release pipeline builds the bundle, generates the patch list, publishes the
release assets and attests the bundle. Otherwise, the workflow runs
`:patches:buildAndroid clean --no-daemon` to check compilation. Device testing is
still required for app behavior; the README records the existing verification and
known limitations.

## Releases

[.releaserc](../.releaserc) configures semantic-release:

- `main` publishes stable releases; `dev` publishes prereleases.
- Conventional Commits determine whether and how to release: `feat` produces a
  minor release, `fix` a patch release, and breaking changes a major release.
  Non-breaking `docs` and `chore` commits do not trigger a release on their own.
  The configuration also maps `bump`, `perf` and `build(Needs bump)` to patch
  releases. Use the type that describes the actual change.
- The release bot updates `patches-bundle.json`, `patches-list.json`,
  `CHANGELOG.md` and the version in `gradle.properties`. Do not edit these files
  manually. The next release must regenerate `patches-list.json` from the current
  sources to replace its older app compatibility metadata. The release
  configuration also stages `README.md`, but its generator
  leaves the hand-maintained README unchanged while patch-generation markers are
  absent.
- Stable releases are backmerged from `main` to `dev` by the release automation.

The [Open a PR to main workflow](../.github/workflows/open_pull_request.yml)
opens a PR from `dev` to `main` on pushes to `dev` when there are commits to merge
and no existing PR. Manual dispatch uses the selected branch as the source.
It requires **Settings > Actions > General > Workflow permissions > Allow GitHub
Actions to create and approve pull requests** to be enabled in the repository.
Its workflow permissions alone do not enable that repository setting.

Bundle signing is optional. The release workflow forwards the optional Actions
secret `MORPHE_SIGNING_KEY`, while `.releaserc` currently leaves
`signatureUrlTemplate` empty and no `morphe-signing.pub` file is committed. Never
commit a private signing key or its value. The presence of the workflow variable
does not establish that a published bundle is signed.

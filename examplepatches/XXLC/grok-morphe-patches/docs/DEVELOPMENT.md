# Development

## Architecture and patch targets

The thirteen public bytecode patches share the app target
in [Compatibility.kt](../patches/src/main/kotlin/io/github/xxlc/patches/grok/Compatibility.kt):
`ai.x.grok` **1.2.62-release.00**, versionCode **11262200**, `minSdk` **29**,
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
infrastructure adds public boolean fields `b` and `c` to `Lf8/s0;` once, for
Download all and Copy prompt respectively. Each starts false.

| Modified method | Role and injected behavior |
| --- | --- |
| `Lf8/s0;->equals(Ljava/lang/Object;)Z` | Shared action equality: compare both flags once, then continue the original status comparison. Unequal actions may retain equal hash codes, which respects the equality contract. |
| `Lwc0/a;->v(Lb8/nb;)Ljava/util/List;` (static) | Post menu builder: copy the menu list and insert an action with `b = true` after Download, or at the end if Download is absent. |
| `Lv70/n8;->d(Lf8/h1;)Ljc/a;` (static) | Menu label mapping: substitute the shared Download all string ID and icon (`v7`, following `Ljc/a`'s `(Icon, Integer)` constructor order) when the download action has `b = true`. |
| `Lcb/j3;->n0(Lf8/h1;Ls8/u1;La3/d0;)Ljava/lang/Object;` | Post action handler: when `b` is set, iterate the post's media and dispatch downloads for the other items; the current item continues through the original path. |

The post handler obtains the post through `Lcb/j3;->Y()Lj8/i;` and its media
through `Lj8/i;->d()Ljava/util/List;`. It skips the current item by object identity
or equal media identifiers, and creates `Lbj/x0;` coroutine callbacks with
discriminator `0x3` for the remaining items. These methods and the callback
constructor are referenced by the injected code, not modified by this patch.

### Download all (library)

`LibraryDownloadAllPatch.kt` adds a separate button and includes
`extensions/extension.mpe` through `extendWith`.

| Modified method | Role and injected behavior |
| --- | --- |
| `Lhc/k1;->invoke()Ljava/lang/Object;` | Click dispatcher: handle discriminator `0x7f` before the original packed switch, set the extension flag and invoke the existing download action. The original Download branch clears the flag. |
| `Ldd/z0;->invoke(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;` | Library button rendering: add Download all after the existing Download button (`Lic/a;->c`, discriminator `0x19`), reusing the layout and enabled state. |
| `Lp1/d;->r(Ljava/lang/Object;)Ljava/lang/Object;` | Selection processing: when the action is Download and the extension flag is set, create a `Lb8/b1;` download request for each media item in each selected post, then advance to the next post. Clear the flag at the reset point. |

`Lb8/o0;->a` identifies the existing library download action. The patch uses
discriminator `0x7f`, which is outside this dispatcher's packed-switch range
`0x0..0x1c`; the injected branch handles it before the switch, while the
original Download button uses discriminator `0x19`. Neither `Lb8/o0;` nor the
`Lb8/b1;` request constructor is modified.

### Telemetry, upgrade prompts and delete confirmation

The following targets were originally inspected in the decoded 1.2.57 smali and
re-mapped through 1.2.59 to 1.2.62. Public patch names and descriptions are
English and match the README exactly. All three expose the shared patch-time
`enabled` option, defaulting to true even when the patch is not selected by
default. Only Skip delete confirmation uses the extension (`DeleteGuard`); none
needs a resource dependency.

| Patch / selected by default | Class and method | Role and reason for choosing it |
| --- | --- | --- |
| Disable telemetry / enabled | `TelemetryPatch.kt`: `Ln/x0;->y(Ljava/lang/Double;Ljava/lang/String;Ljava/util/Map;)V` | Internal fire-and-forget analytics entry; anchored by `GrokAnalyticsImpl` and `trackEvent: `. Return immediately before queuing analytics work. Its void callers do not await a result. |
| Disable telemetry / enabled | `Lff0/w;->g()Z` | Mixpanel opt-out getter; anchored by its call to `Lff0/b0;->e(Ljava/lang/String;)V`, which must also match `opt_out_` and `MixpanelAPI.PIdentity`. Return true before taking a monitor. Both `m` and `n` skip event submission when it returns true. |
| Disable telemetry / enabled | `Lpe0/c;->b(Lqe0/a;)V` | Hightouch/Segment payload dispatcher; anchored by `opt-out`, `Created payload %s.` and `Running payload %s.`. Return before payload creation and dispatch. Its Runnable callers do not receive a result or require a completion signal from this method. |
| Disable telemetry / enabled | `Lai/x/grok/GrokApplication;->c(Z)V` | Crashlytics collection setter; anchored by `firebase_crashlytics_collection_enabled`. Force `p0` false at entry and keep the original setter, preference update and balanced monitors. |
| Hide upgrade prompts / disabled | `HideUpsellPatch.kt`: `Lbj/f1;->invoke(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;` | After the unique `Lb8/c5;->s:Lb8/b5;` read, set only `v15` to null. It becomes the animated target state (copied to `v19`); the `Lmb/h;` content lambda returns Unit for null. The source state and server limits are untouched. Note: a second `AnimatedContent` immediately afterward reads `Lb8/c5;->H:Lb8/pb;`; it has not yet been confirmed whether that is also an upsell banner and is left untouched. |
| Hide upgrade prompts / disabled | `Lhf/b;->r(Lpe/d;Lhf/j0;ZLhf/y;Lhf/u;Lfo/n0;I)V` | After `Lhf/j0;->c:Z` is read into `v14`, force that local boolean false. The existing `if-ne v14, v13` (with `v13 = 1`) selects `v2 = 0`. The `SubscriptionCard` builder only shows the upsell when this flag is true and the management name is null. A non-null management name and the separate Usage item remain available. The title helper `Lhf/b;->B(Lfo/n0;)Ljava/lang/String;` must match `grok_settings_upsell_title`. |
| Skip delete confirmation / disabled | `SkipDeleteConfirmPatch.kt`: `Ltb/d;->h(Lf8/m1;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lfo/n0;I)V`, `Lic/a;->d(ILkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lfo/n0;I)V` | Single-item delete is anchored by `grok_image_delete_post_confirm_action` and library bulk delete by `grok_imagine_bulk_delete_dialog_title`/`_description`, both with the `Ltb/j;->b(...)V` dialog call. Inside the branch permitted by the composer execution check, create `La7/p0(p1, p2, 0x7)` (its `invoke` calls confirm `p1`, then dismiss `p2`), schedule it with `Lfo/i;->G` (Compose `SideEffect`, run after the composition commits) and jump to the original restart-group end. The first version invoked the callbacks directly during composition, a backwards write of the state read by `Lw70/hh;->b` (formerly `Ld70/cf;->j`), and did not work on a device. Conversation deletion (`Lw70/hh;->a`, formerly `Ld70/cf;->a`, and the separate chat conversation deletion dialog, formerly `Lra/c;` in 1.2.57) is intentionally untouched. Scratch registers `v0` and `v1` are dead at the insertion; register totals are 14 and 16. |

Register counts are guarded at patch time: 14, 3, 12 and 5 for the four telemetry
targets; 46 and 25 for the two UI edits; 14 and 16 for deletion. The opt-out
preference reader and upsell title helper are also resolved and checked (5 and 7
registers), without modifying them. No `.locals` changes are needed. All newly
emitted non-range register operands are at most `v15`.

The Imagine banner edit preserves its existing labels and changes `v15` only
between the `Lb8/c5;->s:Lb8/b5;` field read and its copy to `v19` (leaving
`v10` intact). Immediately after that `AnimatedContent`, 1.2.62 adds a second
`AnimatedContent` reading `Lb8/c5;->H:Lb8/pb;` (through `Lmb/h;` -> `Ltb/d;->f`);
whether `Lb8/pb;` is another upsell or quota banner is not yet verified, so it
remains unchanged. The Settings edit preserves the existing `cond_f` and
`goto_a` paths: it changes only `v14` before the comparison, leaving the
management name in `v10`, original parameters and usage data intact.
Tracing `Lhf/b;->r` through `Lex/d;`, `Lhf/h0;`, `Lhf/b;->u`, and `Lhf/b;->w`
leads to the title (`Lhf/b;->B`) and button/description (`Lhf/b;->D`) helpers
using `grok_settings_upsell_*` resources. Do not confuse
`CursorAccountUnificationCard` (also in `Lhf/b;`) with this upsell.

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
`Lk9/j;->l:Landroid/content/Context;` field through `v9`, which the original code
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

The following additions were written for 1.2.57, re-mapped to 1.2.59 (where the
`v1.2.0` bundle was built by CI, applied to the 1.2.59 APK with Morphe Desktop
CLI and reported working on a device without per-patch coverage records), and
now re-mapped to 1.2.62. For 1.2.62, prerelease `v1.3.0-dev.1` built in GitHub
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
| Download best video quality / enabled | `BestVideoQualityPatch.kt`: `Lk9/w0;->j(Lf8/c0;Lf8/l2;Liq0/c;)Ljava/lang/Object;` | Immediately before `Lf8/h3;->b()`, call `Lw70/ve;->k(Lj8/t;Lf8/s3;String;String)String` with `Lf8/s3;->e` (BestPossible), the original caption and music fields. A non-null URL goes to the existing `Lg9/d;` constructor; null uses the original call. Only server-provided video variants are selected. There is one image URL, so no higher-quality image variant or image-processing change is implemented. |
| Download file names / enabled | `DownloadNamesPatch.kt`: `Loc/h;->c()String`, `Loc/i;-><clinit>()V` | Replace the video prefix and formatter constants; append a shared atomic sequence to the formatted timestamp. Names are `Grok_yyyyMMdd_HHmmss_SSS_sequence.mp4`. The sequence prevents simultaneous saves colliding within a process; it resets on app restart. |
| Download file names / enabled | `Lkg0/s;->d(Context,InputStream,String,String,String)Object`, `Ljo0/c;->d(String,Uri,String,Context)String`, `->e(File,String,String)String` | Rename the file name in `Lkg0/s;->d` and the result of `URLUtil.guessFileName` (`p0` in `d`, `p1` in `e` after `e`'s `(File, String, String)` parameter-order change) before the existing MediaStore/filesystem deduplication. `DownloadNameHelper` preserves the extension and ignores non-image/non-video MIME types. Both modern and legacy media paths are covered; the video saver before Android 10 still lacks a cross-restart no-overwrite guarantee. |
| Download folders / enabled | `Lkg0/s;->d(Context,InputStream,String,String,String)Object` | Common MediaStore saver used by the video service, the library handler (`Lk9/j;->f` via `Luh0/k;->f` / `Lo1/bc;`), base64 downloads (`Luh0/k;->d` -> `La1/e;`) and GrokBot image saves (`Lae/c;`). Before the first branch, `p4 = DownloadFolderHelper.resolveFolder(mime p2, fileName p3)`: `Download/Grok/Pictures` for `image/*` or image extensions, `Download/Grok/Videos` for `video/*` or video extensions, otherwise `Download/Grok`. The collection selector uses the first path component, so all three select MediaStore Downloads; before Android 10 the existing `getExternalStoragePublicDirectory` + `mkdirs` path creates the folders. Library downloads reached this saver with the root `Download` folder, which is why they were not in `Download/Grok` before. |
| Download folders / enabled | `Luh0/k;->a(Uri,String,String,Z)DownloadManager$Request` | `DownloadManager` saves: set the title first, then use `resolveDownloadManagerSubPath` as the sub-path under the public Download directory. |
| Download folders / enabled | `Ljo0/a;->invokeSuspend(Object)Object`, `Ljo0/c;->g(Context,String,String)V`, `->f(String,String,Context,String)V` | Media viewer saves. The video and image branches used `MediaStore.Video`/`Images` with Movies/Pictures; they now use `MediaStore.Downloads` with `Download/Grok/Videos` and `Download/Grok/Pictures`, because Video/Images collections reject a `Download/...` relative path with `IllegalArgumentException`. `Ljo0/c;->g` (Files collection) and `->f` (pre-Android 10) resolve the folder with the helper; `mkdir` becomes `mkdirs` so nested folders can be created. |
| Copy prompt / enabled | `CopyPromptPatch.kt`, `PostMenuActions.kt`: `Lwc0/a;->v(Lb8/nb;)List`, `Lv70/n8;->d(Lf8/h1;)Ljc/a;`, `Lcb/j3;->n0(Lf8/h1;Ls8/u1;La3/d0;)Object` | Append action flag c only when `Lwc0/a;->B(Lb8/nb;)Lj8/o;` is non-null (the current media is a finished image/video, not a held/failed or loading `Lj8/n;`) and `nb.o` is nonempty; use the app's own copy icon `Lhh/o;->k` (`ic_copy`, also used by other screens; `N` is `ic_heart_filled`) in `v7` (`Ljc/a`'s `(Icon, Integer)` order) rather than the Download icon; resolve `grok_xxlc_copy_prompt` through the resource dependency. The handler checks that `m0()` is non-null before reading its latest `.o` and Context `p`, rechecks that `Lwc0/a;->B` is non-null and `Lj8/o;->j()` is false (media that became moderated or unfinished after the menu was built is a no-op, not a Download), calls `ClipboardHelper`, then returns Unit; a null state falls through with the original `v0` intact. The helper rejects null/blank text, posts clipboard/Toast work to the main looper and resolves the copied string by name. No seed field is available in the 1.2.62 model. |
| Ignore Team/Org Imagine lock / disabled | `ImagineOrgLockPatch.kt`: `Lm60/g;->j()Z` | Return `false` (`0`) at entry so synchronous callers treat Imagine as allowed when Team/Org settings (`Lt6/e;->f` / `Lt6/c;->d`) disable it. App UI only; server-side enforcement is unchanged. Risk: `Lm60/g;->d` stores a reactive `Flow<Boolean>` computed by `Lt6/a;->invokeSuspend` with the same `(isTeam && !enableImagine) || disableImagine` expression without going through `Lm60/g;->j()Z`, so reactive observers may still hide Imagine entry points on a Team/Org account when state updates. |
| Show Imagine tab / enabled | `ImagineTabPatch.kt`: `Ls7/e;->a(Liq0/c;)Ljava/lang/Object;` | Return `Boolean.FALSE` at entry so the home-layout v2 flag does not hide the Imagine tab for new accounts or accounts that have not used Imagine recently. Does not override Team/Org admin locks. |
| Keep screen on / disabled | `KeepScreenOnPatch.kt`: `Lai/x/grok/main/GrokActivity;->onResume()V`, `->onPause()V` | Add/clear window flag 0x80 after invoke-super and before the existing try block. Covers the entire resumed Activity, not just generation; consumes battery. Existing catch handlers and try labels stay attached to the original instructions. |
| Download all notification / enabled with library patch | `LibraryDownloadAllPatch.kt`: `Lp1/d;->r(Object)Object` | Insert a separate notification block at the reset boundary before clearing the all flag. `v2` is the complete request `ArrayList`; `v5` holds its size and `v9` receives the handler's Context (`Lk9/j;->l`), and `v5`/`v9` are the scratch registers that the original reads of `Lk9/j;->m`/`->n` overwrite immediately after the block. Gate by `v0` being the original Download action. No suspension or extra counter is added. |

Register counts (locals / total): video `Lk9/w0;->j` 28 / 32; menu `Lwc0/a;->v`
26 / 27; label `Lv70/n8;->d` 14 / 15 (it was 9 / 10 in 1.2.59 and 14 / 15 in
1.2.57); handler `Lcb/j3;->n0` 18 / 22; action equals `Lf8/s0;->equals` 3 / 5;
library click `Lhc/k1;->invoke` 3 / 4, buttons `Ldd/z0;->invoke` 33 / 37,
selection `Lp1/d;->r` 44 / 46; Imagine org lock `Lm60/g;->j` 4 / 5; Imagine tab
`Ls7/e;->a` 14 / 16 (it was 15 total in 1.2.59); the Activity methods each have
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
blocks keep the 1.2.56 logic, re-mapped through 1.2.57 and 1.2.59 to the 1.2.62
names, parameter orders, discriminators and registers (`Lp1/d;->r` also keeps
`v10` untouched because `Lr7/s;->M` remains live after the selection loop). The
old equals block is replaced by the shared two-flag check; the library
notification is a separate additional block. Internal label names are unique
across the patch sources.

Select all is deferred: `Lr7/s;->M` keeps the library state `Lw7/x0;`, whose
`d` list (`tags`) contains `Ln8/b;` `MediaTag` entries, not container IDs
(previously observed as `Lub/j.b` / `y0.d` / `La8/b` in earlier versions).
`Lp1/d;` handles `Lb8/j1;` set selection into `Lw7/x0;->e:Lb8/l1;`
(`Lb8/l1;->b:Ljava/util/Set;`) with the existing 50-item (`0x32`) limit, but the
loaded container list, selection callback and a safe action-bar insertion have
not all been verified. The Download callback is not an interchangeable selection
callback. No new selection action, seed option, provider or permission is added.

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
by this extension. There is no in-app settings screen. New risky patches should
declare `default = false` so they are not selected automatically; if they use the
helper, keep `enabledOption(default = true)` so selecting them applies their
edits. Manager persistence has not been tested as part of this source-only
infrastructure change.

## Supporting a new Grok version

Fingerprints pin the obfuscated classes, method signatures and instruction
patterns of **1.2.62-release.00**. They are not version-independent lookups.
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

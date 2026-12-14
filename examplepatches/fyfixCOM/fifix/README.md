<div align="center">

<img src="patches-bundle.png" alt="Fifix" width="112" />

<p><code>ANDROID&nbsp;&nbsp;·&nbsp;&nbsp;MORPHE&nbsp;&nbsp;·&nbsp;&nbsp;USER-CONTROLLED</code></p>

# FIFIX

**Discord, minus the parts you never asked for.**

213 opt-in patches for the Discord Android app — privacy switches, everyday tools, appearance tweaks and a few
creative add-ons — delivered as a Morphe `.mpp` bundle. Nothing is pre-enabled inside the app: you decide,
one switch at a time.

<p>
<a href="https://morphe.software/add-source?github=fyfixCOM/fifix&name=Fifix"><strong>＋ Add Fifix to Morphe</strong></a>
&nbsp;·&nbsp;
<a href="https://github.com/fyfixCOM/fifix/releases/latest">Latest release</a>
&nbsp;·&nbsp;
<a href="PATCHES.md">All 213 patches</a>
&nbsp;·&nbsp;
<a href="patches-list.json">Manifest</a>
</p>

`Discord 355.10 Stable` &nbsp;|&nbsp; `213 patches` &nbsp;|&nbsp; `29 languages` &nbsp;|&nbsp; `GPL-3.0`

</div>

---

## What this is

Fifix is **not** a modified Discord client and it does not ship an APK. Morphe applies the bundle to the
original Discord APKM on your device, and the patched app keeps its own identity: **same name, same icon,
same package** — unless you ask for a copy that installs next to it.

| | |
|:--|:--|
| **Target** | Discord `355.10 Stable` (`versionCode 355010`), Android 8.0+ |
| **Add-on** | 213 patches in 7 sections — [browse the list](PATCHES.md) |
| **Out of the box** | every patch pre-ticked in Morphe; every in-app feature **off** |
| **Languages** | 29, following your Discord language, English fallback |
| **License** | GPL-3.0, with provenance kept in [NOTICE](NOTICE) |

## Install

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases).
2. **Sources → + → Remote** → `https://github.com/fyfixCOM/fifix` (or use the button above).
3. Pick the original **Discord 355.10 Stable** APKM.
4. Patch → install. Open **Discord → Settings → Fifix** and switch on what you actually want.

Morphe ticks all **213 patches** so a stock run just works; untick anything you would rather not apply.
Patches only wire features in — the features themselves stay off until you enable them, so a fresh install
behaves like normal Discord.

### Want both apps?

The patched app **is** Discord: package `com.discord`, launcher name *Discord*, so a normal run replaces the
Play Store install. Nothing is renamed unless you ask for it.

Turn on **Custom branding** only if you want a second copy next to stock Discord:

- **Package name** — leave it on *Discord (`com.discord`)* for a stock replacement. Pick
  *Side-by-side copy* to install as `com.discord.fifix` alongside the Play Store app, or type any
  lowercase package you like (advanced; the value is validated, not guessed).
- **App name** — defaults to `Discord`. Type something else to label the copy.
- **Icon colour / icon picture** — optional, so you can tell the two apart at a glance.

The patch is hidden when Morphe patches through a **mount**, since a mounted copy keeps Discord's own
manifest (the one patch Morphe hides on purpose).

## What's inside

| Section | Patches | Examples |
|:--|--:|:--|
| **Chat & Messages** | 80 | drafts, edit/delete history, silent read, reading anchor, quick pins, swipe guards, poll tools |
| **Voice & Media** | 45 | voice speed, call timers, mute/deafen automation, volume boost, screen keep-awake, codec selection |
| **Servers & Profiles** | 41 | Mod View, unread inbox, ICYMI/request filter, channel notes, collapse categories, server info, role members |
| **Appearance & Themes** | 21 | AMOLED palette, theme packs, fonts, icon packs, disable mosaic, message highlight |
| **Core & Branding** | 14 | bundle pinning, Fifix settings screen, custom branding, patch health |
| **Account Risk** | 6 | client-state experiments — gated by an in-app confirmation |
| **Privacy** | 6 | suspicious link shield, analytics, crash reporting, attribution and touch logging stubs |

**6 of the 213 patches can put your account at risk.** They are grouped under *Account Risk*, ask for a
confirmation before you can switch them on, and are listed by name in [PATCHES.md](PATCHES.md). Everything
else is local: Safe (167) is UI, quality-of-life or privacy behaviour, and **Client-only** (40) only changes
what your own client shows while Discord still enforces its server rules.
A few of those reach an outside service while they are on (ReviewDB, Translate, Tenor, link previews, PronounDB), and
the app labels each one **Uses the internet** so the list and the app never disagree.

Only ReviewDB, Translate, link-preview fixes and Tenor GIFs talk to outside services, and only while they
are switched on. Everything else runs on the device.

## If something breaks

Every patched build records the commit it was built from. Inside Discord, **Fifix → Troubleshooting → Copy
diagnostics** puts this on the clipboard, ready for an issue:

```
Fifix 0.1.2 (fifix-src, built 2026-12-02T18:00:00Z)
Patched for Discord 355.10 (355010), 205 patches
Hooks: 168/172 modules · heap 84 MB
Features: 12/184 on · storage ready · kept messages saved
Crashes recorded: none
```

The same identity is in `assets/fifix/build.json` inside the APK, and `VerifyApk` refuses a bundle that does
not carry it — a report can never point at "0.1.2, some build".

## Before you patch

- Use the **original** APKM from a trusted source (APKMirror / APKPure); the build verifies Discord's HBC
  bundle fingerprint before touching it.
- Back up your Fifix settings from **Fifix → Backup** before switching package names or updating.
- Discord updates break pinned bytecode. When a new Discord version lands, the bundle has to be ported
  before it will patch — check the release notes for the supported version.

## Build it yourself

```bash
# Requirements: Python 3.10+, Java 21, Node.js 20+
python3 scripts/build.py                          # tests + bundle → patches/build/libs/fifix-0.1.2.mpp
python3 scripts/build.py --check-metadata         # manifest sanity for Morphe
python3 scripts/verify_methods.py patched.apk     # dalvik verifier sweep over every patched method
sh scripts/verify_apk.sh                          # patch the real APKM, VerifyApk + verifier sweep
python3 scripts/sign_apk.py in.apk out.apk        # page-align and sign a patched APK yourself
node scripts/hbc/runtime_audit.cjs --built        # AST scope + 306 component renders
```

Releasing is one command, and it stops at the first failed check rather than relying on a checklist:

```bash
scripts/release.sh 0.1.3 ../Discord-355.10.apkm   # bump, build, verify, tag, push, wait for CI, collect assets
scripts/release.sh 0.1.3 --dry-run                # everything except tagging and pushing
```

Signing is done with the project key ([`morphe-signing.pub`](morphe-signing.pub), Ed25519 / MorpheSig1,
fingerprint `8abe 23bf 7ef1 7c75`). The private key (`MORPHE_SIGNING_KEY`) never enters Git — maintainers should
keep an encrypted offline backup because losing it causes Morphe Manager to reject future updates until users
re-add the source. Builds without it are unsigned and still installable as a local file. CI
(`.github/workflows/build.yml`) builds, verifies and publishes the release on a `v*` tag.

## Checks on the current bundle

| Check | Result |
|:--|:--|
| Build + unit tests (`scripts/build.py`) | 65 / 65 passed |
| UI / runtime audit | 306 / 306 component renders, no scope or hook violations |
| Bundle payload | 141 classes in `classes.dex`, 10 native extensions |
| Patch list | 212 patches, 212 pre-ticked, 166 Safe |
| Patch run on Discord 355.10 | 212 applied / 0 failed, `VerifyApk` PASS |
| Dalvik verifier sweep | 88,507 methods verified, 0 rejected (`scripts/verify_methods.py`) |
| Build identity | `assets/fifix/build.json` carries the commit; `VerifyApk` refuses a bundle without it |

Every method in the patched APK is pushed through the dalvik verifier (`scripts/verify_methods.py`) before a
release: that is the check that catches a `VerifyError` — a wide register used in a branch, a constant where an
object is expected — which the patcher itself accepts and only Android rejects at class load.

Device-level testing (actually opening the patched app) still needs an ARM Android phone; the checks
above are static and CI-side. If something does go wrong on the phone, **Fifix → Troubleshooting → Copy
diagnostics** puts the build, hook count and log header on the clipboard ready to paste into an issue.

## Credits & licence

Fifix is a rebranded continuation in the Venus-Patches lineage. Fixes reported against other patch sets in
that family are ported here after being checked against this bundle, and `CHANGELOG.md` records what was
ported and what this bundle never had. Upstream authors and third-party notices are listed in
[NOTICE](NOTICE). Source is GPL-3.0 — fork it, port it, send fixes.

Not affiliated with Discord Inc. Patching modifies your client; use it at your own risk.

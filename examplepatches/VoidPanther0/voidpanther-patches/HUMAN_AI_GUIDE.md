# Manual Decompilation + AI Patch Writing Guide

A step-by-step guide for decompiling APKs yourself and handing the clean decompiled output to AI agents (`MorphePatcher`, `apk-analyst`, `patch-coder`) in **`VoidPanther0/voidpanther-patches`** so the AI skips heavy decompilation, saves tokens, finds targets faster, and writes Morphe `2.9.0+` patches.

---

## 1. Recommended Folder Layout (Where to Put Decompiled Files)

Always place your APKs and decompiled folders inside `workspace/<app-name>/` (which is gitignored, so huge decompiled files never get committed to GitHub):

```text
voidpanther-patches/
└── workspace/
    └── <app-name>/                 # e.g., workspace/esewa/ or workspace/khalti/
        ├── base.apk                # Original APK (or merged split APK)
        ├── jadx/                   # Decompiled Java/Kotlin sources + resources (from JADX)
        │   ├── sources/
        │   └── resources/
        ├── apktool/                # Decoded AndroidManifest.xml, res/, and smali/ (from apktool)
        │   ├── AndroidManifest.xml
        │   ├── res/
        │   └── smali*/
        ├── blutter/                # (Optional) Only if the app uses Flutter (libapp.so)
        └── targets.md              # AI writes discovered classes/methods/fingerprints here
```

> **Important:** Never put decompiled folders inside `patches/` or `extensions/`. Keep everything inside `workspace/<app-name>/`.

---

## 2. How to Decompile APKs Yourself (Commands)

Run these commands from the repo root to prepare `workspace/<app-name>/` before starting your AI session:

### Step A: Create the app workspace
```bash
mkdir -p workspace/<app-name>
# Copy your APK into workspace/<app-name>/base.apk
```
*(If the app is a split APK / `.apks` / `.xapk`, merge it into a single `base.apk` first using APKEditor or `tools/` intake helper.)*

### Step B: Decompile with JADX (For readable Java/Kotlin logic & string search)
```bash
jadx -d workspace/<app-name>/jadx workspace/<app-name>/base.apk --no-debug-info
```
* **Why AI needs `jadx/`:** Best for reading app logic, API endpoints, premium/root checks, and tracing UI strings.

### Step C: Decode with Apktool (For `AndroidManifest.xml`, `res/values/strings.xml`, and exact Smali)
```bash
apktool d workspace/<app-name>/base.apk -o workspace/<app-name>/apktool -f
```
* **Why AI needs `apktool/`:** Exact smali registers, instruction opcodes, `AndroidManifest.xml` permissions/activities, and resource IDs (`public.xml` / `strings.xml`).

### Step D: (Flutter Apps Only) Run Blutter if `libflutter.so` + `libapp.so` exist
If `apktool/lib/` contains `libflutter.so` and `libapp.so`:
```bash
python3 /path/to/blutter/blutter.py workspace/<app-name>/apktool/lib/arm64-v8a workspace/<app-name>/blutter
```

---

## 3. How to Hand Over Decompiled Code to the AI

Once `workspace/<app-name>/jadx` and `workspace/<app-name>/apktool` are ready, give the AI a focused prompt with **clues** (visible app text, screen names, or target features):

### Prompt Template 1: Find Targets + Write Patches
```text
I have already decompiled the APK in `workspace/<app-name>/` (`jadx/` and `apktool/` are ready).
Do NOT re-decompile `base.apk`.

Find targets and write Morphe 2.9.0+ patches for:
1. <Feature 1, e.g., Bypass root/developer options detection triggered by text "Rooted device">
2. <Feature 2, e.g., Unlock dark mode / remove banner ads on home screen>

Workflow:
- Search inside `workspace/<app-name>/jadx` and `workspace/<app-name>/apktool` using targeted search / `python tools/*.py` helpers (never dump whole files).
- Save findings to `workspace/<app-name>/targets.md`.
- Write the Kotlin fingerprints, patches, and unit tests in `patches/` and `extensions/`.
- Run `python tools/verify.py --all` and `./gradlew test` to verify.
```

### Prompt Template 2: You Already Found a Suspicious Class/String
If you spotted a class name or string inside JADX GUI yourself, tell the AI directly to save even more tokens:
```text
In `workspace/<app-name>/jadx/`, check class `<com.example.security.RootChecker>` and string `"<EXACT_STRING>"`.
Trace the caller methods in `workspace/<app-name>/apktool/smali*/`, write the Morphe patch + fingerprint, and test the build.
```

---

## 4. What You vs. AI Should Do (Quick Checklist)

| Step | Who Does It | Where It Lives |
| :--- | :--- | :--- |
| Place APK & run `jadx` + `apktool` | **Human (You)** | `workspace/<app-name>/jadx` & `apktool` |
| Provide UI strings, package name, version & goals | **Human (You)** | Your prompt to AI |
| Search strings/classes & map smali instructions | **AI (`apk-analyst`)** | `workspace/<app-name>/targets.md` |
| Write Kotlin Fingerprints, Patches & Extensions | **AI (`patch-coder`)** | `patches/` & `extensions/` |
| Build `.mpp`, run static gates & verify | **AI + Human** | `./gradlew buildAndroid` & `tools/pipeline.py` |
| Test patched APK on phone & report logs if needed | **Human (You)** | Device + `adb logcat` |

---

## 5. Rules to Keep the Repo Clean

1. **Keep decompiled files inside `workspace/`:** Never move `jadx/` or `apktool/` outside `workspace/` so `git status` stays clean.
2. **Use `[skip ci]` for doc-only commits:** Whenever you add or edit markdown guides (`DECOMPILED_PATCH_GUIDE.md`, `README.md`, `UPCOMING_PATCHES.md`), add `[skip ci]` to the commit message so GitHub Actions does not run a release build.
3. **Omit `[skip ci]` for real patches:** When committing new Kotlin patches in `patches/` or `extensions/`, use standard Conventional Commits (`feat: ...`, `fix: ...`) so GitHub Actions builds and publishes the `.mpp` bundle automatically.

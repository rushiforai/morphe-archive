---
name: add-patch
description: Adds a new patch or feature to an app that this repository already patches, or extends what an existing patch does. Use it for requests such as "add a patch to <app> that does X", "make <app> stop showing Y" or "can <app> also do Z", even when the user only describes the behavior they want and never says "patch". For an app without a package here use add-app, and for a newer app version use bump-app.
---

# Add a patch to a supported app

The app already has a build, checks and an analysis. The work is to find the right code and to add the patch without disturbing the ones next to it.

## 1. Read and find the target

1. `docs/<app>-analysis.md` and the app's package under `patches/src/main/kotlin/io/github/wunderwungiel/patches/`.
2. The original of the supported build, usually in `~/Downloads`. Match it with the archive hash in the analysis. A different build leads to wrong conclusions, so stop if only another one is there.

Say how the feature will work and what it cannot do before writing much code. If it needs a permission, another app, one vendor's firmware or a network service, tell the user, as this decides whether they want it.

## 2. Write the patch

- Follow "Coding style" in `AGENTS.md`.
- Keep the patch in the app's package. Declare `compatibleWith` and depend on the app's build check, as its other patches do.
- Turn it on by default only if it works on any phone without setup. Otherwise set `default = false`.
- Java code goes in `extensions/<app>/src/main/java/`, loaded with `extendWith`. For an app without an extension yet, register one in `patches/build.gradle.kts`. A file that needs a newer Android API than the tests have goes in the `exclude` list there.

## 3. Check it against the other patches

Each patch can be selected alone or with any other, in any order.

- **The same method or manifest:** neither patch may rely on the other having run, or on the code being untouched at an index the other one shifts. If both need a piece of setup, both call it and it takes effect once.
- **The same native library:** see "Profiles" in [native.md](../bump-app/references/native.md).

## 4. Test and validate

Add tests for the patch's name, description, default and compatibility, and with synthetic fixtures for the edit and for the inputs it must reject. Then use [validate-patches](../validate-patches/SKILL.md): apply the new patch by name, alone, and then together with all other patches of the app. If the user has a phone or emulator connected, try it there with [debug-app](../debug-app/SKILL.md).

## 5. Document and commit

- Analysis: how the patch works, what to check under "Updating" and what is open under "Not tested".
- `docs/patch-notes.md`: only setup steps, limits the user would notice and data that leaves the phone. Keep the README short, without per-app details; its patch table and the catalog files are generated.
- If asked to commit, use `feat(<app>): <what it does>`, with the app name from `Compatibility` as `<app>`. For a change to one existing patch, use `<app> - <patch>` as AGENTS.md describes.

Finish by telling the user what to test on the phone.

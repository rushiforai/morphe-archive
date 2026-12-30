# Releases and sources

## Release automation

Push `main` to a GitHub repository and enable Actions. Pushes to `main` and pull requests automatically run `./gradlew build --no-daemon`; they do not publish releases.

When ready to publish, open **Actions → Release → Run workflow**, select **main**, and click **Run workflow**. This manual run first builds and tests, then uses semantic-release to publish pending eligible commits:

| Commit type | Release | Release notes |
| --- | --- | --- |
| `feat:` | Minor | Features |
| `fix:` | Patch | Bug Fixes |
| `bump(<app>):` | Patch | 🚀 Updated App Support |
| `chore:`, `docs:`, `refactor:` | None | Hidden |

Version selection still follows commit messages since the previous release. If there are no pending eligible commits, no release is created. Manual runs on other branches only build and test. The release job uses the workflow's `GITHUB_TOKEN`. Branch protection must permit the release job to push its generated commit to `main`.

The pipeline generates `CHANGELOG.md`, `patches-bundle.json`, `patches-list.json` and the bundle version. Catalog URLs derive from the GitHub repository running the workflow. `patches-bundle.json` is pushed in a second commit after the release is published, so Manager never sees a version whose download does not exist yet. If only that last step fails, the release exists but Manager does not offer it: update `patches-bundle.json` on `main` to that release. Do not edit these generated files by hand otherwise. Only the `.mpp` bundle is attached to the release; app archives and signing keys stay local.

The default bundle and generated catalog include every supported app. New patches are included through the same release workflow. Keep original archives, recovered app material and signed APKs out of release assets.

The pipeline and catalog generator are adapted from the [official Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

## Commit names

`<app>` is the exact name from the app's `Compatibility`, such as `Niagara Launcher`, also for `feat` and `fix`. A change to one existing patch adds its name, as in `Niagara Launcher - Unlock premium`, except for `Habit Tracker - Flame`, whose own ` - ` keeps Manager from recognizing it with a patch name. A change to several apps lists them, as in `StepsApp, MobiOffice`.

Manager reads `CHANGELOG.md` from `main` and shows an update for a patched app only if a newer release has an entry for that name. With another name, such as `niagara`, it downloads the new patches but shows no update.

The release workflow therefore stops before publishing if a commit since the last release names an unknown app, and warns if a commit names none. If the wrong commit is already on `main`, run the workflow with **Release even if a commit names an app that Manager does not know**, then correct the name in `CHANGELOG.md` on `main`.

## App updates

The **App updates** workflow runs daily and compares the versions in `patches-list.json` with the Play Store. It keeps one issue with the `app-update` label open per outdated app and closes it on the next run after a release supports that version. To skip a version, close its issue by hand; the next version opens a new one. Apps that stay on an old version on purpose are listed in `IGNORED` in `.github/scripts/check_app_updates.py`.

To only print the result, run `python3 .github/scripts/check_app_updates.py`.

The Play Store has no official API for this, so the script reads the app's page. The workflow fails if it finds no version there, for example after Google changed the page. A staged rollout can also make the Play Store show a new version later than other sites. GitHub pauses scheduled workflows in public repositories after 60 days without activity; enable the workflow again under **Actions**.

## Signing releases

A signed release lets Manager refuse a bundle that was changed or swapped after publishing. Releases stay unsigned until this is set up once:

1. Run `./gradlew generateSigningKey`. It creates `morphe-signing.pub` and `morphe-signing.key` in the repository folder.
2. Add the content of `morphe-signing.key` as the `MORPHE_SIGNING_KEY` secret under **Settings → Secrets and variables → Actions**.
3. Commit `morphe-signing.pub`.
4. Move `morphe-signing.key` to `.local/signing/` and keep a backup elsewhere. Git ignores it in both places.

If the key is lost or leaks, create a new one the same way. Manager then asks to confirm the new key before the next update. This key is separate from the one that signs patched apps.

## Source in Morphe Manager

Use a current Manager with Morphe Patcher **2.9.0 or newer**, such as Manager 2.12.0.

Open **Sources → + → Remote** and enter `github.com/<owner>/<repo>`, replacing the owner and repository with this GitHub repository. Alternatively, open `https://morphe.software/add-source?github=<owner>/<repo>` on the phone with those same values.

Manager fetches `patches-bundle.json` and release assets directly. You can also download the `.mpp` and import it through **Sources → + → Local**; local imports require manual updates.

See Manager's [patch source guide](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md).

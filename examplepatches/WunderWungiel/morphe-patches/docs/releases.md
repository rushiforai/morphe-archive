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

The pipeline generates `CHANGELOG.md`, `patches-bundle.json`, `patches-list.json` and the bundle version. Catalog URLs derive from the GitHub repository running the workflow. Do not edit these generated files by hand. Only the `.mpp` bundle is attached to the release; app archives and signing keys stay local.

The default bundle and generated catalog include StepsApp, Flame, eduVULCAN, Fruit Ninja Classic, Niagara Launcher and MobiOffice support. New patches are included through the same release workflow. Keep original archives, recovered app material and signed APKs out of release assets.

The pipeline and catalog generator are adapted from the [official Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

## Source in Morphe Manager

Use a current Manager with Morphe Patcher **2.0.1 or newer**.

Open **Sources → + → Remote** and enter `github.com/<owner>/<repo>`, replacing the owner and repository with this GitHub repository. Alternatively, open `https://morphe.software/add-source?github=<owner>/<repo>` on the phone with those same values.

Manager fetches `patches-bundle.json` and release assets directly. You can also download the `.mpp` and import it through **Sources → + → Local**; local imports require manual updates.

See Manager's [patch source guide](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md).

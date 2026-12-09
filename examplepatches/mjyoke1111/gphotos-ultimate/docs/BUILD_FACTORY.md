# Build Factory

How a `gphotos-ultimate` patch bundle (`.mpp`) gets built, in three tiers. Same
task graph in all of them: regression suites → `./gradlew :patches:buildAndroid
generatePatchesList` → `.mpp` in `patches/build/libs/`.

| Tier | Where | Role |
|---|---|---|
| **GitHub Actions** (`ci.yml`, `release.yml`) | ubuntu-latest runners | **Primary gate.** Every push/PR to `main` and `dev`. The only tier that publishes releases (semantic-release, build provenance attestation, jsDelivr purge). |
| **Colab factory** (`scripts/colab/build_factory.ipynb`, `scripts/colab/run_nightly.sh`) | Google Colab VM | **Heavy / nightly / ad-hoc builder.** Ephemeral VM, no local setup, ~4.8 compute-units/hour. |
| **Local VPS** (dev loop) | this machine | Edit → quick edit-check loops. Full builds here need an Android SDK (see limits below). |

The Colab tier never replaces the gate: it has no release signing, no provenance
attestation, and no jsDelivr purge. It exists so a heavy build can run without
provisioning anything, and so the nightly evidence bundle is reproducible from
one command.

---

## Tier 1 — GitHub Actions (primary gate)

Everything below is wired in `.github/workflows/`; you normally do nothing.

- **CI** runs on every push/PR to `main` and `dev`: regression suites, metadata
  validation, then `./gradlew :patches:buildAndroid generatePatchesList` with
  Java 21 (Temurin). The `.mpp` + `patches-list.json` + `patches-bundle.json`
  land in the workflow artifact `gphotos-ultimate-mpp`.
- **Release** fires on push to the same branches, waits for the CI check run on
  the *same SHA* (a red build can never release), then semantic-release computes
  the version, rebuilds, attaches `patches-<version>.mpp`, publishes
  `SHA256SUMS`, and attests provenance.
- **Ad-hoc build without releasing:** *Actions → Build Patches (manual)*
  (`build.yml`), pick a ref, get an artifact.

Local trigger of the same task graph (any machine with the toolchain):

```bash
GITHUB_ACTOR=<github-username> GITHUB_TOKEN=<token> \
  ./gradlew --no-daemon :patches:buildAndroid generatePatchesList
ls -l patches/build/libs/*.mpp
```

`settings.gradle.kts` reads the registry credentials from `GITHUB_ACTOR` /
`GITHUB_TOKEN` environment variables **before** the `-Pgpr.user`/`-Pgpr.key`
properties. Prefer the env vars: a `-P` flag puts the token in the process list
and in `--info` log lines.

---

## Tier 2 — Colab factory

### What was verified on the host (colab-cli 0.8.0)

Findings that shaped the scripts — re-check after CLI upgrades:

- `colab run` takes **`.py` scripts only**. Notebooks are executed by a
  different verb: `colab exec -s <session> -f nb.ipynb`, which runs every code
  cell and writes `build_factory_output.ipynb` next to the input.
- A fresh CPU VM: Python 3.13, x86_64, 2 vCPU, 12 GB RAM, 226 GB disk, **root**,
  `apt-get` available, **OpenJDK 21 preinstalled** at
  `/usr/lib/jvm/java-21-openjdk-amd64`, **no Android SDK** (`ANDROID_HOME`
  unset). The notebook installs `platforms;android-35` + build-tools (~600 MB)
  on first run; later runs skip it.
- **Colab-only build bug, fixed in the notebook:** the VM's JVM prints a cgroup
  warning to **stdout** (`[warning][os,container] Cgroup memory controller path
  at '/sys/fs/cgroup' …`). AGP parses that stdout to build `jmod`'s
  `--module-version` argument, so `:extensions:shared:library:compileReleaseJavaWithJavac`
  fails (`jmod` exits 2). The notebook sets
  `JAVA_TOOL_OPTIONS="-Xlog:os+container=off"` in the build environment —
  honoured by the `java` launcher *and* by JNI tools like `jmod`. Verified on a
  Colab VM: without it, `BUILD FAILED in 4m 02s`; with it, `BUILD SUCCESSFUL`.
  `JDK_JAVA_OPTIONS` is **not** sufficient (`jmod` does not honour it).
- `--env K=V` on `colab exec` injects variables into the remote kernel — this is
  how the token and run parameters travel; nothing is hardcoded.
- `colab exec` fails with `RuntimeError: Connection was lost` occasionally
  (websocket drop), even though the VM and kernel are fine. `run_nightly.sh`
  retries once after `colab restart-kernel`. Longer cells must keep printing
  output — the exec idle-watchdog (default 30 s, the wrapper sets 900 s) kills
  silent cells. The notebook streams Gradle/sdkmanager output for this reason.
  Transient CLI failures are not limited to exec — even `colab exec --help` has
  been observed failing once on this VPS — so the wrapper's capability probe
  retries before it concludes the CLI cannot run notebooks.
- **`colab exec`'s exit code describes the transport, not the notebook**: a run
  whose cells raised still exited `0`. Never gate a pipeline on that code alone.
- After a cell raises, `colab exec` still runs the *remaining* cells, so the
  notebook re-asserts its inputs at the top of every downstream cell (`fail()`
  with a clear marker) and the wrapper gates on the `FACTORY-RESULT: OK` /
  `FACTORY-RESULT: FAIL` markers in the **streamed stdout** — not in the executed
  `.ipynb`, whose cell sources contain those strings by definition.
- Repo is **public** (`mjyoke1111/gphotos-ultimate`); a read-scoped `GITHUB_TOKEN` is still required for GitHub Packages (`MorpheApp/registry`) or `--upload-release`.
- GPU/TPU shapes are pointless here (JVM build), cost more compute units, and
  are not requested. Account balance visible via `colab usage`.
- Colab *secrets panel* (`google.colab.userdata`) exists on CLI-driven kernels
  too; the notebook tries it first, then falls back to the `GITHUB_TOKEN` env
  var, then fails loudly.

### Run it

One-shot / nightly (from the repo root):

```bash
scripts/colab/run_nightly.sh                       # build main, pull artifacts, verify sha256
scripts/colab/run_nightly.sh --ref dev             # build the prerelease channel
scripts/colab/run_nightly.sh --upload-release      # also attach to a `nightly-<date>-<sha>` prerelease
scripts/colab/run_nightly.sh --keep-session        # debug: keep the VM, `colab url -s <session>`
```

What the wrapper does, in order: resolves the token → `colab new` →
`colab exec -f build_factory.ipynb --env …` (retry once on connection loss) →
asserts the streamed output ends with `FACTORY-RESULT: OK` and contains no
`FACTORY-RESULT: FAIL` marker → `colab download`s the artifacts → verifies
`sha256sum -c` locally → `colab stop`. Artifacts land in
`dist/nightly/<utc-ts>-<ref>/` (gitignored):

- `patches-<version>.mpp` — the bundle
- `SHA256SUMS.txt` — checksums, verified before the script reports success
- `manifest.json` — repo, ref, commit, version, sizes, sha256, run id
- `executed-build_factory.ipynb` — the full run log with cell outputs

If the CLI is missing or a build without notebook support is detected, the
wrapper prints the exact manual commands and exits 0 with a TODO — it never
fakes a successful run.

Notebook cells are idempotent: re-running reuses the clone (fetch + hard reset
+ `git clean -fdx`), the JDK, and the SDK, so a retry never mixes bytes from a
previous build into the artifact.

---

## Token handling

| Use | Token | Scope |
|---|---|---|
| Actions (ci/release/build) | ephemeral `GITHUB_TOKEN` | automatic, contents read + write in release |
| Colab factory / local build | personal access token, `GITHUB_TOKEN` env var or a Colab secret named `GITHUB_TOKEN` | fine-grained: **Contents: Read** (clone + GitHub Packages); **Contents: Read/Write** only for `--upload-release` |
| GitHub Packages registry (`MorpheApp/registry`) | same token, passed via `GITHUB_ACTOR`/`GITHUB_TOKEN` env | packages read |

Rules the scripts enforce or rely on:

- The token is never hardcoded, never written to a file, never printed. Output
  is scrubbed of the raw token and its base64 forms before printing
  (`redact()` in the notebook).
- Git credentials travel as a per-command `-c http.https://github.com/.extraheader=…`
  flag, so nothing lands in `.git/config` or the remote URL; the notebook fails
  the run if git ever persists the header.
- Token file lookup (`run_nightly.sh --token-file`, default `~/.dsh/.env`):
  expects one line `GITHUB_TOKEN=…`. The file is read, never echoed.
- If a token leaks: revoke it in GitHub settings, rotate, and re-run.

---

## Verifying a build artifact

```bash
cd dist/nightly/<run-dir>            # or the Actions artifact download
sha256sum -c SHA256SUMS.txt          # 1. byte-for-byte match
python3 - <<'PY'                     # 2. version stamp matches what you asked for
import json, sys
EXPECTED = sys.argv[1] if len(sys.argv) > 1 else None
m = json.load(open("manifest.json"))
b = json.load(open("patches-bundle.json"))
print("built   :", m["version"], "from", m["repo"], "@", m["commit"])
print("bundle  :", b.get("version"), "(what Morphe Manager advertises)")
if EXPECTED:
    assert m["version"] == EXPECTED, f"manifest says {m['version']}, expected {EXPECTED}"
PY
unzip -l patches-<version>.mpp | head   # 3. sanity: bundle layout, see below
```

A healthy bundle is a zip/jar with `META-INF/`, the patch classes under
`app/morphe/`, and — the part that actually patches the app — the extension dex
`extensions/shared.mpe` (a full build is ~270 entries, ~4 MB). A `.mpp` without
`.mpe` is a broken artifact even if the build reported success.

Cross-check the stamp against the source of truth: `gradle.properties:version`
at the built commit, and `patches-bundle.json` (what Morphe Manager reads).

**Manager install test** (real device or emulator, before trusting any build):

1. Open Morphe Manager → select Google Photos → import the `.mpp` bundle → patch.
2. Install the patched APK and confirm Google Photos behaves **exactly like
   stock** on a fresh install (the stock-first contract).
3. Sign in; confirm the Pixel-identity spoof plumbing works (original-quality
   backup shows 0 bytes quota).
4. Open Morphe Settings: every Ultimate section reads **OFF** by default.
5. Flip one live toggle (e.g. **Full-Speed Background Network** or a **Comfort & Cleanup** declutter switch) and confirm it applies immediately without re-patching.

The full pre-merge checklist lives in `docs/RELEASING.md`.

---

## Tier 3 — local VPS dev loop

This host (Ubuntu 24.04, ARM64) has OpenJDK 17 (`/usr/lib/jvm/java-17-openjdk-arm64`)
and **no Android SDK** (`sdkmanager`/`adb` absent). Two honest constraints:

- CI is pinned to **Java 21**; CI is the only tier whose output is trusted for
  release. Keep local builds for edit-check loops.
- On ARM64, SDK component availability (aapt2 and friends) is spottier than
  x86_64. If a full local build is needed, install the SDK and prefer
  `sdkmanager --sdk_root=$HOME/android-sdk "platforms;android-35"`. When a local
  full build is impractical, use the Colab tier — it is the supported heavy path.

Quick edit checks that need no SDK (same as CI's first job):

```bash
sh tests/security/run.sh
sh tests/fixes/run.sh
sh tests/ultimate/run.sh
```

---

## Known limits / not automated yet

- No GitHub Actions cron for the nightly yet — it is triggered manually via
  `run_nightly.sh`. Adding a schedule is a one-line `schedule` entry once wanted.
- Colab-tier artifacts are unsigned and un-attested; treat them as build
  evidence, never as release candidates.
- The Colab free-tier VM is 2 vCPU. Measured on a cold VM (nothing cached, full
  SDK download, cold Gradle dependency resolution): ~6 minutes end to end —
  ~2 min SDK + ~5 min `gradlew` (302 s wall, includes regression suites) — at
  ~4.8 compute-units/hour. A `--high-mem` CPU shape exists
  (`colab new --high-mem`, Pro entitlement) if builds grow.
- The account has a cap on concurrent Colab assignments; if `colab new` fails
  with an assignment/quota error, clear stale VMs (`colab sessions`,
  `colab stop -s <name>`) before retrying. The wrapper now surfaces the CLI's own
  error text instead of swallowing it.
- `colab run` cannot execute notebooks; the wrapper's `colab exec` path is the
  supported automation surface for this repo.

# Opt-in live VSCO verification

The existing Patch health workflow remains offline and scheduled. **VSCO live
feature tests** is separately dispatched, read-only, and restricted to reviewed
`main`/`dev` code. It uses the same signer/CLI pins, private fixture validation,
stock launch, and exact all-selected patch checks before enabling network access
on a fresh hosted emulator. The workflow never uploads APKs, app data, media,
UI dumps, raw ADB output, cookies, or credentials. No release or issue-writing
permissions and no AI API are used. A live result is initially advisory for
maintenance; it does not create repair PRs or claim a confirmed regression.

## Maintainer setup

1. Create a dedicated VSCO test account using the service's normal sign-up flow
   and an email/password login. Do not use a personal account, store payment
   information, or bypass login verification or service limitations. Create an
   image post and a video post containing only your own or authorized test media.
   Use a unique caption on each for test identification. A 24+ character random
   password using letters and digits is supported by the UI-input adapter. Never
   paste the password into a PR, issue, chat, command line, or repository file.
2. Create a new GitHub Actions environment `patch-health-live` restricted to
   `main` and `dev` only (no tags), with owner approval if desired. Do not make
   its secrets repository-wide. Set `MORPHE_CLI_SHA256` and `VSCO_SIGNER_SHA256`
   environment variables to the same independently verified pins used by
   `patch-health`. Set `APK_FIXTURES_TOKEN` to a separate fine-grained read-only
   Contents token for the private fixture repository. Do not widen the existing
   fixture token or ordinary CI permissions.
3. Add environment secrets `VSCO_LIVE_EMAIL`, `VSCO_LIVE_PASSWORD`,
   `VSCO_LIVE_CONFIG` and `VSCO_LIVE_LOGIN_UI`. The last two are JSON strings
   (examples below). Keep both in the protected environment, not in the repo.
   The runtime receives the credentials only in the live UI step, sends them
   into normal login fields using ADB stdin, and never prints raw output. Email
   and password characters outside the documented adapter's safe alphabet are
   blocked, not altered. Account verification/CAPTCHA/SSO screens are blocked;
   do not bypass them. Rotate/revoke the test credentials if no longer needed.
4. Calibrate the UI selectors on the exact supported app version using a
   dedicated emulator or device with test accounts only. Use Android SDK
   `uiautomator dump` locally to inspect `text`, `content-desc`, and `resource-id`
   values; remove the temporary XML afterward. Do not upload the hierarchy.
   The values below are placeholders/examples, not a claim about actual VSCO
   login labels. `owner_only` must identify a genuinely logged-in, own-profile
   control (for example an observed edit-profile action), not a public profile
   control. The username must be visible as exact text on that profile. The
   login fields must be Android editable fields, and the password field must be
   marked as a password. Use exact observed values, not broad substring matches.
5. Obtain the expected bytes using a known-good, independently checked download
   from each of your test posts. Hash the **downloaded output**, not your upload
   before VSCO transcodes it (Windows PowerShell: `Get-FileHash -Algorithm SHA256
   <file>`; Linux: `sha256sum <file>`). A video whose remux differs byte-for-byte
   between runs will be blocked by this initial strict comparator; use a stable
   test video or calibrate a media-aware comparator before weakening the check.
6. Once this workflow exists on the default branch, open Actions → VSCO live
   feature tests → Run workflow, select `dev`, and check the authorization
   input. GitHub only exposes manual workflows that exist on the default branch.
   The offline Patch health workflow remains available independently. Start with
   manual runs; do not enable a live schedule until the login, scoped folder
   picker, service permissions and stable media baselines have been validated.

### `VSCO_LIVE_CONFIG` example

```json
{
  "version": "508",
  "username": "your-test-account",
  "profile": {
    "url": "https://vsco.co/your-test-account/gallery",
    "owner_only": {"attribute": "text", "value": "OBSERVED_OWNER_ONLY_CONTROL"}
  },
  "image": {
    "url": "https://vsco.co/your-test-account/media/IMAGE_POST_ID",
    "evidence": {"attribute": "text", "value": "UNIQUE_OBSERVED_IMAGE_CAPTION"},
    "sha256": "REPLACE_WITH_64_HEX_DIGITS"
  },
  "video": {
    "url": "https://vsco.co/your-test-account/media/VIDEO_POST_ID",
    "evidence": {"attribute": "text", "value": "UNIQUE_OBSERVED_VIDEO_CAPTION"},
    "sha256": "REPLACE_WITH_64_HEX_DIGITS"
  }
}
```

### `VSCO_LIVE_LOGIN_UI` example

```json
{
  "entry": {"attribute": "text", "value": "OBSERVED_SIGN_IN_ENTRY"},
  "email": {"attribute": "resource-id", "value": "OBSERVED_EMAIL_FIELD_ID"},
  "continue": null,
  "password": {"attribute": "resource-id", "value": "OBSERVED_PASSWORD_FIELD_ID"},
  "submit": {"attribute": "text", "value": "OBSERVED_SIGN_IN_BUTTON"}
}
```

Set `entry` to `null` if the login form is already visible. Set `continue` to
an observed exact selector if the version uses a separate email-first screen.
No selectors are guessed from obfuscated bytecode. Login is attempted once per
run; unexpected screens, ambiguities, failures and challenges are blocked.

## What is verified

- The authorized **supported** fixture was patched and launched offline before
  live testing. The emulator starts with clean state and verified app version.
- Authentication is established only after the owned profile deep link shows
  both the expected username and configured owner-only UI evidence. A public
  profile alone is not sufficient. This tests deep-link navigation, not a full
  walkthrough of the discovery feed.
- The two owned media deep links must show the expected exact UI evidence and
  a unique enabled injected download control. The first long press opens
  Android's folder picker and scopes the grant to `Download/Rov3rLiveProbe`.
  The picker uses fixed Android UI labels; its exact behavior on the hosted
  image must be calibrated with the first live run. No broad storage grant.
- A successful download must create a new file in the dedicated folder (or
  one username subfolder) whose SHA-256 matches the known-good output on two
  successive observations. The file is hashed on the emulator, not copied to
  the host. No media or URLs leave the test runner. A blocked image stops the
  video check rather than interacting with an uncertain UI state.
- Missing UI evidence, login challenges, network/transcode failures, and an
  unexpected file are blocked rather than reported as patch regressions.
  Fixed statuses are printed; no screenshots, hierarchy, APKs, session state,
  or credentials are saved as artifacts. Cleanup discards the entire emulator.

The same runner can be used locally without exposing a password to GitHub:
use a dedicated, verified patched emulator already signed into the test
account, manually grant the designated folder, and run:

```sh
python3 -B .github/patch-health/live_features.py --serial emulator-5554 \
  --config /private/path/live-config.json --authorized-test-account
```

## Analytics observations (experimental, isolated network only)

`live_analytics.py` is a separate local calibration helper, not yet a hosted
analytics verifier. The normal hosted emulator uses shared host networking,
so observing traffic on that runner's general interface is not adequate
attribution. Do not capture personal-device traffic or use a TLS interception
proxy. On an exclusively test-emulator-owned interface, with `tshark` installed
from a trusted package source and the minimum capture permissions, the helper
counts only explicitly allowlisted TLS ClientHello server-name matches. It
writes no packet capture, never decrypts TLS, and never logs payloads, tokens,
HTTP headers or DNS histories. Use vendor endpoints independently established
for the tested version, plus a non-analytics positive-control endpoint. Use
three **disjoint** lists of exact lowercase DNS names: `usage_analytics`,
`marketing_attribution`, `control`. No wildcard or guessed domain suffixes.

Run the same normal test-account navigation sequence during each capture, with
the verified stock app twice and all-selected patched app twice, on clean
emulator sessions. Use the same version, endpoint config and duration:

```sh
python3 -B .github/patch-health/live_analytics.py observe \
  --interface YOUR_ISOLATED_INTERFACE --endpoints /private/path/endpoints.json \
  --version 508 --mode stock --round 1 --seconds 90 \
  --authorized-isolated-network > /private/path/stock-1.json
# Repeat for stock round 2, patched rounds 1 and 2.
python3 -B .github/patch-health/live_analytics.py compare \
  /private/path/stock-1.json /private/path/stock-2.json \
  /private/path/patched-1.json /private/path/patched-2.json
```

Only fixed class counters, version, capture length and config hash are retained.
Both stock rounds must demonstrate positive contacts to each target group and
all four rounds must show positive control contacts. Otherwise the result is
blocked. A repeated patched contact is observable metadata; no repeated contact
is only `contacts-not-observed`, **not proof that analytics events were blocked**.
QUIC, encrypted ClientHello, cached or reused connections, background traffic,
and changes in SDK routing may make this evidence incomplete. Actual event
transmission/delivery needs a separately authorized, trustworthy observation
mechanism beyond TLS destination metadata. Do not intercept or decrypt account
traffic or publish analytics data. Hosted isolation, calibrated endpoint coverage,
and an actual positive/negative live baseline remain prerequisites before any
scheduled analytics regression claim.

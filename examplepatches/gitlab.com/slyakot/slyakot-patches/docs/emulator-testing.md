# Emulator test brief

Template for handing a StrawDroid check to a low-cost tester with `delegate_task`
(rules: [AGENTS.md](../AGENTS.md) section 7). Fill in every `<...>`, delete the
checks that do not apply, and send everything below the line as the `task`.

Before sending: start StrawDroid, install the patched APK, get `hostId` and `deviceId`
from `device_list`, and release the device from the lead thread. Never commit a filled-in
copy, because the device ID is a private address.

---

Test an Android app on an emulator and report what you actually see. This is a test-only
job: do not change repository files, build, commit, push, install or uninstall anything,
and do not start or stop the emulator.

**Device:** call the T3 tool `device_open` with hostId `<hostId>` and deviceId
`<deviceId>`. It returns a bound `agent-device` command. Use it for every launch, tap,
scroll, snapshot and saved screenshot. Never drive the device with adb, ssh or scripts. If
`device_open` is unavailable, or a command returns `DEVICE_IN_USE`, stop and say so.

**App:** `<package>` (`<app name>`), already installed.
**Starting state:** `<for example: fresh install, or level 7 unfinished>`

**Keep it cheap:** navigate with text snapshots. Take a screenshot only when the text
snapshot cannot answer the question (game boards, colours, layout). Do not print full
logs. Stop after about `<40>` device actions, even if unfinished.

**Screenshots:** save only in `<absolute path to dist/<app>/<test name>/>`.

**Checks.** PASS means the expected result happened, FAIL means it did not. Otherwise use
COULD NOT TEST. Give the exact text or observation as evidence, plus the screenshot path.

| # | Do | Expected |
| --- | --- | --- |
| 1 | Launch the app fresh | `<home screen shows ...; no crash>` |
| 2 | `<Open the patched screen>` | `<exact text or state>` |
| 3 | `<Use the patched feature>` | `<what changes>` |
| 4 | `<Check something that must be absent>` | `<not shown>` |
| 5 | Relaunch the app | `<setting or progress persists>` |
| 6 | Look for ads, promos and update prompts | None shown |
| 7 | Look for overlap, clipping or unreadable text | None (text close to an edge but fully readable is not clipping) |
| 8 | Restore any setting you changed | `<original value>` |

**Finish with:** how many screenshots you took, whether you could see the images directly,
anything you were unsure about, and any state you left behind. Never guess: if you could
not observe something, say so. Do not send any file or its contents to any website or
online service. Then run the bound `agent-device close`, followed by `device_close` without
shutdown. Keep the report under 400 words.

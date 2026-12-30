# Credits & Attribution

X Enhanced is a derivative distribution of **Piko**, built on the work of its authors and
contributors. We are grateful for their effort and preserve their license and notices.

## Upstream project

| Project | Author | Link | License |
|---------|--------|------|---------|
| **Piko** | crimera and contributors | <https://github.com/crimera/piko> | GNU GPL-3.0 |
| **Morphe Patcher / Morphe Patches** | MorpheApp | <https://github.com/MorpheApp> | GNU GPL-3.0 |

### What comes from Piko

- The patch implementations under `patches/` and extension code under `extensions/`
- The patch bundle structure, settings DSL integration, and resource overlays
- The original `LICENSE` (GPL-3.0) and `NOTICE` files, retained verbatim

### What X Enhanced changes

- Adds `12.48.1–12.51.0-prod.01` NewX compatibility targets (`versionCode 312510001`, `minSdk 32`)
- Strips leftover upstream Instagram and legacy pre-NewX Twitter modules so the bundle ships cleanly as **X Enhanced (79 patches)**
- Adds instant scroll-ahead auto-translation (`+30 / -4`), unified mixed-language batching on Google (`clients5` anti-429 POST) & Bing Edge, `Pre-translate before showing` (`450 ms` hold), zero-flash Post Detail, `Application.onCreate` TLS/cache warm-up, video captions & nested sub-quotes, `113+` searchable languages, bilingual mode, and 10 providers
- Adds Post Filter v3, custom/lossless/GIF/HLS/`.m4a` media downloads, root Mount & standalone Clone (`com.twitter.android.xenhanced`), in-app SHA-256 updater (`App updates`), biometric App Lock, opt-in withheld bypass relay, and `ScribesWorker` telemetry blocking
- Adds build/verification tooling, 4-mode Morphe Patcher verification, and automated semantic-release CI

## License compliance

X Enhanced is distributed under the **GNU General Public License v3.0** (or later). The full
license text is in [`LICENSE`](LICENSE). The upstream attribution notice is in [`NOTICE`](NOTICE)
and must be retained in all distributions.

## Trademarks

X, Twitter, and the X logo are trademarks of X Corp. This project is an independent community
project and is not affiliated with, endorsed by, or sponsored by X Corp. or the Piko maintainers.

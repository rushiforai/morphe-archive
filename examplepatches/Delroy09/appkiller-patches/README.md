# AppKiller Patches

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=Delroy09%2Fappkiller-patches)

An independent collection of [Morphe](https://morphe.software/) patches for App Killer
(`com.killapps.closeapps.closerunningapps`), targeting versions `1.0.63` and `1.0.66`.

## Patches

- **Strip all ads** — disables ad initialization and loading, hides ad containers, suppresses the
  feedback/rating prompts and cross-promotion, and shortens the splash's ad/consent wait.
- **Remove tracking & force offline** — strips ad/telemetry permissions and SDK components,
  disables tracking initializers, returns a zeroed advertising ID, and enforces offline operation.
- **Dark mode & Material You** — offers Android 12+ dynamic colors or an AMOLED dark theme.

The dark theme patch has a `themeMode` option:

| Choice | Value |
| --- | --- |
| Material You (Dynamic) | `material_you` |
| AMOLED Dark | `amoled` |

## Add to Morphe

Use the badge above, or add this repository as a source in Morphe Manager:

`https://github.com/Delroy09/appkiller-patches`

## Notice

This repository provides patch definitions; it does not provide or redistribute the App Killer
application. Use patches only with software you are entitled to use, and check applicable laws
and the software's terms before modifying or redistributing anything. Compatibility may vary by
app version and device. This notice is informational and is not legal advice or a guarantee of
legal compliance.

## License

The original code in this repository is licensed under the
[GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for project attribution and
additional notices. This license does not grant rights to the App Killer application, its branding,
or third-party components.

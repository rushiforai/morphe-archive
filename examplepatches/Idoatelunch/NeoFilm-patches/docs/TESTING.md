# FilmCraft v1.3.0 testing

Target: NeoFilm 1.6.5 (build 52).

| Check | Result |
|---|---|
| Patch compilation | Passed |
| Android API 26 check | Passed |
| Color Lab and Analog host tests | Passed |
| Exercised features on Samsung Galaxy A35 5G | Passed (device owner reported) |
| 50% Analog default and reset | Passed (device owner reported) |
| Same-key in-place upgrade and data preservation | Passed (device owner reported) |
| Exact final candidate clean installation | Passed (device owner reported) |
| Purchase and Restore Purchases behavior | Not fully verified |
| Other devices and performance measurements | Not fully verified |

[CI results for the candidate tested by the maintainer](https://github.com/Idoatelunch/NeoFilm-patches/actions/runs/46162943221). The history rewrite preserved the source tree. [CI after history rewrite](https://github.com/Idoatelunch/NeoFilm-patches/actions/runs/46166186448) also passed, including private catalog validation.

Compilation and host tests do not establish runtime compatibility. NeoFilm 1.6.6 is not supported by this release.

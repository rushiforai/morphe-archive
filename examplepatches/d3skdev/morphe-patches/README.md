# My Morphe patches

Personal [Morphe](https://morphe.software) patches for several apps. This bundle contains **only these patches**.
Use it next to other patch sources (for example Piko for X) in Morphe Manager.

## Add to Morphe Manager

<a href="https://morphe.software/add-source?github=d3skdev/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add `https://github.com/d3skdev/morphe-patches` under patch sources.
To combine with another source (e.g. Piko) enable expert mode, select patches from both, and choose
"Proceed anyway" at the multiple-bundles prompt.

## Patches

### X (`com.twitter.android`), latest supported version: 12.53.0-prod.01

| Patch | What it does |
|---|---|
| Disable video loop | Pauses videos at the end instead of repeating them, without auto-advancing, and shows the play button. GIFs keep looping. |
| Screen timeout when video stops | Lets the system screen timeout turn the screen off when no video is playing, instead of keeping it awake. |
| Show view count | Shows the view count below timeline posts and comments, where X replaces it with the Grok or Dislike button. |

Each patch can be switched on or off in X under **Settings → My Patches**.

## Development

- Repo layout: one folder per app: `patches/src/main/kotlin/app/mypatches/patches/<app>/` and the
  matching extension module `extensions/<app>/` (`extendWith("extensions/<app>.mpe")`).
- Build: `./gradlew buildAndroid` → `patches/build/libs/patches-*.mpp`.
- Work on `dev`, use semantic commits (`feat:`, `fix:`, `chore:`). `release.yml` publishes pre-releases
  from `dev` and releases from `main`, and updates `patches-bundle.json`, `patches-list.json` and `CHANGELOG.md`.
  Don't edit those generated files by hand.

## License

GNU General Public License v3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
Built from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

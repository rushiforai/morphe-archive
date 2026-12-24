# Muse glasses patches

Morphe patches for the Meta AI app (Muse from Meta, `com.facebook.aura`). They make the
glasses-connect setup flow available from India by making the app report the glasses feature as
NOT_SET_UP and by reporting the country as "us".

## Patches

- **Force glasses connect as offered** - Makes the glasses feature report NOT_SET_UP instead of
  hidden or unavailable, so the setup flow can be started outside the US beta.
- **Force country as US** - Replaces the SIM/network country resolver with "us" so region-gated
  features do not see an unsupported country.

## How to use

Add this repo as a patch source in Morphe Manager (Sources, add
`https://github.com/sanketkheni01/morphe-muse-patches`), or open
https://morphe.software/add-source?github=sanketkheni01/morphe-muse-patches and confirm in
Morphe Manager. Then select the Meta AI app and apply the patches.

You can also download the `.mpp` bundle from the latest GitHub release and add it in
Morphe Manager as a local source.

## Building locally

- `./gradlew buildAndroid`
- The built patches file is `patches/build/libs/patches-*.mpp`.

## License

GPLv3. See [LICENSE](LICENSE).

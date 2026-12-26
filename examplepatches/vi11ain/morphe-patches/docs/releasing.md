# Releases

## First release

1. Publish [vi11ain/morphe-patches](https://github.com/vi11ain/morphe-patches) as a public repository with `main` as the default branch. Keep the initial `feat:` commit so semantic-release can select v1.0.0.
2. Open **Actions → Release → Run workflow**, select **main** and run it once. The workflow needs permission to push release commits and create GitHub releases. It uses the built-in GitHub token.
3. Check that the [latest release](https://github.com/vi11ain/morphe-patches/releases/latest) contains the versioned MPP. Confirm that `patches-bundle.json` points to that asset and that its version matches `patches-list.json`. The empty descriptor in the initial commit is intentional. The workflow fills it after publishing the asset.
4. Test the README button in Morphe Manager. Check the app version, eight available patches and eight defaults.
5. Open [Community Patches](https://morphe-patches.software/#apps), choose **Submit a bundle** and enter `https://github.com/vi11ain/morphe-patches`. Email and notes are optional.

### Suggested submission note

> vi11ain Patches supports Moovit 5.207.1.1819 (com.tranzmate). Eight patches cover Places autocomplete, Android location, MicroG-RE maps, privacy, rating prompts, local Moovit+ UI, signature spoofing and branding. The repository publishes an MPP with a bundle descriptor and patch catalog.

## Later releases

Run the workflow manually or set the Actions repository variable `ENABLE_RELEASES` to `true` for automatic releases on eligible pushes. Use conventional commits such as `fix:` and `feat:`. The workflow updates the changelog, version, generated catalog and documentation. It syncs main into dev after a successful main build.

The optional dev-to-main PR workflow needs **Allow GitHub Actions to create and approve pull requests** in repository Actions settings. Signing is optional. See [the upstream template](https://github.com/MorpheApp/morphe-patches-template) for signing setup. Never commit a private signing key.

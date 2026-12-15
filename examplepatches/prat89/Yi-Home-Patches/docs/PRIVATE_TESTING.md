# Private stable release testing

Before changing repository visibility, test the signed stable release on a supported Android device.

1. Download the [signed stable release v0.2.0](https://github.com/prat89/Yi-Home-Patches/releases/tag/v0.2.0) while logged into GitHub, and test local import in Morphe Manager.
2. For remote testing, use a Manager version with GitHub access-token support (verified in source for 2.11.1-dev.2). Create a separate fine-grained GitHub token limited to this repository, with Contents: read-only and a short expiration. Add it under Settings / Access tokens / GitHub. Never include tokens in exports or logs. If the Manager does not accept the token, continue with local import rather than granting a broader token.
3. In Sources / + / Remote, try the repository URL `https://github.com/prat89/Yi-Home-Patches` with Pre-release patches off. If needed, test the explicit stable metadata URL: `https://raw.githubusercontent.com/prat89/Yi-Home-Patches/main/patches-bundle.json`. Private authentication may still fail; this was observed with the development release and is not yet resolved.
4. Confirm the bundle name, icon, version 0.2.0, 14 patches, four categories, exact compatibility and expected signing key. Do not accept a different signing key without investigating.
5. Test patching the exact supported original app with the default selection and opt-in features, following [the release gate](RELEASE_TEST_CHECKLIST.md).
6. For subsequent development releases, verify the remote source can update without losing selections and options. Revoke the test token when it is no longer needed.

A public release does not require a GitHub token. The standard repository URL and Add to Morphe link are intended for use after the stable release is available. Do not publish private logs, account details, camera feeds or tokens.

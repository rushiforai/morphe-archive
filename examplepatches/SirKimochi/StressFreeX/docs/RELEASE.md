# Public release checklist

This package is a publication candidate, not a published release.

1. Complete device tests for all three individual and combined selections, including one clean stock APK patched with Piko + Stress Free X together.
2. Confirm the name, logo, license, and GitHub repository owner/name. Create a public repository.
3. Prefer the official Morphe patch template and standard semantic-release workflow for automated future releases: https://github.com/MorpheApp/morphe-patches-template . Port the source into its patches project, match the tested patcher API version, and use its generated metadata and release files. Do not mix manual releases with a semantic-release workflow.
4. If using the supplied offline-built artifact instead, use the provided metadata generator to produce metadata for the actual repository and uploaded release. Upload the exact .mpp as a GitHub release asset tagged v1.0.2. Then run `python tools/release_metadata.py OWNER/REPO build/StressFreeX-v1.0.2.mpp` in the source root. Commit the generated patches-bundle.json and patches-list.json at the repository root. Confirm the release asset URL is accessible and metadata is valid.
5. Verify that adding the GitHub repository URL as a Morphe remote source loads the three patches, including on a second device. Verify that badge and count patches can be individually toggled.
6. Visit https://morphe-patches.software/ and select Submit a bundle. Enter the public repository URL and optional notes, then submit the CAPTCHA form.
7. Only release original source and patch artifacts; never distribute modified or original X APKs, personal account screenshots, tokens, or signing keys.

The logo should be named patches-bundle.png in the repository root. Repository publication and Morphe indexing require a confirmed owner/repository URL and live verification. No account action has been performed.

The approved bundle icon is the sleeping-cat artwork in `patches-bundle.png`. Do not regenerate or overwrite it during builds.

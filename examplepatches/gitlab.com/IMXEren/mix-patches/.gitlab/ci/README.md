# GitLab CI toolchain

GitLab uses a prepared Ubuntu image for MR verification and releases. It contains the mise tools and Android SDK defined in `mise.toml`, so ordinary builds don't have to install them. Gradle and npm keep their own caches.

## Changing the toolchain

If you change `mise.toml`, `Toolchain.Dockerfile`, or `MISE_VERSION` in `mise.yml`, regenerate the image pin from the repository root:

```sh
python .gitlab/ci/update-toolchain-pin.py
```

Include the generated `toolchain-image.yml` with your changes. The script runs locally and doesn't build an image or contact the registry. Renovate regenerates the pin in the same commit as its toolchain update.

An MR that changes the toolchain builds or reuses a candidate image. Source-only updates to the MR reuse that candidate.

The pin is merged with the toolchain changes. On `dev` or `main`, CI reuses the production image for that key if it exists, or builds it from the merged checkout if it doesn't. Candidate and production images share a key, but they're kept in separate registry repositories. CI never promotes or retags a candidate as a production image, and you don't have to update the pin again.

If CI reports a stale pin, regenerate it and push the updated file. If an older MR's candidate image has expired, rerun the pipeline rather than just the verification job so CI can rebuild the image first.

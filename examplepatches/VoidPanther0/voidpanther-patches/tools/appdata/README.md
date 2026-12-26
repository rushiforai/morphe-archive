# appdata

One YAML file per app, named `<key>.yml`. It mirrors the app's Kotlin
fingerprints so `tools/fingerprints.py` and `tools/verify.py` can check them
independently.

```yaml
package: com.example.app
appName: Example App
version: "1.2.3"
pinnedVersions: []          # or a list of exact versions
extracted: apks/extracted/example

fingerprints:
  - name: ShowAdsFingerprint
    method: shouldShowAds
    returnType: Z
    parameters: []          # omit to leave arity unconstrained
    strings:
      - showBannerAds
    requireBody: true
    note: >-
      Why this fingerprint is unique.

# Optional: literals each fingerprint depends on.
literals:
  - "Lcom/example/Ads;"
```

Rules:

- Keep this file in sync with the Kotlin `Fingerprints.kt`.
- `strings` is an AND over substring containment against the method's
  `const-string` values.
- `accessFlags` is exact int equality, not a mask. Prefer not pinning it.
- Escape a literal `$` in YAML as data, not as a Kotlin template.
- Never put secrets or APK contents here.

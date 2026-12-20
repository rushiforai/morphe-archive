## Summary

<!-- Briefly describe what this PR adds, fixes, or changes. -->

## Target App & Version(s)

- **App / Package:** <!-- e.g., Chess (`com.chess`) or Universal -->
- **Tested Version(s):** <!-- e.g., `4.10.38-googleplay` (APKM) -->
- **Related Issue:** <!-- Closes #123 (if applicable) -->

## Verification

- [ ] `python3 tools/audit.py` prints `audit: clean`
- [ ] `./gradlew spotlessCheck` passes (copyright headers verified)
- [ ] `./gradlew :patches:buildAndroid` compiles without errors
- [ ] Validated with Morphe Desktop CLI (`list-patches` / `patch`)
- [ ] Tested live on an Android device (specify Standard / Root Mount below)

<!-- Share brief test notes or relevant logcat / CLI output here. -->

## Code Origin & License

- [ ] I wrote this contribution myself (or properly credited GPL-3.0 compatible sources in `NOTICE` and `spotless/header-exempt.txt`)
- [ ] I agree that this contribution is licensed under the **GNU General Public License v3.0** with the Additional Terms in [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE)

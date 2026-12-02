# Security policy

## Reporting a problem

Please do not open a public issue for security problems (for example, a leaked signing key, a patch applying to the wrong build, or text leaking out of password or incognito fields). Report them privately via the repository's **Security → Report a vulnerability** form:
<https://github.com/muhib-karim/Rambler-Bangla/security/advisories/new>.

## Scope

- The Morphe patch suite, Android extensions, standalone patcher, and CI workflows in this repository.
- Official `patches-*.mpp` bundles and maintainer-signed Release APKs (certificate SHA-256 `679cfdec6cef6ab17a9778cde4d3bbf3b8ccfe6ae2380d3da11679aae01e2e78`) verified via `SHA256SUMS.txt` on GitHub Releases.
- Password, PIN, OTP, and incognito input fields (`EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING` / password variations) are required to pass through untouched with zero dictation-stats, history, `@mention`, or Auto-Learn recording. Any path where conversion or learning runs inside one is treated as a high-severity security bug.

Unofficial repacks or APKs signed by unknown keys are out of scope.

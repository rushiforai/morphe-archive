# Security policy

## Supported versions

Only the latest release (and `main`) receives fixes.

## Reporting a vulnerability

Please **don't open a public issue** for security problems (for example token handling in the r/all sign-in,
or anything that could leak account data).

Report privately through **Security → Advisories → Report a vulnerability** on GitHub, or contact the
maintainer (`nullfieldloop`) directly. You should get a reply within a week.

## Scope notes

- r/all sign-in uses Reddit's installed-app OAuth flow; tokens stay on the device in the app's private storage.
- Never attach APKs, `.apkm`/`.xapk` files, keystores or tokens to issues or pull requests.

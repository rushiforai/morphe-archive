# Disclaimer

**For learning and experimentation only.** This is a personal project, not a product or a
service, and these patches are experiments: incomplete, unsupported, and likely to break when
an app updates. They exist to study how Android apps are built and how their bytecode and
resources can be changed for interoperability and private study of software I already have
the right to run. Do not redistribute patched apps.

**AI disclosure.** This repository is also an experiment in AI-assisted reverse engineering:
how well a large-language-model coding agent can carry an end-to-end workflow. Most of the
patch code, extension code, fingerprint analysis, documentation and test reports here were
produced with AI assistance — decompiling a stock app, locating and re-resolving
fingerprints, writing the patches and extension code, building the `.mpp`, applying it with
Morphe, installing the result on a physical phone connected over `adb` (a Pixel 9 on
Android 17 in the runs recorded here), and checking the behaviour on the device. A human
chooses what to patch and reviews the result, but AI output can be wrong, incomplete or
overconfident. Treat every claim in this repository as something to verify yourself, not as
a guarantee.

**Use at your own risk.** Re-signing an app changes its certificate: it can break logins,
Play Integrity, purchases and server-side features, invalidate warranties, and violate an
app's terms of service. Back up your data first. Only patch apps you have the right to use;
what is lawful depends on where you live, and you are responsible for your own use. Nothing
here is intended to encourage piracy or to deny developers their revenue.

**No warranty.** The patches are provided "as is", without warranty of any kind, express or
implied. The authors and contributors are not liable for any damage, data loss, account
restriction or other consequence arising from their use.

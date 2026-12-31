# Contributing

Build and run the tests in README.md. Reproduce an issue using generated
images and an authorized device. Keep APKs, patch outputs, keys, provider
responses and network traces outside commits. Include the exact provider
and host versions, focused changes, evidence and remaining uncertainties.
Follow SECURITY.md for private findings.

Use native Morphe patch definitions in patches/ and injected Java in
extensions/extension/. New providers need a documented permission basis,
fixed destination, an explicit consent path, no automatic fallback, bounded
I/O and failure tests. A disabled feature must not introduce a background
request or additional permission. Keep APK-specific claims narrow and mark
untested targets experimental. Preserve source notices and include licence
and source information for every embedded dependency.

Update STATUS.md, CHANGELOG.md, documentation and the generated catalogue.
For a new build change the Gradle version and the stable manifest timestamp
in patches/build.gradle.kts together. Test two clean builds and compare hashes.
Do not publish a feed or release until manual device verification and review.

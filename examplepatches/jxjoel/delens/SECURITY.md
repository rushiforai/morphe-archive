# Security

Starting with v1.0.1, official releases use embedded Morphe signatures.
Check the signing fingerprint `2276 b684 c192 8653` when trusting the source.
Version 1.0.0 was unsigned. The bundle signature does not authenticate
the input APK or replace your own Android signing key.

If you find a bypass, stop using the affected path. Report it privately
to the maintainer of your distribution through a verified channel, such
as GitHub private vulnerability reporting when enabled. This project has no public security mailbox. Include the build digest, Android
version, selected patches, synthetic reproduction and observed destinations.
Do not attach original images, APKs, credentials, active search URLs, packet
payloads, persistent device IDs or signing material.

Treat changes to component export status, intent handling, URI access, TLS,
destination matching, logging, R8 retention, dependencies and release signing
as security-sensitive. Regression-test failed and interrupted requests.
Never disable certificate verification or Android signature enforcement.

# Security policy

**Please do not open a public issue for a security problem.** Report it privately: open the **Security** tab of this
repository and choose **Report a vulnerability**. Include what you found and how to reproduce it.

Reports are acknowledged within 7 days. Only the latest release receives fixes.

Releases are built by GitHub Actions from the code of this repository, and signed. Morphe refuses a release that was changed
afterwards. The public key is [morphe-signing.pub](morphe-signing.pub).

In scope: the patches, the code they add to the app, and the way releases are built. Problems in YouTube Music or in
Morphe itself should be reported to their own projects.

# Startup compatibility verification

The third-party startup compatibility component (`PairIpCompatibilityPatch.kt`) is an unnamed Morphe internal patch scoped to `com.zerodev.neofilm` across targeted NeoFilm versions (`1.6.5` build `52`, `1.6.6` build `53`, and `1.7.1` build `55` in both stable and candidate). Its attribution is recorded in [NOTICE](../NOTICE).

The reported device tests and CI results are summarized in [TESTING.md](TESTING.md). The maintainer reports a passing clean-install test of the historical `1.6.5` baseline candidate. For the released v1.4.0, the maintainer reported successful personal-device testing on 1.6.5 and 1.6.6 and a working 1.7.1 implementation after UI compatibility fixes; individual startup and feature checks were not separately logged. The maintainer confirms permission for public distribution. The underlying permission record has not been independently reviewed. See [release checklist](RELEASE_READINESS.md).

This component does not unlock paid features or modify Play Billing / RevenueCat purchase handling.

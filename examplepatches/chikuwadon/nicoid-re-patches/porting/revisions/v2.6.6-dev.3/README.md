# 2.6.6-dev.3

Rebuild the two cache and version changes directly from the pinned public
2.6.5 payload using the dev.2 recipe. Apply the additional host-only change
to LegacyGoogleServicesKt on both JVM and DEX 038. No dependency updates.

On stock 6.49 with Patcher 2.10.0-dev.2 the second remove returned false
after the owning set was updated. Require successful removal from the owner,
then remove any stale direct entry and assert absence. Keep the checks for
missing descriptors, duplicate destinations and reference counts.

The host JVM transform is specific to the locked class layout. The Android
transform reassembles the complete host DEX and checks every decoded class.
When updating the parent, regenerate the transforms from the reviewed Kotlin
source and recheck the stock APK on both host families.

Run from the repository root with the cache directory in CACHE:

    python3 -B porting/patcher-compat/ci/published_base.py --candidate 2.6.6-dev.3 --cache "$CACHE"

For private QA supply the original APK to canary.py with --stock. The public
fixture alone did not exercise SDK helper relocation.

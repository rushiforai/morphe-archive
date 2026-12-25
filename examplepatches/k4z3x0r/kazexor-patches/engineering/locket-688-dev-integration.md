# Locket 688 dev integration

This change targets the archived, publisher-associated Locket 2.6.2 build 688 for ARM64. The camera zoom stops and widget image styling entries target build 688 explicitly. The 49 source entries include 47 recommended entries. The user-facing zoom switch defaults off.

Changes include configurable camera zoom stops, widget image styling and photo frames, media Studio improvements, and local PIN, cache, JPEG and notification fixes. Current and historical attribution is in [Locket provenance](../docs/LOCKET_PROVENANCE.md). The [legacy matrix](locket-688-legacy-113.csv) tracks feature scope and verification separately.

Local JVM and static checks are supplemental evidence. Gradle, Morphe validation and physical device results must be obtained for the exact published bundle. The APK files are not stored in Git.

CI for initial commit `4509fe12` failed to compile the photo reel because the Android Java compile surface returns `Buffer` from `position(int)`. The follow-up separates positioning and byte writes and preserves the caller's position. Local JVM tests cover both interleaved and contiguous plane writes. This result does not verify the Android bundle or encoder hardware.

The follow-up compile passed the Java failure point. Release then exposed three outdated Kotlin assertions for the old declaration and feature-ID counts. The updated checks still enforce name uniqueness and a one-to-one match between Java and Kotlin feature IDs. The source contains 49 public declarations and 50 feature IDs, including non-public controls.

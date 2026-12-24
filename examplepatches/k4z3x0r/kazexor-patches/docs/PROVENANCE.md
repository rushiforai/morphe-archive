# KazeXor Patches — Provenance Ledger (Superseded Pointer)

The standard catalog has 211 entries, including 79 for Zalo 26.12.01. The [14 Lab selections](../engineering/zalo-901-preview/README.md) reuse existing project modules. The [registry](provenance-registry.json) records their implementation sites and shared dependencies.

> 2026-12-20 · See [component notices](MORPHE_NOTICES.md) and the [Locket review](LOCKET_PROVENANCE.md) for the current scope. Earlier assessments do not establish release clearance.

> **Notice:** This legacy 8-app provenance summary has been superseded by the comprehensive, CI-enforced provenance audit and machine-readable registry:
> - [`docs/PROVENANCE_AUDIT.md`](PROVENANCE_AUDIT.md)
> - [`docs/LICENSE_COMPLIANCE.md`](LICENSE_COMPLIANCE.md)
> - [`docs/REMEDIATION_REPORT.md`](REMEDIATION_REPORT.md)
> - [`docs/PATCH_INVENTORY.md`](PATCH_INVENTORY.md)
> - [`docs/UPSTREAM.md`](UPSTREAM.md)
> - [`docs/provenance-registry.json`](provenance-registry.json)

The development catalog contains 85 patches for three applications. Google Photos (17), Locket Widget (42), Zalo (26).
Quarantined Photos and Zalo launcher edits include manifest logic attributed to https://github.com/Nezumi-2711/morphe-patches (GPL-3.0). See the [217 file credits](provenance-registry.json).

Google Photos — [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches), [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)

Netflix — [semicoloncolonel/mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches), [ajstrick81/morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)

 The [current Locket registry](../engineering/2026-12-20-locket-current-lineage.md) retains code from RyuuseiAkira under GPLv3.

## Historical Locket attribution (2026-12-19)

Earlier KazeXor Locket releases drew on work from
https://github.com/toidicakhia/morphe-app-patches (Copyright (C) 2026 toidicakhia)
and https://github.com/RyuuseiAkira/locket-patches (Copyright (C) 2026 RyuuseiAkira).
KazeXor contributors modified the Locket implementation. This revision restores historical credits
and permits upstream names in source notices. Earlier downloads are unchanged. Prior claims of complete independence should
not be relied on. The scope of reuse in individual releases remains under review.
See the upstream notices, the GNU GPL in LICENSE and the historical record at
https://github.com/k4z3x0r/kazexor-patches/commit/262b1a14.
[Locket review and dated changes](LOCKET_PROVENANCE.md).

Zalo · 2026-12-20
-----------------

KazeXor credits https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f
as an intermediate source for DriveBackupMicroGPatch.kt and ZaloMicroGSupport.java
from zeldrisho/morphe-patches, and for the Java port of LiquidGlassView.java
from QWEA0/Liquid-Glass-Android (MIT, Copyright (c) 2025-2026 pandadog).

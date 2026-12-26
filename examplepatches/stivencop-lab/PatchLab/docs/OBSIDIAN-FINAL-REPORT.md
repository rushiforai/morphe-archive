# PatchLab — Obsidian Advanced Edition: Final Delivery Report

- **Date:** 2026-12-06T03:48:34.345991Z
- **Target:** `md.obsidian` `1.15.1` (`versionCode=404`, `minSdk=23`, `targetSdk=36`)
- **XAPK SHA-256:** `f9731112d5feac4ae0fe5b8b00526ff8953f1c28c7cb226f5caaec8eccdd3533`
- **Original Certificate SHA-256:** `f6eec988e36eed4e9165b5b4bf2083ec1b1cf26611fabb01db4d4aa75735d999`
- **Built MPP Bundle:** `patches-0.16.0-obsidian.mpp` (`1,278,990` bytes, SHA-256 `c93fe6c9cccf2cc397dd4507cba39f63cd406dc144b525ab9b125de852f21287`)
- **Patched APK (Test Artifact, Not Publicly Distributed):** `obsidian_1.15.1_patched.apk` (`13,404,880` bytes, SHA-256 `ca563e8b07f9db6f4615f759db6c9dd3071aa3ab6d0cf95b89f79fdc5f0664d3`)
- **Patches Delivered:** **56 Obsidian patches** (1 Core + 55 selectable candidates, 45 enabled by default, 11 opt-in/experimental) + 40 untouched existing PatchLab patches = **96 total patches**.
- **Verification:** 8/8 JS Unit+Security+10K RAG tests PASS · 5/5 Java AES-256-GCM Crypto & Path-Traversal tests PASS · 9/9 `ExtensionSmaliCheckKt` PASS · 12/13 Live Limrun Android 15 E2E tests PASS (0 crashes, 0 JS errors, +15ms cold-start median).
- **Infrastructure Cleanup:** Limrun active project instances = **0**; Colab session `patchlab-obsidian` released upon completion; full backups verified on authorized Drive folder `1Ovb9l-6dzKATNylU-UggCiQ-JOIVvPHr`.

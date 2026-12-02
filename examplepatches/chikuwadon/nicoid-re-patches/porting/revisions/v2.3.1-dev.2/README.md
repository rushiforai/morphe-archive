# v2.3.1-dev.2 hotfix

Includes the Cast sender return-type fix from dev.1 and APK content compatibility.

The known stock v6.49 full SHA-256 remains the fast path. For alternative ZIP containers, compare the canonical SHA-256 of the 1510 non-signature files against the reference derived from the verified stock APK (17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce). Canonical records are sorted ASCII name, tab, uncompressed length, tab, lower-case content SHA-256, newline. Both central and sequential ZIP views must agree; reject duplicate names, invalid paths, nonempty directory entries, added or changed payloads, excessive sizes. Standard JAR signing records and empty directory entries are excluded from the content fingerprint, not from the local/central consistency check. Existing three entry hashes and class inventory/prune safeguards remain unchanged. This verifies payload identity, not signer authenticity.

Local test: original and re-compressed/reordered APK accepted; signature-record removal accepted by content guard; modified non-signature metadata, new payload and duplicate class entry rejected. Patcher 2.7.0 original and repacked APK succeeded, Patcher 2.5.0 SAFE/FULL and 2.6.0 FAST/SAFE original succeeded. Real-device verification pending. The actual reporter's APK was not supplied.

PR #190 remains closed, semantic-release 25.0.9 retained, dev lockfile validation passed in preceding CI. No release/tag modification. Independent local test MPP generated from the reviewed v2.3.0 host classes, recompiling the changed Java class and D8; clean CI builds separately from source.

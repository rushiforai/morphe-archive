# Verify the input file outside the patcher, and check only claims inside it

Morphe Manager gives a patch no access to the raw APK file, so a patch cannot prove where its input came from. We
therefore split trust in two. Outside the patcher, `tools/phase1 preflight` (and the owner's on-device `sha256sum`)
checks the exact SHA-256 of the actual file and verifies its v1 and v2 signatures with apksig against the one pinned
release signer. Inside the patcher, the `entry` patch only checks what it can see: package, version name and code,
the one claimed v2 certificate, SDK levels, component sets, launcher target and exact resource and code sites, and
aborts the whole output on any mismatch. After patching, the independent audit (`tools/audit verify`) checks the
actual output, and `tools/phase1 signed` checks the Manager output's signature before installation.

## Considered Options

- Trusting Manager's version filter or the claimed signer as proof of origin: rejected, because a file can keep
  every claim and still be tampered with. The external hash and signature checks reject such a file; the patch does not
  claim to notice it.
- Using private Manager or Patcher APIs to read the raw file: rejected; no private API workarounds.

## Consequences

- External verification of the selected file is mandatory. If provenance cannot be established, stop.
- The Manager output is signed by the Manager's local key, so trust in signature permissions moves to that key.
  The first fingerprint the owner records is trust on first use, not proof of Manager identity.

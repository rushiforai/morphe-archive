# v2.6.3 release source

The approved stable candidate is reproduced from the public, hash-pinned v2.6.2 MPP through the complete dev.1–dev.9 cumulative source chain. The device-reviewed dev.9 MPP is promoted by changing only the manifest version and the app version display. The outer Manager DEX remains API 26 / DEX 038 and the other payloads are preserved.

- Public v2.6.2 base SHA-256: 18094909059a124aa9300ac52cf8079b94f8024337b7fbb8c1b59f5f7baa5cfd
- Approved dev.9 SHA-256: 4a74ce0b93d61b96dcf6fa0c0e83d507f1704e7fd645855e0adbc91907aec079
- Stable v2.6.3 SHA-256: 1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69

Use the version-specific preparation script with the reviewed source. For local reproduction from the exact dev.9 MPP, the same release script accepts `--base-dev9`; CI always begins with the public source chain. The existing Morphe feed stays at its previous version until the verified stable asset is published. No existing release asset is replaced.

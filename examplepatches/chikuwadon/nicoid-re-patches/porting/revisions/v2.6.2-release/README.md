# v2.6.2 release source
Reconstruct the device-tested dev.10 cumulative overlay against the published v2.6.1 MPP using the pinned toolchain.
The stable candidate differs from dev.10 only in version metadata and the application version display.
The outer Manager DEX targets API 26 (DEX 038); embedded payload DEX files retain their previous format.

- Base SHA-256: dc93be4ee4562886a41cc256eb482ece869b0099dbae184781d5788555f2adfd
- dev.10 SHA-256: 5f0e5e92b7c8ec520303cfa490237ecf83b1c947dbe394f06869705044718c39
- Overlay ZIP SHA-256: c2ad45b4c672db3596261277b85fa512f481e10201440024fbdd7d29bdaf0142
- Stable MPP SHA-256: 18094909059a124aa9300ac52cf8079b94f8024337b7fbb8c1b59f5f7baa5cfd

Use the version-specific preparation script. The active feed stays at v2.6.1 until publication and asset verification succeed.

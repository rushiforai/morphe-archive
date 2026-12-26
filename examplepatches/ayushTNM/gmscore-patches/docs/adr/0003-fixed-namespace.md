# Use one fixed `app.revanced` namespace

All renamed identities come from one internal `Namespace` object with base `app.revanced` (package
`app.revanced.android.gms`, account types `app.revanced` and `app.revanced.work`, process `app.revanced.unstable`,
and the authority, permission, group and tree maps). The source values and expected counts of the supported releases
live separately in `core/Release.kt` and `dex/CodeSites.kt`. The namespace is fixed because the Morphe YouTube and Music clients already expect
`app.revanced.android.gms`; a configurable namespace would multiply the identities that must be reviewed and could not
be audited as one exact map. MicroG-RE is evidence for the mapping, not its source of truth.

## Considered Options

- A patch option for the namespace: rejected; the bundle has no options.
- Relaxed matching: rejected; a new release is re-pinned and re-inventoried explicitly. [ADR 0012](0012-several-versions.md)
  later allowed more than one release, each matched exactly.

## Consequences

- The standard user-variant asset (`org.microg.gms`) is not supported: it shares the version code but has different
  components and still collides.
- Any other microG build using the same namespace, such as MicroG-RE, collides with this one. A differently signed
  build cannot update MicroG-RE, which must never be replaced by this one.

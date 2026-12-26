# Zalo 261202903 — personal Maps credential, source-only

The existing opt-in **Personal Maps SDK Credential** writes one
application-level metadata value. The stock manifest inventory for the
pinned `26.12.02` ARM64 APK shows one `<application>` and an application
`com.google.android.geo.API_KEY` declaration. The DEX index lists
`com.google.android.gms.maps.MapView` in `classes2.dex`. This establishes
the packaging surface, not successful tiles or credential acceptance.

This selection no longer pulls in the shared experimental Lab or its
other dependencies. The manifest change addresses only direct application
metadata, leaves component metadata and permissions alone, and rejects
duplicate Maps credential entries. With no selection the original
manifest remains untouched.

The fixture uses synthetic data only. Device QA requires the owner's
Android-restricted Maps credential and an authorized test app identity.
Do not save or log the key in engineering evidence. A valid-looking key
does not guarantee SDK authorization; this is not a fix for the MicroG
bridge and does not change app signing, location permissions or access
controls. This is a source-only candidate; no MPP or device test.

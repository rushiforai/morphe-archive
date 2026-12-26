# microG Patches

An unofficial Morphe patch bundle for one release of standard microG Services. The goal is a companion for Morphe
YouTube and Music that can coexist with stock Google Play services.

## Language

**Standard input**:
The official APK of a microG Services version in `core/Version.kt`, now 0.3.18 and 0.3.19, with exactly the SHA-256
listed there. The patch is meant for no other file. The external checks accept only these bytes; the patch itself sees only claims, so it rejects any file whose claims or
exact sites differ but cannot tell a changed copy that keeps them.
_Avoid_: base APK, stock APK, original app

**Claimed signer**:
The certificate named in an APK's signing records, read without checking the signature. Inside the patcher this is
all that can be inspected, so it is never proof of origin.
_Avoid_: signature check, verified certificate

**Verified signer**:
The certificate whose signature over the actual file has been checked by apksig outside the patcher.
_Avoid_: claimed signer, trusted signer

**Selectable patch**:
A named choice in the bundle, distinct from an internal step. A selection includes the patches it requires.
_Avoid_: option, sub-patch

**Selection**:
What a user turns on: `base` is **microG companion** alone, `full` adds **Accounts in YouTube and YouTube Music**.
_Avoid_: build variant, device profile

**Trusted client**:
An app signed with the companion's own key that names YouTube or YouTube Music as its original package.
_Avoid_: spoofed app, whitelisted app

**Login ticket**:
A one-time token that only the companion can create, needed to open its login screen from outside its settings.
_Avoid_: session, account token

**Change list**:
`changes.txt` in the inventory of a microG version, the reviewed text of every difference between the official APK and the patched one.
_Avoid_: map, ledger, diff

**Isolation**:
The structural change that gives the patched app its own package, account types, authorities, permissions,
processes and code identities in the `app.revanced` namespace, so that it does not claim stock Google identities.
It is not a claim about runtime behavior or account safety.
_Avoid_: sandboxing, privacy protection, coexistence

**Companion**:
The locally patched microG Services app, distinct from both stock Google Play services and MicroG-RE.
_Avoid_: MicroG-RE, client

**Client discovery**:
A client's ability to find the intended companion component. Finding it does not establish that the service works
or that the client may see an account.
_Avoid_: compatibility, login

**Account visibility**:
Whether a particular recipient can discover an account in a given profile. It is distinct from permission to use
that account.
_Avoid_: sign-in, authorization

**Launch**:
Opening the patched app's own Settings screen from the launcher or with an explicit component start.
_Avoid_: run, start-up test

**Manager output**:
The APK that Morphe Manager writes after patching and signing with its local key, retrieved without installing it.
_Avoid_: patched APK, JVM output, release

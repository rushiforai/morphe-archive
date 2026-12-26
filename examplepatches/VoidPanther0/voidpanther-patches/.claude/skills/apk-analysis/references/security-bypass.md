# Security Bypass Notes

Risks and mechanisms for re-sign auth headers, `X-Android-Cert`, Digital Asset
Links and PairIP license/VM checks. Treat every finding as a mechanism to
verify in the target, not a universal bypass.

## Re-signing risks
- Re-signing with a different certificate breaks `X-Android-Cert` validation
  and any check bound to the original signing key.
- Digital Asset Links verification can fail when the signing certificate
  changes.
- PairIP `com.pairip.*` license checks can be bound to the original signing
  key; re-signing may cause license failure or VM-level checks to trip.

## `X-Android-Cert` header
- The header carries the original signing certificate SHA-1 (not SHA-256).
- Inspecting it: find the code that computes/sets the header value and record
  the deciding method.
- A client-side header check can be patched at that site (`returnEarly` or by
  rewriting the constant), but only after confirming the check is local.
- Keep SHA-1 (header) and SHA-256 (compatibility `signatures`) distinct; never
  mix the two.

## Digital Asset Links
- Verify whether the app fetches `/.well-known/assetlinks.json` or embeds
  `chao_link_statement.json`; the entry's certificate fingerprint must match
  the signing key.
- Patch the local comparison or update the expected fingerprint constant only
  when the check is client-side.

## PairIP license / VM checks
- PairIP uses VM-level and native license validation bound to the signing key.
- Record the deciding method, native entry points and evidence before
  proposing a patch.
- Use a `FILL` comment with one line to mark a deliberate hole; never leave a
  TODO or an unverified stub.

## Feasibility rule
- Classify the mechanism before patching: local check vs server verdict vs
  native guard. Server-side entitlements cannot be unlocked by a client patch.
- Placeholder policy: `com.example.app` only; never hardcode real third-party
  package names or include app-specific patches.

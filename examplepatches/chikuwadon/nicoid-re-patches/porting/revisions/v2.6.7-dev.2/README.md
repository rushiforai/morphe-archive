# v2.6.7-dev.2 verification-only candidate

The only binary build input is the exact public v2.6.6 MPP. Reconstruct the
previous approved dev.1 source checkpoint with its existing raw pin
(`7b26951cd43520a5e3b02950127e5868842675fd6735a3619634d6ba6f49e145`),
apply only the new reviewed type/asset owners, then compress the final
candidate once. No preceding private MPP retrieval or publication.
Both Material loaders and the independent resource expectation are verified
even when the active material payload is unchanged.

The current-only regression compares actual previous and new binary code
and runs against the finished final MPP. Existing product regressions and
Morphe full compatibility remain in the generic current-build workflow.
Do not publish without explicit approval.

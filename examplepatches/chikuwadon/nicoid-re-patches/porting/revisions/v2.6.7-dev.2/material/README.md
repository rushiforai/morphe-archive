# Material loader input contract

Both Morphe JVM/Manager Material extension loaders validate exact decompressed payload size, SHA-256 and EOF. Previous version-specific constant patches needed hand-maintained hashes in executable Python, and a change in the volatile payload could leave the two loaders inconsistent.

## Trusted inputs, not generated output approval

The baseline in material-lock.json is from the independently stock-applied and CI-verified 2.6.7-dev.1 candidate, SHA-256 9b8d708429ae87dd4d43778995b367ad0e76e8f803328042bdd14e11c18f25dd at dev ee70633b00483bbf14a8b4c9a1dbeeed908cb490. The candidate's fully reproduced raw archive was also pinned by its historical source contract. Dev.2 has no reviewed Material payload change at the time of this lock: expected.slider/stable repeat the independently known approved values. A different generated asset must fail until an independently reviewed source/input reconstruction and exact expected pair have been recorded in the lock. Neither the editor nor the verifier generates or updates that expectation. This prevents computed hashes from authenticating their own arbitrary generated input.

transition-dev1.json is the regression witness for the historical v2.6.6 to 2.6.7-dev.1 Material update. Baseline came from the published 2.6.6 MPP SHA-256 e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063; expected volatile payload is the previously fixed/reviewed actual dev.1 payload. The historical scripts and release assets are not modified.

## Operation

- Exact JSON schema, duplicate-key rejection, strict positive integer sizes/counts, strict lower-case digest strings.
- Validate baseline and expected candidate resource bytes against independent locks; validate DEX magic/format, length, checksum/signature. Stable payload is immutable and the two payload roles are not interchangeable.
- JVM loader's real get() constant pool and three conditional loads must select the same exact stable/volatile size, path and digest pair. Unexpected type, field identity or branch fails closed. Manager's selector verifies actual labels by reference, rather than constant offset assumptions. The relevant original loader code has its own independently pinned identity.
- If volatile bytes are unchanged, verify the JVM and selected actual Manager owner and return without editing either loader or root DEX.
- Otherwise modify only the pair derived from verified candidate bytes. Reverse proof for JVM and Manager, actual 038 DEX overlay, complete class census unchanged outside the loader owner, then exact emitted owner check. Existing caller-owned root edits (e.g. registry) survive.
- verify_candidate checks the final archive independently, inversely mapping the candidate loader pair to the reviewed parent owner hashes while preserving strict candidate material checks. It requires no prior private MPP file and does not permit mixing an old JVM loader with a new Manager loader.

Use pin_material / pins from the active generic source recipe and verify_candidate from the active candidate verifier. Future changes to the expected volatile input are lock-data changes, not hand-maintained code edits. A new compiler layout or changed loader code requires explicit review; unknown branch layout is not guessed. No new CI job, private cache/artifact or external dependency.

## Evidence

Offline rejection unit tests passed (5 suites). Actual baseline/dev.1 transition proof rejects modified/incorrect resources, unrelated JVM owner mutation, wrong constant type, wrong Manager resource/sha, mixed host loaders and an unapproved baseline. The tested registry-staged root was reconstructed from the separately verified dev.1 root by inversely replacing the one Material owner. The new editor produced exactly the approved complete Manager root bytes and JVM class bytes, not just matching selected constants.

Local exact transition 2.084 s (one run, includes full root round-trip census); unchanged verification-only 0.309 s, one selected Manager owner disassembly, no rewrite. These are editor micro-stage times, not hosted workflow or application performance. Final dev.2 build/apply/CI/device measurements are separate.

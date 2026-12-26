# Change code only at reviewed exact sites, never by global replacement

**Partly superseded.** [ADR 0009](0009-same-key-clients.md) brought sign-in back, so the login-off map below is history, and
[ADR 0010](0010-change-list.md) replaced the audit with its own maps. The rule in the title still holds.

The bytecode step edits only sites listed in the reviewed inventory (`sites.json` per version, Ledger v1, with the
reasons in `inventory/routing.md`). Each site is keyed by DEX, class, member, kind and locator and is either a
`rename` to its `Namespace` target or a `keep`. A blind replacement of `com.google.android.gms` would also rewrite
stock-identity probes and third-party library contracts (Chromium, ML Kit), so every literal is classified by what
its consumer does. Before any write, `isolateCode` counts every required site and unit in a fixed order and then
compares whole-method fingerprints; any drift aborts with `MG1 stage=dex` and no output. The independent audit
(G1) then compares the whole output against the same decisions without using the production maps.

Beyond identity renames the bytecode step applies only these fixed maps, each with frozen input and output tokens:

- **Split site** (ruling resources-5): one `const-string "app.revanced.android.gms"` inserted before
  `GcmInGmsService.updateGroupsWithAccount` instruction 141, because one register feeds both a stock-identity
  consumer (AuthManager, kept) and a self-routing intent (renamed).
- **Five route deltas** (Decision 16): the Location History and LOCATION_SHARING continuations finish instead of
  starting; account-settings `intent:` links are consumed; a failed self-directed VIEW start ends the request without
  the old retry; and links whose data matches the own AppInvite, reCAPTCHA and FIDO hybrid filters are consumed on
  both VIEW arms.
- **Login-off** (Decision 17): two authenticator producer arms return the standard cancellation error
  (`errorCode` 4, `errorMessage` `Canceled`) instead of a LoginActivity prompt, and LoginActivity becomes an inert
  Activity that selects a canceled result and finishes (seven mapped bodies and one added `onNewIntent`, A8). A8 is
  added because a later intent delivered to a surviving `singleTask` instance arrives through `onNewIntent`, which
  the class did not override; without it that delivery would bypass the canceled result. The producer return reuses
  the shape of MicroG-RE 7.6.2's synchronous error Bundles and its `4, "Canceled"` meaning, not its login flow.
- **Payment W**: one existing Payment failure warning logs only the fixed text `Failed to acquire OAuth token`, without
  the account name or the throwable.
- **GCM lookup stop**: one GCM identifier lookup stops silently when its own account acquisition throws
  `android.accounts.OperationCanceledException`, through one added synthetic method `lookupIdentifierOrStop` (G) that
  copies the lookup path, so the shared client and the read-state path stay unchanged. G is added because only a
  typed catch at the lookup's own acquisition attributes the exception exactly, without changing an existing
  prototype, the shared client or a profiled member. This departs from MicroG-RE 7.6.2, which keeps upstream's
  retry, read-state and nullable-header logic here; MicroG-RE is no precedent for the stop.

Both added methods are proven the same way as the edits: their exact tokens are frozen in `inventory/routing.md`
(login-off-v1 and r046), `isolateCode` requires each to be absent on the input (G2 cases `a8-present` and
`gcm-g-present` fail with `dex/site-count 0/1`), D tests and the independent G1 audit require their exact presence
and placement in the output, and the reviewed L evidence covers the lifecycle (A8) and the paired whole-entry
comparison (G).

Relocated edited classes move to a Patcher-generated DEX; the audit proves references, counts and the baseline
profile carry-over (every profiled class and method conserved) for that placement.

## Considered Options

- Global string replacement or a regex over all DEX: rejected for the reason above.
- For the GCM stop: a catch around K1 [36,37) only (it cannot attribute downstream throws), in-place edits of A/R
  (their typed return cannot carry the private stop signal), changing A's prototype (signature drift), a null
  sentinel (null already leads to an additional warning) and edits of the shared client C (they would change the
  read-state path).
- For W: keeping MicroG-RE's message with the account name. This project departs from MicroG-RE 7.6.2 only in that
  warning's payload.
- For login-off: MicroG-RE's login flow, logging, response invocation, task removal or Back sequence, and any
  further added method beyond A8.

## Consequences

- A new release cannot reuse these maps. It must be re-pinned and re-inventoried, with fingerprints, counts and the
  routing decisions reviewed again.
- Restoring either location continuation, the login flow, or anything the maps cut requires a new explicit decision
  (for login, a separate design and a privacy decision by Ayush).
- W's fixed warning can newly appear where an earlier silent failure now reaches it.
- The GCM stop gives less precise stack attribution on that path (G has no line information, also in crash and ANR
  captures), can lose a notification and its later recovery, and skips the downstream work; ordinary network errors
  still retry. Sensitive diagnostics reached before the stop are retained (debug and warning lines with the account
  name). Completion is faster than the old retries, and binding, vendor and unsampled platform behavior and remote
  effects are unknown: its platform evidence is sampled, not universal.

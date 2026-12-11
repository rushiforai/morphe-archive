# Bergfex case study

These are application-specific findings, not universal match criteria.

The supplied bergfex/Ski inputs identify as `com.bergfex.mobile.android`:
- 4.7.1 / code 333 / minimum SDK 24.
- 4.13.0 / code 358 / minimum SDK 32.

An original/modified 4.7.1 comparison found 29,601 shared classes, widespread
Smob changes, six added `bin/ghost` classes, and a `libyrf.so` application hook.
The clean license-to-Pro mapper itself was unchanged in that reference. Copying
the modified APK's diff was therefore neither minimal nor a reliable explanation
of its reported unlock. None of those additions were reused.

In 4.7.1, `Lln/u;->invoke(Object)` is a dedicated mapper returning the `Lpn/a;`
enum's Free, Lifetime, or Subscription fields. `Lln/v;` uses it in the mapped
status flow; the Boolean Pro state derives from status not being Free.

In 4.13.0, the matching `Lyk7;->invoke(Object)` is a merged R8 dispatcher with
many unrelated callbacks. Its status mapping is discriminator case 1 and returns
`Lc1b;` fields. `Lim7;` constructs that discriminator and exposes the mapped flow.
Replacing the whole dispatcher would corrupt JSON configuration, preference
handling, and other callback types. The safer development mutation redirects only
the Free and Lifetime static field loads to the existing Subscription field,
preserving each destination register and every other instruction/case.

An exact package/version/code allowlist and one structural match are required.
The two original class descriptors differ and are not hardcoded by the patch.
The runnable output check is `scripts/check_premium_patch.py` in the private
project; it checks the whole mapper body against the two intended substitutions,
the retained class inventory, unchanged enum, and absence of the reference hook.

In 4.20.0 / code 468 (minimum SDK 29), R8 obfuscated the enum fields: `Lp3d;->a/b/c`
are Free, Lifetime, Subscription, with the real names kept only as `<clinit>`
string constants. The mapper is a dedicated `Lt3d;->c(Lkk8;Lp3d;)Lp3d;`
(`resolve(License, ProStatus)ProStatus`), not a merged dispatcher. The patch
selects a version-specific structural fingerprint and resolves the status field
names through the enum `<clinit>` strings; the mutation is unchanged (redirect
the Free and Lifetime loads to Subscription). 4.20.0 is experimental until
device-validated.

The initial private v1.0.0 release supported 4.7.1 only. On October 8, 2026,
the user independently reported successful device tests of 4.7.1 and 4.13.0.
They requested replacing v1.1.0 with 4.13.0-only, non-experimental support and
dropping 4.7.1. Future releases containing experimental targets must be prereleases,
not Latest. Do not infer genuine server entitlement from these local feature tests.

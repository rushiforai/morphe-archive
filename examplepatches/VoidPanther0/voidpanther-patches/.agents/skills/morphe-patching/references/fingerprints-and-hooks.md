# Fingerprints and Hooks

## Stable fingerprint traits (never obfuscated names)
- **String constants**: unique UI text, SDK identifiers, error messages.
  Match exact strings or substrings with narrow `rg` queries.
- **Method calls**: prefer boolean-returning gate methods, e.g.
  `Lcom/example/Bridge;->isEnabled(Landroid/content/Context;)Z`.
- **Field types**: `I`, `Z`, `Ljava/lang/String;`, `[B` - type descriptors
  survive renaming better than field names.
- **Interface loads**: `invoke-interface` on a stable interface type.
- **Return type + parameters**: combined descriptors like
  `(Landroid/content/Context;)Z` survive renaming.

## Fingerprint collection pattern
1. From `targets.md`, pull the deciding method descriptor.
2. Verify with `rg -n` on decompiled smali that the signature matches.
3. Record: class descriptor, method name, parameter types, return type,
   registering interface (if any), and any strings/opcodes used as filters.
4. Add to `Fingerprints.kt` as a `<Behavior>Fingerprint` entry.

## Hook patterns (Morphe 2.9.0+)
Verify exact signatures in `docs/4_apis.md` before coding.
- `returnEarly(index)` - replace the method body with a constant return.
- `returnLate(index)` - append a return value at the end of the method.
- `addInstructions(index, "const/4 v0, 0x1")` - inject before a target
  instruction; use temporary registers `t0`, `t1`, ...
- Change instruction indexes last-to-first when multiple edits are applied.
- `finalize { ... }` - reverse-order cleanup hook, run after all patches.

## Compatibility constants
- `minSdk` per `AppTarget` from recon manifest values - never null or omitted.
- `compatiblePackages` - non-empty list of exact package/version entries,
  validated per release.
- `compatibleWith(...)` is mandatory for every app-specific patch.

## Placeholder policy
Use `com.example.app` only. Never hardcode third-party app package names.

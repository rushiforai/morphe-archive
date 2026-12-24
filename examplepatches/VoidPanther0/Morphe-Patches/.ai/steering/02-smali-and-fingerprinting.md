# Smali and Fingerprinting

Dalvik bytecode is the real target. Java from JADX is a map; smali is the ground.

## Dalvik basics

- Registers are `v0`, `v1`, ... and parameters are `p0`, `p1`, ...
  `p0` is `this` in an instance method.
- A type descriptor: `I` int, `Z` boolean, `V` void, `Ljava/lang/String;` object,
  `[I` int array.
- A method descriptor: `Lcom/example/Foo;->bar(Ljava/lang/String;I)Z`.

A method:

```smali
.method public final shouldShow(Ljava/lang/String;I)Z
    .registers 5

    iget-object v0, p0, Lcom/example/Ads;->loader:Lcom/example/AdLoader;

    const-string v1, "banner"

    invoke-virtual { v0, v1 }, Lcom/example/AdLoader;->has(Ljava/lang/String;)Z
    move-result v2

    if-eqz v2, :skip
    const/4 v2, 0x1
    return v2

    :skip
    const/4 v2, 0x0
    return v2
.end method
```

Reads to recognise:

| Instruction | Meaning |
|---|---|
| `invoke-virtual`, `invoke-static`, `invoke-interface` | Method call |
| `iget`, `iput`, `sget`, `sput` | Field access |
| `const-string` | String literal |
| `const/4`, `const/16`, `const-wide` | Numeric literal |
| `move-result*` | Result of the previous call |
| `if-eqz`, `if-nez`, `if-eq` | Branch |
| `return`, `return-object` | Return |
| `new-instance`, `check-cast`, `instance-of` | Type operations |

## Fingerprint anatomy

A fingerprint declares only what it knows:

```kt
object ShowAdsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        string("showBannerAds"),
        methodCall(definingClass = "Ljava/lang/String;", name = "equals"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)
```

Rules:

- All declared traits must match. More traits means fewer false matches but more update fragility.
- Obfuscated names change. Never use them as traits.
- An obfuscated object type is written `"L"`. A package prefix is
  `"Lcom/example/"`. A full class is `"Lcom/example/Foo;"`.
- `definingClass = "this"` means the class that declares the fingerprinted method.
- Prefer `isStatic` over exact `accessFlags` when only staticness matters.
- Use `name = "<init>"` or `"<clinit>"` for constructors.
- `strings = listOf(...)` is unordered and exact. Prefer ordered `string(...)` filters.

## Filter order and location

Filters match in declaration order by default. Each filter matches after the previous one.

| Location | Use |
|---|---|
| `MatchAfterAnywhere()` | Default; closest match after the previous filter |
| `MatchAfterImmediately()` | Next instruction only |
| `MatchAfterWithin(n)` | Within n instructions |
| `MatchFirst()` | First instruction of the method |
| `MatchAfterLast()` | Farthest match after the previous filter |
| `MatchBefore*()` | Match backwards when the unique anchor is later |

When a later filter cannot match, earlier filters are retried with their next candidate. This is why a fingerprint with `MatchAfterImmediately()` can still find a later valid group.

## Designing for updates

1. Anchor on behavior, not names: unique strings, stable library calls, field types, interfaces.
2. Prefer types and method signatures over registers and exact instruction counts.
3. Use `classFingerprint` to scope a second fingerprint to a class found by a first.
4. Use a lambda when a filter depends on another fingerprint:
   `methodCall(reference = { OtherFingerprint.originalMethod })`.
5. Keep a `LegacyFingerprint` for an older app version and select it with a version check.
6. Test against more than one app version when possible.

## Using a match

```kt
ShowAdsFingerprint.let { fingerprint ->
    val match = fingerprint.instructionMatches[1]
    val index = match.index
    val register = match.getInstruction<OneRegisterInstruction>().registerA

    fingerprint.method.addInstructions(
        index + 1,
        """
            const/4 t0, 0x0
            return t0
        """,
    )
}
```

- `instructionMatches[i]` belongs to filter `i`.
- Change indexes from last to first.
- If another patch may have changed the method, call `clearMatch()` before reading indexes again.
- Prefer `originalMethod` / `originalClassDef` for read-only access.
- `matchAll()` finds every matching method; `matchSingle()` requires exactly one.
- `matchOrNull()` avoids an exception when no match is normal.

## Verifying in smali

```bash
rg -n 'Lcom/example/Foo;->bar' analysis/<app>/smali
sed -n '/\.method .*bar/,/\.end method/p' analysis/<app>/smali/com/example/Foo.smali
```

Check the descriptor, parameter count, return type, and the instruction indexes you plan to use.

## Debug checklist

- [ ] Descriptor matches exactly, including array and object types.
- [ ] The filter order matches the instruction order.
- [ ] A `MatchAfterImmediately()` really is adjacent.
- [ ] The method is not in a different DEX than the one searched.
- [ ] Obfuscated names were not used.
- [ ] The fingerprint matches one method, not ten (`matchSingle()`).
- [ ] Indexes are re-read after any modification.

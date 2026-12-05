# Contributing to HagiaHaya Patches

These are the rules the patches and the extension follow. They are adapted from the
[contribution guidelines of Morphe Patches](https://github.com/MorpheApp/morphe-patches/blob/main/CONTRIBUTING.md)
and the [Morphe Patcher documentation](https://github.com/MorpheApp/morphe-patcher/tree/main/docs).
If you use an agent to write or review code, give it this file.

## Patches

### Names and descriptions

- Name a patch after what it does, such as `Remove ads`.
- Write the description in the third person and present tense, and end it with a period.
- A patch that only other patches use has no name, so Morphe Manager does not list it.
- Document what is not self-explanatory: why and how a method is patched, and blocks of smali.

### Disabled patches do nothing

When all settings of a patch are off, the patch must behave as if it was not included at all:
no UI changes, no background work (databases, threads, alarms, network) and no extra work in
hooks that run often. Hooks check the setting first and return if it is off.

### App versions

- Declare the versions the patches were tested with in `shared/Constants.kt`.
- If code differs between the supported versions, write a separate fingerprint with a `Legacy`
  suffix and choose it with the version check patch of the app, rather than combining both shapes
  with `anyInstruction`.
- If a patch cannot work on a version, check the version in `execute`, log a warning with
  `Logger.getLogger(this::class.java.name).warning(...)` and return. State the required version in
  the description.

### Finding code to patch

- Never use obfuscated class, method or field names, in fingerprints or in patch code.
- Find methods with `Fingerprint` and instruction filters. Do not search by hand, such as with
  `classDefForEach`, `classDefByStrings` or loops over the instructions of a method.
- Avoid `custom = { }`. If one is needed, use only simple constant checks and do not iterate the
  instructions. Find a sibling method of a class with `classFingerprint`.
- Except with `matchAll()`, a fingerprint must match exactly one method, which `--validate` checks.
- Assume fingerprints match. Do not use `matchOrNull()`, `methodOrNull` or other fail-silent checks.
  If code does not exist in some app versions, gate it with the version check.
- Prefer `string()` filters, then other stable anchors such as literals, calls of APIs that are not
  obfuscated and full types, over things that change between versions such as call opcodes and
  access flags. Use `isStatic` instead of `accessFlags` when only that matters.
- Use the built-in filters (`methodCall()`, `fieldAccess()`, `opcode()`, ...) and express
  "instruction X right before Y" with filter locations, not manual index checks.
- With `MatchAfterWithin(n)` and `MatchBeforeWithin(n)`, use a range 1 to 5 larger than the app needs.
- Name a fingerprint after what the method does and end the name with `Fingerprint`.
- Call `clearMatch()` before using the match indexes of a fingerprint that other patches change.

### Writing smali hooks

- Never hard code a register such as `v0`. Use `returnEarly()` and `returnLate()` for constant return
  values, `findFreeRegister()` or `getFreeRegisterProvider()` for temporary registers,
  `cloneParameters()` if no register is free, `p0Register`, and `registersUsed` for the registers of
  a call.
- Modify a method a matched instruction calls with `instructionMatches[i].getMethodCalled()`, and a
  field with `getFieldAccessed()`.
- Prefer a label on a `nop` at the end of the added smali over `ExternalLabel`, which is only for
  jumps to existing code elsewhere.
- Let the extension call obfuscated app code with `addPatchInterface()` and an interface of the
  extension, instead of reflection or methods built by hand. Methods added to app classes are named
  `patch_...`.
- Edit XML with `resourceXml()`, and use `document()` only for what `resourceXml()` cannot do.

### Reuse

- Reuse the shared code instead of writing parallel versions, but do not force sharing when it needs
  workarounds. Name code that is specific to one app accordingly.
- GmsCore support is the exception: each app has its own GmsCore support patch, with its own
  fingerprints, extension classes and connection job, so a change for one app never affects the
  notifications or the sign-in of another.

## Extension code style

- Keep it simple: no unnecessary threads, workarounds or defensive code. Comments are plain ASCII.
- Never swallow exceptions. Let them propagate or log them with
  `app.hagiahaya.extension.shared.Logger`. Injection points, the methods patch code calls, wrap their
  body in try/catch and log with `Logger.printException(() -> "methodName failure", ex)`. Very simple
  injection points, such as only returning a setting, do not need a try/catch.
- Use `@Nullable` where a parameter, field or return value can be null. Do not use `@NonNull`
  unless overriding a method that has it.
- Code must work on the minimum Android version of the app it runs in.
- Use `final` for local primitive values and for fields when possible, but in general not for local
  object variables.
- Use named constants instead of magic numbers.
- Use `%s` for placeholders of shown text, and indexed placeholders (`%1$s`) only when there is more
  than one.

## Testing

- Build with `./gradlew buildAndroid`, which also checks that the patches only use Android APIs.
- Patch every app version of `shared/Constants.kt` with all patches, including the ones that are not
  used by default, with `--validate` of the Morphe Desktop CLI. Validation must pass with no errors and
  no fingerprint that matches more than one method.
- When finding the minimum version a patch supports, test with the version check removed, using the
  `-f` argument of the CLI, since a gated patch reports success on versions where it does nothing.

## Commits

Use semantic commit messages: `feat:` for new features, `fix:` for fixes and `chore:` for changes
that do not need a release. Make all changes on the `dev` branch.

# Skill: Deep audit and safe repair of all Morphe patches

Run this workflow for every Telegram/Telegram Web update, failing patch, build error, and reported runtime regression. Clean/original APKs are the source of truth for DEX discovery. A patched APK is optional for binary-regression comparison only.

## 1. Evidence and inputs
- Record variant, package, app version/build, APK name/size/SHA-256, manager/patcher version, branch/head, and enabled patch set.
- Obtain clean Android and clean Web APKs separately. Never infer Web descriptors from Android.
- Capture full compiler/patcher output. For runtime failures capture the complete FATAL EXCEPTION, VerifyError, NoSuchMethodError, ClassNotFoundException, or relevant logcat.
- Compare test source with the working main implementation before editing. Preserve known-good behavior; do not reuse stale obfuscated symbols.

## 2. Run the audit

    python3 tools/telegram-apk-audit/telegram_deep_audit.py --source-root . \
      --apk android=Telegram-Android-clean.apk \
      --apk web=Telegram-Web-clean.apk \
      --json build/telegram-deep-audit.json

The tool checks declaration/reference inventory, duplicate names/signatures, unresolved refs, exact literal descriptor matches per APK, all classes*.dex, method input word counts, invoke register bounds/argument word counts, and hashes. Use the focused telegram_dex_audit.py for class/method/invoke discovery.

## 3. Fingerprint, signature, and overload proof
For every fingerprint used by a patch:
1. Resolve exact owner, method name, ordered parameter descriptors, return descriptor, and access/static status in each target APK.
2. Confirm the exact descriptor resolves once. Name-only/owner-only matching is insufficient.
3. Enumerate same-name overloads; reject ambiguous or first-match selection.
4. Validate filters/custom predicates against distinctive instructions, field accesses, constants, and callees in the target body.
5. Confirm the patch imports and references the intended declaration; no duplicate, stale, or unresolved symbol.
6. Keep Android and Web current fingerprints independent. Do not port obfuscated symbols across versions without evidence.

## 4. Instruction sequence and register correctness
For each DEX edit inspect the original method and emitted result:
- insertion point and instruction ordering; branch path and return site targeted;
- opcode format and literal/register limits (const/4 signed nibble vs const/16);
- registerCount, insSize, outsSize, this/p0 and high-register mapping;
- primitive/object/wide register types and long/double register pairs;
- invoke kind, receiver, ordered argument registers, word count, and target overload;
- move-result, move-result-object, or move-result-wide immediately after the producer;
- branch offsets, switch/array payload alignment, try/catch boundaries and debug/local metadata;
- return opcode and return-register type.
Never assume a register is free. Prove liveness/type or allocate scratch registers using the patcher API. Reinspect the emitted method and assert exact constant, invoke, register and return shape.

## 5. Patch semantics by family
Trace patch entry point -> fingerprint -> patch dependencies -> injected code -> extension/runtime helper -> callbacks and side effects.

### Bytecode / DEX
Confirm exact branch, state mutation and preserved unrelated paths. Test target behavior and original behavior that must remain unchanged.

### UI / resource / Settings
Find the real root screen/list builder, not a profile or sub-settings screen. Verify Android/Web separately, adapter/list ownership, context, row lifecycle, click listener, navigation, and duplicate insertion. Confirm on device.

### Extension / reflection / automation
Verify reflected class/field/method names, parameter/return types, overload and class loader per variant. Fail closed on ambiguity. Trace incoming event payload, account, peer/topic IDs, queue dispatch, native send composer, callback/result acknowledgement, retry/duplicate behavior, and delivered/failed counters. Enqueue is not delivery. Keep Forward and Copy on distinct native semantics.

### Network / request
Trace request construction, parameters, serialization, callbacks, response/error handling, and server eligibility. A UI predicate is not proof of server bypass.

### Media / clipboard / formatting
Preserve entities, captions, webpage previews, media metadata, protected-content policy, and copy-vs-forward semantics. Test plain text, formatting, media, previews, protected channels, and mixed batches.

### Notifications / anti-delete / disappearing
Trace every incoming update and push route, storage mutation, notification cleanup, local-user delete path, channel delete path, scheduled/ephemeral path, and Web-specific route. Preserve own-delete semantics. Suppressing a notification does not prove the message remains stored.

### Startup / lifecycle
Identify all process entry paths and early returns. Prove the injected argument constant is in the correct register immediately before the exact invoke. Do not initialize app-only services in widget/secondary processes.

## 6. Current and legacy isolation
- Name current fingerprints/branches by version and variant.
- Keep legacy fingerprints, implementations and compatibility gates intact.
- Add a current implementation branch rather than rewriting a known-good legacy path.
- Do not broaden legacy matchers to capture current R8 methods.
- Assert exactly one profile is selected per target APK.
- Factor only truly stable shared logic; keep version-specific mappings explicit.
- Never remove a supported legacy/Plus path unless explicitly requested.

## 7. Repair and validation
1. Classify failure: compile, fingerprint, patcher assertion, DEX verifier, startup crash, UI placement, or semantic regression.
2. Find the owning file and root cause. Compare main/test and trace callers/callees.
3. Make the smallest additive repair. Keep Forward, Copy, Settings, Anti-Delete and unrelated patches isolated.
4. Add assertions for exact match count, signature, return sites, registers, invoke reference and inserted sequence.
5. Run source/DEX audit for clean Android and Web.
6. Run relevant checks and ./gradlew :patches:buildTelegramMpp.
7. Patch clean APKs, inspect resulting DEX, install and test affected behavior plus regressions.
8. Commit changed/new files only, with paths preserved, clear message, hashes, validation performed, and outstanding gaps.
9. Verify branch head and CI. Never claim a build/device pass unless completed.

## 8. Guardrails
No patched-APK dependency for normal audit. No fabricated descriptors, registers, or success claims. No first-match overload selection. No broad matcher when exact versioned fingerprints exist. No feature removal as a shortcut. Static checks are evidence, not proof of semantic correctness or runtime safety.

# Telegram / Morphe deep patch audit toolkit

Normal audits use clean/original APKs only. Patched APKs are optional for a separate regression comparison and are never required for discovery or source review.

## Deep source + DEX audit

From the repository root:

    python3 tools/telegram-apk-audit/telegram_deep_audit.py \
      --source-root . \
      --apk android=Telegram-Android-clean.apk \
      --apk web=Telegram-Web-clean.apk \
      --json build/telegram-deep-audit.json

Add --strict in CI after triaging known baseline findings. The script inventories Kotlin/Java fingerprint declarations and patch references; detects duplicate names and duplicate literal descriptors; reports unresolved references/imports; extracts exact owner/name/parameters/return descriptors when statically declared; checks exact resolution independently against each APK; enumerates all classes*.dex files; checks method incoming register words against the prototype and static/instance status; checks invoke register bounds and argument-word counts where the callee definition is available; records APK SHA-256; and emits JSON.

A missing or non-unique exact match is not safe to patch. Do not suppress it by selecting the first result. Filter/custom fingerprints still require semantic review.

## Focused DEX discovery

The original reader remains available:

    python3 tools/telegram-apk-audit/telegram_dex_audit.py --apk Telegram-clean.apk --class 'Lorg/telegram/messenger/MessagesController;'
    python3 tools/telegram-apk-audit/telegram_dex_audit.py --apk Telegram-clean.apk --search sendTyping
    python3 tools/telegram-apk-audit/telegram_dex_audit.py --apk Telegram-clean.apk --method 'Ld87;->X3(Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;ZI)Z' --fingerprint

Audit Android and Web independently. Obfuscated descriptors are not portable across variants or versions without exact DEX evidence.

## Limits

This is a static audit assistant, not a semantic verifier or a full DEX disassembler. Review instruction order, CFG/branch targets, payload alignment, try/catch boundaries, register types, wide pairs, invoke argument meaning, move-result adjacency, and patch behavior manually. Run the MPP build, patcher, install, and regression tests before declaring a repair complete.

Use it for all patch families: bytecode, UI/resources, extension/reflection, startup/lifecycle, network/request, settings/preferences, media/clipboard, notifications, anti-delete/disappearing content, and automation. Keep current and legacy implementations separately named and independently gated.

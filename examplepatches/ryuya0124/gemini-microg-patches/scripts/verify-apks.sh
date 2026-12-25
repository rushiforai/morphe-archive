#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/lib/common.sh"
[[ $# -eq 0 || $# -eq 2 ]] || fail "Usage: $0 [ORIGINAL_GOOGLE_APK PATCHED_GOOGLE_APK]"
original="${1:-$ROOT/inputs/google-base.apk}"
patched="${2:-$BUILD_DIR/google-login-unsigned.apk}"
require_file "$original"
require_file "$patched"
for name in VerifyDexBranches VerifyWorkProfile VerifyCompliance VerifyTrampoline VerifyProcessName VerifyPermissionSetup VerifyConversationUpdate VerifyUpdateCompatibility VerifyPatchedApps VerifyVoiceLanguages; do
  "$KOTLINC" "$ROOT/scripts/kotlin/$name.kt" -cp "$MORPHE:$BUILD_DIR/gemini-patches.jar" -d "$BUILD_DIR/$name.jar"
done
"$JAVA" -cp "$BUILD_DIR/VerifyDexBranches.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyDexBranchesKt "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyWorkProfile.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyWorkProfileKt "$original" "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyCompliance.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyComplianceKt "$original" "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyTrampoline.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyTrampolineKt "$original" "$patched"
"$ROOT/scripts/verify-clone-contract.sh" "$original" "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyProcessName.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyProcessNameKt "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyPermissionSetup.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyPermissionSetupKt "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyConversationUpdate.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyConversationUpdateKt "$original" "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyUpdateCompatibility.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyUpdateCompatibilityKt "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyPatchedApps.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyPatchedAppsKt "$original" "$patched"
"$JAVA" -cp "$BUILD_DIR/VerifyVoiceLanguages.jar:$MORPHE:$BUILD_DIR/gemini-patches.jar" VerifyVoiceLanguagesKt "$original" "$patched"

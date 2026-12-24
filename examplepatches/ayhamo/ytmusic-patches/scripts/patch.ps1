# Patches YouTube Music with the official Morphe bundle + our bundle, the same way Morphe Manager does,
# and optionally installs it on the emulator.
#
# Patch selection:
# - Morphe bundle: its YouTube Music patches (Morphe's defaults + "Network proxy", which is off by default),
#   without "Animated artwork" and "Apple Music player" (-d): our animated covers and player replace them.
#   The 5 universal patches (Clone app, Change installer source, Override certificate pinning,
#   Spoof signature, Disable Play Store updates) stay off, as they are by default.
# - Our bundle: its defaults.
# Needs: Morphe's .mpp in work/bundles (its GitHub release), ours next to it (build-bundle.ps1) and the
# XAPK in work/apk; docker/verify-xapk.sh prints a new XAPK's signing certificates.
# Signing: Morphe's default shared keystore in work/morphe-data (alias/password "Morphe", same as Manager),
# so every build installs over the previous one.
param(
    [string]$Apk = "com.google.android.apps.youtube.music@9.35.54.xapk",
    [string]$MorpheBundle = "patches-2.7.0.mpp",
    [switch]$Install
)
$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
$work = Join-Path $root "work"
$ours = Get-ChildItem "$work\bundles\ayham-patches-*.mpp" | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $ours) { throw "No ayham-patches-*.mpp in work\bundles; run scripts\build-bundle.ps1 first" }

# The patcher logs warnings on stderr; PowerShell 5.1 would treat them as errors, so judge by the exit code only.
$ErrorActionPreference = "Continue"
docker run --rm -v "${work}:/w" -v "${work}\morphe-data:/opt/tools/morphe-data" ytm-patches-tools `
    morphe patch `
    -p "/w/bundles/$MorpheBundle" -e "Network proxy" -d "Animated artwork" -d "Apple Music player" `
    -p "/w/bundles/$($ours.Name)" `
    -r /w/out/result.json -o /w/out/ytm-patched.apk "/w/apk/$Apk"
if ($LASTEXITCODE -ne 0) { throw "Patching failed (see work\out\result.json)" }

if ($Install) {
    & "D:\Programs\LDPlayer\LDPlayer14\adb.exe" -s emulator-5558 install -r "$work\out\ytm-patched.apk"
    if ($LASTEXITCODE -ne 0) { throw "adb install failed" }
}

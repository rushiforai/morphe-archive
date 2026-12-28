# SPDX-License-Identifier: GPL-3.0-or-later
<#
.SYNOPSIS
    Fast 1-shot APK port & CI pre-flight script for kazexor-patches.
.DESCRIPTION
    Builds the .mpp bundle, optionally runs Morphe (--force --continue-on-error --validate --unsigned)
    against a target APK/APKM to list all failing patches in one pass, and runs local Gradle + Python
    CI gates before pushing to dev. Prints compact PASS/FAIL summaries to keep logs minimal.
#>
param(
    [string]$ApkPath = "",
    [string]$OutputDir = "$env:TEMP\kazexor-fast-port",
    [switch]$SkipGradle,
    [switch]$SkipPythonGates,
    [string[]]$EnablePatches = @(),
    [string[]]$Options = @()
)

$ErrorActionPreference = "Stop"
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
Push-Location $RepoRoot

try {
    if (-not $SkipGradle) {
        Write-Host "[1/3] Gradle buildAndroid + checkAndroidApi + test + generatePatchesList..."
        & .\gradlew.bat :patches:buildAndroid :patches:checkAndroidApi :patches:test :patches:generatePatchesList --max-workers=2 --console=plain
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle build/test failed with exit code $LASTEXITCODE"
        }
    }

    if ($ApkPath -ne "") {
        if (-not (Test-Path $ApkPath)) {
            throw "APK/APKM not found: $ApkPath"
        }
        $mpp = Get-ChildItem (Join-Path $RepoRoot "patches\build\libs") -Filter "patches-*.mpp" |
            Where-Object { $_.Name -notlike "*-sources*" -and $_.Name -notlike "*-javadoc*" } |
            Select-Object -First 1
        if (-not $mpp) {
            throw "Built .mpp not found under patches\build\libs"
        }
        New-Item -ItemType Directory -Force -Path $OutputDir | Out-Null
        $reportPath = Join-Path $OutputDir "morphe-report.json"
        $outApk = Join-Path $OutputDir "morphe-out.apk"

        $morpheArgs = @("patch", "-f", "--continue-on-error", "--validate", "--unsigned", "-p", $mpp.FullName, "-r", $reportPath, "-o", $outApk)
        foreach ($p in $EnablePatches) { $morpheArgs += @("-e", $p) }
        foreach ($o in $Options) { $morpheArgs += @("-O", $o) }
        $morpheArgs += $ApkPath

        Write-Host "[2/3] Running Morphe bulk validation against $ApkPath..."
        & morphe.cmd @morpheArgs | Out-Null
        if (-not (Test-Path $reportPath)) {
            throw "Morphe did not produce report at $reportPath"
        }
        $report = Get-Content $reportPath -Raw | ConvertFrom-Json
        $appliedCount = @($report.appliedPatches).Count
        $failedList = @($report.failedPatches)
        Write-Host "Morphe result: applied=$appliedCount failed=$($failedList.Count) success=$($report.success)"
        foreach ($f in $failedList) {
            $firstLine = ($f.error -split "`r?`n" | Select-Object -First 2) -join " | "
            Write-Host "  FAIL: $($f.name) -> $firstLine"
        }
        if ($failedList.Count -gt 0) {
            exit 1
        }
    }

    if (-not $SkipPythonGates) {
        Write-Host "[3/3] Running Python pre-flight gates..."
        $gates = @(
            "python .github/scripts/generate_patches_readme.py --check",
            "python scripts/generate_patch_credits.py --check",
            "python scripts/check_locket_credits.py --docs-only",
            "python scripts/check_docs.py",
            "python scripts/release_audit.py --static",
            "python scripts/portfolio_compatibility_report.py --root .",
            "python scripts/feature_gap_gate.py --root . --strict",
            "python engineering/zalo-901-preview/catalog.py --check",
            "python scripts/omega_deep_patch_audit.py --strict",
            "python scripts/verify_return_hooks_audit.py --root . --strict",
            "python scripts/bytecode_safety_gate.py --strict"
        )
        # Windows PowerShell 5.1 turns native stderr into a terminating error under Stop.
        $ErrorActionPreference = "Continue"
        foreach ($cmd in $gates) {
            $out = Invoke-Expression "$cmd 2>&1"
            if ($LASTEXITCODE -ne 0) {
                Write-Host "FAIL ($LASTEXITCODE): $cmd"
                $out | Select-Object -Last 20
                exit $LASTEXITCODE
            }
        }
        Write-Host "ALL PYTHON GATES PASSED!"
    }
}
finally {
    Pop-Location
}

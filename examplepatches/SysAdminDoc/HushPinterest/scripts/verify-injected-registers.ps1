<#
.SYNOPSIS
    Check what the bundle injected into Pinterest against the shapes that fail on a device.

.DESCRIPTION
    A patch that writes into a register beyond the method's register count, branches into the
    middle of an instruction, passes an invoke the wrong registers or reads a parameter as the
    wrong kind assembles without complaint and applies without complaint. The desktop CLI reports
    it as applied. It fails only when a device verifies the class, and then it fails as a
    VerifyError on whatever screen happens to reach it first.

    Two checks, either of which catches that:

    Static. scripts/DexDiff.java, with the rules in scripts/dexdiff, lists every method the patched APK does not share with the
    clean build it came from, and holds each line that was not in the clean body, and every
    line of every added method (the extension's and the helpers patches add to the app's own
    classes), to that method's register count. Every changed and added method is also checked
    for a register past its count, the upper half of a wide value included, for branch and
    switch targets, invoke registers, the static and wide parameter layout, move-result
    placement and try ranges, and the whole APK is held to
    scripts/injected-mutation-contracts.txt: none of the ShortcutManager calls the settings patch
    sends to SettingsEntry may be left anywhere outside the extension.

    On a device. The Android runtime's own verifier is the authority, so with -Serial the
    clean APK and the patched APK are both put through dex2oat with the verify filter and the
    verifier's messages are compared. The patched build has to raise exactly the same message
    multiset as the clean build, which for the Facebook sibling's builds was none. The verifier
    uses the instruction set reported by the leased device, including x86_64 emulators.

    Removed host methods and DEX entries fail the static check. The allowlist beside this script
    accepts only exact reviewed removals, and a stale entry fails so an old exception cannot mask
    a later regression.

    Both halves refuse to pass on absent evidence. A dex comparison that found no difference at
    all compared the wrong things, and a device run only counts once dex2oat has read a file of
    the size that was pushed (it exits 0 on a missing one). The clean side has to be Pinterest's own
    build of the same version as the patched one: a patched APK on the clean side would compare
    two bundles instead of the bundle against Pinterest.

    The package is the one patches-list.json declares (Get-PatchTarget): the installed app -FromDevice
    pulls, the patched APK's package and the signer the clean APK has to carry all come from it.

    The static half compares the whole clean bundle, merged the way the CLI merges it before it
    patches (Get-MergedApk), because the patched APK carries what the splits brought as well as
    base.apk's code: the Facebook sibling's 580 in-app browser shipped its own dex in
    split_heliumcore.apk, and against base.apk its methods read as some 12,000 added and 212
    changed. The merge carries no signature, so Pinterest's signer is checked on base.apk, DexDiff
    holds the merge to base.apk's classes*.dex byte for byte (handed base.apk as its last
    argument), and it fails a clean side that holds any of the bundle's own code. The device half
    runs base.apk, the same app code.

.EXAMPLE
    scripts/verify-injected-registers.ps1 -PatchedApk C:\work\patched.apk

    The clean side is the fixture of the same version in the folder HUSHPINTEREST_FIXTURE_DIR
    names: an .apk, or the .xapk or .apkm bundle Pinterest ships as. A bundle is merged here unless
    -CleanMerged hands over its merge (verify-all-patches.ps1 has made one to patch).

.EXAMPLE
    scripts/verify-injected-registers.ps1 -FromDevice -Serial $env:HUSHPINTEREST_DEVICE_SERIAL
#>
[CmdletBinding()]
param(
    [string]$CleanApk,
    [string]$CleanMerged,
    [string]$PatchedApk,
    [switch]$FromDevice,
    [string]$Serial,
    [string]$LeaseToken = $env:HUSHPINTEREST_DEVICE_LEASE_TOKEN,
    [string]$LeaseDirectory = $env:HUSHPINTEREST_DEVICE_LEASE_DIR,
    [string]$ChatIdentity = $env:HUSHPINTEREST_CHAT_ID,
    [string]$Adb,
    [string]$ReportPath,
    [string]$Java,
    [string]$DesktopJar,
    [string]$Aapt2,
    [string[]]$SelectedPatchNames,
    [string]$AndroidJar,
    [string]$ApiVersions
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'Resolve-Java.ps1')
. (Join-Path $PSScriptRoot 'common.ps1')
. (Join-Path $PSScriptRoot 'patch-target.ps1')
. (Join-Path $PSScriptRoot 'release-receipt.ps1')
. (Join-Path $PSScriptRoot 'injected-register-contracts.ps1')
. (Join-Path $PSScriptRoot 'injected-register-device.ps1')
$Java = Resolve-Java -Explicit $Java
# dexlib2 comes from the desktop CLI. Without it the comparison cannot run at all, and saying so
# beats a stack trace about a missing class.
$DesktopJar = Resolve-DesktopCli -Explicit $DesktopJar -Root $root -Required
$Aapt2 = Resolve-Aapt2 -Explicit $Aapt2 -Root $root
# The app every check below is about, and whose signer the clean side carries: the one package the
# catalog declares, as the other scripts read it.
$catalog = Get-Content -LiteralPath (Join-Path $root 'patches-list.json') -Raw | ConvertFrom-Json
$package = (Get-PatchTarget -PatchList $catalog).PackageName

function Resolve-Adb {
    param([string]$Explicit)
    if ($Explicit) { return $Explicit }
    if ($env:HUSHPINTEREST_ADB) { return $env:HUSHPINTEREST_ADB }
    $onPath = Get-Command adb -ErrorAction SilentlyContinue
    if ($onPath) { return $onPath.Source }
    $sdkAdb = Join-Path (Split-Path -Parent (Split-Path -Parent (Split-Path -Parent $Aapt2))) 'platform-tools\adb.exe'
    if (Test-Path -LiteralPath $sdkAdb -PathType Leaf) { return $sdkAdb }
    throw 'No adb found. Pass -Adb or set HUSHPINTEREST_ADB.'
}

# The certificate digests of every signer apksigner reports for an APK.
function Get-SignerDigests {
    param([string]$Apk)
    $apksigner = Join-Path (Split-Path -Parent $Aapt2) 'apksigner.bat'
    if (-not (Test-Path -LiteralPath $apksigner -PathType Leaf)) { throw "No apksigner beside aapt2: $apksigner" }
    # A newer JDK prints warnings on stderr, which Windows PowerShell 5.1 turns into a terminating
    # error under Stop. The exit code is what gets judged.
    $ErrorActionPreference = 'Continue'
    $lines = @(& $apksigner verify --print-certs $Apk 2>&1 | ForEach-Object { "$_" })
    if ($LASTEXITCODE -ne 0) { throw "apksigner could not verify ${Apk}: $($lines -join ' ')" }
    return @($lines | Where-Object { $_ -match 'certificate SHA-256 digest: ([0-9a-f]{64})' } |
        ForEach-Object { ($_ -replace '^.*certificate SHA-256 digest: ', '').Trim() } | Sort-Object -Unique)
}

# DexDiff over the pair, with Continue only in here, as in Get-SignerDigests. Called inside the try
# below, a java that can't start throws out of here into the script's Stop. Called outside one, it
# wouldn't, and this would read the exit code apksigner left, so the code starts at -1. Each of the
# two 8 GB checks waits for a slot in the machine's build queue first, and gives it back in the
# finally, a java that never started included.
function Invoke-DexDiff {
    $ErrorActionPreference = 'Continue'
    $queued = Enter-HushPinterestQueue -Job 'dex diff'
    try {
        # DexDiff.java is the entry and scripts/dexdiff holds the rest. JDK 21 starts one source file
        # and looks for nothing beside it, so the package is compiled first and found on the class path.
        $checker = Join-Path $work 'dexdiff-classes'
        $javac = Join-Path (Split-Path -Parent $Java) ('javac' + [IO.Path]::GetExtension($Java))
        $sources = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'dexdiff') -Filter '*.java' -File | ForEach-Object FullName)
        $global:LASTEXITCODE = -1
        $output = @(& $javac '-encoding' 'UTF-8' '-proc:none' '-cp' $DesktopJar '-d' $checker $sources 2>&1 | ForEach-Object { "$_" })
        if ($LASTEXITCODE -ne 0) { return [pscustomobject]@{ ExitCode = $LASTEXITCODE; Output = $output } }
        $global:LASTEXITCODE = -1
        $output = @(& $Java '-Xmx8g' '-cp' ($DesktopJar + [IO.Path]::PathSeparator + $checker) (Join-Path $PSScriptRoot 'DexDiff.java') `
            $CleanMerged $PatchedApk $ReportPath `
            (Join-Path $PSScriptRoot 'injected-register-removal-allowlist.txt') `
            (Join-Path $PSScriptRoot 'injected-mutation-contracts.txt') $cleanBase $selectionFile 2>&1 | ForEach-Object { "$_" })
        $exitCode = $LASTEXITCODE
    } finally {
        Exit-HushPinterestQueue $queued
    }
    [pscustomobject]@{ ExitCode = $exitCode; Output = $output }
}

function Invoke-HostReferences {
    $ErrorActionPreference = 'Continue'
    $queued = Enter-HushPinterestQueue -Job 'host references'
    try {
        $global:LASTEXITCODE = -1
        $output = @(& $Java '-Xmx8g' '-cp' $DesktopJar (Join-Path $PSScriptRoot 'HostReferences.java') `
            $CleanMerged $PatchedApk $referenceReport $AndroidJar $ApiVersions "$($patched.minSdk)" `
            (Join-Path $PSScriptRoot 'host-reference-contracts.txt') 2>&1 | ForEach-Object { "$_" })
        $exitCode = $LASTEXITCODE
    } finally {
        Exit-HushPinterestQueue $queued
    }
    [pscustomobject]@{ ExitCode = $exitCode; Output = $output }
}

$work = Join-Path ([System.IO.Path]::GetTempPath()) ("hushpinterest-regs-" + [guid]::NewGuid().ToString('N').Substring(0, 8))
New-Item -ItemType Directory -Force -Path $work | Out-Null
# The report stays where the caller can read it after the run: at -ReportPath when one is given,
# and otherwise in the working directory, which is kept whenever the run failed or stopped short,
# because that is when the FAIL line points at the report. The pulled and extracted APKs never
# outlive the run, because a full Pinterest build runs past a hundred megabytes. Worked out before the default
# path is filled in: reading [bool]$ReportPath after that was always true, and read before it, it
# was false exactly when the report lived in the directory the cleanup removed.
$reportInWork = -not $ReportPath
if ($reportInWork) { $ReportPath = Join-Path $work 'injected-registers.txt' }
$failed = $false
$completed = $false
$deviceLease = $null
try {

$selectionFile = '-'
if ($PSBoundParameters.ContainsKey('SelectedPatchNames')) {
    if ($SelectedPatchNames.Count -eq 1) { $SelectedPatchNames = $SelectedPatchNames[0].Split(',') }
    if ($SelectedPatchNames.Count -eq 0 -or $SelectedPatchNames.Count -gt 128 -or
            @($SelectedPatchNames | Where-Object { [string]::IsNullOrWhiteSpace($_) -or $_.Length -gt 256 -or $_ -match '[\r\n]' }).Count -ne 0 -or
            @($SelectedPatchNames | Select-Object -Unique).Count -ne $SelectedPatchNames.Count) {
        throw 'Selected patch names must be a bounded nonempty unique list.'
    }
    $selectionFile = Join-Path $work 'selected-patches.txt'
    [IO.File]::WriteAllLines($selectionFile, $SelectedPatchNames, (New-Object Text.UTF8Encoding($false)))
}

$adbPath = $null
if ($FromDevice -or $Serial) { $adbPath = Resolve-Adb -Explicit $Adb }

if ($FromDevice) {
    if (-not $Serial) { throw '-FromDevice needs -Serial so it cannot pull from somebody else''s phone.' }
    $adbTarget = Resolve-HushPinterestAdbTarget -Adb $adbPath -Serial $Serial
    $paths = @(& $adbPath -s $adbTarget shell pm path $package 2>&1 |
        ForEach-Object { "$_" } | Where-Object { $_ -match '^package:' })
    if ($paths.Count -eq 0) { throw "Pinterest ($package) is not installed on $Serial." }
    if ($paths.Count -ne 1) {
        # A split install has no single APK to compare, and quietly taking the first would
        # compare the base against a whole clean build and call the rest missing.
        throw "The install on $Serial is split across $($paths.Count) APKs; pass -PatchedApk instead."
    }
    $onDevice = ($paths[0] -replace '^package:', '').Trim()
    $PatchedApk = Join-Path $work 'patched-installed.apk'
    Write-Host "[registers] pulling $onDevice"
    & $adbPath -s $adbTarget pull $onDevice $PatchedApk | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "Could not pull the installed APK from $Serial." }
}

if (-not $PatchedApk -or -not (Test-Path -LiteralPath $PatchedApk -PathType Leaf)) {
    throw 'No patched APK. Pass -PatchedApk, or -FromDevice -Serial <serial>.'
}
$patched = Get-ApkManifestFacts -Apk $PatchedApk -Aapt2 $Aapt2
# Change package name (opt-in) moves the build to a package of its own, by default Pinterest's plus
# ".hushpinterest" (DEFAULT_PACKAGE in ChangePackageNamePatch.kt), so with it in -SelectedPatchNames
# the patched side carries exactly that package. verify-all-patches.ps1 applies every patch, that one too.
$patchedPackage = if ($null -ne $SelectedPatchNames -and $SelectedPatchNames -ccontains 'Change package name') { "$package.hushpinterest" } else { $package }
if ($patched.package -ne $patchedPackage -or [string]::IsNullOrWhiteSpace($patched.versionName)) {
    throw "$PatchedApk is $($patched.package) $($patched.versionName), not a Pinterest build ($patchedPackage)."
}

if (-not $CleanApk) {
    $fixtures = if ($env:HUSHPINTEREST_FIXTURE_DIR) { $env:HUSHPINTEREST_FIXTURE_DIR } else { Join-Path $root 'fixtures' }
    $matching = @(Get-ChildItem -LiteralPath $fixtures -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Extension -in '.apk', '.apkm', '.xapk' -and $_.Name -like "*$($patched.versionName)*" })
    # The universal APK stands for a version that also has a distributor's split bundle in the folder.
    $plainFixtures = @($matching | Where-Object { $_.Extension -eq '.apk' })
    if ($matching.Count -gt 1 -and $plainFixtures.Count -eq 1) { $matching = $plainFixtures }
    if ($matching.Count -ne 1) {
        throw ("No single fixture for Pinterest $($patched.versionName) in $fixtures (found $($matching.Count)). " +
            'Pass -CleanApk with Pinterest''s build of that version.')
    }
    $CleanApk = $matching[0].FullName
}
if (-not (Test-Path -LiteralPath $CleanApk -PathType Leaf)) { throw "No clean APK at $CleanApk." }
# A distributor's split bundle for Pinterest (an .xapk or .apkm). Its base APK holds the manifest, Pinterest's
# signature and the app's own classes*.dex, which is what the device half verifies.
$cleanBase = Get-BaseApk -Apk $CleanApk -Destination (Join-Path $work 'clean-base.apk')

# The clean side has to be Pinterest's own build of the version that was patched, not a patched build
# or another version: two patched files differ from each other, both halves report differences,
# and the run would pass while comparing nothing against a clean baseline.
$clean = Get-ApkManifestFacts -Apk $cleanBase -Aapt2 $Aapt2
if ($clean.package -ne $package -or $patched.package -ne $patchedPackage -or $clean.versionName -ne $patched.versionName -or
        $clean.versionCode -ne $patched.versionCode) {
    throw ("The clean APK is $($clean.package) $($clean.versionName) ($($clean.versionCode)) and the " +
        "patched one $($patched.package) $($patched.versionName) ($($patched.versionCode)); they have to be the same build.")
}
$metaSigners = @($catalog.patches | ForEach-Object { $_.compatibility } |
    Where-Object { $_.packageName -eq $package } |
    ForEach-Object { $_.signatures } | Sort-Object -Unique)
if ($metaSigners.Count -eq 0) { throw "patches-list.json declares no signer for $package to hold the clean APK to." }
$cleanSigners = @(Get-SignerDigests -Apk $cleanBase)
if (@($cleanSigners | Where-Object { $_ -in $metaSigners }).Count -eq 0) {
    throw "The clean APK at $CleanApk is signed by $($cleanSigners -join ', '), not by Pinterest; it is not a vendor build."
}
# The dex comparison's clean side: the whole bundle, merged as the CLI merged it before patching,
# so a split's dex (the Facebook sibling's 580 in-app browser shipped one) is on both sides. DexDiff
# holds it to the signed base.apk's classes*.dex. A plain APK is its own merge.
if (-not $CleanMerged) {
    $CleanMerged = Get-MergedApk -Apk $CleanApk -Destination (Join-Path $work 'clean-merged.apk') -Java $Java -DesktopJar $DesktopJar
}
if (-not (Test-Path -LiteralPath $CleanMerged -PathType Leaf)) { throw "No merged clean APK at $CleanMerged." }

# Found the way an applied record's key finds them (common.ps1), so a kept result and this run
# can't read different stubs.
$hostStubs = Resolve-HostReferenceStubs -AndroidJar $AndroidJar -ApiVersions $ApiVersions -Aapt2 $Aapt2
$AndroidJar = $hostStubs.AndroidJar
$ApiVersions = $hostStubs.ApiVersions
$referenceReport = "$ReportPath.host-references.txt"

Write-Host "[registers] clean   $CleanApk (Pinterest $($clean.versionName), signed by Pinterest)"
Write-Host "[registers] merged  $CleanMerged (the dex comparison's clean side)"
Write-Host "[registers] patched $PatchedApk"

# An older report at the same path would pass for this run's.
if (Test-Path -LiteralPath $ReportPath -PathType Leaf) { Remove-Item -LiteralPath $ReportPath -Force }
$diff = Invoke-DexDiff
$diff.Output | ForEach-Object { Write-Host "[registers] $_" }

if ($diff.ExitCode -ne 0) {
    if (Test-Path -LiteralPath $ReportPath -PathType Leaf) {
        Write-Host "[registers] FAIL: the dex comparison exited $($diff.ExitCode); see $ReportPath"
    } else {
        # The report comes last, so a comparison without one was cut short.
        Write-Host "[registers] FAIL: the dex comparison exited $($diff.ExitCode) and wrote no report, so it didn't finish. Run it again."
    }
    $failed = $true
} else {
    $references = Invoke-HostReferences
    $references.Output | ForEach-Object { Write-Host "[references] $_" }
    if ($references.ExitCode -ne 0) {
        Write-Host "[references] FAIL: host reference verification exited $($references.ExitCode); see $referenceReport"
        $failed = $true
    } else {
        Write-Host '[registers] static: injected registers, compiled feature contracts and inserted host/framework members passed.'
    }
}

if ($Serial -and -not $failed) {
    $deviceLease = Enter-HushDeviceLease -Adb $adbPath -Serial $Serial -LeaseToken $LeaseToken `
        -LeaseDirectory $LeaseDirectory -ChatIdentity $ChatIdentity
    Write-Host "[registers] running the device verifier on $Serial"
    $cleanTally = Invoke-AndroidVerifierTally -Adb $adbPath -Serial $Serial `
        -Local $cleanBase -Label 'clean' -LeaseToken $deviceLease.Token -LeaseDirectory (Split-Path -Parent $deviceLease.Path)
    $patchedTally = Invoke-AndroidVerifierTally -Adb $adbPath -Serial $Serial `
        -Local $PatchedApk -Label 'patched' -LeaseToken $deviceLease.Token -LeaseDirectory (Split-Path -Parent $deviceLease.Path)
    $comparison = Compare-VerifierTallies -Clean $cleanTally -Patched $patchedTally
    Write-Host "[registers] verifier messages: clean $($comparison.CleanTotal), patched $($comparison.PatchedTotal)"

    # Each tally is only returned once dex2oat has read a file of the pushed size, so two empty
    # tallies are an answer: a clean build that raises nothing (the Facebook sibling's never did)
    # holds the patched one to nothing more.
    if (-not $comparison.Valid) {
        $missing = @($comparison.Deltas | Where-Object Kind -eq 'missing')
        $extra = @($comparison.Deltas | Where-Object Kind -eq 'extra')
        if ($missing.Count -ne 0) {
            Write-Host "[registers] FAIL: the patched build is missing $($missing.Count) verifier message tally entry or count:"
            $missing | Select-Object -First 20 | ForEach-Object {
                Write-Host ("[registers]   {0}  (clean {1}, patched {2})" -f $_.Message, $_.Clean, $_.Patched)
            }
        }
        if ($extra.Count -ne 0) {
            Write-Host "[registers] FAIL: the patched build has $($extra.Count) extra verifier message tally entry or count:"
            $extra | Select-Object -First 20 | ForEach-Object {
                Write-Host ("[registers]   {0}  (clean {1}, patched {2})" -f $_.Message, $_.Clean, $_.Patched)
            }
        }
        $failed = $true
    } else {
        Write-Host '[registers] device: the clean and patched verifier message tallies are identical.'
    }
}

$completed = $true
} finally {
    try {
    $keepReport = $reportInWork -and ($failed -or -not $completed) -and
        (Test-Path -LiteralPath $ReportPath -PathType Leaf)
    if ($keepReport) {
        Get-ChildItem -LiteralPath $work -Recurse -File -Filter '*.apk' -ErrorAction SilentlyContinue |
            Remove-Item -Force -ErrorAction SilentlyContinue
        Write-Host "[registers] the report is kept at $ReportPath"
    } else {
        Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
    }
    } finally { Exit-HushDeviceLease $deviceLease }
}

# Success needs the try above to have run to its end. A launch error once left it early under a
# script-wide Continue, and the run fell through to the success line with nothing checked.
if ($failed -or -not $completed) { exit 1 }
Write-Host '[registers] success.'
exit 0

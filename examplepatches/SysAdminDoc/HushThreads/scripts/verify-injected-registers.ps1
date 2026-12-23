<#
.SYNOPSIS
    Check what the bundle injected into Threads against the shapes that fail on a device.

.DESCRIPTION
    A patch that writes into a register beyond the method's register count, branches into the
    middle of an instruction, passes an invoke the wrong registers or reads a parameter as the
    wrong kind assembles without complaint and applies without complaint. The desktop CLI reports
    it as applied. It fails only when a device verifies the class, and then it fails as a
    VerifyError on whatever screen happens to reach it first.

    Two checks, either of which catches that:

    Static. The checker in scripts/dexdiff lists every method the patched APK does not share with the
    clean build it came from, and holds each line that was not in the clean body, and every
    line of every added method (the extension's and the helpers patches add to the app's own
    classes), to that method's register count. Every changed and added method is also checked
    for a register past its count, the upper half of a wide value included, for branch and
    switch targets, invoke registers, the static and wide parameter layout, move-result
    placement and try ranges, and the whole APK is held to
    scripts/injected-mutation-contracts.txt: none of the ShortcutManager calls the settings patch
    sends to SettingsEntry may be left anywhere outside the extension. Selected Threads features
    must retain their feed helpers, typed active-card guards and exact raw-wrapper recording,
    owned permalink hook, recorded analytics address mutations
    and signature wrapper with its stock fallback; Hide suggested users also holds Search's
    carousel hook and the profile's carousel and header row hooks; the settings row also holds Copy text's
    override hooks in the post row lambdas and its selection hook in PostText; Save photos and videos holds
    its row hook on the post menu's Copy link path, the stubs that draw the row, read the menu and close it,
    and its media bridges.
    Disable video looping holds its question at the top of the video player's setLooping.
    Fix notification setup crash holds the push sign-up's stand-in for getBroadcast.
    Don't save recent searches holds its question at the top of all three places a search is saved,
    and another at the top of the job that sends the phone's searches and takes the servers' list.
    Hide that you're typing holds its question at the top of the method that tells a chat you're typing.
    Hide that you've seen messages holds its question at the top of the method that sends a chat's seen receipt.
    Hide Activity suggestions holds its filter right after each list Activity reads off the server's answer.
    Hide suggested people when sharing holds its filter right before the share sheet's merged list is copied and returned.
    Strip photo location and camera data holds its hooks in both uploaders and both photo readers.
    Hold to repost holds its question at the top of the repost button's hold, and the stubs it fills.
    Hide notification prompts holds its questions at Activity's branch on the prompt pacer's answer
    and at the promotions' pacing filter's return.
    A feature a build leaves out keeps the host methods it would hook as Threads shipped them.
    -SelectedPatches supplies the independent validated CLI selection, read with the catalog
    dependencies the CLI applies along with it; a standalone check uses the patched SettingsStatus flags.

    On a device. The Android runtime's own verifier is the authority, so with -Serial the
    clean APK and the patched APK are both put through dex2oat with the verify filter and the
    verifier's messages are compared. The patched build has to raise exactly the same message
    multiset as the clean build, which for the Facebook sibling's builds was none. The emulator
    works: its x86_64 dex2oat verifies for arm64.

    Removed host methods and DEX entries fail the static check. The allowlist beside this script
    accepts only exact reviewed removals, and a stale entry fails so an old exception cannot mask
    a later regression.

    Both halves refuse to pass on absent evidence. A dex comparison that found no difference at
    all compared the wrong things, and a device run only counts once dex2oat has read a file of
    the size that was pushed (it exits 0 on a missing one). The clean side has to be Meta's own
    build of the same version as the patched one: a patched APK on the clean side would compare
    two bundles instead of the bundle against Threads.

    The package is the one patches-list.json declares (Get-PatchTarget): the installed app -FromDevice
    pulls, the patched APK's package and the signer the clean APK has to carry all come from it.

    The static half compares the whole clean bundle, merged the way the CLI merges it before it
    patches (Get-MergedApk), because the patched APK carries what the splits brought as well as
    base.apk's code: the Facebook sibling's 580 in-app browser shipped its own dex in
    split_heliumcore.apk, and against base.apk its methods read as some 12,000 added and 212
    changed. The merge carries no signature, so Meta's signer is checked on base.apk, DexDiff
    holds the merge to base.apk's classes*.dex byte for byte (handed base.apk as its sixth
    argument), and it fails a clean side that holds any of the bundle's own code. The device half
    runs base.apk, the same app code.

.EXAMPLE
    scripts/verify-injected-registers.ps1 -PatchedApk C:\work\patched.apk

    The clean side is the fixture of the same version in the folder HUSHTHREADS_FIXTURE_DIR
    names: an .apk, or the .xapk or .apkm bundle Threads ships as. A bundle is merged here unless
    -CleanMerged hands over its merge (verify-all-patches.ps1 has made one to patch).

.EXAMPLE
    scripts/verify-injected-registers.ps1 -FromDevice -Serial $env:HUSHTHREADS_DEVICE_SERIAL
#>
[CmdletBinding()]
param(
    [string]$CleanApk,
    [string]$CleanMerged,
    [string]$PatchedApk,
    [switch]$FromDevice,
    [string]$Serial,
    [string]$Adb,
    [string]$ReportPath,
    [string]$Java,
    [string]$DesktopJar,
    [string]$Aapt2,
    # Validated desktop CLI patch names. Without them, a standalone check reads SettingsStatus.
    [string[]]$SelectedPatches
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
    if ($env:HUSHTHREADS_ADB) { return $env:HUSHTHREADS_ADB }
    $onPath = Get-Command adb -ErrorAction SilentlyContinue
    if ($onPath) { return $onPath.Source }
    $sdkAdb = Join-Path (Split-Path -Parent (Split-Path -Parent (Split-Path -Parent $Aapt2))) 'platform-tools\adb.exe'
    if (Test-Path -LiteralPath $sdkAdb -PathType Leaf) { return $sdkAdb }
    throw 'No adb found. Pass -Adb or set HUSHTHREADS_ADB.'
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
# wouldn't, and this would read the exit code apksigner left, so the code starts at -1. The run
# waits for a slot of the machine's build queue when there is one (Invoke-HeavyJob), or runs at once
# inside the slot verify-all-patches.ps1 already holds, and its lines come back in a table.
# The checker is a package of a few dozen files, so it's compiled into the work folder first. A
# compile that fails fails the check, with the compiler's lines and exit code in place of the checker's.
function Invoke-DexDiff {
    $ErrorActionPreference = 'Continue'
    $selectionArguments = @()
    if ($null -ne $SelectedPatches) {
        $featureNames = [ordered]@{
            'Hide ads' = 'hideAds'
            'Hide suggested users' = 'hideSuggestedUsers'
            'Hide live chats' = 'hideLiveChats'
            'Sanitize sharing links' = 'sanitizeSharingLinks'
            'Open links in browser' = 'openLinksExternally'
            'Skip analytics batch alarm' = 'skipBatchAlarm'
            'Disable analytics' = 'disableAnalytics'
            'Restore screens on re-signed builds' = 'restoreTrust'
            'Block background-return feed refresh' = 'returnRefresh'
            'Disable video autoplay' = 'disableVideoAutoplay'
            'Pure black dark mode' = 'pureBlack'
            'Save photos and videos' = 'saveMedia'
            'Filter comments' = 'filterComments'
            'Filter feed posts' = 'filterFeedPosts'
            'HushThreads settings' = 'settingsRow'
            'Disable video looping' = 'disableVideoLooping'
            'Fix notification setup crash' = 'fixPushRegistration'
            "Don't save recent searches" = 'dontSaveRecentSearches'
            "Hide that you're typing" = 'hideTyping'
            "Hide that you've seen messages" = 'hideSeen'
            'Strip photo location and camera data' = 'stripPhotoMetadata'
            'Hold to repost' = 'holdToRepost'
            'Hide notification prompts' = 'hideNotificationPrompts'
            'Hide reposts' = 'hideReposts'
            'Hide AI-labeled posts' = 'hideAiLabeledPosts'
            'Hide Meta AI' = 'hideMetaAi'
            'Hide trends and promo cards' = 'hideTrends'
            'Hide Activity suggestions' = 'hideActivitySuggestions'
            'Hide suggested people when sharing' = 'hideShareSuggestions'
        }
        foreach ($name in $SelectedPatches) {
            if ($name -cnotin @($catalog.patches | ForEach-Object { $_.name })) { throw "Unknown selected patch: $name" }
        }
        # The CLI applies a selected patch's dependencies whatever the selection names. Every other
        # patch depends on HushThreads settings, so its row is in any build with a patch selected.
        $applied = [System.Collections.Generic.HashSet[string]]::new([string[]]@($SelectedPatches), [System.StringComparer]::Ordinal)
        do {
            $count = $applied.Count
            foreach ($patch in @($catalog.patches | Where-Object { $applied.Contains([string]$_.name) })) {
                foreach ($dependency in @($patch.dependencies | Where-Object { $_ })) { [void]$applied.Add([string]$dependency) }
            }
        } while ($applied.Count -ne $count)
        $selected = @($featureNames.Keys | Where-Object { $applied.Contains($_) } | ForEach-Object { $featureNames[$_] }) -join ','
        $selectionArguments += $(if ($selected) { $selected } else { 'none' })
    }
    $diffRun = @{ Output = @() }
    $classes = Join-Path $work 'dexdiff-classes'
    $sources = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'dexdiff') -Filter '*.java' -File | ForEach-Object { $_.FullName })
    New-Item -ItemType Directory -Force -Path $classes | Out-Null
    if ($sources.Count -eq 0) { throw "No checker sources in $(Join-Path $PSScriptRoot 'dexdiff')." }
    Invoke-HeavyJob -Label 'register check' -ScriptBlock {
        $ErrorActionPreference = 'Continue'
        $global:LASTEXITCODE = -1
        $compiled = @(& $Java '-Xmx1g' '-m' 'jdk.compiler/com.sun.tools.javac.Main' '-nowarn' '-encoding' 'UTF-8' '-cp' $DesktopJar '-d' $classes @sources 2>&1 | ForEach-Object { "$_" })
        if ($LASTEXITCODE -ne 0) {
            $diffRun.Output = @('The checker in scripts/dexdiff did not compile:') + $compiled
            return
        }
        $global:LASTEXITCODE = -1
        $diffRun.Output = @(& $Java '-Xmx8g' '-cp' ($DesktopJar + [IO.Path]::PathSeparator + $classes) 'dexdiff.DexDiff' $CleanMerged $PatchedApk $ReportPath (Join-Path $PSScriptRoot 'injected-register-removal-allowlist.txt') (Join-Path $PSScriptRoot 'injected-mutation-contracts.txt') $cleanBase @selectionArguments 2>&1 | ForEach-Object { "$_" })
    }
    [pscustomobject]@{ ExitCode = $LASTEXITCODE; Output = $diffRun.Output }
}

$work = Join-Path ([System.IO.Path]::GetTempPath()) ("hushthreads-regs-" + [guid]::NewGuid().ToString('N').Substring(0, 8))
New-Item -ItemType Directory -Force -Path $work | Out-Null
# The report stays where the caller can read it after the run: at -ReportPath when one is given,
# and otherwise in the working directory, which is kept whenever the run failed or stopped short,
# because that is when the FAIL line points at the report. The pulled and extracted APKs never
# outlive the run, because a full Threads build runs past a hundred megabytes. Worked out before the default
# path is filled in: reading [bool]$ReportPath after that was always true, and read before it, it
# was false exactly when the report lived in the directory the cleanup removed.
$reportInWork = -not $ReportPath
if ($reportInWork) { $ReportPath = Join-Path $work 'injected-registers.txt' }
$failed = $false
$completed = $false
try {

$adbPath = $null
if ($FromDevice -and -not $Serial) { throw '-FromDevice needs -Serial so it cannot pull from somebody else''s phone.' }
if ($FromDevice -or $Serial) {
    $adbPath = Resolve-Adb -Explicit $Adb
    Assert-HushThreadsDeviceLease -Adb $adbPath -Serial $Serial
}

if ($FromDevice) {
    $installedPaths = Invoke-HushThreadsAdbCommand -Adb $adbPath -RequireLease -Arguments @('-s', $Serial, 'shell', 'pm', 'path', $package)
    if ($installedPaths.ExitCode -ne 0) { throw "Could not read installed package paths on $Serial." }
    $paths = @($installedPaths.Output |
        ForEach-Object { "$_" } | Where-Object { $_ -match '^package:' })
    if ($paths.Count -eq 0) { throw "Threads ($package) is not installed on $Serial." }
    if ($paths.Count -ne 1) {
        # A split install has no single APK to compare, and quietly taking the first would
        # compare the base against a whole clean build and call the rest missing.
        throw "The install on $Serial is split across $($paths.Count) APKs; pass -PatchedApk instead."
    }
    $onDevice = ($paths[0] -replace '^package:', '').Trim()
    $PatchedApk = Join-Path $work 'patched-installed.apk'
    Write-Host "[registers] pulling $onDevice"
    $pull = Invoke-HushThreadsAdbCommand -Adb $adbPath -RequireLease -Arguments @('-s', $Serial, 'pull', $onDevice, $PatchedApk)
    if ($pull.ExitCode -ne 0) { throw "Could not pull the installed APK from $Serial." }
}

if (-not $PatchedApk -or -not (Test-Path -LiteralPath $PatchedApk -PathType Leaf)) {
    throw 'No patched APK. Pass -PatchedApk, or -FromDevice -Serial <serial>.'
}
$patched = Get-ApkManifestFacts -Apk $PatchedApk -Aapt2 $Aapt2
# Change package name (opt-in) moves the build to a package of its own, by default the Threads package
# plus ".hushthreads" (DEFAULT_PACKAGE in ChangePackageNamePatch.kt), so with it in -SelectedPatches the
# patched side carries exactly that package. verify-all-patches.ps1 applies every patch, that one too.
$patchedPackage = if ($null -ne $SelectedPatches -and $SelectedPatches -ccontains 'Change package name') { "$package.hushthreads" } else { $package }
if ($patched.package -ne $patchedPackage -or [string]::IsNullOrWhiteSpace($patched.versionName)) {
    throw "$PatchedApk is $($patched.package) $($patched.versionName), not a Threads build ($patchedPackage)."
}

if (-not $CleanApk) {
    $fixtures = if ($env:HUSHTHREADS_FIXTURE_DIR) { $env:HUSHTHREADS_FIXTURE_DIR } else { Join-Path $root 'fixtures' }
    $matching = @(Get-ChildItem -LiteralPath $fixtures -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Extension -in '.apk', '.apkm', '.xapk' -and $_.Name -like "*$($patched.versionName)*" })
    if ($matching.Count -ne 1) {
        throw ("No single fixture for Threads $($patched.versionName) in $fixtures (found $($matching.Count)). " +
            'Pass -CleanApk with Meta''s build of that version.')
    }
    $CleanApk = $matching[0].FullName
}
if (-not (Test-Path -LiteralPath $CleanApk -PathType Leaf)) { throw "No clean APK at $CleanApk." }
# Threads ships as a split bundle (an .xapk or .apkm). Its base APK holds the manifest, Meta's
# signature and the app's own classes*.dex, which is what the device half verifies.
$cleanBase = Get-BaseApk -Apk $CleanApk -Destination (Join-Path $work 'clean-base.apk')

# The clean side has to be Meta's own build of the version that was patched, not a patched build
# or another version: two patched files differ from each other, both halves report differences,
# and the run would pass while comparing nothing against a clean baseline.
$clean = Get-ApkManifestFacts -Apk $cleanBase -Aapt2 $Aapt2
# Change version code writes the highest code Android allows (HIGHEST_VERSION_CODE, Int.MAX_VALUE, in
# VersionCodeReads.kt) on purpose, so with it selected the patched side carries exactly that code and
# the name still has to match. A standalone check of such a build names the patch in -SelectedPatches.
$patchedCode = if ($null -ne $SelectedPatches -and $SelectedPatches -ccontains 'Change version code') { '2147483647' } else { $clean.versionCode }
if ($clean.package -ne $package -or $patched.package -ne $patchedPackage -or $clean.versionName -ne $patched.versionName -or
        [string]$patched.versionCode -cne [string]$patchedCode) {
    throw ("The clean APK is $($clean.package) $($clean.versionName) ($($clean.versionCode)) and the " +
        "patched one $($patched.package) $($patched.versionName) ($($patched.versionCode)); they have to be the same build, " +
        "with version code $patchedCode on the patched side. A build with Change version code needs it in -SelectedPatches.")
}
$metaSigners = @($catalog.patches | ForEach-Object { $_.compatibility } |
    Where-Object { $_.packageName -eq $package } |
    ForEach-Object { $_.signatures } | Sort-Object -Unique)
if ($metaSigners.Count -eq 0) { throw "patches-list.json declares no signer for $package to hold the clean APK to." }
$cleanSigners = @(Get-SignerDigests -Apk $cleanBase)
if (@($cleanSigners | Where-Object { $_ -in $metaSigners }).Count -eq 0) {
    throw "The clean APK at $CleanApk is signed by $($cleanSigners -join ', '), not by Meta; it is not a vendor build."
}
# The dex comparison's clean side: the whole bundle, merged as the CLI merged it before patching,
# so a split's dex (the Facebook sibling's 580 in-app browser shipped one) is on both sides. DexDiff
# holds it to the signed base.apk's classes*.dex. A plain APK is its own merge. The merge is a job of
# the machine's build queue when there is one (Invoke-HeavyJob), and its path comes back in a table.
if (-not $CleanMerged) {
    $cleanMerge = @{ Path = $null }
    Invoke-HeavyJob -Label 'merge clean bundle' -ScriptBlock {
        $cleanMerge.Path = Get-MergedApk -Apk $CleanApk -Destination (Join-Path $work 'clean-merged.apk') -Java $Java -DesktopJar $DesktopJar
    }
    $CleanMerged = $cleanMerge.Path
}
if (-not (Test-Path -LiteralPath $CleanMerged -PathType Leaf)) { throw "No merged clean APK at $CleanMerged." }

Write-Host "[registers] clean   $CleanApk (Threads $($clean.versionName), signed by Meta)"
Write-Host "[registers] merged  $CleanMerged (the dex comparison's clean side)"
Write-Host "[registers] patched $PatchedApk"

$diff = Invoke-DexDiff
$diff.Output | ForEach-Object { Write-Host "[registers] $_" }

if ($diff.ExitCode -ne 0) {
    Write-Host "[registers] FAIL: the dex comparison exited $($diff.ExitCode); see $ReportPath"
    $failed = $true
} else {
    Write-Host '[registers] static: every injected instruction stays inside its method, and the structure and contracts hold.'
}

if ($Serial) {
    Write-Host "[registers] running the device verifier on $Serial"
    $cleanTally = Invoke-AndroidVerifierTally -Adb $adbPath -Serial $Serial `
        -Local $cleanBase -Label 'clean'
    $patchedTally = Invoke-AndroidVerifierTally -Adb $adbPath -Serial $Serial `
        -Local $PatchedApk -Label 'patched'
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
    $keepReport = $reportInWork -and ($failed -or -not $completed) -and
        (Test-Path -LiteralPath $ReportPath -PathType Leaf)
    if ($keepReport) {
        Get-ChildItem -LiteralPath $work -Recurse -File -Filter '*.apk' -ErrorAction SilentlyContinue |
            Remove-Item -Force -ErrorAction SilentlyContinue
        Write-Host "[registers] the report is kept at $ReportPath"
    } else {
        Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
    }
}

# Success needs the try above to have run to its end. A launch error once left it early under a
# script-wide Continue, and the run fell through to the success line with nothing checked.
if ($failed -or -not $completed) { exit 1 }
Write-Host '[registers] success.'
exit 0

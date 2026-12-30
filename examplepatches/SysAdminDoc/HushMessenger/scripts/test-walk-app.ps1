<# Offline contracts for walk-app.ps1: the result a walk earns, and the receipts publish will and won't take. #>
[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
# Dot-sourcing walk-app.ps1 runs its param block in this scope, so nothing here may share a name with
# one of its parameters. Its main body is skipped when it's dot-sourced.
$contractScripts = $PSScriptRoot
. (Join-Path $contractScripts 'walk-app.ps1')
. (Join-Path $contractScripts 'walk-fixture.ps1')

$checks = 0
function Assert-WalkApp([bool]$Condition, [string]$Message) {
    if (-not $Condition) { throw $Message }
    $script:checks++
}

$work = Join-Path ([IO.Path]::GetTempPath()) ('hushmessenger-walk-app-' + [guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($work)
try {
    # The result a walk earns.
    Assert-WalkApp ((Resolve-WalkOutcome -Screens 12 -Crashes 1 -Problems @() -Full $true) -ceq 'FAIL') 'A crash during a full walk should earn FAIL.'
    Assert-WalkApp ((Resolve-WalkOutcome -Screens 12 -Crashes 0 -Problems @('fb-messenger://settings/montage would not open') -Full $true) -ceq 'FAIL') `
        'A screen that would not open should earn FAIL.'
    Assert-WalkApp ((Resolve-WalkOutcome -Screens 9 -Crashes 0 -Problems @() -Full $false) -ceq 'PARTIAL') 'A skipped screen should earn PARTIAL.'
    Assert-WalkApp ((Resolve-WalkOutcome -Screens 0 -Crashes 0 -Problems @() -Full $true) -ceq 'PARTIAL') 'A walk that opened no screen should earn PARTIAL.'
    Assert-WalkApp ((Resolve-WalkOutcome -Screens 10 -Crashes 0 -Problems @() -Full $true) -ceq 'PASS') 'A whole clean walk should earn PASS.'
    Assert-WalkApp ((Resolve-WalkOutcome -Screens 4 -Crashes 2 -Problems @() -Full $false) -ceq 'FAIL') 'A crash should outrank a skipped screen.'

    # What counts as skipped: the settings pages, the chat, or any default screen.
    Assert-WalkApp (@(Get-WalkSkips -SkipSettings $false -Thread '100000000000001' -Visit $WalkDefaultScreens).Count -eq 0) `
        'The default walk with a chat should leave nothing out.'
    $leftOut = @(Get-WalkSkips -SkipSettings $false -Thread '100000000000001' -Visit @($WalkDefaultScreens | Where-Object { $_ -ne 'fb-messenger://settings/montage' }))
    Assert-WalkApp ($leftOut.Count -eq 1 -and $leftOut[0] -ceq 'fb-messenger://settings/montage') 'Dropping a default screen should count as a skip.'
    Assert-WalkApp (@(Get-WalkSkips -SkipSettings $false -Thread '' -Visit $WalkDefaultScreens) -contains 'a chat (no -Thread)') 'A walk with no chat should count as a skip.'
    Assert-WalkApp (@(Get-WalkSkips -SkipSettings $true -Thread '1' -Visit $WalkDefaultScreens) -contains 'the Hush settings pages') 'Skipping settings should count as a skip.'
    Assert-WalkApp (@(Get-WalkSkips -SkipSettings $false -Thread '1' -Visit ($WalkDefaultScreens + 'fb-messenger://quicksnap')).Count -eq 0) `
        'An extra screen on top of the defaults should not count as a skip.'
    $unproven = @(Get-WalkSkips -SkipSettings $false -Thread '1' -Visit $WalkDefaultScreens -Unproven $true)
    Assert-WalkApp ($unproven.Count -eq 1 -and $unproven[0] -like 'proof the installed app was patched from -Bundle*') `
        'A -SkipPatch walk with no patch record of its bundle should count as a skip.'

    # The steps a walk opens: every required step for a full walk, asked from a caller whose own
    # $walkSteps would shadow the table if the functions read it by plain name (the first S22-ready walk planned nothing).
    function Get-ShadowedPlan {
        $walkSteps = @()
        return [pscustomobject]@{
            Plan = @(Get-WalkPlan -SkipSettings $false -Thread '100000000000001' -Visit $WalkDefaultScreens -AppliedPatches $WalkFixturePatches | ForEach-Object { $_.Id })
            Required = @(Get-WalkRequiredSteps -AppliedPatches $WalkFixturePatches)
            Chat = Get-WalkStepDefinition 'chat'
            Local = $walkSteps.Count
        }
    }
    $shadowed = Get-ShadowedPlan
    Assert-WalkApp ($shadowed.Plan.Count -eq 9 -and ($shadowed.Plan -join ' ') -ceq ($shadowed.Required -join ' ')) `
        "A full walk should plan every required step, in order (planned: $($shadowed.Plan -join ' '); required: $($shadowed.Required -join ' '))."
    Assert-WalkApp ($null -ne $shadowed.Chat -and $shadowed.Local -eq 0) "A caller's own `$walkSteps should neither hide the table nor be touched."
    $trimmed = @(Get-WalkPlan -SkipSettings $true -Thread '' -Visit @('fb-messenger://settings/montage', 'fb-messenger://quicksnap') -AppliedPatches $WalkFixturePatches)
    Assert-WalkApp ((@($trimmed | ForEach-Object { "$($_.Id):$($_.Kind)" }) -join ' ') -ceq 'inbox:inbox story-settings:link fb-messenger://quicksnap:extra') `
        "Skipping settings and the chat with one default link and one extra should plan the inbox and just those ($(@($trimmed | ForEach-Object { $_.Id }) -join ' '))."
    $noSheets = @(Get-WalkPlan -SkipSettings $false -Thread '1' -Visit $WalkDefaultScreens -AppliedPatches @('Hide Meta AI') | ForEach-Object { $_.Id })
    Assert-WalkApp ($noSheets.Count -eq 7 -and $noSheets -cnotcontains 'auto-reply') 'Without the sheet patches the sheets should not be planned.'
    # Each sheet step opens the category page its button sits on, by the id SettingsActivity uses.
    $settingsSource = Get-Content -Raw (Join-Path $PSScriptRoot '..\extensions\messenger\src\main\java\app\hushmessenger\extension\SettingsActivity.java')
    Assert-WalkApp ($settingsSource -match 'OPEN_EXTRA = "app\.hushmessenger\.open"' -and $WalkSectionExtra -ceq 'app.hushmessenger.open') `
        'The walk should open sections through the extra SettingsActivity reads.'
    foreach ($sheet in @($WalkSteps | Where-Object { $_.Kind -ceq 'sheet' })) {
        $key = @{ 'message-log' = 'message_log'; 'auto-reply' = 'auto_reply' }[$sheet.Id]
        Assert-WalkApp ($settingsSource -match ('\{"' + $key + '",[^\r\n]*"' + $sheet.Section + '"\},')) `
            "The $($sheet.Id) step should open the section holding $key, not '$($sheet.Section)'."
    }

    # A screenshot counts only as a PNG.
    $pngFile = Join-Path $work 'shot.png'
    [IO.File]::WriteAllBytes($pngFile, [byte[]](0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00))
    Assert-WalkApp (Test-WalkPng $pngFile) 'A PNG should count as a screenshot.'
    [IO.File]::WriteAllText($pngFile, 'screencap: error')
    Assert-WalkApp (-not (Test-WalkPng $pngFile)) 'An error message pulled as a screenshot should not count.'
    [IO.File]::WriteAllBytes($pngFile, [byte[]]@())
    Assert-WalkApp (-not (Test-WalkPng $pngFile) -and -not (Test-WalkPng (Join-Path $work 'none.png'))) 'An empty or missing screenshot should not count.'

    # Whether the APK the device ran is the one patched from the bundle.
    $patchedHash = 'c' * 64
    Assert-WalkApp ($null -eq (Get-WalkApkProblem -Installed $patchedHash -Patched $patchedHash)) 'The patched APK on the device should raise nothing.'
    Assert-WalkApp ((Get-WalkApkProblem -Installed ('d' * 64) -Patched $patchedHash) -like "the installed APK (dddd*) isn't the one patched*") `
        'Another APK on the device should be a problem.'
    foreach ($unread in @('', '/system/bin/sh: sha256sum: not found', ('C' * 64), ($patchedHash + "`n"))) {
        Assert-WalkApp ((Get-WalkApkProblem -Installed $unread -Patched $patchedHash) -like "couldn't read the installed APK's SHA-256*") `
            "An installed hash of '$unread' should read as unreadable."
    }
    Assert-WalkApp ($null -eq (Get-WalkApkProblem -Installed '' -Patched '')) 'With no patched APK to hold it to, the skip covers it, not a problem.'

    # The Desktop CLI's step list: 1.18.1 wrote patchingSteps, 1.19.0 writes stepResults.
    $goodSteps = @([pscustomobject]@{ step = 'PATCHING'; success = $true }, [pscustomobject]@{ step = 'REBUILDING'; success = $true })
    $badSteps = @([pscustomobject]@{ step = 'PATCHING'; success = $true }, [pscustomobject]@{ step = 'REBUILDING'; success = $false })
    Assert-WalkApp (Test-WalkPatchSteps -Report ([pscustomobject]@{ patchingSteps = $goodSteps })) 'A 1.18 result with good steps should pass.'
    Assert-WalkApp (Test-WalkPatchSteps -Report ([pscustomobject]@{ success = $true; stepResults = $goodSteps })) 'A 1.19 result with good steps should pass.'
    Assert-WalkApp (-not (Test-WalkPatchSteps -Report ([pscustomobject]@{ patchingSteps = $badSteps }))) 'A 1.18 result with a failed step should not pass.'
    Assert-WalkApp (-not (Test-WalkPatchSteps -Report ([pscustomobject]@{ success = $true; stepResults = $badSteps }))) 'A 1.19 result with a failed step should not pass.'
    Assert-WalkApp (-not (Test-WalkPatchSteps -Report ([pscustomobject]@{ success = $true }))) 'A result with no step list should not pass.'
    Assert-WalkApp (-not (Test-WalkPatchSteps -Report ([pscustomobject]@{ success = $true; stepResults = @() }))) 'A result with an empty step list should not pass.'

    # Reading the hash off sha256sum's output.
    $hashOut = "$patchedHash  /data/app/~~x==/com.facebook.orca-y==/base.apk"
    Assert-WalkApp ((Read-WalkSha256 @($hashOut)) -ceq $patchedHash) 'The hash line should give its hash.'
    Assert-WalkApp ((Read-WalkSha256 @('WARNING: linker: something adb printed first', $hashOut)) -ceq $patchedHash) `
        'A line before the hash should not hide it.'
    foreach ($noHash in @(@(), @('/system/bin/sh: sha256sum: not found'), @(('C' * 64) + '  base.apk'))) {
        Assert-WalkApp ((Read-WalkSha256 $noHash) -ceq '') "Output without a lowercase hash line ($($noHash -join ' | ')) should give no hash."
    }

    # The exit code each result ends with.
    Assert-WalkApp ((Get-WalkExitCode 'PASS') -eq 0 -and (Get-WalkExitCode 'PARTIAL') -eq 2 -and (Get-WalkExitCode 'FAIL') -eq 1) `
        'PASS, PARTIAL and FAIL should exit 0, 2 and 1.'
    Assert-WalkApp ((Get-WalkExitCode '') -eq 1 -and (Get-WalkExitCode 'pass') -eq 1) 'Anything but an exact PASS or PARTIAL should exit 1.'

    # Which crash buffer lines are a Messenger crash during the walk.
    $buffer = @(
        '1729560000.100  4321  4321 E AndroidRuntime: Process: com.facebook.orca, PID: 4321',
        '1729570000.100  4400  4400 E AndroidRuntime: FATAL EXCEPTION: main',
        '1729570000.101  4400  4400 E AndroidRuntime: Process: com.facebook.orca, PID: 4400',
        '1729570001.200  4500  4510 F DEBUG   : pid: 4500, tid: 4510, name: RenderThread  >>> com.facebook.orca:videoplayer <<<',
        '1729570002.300  4600  4600 E AndroidRuntime: Process: com.facebook.katana, PID: 4600',
        '1729570003.400  4700  4700 E AndroidRuntime: Process: com.facebook.orca.clone, PID: 4700',
        '--------- beginning of crash'
    )
    $seen = @(Select-WalkCrashes -Lines $buffer -Package 'com.facebook.orca' -SinceEpoch 1729569999)
    Assert-WalkApp ($seen.Count -eq 2) "A Java crash and a native crash of Messenger during the walk should count, and nothing else ($($seen.Count) counted)."
    Assert-WalkApp ($seen[0] -match 'PID: 4400' -and $seen[1] -match 'videoplayer') 'The counted crashes should be the walk-time Java and native ones.'
    Assert-WalkApp (@(Select-WalkCrashes -Lines $buffer -Package 'com.facebook.orca' -SinceEpoch 1729580000).Count -eq 0) 'A crash before the walk started should not count.'

    # The emulator's ARM translator aborting while it sets up a child Messenger forked (585's BloksDeviceGpuM probe on
    # the API 32 emulator, 2026-10-29, cut down) isn't Messenger's crash. Any other tombstone still counts, translator
    # frames or not, and so does a later tombstone that crash_dump writes under the same pid. Two dumps written at once
    # interleave their lines, so each frame belongs to its own dump's header, and a package whose name only starts with
    # Messenger's is someone else's abort.
    $translated = @(
        '1729570010.100  5000  4990 F libc    : Fatal signal 6 (SIGABRT), code -1 (SI_QUEUE) in tid 5000 (BloksDeviceGpuM), pid 5000 (BloksDeviceGpuM)',
        '1729570011.200  5003  5003 F DEBUG   : pid: 5000, tid: 5000, name: BloksDeviceGpuM  >>> com.facebook.orca <<<',
        '1729570011.201  5003  5003 F DEBUG   : Abort message: ''fdsan: attempted to close file descriptor 287, expected to be unowned, actually owned by unique_fd 0x7249c8312a54''',
        '1729570011.202  5003  5003 F DEBUG   :       #11 pc 00000000001a1976  /system/lib64/libndk_translation.so (ndk_translation::ResetCurrentGuestThreadAfterFork(ndk_translation::GuestThread*)+166) (BuildId: 0aa939b0529a9e922917788d475acf7f)',
        '1729570012.300  5103  5103 F DEBUG   : pid: 5100, tid: 5100, name: Thread-9  >>> com.facebook.orca <<<',
        '1729570012.301  5103  5103 F DEBUG   :       #13 pc 0000000000220b15  /system/lib64/libndk_translation.so (ndk_translation::(anonymous namespace)::RunGuestSyscallImpl(long, long, long, long, long, long, long)+2917)',
        '1729570013.400  5003  5003 F DEBUG   : pid: 5200, tid: 5200, name: main  >>> com.facebook.orca <<<',
        '1729570013.401  5003  5003 F DEBUG   :       #00 pc 0000000000012000  /data/app/com.facebook.orca/lib/arm64/libfb.so',
        '1729570014.500  5303  5303 F DEBUG   : pid: 5300, tid: 5300, name: BloksDeviceGpuM  >>> com.facebook.katana <<<',
        '1729570014.501  5303  5303 F DEBUG   :       #11 pc 00000000001a1976  /system/lib64/libndk_translation.so (ndk_translation::ResetCurrentGuestThreadAfterFork(ndk_translation::GuestThread*)+166)',
        '1729570015.600  5403  5403 F DEBUG   : pid: 5400, tid: 5400, name: BloksDeviceGpuM  >>> com.facebook.orca <<<',
        '1729570015.601  5503  5503 F DEBUG   : pid: 5500, tid: 5500, name: RenderThread  >>> com.facebook.orca <<<',
        '1729570015.602  5503  5503 F DEBUG   :       #00 pc 0000000000034000  /data/app/com.facebook.orca/lib/arm64/libgraphics.so',
        '1729570015.603  5403  5403 F DEBUG   :       #11 pc 00000000001a1976  /system/lib64/libndk_translation.so (ndk_translation::ResetCurrentGuestThreadAfterFork(ndk_translation::GuestThread*)+166)',
        '1729570016.700  5603  5603 F DEBUG   : pid: 5600, tid: 5600, name: BloksDeviceGpuM  >>> com.facebook.orca.x <<<',
        '1729570016.701  5603  5603 F DEBUG   :       #11 pc 00000000001a1976  /system/lib64/libndk_translation.so (ndk_translation::ResetCurrentGuestThreadAfterFork(ndk_translation::GuestThread*)+166)'
    )
    $counted = @(Select-WalkCrashes -Lines $translated -Package 'com.facebook.orca' -SinceEpoch 1729569999)
    Assert-WalkApp ($counted.Count -eq 3 -and $counted[0] -match 'Thread-9' -and $counted[1] -match 'pid: 5200' -and
        $counted[2] -match 'pid: 5500') `
        "Only the translator's fork-time aborts should be left out ($($counted.Count) counted: $($counted -join ' | '))."
    $aborts = @(Select-WalkTranslatorAborts -Lines $translated -Package 'com.facebook.orca' -SinceEpoch 1729569999)
    Assert-WalkApp ($aborts.Count -eq 2 -and $aborts[0] -match 'pid: 5000, .*BloksDeviceGpuM  >>> com\.facebook\.orca <<<' -and
        $aborts[1] -match 'pid: 5400, ') `
        "The translator's fork-time aborts of Messenger should be reported on their own ($($aborts.Count) found: $($aborts -join ' | '))."
    $late = @(Select-WalkTranslatorAborts -Lines $translated -Package 'com.facebook.orca' -SinceEpoch 1729570012)
    Assert-WalkApp ($late.Count -eq 1 -and $late[0] -match 'pid: 5400, ') `
        'A translator abort before the walk started should not be reported.'

    # The receipts those results produce, held to the gate the publish stage uses.
    $walkedBundle = Join-Path $work 'patches-0.26.0.mpp'
    [IO.File]::WriteAllText($walkedBundle, 'walk-app contract bundle')
    $walkedSha256 = (Get-FileHash -LiteralPath $walkedBundle -Algorithm SHA256).Hash.ToLowerInvariant()
    function Write-ContractReceipt([string]$Name, [string]$Result, [bool]$Full, [int]$Crashes, [string]$Sha, [string[]]$Problems,
        [string]$PatchedSha = ('0' * 64)) {
        $folder = Join-Path $work $Name
        $receipt = New-WalkFixture -Folder $folder -BundleSha256 $Sha -ApkSha256 ('0' * 64)
        $receipt.result = $Result; $receipt.full = $Full; $receipt.crashes = $Crashes; $receipt.problems = @($Problems)
        $receipt.patchedApkSha256 = $PatchedSha
        $receiptFile = Join-Path $folder 'walk-receipt.json'
        [IO.File]::WriteAllText($receiptFile, (ConvertTo-Json -InputObject $receipt -Depth 6) + "`n")
        return $receiptFile
    }
    $clean = Write-ContractReceipt 'pass' (Resolve-WalkOutcome -Screens 12 -Crashes 0 -Full $true) $true 0 $walkedSha256 @()
    $verdict = Test-WalkReceipt -Path $clean -BundlePath $walkedBundle
    Assert-WalkApp $verdict.Valid "A whole clean walk of this bundle should back a release ($($verdict.Reason))."
    $crashed = Write-ContractReceipt 'crash' (Resolve-WalkOutcome -Screens 12 -Crashes 1 -Full $false) $false 1 $walkedSha256 @('Messenger crashed during the walk')
    $verdict = Test-WalkReceipt -Path $crashed -BundlePath $walkedBundle
    Assert-WalkApp (-not $verdict.Valid -and $verdict.Reason -match 'FAIL') "A walk with a crash must not back a release ($($verdict.Reason))."
    $partial = Write-ContractReceipt 'skip' (Resolve-WalkOutcome -Screens 11 -Crashes 0 -Full $false) $false 0 $walkedSha256 @()
    $verdict = Test-WalkReceipt -Path $partial -BundlePath $walkedBundle
    Assert-WalkApp (-not $verdict.Valid -and $verdict.Reason -match 'PARTIAL') "A walk that skipped a screen must not back a release ($($verdict.Reason))."
    $elsewhere = Write-ContractReceipt 'other' 'PASS' $true 0 ('a' * 64) @()
    Assert-WalkApp (-not (Test-WalkReceipt -Path $elsewhere -BundlePath $walkedBundle).Valid) 'A clean walk of a different bundle must not back this one.'
    $unprovenWalk = Write-ContractReceipt 'unproven' 'PASS' $true 0 $walkedSha256 @() ''
    Assert-WalkApp (-not (Test-WalkReceipt -Path $unprovenWalk -BundlePath $walkedBundle).Valid) `
        'A clean walk of an app nothing ties to this bundle must not back it.'
    $swapped = Write-ContractReceipt 'swapped' 'PASS' $true 0 $walkedSha256 @() ('e' * 64)
    Assert-WalkApp (-not (Test-WalkReceipt -Path $swapped -BundlePath $walkedBundle).Valid) `
        'A clean walk of an APK other than the one patched from this bundle must not back it.'

    # The patch names Desktop wrote: 1.19 plain names, 1.18.1 {name} objects.
    $resultFile = Join-Path $work 'patch-result.json'
    [IO.File]::WriteAllText($resultFile, '{"appliedPatches":["Auto reply","Keep a message log"],"failedPatches":[]}')
    Assert-WalkApp (((Read-WalkAppliedPatches $resultFile) -join '|') -ceq 'Auto reply|Keep a message log') 'Plain applied names should read.'
    [IO.File]::WriteAllText($resultFile, '{"appliedPatches":[{"name":"Auto reply"},{"name":""},{}]}')
    Assert-WalkApp (((Read-WalkAppliedPatches $resultFile) -join '|') -ceq 'Auto reply') 'Named objects should read, and nameless ones drop out.'
    [IO.File]::WriteAllText($resultFile, '{ not json')
    Assert-WalkApp (@(Read-WalkAppliedPatches $resultFile).Count -eq 0 -and @(Read-WalkAppliedPatches (Join-Path $work 'none.json')).Count -eq 0) `
        'An unreadable or missing result should give no patches.'

    # The component in front.
    $activities = @('  mResumedActivity: ActivityRecord{1a2b u0 com.android.launcher3/.Launcher t3}',
        '  topResumedActivity=ActivityRecord{9f8e u0 com.facebook.orca/.auth.StartScreenActivity t41}')
    Assert-WalkApp ((Read-WalkResumedComponent $activities) -ceq 'com.facebook.orca/.auth.StartScreenActivity') 'topResumedActivity should win.'
    Assert-WalkApp ((Read-WalkResumedComponent @('    ResumedActivity: ActivityRecord{77 u0 com.facebook.orca/app.hushmessenger.extension.SettingsActivity t9}')) -ceq `
        'com.facebook.orca/app.hushmessenger.extension.SettingsActivity') 'An older ResumedActivity line should read.'
    Assert-WalkApp ((Read-WalkResumedComponent @('no activity here')) -ceq '') 'Nothing in front should read as empty.'

    # Finding a button by its whole text.
    $sheetXml = '<hierarchy><node text="View log" class="android.widget.Button" enabled="true" bounds="[100,200][300,260]" />' +
        '<node text="View log later" enabled="true" bounds="[0,0][9,9]" /><node text="Close" enabled="false" bounds="[0,500][100,600]" /></hierarchy>'
    $center = Find-WalkNodeCenter -Xml $sheetXml -Text 'View log'
    Assert-WalkApp ($center[0] -eq 200 -and $center[1] -eq 230) "View log should be found at its center (got $($center -join ','))."
    Assert-WalkApp ($null -eq (Find-WalkNodeCenter -Xml $sheetXml -Text 'Close')) 'A disabled button should not be tapped.'
    Assert-WalkApp ($null -eq (Find-WalkNodeCenter -Xml $sheetXml -Text 'Edit replies') -and $null -eq (Find-WalkNodeCenter -Xml '' -Text 'View log')) `
        'A missing button or an empty dump should give nothing to tap.'

    # Messenger's chat restore prompt, as the S22 dumped it, and its icon-only Close.
    $restorePrompt = '<hierarchy><node text="" class="android.widget.Button" content-desc="Close" enabled="true" bounds="[11,87][146,222]" />' +
        '<node text="Restore now" class="android.widget.Button" content-desc="Restore now" enabled="true" bounds="[45,2023][1035,2158]" /></hierarchy>'
    Assert-WalkApp (Test-WalkRestorePrompt $restorePrompt) 'The restore prompt should read as the restore prompt.'
    Assert-WalkApp (-not (Test-WalkRestorePrompt (Get-WalkFixtureXml 'inbox')) -and -not (Test-WalkRestorePrompt '')) 'Other screens should not read as the restore prompt.'
    # The inbox once past the prompt, as the API 32 emulator dumped it: a "Restore chat history" banner with its own button.
    $banner = '<node text="Restore chat history. Restore now " class="android.view.ViewGroup" content-desc="Restore chat history. Restore now " enabled="true" bounds="[113,232][1038,438]" />' +
        '<node text="Restore now" class="android.widget.Button" content-desc="" enabled="true" bounds="[703,256][922,338]" />'
    Assert-WalkApp (-not (Test-WalkRestorePrompt (Get-WalkFixtureXml 'inbox' $banner))) 'The inbox with its restore banner should not read as the restore prompt.'
    Assert-WalkApp (Test-WalkRestorePrompt ('<hierarchy>' + $banner + '</hierarchy>')) 'A Restore now button away from the inbox should still read as the restore prompt.'
    Assert-WalkApp ($null -eq (Find-WalkNodeCenter -Xml $restorePrompt -Text 'Close')) 'Close has no text, so a text lookup should not find it.'

    # The keyboard an empty chat's composer opens, as the API 32 emulator's dumpsys input_method showed it.
    Assert-WalkApp (Test-WalkKeyboardShown @('  mServedView=com.facebook.orca...', '  mInputShown=true mShowRequested=true')) 'An open keyboard should read as shown.'
    Assert-WalkApp (-not (Test-WalkKeyboardShown @('  mInputShown=false'))) 'A closed keyboard should not read as shown.'
    Assert-WalkApp (-not (Test-WalkKeyboardShown @())) 'No dumpsys output should not read as a keyboard.'

    # The empty chat's keyboard came up after the walk checked for it, so the first dump failed (emulator, 2026-10-29).
    $settle = @{ Closes = 0; Reads = 0 }
    $late = Read-WalkSettledScreen -CloseKeyboard { $settle.Closes++ } -ReadScreen { $settle.Reads++; if ($settle.Reads -gt 1) { '<hierarchy/>' } else { '' } }
    Assert-WalkApp ($late -eq '<hierarchy/>' -and $settle.Closes -eq 2) "A failed dump should close the keyboard and dump again ($($settle.Closes) closes)."
    $settle = @{ Closes = 0; Reads = 0 }
    $never = Read-WalkSettledScreen -CloseKeyboard { $settle.Closes++ } -ReadScreen { $settle.Reads++; '' }
    Assert-WalkApp ($never -eq '' -and $settle.Reads -eq 3) "A screen that never dumps should give up after three tries ($($settle.Reads) reads)."

    # The walk's own judgment of a step, the same one publish makes again.
    $mainStep = Get-WalkStepDefinition 'settings-home'
    Assert-WalkApp ($null -eq (Test-WalkStepScreen -Definition $mainStep -Activity 'com.facebook.orca/app.hushmessenger.extension.SettingsActivity' -Xml (Get-WalkFixtureXml 'settings-home'))) `
        'The main page should pass its own step.'
    Assert-WalkApp ((Test-WalkStepScreen -Definition $mainStep -Activity 'com.facebook.orca/app.hushmessenger.extension.SettingsActivity' -Xml (Get-WalkFixtureXml 'settings-choices')) -like "*doesn't show what it should*") `
        'The Your choices page should not pass for the main page step.'
    # A category page's bar reads "Privacy" and its tabs hold a Privacy button, which the main page's step must not take
    # for its own bar and Privacy row.
    $privacyPage = (Get-WalkFixtureXml 'settings-home') -replace 'text="HushMessenger"', 'text="Privacy"'
    Assert-WalkApp ((Test-WalkStepScreen -Definition $mainStep -Activity 'com.facebook.orca/app.hushmessenger.extension.SettingsActivity' -Xml $privacyPage) -like "*doesn't show what it should*") `
        'The Privacy page should not pass for the main page step.'
    # The bar alone, with the category rows missing, is a broken main page.
    $noRows = (Get-WalkFixtureXml 'settings-home') -replace 'content-desc="Privacy"', 'content-desc=""'
    Assert-WalkApp ((Test-WalkStepScreen -Definition $mainStep -Activity 'com.facebook.orca/app.hushmessenger.extension.SettingsActivity' -Xml $noRows) -like "*doesn't show what it should*") `
        'A main page without its category rows should not pass.'
    # The redesigned page as the S22 dumped it on 64f5ba19 (its bar and first group, trimmed).
    $redesigned = '<?xml version=''1.0'' encoding=''UTF-8'' standalone=''yes'' ?><hierarchy rotation="0"><node index="0" text="" resource-id="" class="android.widget.LinearLayout" package="com.facebook.orca" content-desc="" checkable="false" checked="false" clickable="false" enabled="true" focusable="false" focused="false" scrollable="false" long-clickable="false" password="false" selected="false" bounds="[0,0][1080,2316]">' +
        '<node index="0" text="" resource-id="" class="android.widget.ImageButton" package="com.facebook.orca" content-desc="Back" checkable="false" checked="false" clickable="true" enabled="true" focusable="true" focused="false" scrollable="false" long-clickable="false" password="false" selected="false" bounds="[11,98][146,233]" />' +
        '<node index="1" text="HushMessenger" resource-id="" class="android.widget.TextView" package="com.facebook.orca" content-desc="" checkable="false" checked="false" clickable="false" enabled="true" focusable="false" focused="false" scrollable="false" long-clickable="false" password="false" selected="false" bounds="[270,132][934,198]" />' +
        '<node index="2" text="" resource-id="" class="android.widget.ImageButton" package="com.facebook.orca" content-desc="Search settings" checkable="false" checked="false" clickable="true" enabled="true" focusable="true" focused="false" scrollable="false" long-clickable="false" password="false" selected="false" bounds="[934,98][1069,233]" />' +
        '<node index="3" text="Privacy" resource-id="" class="android.widget.TextView" package="com.facebook.orca" content-desc="" checkable="false" checked="false" clickable="false" enabled="true" focusable="false" focused="false" scrollable="false" long-clickable="false" password="false" selected="false" bounds="[45,641][1035,740]" />' +
        '<node index="4" text="" resource-id="" class="android.widget.Button" package="com.facebook.orca" content-desc="Privacy" checkable="false" checked="false" clickable="true" enabled="true" focusable="true" focused="false" scrollable="false" long-clickable="false" password="false" selected="false" bounds="[45,740][1035,886]"><node index="0" text="Privacy" resource-id="" class="android.widget.TextView" package="com.facebook.orca" content-desc="" checkable="false" checked="false" clickable="false" enabled="true" focusable="false" focused="false" scrollable="false" long-clickable="false" password="false" selected="false" bounds="[197,785][911,841]" /></node>' +
        '</node></hierarchy>'
    Assert-WalkApp ($null -eq (Test-WalkStepScreen -Definition $mainStep -Activity 'com.facebook.orca/app.hushmessenger.extension.SettingsActivity' -Xml $redesigned)) `
        'The redesigned main page, as the S22 showed it, should pass its own step.'
    # The emulator's first walk of the redesign: the Privacy row had new settings, so TalkBack's name read "Privacy. New".
    $newMark = $redesigned -replace 'content-desc="Privacy"', 'content-desc="Privacy. New"'
    Assert-WalkApp ($null -eq (Test-WalkStepScreen -Definition $mainStep -Activity 'com.facebook.orca/app.hushmessenger.extension.SettingsActivity' -Xml $newMark)) `
        'A Privacy row marked new should still pass the main page step.'

    # A patched APK is used again only for the same bundle, stock APK and key, and only while it's unchanged.
    $patchDir = Join-Path $work 'patched'
    [void][IO.Directory]::CreateDirectory($patchDir)
    $stockFile = Join-Path $work 'messenger-585.0-347015062.apk'
    [IO.File]::WriteAllText($stockFile, 'stock contract apk')
    $keyFile = Join-Path $work 'walk.keystore'
    [IO.File]::WriteAllText($keyFile, 'contract key')
    $patchedFile = Join-Path $patchDir 'hushmessenger-walk.apk'
    [IO.File]::WriteAllText($patchedFile, 'patched contract apk')
    $sameInputs = Get-WalkPatchInputs -BundlePath $walkedBundle -StockApk $stockFile -KeystorePath $keyFile -Alias 'Morphe'
    Assert-WalkApp ($null -eq (Find-WalkPatched -Destination $patchDir -Inputs $sameInputs)) 'An APK with no record of what made it should be patched again.'
    Save-WalkPatchInputs -Destination $patchDir -Inputs $sameInputs
    Assert-WalkApp (-not $sameInputs.Contains('apk')) 'Saving the record should leave the inputs it was given alone.'
    Assert-WalkApp ((Find-WalkPatched -Destination $patchDir -Inputs $sameInputs) -ceq $patchedFile) 'The APK patched from the same inputs should be used again.'
    $recordedApk = (Get-FileHash -LiteralPath $patchedFile -Algorithm SHA256).Hash.ToLowerInvariant()
    Assert-WalkApp ((Find-WalkPatchRecord -Destination $patchDir -BundleSha256 $walkedSha256) -ceq $recordedApk) `
        'A -SkipPatch walk should find the APK patched from its bundle.'
    Assert-WalkApp ((Find-WalkPatchRecord -Destination $patchDir -BundleSha256 ('a' * 64)) -ceq '') 'A -SkipPatch walk of another bundle should find no patch record.'
    Assert-WalkApp ((Find-WalkPatchRecord -Destination $work -BundleSha256 $walkedSha256) -ceq '') 'A folder with no patch record should give none.'
    $newlineDir = Join-Path $work 'newline-record'
    New-Item -ItemType Directory -Path $newlineDir | Out-Null
    [IO.File]::WriteAllText((Join-Path $newlineDir 'patch-inputs.json'), (@{ bundle = $walkedSha256; apk = $recordedApk + "`n" } | ConvertTo-Json))
    Assert-WalkApp ((Find-WalkPatchRecord -Destination $newlineDir -BundleSha256 $walkedSha256) -ceq '') 'A recorded APK hash with a newline after it should prove nothing.'
    $otherAlias = Get-WalkPatchInputs -BundlePath $walkedBundle -StockApk $stockFile -KeystorePath $keyFile -Alias 'Other'
    Assert-WalkApp ($null -eq (Find-WalkPatched -Destination $patchDir -Inputs $otherAlias)) 'Another key alias should patch again.'
    $otherBundle = Join-Path $work 'patches-0.26.1.mpp'
    [IO.File]::WriteAllText($otherBundle, 'another contract bundle')
    $otherInputs = Get-WalkPatchInputs -BundlePath $otherBundle -StockApk $stockFile -KeystorePath $keyFile -Alias 'Morphe'
    Assert-WalkApp ($null -eq (Find-WalkPatched -Destination $patchDir -Inputs $otherInputs)) 'Another bundle should patch again.'
    [IO.File]::WriteAllText($patchedFile, 'patched contract apk, changed')
    Assert-WalkApp ($null -eq (Find-WalkPatched -Destination $patchDir -Inputs $sameInputs)) 'An APK changed since its patch should be patched again.'
    [IO.File]::WriteAllText((Join-Path $patchDir 'patch-inputs.json'), '{ not json')
    Assert-WalkApp ($null -eq (Find-WalkPatched -Destination $patchDir -Inputs $sameInputs)) 'An unreadable record should patch again.'
    Assert-WalkApp ((Find-WalkPatchRecord -Destination $patchDir -BundleSha256 $walkedSha256) -ceq '') 'An unreadable record should prove nothing.'

    # The stock APK a walk patches is the build the device already has.
    $dumpsys = @('Packages:', '  Package [com.facebook.orca] (5d1c0e2):', '    versionCode=347015065 minSdk=28 targetSdk=35', '    versionName=585.0.0.53.94')
    Assert-WalkApp ((Read-WalkVersionCode $dumpsys) -ceq '347015065') 'dumpsys package should give the installed versionCode.'
    Assert-WalkApp ((Read-WalkVersionCode @('Unable to find package: com.facebook.orca')) -ceq '') 'A package that is not installed should read as no versionCode.'
    $fixtureDir = Join-Path $work 'fixtures'
    [void][IO.Directory]::CreateDirectory($fixtureDir)
    foreach ($fixtureName in 'messenger-585.0-347014974.apk', 'messenger-585.0-347015062.apk', 'messenger-585.0-347015065.apk') {
        [IO.File]::WriteAllText((Join-Path $fixtureDir $fixtureName), 'stock contract apk')
    }
    Assert-WalkApp ((Split-Path -Leaf (Select-WalkFixtureApk -Directory $fixtureDir -InstalledCode '347015062')) -ceq 'messenger-585.0-347015062.apk') `
        'The fixture of the installed build should be patched, not the newest one.'
    Assert-WalkApp ((Split-Path -Leaf (Select-WalkFixtureApk -Directory $fixtureDir -InstalledCode '')) -ceq 'messenger-585.0-347015065.apk') `
        'With Messenger not installed, the newest fixture should be patched.'
    # 591's highest code is a 32-bit build, so the newest 64-bit one is taken over it.
    $abiDir = Join-Path $work 'fixtures-abi'
    [void][IO.Directory]::CreateDirectory($abiDir)
    foreach ($abiApk in @(@('messenger-591.1-348119575.apk', 'arm64-v8a'), @('messenger-591.1-348119580.apk', 'armeabi-v7a'))) {
        $abiZip = [IO.Compression.ZipFile]::Open((Join-Path $abiDir $abiApk[0]), 'Create')
        [void]$abiZip.CreateEntry("lib/$($abiApk[1])/libcontract.so"); $abiZip.Dispose()
    }
    Assert-WalkApp ((Split-Path -Leaf (Select-WalkFixtureApk -Directory $abiDir -InstalledCode '')) -ceq 'messenger-591.1-348119575.apk') `
        'The newest 64-bit build should be patched over a newer 32-bit one.'
    $noMatch = try { Select-WalkFixtureApk -Directory $fixtureDir -InstalledCode '346817024'; '' } catch { $_.Exception.Message }
    Assert-WalkApp ($noMatch -like '*build 346817024*' -and $noMatch -like '*347014974, 347015062, 347015065*' -and $noMatch -like '*-Apk*') `
        "A device build no fixture matches should be refused, naming the fixtures and -Apk: $noMatch"
    $prefixOnly = try { Select-WalkFixtureApk -Directory $fixtureDir -InstalledCode '34701506'; '' } catch { $_.Exception.Message }
    Assert-WalkApp ($prefixOnly -like '*build 34701506,*') 'A code that is only the start of a fixture code should not match it.'

    # A device a retarget left on an older build is moved up in place, unless its own build goes back on after the walk.
    $upgraded = Select-WalkFixtureApk -Directory $fixtureDir -InstalledCode '346817024' -AllowUpgrade
    Assert-WalkApp ((Split-Path -Leaf $upgraded) -ceq 'messenger-585.0-347015065.apk') `
        'A build older than every fixture should be moved up to the newest one when nothing goes back on it after.'
    $newerBuildRefusal = try { Select-WalkFixtureApk -Directory $fixtureDir -InstalledCode '347999999' -AllowUpgrade; '' } catch { $_.Exception.Message }
    Assert-WalkApp ($newerBuildRefusal -like '*build 347999999*') 'A build newer than every fixture should still be refused, since the install would downgrade it.'
    $betweenRefusal = try { Select-WalkFixtureApk -Directory $fixtureDir -InstalledCode '347015000' -AllowUpgrade; '' } catch { $_.Exception.Message }
    Assert-WalkApp ($betweenRefusal -like '*build 347015000*') 'A build between the fixtures is no retarget leftover, so it should still be refused.'
    $walkConfig = [pscustomobject]@{ HushMessenger = [pscustomobject]@{
        walk = [pscustomobject]@{ 'com.facebook.orca' = @('PHONE1', 'EMU1') }
        restore = @('PHONE1')
        models = [pscustomobject]@{ PHONE1 = 'SM-TEST'; EMU1 = 'sdk_test' }
        threads = [pscustomobject]@{ PHONE1 = '100000000000001'; EMU1 = '100000000000002' }
        users = [pscustomobject]@{ EMU1 = '10' }
        keys = [pscustomobject]@{ default = [pscustomobject]@{ Keystore = 'walk.keystore'; KeyAlias = 'Morphe'; KeystorePassword = '' } }
    } }
    $walkLeases = Join-Path $work 'leases'
    [void][IO.Directory]::CreateDirectory($walkLeases)
    $walkFixtureCodes = @('347014974', '347015062', '347015065')
    $leftBehind = Select-WalkDevice -Config $walkConfig -Package 'com.facebook.orca' -Attached @('PHONE1', 'EMU1') -LeaseDirectory $walkLeases `
        -FixtureCodes $walkFixtureCodes -ReadInstalledCode { param($candidate, $model) '346817024' }
    Assert-WalkApp ($leftBehind.Serial -ceq 'EMU1' -and -not $leftBehind.Restore) `
        "A walk-list device with no restore choice on an older build should be walked, not passed over (got $($leftBehind.Serial))."
    Assert-WalkApp ($leftBehind.User -ceq '10') "The walk list's users entry should name the Android user the device is walked as (got '$($leftBehind.User)')."
    Assert-WalkApp (@($leftBehind.Skipped).Count -eq 1 -and $leftBehind.Skipped[0] -like 'PHONE1 has Messenger build 346817024*goes back on*') `
        "A restore device on an older build should be passed over, saying why: $($leftBehind.Skipped -join ' | ')"
    $aheadRefusal = try {
        Select-WalkDevice -Config $walkConfig -Package 'com.facebook.orca' -Attached @('PHONE1', 'EMU1') -LeaseDirectory $walkLeases `
            -FixtureCodes $walkFixtureCodes -ReadInstalledCode { param($candidate, $model) '347999999' } | Out-Null
        ''
    } catch { $_.Exception.Message }
    Assert-WalkApp ($aheadRefusal -like 'No walk device is free*EMU1 has Messenger build 347999999*') `
        "Devices on a build newer than the fixtures should all be passed over: $aheadRefusal"
    # A signed-out Messenger is passed over before anything is patched, and the reader gets the walk user.
    $signedOutUsers = [Collections.Generic.List[string]]::new()
    $signedOutPick = Select-WalkDevice -Config $walkConfig -Package 'com.facebook.orca' -Attached @('PHONE1', 'EMU1') -LeaseDirectory $walkLeases `
        -ReadSignedOut { param($candidate, $model, $user) $signedOutUsers.Add("${candidate}:$user"); $candidate -ceq 'PHONE1' }
    Assert-WalkApp ($signedOutPick.Serial -ceq 'EMU1' -and @($signedOutPick.Skipped).Count -eq 1 -and
        $signedOutPick.Skipped[0] -like "PHONE1's Messenger is signed out*") `
        "A signed-out device should be passed over for the next one, saying why (got $($signedOutPick.Serial): $($signedOutPick.Skipped -join ' | '))."
    Assert-WalkApp (($signedOutUsers -join ',') -ceq 'PHONE1:,EMU1:10') "The sign-in read should get each device's walk user (got $($signedOutUsers -join ','))."
    $loginFront = '  topResumedActivity=ActivityRecord{1a2b3c u10 com.facebook.orca/com.facebook.messaging.accountlogin.AccountLoginActivity t42}'
    $inboxFront = '  topResumedActivity=ActivityRecord{1a2b3c u10 com.facebook.orca/com.facebook.messenger.neue.MainActivity t42}'
    $otherLogin = '  topResumedActivity=ActivityRecord{1a2b3c u0 com.spotify.music/com.spotify.sdk.android.auth.LoginActivity t43}'
    Assert-WalkApp (Test-WalkLoginActivity -Lines @('ACTIVITY MANAGER ACTIVITIES', $loginFront) -Package 'com.facebook.orca') `
        "Messenger's AccountLoginActivity in front should read as signed out."
    Assert-WalkApp (-not (Test-WalkLoginActivity -Lines @($inboxFront) -Package 'com.facebook.orca')) 'The inbox in front should read as signed in.'
    Assert-WalkApp (-not (Test-WalkLoginActivity -Lines @($otherLogin) -Package 'com.facebook.orca')) "Another app's login screen should not read as Messenger signed out."
    # The S22's signed-in inbox resumes as StartScreenActivity, so the login can only show in the dump there.
    $startFront = '    topResumedActivity=ActivityRecord{118950740 u10 com.facebook.orca/.auth.StartScreenActivity t29453}'
    Assert-WalkApp (-not (Test-WalkLoginActivity -Lines @($startFront) -Package 'com.facebook.orca')) 'StartScreenActivity alone should not read as signed out.'
    Assert-WalkApp (Test-WalkLoginScreen '<hierarchy><node text="Mobile number or email" enabled="true" bounds="[0,0][9,9]" /></hierarchy>') `
        "A dump with Messenger's login field should read as signed out."
    Assert-WalkApp (-not (Test-WalkLoginScreen '<hierarchy><node content-desc="New message" bounds="[0,0][9,9]" /></hierarchy>')) 'An inbox dump should read as signed in.'

    # Appear on top, as appops get printed it on the S22 (user 10): allowed, the chat link opened a chat head.
    Assert-WalkApp ((Get-WalkOverlayToPutBack @('SYSTEM_ALERT_WINDOW: default; time=+52s440ms ago; rejectTime=+52s980ms ago (running)')) -ceq 'default') `
        'A default overlay should be turned off for the walk and put back as default.'
    Assert-WalkApp ((Get-WalkOverlayToPutBack @('SYSTEM_ALERT_WINDOW: allow; time=+3m56s ago')) -ceq 'allow') 'An allowed overlay should be put back as allow.'
    Assert-WalkApp ((Get-WalkOverlayToPutBack @('SYSTEM_ALERT_WINDOW: deny; time=+1m1s450ms ago; rejectTime=+')) -ceq '') 'An overlay already off should be left alone.'
    Assert-WalkApp ((Get-WalkOverlayToPutBack @('SYSTEM_ALERT_WINDOW: ignore')) -ceq '') 'An ignored overlay should be left alone.'
    Assert-WalkApp ((Get-WalkOverlayToPutBack @('No operations.')) -ceq 'default') 'An op never set should be put back as default.'
    Assert-WalkApp ((Get-WalkOverlayToPutBack @('error: device offline')) -ceq '') 'Output with no mode should leave the overlay alone.'
    Assert-WalkApp ((Get-WalkOverlayToPutBack @('Uid mode: SYSTEM_ALERT_WINDOW: allow', 'SYSTEM_ALERT_WINDOW: deny; time=+1s ago')) -ceq '') `
        "The package's own mode should count, not the uid mode."

    Write-Host "walk-app contracts passed ($checks checks)"
} finally {
    $temp = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
    if (-not ([IO.Path]::GetFullPath($work)).StartsWith($temp, [StringComparison]::OrdinalIgnoreCase)) { throw 'Unsafe walk-app fixture cleanup path.' }
    Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
}

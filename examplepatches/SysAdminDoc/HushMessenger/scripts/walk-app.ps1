<#
.SYNOPSIS
    Walk the whole patched app on a leased phone or an emulator and leave a walk receipt.

.DESCRIPTION
    release/release.ps1's publish stage refuses a bundle without a receipt that a whole-app walk of
    that exact bundle left (walk-receipt.ps1). This runs the walk: it patches Messenger from the
    bundle with the Morphe Desktop CLI, installs it in place on the device, walks every step in
    $WalkSteps (a chat, both Hush settings pages, the message log and auto reply sheets when those
    patches are in, and each patched screen), watches the crash buffer for a Messenger crash (Java
    or native), and writes walk-receipt.json with New-WalkReceipt. The receipt names the SHA-256 of
    the .mpp the walked APK was patched with, which is what publish holds it to.

    The result the walk writes, and the exit code it ends with:
      PASS      0  the whole app was walked, every step reached its own screen, no crash.
      PARTIAL   2  a settings page, the chat or one of the default screens was left out, or a
                   -SkipPatch walk found no record that the installed app was patched from -Bundle.
      FAIL      1  a Messenger crash, a step that didn't reach its own screen, a crash buffer that
                   couldn't be read, or an installed APK that isn't the one patched from -Bundle.
    Only a PASS backs a release.

    A step passes when Messenger is in front on the activity the step expects and the UI dump shows
    the step's marker, no login or Restore prompt, and a screen no earlier step showed. Each step's
    screenshot and UI dump go to steps/<id>.png and steps/<id>.xml beside the receipt, which hashes
    them, and publish reads them again. Below Android 13 the message log's window is FLAG_SECURE and
    screencap can't take it, so that step keeps its window's dumpsys entry (steps/<id>.window.txt).

    Screens open by their fb-messenger:// links (am start -W -a VIEW -d ...), the inbox through
    its launcher activity, and the chat by -Thread, the user id of a chat on the signed-in account. The chat goes first: opening it by its
    link gets past the "Restore your Facebook chats" prompt Messenger shows after an update. A prompt
    in front of a later screen is never tapped either. It gets stepped around the same way: the chat
    link, then the step opened again (the inbox by reordering its launcher activity to the front). The settings pages open through SettingsEntry, which hands SettingsActivity the page extra the restart button uses.
    With Appear on top allowed, Messenger opens a chat link as a chat head over the launcher instead of its
    chat screen, so a walk with a chat turns it off (appops SYSTEM_ALERT_WINDOW deny) and puts it back after.

    Device safety: the walk takes an exclusive serial lease in the shared lease folder and gives it
    back when it's done. It stops on a lock screen instead of unlocking, wakes the screen with
    KEYCODE_WAKEUP only, never changes the stay-awake setting and never sends sleep or power. It
    never uninstalls or clears Messenger. An install that can't update the app in place is reported,
    not forced past. It taps only inside Hush settings: a sheet's button and its Close or Cancel,
    each found by its text in a dump taken right before the tap. It never taps Messenger's own
    screens, so it never answers the Restore prompt, and Messenger's notification prompt gets one
    Back, never an answer.

    Before every tap, swipe or key it checks Messenger or that prompt is in front, and anything else
    there stops the walk as PARTIAL with its receipt. -RestoreApp keeps a copy of the installed Messenger first and
    puts it back after the walk, with its overlay and notification grants as they were. Without
    -Serial the walk takes the first free device on HushMessenger's walk list in HUSH_RELEASE_CONFIG,
    with that device's key, model, chat, Android user and restore choice from the same file. It passes over one
    whose Messenger build has no stock APK in HUSH_NATIVE_FIXTURES and says so, except a device with
    no restore choice whose build is older than every fixture (a retarget left it behind): that one
    gets the newest fixture, installed over its build in place. -ListedSerial walks one device off
    that list.

.EXAMPLE
    scripts/walk-app.ps1 -Serial <adb serial> -ExpectedModel SM-S908U1 -Keystore <key the installed app uses> -Thread <user id>

.EXAMPLE
    # The release walk, of the bundle the build stage staged:
    scripts/walk-app.ps1 -Serial emulator-5596 -ExpectedModel sdk_gphone64_x86_64 -Keystore <key> -Thread <user id> -Bundle build/release/0.26.0/assets/patches-0.26.0.mpp
#>
[CmdletBinding()]
param(
    [string]$Serial,
    [string]$ExpectedModel = $env:HUSHMESSENGER_EXPECTED_DEVICE_MODEL,
    # It goes into remote shell lines, so only an Android package name is taken.
    [ValidatePattern('^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$')][string]$Package = 'com.facebook.orca',
    # The Android user Messenger is installed for, passed to every am, pm, appops and install as --user. Unset, the
    # walk list's users entry for the device, else the device's own default. A phone that keeps Messenger only in a
    # work profile needs that profile's user (often 10), or the walk opens and installs for the wrong one.
    [ValidatePattern('^\d*$')][string]$AndroidUser,
    # The bundle to patch with, named in the receipt. Unset, the one Gradle built for this checkout's version.
    [string]$Bundle,
    # Stock Messenger to patch. Unset, the messenger-*-<code>.apk in HUSH_NATIVE_FIXTURES of the build the
    # device has installed (Select-WalkFixtureApk), or the newest one when Messenger isn't installed or,
    # without -RestoreApp, is on a build older than every fixture.
    [string]$Apk,
    # The user id of a chat on the signed-in account. Without it the chat isn't walked and the walk is PARTIAL.
    [string]$Thread = $env:HUSHMESSENGER_WALK_THREAD,
    # The patched screens to open, each a link. Leaving out one of the defaults makes the walk PARTIAL,
    # and a link that won't open fails it.
    [string[]]$Visit,
    # Walk the app that's already installed instead of patching and installing a fresh one. It backs a
    # release only when it's the APK an earlier walk patched from -Bundle into -OutDir.
    [switch]$SkipPatch,
    # Leave the Hush settings pages out. Makes the walk PARTIAL, not a release walk.
    [switch]$SkipSettings,
    # Put the Messenger that was installed before the walk back afterward, for a phone someone uses every day.
    [switch]$RestoreApp,
    # The release config whose HushMessenger walk list picks the device when -Serial isn't given.
    [string]$ReleaseConfig = $env:HUSH_RELEASE_CONFIG,
    # Without -Serial: walk this device from the walk list, with its key, model, chat, Android user and restore choice.
    [string]$ListedSerial,
    [int]$SettleSeconds = 4,
    [string]$OutDir = (Join-Path ([IO.Path]::GetTempPath()) 'hushmessenger-walk'),
    # The key the installed Messenger is signed with, so the build installs over it in place.
    [string]$Keystore = $env:HUSHMESSENGER_KEYSTORE,
    [string]$KeyAlias = 'Morphe',
    [string]$KeystorePassword = $env:HUSHMESSENGER_KEYSTORE_PASSWORD,
    [string]$DesktopJar,
    [string]$Java,
    [string]$Adb,
    # The folder the device leases live in, shared with every other tool that drives these devices.
    [string]$LeaseDirectory = $env:HUSHMESSENGER_DEVICE_LEASE_DIR,
    # The checkout whose bundle is walked, the one holding this script unless given.
    [string]$Root
)

$ErrorActionPreference = 'Stop'

. (Join-Path $PSScriptRoot 'walk-receipt.ps1')

# The device got busy (someone else's app in front), so the walk stops where it is. Not
# OperationCanceledException: PowerShell reads that one as a stopped pipeline and skips every catch.
class WalkBusyException : Exception { WalkBusyException([string]$Message) : base($Message) {} }

# The Messenger screens that open by link: its own settings (where the HushMessenger row sits) and its
# story and contact settings. The inbox opens through its launcher activity, the chat by -Thread.
$WalkDefaultScreens = [string[]]@($WalkSteps | Where-Object { $_.Kind -ceq 'link' } | ForEach-Object { $_.Link })
# SettingsActivity isn't exported, so adb opens it through the entry other apps use, which passes on the two extras below.
$WalkSettingsEntry = 'app.hushmessenger.extension.SettingsEntry'
$WalkPageExtra = 'app.hushmessenger.page'
# SettingsActivity.OPEN_EXTRA: a sheet step opens the category page holding its button.
$WalkSectionExtra = 'app.hushmessenger.open'

function Resolve-WalkOutcome {
    <#
    .SYNOPSIS
        The result a walk earns from what it saw. A crash or an unopened screen fails it, a skipped
        part makes it partial, and only a whole clean walk passes.
    #>
    param(
        [int]$Screens,
        [int]$Crashes,
        [string[]]$Problems = @(),
        [Parameter(Mandatory = $true)][bool]$Full
    )
    if ($Crashes -gt 0 -or @($Problems).Count -gt 0) { return 'FAIL' }
    if (-not $Full -or $Screens -lt 1) { return 'PARTIAL' }
    return 'PASS'
}

function Get-WalkPlan {
    <#
    .SYNOPSIS
        The steps a walk with these choices opens, in walk order: $WalkSteps less what it leaves out,
        then any -Visit link beyond the defaults as an extra step the receipt doesn't record.
    #>
    param([bool]$SkipSettings, [string]$Thread, [string[]]$Visit = @(), [string[]]$AppliedPatches = @())
    $plannedSteps = [Collections.Generic.List[object]]::new()
    foreach ($definition in $script:WalkSteps) {
        if ($definition.Kind -ceq 'chat' -and [string]::IsNullOrWhiteSpace($Thread)) { continue }
        if ($definition.Kind -in 'settings', 'sheet' -and $SkipSettings) { continue }
        if ($definition.Kind -ceq 'sheet' -and $AppliedPatches -cnotcontains $definition.Patch) { continue }
        if ($definition.Kind -ceq 'link' -and $Visit -cnotcontains $definition.Link) { continue }
        $plannedSteps.Add($definition)
    }
    foreach ($link in @($Visit | Where-Object { $WalkDefaultScreens -cnotcontains $_ })) {
        $plannedSteps.Add([pscustomobject]@{ Id = $link; Kind = 'extra'; Link = $link; Activity = $WalkMessengerComponent; Marker = $WalkMessengerNodes })
    }
    return $plannedSteps.ToArray()
}

function Get-WalkSkips {
    <#
    .SYNOPSIS
        The parts of the app a walk with these choices leaves out. Any at all and it isn't the whole app.
    #>
    param([bool]$SkipSettings, [string]$Thread, [string[]]$Visit = @(), [string[]]$DefaultScreens = $WalkDefaultScreens,
        [bool]$Unproven = $false)
    $skips = [Collections.Generic.List[string]]::new()
    if ($Unproven) { $skips.Add('proof the installed app was patched from -Bundle (no patch of it recorded in -OutDir)') }
    if ($SkipSettings) { $skips.Add('the Hush settings pages') }
    if ([string]::IsNullOrWhiteSpace($Thread)) { $skips.Add('a chat (no -Thread)') }
    foreach ($screen in $DefaultScreens) { if ($Visit -cnotcontains $screen) { $skips.Add($screen) } }
    return [string[]]$skips
}

# An x86_64 emulator runs Messenger's arm64 code through its ARM translator, libndk_translation. A child process
# Messenger forks can abort inside that translator while it sets the child up, before any Messenger code runs there
# (fdsan in ResetCurrentGuestThreadAfterFork, from Meta's BloksDeviceGpuM probe in 585). A phone has no translator.
$WalkTranslatorFork = 'libndk_translation\.so \(ndk_translation::ResetCurrentGuestThreadAfterFork\('

function Select-WalkTranslatorAborts {
    <#
    .SYNOPSIS
        The native ">>> name <<<" lines of -Package since -SinceEpoch whose own tombstone shows the emulator's ARM
        translator aborting while it set up a forked child. A tombstone's lines share crash_dump's pid, the second column.
    #>
    param([string[]]$Lines = @(), [Parameter(Mandatory = $true)][string]$Package, [long]$SinceEpoch)
    $name = [regex]::Escape($Package)
    $open = @{}
    $aborts = [Collections.Generic.List[string]]::new()
    foreach ($line in $Lines) {
        if ($line -notmatch '^\s*(\d+)\.\d+\s+(\d+)\s') { continue }
        $at = [long]$Matches[1]
        $dump = $Matches[2]
        if ($line -match '>>>') {
            $open[$dump] = if ($at -ge $SinceEpoch -and $line -match ">>>\s*$name(?![\w.])") { $line } else { $null }
        } elseif ($open[$dump] -and $line -match $script:WalkTranslatorFork) {
            $aborts.Add($open[$dump])
            $open[$dump] = $null
        }
    }
    return [string[]]$aborts
}

function Select-WalkCrashes {
    <#
    .SYNOPSIS
        The crash buffer lines (logcat -b crash -v epoch) that each mark one crash of -Package, or of
        one of its processes, since -SinceEpoch: the Java "Process:" line and the native ">>> name <<<" line.
        An abort of the emulator's ARM translator in a forked child isn't one (Select-WalkTranslatorAborts).
    #>
    param([string[]]$Lines = @(), [Parameter(Mandatory = $true)][string]$Package, [long]$SinceEpoch)
    $name = [regex]::Escape($Package)
    $translator = @(Select-WalkTranslatorAborts -Lines $Lines -Package $Package -SinceEpoch $SinceEpoch)
    return [string[]]@($Lines | Where-Object {
        $_ -match '^\s*(\d+)\.\d+\s' -and [long]$Matches[1] -ge $SinceEpoch -and
            ($_ -match "Process:\s*$name(?![\w.])" -or $_ -match ">>>\s*$name(?![\w.])") -and $translator -cnotcontains $_
    })
}

function Get-WalkApkProblem {
    <#
    .SYNOPSIS
        Why the APK the device ran can't stand for the one patched from the bundle, or $null when it
        can. -Patched '' means there's nothing to hold it to, which Get-WalkSkips counts instead.
    #>
    param([string]$Installed, [string]$Patched)
    if (-not $Patched) { return $null }
    # \z, not $: $ also matches before a final newline.
    if ($Installed -cnotmatch '^[0-9a-f]{64}\z') { return "couldn't read the installed APK's SHA-256, so nothing shows it's the one patched from -Bundle" }
    if ($Installed -cne $Patched) { return "the installed APK ($Installed) isn't the one patched from -Bundle ($Patched)" }
    return $null
}

function Read-WalkSha256([string[]]$Lines) {
    <#
    .SYNOPSIS
        The hash from sha256sum's output, or '' when no line carries one. adb can print a warning
        first, and a missing sha256sum answers with an error line, never a hash.
    #>
    $hashLine = @($Lines | Where-Object { $_ -cmatch '^[0-9a-f]{64}\s' }) | Select-Object -First 1
    if ($hashLine) { return $hashLine.Substring(0, 64) }
    return ''
}

function Read-WalkAppliedPatches {
    <#
    .SYNOPSIS
        The patch names in a Desktop result's appliedPatches: plain names (1.19) or {name} objects
        (1.18.1). Empty when there's no readable result.
    #>
    param([string]$ResultFile)
    if (-not $ResultFile -or -not (Test-Path -LiteralPath $ResultFile -PathType Leaf)) { return [string[]]@() }
    try { $report = Get-Content -LiteralPath $ResultFile -Raw | ConvertFrom-Json } catch { return [string[]]@() }
    return [string[]]@(@($report.appliedPatches) | ForEach-Object { if ($_ -is [string]) { $_ } else { $_.name } } |
        Where-Object { $_ -is [string] -and $_ })
}

function Read-WalkResumedComponent {
    <#
    .SYNOPSIS
        The component in front, from dumpsys activity activities: topResumedActivity on newer
        Android, mResumedActivity or ResumedActivity on older ones. '' when none reads.
    #>
    param([string[]]$Lines = @())
    foreach ($label in 'topResumedActivity', 'ResumedActivity') {
        foreach ($line in $Lines) {
            if ($line -match "$label[:=]\s*ActivityRecord\{\S+\s+u\d+\s+(\S+/\S+)") { return $Matches[1] }
        }
    }
    return ''
}

# One shell line for the touch check: the activity in front.
$WalkFrontProbe = "dumpsys activity activities | grep -E 'topResumedActivity|ResumedActivity'"
$WalkPermissionPrompt = 'permissioncontroller/\S*GrantPermissionsActivity'

function Test-WalkTouch([string[]]$Arguments) {
    <#
    .SYNOPSIS
        Whether an adb call is a tap, swipe or key other than the wake key, the input that has to land in the app.
    #>
    if ([string]@($Arguments)[0] -cne 'shell' -or $Arguments[1] -cne 'input') { return $false }
    return -not ($Arguments[2] -ceq 'keyevent' -and $Arguments[3] -ceq 'KEYCODE_WAKEUP')
}

function Get-WalkInputBlock {
    <#
    .SYNOPSIS
        Why a tap, swipe or key mustn't go to the device now, or '' when it may, from $WalkFrontProbe's output. It
        needs -Package or the permission prompt in front, so it never lands in an app someone opened while the walk ran.
    #>
    param([string[]]$Lines = @(), [Parameter(Mandatory = $true)][string]$Package)
    $front = Read-WalkResumedComponent $Lines
    if ($front -cmatch $WalkPermissionPrompt -or $front.StartsWith("$Package/", [StringComparison]::Ordinal)) { return '' }
    return "$(if ($front) { $front } else { 'nothing readable' }) is in front, not Messenger"
}

function Read-WalkGrantState {
    <#
    .SYNOPSIS
        The grants an install could reset, from appops get SYSTEM_ALERT_WINDOW and the POST_NOTIFICATIONS line of
        dumpsys package: the overlay mode, whether notifications are granted, and the permission's user flags.
    #>
    param([string[]]$Lines = @())
    $text = $Lines -join "`n"
    $state = [ordered]@{ overlay = ''; notifications = ''; flags = [string[]]@() }
    if ($text -match 'SYSTEM_ALERT_WINDOW:\s*(\w+)') { $state.overlay = $Matches[1] }
    if ($text -match 'POST_NOTIFICATIONS:\s*granted=(true|false)(?:,\s*flags=\[([^\]]*)\])?') {
        $state.notifications = $Matches[1]
        $state.flags = [string[]]@($Matches[2] -split '[|\s]+' | Where-Object { $_ -cin 'USER_SET', 'USER_FIXED' } | Sort-Object)
    }
    return $state
}

function Get-WalkOverlayToPutBack {
    <#
    .SYNOPSIS
        The SYSTEM_ALERT_WINDOW mode a walk puts back after turning Appear on top off, from appops get, or '' to leave
        it alone: off already, or nothing readable. "No operations." means the op was never set, which is default.
    #>
    param([string[]]$Lines = @())
    $package = @($Lines | Where-Object { $_ -notmatch '^\s*Uid mode:' })
    $mode = (Read-WalkGrantState $package).overlay
    if ($mode -cin 'deny', 'ignore') { return '' }
    if ($mode) { return $mode }
    if ($package -cmatch '^\s*No operations\.') { return 'default' }
    return ''
}

function ConvertTo-WalkShellWord([string]$Value) {
    # adb shell joins its arguments into one line for the device's sh, so a link with & ; | $ or a space would
    # run as shell syntax. In single quotes it reaches am as one word; a quote inside closes, escapes and reopens.
    return "'" + $Value.Replace("'", "'\''") + "'"
}

function Select-WalkUserLines {
    <#
    .SYNOPSIS
        The lines of dumpsys package that belong to -AndroidUser's "User N:" block, so a grant read for one user
        never takes another user's line. With no -AndroidUser, every line.
    #>
    param([string[]]$Lines = @(), [string]$AndroidUser)
    if (-not $AndroidUser) { return $Lines }
    # The block ends at the next "User N:" or at the first line indented no deeper than its header.
    $inside = $false
    $depth = 0
    foreach ($line in $Lines) {
        $indent = $line.Length - $line.TrimStart().Length
        if ($line -cmatch '^(\s*)User (\d+):') {
            $inside = $Matches[2] -ceq $AndroidUser
            $depth = $Matches[1].Length
        } elseif ($inside -and $line.Trim() -and $indent -le $depth) { $inside = $false }
        if ($inside) { $line }
    }
}

function Select-WalkDevice {
    <#
    .SYNOPSIS
        The first device on -Config's HushMessenger walk list that adb has attached and no one leases, with the key,
        model, chat, Android user (users) and restore choice the config gives it, or a throw naming why each one was passed over.
        With -FixtureCodes and -ReadInstalledCode it also passes over a device whose installed Messenger build has
        no stock APK to patch, and -OnlySerial keeps the list to that one device. With -ReadSignedOut it passes over a
        device whose own Messenger opens on its login screen. Skipped lists each one passed over.
    #>
    param($Config, [string]$Package, [string[]]$Attached = @(), [string]$LeaseDirectory, [string[]]$FixtureCodes,
        [scriptblock]$ReadInstalledCode, [scriptblock]$ReadSignedOut, [string]$OnlySerial)
    $entry = $Config.HushMessenger
    $order = @($entry.walk.$Package | Where-Object { $_ })
    if ($order.Count -eq 0) { throw "The release config has no HushMessenger walk list for $Package. Pass -Serial." }
    if ($OnlySerial) {
        if ($order -cnotcontains $OnlySerial) { throw "$OnlySerial isn't on the HushMessenger walk list for $Package ($($order -join ', '))." }
        $order = @($OnlySerial)
    }
    $reasons = [Collections.Generic.List[string]]::new()
    foreach ($candidate in $order) {
        if ($Attached -cnotcontains $candidate) { $reasons.Add("$candidate isn't attached"); continue }
        if (Test-Path -LiteralPath (Join-Path $LeaseDirectory "$candidate.json")) { $reasons.Add("$candidate is leased"); continue }
        $model = [string]$entry.models.$candidate
        if ($null -ne $FixtureCodes -and $ReadInstalledCode -and $model) {
            # The walk installs over the device's own build, so a build with no stock APK would stop it later.
            $installed = ''
            try { $installed = [string](& $ReadInstalledCode $candidate $model) }
            catch { $reasons.Add("$candidate couldn't be read ($($_.Exception.Message))"); continue }
            if ($installed -and $FixtureCodes -cnotcontains $installed) {
                # A device left on an older build by a retarget moves up in place, unless its own build goes back on after.
                $restores = @($entry.restore) -ccontains $candidate
                if ($restores -or -not (Test-WalkOlderThanFixtures -InstalledCode $installed -FixtureCodes $FixtureCodes)) {
                    $why = if ($restores) { ', and its own build goes back on after the walk, so it is not moved up' } else { '' }
                    $reasons.Add("$candidate has Messenger build $installed, which has no stock APK in the fixtures ($(@($FixtureCodes | Sort-Object) -join ', '))$why")
                    continue
                }
            }
        }
        if ($ReadSignedOut -and $model) {
            # A signed-out Messenger stops the walk at its login screen minutes in, after the patch and install.
            $signedOut = $false
            try { $signedOut = [bool](& $ReadSignedOut $candidate $model ([string]$entry.users.$candidate)) }
            catch { $reasons.Add("$candidate couldn't be read ($($_.Exception.Message))"); continue }
            if ($signedOut) { $reasons.Add("$candidate's Messenger is signed out (it opens on the login screen)"); continue }
        }
        $key = if ($entry.keys.$candidate) { $entry.keys.$candidate } else { $entry.keys.default }
        return [pscustomobject]@{
            Serial = $candidate; Model = $model; Thread = [string]$entry.threads.$candidate; User = [string]$entry.users.$candidate
            Keystore = [string]$key.Keystore; KeyAlias = [string]$key.KeyAlias; KeystorePassword = [string]$key.KeystorePassword
            Restore = @($entry.restore) -ccontains $candidate; Skipped = @($reasons)
        }
    }
    throw "No walk device is free ($($reasons -join ', ')). Walk again once one is."
}

function Find-WalkNodeCenter {
    <#
    .SYNOPSIS
        The center of the enabled node whose whole text is -Text in a UI dump, as @(x, y), or $null.
    #>
    param([AllowEmptyString()][string]$Xml, [Parameter(Mandatory = $true)][string]$Text)
    $pattern = '<node\b[^>]*\btext="' + [regex]::Escape([Security.SecurityElement]::Escape($Text)) +
        '"[^>]*\benabled="true"[^>]*\bbounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"'
    $found = [regex]::Match([string]$Xml, $pattern)
    if (-not $found.Success) { return $null }
    $box = 1..4 | ForEach-Object { [int]$found.Groups[$_].Value }
    if ($box[2] -le $box[0] -or $box[3] -le $box[1]) { return $null }
    return @([int](($box[0] + $box[2]) / 2), [int](($box[1] + $box[3]) / 2))
}

function Test-WalkRestorePrompt([AllowEmptyString()][string]$Xml) {
    # Whether a UI dump is Messenger's chat restore prompt, by the same pattern publish refuses a step for.
    $prompt = @($WalkBlockingScreens | Where-Object { $_.Name -clike '*Restore your chats*' })[0]
    return [string]$Xml -match $prompt.Pattern
}

function Test-WalkKeyboardShown([string[]]$Lines) {
    # Whether dumpsys input_method shows the keyboard up. A chat with no messages focuses its composer, and
    # uiautomator can't dump a screen whose cursor blinks over an open keyboard.
    return ($Lines -join "`n") -cmatch 'mInputShown=true'
}

function Read-WalkSettledScreen([scriptblock]$CloseKeyboard, [scriptblock]$ReadScreen, [int]$Tries = 3) {
    # A step's dump, tried again after closing the keyboard once more when it fails. An empty chat focuses its
    # composer once the thread loads, so the keyboard can come up after the first check.
    for ($try = 1; $try -le $Tries; $try++) {
        & $CloseKeyboard
        $dump = [string](& $ReadScreen)
        if ($dump) { return $dump }
    }
    return ''
}

function Get-WalkExitCode([string]$Result) {
    switch -CaseSensitive ($Result) { 'PASS' { return 0 } 'PARTIAL' { return 2 } default { return 1 } }
}

function Read-WalkVersionCode([string[]]$Lines) {
    # The first versionCode in dumpsys package output, or '' when the package isn't installed.
    foreach ($line in $Lines) { if ($line -cmatch '\bversionCode=(\d+)') { return $Matches[1] } }
    return ''
}

function Test-WalkOlderThanFixtures([AllowEmptyString()][string]$InstalledCode, [string[]]$FixtureCodes) {
    # Whether build -InstalledCode is older than every fixture, as on a device the last retarget left behind.
    $codes = @($FixtureCodes | Where-Object { $_ -cmatch '^\d+$' })
    if ($InstalledCode -cnotmatch '^\d+$' -or $codes.Count -eq 0) { return $false }
    foreach ($code in $codes) { if ([long]$code -le [long]$InstalledCode) { return $false } }
    return $true
}

function Test-WalkArm64Apk([string]$Path) {
    # Whether the APK carries 64-bit ARM libraries.
    try { $zip = [IO.Compression.ZipFile]::OpenRead($Path) } catch { return $false }
    try { foreach ($entry in $zip.Entries) { if ($entry.FullName.StartsWith('lib/arm64-v8a/', [StringComparison]::Ordinal)) { return $true } }; return $false }
    finally { $zip.Dispose() }
}

function Get-WalkNewestFixture([IO.FileInfo[]]$Fixtures) {
    # The newest 64-bit build, since 591's highest version code is a 32-bit one, which a phone runs under a warning. Else the newest.
    foreach ($fixture in $Fixtures) { if (Test-WalkArm64Apk $fixture.FullName) { return $fixture.FullName } }
    return $Fixtures[0].FullName
}

function Select-WalkFixtureApk {
    <#
    .SYNOPSIS
        The stock APK in -Directory to patch for a device that has build -InstalledCode: the
        messenger-<version>-<code>.apk of that same build, so the install neither downgrades it
        (INSTALL_FAILED_VERSION_DOWNGRADE) nor swaps its ABI or density. With nothing installed, the
        newest 64-bit fixture by name. -AllowUpgrade also takes the newest one for a build older than every
        fixture, moving a device a retarget left behind up in place. Throws when no fixture fits.
    #>
    param([string]$Directory, [AllowEmptyString()][string]$InstalledCode, [switch]$AllowUpgrade)
    $fixtures = @(Get-ChildItem -LiteralPath $Directory -File -Filter 'messenger-*.apk' | Sort-Object Name -Descending)
    if ($fixtures.Count -eq 0) { throw "$Directory has no messenger-*.apk. Pass -Apk." }
    if (-not $InstalledCode) { return Get-WalkNewestFixture $fixtures }
    $same = @($fixtures | Where-Object { $_.Name -cmatch ('^messenger-[\d.]+-' + [regex]::Escape($InstalledCode) + '\.apk\z') })
    if ($same.Count -eq 1) { return $same[0].FullName }
    $codes = @($fixtures | ForEach-Object { if ($_.Name -cmatch '-(\d+)\.apk\z') { $Matches[1] } } | Sort-Object)
    if ($AllowUpgrade -and (Test-WalkOlderThanFixtures -InstalledCode $InstalledCode -FixtureCodes $codes)) { return Get-WalkNewestFixture $fixtures }
    throw "The device has Messenger build $InstalledCode, and $Directory has no messenger-*-$InstalledCode.apk (it has $($codes -join ', ')). Pass -Apk with the stock APK to install."
}

function Get-WalkInstalledVersionCode {
    <#
    .SYNOPSIS
        The versionCode of -Package on the device, '' when it isn't installed. Holds the lease only
        for the read, after checking the device is the expected one.
    #>
    param([string]$AdbExe, [string]$Serial, [string]$ExpectedModel, [string]$Package, [string]$LeaseDirectory)
    $lease = Enter-WalkLease -Directory $LeaseDirectory -Serial $Serial -ExpectedModel $ExpectedModel
    try {
        $reportedSerial = [string]@(& $AdbExe -s $Serial get-serialno 2>$null)[0]
        $deviceModel = [string]@(& $AdbExe -s $Serial shell getprop ro.product.model 2>$null)[0]
        if ($reportedSerial.Trim() -cne $Serial -or $deviceModel.Trim() -cne $ExpectedModel) {
            throw "$Serial answers as $reportedSerial, model $deviceModel, not the expected $ExpectedModel. Nothing was changed on it."
        }
        return Read-WalkVersionCode @(& $AdbExe -s $Serial shell dumpsys package $Package 2>$null)
    } finally {
        Exit-WalkLease $lease
    }
}

function Test-WalkLoginActivity([string[]]$Lines, [string]$Package) {
    # Whether dumpsys activity's resumed-activity lines put -Package's login screen in front.
    $login = @($WalkBlockingActivities | Where-Object { $_.Name -ceq 'the login screen' })[0]
    foreach ($line in $Lines) {
        if ($line -cmatch '(topResumedActivity|mResumedActivity|ResumedActivity:)' -and
            $line.Contains("$Package/") -and $line -match $login.Pattern) { return $true }
    }
    return $false
}

function Test-WalkLoginScreen([AllowEmptyString()][string]$Xml) {
    # Whether a UI dump shows the login screen, by the same pattern a walk step fails on. Messenger can draw its login
    # inside StartScreenActivity (the signed-in inbox shows there too), so the activity alone can miss it.
    $login = @($WalkBlockingScreens | Where-Object { $_.Name -ceq 'the login screen' })[0]
    return [string]$Xml -match $login.Pattern
}

function Test-WalkSignedOut {
    <#
    .SYNOPSIS
        Whether the device's own Messenger opens on its login screen: starts it with no input, waits, then reads the
        resumed activity and one UI dump. Holds the lease only for the read, after checking the device is the expected one.
    #>
    param([string]$AdbExe, [string]$Serial, [string]$ExpectedModel, [string]$Package, [string]$LeaseDirectory,
        [string]$AndroidUser, [int]$WaitSeconds = 12)
    $lease = Enter-WalkLease -Directory $LeaseDirectory -Serial $Serial -ExpectedModel $ExpectedModel
    try {
        $reportedSerial = [string]@(& $AdbExe -s $Serial get-serialno 2>$null)[0]
        $deviceModel = [string]@(& $AdbExe -s $Serial shell getprop ro.product.model 2>$null)[0]
        if ($reportedSerial.Trim() -cne $Serial -or $deviceModel.Trim() -cne $ExpectedModel) {
            throw "$Serial answers as $reportedSerial, model $deviceModel, not the expected $ExpectedModel. Nothing was changed on it."
        }
        $userArgs = if ($AndroidUser) { @('--user', $AndroidUser) } else { @() }
        $started = @(& $AdbExe -s $Serial shell am start @userArgs -n "$Package/.auth.StartScreenActivity" 2>&1) -join "`n"
        if ($started -cmatch 'Error|does not exist') { throw "Messenger didn't start: $started" }
        Start-Sleep -Seconds $WaitSeconds
        if (Test-WalkLoginActivity -Lines @(& $AdbExe -s $Serial shell dumpsys activity activities 2>$null) -Package $Package) { return $true }
        # A dump that fails (an animation, a busy screen) leaves the activity's answer standing.
        $dump = '/sdcard/hm-walk-pick.xml'
        & $AdbExe -s $Serial shell rm -f $dump 2>$null | Out-Null
        & $AdbExe -s $Serial shell uiautomator dump $dump 2>$null | Out-Null
        $xml = @(& $AdbExe -s $Serial exec-out cat $dump 2>$null) -join "`n"
        & $AdbExe -s $Serial shell rm -f $dump 2>$null | Out-Null
        return $xml -cmatch '<hierarchy' -and (Test-WalkLoginScreen $xml)
    } finally {
        Exit-WalkLease $lease
    }
}

function Enter-WalkLease {
    param([string]$Directory, [string]$Serial, [string]$ExpectedModel)
    if ([string]::IsNullOrWhiteSpace($Directory)) { throw 'Name the shared device lease folder with -LeaseDirectory or HUSHMESSENGER_DEVICE_LEASE_DIR.' }
    [void][IO.Directory]::CreateDirectory($Directory)
    $path = [IO.Path]::GetFullPath((Join-Path $Directory "$Serial.json"))
    # CreateNew, so a lease anyone else holds, live or expired, is never taken over here.
    try { $file = [IO.File]::Open($path, [IO.FileMode]::CreateNew, [IO.FileAccess]::ReadWrite, [IO.FileShare]::Read) }
    catch { throw "$Serial is leased (or its lease file can't be made). Walk once it's free." }
    $lease = [pscustomobject]@{ File = $file; Path = $path; Record = [ordered]@{
        schemaVersion = 1; serial = $Serial; project = 'HushMessenger'; chatIdentity = "HushMessenger/walk-app/$PID"
        ownershipToken = [guid]::NewGuid().ToString(); processId = $PID; expectedModel = $ExpectedModel
        acquiredUtc = [DateTime]::UtcNow.ToString('o'); expiresUtc = ''; purpose = 'whole-app walk' } }
    try { Update-WalkLease $lease; return $lease }
    catch { $file.Dispose(); Remove-Item -LiteralPath $path -ErrorAction SilentlyContinue; throw }
}

function Update-WalkLease {
    param($Lease)
    # A Z time: ConvertFrom-Json reads an offset time as local, and other readers would see it expired.
    $Lease.Record.expiresUtc = [DateTime]::UtcNow.AddMinutes(15).ToString('o')
    $bytes = [Text.Encoding]::UTF8.GetBytes(($Lease.Record | ConvertTo-Json -Compress))
    $Lease.File.Position = 0
    $Lease.File.SetLength(0)
    $Lease.File.Write($bytes, 0, $bytes.Length)
    $Lease.File.Flush($true)
}

function Exit-WalkLease {
    param($Lease)
    if ($null -eq $Lease) { return }
    $Lease.File.Dispose()
    # A warning, not a throw, so a failure here never hides the error that ended the walk.
    try { Remove-Item -LiteralPath $Lease.Path -ErrorAction Stop }
    catch { Write-Warning "Couldn't remove the lease $($Lease.Path), so the device reads as busy until it's deleted: $($_.Exception.Message)" }
}

function Get-WalkPatchInputs {
    param([string]$BundlePath, [string]$StockApk, [string]$KeystorePath, [string]$Alias)
    [ordered]@{
        bundle = (Get-FileHash -LiteralPath $BundlePath -Algorithm SHA256).Hash.ToLowerInvariant()
        stock = (Get-FileHash -LiteralPath $StockApk -Algorithm SHA256).Hash.ToLowerInvariant()
        keystore = (Get-FileHash -LiteralPath $KeystorePath -Algorithm SHA256).Hash.ToLowerInvariant()
        alias = $Alias
    }
}

# The APK an earlier patch left in Destination, when it came from these same inputs and is unchanged
# since. A walk that found the device busy keeps its APK, so the next try goes straight to the device.
function Find-WalkPatched {
    param([string]$Destination, $Inputs)
    $patched = Join-Path $Destination 'hushmessenger-walk.apk'
    $inputsFile = Join-Path $Destination 'patch-inputs.json'
    if (-not (Test-Path -LiteralPath $patched -PathType Leaf) -or -not (Test-Path -LiteralPath $inputsFile -PathType Leaf)) { return $null }
    try { $kept = Get-Content -LiteralPath $inputsFile -Raw | ConvertFrom-Json } catch { return $null }
    foreach ($name in $Inputs.Keys) { if ([string]$kept.$name -cne [string]$Inputs[$name]) { return $null } }
    if ([string]$kept.apk -cne (Get-FileHash -LiteralPath $patched -Algorithm SHA256).Hash.ToLowerInvariant()) { return $null }
    return $patched
}

function Save-WalkPatchInputs {
    param([string]$Destination, $Inputs)
    $record = [ordered]@{}
    foreach ($name in $Inputs.Keys) { $record[$name] = $Inputs[$name] }
    $record.apk = (Get-FileHash -LiteralPath (Join-Path $Destination 'hushmessenger-walk.apk') -Algorithm SHA256).Hash.ToLowerInvariant()
    Set-Content -LiteralPath (Join-Path $Destination 'patch-inputs.json') -Value ($record | ConvertTo-Json -Compress) -Encoding utf8
}

# The SHA-256 of the APK an earlier walk patched from this bundle into Destination, or '' when there's
# no such record. A -SkipPatch walk holds the installed app to it.
function Find-WalkPatchRecord {
    param([string]$Destination, [string]$BundleSha256)
    $inputsFile = Join-Path $Destination 'patch-inputs.json'
    if (-not (Test-Path -LiteralPath $inputsFile -PathType Leaf)) { return '' }
    try { $kept = Get-Content -LiteralPath $inputsFile -Raw | ConvertFrom-Json } catch { return '' }
    if ([string]$kept.bundle -cne $BundleSha256 -or [string]$kept.apk -cnotmatch '^[0-9a-f]{64}\z') { return '' }
    return [string]$kept.apk
}

# True when the Desktop CLI's result lists at least one step and every step succeeded. Desktop 1.19.0
# (patcher 2.0) calls the list stepResults; 1.18.1 and older called it patchingSteps. A result with
# no steps at all is not a finished patch run.
function Test-WalkPatchSteps {
    param($Report)
    $stepList = if ($null -ne $Report.PSObject.Properties['stepResults']) { $Report.stepResults } else { $Report.patchingSteps }
    $steps = @($stepList | Where-Object { $null -ne $_ })
    return ($steps.Count -gt 0 -and @($steps | Where-Object { -not $_.success }).Count -eq 0)
}

function Invoke-WalkPatch {
    param([string]$JavaExe, [string]$Jar, [string]$BundlePath, [string]$StockApk, [string]$KeystorePath,
        [string]$Alias, [string]$StorePassword, [string]$Destination)
    $patched = Join-Path $Destination 'hushmessenger-walk.apk'
    $resultFile = Join-Path $Destination 'patch-result.json'
    $log = Join-Path $Destination 'patch.log'
    $scratch = Join-Path $Destination 'patch-tmp'
    $inputsFile = Join-Path $Destination 'patch-inputs.json'
    $patchInputs = Get-WalkPatchInputs -BundlePath $BundlePath -StockApk $StockApk -KeystorePath $KeystorePath -Alias $Alias
    $kept = Find-WalkPatched -Destination $Destination -Inputs $patchInputs
    if ($kept) {
        Write-Host '[walk] reusing the APK patched from this bundle and stock APK'
        return $kept
    }
    Remove-Item -LiteralPath $patched, $resultFile, $log, $inputsFile -Force -ErrorAction SilentlyContinue
    # Desktop 1.18.1 failed at SIGNING when it's handed an empty password, so a key without one gets
    # no password flag. A password travels in an argument file, kept off the process command line.
    $cliArguments = @('patch', "--patches=$BundlePath", "--keystore=$KeystorePath", "--keystore-entry-alias=$Alias",
        "--out=$patched", "--result-file=$resultFile", "--temporary-files-path=$scratch")
    if ($StorePassword) { $cliArguments += "--keystore-password=$StorePassword" }
    $cliArguments += $StockApk
    $argumentFile = Join-Path $Destination 'patch.args'
    [IO.File]::WriteAllLines($argumentFile, [string[]]@($cliArguments | ForEach-Object {
        '"' + ([string]$_).Replace('\', '\\').Replace('"', '\"') + '"' }), (New-Object Text.UTF8Encoding $false))
    $run = {
        # The CLI logs WARNING and SEVERE on stderr. The exit code decides, not the stream.
        $ErrorActionPreference = 'Continue'
        & $JavaExe -Xmx3g -XX:ActiveProcessorCount=2 -jar $Jar "@$argumentFile" *> $log
    }
    try {
        $queue = $env:BUILD_QUEUE_SCRIPT
        if (-not $queue) { $queue = [Environment]::GetEnvironmentVariable('BUILD_QUEUE_SCRIPT', 'User') }
        if ($queue -and (Test-Path -LiteralPath $queue)) {
            . $queue
            $exitCode = Invoke-InBuildQueue -Label 'hushmessenger walk patch' -ScriptBlock $run
        } else {
            $global:LASTEXITCODE = 0
            & $run
            $exitCode = $LASTEXITCODE
        }
    } finally {
        Remove-Item -LiteralPath $argumentFile -Force -ErrorAction SilentlyContinue
        # The CLI unpacks all of Messenger here.
        Remove-Item -LiteralPath $scratch -Recurse -Force -ErrorAction SilentlyContinue
    }
    if ($exitCode) { throw "The Desktop CLI exited with $exitCode. See $log." }
    if (-not (Test-Path -LiteralPath $resultFile)) { throw "The Desktop CLI wrote no result. See $log." }
    $report = Get-Content -LiteralPath $resultFile -Raw | ConvertFrom-Json
    $failed = @($report.failedPatches)
    if ($failed.Count -or -not (Test-WalkPatchSteps -Report $report) -or -not (Test-Path -LiteralPath $patched)) {
        throw "Patching didn't make a complete APK ($($failed.Count) patches failed). See $log."
    }
    Write-Host "[walk] applied $(@($report.appliedPatches).Count) patches to $($report.packageName) $($report.packageVersion)"
    Save-WalkPatchInputs -Destination $Destination -Inputs $patchInputs
    return $patched
}

function Invoke-WalkApp {
    param(
        [string]$Serial, [string]$ExpectedModel, [string]$Package, [string]$BundlePath, [string]$StockApk,
        [string]$Thread, [string[]]$Visit, [bool]$SkipPatch, [bool]$SkipSettings, [int]$SettleSeconds,
        [string]$OutDir, [string]$KeystorePath, [string]$Alias, [string]$StorePassword,
        [string]$Jar, [string]$JavaExe, [string]$AdbExe, [string]$LeaseDirectory, [bool]$RestoreApp, [string]$AndroidUser
    )
    if (-not $Serial) { throw 'Name the device to walk with -Serial.' }
    if ($AndroidUser -cnotmatch '^\d*$') { throw "-AndroidUser takes an Android user id (a number), not '$AndroidUser'." }
    # Every am, pm, appops and install names the user, so a phone with Messenger in a work profile walks that copy.
    [string[]]$asUser = if ($AndroidUser) { @('--user', $AndroidUser) } else { @() }
    if (-not $ExpectedModel) { throw 'Set -ExpectedModel (or HUSHMESSENGER_EXPECTED_DEVICE_MODEL) so the walk confirms the device.' }
    if (-not (Test-Path -LiteralPath $BundlePath -PathType Leaf)) { throw "No bundle at $BundlePath. Build it first (:patches:buildAndroid through the build wrapper)." }
    $bundleSha256 = (Get-FileHash -LiteralPath $BundlePath -Algorithm SHA256).Hash.ToLowerInvariant()
    New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

    $installApk = $null
    $patchedSha = ''
    $evidenceDir = Join-Path $OutDir 'steps'
    Remove-Item -LiteralPath $evidenceDir, (Join-Path $OutDir 'walk-receipt.json') -Recurse -Force -ErrorAction SilentlyContinue
    if ($SkipPatch) {
        $patchedSha = Find-WalkPatchRecord -Destination $OutDir -BundleSha256 $bundleSha256
    } else {
        if (-not $StockApk -or -not (Test-Path -LiteralPath $StockApk -PathType Leaf)) { throw 'No stock Messenger APK. Pass -Apk or set HUSH_NATIVE_FIXTURES.' }
        if (-not $KeystorePath -or -not (Test-Path -LiteralPath $KeystorePath -PathType Leaf)) { throw 'Pass -Keystore with the key the installed Messenger is signed with.' }
        if (-not $Jar -or -not (Test-Path -LiteralPath $Jar -PathType Leaf)) { throw 'Pass -DesktopJar or set HUSHMESSENGER_DESKTOP_JAR.' }
        Write-Host "[walk] patching $(Split-Path -Leaf $StockApk) with $(Split-Path -Leaf $BundlePath)"
        $installApk = Invoke-WalkPatch -JavaExe $JavaExe -Jar $Jar -BundlePath $BundlePath -StockApk $StockApk `
            -KeystorePath $KeystorePath -Alias $Alias -StorePassword $StorePassword -Destination $OutDir
        $patchedSha = (Get-FileHash -LiteralPath $installApk -Algorithm SHA256).Hash.ToLowerInvariant()
    }

    $applied = if ($patchedSha) { Read-WalkAppliedPatches -ResultFile (Join-Path $OutDir 'patch-result.json') } else { [string[]]@() }
    $skips = [Collections.Generic.List[string]]::new()
    foreach ($skip in @(Get-WalkSkips -SkipSettings $SkipSettings -Thread $Thread -Visit $Visit -Unproven (-not $patchedSha))) { $skips.Add($skip) }
    if ($patchedSha -and $applied.Count -eq 0) { $skips.Add("the list of patches Desktop applied (no readable patch-result.json in -OutDir)") }
    [void][IO.Directory]::CreateDirectory($evidenceDir)
    $lease = Enter-WalkLease -Directory $LeaseDirectory -Serial $Serial -ExpectedModel $ExpectedModel
    $problems = [Collections.Generic.List[string]]::new()
    $screens = 0
    $kept = $null
    $overlayWas = ''
    try {
        function Invoke-WalkAdb([string[]]$Arguments) {
            Update-WalkLease $lease
            $preference = $ErrorActionPreference
            $ErrorActionPreference = 'Continue'
            try {
                # A tap, swipe or key goes only to Messenger or its permission prompt; anything else in front stops the walk.
                $block = if (Test-WalkTouch $Arguments) {
                    Get-WalkInputBlock -Lines @(& $AdbExe -s $Serial shell $WalkFrontProbe 2>&1 | ForEach-Object { [string]$_ }) -Package $Package
                }
                if (-not $block) { $output = @(& $AdbExe -s $Serial @Arguments 2>&1 | ForEach-Object { [string]$_ }) }
            } finally { $ErrorActionPreference = $preference }
            if ($block) { throw [WalkBusyException]::new("$block on $Serial") }
            return [pscustomobject]@{ ExitCode = $LASTEXITCODE; Stdout = $output }
        }
        function Read-WalkGrants {
            # dumpsys package lists POST_NOTIFICATIONS once for each user, so only the walked user's block is read.
            $overlay = Invoke-WalkAdb (@('shell', 'appops', 'get') + $asUser + @($Package, 'SYSTEM_ALERT_WINDOW'))
            $packageLines = (Invoke-WalkAdb @('shell', 'dumpsys', 'package', $Package)).Stdout
            $notifications = @(Select-WalkUserLines -Lines $packageLines -AndroidUser $AndroidUser | Where-Object { $_ -cmatch 'POST_NOTIFICATIONS: granted' }) | Select-Object -First 1
            return Read-WalkGrantState (@($overlay.Stdout) + @($notifications | Where-Object { $_ }))
        }
        function Save-WalkInstalledApp {
            # The build the phone's owner runs, kept so the walk can put it back, with the grants an install could
            # reset: the overlay chat heads draw in, and whether Messenger may post notifications.
            $paths = @((Invoke-WalkAdb (@('shell', 'pm', 'path') + $asUser + @($Package))).Stdout | Where-Object { $_ -clike 'package:*.apk' } |
                ForEach-Object { $_.Substring(8).Trim() })
            if ($paths.Count -eq 0) { return $null }
            $folder = Join-Path $OutDir 'prewalk'
            Remove-Item -LiteralPath $folder -Recurse -Force -ErrorAction SilentlyContinue
            [void][IO.Directory]::CreateDirectory($folder)
            $files = [string[]]@(foreach ($path in $paths) {
                $local = Join-Path $folder $path.Substring($path.LastIndexOf('/') + 1)
                $pulled = Invoke-WalkAdb @('pull', $path, $local)
                if ($pulled.ExitCode -ne 0 -or -not (Test-Path -LiteralPath $local -PathType Leaf)) {
                    throw "Couldn't keep a copy of the installed Messenger ($path), so nothing was installed: $($pulled.Stdout -join ' ')"
                }
                $local
            })
            $base = @($files | Where-Object { $_ -clike '*base.apk' })[0]
            $saved = [pscustomobject]@{ Files = $files; Grants = (Read-WalkGrants)
                Sha256 = if ($base) { (Get-FileHash -LiteralPath $base -Algorithm SHA256).Hash.ToLowerInvariant() } else { '' } }
            Write-Host "[walk] kept the installed Messenger ($($files.Count) APK) to put back after the walk"
            return $saved
        }
        function Restore-WalkInstalledApp($Saved) {
            $installedPath = @((Invoke-WalkAdb (@('shell', 'pm', 'path') + $asUser + @($Package))).Stdout | Where-Object { $_ -clike 'package:*base.apk' })[0]
            $now = if ($installedPath) { Read-WalkSha256 @((Invoke-WalkAdb @('shell', 'sha256sum', $installedPath.Substring(8).Trim())).Stdout) } else { '' }
            if ($now -cne $Saved.Sha256) {
                $verb = if ($Saved.Files.Count -gt 1) { 'install-multiple' } else { 'install' }
                $put = Invoke-WalkAdb (@($verb) + $asUser + @('-r') + $Saved.Files)
                if ($put.ExitCode -ne 0) { throw "The earlier Messenger wouldn't go back on: $($put.Stdout -join ' '). Its APKs are in $(Split-Path -Parent $Saved.Files[0])." }
            }
            $before = $Saved.Grants
            $after = Read-WalkGrants
            if ($before.overlay -and $after.overlay -cne $before.overlay) {
                [void](Invoke-WalkAdb (@('shell', 'appops', 'set') + $asUser + @($Package, 'SYSTEM_ALERT_WINDOW', $before.overlay)))
            }
            $permission = 'android.permission.POST_NOTIFICATIONS'
            if ($before.notifications -and $after.notifications -cne $before.notifications) {
                [void](Invoke-WalkAdb (@('shell', 'pm', $(if ($before.notifications -ceq 'true') { 'grant' } else { 'revoke' })) + $asUser + @($Package, $permission)))
            }
            foreach ($flag in 'USER_SET', 'USER_FIXED') {
                $had = $before.flags -ccontains $flag
                if ($before.notifications -and $had -ne ($after.flags -ccontains $flag)) {
                    $name = $flag.ToLowerInvariant().Replace('_', '-')
                    [void](Invoke-WalkAdb (@('shell', 'pm', $(if ($had) { 'set-permission-flags' } else { 'clear-permission-flags' })) + $asUser + @($Package, $permission, $name)))
                }
            }
            $final = Read-WalkGrants
            $drift = @(foreach ($name in 'overlay', 'notifications') { if ($before[$name] -cne $final[$name]) { "$name $($before[$name]) is now $($final[$name])" } })
            if (($before.flags -join '|') -cne ($final.flags -join '|')) { $drift += "notification flags [$($before.flags -join '|')] are now [$($final.flags -join '|')]" }
            if ($drift.Count) { Write-Warning "The earlier Messenger is back, but $($drift -join ', ')." }
            else { Write-Host '[walk] put the earlier Messenger back, with its overlay and notification grants as they were' }
        }
        function Complete-WalkReceipt {
            $crashRead = Invoke-WalkAdb @('logcat', '-b', 'crash', '-d', '-v', 'epoch')
            $crashLines = @($crashRead.Stdout)
            if ($crashRead.ExitCode -ne 0) {
                # An empty read would look like a walk with no crash.
                $problems.Add("couldn't read the crash buffer (adb exited $($crashRead.ExitCode)), so a crash could have gone unseen")
                $crashLines = @()
            }
            $fatal = @(Select-WalkCrashes -Lines $crashLines -Package $Package -SinceEpoch $startedEpoch)
            $translatorAborts = @(Select-WalkTranslatorAborts -Lines $crashLines -Package $Package -SinceEpoch $startedEpoch)
            if ($fatal.Count -gt 0 -or $translatorAborts.Count -gt 0) {
                [IO.File]::WriteAllLines((Join-Path $OutDir 'crash-buffer.txt'), [string[]]$crashLines)
            }
            if ($fatal.Count -gt 0) { $problems.Add("Messenger crashed during the walk: $($fatal[0].Trim())") }
            foreach ($abort in $translatorAborts) {
                Write-Host "[walk] not counted, the emulator's ARM translator aborted in a forked child (crash-buffer.txt): $($abort.Trim())"
            }

            $appVersion = @((Invoke-WalkAdb @('shell', 'dumpsys', 'package', $Package)).Stdout |
                Where-Object { $_ -match 'versionName=(.+)$' } | ForEach-Object { $Matches[1].Trim() }) | Select-Object -First 1
            $apkPath = @((Invoke-WalkAdb (@('shell', 'pm', 'path') + $asUser + @($Package))).Stdout | Where-Object { $_ -like 'package:*base.apk' }) | Select-Object -First 1
            $installedSha = ''
            if ($apkPath) { $installedSha = Read-WalkSha256 @((Invoke-WalkAdb @('shell', 'sha256sum', $apkPath.Substring(8))).Stdout) }
            $apkProblem = Get-WalkApkProblem -Installed $installedSha -Patched $patchedSha
            if ($apkProblem) { $problems.Add($apkProblem) }

            $full = $skips.Count -eq 0 -and $problems.Count -eq 0
            $result = Resolve-WalkOutcome -Screens $screens -Crashes $fatal.Count -Problems ([string[]]$problems) -Full $full
            $receipt = New-WalkReceipt -Result $result -Full $full -Serial $Serial -Device $deviceModel -Sdk $deviceSdk -FontScale $deviceFontScale `
                -AppVersion ([string]$appVersion) -BundleSha256 $bundleSha256 -PatchedApkSha256 $patchedSha -InstalledApkSha256 $installedSha `
                -Started $started -Finished ([DateTimeOffset]::UtcNow) -AppliedPatches $applied -Steps $stepRecords.ToArray() `
                -Crashes $fatal.Count -Problems ([string[]]$problems)
            $receiptPath = Join-Path $OutDir 'walk-receipt.json'
            [IO.File]::WriteAllText($receiptPath, (ConvertTo-Json -InputObject $receipt -Depth 6) + "`n")

            Write-Host "[walk] $result on $deviceModel ($Serial): $screens screens, $($fatal.Count) crashes, $($problems.Count) problems"
            foreach ($problem in $problems) { Write-Host "[walk]   $problem" }
            foreach ($skip in $skips) { Write-Host "[walk]   left out: $skip" }
            Write-Host "[walk] receipt $receiptPath"
            if ($result -ne 'PASS') { Write-Host '[walk] this walk does not back a release.' }
            return $receiptPath
        }
        $reportedSerial = @((Invoke-WalkAdb @('get-serialno')).Stdout)[0]
        $deviceModel = @((Invoke-WalkAdb @('shell', 'getprop', 'ro.product.model')).Stdout)[0]
        $deviceSdk = 0
        [void][int]::TryParse(([string]@((Invoke-WalkAdb @('shell', 'getprop', 'ro.build.version.sdk')).Stdout)[0]).Trim(), [ref]$deviceSdk)
        # A device left at a large text size makes lists longer and buttons wrap, so the receipt says which size it walked.
        $deviceFontScale = ([string]@((Invoke-WalkAdb @('shell', 'settings', 'get', 'system', 'font_scale')).Stdout)[0]).Trim()
        if ($reportedSerial -cne $Serial -or $deviceModel -cne $ExpectedModel) {
            throw "$Serial answers as $reportedSerial, model $deviceModel, not the expected $ExpectedModel. Nothing was changed on it."
        }
        $started = [DateTimeOffset]::UtcNow
        $startedEpoch = [long](@((Invoke-WalkAdb @('shell', 'date', '+%s')).Stdout)[0]).Trim()
        $stepRecords = [Collections.Generic.List[object]]::new()
        # Where the step in progress began, so a walk a call stops drops that step's half-done results.
        $stepStart = @{ Problems = 0; Records = 0; Screens = 0 }
        [void](Invoke-WalkAdb @('shell', 'input', 'keyevent', 'KEYCODE_WAKEUP'))
        $windows = (Invoke-WalkAdb @('shell', 'dumpsys', 'window')).Stdout -join "`n"
        if ($windows -match 'isKeyguardShowing=true') { throw "$Serial is on its lock screen. Unlock it by hand, then walk again." }

        if ($installApk) {
            if ($RestoreApp) { $kept = Save-WalkInstalledApp }
            Write-Host "[walk] installing $(Split-Path -Leaf $installApk) on $Serial"
            $installed = Invoke-WalkAdb (@('install') + $asUser + @('-r', $installApk))
            if ($installed.ExitCode -ne 0) {
                throw ("The build wouldn't install on $Serial, so nothing was walked: $($installed.Stdout -join ' '). " +
                    'If the signature clashes, patch with the key the installed Messenger uses (-Keystore). Messenger and its data were left alone.')
            }
        }
        [void](Invoke-WalkAdb (@('shell', 'am', 'force-stop') + $asUser + @($Package)))
        # Messenger's own launcher entry first, so each link lands in a running app, not a cold start.
        [void](Invoke-WalkAdb (@('shell', 'am', 'start') + $asUser + @('-W', '-n', "$Package/.auth.StartScreenActivity")))
        Start-Sleep -Seconds $SettleSeconds

        $dumpOnDevice = '/sdcard/hush-walk.xml'
        $shotOnDevice = '/sdcard/hush-walk.png'
        # A fresh dump of the screen in front, or '' when uiautomator couldn't make one. The old file
        # goes first, so a failed dump can never hand back the previous screen.
        function Read-WalkScreen([string]$Into) {
            [void](Invoke-WalkAdb @('shell', 'rm', '-f', $dumpOnDevice))
            $dumped = Invoke-WalkAdb @('shell', 'uiautomator', 'dump', $dumpOnDevice)
            if (($dumped.Stdout -join ' ') -notmatch 'dumped to') { return '' }
            $local = if ($Into) { $Into } else { Join-Path $OutDir 'walk-probe.xml' }
            $pulled = Invoke-WalkAdb @('pull', $dumpOnDevice, $local)
            if ($pulled.ExitCode -ne 0 -or -not (Test-Path -LiteralPath $local -PathType Leaf)) { return '' }
            return [IO.File]::ReadAllText($local)
        }
        function Close-WalkKeyboard {
            # Back only while the keyboard is up, where it closes the keyboard and leaves the screen alone.
            # Checked again after each Back, since a composer that takes focus late opens it again.
            for ($try = 0; $try -lt 3; $try++) {
                if (-not (Test-WalkKeyboardShown @((Invoke-WalkAdb @('shell', 'dumpsys', 'input_method')).Stdout))) { return }
                [void](Invoke-WalkAdb @('shell', 'input', 'keyevent', 'KEYCODE_BACK'))
                Start-Sleep -Seconds 1
            }
        }
        function Invoke-WalkTap([string]$Text) {
            # Never under the keyboard: close it first, then read the screen again.
            Close-WalkKeyboard
            $center = Find-WalkNodeCenter -Xml (Read-WalkScreen '') -Text $Text
            if ($null -eq $center) { return $false }
            [void](Invoke-WalkAdb @('shell', 'input', 'tap', [string]$center[0], [string]$center[1]))
            return $true
        }
        function Skip-WalkPermissionPrompt {
            # Messenger asks to post notifications after an install. That's the phone owner's call, so the prompt is
            # never answered: one Back puts it away and leaves the permission as it was.
            $front = Read-WalkResumedComponent @((Invoke-WalkAdb @('shell', 'dumpsys', 'activity', 'activities')).Stdout)
            if ($front -cnotmatch $WalkPermissionPrompt) { return }
            Write-Host '[walk] putting Messenger''s notification prompt away with Back, unanswered'
            [void](Invoke-WalkAdb @('shell', 'input', 'keyevent', 'KEYCODE_BACK'))
            Start-Sleep -Seconds 1
        }
        $size = @((Invoke-WalkAdb @('shell', 'wm', 'size')).Stdout | Where-Object { $_ -match '(\d+)x(\d+)' } |
            ForEach-Object { @([int]$Matches[1], [int]$Matches[2]) }) | Select-Object -Last 2
        $width, $height = if ($size.Count -eq 2) { $size } else { @(1080, 2340) }
        if ($installApk) {
            # The first start after an install upgrades Messenger's data. Until that's done a chat link stops on a blank
            # IntentHandlerActivity and the inbox won't dump (585 over 584.1 did both), so wait for the inbox or the
            # restore prompt that stands in front of it.
            # The clock, not a count of sleeps, ends the wait: a dump of a screen that's still busy can take seconds itself.
            $inboxMarker = (Get-WalkStepDefinition 'inbox').Marker
            $upgrade = [Diagnostics.Stopwatch]::StartNew()
            while ($upgrade.Elapsed.TotalSeconds -lt 90) {
                Skip-WalkPermissionPrompt
                [string]$front = Read-WalkScreen ''
                if ($front -match $inboxMarker -or (Test-WalkRestorePrompt $front)) { break }
                Start-Sleep -Seconds 5
            }
        }
        # Finds -Text on the Controls list and taps it. The section open already scrolled near the button, so the
        # search starts where it landed, goes down to the end of the list, then back up to the top. A direction ends
        # when a swipe moves nothing (same words in the same places), so a list stretched by a large font scale is
        # searched to its end. The screen signature can't tell that: it leaves out words and positions, so one
        # scrolled list of alike rows reads the same as the next.
        function Invoke-WalkFindAndTap([string]$Text) {
            foreach ($down in $true, $false) {
                $from, $to = if ($down) { 0.75, 0.4 } else { 0.35, 0.8 }
                $before = $null
                for ($i = 0; $i -lt 150; $i++) {
                    Close-WalkKeyboard
                    [string]$screen = Read-WalkScreen ''
                    $center = Find-WalkNodeCenter -Xml $screen -Text $Text
                    if ($null -ne $center) {
                        [void](Invoke-WalkAdb @('shell', 'input', 'tap', [string]$center[0], [string]$center[1]))
                        return $true
                    }
                    if ($screen) {
                        $mark = (@([regex]::Matches($screen, '\b(?:text|content-desc|bounds)="[^"]*"') | ForEach-Object { $_.Value }) -join '|')
                        if ($mark -ceq $before) { break }
                        $before = $mark
                    }
                    [void](Invoke-WalkAdb @('shell', 'input', 'swipe', [string]($width / 2), [string]([int]($height * $from)), [string]($width / 2), [string]([int]($height * $to)), '400'))
                    Start-Sleep -Milliseconds 700
                }
            }
            return $false
        }
        function Start-WalkSettings([string]$Page, [string]$Section = '') {
            $start = @('shell', 'am', 'start') + $asUser + @('-W', '--activity-clear-task', '-n', "$Package/$WalkSettingsEntry", '--es', $WalkPageExtra, $Page)
            if ($Section) { $start += @('--es', $WalkSectionExtra, $Section) }
            return Invoke-WalkAdb $start
        }

        function Start-WalkLink([string]$Uri) {
            # A cold start for every link: a running Messenger hands the link to whatever screen it already shows (a Hush
            # settings window, the chat, its own settings), so each step would only photograph the one before it. Crashes
            # are read from the crash buffer, which a force-stop doesn't write to.
            [void](Invoke-WalkAdb (@('shell', 'am', 'force-stop') + $asUser + @($Package)))
            Start-Sleep -Seconds 1
            return Invoke-WalkAdb (@('shell', 'am', 'start') + $asUser + @('-W', '-a', 'android.intent.action.VIEW', '-d', (ConvertTo-WalkShellWord $Uri), '-p', $Package))
        }
        function Start-WalkMessenger($Definition, [string]$Uri) {
            # The inbox has no link 584.1 routes from outside, so it gets the same cold start through its launcher activity.
            if ($Definition.Kind -cne 'inbox') { return Start-WalkLink $Uri }
            [void](Invoke-WalkAdb (@('shell', 'am', 'force-stop') + $asUser + @($Package)))
            Start-Sleep -Seconds 1
            return Invoke-WalkAdb (@('shell', 'am', 'start') + $asUser + @('-W', '-n', "$Package/$WalkInboxActivity"))
        }

        $plannedSteps = Get-WalkPlan -SkipSettings $SkipSettings -Thread $Thread -Visit $Visit -AppliedPatches $applied
        if ($Thread) {
            # Allowed, the overlay turns the chat link into a chat head over the launcher (the S22, 2026-12-26), and
            # the chat step fails with the launcher in front. Off, the same link opens MsysThreadViewActivity.
            $overlayWas = Get-WalkOverlayToPutBack @((Invoke-WalkAdb (@('shell', 'appops', 'get') + $asUser + @($Package, 'SYSTEM_ALERT_WINDOW'))).Stdout)
            if ($overlayWas) {
                [void](Invoke-WalkAdb (@('shell', 'appops', 'set') + $asUser + @($Package, 'SYSTEM_ALERT_WINDOW', 'deny')))
                Write-Host "[walk] Appear on top off for the walk (it was $overlayWas), so the chat link opens the chat, not a chat head"
            }
        }
        $shapesSeen = @{}
        foreach ($definition in $plannedSteps) {
            $stepStart = @{ Problems = $problems.Count; Records = $stepRecords.Count; Screens = $screens }
            $problem = $null
            $uri = if ($definition.Kind -ceq 'chat') { "fb-messenger://user-thread/$Thread" } else { $definition.Link }
            switch ($definition.Kind) {
                'settings' { $launch = Start-WalkSettings $definition.Page }
                'sheet' {
                    $launch = Start-WalkSettings 'home' $definition.Section
                    Start-Sleep -Seconds $SettleSeconds
                    if (-not (Invoke-WalkFindAndTap $definition.Button)) { $problem = "$($definition.Id): couldn't find its $($definition.Button) button on its $($definition.Section) page" }
                }
                default { $launch = Start-WalkMessenger $definition $uri }
            }
            Start-Sleep -Seconds $SettleSeconds
            Skip-WalkPermissionPrompt
            # Messenger puts its chat restore prompt in front now and then, as it does for anyone. It's never tapped: the
            # chat link opens past it without touching the backup, then the step opens again (the inbox by bringing its
            # launcher activity to the front). The step's own dump must then show its screen.
            for ($around = 0; $definition.Kind -cnotin 'settings', 'sheet' -and $Thread -and $around -lt 2; $around++) {
                if (-not (Test-WalkRestorePrompt (Read-WalkScreen ''))) { break }
                Write-Host "[walk] stepping around Messenger's chat restore prompt in front of $($definition.Id) through the chat"
                [void](Start-WalkLink "fb-messenger://user-thread/$Thread")
                Start-Sleep -Seconds $SettleSeconds
                $launch = if ($definition.Kind -ceq 'inbox') {
                    Invoke-WalkAdb (@('shell', 'am', 'start') + $asUser + @('-W', '--activity-reorder-to-front', '-n', "$Package/$WalkInboxActivity"))
                } else { Start-WalkMessenger $definition $uri }
                Start-Sleep -Seconds $SettleSeconds
            }
            if (-not $problem -and ($launch.Stdout -join "`n") -notmatch '(?m)^Status:\s*ok\r?$') { $problem = "$($definition.Id) wouldn't start" }
            $activity = Read-WalkResumedComponent @((Invoke-WalkAdb @('shell', 'dumpsys', 'activity', 'activities')).Stdout)
            # A cold start of 591 shows the inbox for several seconds before the chat link lands, longer on a busy PC.
            for ($landing = 0; $definition.Kind -ceq 'chat' -and $landing -lt 10 -and $activity -notmatch $definition.Activity; $landing++) {
                Start-Sleep -Seconds 2
                $activity = Read-WalkResumedComponent @((Invoke-WalkAdb @('shell', 'dumpsys', 'activity', 'activities')).Stdout)
            }
            $name = $definition.Id -replace '[^\w.-]', '_'
            $xmlFile = Join-Path $evidenceDir "$name.xml"
            $pngFile = Join-Path $evidenceDir "$name.png"
            $xml = Read-WalkSettledScreen -CloseKeyboard { Close-WalkKeyboard } -ReadScreen { Read-WalkScreen $xmlFile }
            [void](Invoke-WalkAdb @('shell', 'rm', '-f', $shotOnDevice))
            [void](Invoke-WalkAdb @('shell', 'screencap', '-p', $shotOnDevice))
            $shot = Invoke-WalkAdb @('pull', $shotOnDevice, $pngFile)
            if (-not $problem) { $problem = Test-WalkStepScreen -Definition $definition -Activity $activity -Xml $xml }
            $windowFile = Join-Path $evidenceDir "$name.window.txt"
            $secureShot = $false
            if (-not $problem -and ($shot.ExitCode -ne 0 -or -not (Test-WalkPng $pngFile))) {
                # Screencap can't take a FLAG_SECURE window. Where the step's window is secure by design, its
                # dumpsys entry stands in, and only when that entry shows the flag.
                if ($definition.SecureBelowSdk -and $deviceSdk -gt 0 -and $deviceSdk -lt $definition.SecureBelowSdk) {
                    $entry = Get-WalkSettingsWindows @((Invoke-WalkAdb @('shell', 'dumpsys', 'window', 'windows')).Stdout)
                    if (Test-WalkSecureWindow $entry) {
                        [IO.File]::WriteAllText($windowFile, $entry)
                        Remove-Item -LiteralPath $pngFile -Force -ErrorAction SilentlyContinue
                        $secureShot = $true
                    }
                }
                if (-not $secureShot) { $problem = "$($definition.Id) left no screenshot" }
            }
            if (-not $problem) {
                $shape = Get-WalkScreenSignature -Xml $xml
                if ($shapesSeen.ContainsKey($shape)) { $problem = "$($definition.Id) showed the same screen as $($shapesSeen[$shape])" }
                else { $shapesSeen[$shape] = $definition.Id }
            }
            if ($definition.Kind -ceq 'sheet' -and -not (Invoke-WalkTap $definition.Close)) {
                [void](Invoke-WalkAdb @('shell', 'input', 'keyevent', 'KEYCODE_BACK'))
            }
            if ($problem) {
                $problems.Add($problem)
                Write-Host "[walk] $problem"
            } else {
                $screens++
                Write-Host "[walk] opened $($definition.Id) ($activity)"
            }
            if ($definition.Kind -ceq 'extra') { continue }
            $hashOf = { param($file) if (Test-Path -LiteralPath $file -PathType Leaf) { (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant() } else { '' } }
            $record = [ordered]@{
                id = $definition.Id; activity = $activity; opened = -not $problem; problem = [string]$problem
                screenshot = "steps/$name.png"; screenshotSha256 = (& $hashOf $pngFile)
                uiDump = "steps/$name.xml"; uiDumpSha256 = (& $hashOf $xmlFile)
            }
            if ($secureShot) {
                $record.screenshot = ''; $record.screenshotSha256 = ''
                $record.secureWindow = "steps/$name.window.txt"; $record.secureWindowSha256 = (& $hashOf $windowFile)
            }
            $stepRecords.Add($record)
        }
        [void](Invoke-WalkAdb @('shell', 'rm', '-f', $dumpOnDevice, $shotOnDevice))
        Remove-Item -LiteralPath (Join-Path $OutDir 'walk-probe.xml') -Force -ErrorAction SilentlyContinue
        # Back to the inbox, so the phone is left on Messenger's home screen.
        [void](Invoke-WalkAdb (@('shell', 'am', 'start') + $asUser + @('-W', '-n', "$Package/.auth.StartScreenActivity")))
        return (Complete-WalkReceipt)
    } catch [WalkBusyException] {
        # The steps before the stop stand. The one it interrupted is dropped, and the walk is PARTIAL.
        if ($problems.Count -gt $stepStart.Problems) { $problems.RemoveRange($stepStart.Problems, $problems.Count - $stepStart.Problems) }
        if ($stepRecords.Count -gt $stepStart.Records) { $stepRecords.RemoveRange($stepStart.Records, $stepRecords.Count - $stepStart.Records) }
        $screens = $stepStart.Screens
        $skips.Add("the rest of the walk, stopped since $($_.Exception.Message)")
        Write-Host "[walk] stopped: $($_.Exception.Message)"
        return (Complete-WalkReceipt)
    } finally {
        if ($overlayWas) {
            # Before -RestoreApp's own grant check, which then sees the mode it kept.
            try {
                [void](Invoke-WalkAdb (@('shell', 'appops', 'set') + $asUser + @($Package, 'SYSTEM_ALERT_WINDOW', $overlayWas)))
                Write-Host "[walk] Appear on top is back to $overlayWas"
            } catch {
                Write-Warning "Couldn't put Messenger's Appear on top back to $overlayWas on ${Serial}: $($_.Exception.Message) Set it with: adb -s $Serial shell appops set $(($asUser + @($Package)) -join ' ') SYSTEM_ALERT_WINDOW $overlayWas"
            }
        }
        if ($kept) {
            # A warning, not a throw, so a failure here never hides how the walk ended.
            try { Restore-WalkInstalledApp $kept }
            catch { Write-Warning "Couldn't put the earlier Messenger back on ${Serial}: $($_.Exception.Message) Its APKs are in $(Split-Path -Parent $kept.Files[0])." }
        }
        Exit-WalkLease $lease
    }
}

if ($MyInvocation.InvocationName -ne '.') {
    if (-not $Root) { $Root = Split-Path -Parent $PSScriptRoot }
    $Root = [IO.Path]::GetFullPath($Root)
    # The chat link is one remote shell line, so the user id has to be just digits.
    if (-not $Adb) {
        $Adb = (Get-Command adb -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1).Source
        if (-not $Adb -and $env:ANDROID_HOME) { $Adb = Join-Path $env:ANDROID_HOME 'platform-tools/adb.exe' }
        if (-not $Adb -or -not (Test-Path -LiteralPath $Adb)) { throw 'No adb found. Pass -Adb or put it on the PATH.' }
    }
    if (-not $Serial) {
        # The release order: the first device on the walk list that's attached and free, never a wait for a busy one.
        if (-not $ReleaseConfig) { $ReleaseConfig = [Environment]::GetEnvironmentVariable('HUSH_RELEASE_CONFIG', 'User') }
        if (-not $ReleaseConfig -or -not (Test-Path -LiteralPath $ReleaseConfig -PathType Leaf)) { throw 'Name the device with -Serial, or point -ReleaseConfig (HUSH_RELEASE_CONFIG) at the walk list.' }
        $attached = @(& $Adb devices | Where-Object { $_ -cmatch '^(\S+)\s+device\s*$' } | ForEach-Object { $Matches[1] })
        # When the walk patches a fixture, a device whose Messenger build has none is passed over for the next one.
        $fixtureCodes = $null
        if (-not $Apk -and -not $SkipPatch -and $env:HUSH_NATIVE_FIXTURES -and (Test-Path -LiteralPath $env:HUSH_NATIVE_FIXTURES -PathType Container)) {
            $fixtureCodes = @(Get-ChildItem -LiteralPath $env:HUSH_NATIVE_FIXTURES -File -Filter 'messenger-*.apk' |
                ForEach-Object { if ($_.Name -cmatch '-(\d+)\.apk\z') { $Matches[1] } })
        }
        $readInstalled = { param($candidate, $model) Get-WalkInstalledVersionCode -AdbExe $Adb -Serial $candidate -ExpectedModel $model -Package $Package -LeaseDirectory $LeaseDirectory }
        $readSignedOut = { param($candidate, $model, $user) Test-WalkSignedOut -AdbExe $Adb -Serial $candidate -ExpectedModel $model -Package $Package -LeaseDirectory $LeaseDirectory -AndroidUser $user }
        $pick = Select-WalkDevice -Config (Get-Content -LiteralPath $ReleaseConfig -Raw | ConvertFrom-Json) -Package $Package -Attached $attached `
            -LeaseDirectory $LeaseDirectory -FixtureCodes $fixtureCodes -ReadInstalledCode $readInstalled -ReadSignedOut $readSignedOut -OnlySerial $ListedSerial
        foreach ($reason in $pick.Skipped) { Write-Host "[walk] passed over $reason" }
        $Serial = $pick.Serial
        if (-not $PSBoundParameters.ContainsKey('ExpectedModel') -and $pick.Model) { $ExpectedModel = $pick.Model }
        if (-not $PSBoundParameters.ContainsKey('Thread') -and $pick.Thread) { $Thread = $pick.Thread }
        if (-not $PSBoundParameters.ContainsKey('Keystore') -and $pick.Keystore) {
            $Keystore = $pick.Keystore; $KeyAlias = $pick.KeyAlias; $KeystorePassword = $pick.KeystorePassword
        }
        if (-not $PSBoundParameters.ContainsKey('RestoreApp')) { $RestoreApp = [switch]$pick.Restore }
        if (-not $PSBoundParameters.ContainsKey('AndroidUser') -and $pick.User) { $AndroidUser = $pick.User }
        Write-Host "[walk] walking on $Serial, the first free device on the walk list$(if ($RestoreApp) { ', and putting its own Messenger back after' })"
    }
    if ($Thread -and $Thread -notmatch '^\d+$') { throw "-Thread takes a chat's numeric user id, not '$Thread'." }
    # Each device gets its own folder by default, since a walk clears its steps and receipt when it starts.
    if (-not $PSBoundParameters.ContainsKey('OutDir') -and $Serial) { $OutDir = Join-Path $OutDir ($Serial -replace '[^\w.-]', '_') }
    $OutDir = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutDir)
    if (-not $PSBoundParameters.ContainsKey('Visit')) { $Visit = $WalkDefaultScreens }
    if (-not $Bundle) {
        $versionLine = Select-String -LiteralPath (Join-Path $Root 'gradle.properties') -Pattern '^version=(.+)$' | Select-Object -First 1
        if (-not $versionLine) { throw 'gradle.properties has no version line.' }
        $Bundle = Join-Path $Root "patches/build/libs/patches-$($versionLine.Matches[0].Groups[1].Value.Trim()).mpp"
    }
    $Bundle = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Bundle)
    if (-not $DesktopJar) { $DesktopJar = $env:HUSHMESSENGER_DESKTOP_JAR }
    if (-not $DesktopJar) { $DesktopJar = [Environment]::GetEnvironmentVariable('HUSHMESSENGER_DESKTOP_JAR', 'User') }
    if (-not $Java) { $Java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java' } }
    if (-not $Apk -and -not $SkipPatch -and $env:HUSH_NATIVE_FIXTURES -and (Test-Path -LiteralPath $env:HUSH_NATIVE_FIXTURES -PathType Container)) {
        $installedCode = if ($Serial -and $ExpectedModel) {
            Get-WalkInstalledVersionCode -AdbExe $Adb -Serial $Serial -ExpectedModel $ExpectedModel -Package $Package -LeaseDirectory $LeaseDirectory
        } else { '' }
        $Apk = Select-WalkFixtureApk -Directory $env:HUSH_NATIVE_FIXTURES -InstalledCode $installedCode -AllowUpgrade:(-not $RestoreApp)
        $stockName = Split-Path -Leaf $Apk
        $moved = $installedCode -and $stockName -cnotlike "*-$installedCode.apk"
        Write-Host "[walk] the device has build $(if ($installedCode) { $installedCode } else { 'none' }), so $(if ($moved) { 'moving it up to' } else { 'patching' }) $stockName"
    }
    $receiptPath = Invoke-WalkApp -Serial $Serial -ExpectedModel $ExpectedModel -Package $Package -BundlePath $Bundle -StockApk $Apk `
        -Thread $Thread -Visit $Visit -SkipPatch:$SkipPatch -SkipSettings:$SkipSettings -SettleSeconds $SettleSeconds `
        -OutDir $OutDir -KeystorePath $Keystore -Alias $KeyAlias -StorePassword $KeystorePassword `
        -Jar $DesktopJar -JavaExe $Java -AdbExe $Adb -LeaseDirectory $LeaseDirectory -RestoreApp:$RestoreApp -AndroidUser $AndroidUser
    $receiptPath
    exit (Get-WalkExitCode (Get-Content -LiteralPath $receiptPath -Raw | ConvertFrom-Json).result)
}

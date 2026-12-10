<#
.SYNOPSIS
    Shared device-lease checks and ADB execution. Existing apps and data are preserved.
#>

# One shell line for the call check: how many calls telecom lists right now, the audio mode
# owner's mode, and the activity in front. Only the live values count: the call and audio-mode
# history further down both dumps would match a looser grep on any phone that ever took a call.
$HushThreadsCallProbe = "echo calls=`$(dumpsys telecom | grep -A1 'mCalls:' | grep -c TC@); dumpsys audio | grep -m1 -o 'mAudioModeOwner.*mMode=[A-Za-z_0-9]*'; dumpsys activity activities | grep topResumedActivity"

function Get-HushThreadsInputKind {
    <#
    .SYNOPSIS
        'touch' for a tap, swipe, key or text, 'screen' for an app start, a force-stop, an install
        or the wake key, and '' for an adb call that changes nothing anyone sees. Takes the
        arguments after -s <serial>; a shell command given as one string is split into words.
    #>
    param([AllowEmptyCollection()][string[]]$Arguments = @())
    $verb = [string]@($Arguments)[0]
    if ($verb -cin 'install', 'install-multiple', 'install-multi-package') { return 'screen' }
    if ($verb -cne 'shell') { return '' }
    $words = @((@($Arguments | Select-Object -Skip 1) -join ' ') -split '\s+' | Where-Object { $_ })
    if ($words.Count -eq 0) { return '' }
    if ($words[0] -ceq 'input') {
        if ($words.Count -ge 3 -and $words[1] -ceq 'keyevent' -and $words[2] -cin 'KEYCODE_WAKEUP', '224') { return 'screen' }
        return 'touch'
    }
    if ($words[0] -ceq 'am' -and $words.Count -ge 2 -and $words[1] -cin 'start', 'start-activity', 'force-stop', 'kill', 'instrument') { return 'screen' }
    if ($words[0] -ceq 'monkey') { return 'screen' }
    if ($words[0] -cin 'pm', 'cmd' -and $words.Count -ge 2 -and ($words[1] -clike 'install*' -or ($words[1] -ceq 'package' -and $words.Count -ge 3 -and $words[2] -clike 'install*'))) { return 'screen' }
    return ''
}

function Get-HushThreadsInputBlock {
    <#
    .SYNOPSIS
        Why nothing may act on the phone now, or '' when it may, from $HushThreadsCallProbe's
        output. A call telecom lists, or an audio mode other than normal (a VoIP call such as
        Aircall's, or a ringtone), blocks everything, and so does a probe that didn't answer. A
        -Touch also needs -Package in front, so a tap never lands on a call card or an app someone
        opened by hand. The S25 reads mMode=0 and the S22 mMode=MODE_NORMAL; both mean normal.
    #>
    param([AllowEmptyCollection()][string[]]$Lines = @(), [Parameter(Mandatory = $true)][string]$Package, [bool]$Touch)
    $text = $Lines -join "`n"
    $calls = [regex]::Match($text, '(?m)^calls=(\d+)\s*$')
    if (-not $calls.Success) { return "telecom didn't answer, so a call could be on" }
    if ([int]$calls.Groups[1].Value -gt 0) { return 'a call is on' }
    $mode = [regex]::Match($text, 'mAudioModeOwner\b.*?\bmMode=([A-Za-z_0-9]+)')
    if (-not $mode.Success) { return "the audio mode didn't read, so a call could be on" }
    if ($mode.Groups[1].Value -cnotin '0', 'MODE_NORMAL') { return "the audio mode is $($mode.Groups[1].Value), so a call or a ringtone is on" }
    if (-not $Touch) { return '' }
    $fronts = @([regex]::Matches($text, 'topResumedActivity[:=]\s*ActivityRecord\{\S+\s+u\d+\s+([^/\s]+)/') | ForEach-Object { $_.Groups[1].Value })
    if ($fronts -ccontains $Package) { return '' }
    return "$(if ($fronts.Count) { $fronts[0] } else { 'nothing readable' }) is in front, not $Package"
}

function Wait-HushThreadsCalm {
    <#
    .SYNOPSIS
        Reads the call probe right before an input, and throws when the phone isn't calm. A probe
        that fails or a call that is on gets re-read for up to -Seconds; a dumpsys that broke off
        is a reason to read again, never to go ahead.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Adb, [Parameter(Mandatory = $true)][string]$Serial,
        [scriptblock]$Invoker, [Parameter(Mandatory = $true)][string]$Package, [bool]$Touch, [int]$Seconds = 60
    )
    $deadline = [DateTimeOffset]::UtcNow.AddSeconds($Seconds)
    while ($true) {
        $probe = Invoke-HushThreadsAdbCommand -Adb $Adb -Invoker $Invoker -Arguments @('-s', $Serial, 'shell', $HushThreadsCallProbe)
        $block = Get-HushThreadsInputBlock -Lines @($probe.Output) -Package $Package -Touch $Touch
        if (-not $block) { return }
        # Something else in front won't change by waiting, and a tap must never land there.
        if ($Touch -and $block -clike '* is in front, not *') { throw "Stopped before an input on ${Serial}: $block." }
        if ([DateTimeOffset]::UtcNow -ge $deadline) { throw "Stopped before an input on ${Serial}: $block." }
        Start-Sleep -Seconds 3
    }
}

function Invoke-HushThreadsAdbCommand {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory = $true)][string]$Adb,
        [Parameter(Mandatory = $true)][string[]]$Arguments,
        [scriptblock]$Invoker,
        [switch]$RequireLease,
        # The app a tap, swipe or key is meant for. A leased input waits for a calm phone first.
        [string]$FrontPackage = 'com.instagram.barcelona'
    )

    if ($RequireLease) {
        if ($Arguments.Count -lt 3 -or $Arguments[0] -cne '-s') { throw 'A leased ADB command needs an exact -s serial.' }
        # Every tap, key, app start and install on a leased phone waits for the call check, so a
        # walk or install never lands on an incoming call card or under a call (the S25 carries a
        # work line).
        $kind = Get-HushThreadsInputKind -Arguments @($Arguments | Select-Object -Skip 2)
        return (Assert-HushThreadsDeviceLease -Adb $Adb -Serial $Arguments[1] -AdbInvoker $Invoker -Operation {
                if ($kind) { Wait-HushThreadsCalm -Adb $Adb -Serial $Arguments[1] -Invoker $Invoker -Package $FrontPackage -Touch ($kind -ceq 'touch') }
                Invoke-HushThreadsAdbCommand -Adb $Adb -Arguments $Arguments -Invoker $Invoker
            })
    }
    if ($Invoker) {
        $result = & $Invoker $Adb $Arguments
        if ($null -eq $result -or $null -eq $result.ExitCode) {
            throw 'The ADB invoker returned no exit code.'
        }
        return [pscustomobject]@{
            ExitCode = [int]$result.ExitCode
            Output = @($result.Output | ForEach-Object { "$_" })
        }
    }

    $PSNativeCommandUseErrorActionPreference = $false
    $output = @(& $Adb @Arguments 2>&1 | ForEach-Object { "$_" })
    [pscustomobject]@{ ExitCode = $LASTEXITCODE; Output = $output }
}

function Assert-HushThreadsDeviceLease {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory = $true)][string]$Adb,
        [Parameter(Mandatory = $true)][string]$Serial,
        [string]$OwnershipToken = $env:HUSHTHREADS_DEVICE_LEASE_TOKEN,
        [string]$ExpectedIdentity = $env:HUSHTHREADS_DEVICE_IDENTITY,
        [string]$LeaseDirectory = $env:HUSHTHREADS_DEVICE_LEASE_DIR,
        [scriptblock]$AdbInvoker,
        [scriptblock]$Operation
    )

    if ($Serial -notmatch '^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$') { throw 'Invalid device lease serial.' }
    if ([string]::IsNullOrWhiteSpace($OwnershipToken) -or [string]::IsNullOrWhiteSpace($ExpectedIdentity) -or
        [string]::IsNullOrWhiteSpace($LeaseDirectory)) {
        throw 'Device testing needs HUSHTHREADS_DEVICE_LEASE_DIR, HUSHTHREADS_DEVICE_LEASE_TOKEN and HUSHTHREADS_DEVICE_IDENTITY.'
    }
    $path = Join-Path $LeaseDirectory ($Serial + '.json')
    # Another session waiting for the phone may be reading the lease right now, so a sharing
    # violation (32, or 33 for a locked range) is retried for a few seconds. A missing lease, or a
    # lock that outlasts the retries, still stops the run.
    $stream = $null
    foreach ($delay in @(100, 250, 500, 1000, 2000, 0)) {
        try {
            $stream = [IO.File]::Open($path, [IO.FileMode]::Open, [IO.FileAccess]::ReadWrite, [IO.FileShare]::None)
            break
        } catch [IO.IOException] {
            if (($_.Exception.GetBaseException().HResult -band 0xFFFF) -notin 32, 33 -or $delay -eq 0) {
                throw "No readable exclusive device lease for $Serial. Acquire it before device testing."
            }
            Start-Sleep -Milliseconds $delay
        }
    }
    try {
        $reader = [IO.StreamReader]::new($stream, [Text.UTF8Encoding]::new($false), $false, 4096, $true)
        try { $raw = $reader.ReadToEnd() } finally { $reader.Dispose() }
        try { $lease = $raw | ConvertFrom-Json -ErrorAction Stop }
        catch { throw "Invalid device lease for $Serial." }
        if ($lease.schemaVersion -ne 1 -or $lease.project -cne 'HushThreads' -or
            $lease.serial -cne $Serial -or [string]::IsNullOrWhiteSpace($lease.chatIdentity) -or
            -not [string]::Equals($lease.ownershipToken, $OwnershipToken, [StringComparison]::Ordinal)) {
            throw "The device lease for $Serial belongs to another project or chat."
        }
        # PowerShell 7's ConvertFrom-Json hands back a DateTime for an ISO string, and that DateTime as
        # a string has no zone, so "...Z" read back as local time. Its Kind says which zone it's in.
        $expiry = [DateTimeOffset]::MinValue
        $parsed = if ($lease.expiresUtc -is [DateTime]) {
            $expiry = [DateTimeOffset]$lease.expiresUtc
            $true
        } else {
            [DateTimeOffset]::TryParse([string]$lease.expiresUtc, [Globalization.CultureInfo]::InvariantCulture,
                [Globalization.DateTimeStyles]::AssumeUniversal, [ref]$expiry)
        }
        if (-not $parsed -or $expiry -le [DateTimeOffset]::UtcNow) {
            throw "The device lease for $Serial is expired or has no valid UTC expiration."
        }
        $serialRead = Invoke-HushThreadsAdbCommand -Adb $Adb -Invoker $AdbInvoker -Arguments @('-s', $Serial, 'get-serialno')
        if ($serialRead.ExitCode -ne 0 -or (($serialRead.Output -join '').Trim()) -cne $Serial) {
            throw "ADB identity does not match leased serial $Serial."
        }
        $identityArgs = if ($Serial.StartsWith('emulator-', [StringComparison]::Ordinal)) {
            @('-s', $Serial, 'emu', 'avd', 'name')
        } else { @('-s', $Serial, 'shell', 'getprop', 'ro.product.model') }
        $identityRead = Invoke-HushThreadsAdbCommand -Adb $Adb -Invoker $AdbInvoker -Arguments $identityArgs
        $identityLines = @($identityRead.Output | ForEach-Object { $_.Trim() } | Where-Object { $_ })
        if ($Serial.StartsWith('emulator-', [StringComparison]::Ordinal) -and
            $identityLines.Count -gt 1 -and $identityLines[-1] -ceq 'OK') {
            $identityLines = $identityLines[0..($identityLines.Count - 2)]
        }
        $identity = $identityLines -join ''
        if ($identityRead.ExitCode -ne 0 -or $identity -cne $ExpectedIdentity) {
            throw "Device identity does not match HUSHTHREADS_DEVICE_IDENTITY for $Serial."
        }
        if ($expiry -le [DateTimeOffset]::UtcNow) { throw "The device lease for $Serial expired during identity verification." }
        # Renew only the token-checked lease held open exclusively. Never reclaim an expired lease,
        # and never shorten one: a holder who leased the device for a long check keeps the rest of
        # it. Cutting it to 20 minutes let the lease lapse mid-check, where another chat could take it.
        $renewal = [DateTimeOffset]::UtcNow.AddMinutes(20)
        $lease.expiresUtc = $(if ($expiry -gt $renewal) { $expiry } else { $renewal }).ToUniversalTime().ToString('o')
        $bytes = [Text.UTF8Encoding]::new($false).GetBytes(($lease | ConvertTo-Json -Depth 8))
        $stream.Position = 0
        $stream.SetLength(0)
        $stream.Write($bytes, 0, $bytes.Length)
        $stream.Flush($true)
        if ($Operation) { return (& $Operation) }
    } finally { $stream.Dispose() }
}

# Older callers get a refusal before ADB runs, rather than silently losing an account.
function Remove-AndroidPackageIfInstalled {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory = $true)][string]$Adb,
        [Parameter(Mandatory = $true)][string]$Serial,
        [Parameter(Mandatory = $true)][string]$PackageName
    )
    throw 'Replacement uninstall is disabled. Repatch with the installed signing key to preserve apps, accounts and data.'
}

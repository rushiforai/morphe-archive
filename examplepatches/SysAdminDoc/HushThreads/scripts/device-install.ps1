<#
.SYNOPSIS
    Shared device-lease checks and ADB execution. Existing apps and data are preserved.
#>

function Test-HushThreadsTouch {
    <#
    .SYNOPSIS
        Whether an adb call is a tap, swipe, key or text other than the wake key, the input that
        has to land in the app. Takes the arguments after -s <serial>; a shell command given as
        one string is split into words.
    #>
    param([AllowEmptyCollection()][string[]]$Arguments = @())
    if ([string]@($Arguments)[0] -cne 'shell') { return $false }
    $words = @((@($Arguments | Select-Object -Skip 1) -join ' ') -split '\s+' | Where-Object { $_ })
    if ($words.Count -eq 0 -or $words[0] -cne 'input') { return $false }
    return -not ($words.Count -ge 3 -and $words[1] -ceq 'keyevent' -and $words[2] -cin 'KEYCODE_WAKEUP', '224')
}

function Assert-HushThreadsFront {
    <#
    .SYNOPSIS
        Reads the activity in front right before a tap, swipe or key, and throws unless it's
        -Package's, so an input never lands in an app someone opened by hand.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Adb, [Parameter(Mandatory = $true)][string]$Serial,
        [scriptblock]$Invoker, [Parameter(Mandatory = $true)][string]$Package
    )
    $probe = Invoke-HushThreadsAdbCommand -Adb $Adb -Invoker $Invoker -Arguments @('-s', $Serial, 'shell', 'dumpsys activity activities | grep topResumedActivity')
    $fronts = @([regex]::Matches((@($probe.Output) -join "`n"), 'topResumedActivity[:=]\s*ActivityRecord\{\S+\s+u\d+\s+([^/\s]+)/') | ForEach-Object { $_.Groups[1].Value })
    if ($fronts -ccontains $Package) { return }
    throw "Stopped before an input on ${Serial}: $(if ($fronts.Count) { $fronts[0] } else { 'nothing readable' }) is in front, not $Package."
}

function Invoke-HushThreadsAdbCommand {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory = $true)][string]$Adb,
        [Parameter(Mandatory = $true)][string[]]$Arguments,
        [scriptblock]$Invoker,
        [switch]$RequireLease,
        # The app a tap, swipe or key is meant for. A leased one stops when another app is in front.
        [string]$FrontPackage = 'com.instagram.barcelona'
    )

    if ($RequireLease) {
        if ($Arguments.Count -lt 3 -or $Arguments[0] -cne '-s') { throw 'A leased ADB command needs an exact -s serial.' }
        $touch = Test-HushThreadsTouch -Arguments @($Arguments | Select-Object -Skip 2)
        return (Assert-HushThreadsDeviceLease -Adb $Adb -Serial $Arguments[1] -AdbInvoker $Invoker -Operation {
                if ($touch) { Assert-HushThreadsFront -Adb $Adb -Serial $Arguments[1] -Invoker $Invoker -Package $FrontPackage }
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

function Test-HushThreadsWirelessSerial {
    <#
    .SYNOPSIS
        Whether an adb serial is a wireless debugging endpoint, host:port or [IPv6]:port.
    #>
    param([AllowEmptyString()][string]$Serial)
    $match = [regex]::Match($Serial, '^(?:[A-Za-z0-9][A-Za-z0-9.-]{0,252}|\[[0-9A-Fa-f:.]{2,45}\]):(?<port>[1-9][0-9]{0,4})$')
    return $match.Success -and [int]$match.Groups['port'].Value -le 65535
}

function Get-HushThreadsHardwareSerial {
    <#
    .SYNOPSIS
        The hardware serial of the phone at a wireless endpoint, from ro.serialno. Throws when the
        phone gives none, or 'unknown', or one that couldn't be a lease file's name.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Adb, [Parameter(Mandatory = $true)][string]$Serial,
        [scriptblock]$AdbInvoker
    )
    $read = Invoke-HushThreadsAdbCommand -Adb $Adb -Invoker $AdbInvoker -Arguments @('-s', $Serial, 'shell', 'getprop', 'ro.serialno')
    $hardware = (@($read.Output) -join '').Trim()
    if ($read.ExitCode -ne 0 -or $hardware -eq '' -or $hardware -ieq 'unknown' -or
        $hardware -notmatch '^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$') {
        throw "The phone at $Serial gives no hardware serial to lease it by."
    }
    return $hardware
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

    $wireless = Test-HushThreadsWirelessSerial -Serial $Serial
    if (-not $wireless -and $Serial -notmatch '^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$') { throw 'Invalid device lease serial.' }
    if ([string]::IsNullOrWhiteSpace($OwnershipToken) -or [string]::IsNullOrWhiteSpace($ExpectedIdentity) -or
        [string]::IsNullOrWhiteSpace($LeaseDirectory)) {
        throw 'Device testing needs HUSHTHREADS_DEVICE_LEASE_DIR, HUSHTHREADS_DEVICE_LEASE_TOKEN and HUSHTHREADS_DEVICE_IDENTITY.'
    }
    # A phone on wireless debugging is reached at host:port, which names the connection rather than
    # the phone and can't be a file name. Its lease is the one taken under its hardware serial, the
    # same file a USB session uses, so the two transports can never both hold one phone. Every adb
    # call still goes to host:port.
    $leaseSerial = if ($wireless) { Get-HushThreadsHardwareSerial -Adb $Adb -Serial $Serial -AdbInvoker $AdbInvoker } else { $Serial }
    $path = Join-Path $LeaseDirectory ($leaseSerial + '.json')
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
                throw "No readable exclusive device lease for $leaseSerial. Acquire it before device testing."
            }
            Start-Sleep -Milliseconds $delay
        }
    }
    try {
        $reader = [IO.StreamReader]::new($stream, [Text.UTF8Encoding]::new($false), $false, 4096, $true)
        try { $raw = $reader.ReadToEnd() } finally { $reader.Dispose() }
        try { $lease = $raw | ConvertFrom-Json -ErrorAction Stop }
        catch { throw "Invalid device lease for $leaseSerial." }
        if ($lease.schemaVersion -ne 1 -or $lease.project -cne 'HushThreads' -or
            $lease.serial -cne $leaseSerial -or [string]::IsNullOrWhiteSpace($lease.chatIdentity) -or
            -not [string]::Equals($lease.ownershipToken, $OwnershipToken, [StringComparison]::Ordinal)) {
            throw "The device lease for $leaseSerial belongs to another project or chat."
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
            throw "The device lease for $leaseSerial is expired or has no valid UTC expiration."
        }
        $serialRead = Invoke-HushThreadsAdbCommand -Adb $Adb -Invoker $AdbInvoker -Arguments @('-s', $Serial, 'get-serialno')
        if ($serialRead.ExitCode -ne 0 -or (($serialRead.Output -join '').Trim()) -cne $Serial) {
            throw "ADB identity does not match leased serial $Serial."
        }
        # The address was read before the lease was open, and a network can hand it to another
        # phone in between, so the phone behind it is asked again now the lease is held.
        if ($wireless -and (Get-HushThreadsHardwareSerial -Adb $Adb -Serial $Serial -AdbInvoker $AdbInvoker) -cne $leaseSerial) {
            throw "The phone at $Serial is no longer $leaseSerial."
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

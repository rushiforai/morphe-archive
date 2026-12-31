<# Exclusive whole-device leases. Expiration is never permission to steal a device. #>
function Invoke-HushPinterestAdbRaw {
    param([Parameter(Mandatory)][string]$Adb, [Parameter(Mandatory)][string[]]$Arguments,
        [scriptblock]$Invoker)
    if ($Invoker) {
        $result = & $Invoker $Adb $Arguments
        if ($null -eq $result -or $null -eq $result.ExitCode) { throw 'The ADB invoker returned no exit code.' }
        return [pscustomobject]@{ ExitCode = [int]$result.ExitCode; Output = @($result.Output | ForEach-Object { "$_" }) }
    }
    $PSNativeCommandUseErrorActionPreference = $false
    $output = @(& $Adb @Arguments 2>&1 | ForEach-Object { "$_" })
    [pscustomobject]@{ ExitCode = $LASTEXITCODE; Output = $output }
}

$script:HushPinterestAdbTargets = @{}

<#
.SYNOPSIS
    The adb transport for a phone serial: the serial itself on USB, or the IP:port adb lists for it
    while the phone is off USB on wireless debugging.
.DESCRIPTION
    Leases, identities and reports stay keyed to the serial; only the `adb -s` target changes. A
    wireless transport counts only when the phone behind it answers ro.serialno with the exact
    serial. The address is kept for the rest of the run, since wireless debugging only moves it
    when it restarts. Emulators and addresses pass through untouched.
#>
function Resolve-HushPinterestAdbTarget {
    param([Parameter(Mandatory)][string]$Adb, [Parameter(Mandatory)][string]$Serial, [scriptblock]$Invoker)
    if ($Serial -match ':' -or $Serial -like 'emulator-*') { return $Serial }
    if ($script:HushPinterestAdbTargets.ContainsKey($Serial)) { return $script:HushPinterestAdbTargets[$Serial] }
    $listed = Invoke-HushPinterestAdbRaw -Adb $Adb -Invoker $Invoker -Arguments @('devices')
    $ready = @($listed.Output | ForEach-Object { if ($_ -match '^(\S+)\s+device\b') { $Matches[1] } })
    if ($ready -ccontains $Serial) { return $Serial }
    foreach ($candidate in @($ready | Where-Object { $_ -match ':\d+$' -or $_ -clike "adb-$Serial-*" })) {
        $reply = Invoke-HushPinterestAdbRaw -Adb $Adb -Invoker $Invoker `
            -Arguments @('-s', $candidate, 'shell', 'getprop', 'ro.serialno')
        if ($reply.ExitCode -eq 0 -and ($reply.Output -join '').Trim() -ceq $Serial) {
            Write-Host "[device] $Serial is on wireless debugging at $candidate"
            $script:HushPinterestAdbTargets[$Serial] = $candidate
            return $candidate
        }
    }
    return $Serial
}

function Invoke-HushPinterestAdbCommand {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Adb, [Parameter(Mandatory)][string[]]$Arguments,
        [scriptblock]$Invoker)
    # A test's invoker stands in for adb and answers only what it was written for.
    if (-not $Invoker -and $Arguments.Count -ge 2 -and $Arguments[0] -ceq '-s') {
        $target = Resolve-HushPinterestAdbTarget -Adb $Adb -Serial $Arguments[1]
        if ($target -cne $Arguments[1]) { $Arguments = @('-s', $target) + @($Arguments | Select-Object -Skip 2) }
    }
    Invoke-HushPinterestAdbRaw -Adb $Adb -Arguments $Arguments -Invoker $Invoker
}

function Format-HushPinterestAdbFailure {
    param([string]$Message, $Result)
    $detail = @($Result.Output | Select-Object -First 3) -join '; '
    $suffix = if ([string]::IsNullOrWhiteSpace($detail)) { '' } else { " Output: $detail" }
    "$Message (ADB exit $($Result.ExitCode)).$suffix"
}

function ConvertTo-HushLeaseTime($Value) {
    # ConvertFrom-Json hands a Z time back as a Utc DateTime unless -DateKind String kept the text,
    # and [DateTimeOffset]::Parse prints that DateTime without its zone, then reads it as local time.
    if ($Value -is [DateTime]) { return [DateTimeOffset]$Value }
    return [DateTimeOffset]::Parse([string]$Value, [Globalization.CultureInfo]::InvariantCulture)
}

function Read-HushLeaseRecord($Stream) {
    if ($Stream.Length -gt 32768) { throw 'Invalid device lease size.' }
    $bytes = [byte[]]::new([int]$Stream.Length)
    $Stream.Position = 0
    $read = $Stream.Read($bytes, 0, $bytes.Length)
    if ($read -ne $bytes.Length) { throw 'Incomplete device lease.' }
    $json = [Text.Encoding]::UTF8.GetString($bytes)
    # PowerShell 7.5 converts ISO dates to local DateTime unless told to preserve the strings.
    $record = if ((Get-Command ConvertFrom-Json).Parameters.ContainsKey('DateKind')) {
        $json | ConvertFrom-Json -DateKind String
    } else { $json | ConvertFrom-Json }
    if ($record.schemaVersion -ne 1 -or -not $record.project -or -not $record.chatIdentity -or
        -not $record.ownershipToken -or -not $record.serial) { throw 'Invalid device lease identity.' }
    $expiry = ConvertTo-HushLeaseTime $record.expiresUtc
    if ($expiry.Offset -ne [TimeSpan]::Zero) { throw 'Device lease expiry must be UTC.' }
    return $record
}

function Open-HushLeaseFile {
    param([Parameter(Mandatory)][string]$LeasePath, [Parameter(Mandatory)][IO.FileAccess]$Access)
    # Ownership checks and renewal hold the lease under an exclusive handle. Another session
    # waiting for the phone may be reading the same file at that moment, so a sharing violation
    # (32 or 33) is retried for a few seconds. A missing lease, any other error, or a lock that
    # outlasts the retries still stops the run.
    foreach ($delay in @(100, 250, 500, 1000, 2000, 0)) {
        try {
            return [IO.File]::Open($LeasePath, [IO.FileMode]::Open, $Access, [IO.FileShare]::None)
        } catch [IO.IOException] {
            if (($_.Exception.GetBaseException().HResult -band 0xFFFF) -notin 32, 33 -or $delay -eq 0) { throw }
            Start-Sleep -Milliseconds $delay
        }
    }
}

function Write-HushLeaseRecord($Stream, $Record) {
    $bytes = [Text.Encoding]::UTF8.GetBytes(($Record | ConvertTo-Json -Compress))
    $Stream.Position = 0
    $Stream.SetLength(0)
    $Stream.Write($bytes, 0, $bytes.Length)
    $Stream.Flush($true)
}

function Renew-HushDeviceLease {
    param([Parameter(Mandatory)]$Lease)
    $stream = Open-HushLeaseFile $Lease.Path ReadWrite
    try {
        $record = Read-HushLeaseRecord $stream
        if ($record.serial -ne $Lease.Serial -or $record.project -ne $Lease.Project -or
            $record.chatIdentity -ne $Lease.ChatIdentity -or $record.ownershipToken -cne $Lease.Token) {
            throw 'Device lease ownership changed. Mutation refused.'
        }
        if ((ConvertTo-HushLeaseTime $record.expiresUtc) -le [DateTimeOffset]::UtcNow) {
            throw 'Device lease expired. Confirm the previous test stopped before reclaiming it.'
        }
        # A Z time: other lease readers in the device pool take +00:00 as expired.
        $record.expiresUtc = [DateTimeOffset]::UtcNow.AddMinutes($Lease.Minutes).UtcDateTime.ToString('o')
        Write-HushLeaseRecord $stream $record
    } finally { $stream.Dispose() }
}

function Exit-HushDeviceLease {
    param($Lease)
    if (-not $Lease -or -not $Lease.Owned) { return }
    if (-not (Test-Path -LiteralPath $Lease.Path)) { throw 'Owned device lease disappeared.' }
    $stream = Open-HushLeaseFile $Lease.Path Read
    try {
        $record = Read-HushLeaseRecord $stream
        if ($record.ownershipToken -cne $Lease.Token -or $record.serial -ne $Lease.Serial) {
            throw 'Device lease ownership changed. Release refused.'
        }
    } finally { $stream.Dispose() }
    Remove-Item -LiteralPath $Lease.Path -ErrorAction Stop
}

function Get-HushDeviceIdentity {
    param([string]$Adb, [string]$Serial, [scriptblock]$AdbInvoker)
    $values = @{}
    foreach ($query in @(
        @{ Name = 'State'; Args = @('get-state') },
        @{ Name = 'Serial'; Args = @('get-serialno') },
        @{ Name = 'Model'; Args = @('shell', 'getprop', 'ro.product.model') },
        @{ Name = 'Build'; Args = @('shell', 'getprop', 'ro.build.fingerprint') },
        @{ Name = 'Api'; Args = @('shell', 'getprop', 'ro.build.version.sdk') },
        @{ Name = 'Abi'; Args = @('shell', 'getprop', 'ro.product.cpu.abi') }
    )) {
        $reply = Invoke-HushPinterestAdbCommand -Adb $Adb -Invoker $AdbInvoker -Arguments (@('-s', $Serial) + $query.Args)
        if ($reply.ExitCode -ne 0) { throw (Format-HushPinterestAdbFailure "Device identity check failed" $reply) }
        $values[$query.Name] = ($reply.Output -join '').Trim()
    }
    if ($values.Serial -cne $Serial -and -not $AdbInvoker -and
            $values.Serial -ceq (Resolve-HushPinterestAdbTarget -Adb $Adb -Serial $Serial)) {
        # On wireless debugging adb names the transport by its address, and the resolver already
        # matched the phone's own ro.serialno to the serial.
        $values.Serial = $Serial
    }
    if ($values.State -ne 'device' -or $values.Serial -cne $Serial -or -not $values.Model -or
        -not $values.Build -or $values.Api -notmatch '^\d+$' -or [int]$values.Api -lt 29 -or -not $values.Abi) {
        throw "Device identity refused for $Serial. Expected a ready API 29+ device with the exact serial."
    }
    if ($Serial -like 'emulator-*') {
        $reply = Invoke-HushPinterestAdbCommand -Adb $Adb -Invoker $AdbInvoker -Arguments @('-s', $Serial, 'emu', 'avd', 'name')
        $values.Avd = @($reply.Output | Where-Object { $_ -and $_ -ne 'OK' }) -join ''
        if ($reply.ExitCode -ne 0 -or -not $values.Avd) { throw 'Emulator identity check failed.' }
    }
    return [pscustomobject]$values
}

function Confirm-HushLeasedDevice {
    param([string]$Adb, $Lease, [scriptblock]$Invoker, $Identity)
    Renew-HushDeviceLease $Lease
    if (-not $Identity) { $Identity = Get-HushDeviceIdentity -Adb $Adb -Serial $Lease.Serial -AdbInvoker $Invoker }
    $stream = Open-HushLeaseFile $Lease.Path ReadWrite
    try {
        $record = Read-HushLeaseRecord $stream
        if ($record.serial -cne $Lease.Serial -or $record.project -cne $Lease.Project -or
            $record.chatIdentity -cne $Lease.ChatIdentity -or $record.ownershipToken -cne $Lease.Token) {
            throw 'Device lease ownership changed. Identity binding refused.'
        }
        if ($record.expectedIdentity -and $record.expectedIdentity -cne $Identity.Avd -and
            $record.expectedIdentity -cne $Identity.Model) { throw 'Device identity differs from its caller lease.' }
        $fields = @('Serial', 'Model', 'Build', 'Api', 'Abi', 'Avd')
        if ($record.deviceIdentity) {
            foreach ($field in $fields) {
                if (-not $record.deviceIdentity.PSObject.Properties[$field] -or
                    [string]$record.deviceIdentity.$field -cne [string]$Identity.$field) {
                    throw 'Device identity changed at the leased serial. Mutation refused.'
                }
            }
        } else {
            if (-not $Lease.Owned -and -not $record.expectedIdentity) {
                throw 'The caller lease has no original device identity or expected profile. Mutation refused.'
            }
            $snapshot = [ordered]@{}
            foreach ($field in $fields) { $snapshot[$field] = [string]$Identity.$field }
            $record | Add-Member -NotePropertyName deviceIdentity -NotePropertyValue ([pscustomobject]$snapshot) -Force
            Write-HushLeaseRecord $stream $record
        }
        return $Identity
    } finally { $stream.Dispose() }
}

function Enter-HushDeviceLease {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Adb, [Parameter(Mandatory)][string]$Serial,
        [string]$Project = 'HushPinterest', [string]$ChatIdentity = $env:HUSHPINTEREST_CHAT_ID,
        [string]$LeaseToken = $env:HUSHPINTEREST_DEVICE_LEASE_TOKEN,
        [string]$LeaseDirectory = $env:HUSHPINTEREST_DEVICE_LEASE_DIR,
        [ValidateRange(1, 120)][int]$Minutes = 30, [scriptblock]$AdbInvoker)
    if ($Serial -notmatch '^[A-Za-z0-9][A-Za-z0-9._-]*$') { throw 'An exact filesystem-safe device serial is required.' }
    if (-not $LeaseDirectory) {
        $LeaseDirectory = [Environment]::GetEnvironmentVariable('HUSHPINTEREST_DEVICE_LEASE_DIR', [EnvironmentVariableTarget]::User)
    }
    if (-not $LeaseDirectory) { throw 'Set HUSHPINTEREST_DEVICE_LEASE_DIR to the shared device pool lease directory.' }
    $directory = [IO.Path]::GetFullPath($LeaseDirectory)
    [void][IO.Directory]::CreateDirectory($directory)
    $path = Join-Path $directory "$Serial.json"
    $owned = $false
    if ($LeaseToken) {
        $stream = Open-HushLeaseFile $path Read
        try { $record = Read-HushLeaseRecord $stream } finally { $stream.Dispose() }
        if ($record.serial -cne $Serial -or $record.project -cne $Project -or
            $record.ownershipToken -cne $LeaseToken -or ($ChatIdentity -and $record.chatIdentity -cne $ChatIdentity)) {
            throw "Device $Serial is leased to another caller."
        }
        $ChatIdentity = $record.chatIdentity
    } else {
        if (-not $ChatIdentity) { $ChatIdentity = "local-process-$PID" }
        $LeaseToken = [guid]::NewGuid().ToString('D')
        try { $stream = [IO.File]::Open($path, [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None) }
        catch [IO.IOException] {
            if (-not (Test-Path -LiteralPath $path)) { throw }
            $held = Get-Content -LiteralPath $path -Raw | ConvertFrom-Json
            if ((ConvertTo-HushLeaseTime $held.expiresUtc) -le [DateTimeOffset]::UtcNow) {
                throw "Device $Serial has an expired lease. Confirm the previous test stopped before removing it."
            }
            throw "Device $Serial is leased to another caller."
        }
        try {
            Write-HushLeaseRecord $stream ([pscustomobject]@{ schemaVersion = 1; serial = $Serial;
                project = $Project; chatIdentity = $ChatIdentity; ownershipToken = $LeaseToken;
                acquiredUtc = [DateTimeOffset]::UtcNow.UtcDateTime.ToString('o'); expiresUtc = [DateTimeOffset]::UtcNow.AddMinutes($Minutes).UtcDateTime.ToString('o');
                purpose = 'Guarded development install or device test'; processId = $PID })
            $owned = $true
        } finally { $stream.Dispose() }
    }
    $lease = [pscustomobject]@{ Path = $path; Serial = $Serial; Project = $Project;
        ChatIdentity = $ChatIdentity; Token = $LeaseToken; Owned = $owned; Minutes = $Minutes; Identity = $null }
    try {
        Renew-HushDeviceLease $lease
        $lease.Identity = Get-HushDeviceIdentity -Adb $Adb -Serial $Serial -AdbInvoker $AdbInvoker
        $lease.Identity = Confirm-HushLeasedDevice -Adb $Adb -Lease $lease -Invoker $AdbInvoker -Identity $lease.Identity
        Write-Host "[device] $Serial $($lease.Identity.Model), API $($lease.Identity.Api), $($lease.Identity.Build) $($lease.Identity.Avd)"
        return $lease
    } catch { Exit-HushDeviceLease $lease; throw }
}

function Invoke-HushLeasedAdb {
    param([string]$Adb, [Parameter(Mandatory)]$Lease, [string[]]$Arguments, [scriptblock]$Invoker)
    [void](Confirm-HushLeasedDevice -Adb $Adb -Lease $Lease -Invoker $Invoker)
    Invoke-HushPinterestAdbCommand -Adb $Adb -Invoker $Invoker -Arguments (@('-s', $Lease.Serial) + $Arguments)
}

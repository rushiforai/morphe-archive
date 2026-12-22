<#
.SYNOPSIS
    Finds a Python 3 interpreter new enough to run the repository's tooling scripts.

.DESCRIPTION
    Scripts such as retarget.ps1 and release.ps1 used to hardcode `py.exe -3.13`, which fails on
    machines with another Python 3.x minor release or on non-Windows hosts. This probes explicit
    overrides, HUSHPINE_PYTHON, the Windows Python launcher (`py -3`), `python3`, and `python`
    in order and returns the first interpreter meeting the minimum version.
#>

function Get-PythonVersion {
    <# Returns a [version] for the candidate (Major.Minor), or $null if it will not run. #>
    param(
        [Parameter(Mandatory = $true)][string]$Executable,
        [string[]]$PrefixArgs = @()
    )

    $previousErrorActionPreference = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        $global:LASTEXITCODE = 0
        $output = & $Executable @PrefixArgs '--version' 2>&1
        $exitCode = $LASTEXITCODE
    } catch {
        return $null
    } finally {
        $ErrorActionPreference = $previousErrorActionPreference
    }
    if ($exitCode -ne 0) { return $null }
    foreach ($line in @($output)) {
        if ("$line" -match 'Python\s+([0-9]+)\.([0-9]+)') {
            return [version]::new([int]$Matches[1], [int]$Matches[2])
        }
    }
    return $null
}

function Resolve-Python {
    param(
        [string]$Explicit,
        [version]$Minimum = [version]::new(3, 11)
    )

    $candidates = [System.Collections.Generic.List[pscustomobject]]::new()
    foreach ($override in @($Explicit, $env:HUSHPINE_PYTHON)) {
        if (-not $override) { continue }
        $candidates.Add([pscustomobject]@{ Executable = $override; PrefixArgs = @(); Label = $override })
    }

    if ($IsWindows -or $env:OS -eq 'Windows_NT') {
        $candidates.Add([pscustomobject]@{ Executable = 'py.exe'; PrefixArgs = @('-3'); Label = 'py.exe -3' })
    }
    $candidates.Add([pscustomobject]@{ Executable = 'python3'; PrefixArgs = @(); Label = 'python3' })
    $candidates.Add([pscustomobject]@{ Executable = 'python'; PrefixArgs = @(); Label = 'python' })

    $seen = @{}
    $rejected = @()
    foreach ($candidate in $candidates) {
        if ($seen.ContainsKey($candidate.Label)) { continue }
        $seen[$candidate.Label] = $true
        $ver = Get-PythonVersion -Executable $candidate.Executable -PrefixArgs $candidate.PrefixArgs
        if ($null -ne $ver -and $ver -ge $Minimum) {
            return [pscustomobject]@{
                Executable = $candidate.Executable
                PrefixArgs = [string[]]$candidate.PrefixArgs
                Version    = $ver
            }
        }
        $rejected += if ($null -ne $ver) { "$($candidate.Label) is Python $ver" } else { "$($candidate.Label) would not run" }
    }

    throw ("No Python $Minimum or newer was found. Set HUSHPINE_PYTHON or install Python $Minimum+. " +
        'Tried: ' + ($rejected -join '; ') + '.')
}

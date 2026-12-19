<#
.SYNOPSIS
    The helpers scripts/release/release.ps1 runs its stages with: git, Gradle, Python and gh
    calls with their exit codes checked, and the checks a stage makes before it goes on.

.DESCRIPTION
    Dot-sourced by release.ps1 after its parameters and names are set. The functions read the
    release's $root, $Version, $tag, $Fixture, $assets and asset names from that script's scope.
#>

function Step([string]$Text) { Write-Host "[release] $Text" -ForegroundColor Cyan }

function Invoke-Git {
    # git against this checkout with no inherited git environment: a GIT_DIR left by a hook or
    # another tool points git -C somewhere else. The output comes back, $LASTEXITCODE says how it went.
    param([Parameter(Mandatory = $true)][string[]]$Arguments)
    $saved = @{}
    foreach ($variable in @(Get-ChildItem Env: | Where-Object { $_.Name -like 'GIT_*' })) {
        $saved[$variable.Name] = $variable.Value
        Remove-Item -LiteralPath ('Env:\' + $variable.Name)
    }
    try {
        & git -C $root @Arguments
    } finally {
        foreach ($name in $saved.Keys) { Set-Item -LiteralPath ('Env:\' + $name) -Value $saved[$name] }
    }
}

function Get-GitLine {
    param([string[]]$Arguments, [string]$What)
    $answer = @(Invoke-Git $Arguments)
    if ($LASTEXITCODE -ne 0) { throw "git could not read $What." }
    return ([string]($answer | Select-Object -First 1)).Trim()
}

function Get-TreeChanges {
    $changes = @(Invoke-Git @('status', '--porcelain', '--untracked-files=all'))
    if ($LASTEXITCODE -ne 0) { throw "git could not read the working tree at $root." }
    return $changes
}

function Assert-Clean {
    $changes = @(Get-TreeChanges)
    if ($changes.Count -gt 0) { throw "The working tree has changes, so what's checked isn't a commit: $($changes[0])" }
}

function Assert-SourceVersion {
    $source = Get-BundleVersion -Root $root
    if ($source -ne $Version) { throw "gradle.properties says $source, not $Version." }
}

function Test-Prepared {
    # The dated heading Morphe Manager reads, which only prepare writes.
    $path = Join-Path $root 'CHANGELOG.md'
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { return $false }
    return [regex]::IsMatch([IO.File]::ReadAllText($path), "(?m)^## $([regex]::Escape($Version)) \(\d{4}-\d{2}-\d{2}\)")
}

function Assert-Prepared {
    Assert-SourceVersion
    if (-not (Test-Prepared)) { throw "CHANGELOG.md has no dated $Version heading. Run -Stage prepare first." }
}

function Assert-OnMain {
    $branch = @(Invoke-Git @('symbolic-ref', '--quiet', '--short', 'HEAD'))
    if ($LASTEXITCODE -ne 0 -or ([string]($branch | Select-Object -First 1)).Trim() -ne 'main') {
        throw 'Releases are cut on main, and HEAD is not on it.'
    }
}

function Get-RemoteRef {
    # The commit origin holds at a ref, peeled when it's a tag, or '' when origin has no such ref.
    param([string]$Ref)
    $lines = @(Invoke-Git @('ls-remote', 'origin', $Ref, "$Ref^{}"))
    if ($LASTEXITCODE -ne 0) { throw "git could not read $Ref from origin." }
    $peeled = @($lines | Where-Object { "$_" -match ('\s' + [regex]::Escape("$Ref^{}") + '$') })
    $plain = @($lines | Where-Object { "$_" -match ('\s' + [regex]::Escape($Ref) + '$') })
    $line = if ($peeled.Count -gt 0) { $peeled[0] } elseif ($plain.Count -gt 0) { $plain[0] } else { '' }
    return ([string]$line -split '\s+')[0]
}

function Get-LocalTag {
    $local = @(Invoke-Git @('rev-parse', '--verify', '--quiet', "refs/tags/$tag^{commit}"))
    if ($LASTEXITCODE -ne 0) { return '' }
    return ([string]($local | Select-Object -First 1)).Trim()
}

function Assert-PushedHead {
    Assert-Clean
    $head = Get-GitLine @('rev-parse', 'HEAD') 'HEAD'
    $remote = Get-RemoteRef 'refs/heads/main'
    if ($head -ne $remote) {
        throw "HEAD $head isn't origin's main ($remote). Run -Stage preflight, which pushes the prep commit."
    }
    return $head
}

function Push-Main {
    param([string]$What)
    Assert-OnMain
    Invoke-Git @('push', 'origin', 'HEAD:refs/heads/main') | Out-Host
    if ($LASTEXITCODE -ne 0) { throw "The push of $What did not pass (exit $LASTEXITCODE). Fix what the hook said and run this stage again." }
}

function Invoke-Gradle {
    param([Parameter(Mandatory = $true)][string[]]$Tasks)
    $wrapper = $env:HUSHTHREADS_BUILD_WRAPPER
    if ($wrapper -and -not (Test-Path -LiteralPath $wrapper -PathType Leaf)) {
        throw "HUSHTHREADS_BUILD_WRAPPER names $wrapper, which is not there."
    }
    $global:LASTEXITCODE = 0
    if ($wrapper) {
        & $wrapper -ProjectDir $root -Tasks $Tasks
    } else {
        Invoke-HeavyJob -Label "release gradle $($Tasks[0])" -ScriptBlock { & (Join-Path $root 'gradlew.bat') -p $root @Tasks }
    }
    if ($LASTEXITCODE -ne 0) { throw "Gradle $($Tasks -join ' ') did not pass (exit $LASTEXITCODE)." }
}

function Invoke-Python {
    # Isolated (-I), so nothing beside the script or in the working folder is imported in place of
    # the standard library.
    param([Parameter(Mandatory = $true)][string[]]$Arguments, [string]$What)
    # In @(), or a one-item answer comes back as a string and [0] reads its first letter.
    $python = @(if ($env:HUSHTHREADS_PYTHON) { $env:HUSHTHREADS_PYTHON }
        elseif (Get-Command py -CommandType Application -ErrorAction SilentlyContinue) { 'py', '-3' }
        elseif (Get-Command python -CommandType Application -ErrorAction SilentlyContinue) { 'python' }
        else { throw 'No Python 3 for the release text. Install it, or set HUSHTHREADS_PYTHON to one.' })
    $prefix = @($python | Select-Object -Skip 1)
    $global:LASTEXITCODE = 0
    & $python[0] @prefix -I @Arguments | Out-Host
    if ($LASTEXITCODE -ne 0) { throw "$What did not pass (exit $LASTEXITCODE)." }
}

function Invoke-ReleaseText {
    param([Parameter(Mandatory = $true)][string[]]$Arguments)
    Invoke-Python -Arguments (@((Join-Path $PSScriptRoot 'release_text.py')) + $Arguments) -What "The release text step '$($Arguments[0])'"
}

function Invoke-Gh {
    # gh with its exit code checked. -Probe asks a question: stderr is dropped and a failure comes
    # back as $null. Continue for the call alone, since Windows PowerShell 5.1 turns a redirected
    # native stderr into a terminating error under Stop.
    param([string]$What, [string[]]$Arguments, [switch]$Probe)
    $preference = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        $global:LASTEXITCODE = 0
        $output = if ($Probe) { @(& gh @Arguments 2>$null) } else { @(& gh @Arguments) }
    } finally {
        $ErrorActionPreference = $preference
    }
    if ($LASTEXITCODE -ne 0) {
        if ($Probe) { return $null }
        throw "$What did not pass (exit $LASTEXITCODE)."
    }
    return $output
}

function Invoke-FactsCheck {
    param([hashtable]$Arguments, [string]$What)
    $global:LASTEXITCODE = 0
    & (Join-Path $root 'scripts/validate-release-facts.ps1') -Root $root @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$What did not pass (exit $LASTEXITCODE)." }
}

function Invoke-FactsPrecheck {
    Step 'release facts, with the index still on the previous release'
    Invoke-FactsCheck -Arguments @{ SkipDescriptionTestCount = $true; AllowPublishedIndexLag = $true; SkipTestResults = $true } `
        -What 'The release facts check'
}

function Get-RepositorySlug {
    # The repository the index points Manager at, read the way the release facts check reads it.
    $url = [string](Get-Content -LiteralPath (Join-Path $root 'patches-bundle.json') -Raw | ConvertFrom-Json).download_url
    $match = [regex]::Match($url, '^https://github\.com/([^/\s]+/[^/\s]+)/releases/download/')
    if (-not $match.Success) { throw "patches-bundle.json's download_url names no GitHub repository: $url" }
    return $match.Groups[1].Value
}

function Get-Sha256([string]$Path) { (Get-FileHash -Algorithm SHA256 -LiteralPath $Path).Hash.ToLowerInvariant() }

function Get-ReleaseFixtures {
    # Every fixture for a declared version: threads-<version>-* in the fixture folder, the vendor's
    # .xapk or .apkm, or merged .apk files where there are no bundles. One Threads version can ship
    # as several architecture and density variants, each with its own code, so all of them are
    # patched. -Fixture names them instead.
    param([Parameter(Mandatory = $true)]$Target)
    if ($Fixture) {
        return @($Fixture | ForEach-Object {
                if (-not (Test-Path -LiteralPath $_ -PathType Leaf)) { throw "-Fixture names $_, which is not there." }
                $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($_)
            })
    }
    $folder = $env:HUSHTHREADS_FIXTURE_DIR
    return @(foreach ($build in @($Target.PackageVersions)) {
            $files = @(Get-ChildItem -LiteralPath $folder -File | Where-Object { $_.Name.StartsWith("threads-$build-") })
            $bundles = @($files | Where-Object { $_.Extension -in '.xapk', '.apkm' })
            $pick = @(if ($bundles.Count -gt 0) { $bundles } else { $files | Where-Object { $_.Extension -eq '.apk' } })
            if ($pick.Count -eq 0) {
                throw "Expected at least one threads-$build-* fixture in $folder; name them with -Fixture."
            }
            $pick | Sort-Object Name | ForEach-Object FullName
        })
}

function Assert-BuiltBundle {
    # What the receipt refuses, read before any fixture is patched: the bundle, its SBOM and
    # checksum, a stamp pinned to the commit (a tree with changes stamps 0) and the classes.dex
    # Morphe Manager loads.
    param([string]$Bundle, [string]$Commit)
    # bundle.sha256 and morphe-signing.pub's signature, read off the copy that's tagged and published.
    Invoke-ReleaseText -Arguments @('signed', '--version', $Version, '--bundle', $Bundle)
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [IO.Compression.ZipFile]::OpenRead($Bundle)
    try {
        $entry = $zip.GetEntry('META-INF/MANIFEST.MF')
        if ($null -eq $entry) { throw "$bundleName has no META-INF/MANIFEST.MF." }
        $reader = New-Object IO.StreamReader($entry.Open())
        try { $manifest = $reader.ReadToEnd() } finally { $reader.Dispose() }
        $dex = $zip.GetEntry('classes.dex')
        $hasDex = $null -ne $dex -and $dex.Length -gt 0
    } finally {
        $zip.Dispose()
    }
    $stamp = [regex]::Match($manifest, '(?m)^Timestamp: (\d+)').Groups[1].Value
    $seconds = Get-GitLine @('log', '-1', '--format=%ct', $Commit) "the time of $Commit"
    if ($stamp -ne "${seconds}000") {
        throw ("$bundleName is stamped '$stamp', not $Commit's time (${seconds}000). A tree with changes stamps 0, " +
            'so build it again from a clean checkout of the commit. Nothing was patched.')
    }
    if (-not $hasDex) { throw "$bundleName has no classes.dex, so Morphe Manager would load no patches from it. Nothing was patched." }
}

function Assert-AssetSums {
    $listed = @{}
    foreach ($line in [IO.File]::ReadAllLines((Join-Path $assets 'SHA256SUMS.txt'))) {
        $match = [regex]::Match($line, '^([0-9a-f]{64})\s+\*?(\S+)\s*$')
        if ($match.Success) { $listed[$match.Groups[2].Value] = $match.Groups[1].Value }
    }
    foreach ($name in $bundleName, $sbomName, $receiptName) {
        if ($listed[$name] -ne (Get-Sha256 (Join-Path $assets $name))) {
            throw "SHA256SUMS.txt doesn't list $name as it is in $assets. Run -Stage build again."
        }
    }
}

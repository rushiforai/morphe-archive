param(
    [string]$Repository = $env:GITHUB_REPOSITORY,
    [string]$SourceCommit = $env:GITHUB_SHA,
    [string]$ArtifactDirectory = 'build\release'
)

$ErrorActionPreference = 'Stop'
# Check native exit codes explicitly, including on Windows PowerShell.
$PSNativeCommandUseErrorActionPreference = $false

function Invoke-PublishCommand {
    param([string]$Command, [string[]]$Arguments)
    $output = & $Command @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Command failed: $($Arguments -join ' ')" }
    return $output
}

function Invoke-Git { param([string[]]$Arguments) Invoke-PublishCommand git (@('--no-pager') + $Arguments) }
function Invoke-Gh { param([string[]]$Arguments) Invoke-PublishCommand gh $Arguments }
function Get-ReleaseList {
    $pages = Invoke-Gh @('api', "repos/$Repository/releases", '--paginate', '--slurp') | ConvertFrom-Json
    foreach ($page in $pages) { foreach ($item in $page) { $item } }
}
function Get-Release {
    $items = @(Get-ReleaseList)
    if (@($items | Where-Object { $_.tag_name -eq $tag }).Count -eq 0) { return $null }
    return (Invoke-Gh @('release', 'view', $tag, '--repo', $Repository, '--json', 'tagName,isDraft,isPrerelease,assets') |
        ConvertFrom-Json)
}
function Get-Hash { param([string]$Path) (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant() }
function Compare-StableVersion {
    param([string]$Left, [string]$Right)
    foreach ($value in @($Left, $Right)) {
        if ($value -cnotmatch '^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$') {
            throw "Not a stable semantic version: $value"
        }
    }
    $leftParts = $Left.Split('.')
    $rightParts = $Right.Split('.')
    for ($i = 0; $i -lt 3; $i++) {
        if ($leftParts[$i].Length -ne $rightParts[$i].Length) {
            return [Math]::Sign($leftParts[$i].Length - $rightParts[$i].Length)
        }
        $comparison = [string]::CompareOrdinal($leftParts[$i], $rightParts[$i])
        if ($comparison -ne 0) { return [Math]::Sign($comparison) }
    }
    return 0
}
function Download-Asset {
    param([string]$Name, [string]$Directory)
    New-Item -ItemType Directory -Force -Path $Directory | Out-Null
    Invoke-Gh @('release', 'download', $tag, '--repo', $Repository, '--pattern', $Name, '--dir', $Directory) | Out-Null
    return (Join-Path $Directory $Name)
}
function Test-MetadataCommit {
    param([string]$Commit)
    if ((Invoke-Git @('show', '-s', '--format=%P', $Commit)) -ne $originalSource) { return $false }
    if ((Invoke-Git @('show', '-s', '--format=%an <%ae>', $Commit)) -ne
        'github-actions[bot] <41898282+github-actions[bot]@users.noreply.github.com>') { return $false }
    if ((Invoke-Git @('show', '-s', '--format=%s', $Commit)) -ne "chore: publish patch metadata for $tag") { return $false }
    $changed = @(Invoke-Git @('diff-tree', '--no-commit-id', '--name-only', '-r', $Commit))
    if ($changed.Count -eq 0 -or @($changed | Where-Object { $_ -notin $indexes }).Count -ne 0) { return $false }
    foreach ($name in $indexes) {
        $blob = Invoke-Git @('rev-parse', "${Commit}:$name")
        $expected = Invoke-Git @('hash-object', '--no-filters', (Join-Path $originalDirectory $name))
        if ($blob -ne $expected) { return $false }
    }
    return $true
}

$configuration = Get-Content -LiteralPath 'bundle.json' -Raw | ConvertFrom-Json
if ($configuration.repository -ne $Repository) { throw 'bundle.json does not match the repository.' }
$ArtifactDirectory = (Resolve-Path -LiteralPath $ArtifactDirectory).Path
$candidate = Get-Content -LiteralPath (Join-Path $ArtifactDirectory 'patches-bundle.json') -Raw | ConvertFrom-Json
$version = [string]$candidate.version
Compare-StableVersion $version $version | Out-Null
if ($version -ne $configuration.version) { throw 'Candidate version does not match bundle.json.' }
$tag = "v$version"
$indexes = @('patches-bundle.json', 'patches-list.json')
$payloadNames = @("patches-$version.mpp") + $indexes
$names = $payloadNames + @('SHA256SUMS')
# One atomic upload preserves ALL original bytes before any individual asset is uploaded.
# Reruns must never substitute a rebuilt bundle for a missing original asset.
$archiveName = 'publication.zip'
$workspace = Join-Path $ArtifactDirectory ('publish-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $workspace | Out-Null
try {
    Invoke-Git @('fetch', 'origin', 'main') | Out-Null
    $main = Invoke-Git @('rev-parse', 'refs/remotes/origin/main')
    $tagRefs = @(Invoke-Git @('ls-remote', 'origin', "refs/tags/$tag"))
    $originalSource = $SourceCommit
    $hasTag = $tagRefs.Count -gt 0
    if ($hasTag) {
        Invoke-Git @('fetch', 'origin', "refs/tags/$tag") | Out-Null
        $originalSource = Invoke-Git @('rev-parse', 'FETCH_HEAD^{commit}')
    }
    $remote = Get-Release
    if ($null -ne $remote -and -not $hasTag) { throw 'Release exists without its immutable source tag.' }
    if ($null -ne $remote -and $remote.isPrerelease) { throw 'Stable tag is already a prerelease.' }
    $originalDirectory = Join-Path $workspace 'original'
    New-Item -ItemType Directory -Path $originalDirectory | Out-Null
    $remoteNames = @()
    if ($null -ne $remote) { $remoteNames = @($remote.assets | ForEach-Object { $_.name }) }
    if ($archiveName -in $remoteNames) {
        $archive = Download-Asset $archiveName (Join-Path $workspace 'archive')
        Add-Type -AssemblyName System.IO.Compression.FileSystem
        $zip = [System.IO.Compression.ZipFile]::OpenRead($archive)
        try {
            $entries = @($zip.Entries | ForEach-Object { $_.FullName })
            if ($entries.Count -ne $names.Count -or
                @($entries | Sort-Object -Unique).Count -ne $names.Count -or
                @($entries | Where-Object { $_ -notin $names }).Count -ne 0) {
                throw 'Original publication archive has unexpected entries.'
            }
            foreach ($entry in $zip.Entries) {
                [System.IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $originalDirectory $entry.FullName))
            }
        } finally { $zip.Dispose() }
    } elseif ($remoteNames.Count -eq $names.Count -and
        @($remoteNames | Where-Object { $_ -notin $names }).Count -eq 0) {
        # Older complete releases need no new asset: their original manifest and files suffice.
        $archive = $null
        foreach ($name in $names) {
            Download-Asset $name $originalDirectory | Out-Null
        }
    } else {
        if ($remoteNames.Count -gt 0 -or ($null -ne $remote -and -not $remote.isDraft)) {
            throw 'Existing release lacks the original publication archive; refusing to replace its assets.'
        }
        foreach ($name in $names) {
            Copy-Item -LiteralPath (Join-Path $ArtifactDirectory $name) -Destination (Join-Path $originalDirectory $name)
        }
        $archive = Join-Path $workspace $archiveName
        Compress-Archive -LiteralPath @($names | ForEach-Object { Join-Path $originalDirectory $_ }) -DestinationPath $archive
    }
    $original = Get-Content -LiteralPath (Join-Path $originalDirectory 'patches-bundle.json') -Raw | ConvertFrom-Json
    $listing = Get-Content -LiteralPath (Join-Path $originalDirectory 'patches-list.json') -Raw | ConvertFrom-Json
    if ($original.version -ne $version -or $listing.version -ne $version -or
        $original.download_url -ne "https://github.com/$Repository/releases/download/$tag/patches-$version.mpp") {
        throw 'Original publication metadata does not match the candidate version/repository.'
    }
    $hashes = @{}
    foreach ($line in Get-Content -LiteralPath (Join-Path $originalDirectory 'SHA256SUMS')) {
        if ($line -cnotmatch '^([a-f0-9]{64})  ([A-Za-z0-9.-]+)$' -or
            $Matches[2] -notin $payloadNames -or $hashes.ContainsKey($Matches[2])) {
            throw 'Invalid original SHA256SUMS manifest.'
        }
        $hashes[$Matches[2]] = $Matches[1]
    }
    if ($hashes.Count -ne $payloadNames.Count) { throw 'Incomplete original manifest.' }
    foreach ($name in $payloadNames) {
        if ((Get-Hash (Join-Path $originalDirectory $name)) -ne $hashes[$name]) {
            throw "Original artifact fails SHA256 verification: $name"
        }
    }
    if ($SourceCommit -ne $originalSource -and -not (Test-MetadataCommit $SourceCommit)) {
        throw 'Existing tag points to a different source commit.'
    }
    if ($main -ne $originalSource -and -not (Test-MetadataCommit $main)) {
        throw 'main advanced with unrelated changes. Start a new version/workflow run.'
    }
    $advertisedPath = @(Invoke-Git @('ls-tree', '--name-only', $main, '--', 'patches-bundle.json'))
    if ($advertisedPath.Count -gt 0) {
        $advertised = (Invoke-Git @('show', "${main}:patches-bundle.json") | Out-String | ConvertFrom-Json).version
        $comparison = Compare-StableVersion $version $advertised
        if ($comparison -lt 0 -or ($comparison -eq 0 -and ($null -eq $remote -or -not $hasTag))) {
            throw 'Candidate must advance the advertised stable version, or retry its verified release.'
        }
    }
    # The default view is GitHub's latest release, not the newest tag by date.
    $published = @(Get-ReleaseList | Where-Object { -not $_.draft })
    if ($published.Count -gt 0) {
        $latest = (Invoke-Gh @('release', 'view', '--repo', $Repository, '--json', 'tagName') | ConvertFrom-Json).tagName
        if ($latest -cnotmatch '^v(.+)$') { throw 'GitHub latest release is not a stable version tag.' }
        if ((Compare-StableVersion $version $Matches[1]) -lt 0) { throw 'Candidate would downgrade GitHub latest.' }
    }
    # Validate every existing asset BEFORE uploading anything or changing the release.
    $expectedHashes = @{}
    foreach ($name in $names) { $expectedHashes[$name] = Get-Hash (Join-Path $originalDirectory $name) }
    if ($null -ne $archive) { $expectedHashes[$archiveName] = Get-Hash $archive }
    if (@($remoteNames | Where-Object { $_ -notin $expectedHashes.Keys }).Count -gt 0) {
        throw 'Release has unexpected assets.'
    }
    foreach ($name in $remoteNames) {
        $download = Download-Asset $name (Join-Path $workspace ('verify-' + [Guid]::NewGuid().ToString('N')))
        if ((Get-Hash $download) -ne $expectedHashes[$name]) { throw "Remote asset differs: $name" }
    }
    if ($null -ne $remote -and -not $remote.isDraft -and $remoteNames.Count -ne $expectedHashes.Count) {
        throw 'Published release is incomplete; refusing to mutate published assets.'
    }
    if (-not $hasTag) {
        Invoke-Git @('tag', $tag, $originalSource) | Out-Null
        Invoke-Git @('push', 'origin', "refs/tags/$tag") | Out-Null
    }
    if ($null -eq $remote) {
        $notes = Join-Path $workspace 'release-notes.txt'
        [System.IO.File]::WriteAllText($notes, $original.description, [System.Text.UTF8Encoding]::new($false))
        Invoke-Gh @('release', 'create', $tag, '--repo', $Repository, '--verify-tag', '--draft',
            '--title', "Load Patches $version", '--notes-file', $notes) | Out-Null
    }
    $uploadNames = $names
    if ($null -ne $archive) { $uploadNames = @($archiveName) + $names }
    foreach ($name in $uploadNames) {
        if ($name -in $remoteNames) { continue }
        $path = Join-Path $originalDirectory $name
        if ($name -eq $archiveName) { $path = $archive }
        Invoke-Gh @('release', 'upload', $tag, $path, '--repo', $Repository) | Out-Null
    }
    $complete = Get-Release
    $completeNames = @($complete.assets | ForEach-Object { $_.name })
    if ($completeNames.Count -ne $expectedHashes.Count -or
        @($completeNames | Where-Object { $_ -notin $expectedHashes.Keys }).Count -ne 0) {
        throw 'Release asset set is incomplete.'
    }
    foreach ($name in $completeNames) {
        $download = Download-Asset $name (Join-Path $workspace ('complete-' + [Guid]::NewGuid().ToString('N')))
        if ((Get-Hash $download) -ne $expectedHashes[$name]) { throw "Uploaded asset fails SHA256 verification: $name" }
    }
    if ($complete.isDraft) {
        Invoke-Gh @('release', 'edit', $tag, '--repo', $Repository, '--draft=false', '--latest') | Out-Null
    }
    $visible = Get-Release
    if ($null -eq $visible -or $visible.isDraft -or $visible.isPrerelease) { throw 'Release is not publicly stable.' }
    # A concurrent main change is rejected again; normal non-force push is the final race guard.
    Invoke-Git @('fetch', 'origin', 'main') | Out-Null
    if ((Invoke-Git @('rev-parse', 'refs/remotes/origin/main')) -ne $main) { throw 'main advanced during publication; retry.' }
    # Preserve release JSON bytes in Git too, irrespective of the Windows checkout defaults.
    Invoke-Git @('config', 'core.autocrlf', 'false') | Out-Null
    Invoke-Git @('checkout', '--detach', $main) | Out-Null
    foreach ($name in $indexes) {
        Copy-Item -LiteralPath (Join-Path $originalDirectory $name) -Destination $name
    }
    Invoke-Git @('config', 'user.name', 'github-actions[bot]') | Out-Null
    Invoke-Git @('config', 'user.email', '41898282+github-actions[bot]@users.noreply.github.com') | Out-Null
    Invoke-Git @('add', '--', 'patches-bundle.json', 'patches-list.json') | Out-Null
    $staged = @(Invoke-Git @('diff', '--cached', '--name-only'))
    if ($staged.Count -gt 0) {
        Invoke-Git @('commit', '-m', "chore: publish patch metadata for $tag") | Out-Null
        Invoke-Git @('push', 'origin', 'HEAD:main') | Out-Null
    }
} finally {
    Remove-Item -LiteralPath $workspace -Recurse -Force
}

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..\..')).Path
$helper = Join-Path $root '.github\scripts\publish.ps1'
$scratch = Join-Path $root ('build\publish-tests-' + [Guid]::NewGuid().ToString('N'))
$utf8 = [System.Text.UTF8Encoding]::new($false)
$indexNames = @('patches-bundle.json', 'patches-list.json')
$assetNames = @('patches-2.0.0.mpp', 'patches-bundle.json', 'patches-list.json', 'SHA256SUMS')

function Assert { param($Condition, [string]$Message) if (-not $Condition) { throw $Message } }
function Write-Utf8 {
    param([string]$Path, [string]$Text)
    if (-not [System.IO.Path]::IsPathRooted($Path)) { $Path = Join-Path $PWD $Path }
    [System.IO.File]::WriteAllText($Path, $Text, $utf8)
}
function Hash { param([string]$Path) (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant() }
function Write-Fixture {
    param([string]$Directory, [string]$Stamp)
    New-Item -ItemType Directory -Force -Path $Directory | Out-Null
    Write-Utf8 (Join-Path $Directory 'patches-2.0.0.mpp') "bundle-$Stamp"
    Write-Utf8 (Join-Path $Directory 'patches-bundle.json') (@{
        version = '2.0.0'; created_at = $Stamp; description = 'Test release'
        download_url = 'https://github.com/test/repo/releases/download/v2.0.0/patches-2.0.0.mpp'
    } | ConvertTo-Json)
    Write-Utf8 (Join-Path $Directory 'patches-list.json') (@{ version = '2.0.0'; patches = @($Stamp) } | ConvertTo-Json)
    $lines = @($assetNames | Where-Object { $_ -ne 'SHA256SUMS' } | ForEach-Object {
        "$(Hash (Join-Path $Directory $_))  $_"
    })
    Write-Utf8 (Join-Path $Directory 'SHA256SUMS') (($lines -join "`n") + "`n")
}
function Set-ExistingRelease {
    param([bool]$Draft, [string[]]$Assets = $assetNames)
    $script:state.Release = $true
    $script:state.Draft = $Draft
    $script:state.Tag = 'source'
    Compress-Archive -LiteralPath @($assetNames | ForEach-Object { Join-Path 'original' $_ }) -DestinationPath 'remote\publication.zip'
    $script:state.Assets['publication.zip'] = (Join-Path $PWD 'remote\publication.zip')
    foreach ($name in $Assets) {
        Copy-Item -LiteralPath (Join-Path 'original' $name) -Destination (Join-Path 'remote' $name)
        $script:state.Assets[$name] = (Join-Path $PWD "remote\$name")
    }
}
function Set-MetadataMain {
    $script:state.Main = 'metadata'
    foreach ($name in $indexNames) { $script:state.MainFiles[$name] = [System.IO.File]::ReadAllBytes((Join-Path $PWD "original\$name")) }
}
function Get-Option { param($Arguments, [string]$Name) $Arguments[[Array]::IndexOf($Arguments, $Name) + 1] }

# These shadow ONLY the native commands in the invoked helper; no network or git mutation occurs.
function git {
    $a = @($args)
    Assert ($a[0] -eq '--no-pager') 'Git pager must be disabled'
    $a = @($a | Select-Object -Skip 1)
    $global:LASTEXITCODE = 0
    $script:state.Calls.Add("git $($a -join ' ')")
    switch ($a[0]) {
        'fetch' { return }
        'ls-remote' { if ($script:state.Tag) { "$($script:state.Tag)`trefs/tags/v2.0.0" }; return }
        'rev-parse' {
            switch ($a[1]) {
                'refs/remotes/origin/main' { $script:state.Main; return }
                'FETCH_HEAD^{commit}' { $script:state.Tag; return }
                default {
                    $name = $a[1].Split(':')[1]
                    if ($script:state.MainFiles.ContainsKey($name)) {
                        $sha = [System.Security.Cryptography.SHA256]::Create()
                        try { ([BitConverter]::ToString($sha.ComputeHash($script:state.MainFiles[$name]))).Replace('-', '').ToLowerInvariant() }
                        finally { $sha.Dispose() }
                        return
                    }
                    throw "Missing mock blob: $($a[1])"
                }
            }
        }
        'show' {
            if ($a[1] -ne '-s') {
                [System.Text.Encoding]::UTF8.GetString($script:state.MainFiles['patches-bundle.json']); return
            }
            switch ($a[2]) {
                '--format=%P' { if ($a[3] -eq 'metadata') { 'source' } else { 'unrelated-parent' }; return }
                '--format=%an <%ae>' { $script:state.Author; return }
                '--format=%s' { 'chore: publish patch metadata for v2.0.0'; return }
            }
        }
        'diff-tree' { $script:state.Changed; return }
        'hash-object' { Hash $a[2]; return }
        'ls-tree' { if ($script:state.MainFiles.ContainsKey('patches-bundle.json')) { 'patches-bundle.json' }; return }
        'tag' { $script:state.LocalTag = $a[2]; return }
        'push' {
            if ($a[2] -like 'refs/tags/*') { $script:state.Tag = $script:state.LocalTag; return }
            if ($script:state.FailMainPush) { $global:LASTEXITCODE = 1; return }
            $script:state.Main = 'metadata'
            foreach ($name in $indexNames) { $script:state.MainFiles[$name] = [System.IO.File]::ReadAllBytes((Join-Path $PWD $name)) }
            return
        }
        'checkout' {
            foreach ($name in $indexNames) {
                if ($script:state.MainFiles.ContainsKey($name)) {
                    [System.IO.File]::WriteAllBytes((Join-Path $PWD $name), $script:state.MainFiles[$name])
                } elseif (Test-Path $name) { Remove-Item $name }
            }
            return
        }
        'config' { return }
        'add' { return }
        'diff' {
            foreach ($name in $indexNames) {
                if (-not $script:state.MainFiles.ContainsKey($name) -or
                    [Convert]::ToBase64String([System.IO.File]::ReadAllBytes((Join-Path $PWD $name))) -ne
                    [Convert]::ToBase64String($script:state.MainFiles[$name])) { $name }
            }
            return
        }
        'commit' {
            Assert ($script:state.Release -and -not $script:state.Draft -and $script:state.Assets.Count -eq $script:state.ExpectedAssetCount) 'Index commit preceded complete release'
            return
        }
    }
    throw "Unexpected git command: $($a -join ' ')"
}
function gh {
    $a = @($args)
    $global:LASTEXITCODE = 0
    $script:state.Calls.Add("gh $($a -join ' ')")
    if ($a[0] -eq 'api') {
        $items = @()
        if ($script:state.Release) { $items += @{ tag_name = 'v2.0.0'; draft = $script:state.Draft } }
        if ($script:state.Latest) { $items += @{ tag_name = $script:state.Latest; draft = $false } }
        # gh --paginate --slurp always wraps pages, including an empty page.
        '[' + (ConvertTo-Json -InputObject $items -Compress) + ']'
        return
    }
    Assert ($a[0] -eq 'release') 'Unexpected gh family'
    switch ($a[1]) {
        'view' {
            if ($a[2] -eq '--repo') {
                $latest = $script:state.Latest
                if (-not $latest) { $latest = 'v2.0.0' }
                @{ tagName = $latest } | ConvertTo-Json -Compress
            } else {
                @{ tagName = 'v2.0.0'; isDraft = $script:state.Draft; isPrerelease = $false
                    assets = @($script:state.Assets.Keys | ForEach-Object { @{ name = $_ } })
                } | ConvertTo-Json -Depth 5 -Compress
            }
            return
        }
        'download' {
            $name = Get-Option $a '--pattern'
            Copy-Item -LiteralPath $script:state.Assets[$name] -Destination (Join-Path (Get-Option $a '--dir') $name)
            return
        }
        'create' {
            if ($script:state.FailCreate) { $global:LASTEXITCODE = 1; return }
            Assert (-not $script:state.Release -and $script:state.Tag -eq 'source') 'Create requires immutable tag'
            Assert ('--draft' -in $a) 'Must create a draft'
            $script:state.Release = $true
            $script:state.Draft = $true
            return
        }
        'upload' {
            $name = Split-Path $a[3] -Leaf
            Assert ($script:state.Draft -and -not $script:state.Assets.ContainsKey($name)) 'Attempted asset overwrite'
            Assert ('--clobber' -notin $a) 'Must not clobber'
            if ($script:state.FailUpload -eq $name) { $global:LASTEXITCODE = 1; return }
            Copy-Item -LiteralPath $a[3] -Destination (Join-Path 'remote' $name)
            $script:state.Assets[$name] = (Join-Path $PWD "remote\$name")
            if ($script:state.CorruptUpload -eq $name) { Write-Utf8 $script:state.Assets[$name] 'corrupted upload' }
            return
        }
        'edit' {
            Assert ($script:state.Assets.Count -eq $script:state.ExpectedAssetCount) 'Published an incomplete release'
            $script:state.Draft = $false
            if ($script:state.AdvanceMainOnPublish) { $script:state.Main = 'unrelated' }
            return
        }
    }
    throw "Unexpected gh command: $($a -join ' ')"
}
function Publish { param([string]$Source = 'source') . $helper -Repository 'test/repo' -SourceCommit $Source -ArtifactDirectory 'candidate' }
function Expect-Rejection {
    param([scriptblock]$Action, [string]$Pattern)
    $errorMessage = $null
    try { & $Action } catch { $errorMessage = $_.Exception.Message }
    Assert ($null -ne $errorMessage -and $errorMessage -like "*$Pattern*") "Expected '$Pattern', got '$errorMessage'"
}
function Assert-Published {
    Assert ($script:state.Release -and -not $script:state.Draft -and $script:state.Assets.Count -eq $script:state.ExpectedAssetCount) 'Release incomplete'
    Assert ($script:state.Main -eq 'metadata') 'Index not pushed'
    foreach ($name in $assetNames) {
        Assert ((Hash $script:state.Assets[$name]) -eq (Hash (Join-Path 'original' $name))) "Original bytes not reused: $name"
    }
    foreach ($name in $indexNames) {
        Assert ((Hash $name) -eq (Hash (Join-Path 'original' $name))) "Index differs from release: $name"
    }
}
function Case {
    param([string]$Name, [scriptblock]$Action)
    $directory = Join-Path $scratch $Name
    New-Item -ItemType Directory -Force -Path $directory | Out-Null
    Push-Location $directory
    try {
        $script:state = @{
            Tag = $null; LocalTag = $null; Main = 'source'; Release = $false; Draft = $false
            Assets = @{}; MainFiles = @{}; Calls = [System.Collections.Generic.List[string]]::new()
            Latest = $null; Changed = $indexNames; FailCreate = $false; FailUpload = $null; FailMainPush = $false
            Author = 'github-actions[bot] <41898282+github-actions[bot]@users.noreply.github.com>'
            CorruptUpload = $null; AdvanceMainOnPublish = $false
            ExpectedAssetCount = 5
        }
        New-Item -ItemType Directory -Path 'remote' | Out-Null
        Write-Utf8 (Join-Path $PWD 'bundle.json') '{"version":"2.0.0","repository":"test/repo"}'
        Write-Fixture 'original' 'original'
        Write-Fixture 'candidate' 'original'
        & $Action
        Write-Output "PASS $Name"
    } finally { Pop-Location }
}
try {
    Case 'fresh' { Publish; Assert-Published }
    Case 'tag-only-retry' {
        $script:state.FailCreate = $true
        Expect-Rejection { Publish } 'gh failed'
        Assert ($script:state.Tag -eq 'source' -and $script:state.Main -eq 'source') 'Tag-only failure not preserved'
        $script:state.FailCreate = $false
        Publish; Assert-Published
    }
    Case 'empty-draft-retry' {
        $script:state.FailUpload = 'publication.zip'
        Expect-Rejection { Publish } 'gh failed'
        $script:state.FailUpload = $null
        Publish; Assert-Published
    }
    Case 'partial-draft-rebuilt-candidate' {
        $script:state.FailUpload = 'patches-list.json'
        Expect-Rejection { Publish } 'gh failed'
        Write-Fixture 'candidate' 'new-build-timestamps'
        $script:state.FailUpload = $null
        Publish; Assert-Published
    }
    Case 'published-index-push-retry' {
        $script:state.FailMainPush = $true
        Expect-Rejection { Publish } 'git failed'
        Assert (-not $script:state.Draft -and $script:state.Main -eq 'source') 'Failed index push should leave published release'
        Write-Fixture 'candidate' 'new-build-timestamps'
        $script:state.FailMainPush = $false
        Publish; Assert-Published
    }
    Case 'completed-same-version-retry' {
        Set-ExistingRelease $false
        Set-MetadataMain
        Write-Fixture 'candidate' 'new-build-timestamps'
        Publish 'metadata'; Assert-Published
        Assert (@($script:state.Calls | Where-Object { $_ -match '^git (commit|push)|^gh release (upload|edit|create)' }).Count -eq 0) 'Completed retry must not mutate release or create another commit'
    }
    Case 'original-run-after-metadata-commit' {
        Set-ExistingRelease $false; Set-MetadataMain
        Publish; Assert-Published
    }
    Case 'wrong-tag' {
        $script:state.Tag = 'different'
        Expect-Rejection { Publish } 'different source'
        Assert ($script:state.Assets.Count -eq 0) 'Wrong tag mutated release'
    }
    Case 'differing-draft-asset' {
        Set-ExistingRelease $true @('patches-bundle.json')
        Write-Utf8 $script:state.Assets['patches-bundle.json'] 'corrupt'
        Expect-Rejection { Publish } 'Remote asset differs'
        Assert ($script:state.Assets.Count -eq 2 -and $script:state.Main -eq 'source') 'Corrupt draft was resumed'
    }
    Case 'differing-published-asset' {
        Set-ExistingRelease $false
        Write-Utf8 $script:state.Assets['patches-2.0.0.mpp'] 'corrupt'
        Expect-Rejection { Publish } 'Remote asset differs'
        Assert ($script:state.Main -eq 'source') 'Corrupt release was advertised'
    }
    Case 'incomplete-published-release' {
        Set-ExistingRelease $false @('patches-bundle.json')
        Expect-Rejection { Publish } 'Published release is incomplete'
    }
    Case 'unrelated-main' {
        $script:state.Main = 'unrelated'
        Expect-Rejection { Publish } 'unrelated changes'
        Assert (-not $script:state.Tag) 'Unrelated main created a tag'
    }
    Case 'metadata-commit-with-extra-change' {
        Set-ExistingRelease $false; Set-MetadataMain
        $script:state.Changed = $indexNames + @('src/unrelated.kt')
        Expect-Rejection { Publish } 'unrelated changes'
    }
    Case 'metadata-commit-with-different-index' {
        Set-ExistingRelease $false; Set-MetadataMain
        $script:state.MainFiles['patches-list.json'] = $utf8.GetBytes('different')
        Expect-Rejection { Publish } 'unrelated changes'
    }
    Case 'lower-advertised-version' {
        $script:state.MainFiles['patches-bundle.json'] = $utf8.GetBytes('{"version":"3.0.0"}')
        Expect-Rejection { Publish } 'advance the advertised'
    }
    Case 'lower-than-github-latest' {
        $script:state.Latest = 'v3.0.0'
        Expect-Rejection { Publish } 'downgrade GitHub latest'
    }
    Case 'same-version-without-release' {
        $script:state.MainFiles['patches-bundle.json'] = $utf8.GetBytes('{"version":"2.0.0"}')
        Expect-Rejection { Publish } 'advance the advertised'
    }
    Case 'higher-than-advertised-and-latest' {
        $script:state.MainFiles['patches-bundle.json'] = $utf8.GetBytes('{"version":"1.9.0"}')
        $script:state.Latest = 'v1.9.0'
        Publish; Assert-Published
    }
    Case 'unstable-version' {
        Write-Utf8 (Join-Path $PWD 'candidate\patches-bundle.json') '{"version":"2.0.0-beta.1"}'
        Expect-Rejection { Publish } 'Not a stable semantic version'
        Assert ($script:state.Calls.Count -eq 0) 'Invalid version contacted remote'
    }
    Case 'existing-assets-without-original-archive' {
        Set-ExistingRelease $true @('patches-bundle.json')
        $script:state.Assets.Remove('publication.zip')
        Expect-Rejection { Publish } 'lacks the original publication archive'
    }
    Case 'original-manifest-corruption' {
        Set-ExistingRelease $true @()
        Remove-Item 'remote\publication.zip'
        Write-Utf8 (Join-Path $PWD 'original\patches-2.0.0.mpp') 'not the original bundle'
        Compress-Archive -LiteralPath @($assetNames | ForEach-Object { Join-Path 'original' $_ }) -DestinationPath 'remote\publication.zip'
        Expect-Rejection { Publish } 'Original artifact fails SHA256'
    }
    Case 'unexpected-original-archive-entry' {
        Set-ExistingRelease $true @()
        Remove-Item 'remote\publication.zip'
        Write-Utf8 (Join-Path $PWD 'original\unexpected.txt') 'unexpected'
        Compress-Archive -LiteralPath @(($assetNames + @('unexpected.txt')) | ForEach-Object { Join-Path 'original' $_ }) -DestinationPath 'remote\publication.zip'
        Expect-Rejection { Publish } 'unexpected entries'
    }
    Case 'corrupt-upload-before-publish' {
        $script:state.CorruptUpload = 'patches-list.json'
        Expect-Rejection { Publish } 'Uploaded asset fails SHA256'
        Assert ($script:state.Draft -and $script:state.Main -eq 'source') 'Corrupt upload was advertised'
    }
    Case 'main-advances-during-publication' {
        $script:state.AdvanceMainOnPublish = $true
        Expect-Rejection { Publish } 'main advanced during publication'
        Assert (@($script:state.Calls | Where-Object { $_ -match '^git (commit|push origin HEAD)' }).Count -eq 0) 'Late main advancement was overwritten'
    }
    Case 'matching-metadata-with-wrong-author' {
        Set-ExistingRelease $false; Set-MetadataMain
        $script:state.Author = 'someone <someone@example.invalid>'
        Expect-Rejection { Publish } 'unrelated changes'
    }
    Case 'same-version-retry-cannot-downgrade-latest' {
        Set-ExistingRelease $false; Set-MetadataMain
        $script:state.Latest = 'v3.0.0'
        Expect-Rejection { Publish 'metadata' } 'downgrade GitHub latest'
    }
    Case 'semantic-comparison-not-lexical' {
        $script:state.Latest = 'v10.0.0'
        Expect-Rejection { Publish } 'downgrade GitHub latest'
    }
    Case 'legacy-complete-published-release' {
        Set-ExistingRelease $false
        $script:state.Assets.Remove('publication.zip')
        $script:state.ExpectedAssetCount = 4
        Write-Fixture 'candidate' 'new-build-timestamps'
        Publish; Assert-Published
        Assert (@($script:state.Calls | Where-Object { $_ -match '^gh release (upload|edit|create)' }).Count -eq 0) 'Legacy published release was mutated'
    }
    Case 'legacy-complete-draft-release' {
        Set-ExistingRelease $true
        $script:state.Assets.Remove('publication.zip')
        $script:state.ExpectedAssetCount = 4
        Write-Fixture 'candidate' 'new-build-timestamps'
        Publish; Assert-Published
    }
    Write-Output 'All 29 offline publication cases passed.'
} finally {
    if (Test-Path -LiteralPath $scratch) { Remove-Item -LiteralPath $scratch -Recurse -Force }
}

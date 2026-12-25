# Disposable local clone only. No remote pushes, tags, releases or package uploads.
param([Parameter(Mandatory = $true)][string]$Version)
$ErrorActionPreference = 'Stop'
if ($Version -notmatch '^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$') { throw 'Invalid stable version.' }
$root = (Get-Location).Path
$head = (& git rev-parse --verify 'HEAD^{commit}').Trim()
if ($LASTEXITCODE -ne 0 -or $head -notmatch '^[0-9a-f]{40}$') { throw 'Cannot verify checkout commit.' }
if ($env:CI -and $env:CI_COMMIT_SHA -ne $head) { throw 'Checkout does not match CI commit.' }
$workdir = Join-Path $env:TEMP ('gin-release-clone-' + [guid]::NewGuid().ToString('N'))
try {
    # A clone, not a worktree: the proposed commit and ref never enter the runner checkout.
    & git clone --quiet --no-local --no-checkout --no-hardlinks -- $root $workdir
    if ($LASTEXITCODE -ne 0) { throw 'Could not create disposable clone.' }
    Push-Location $workdir
    try {
        & git checkout --quiet --detach $head
        if ($LASTEXITCODE -ne 0) { throw 'Could not check out baseline commit.' }
        & python -B tools/set_release_version.py --properties gradle.properties --version $Version
        if ($LASTEXITCODE -ne 0) { throw 'Failed to prepare version.' }
        & .\gradlew.bat :patches:generatePatchesList --no-daemon --max-workers=1 '-Dorg.gradle.parallel=false' '-Pkotlin.compiler.execution.strategy=in-process'
        if ($LASTEXITCODE -ne 0) { throw 'Failed to generate release patch list.' }
        $bundle = Join-Path $workdir "patches/build/libs/patches-$Version.mpp"
        & python -B tools/verify_release_inputs.py --version $Version `
            --baseline-properties (Join-Path $root 'gradle.properties') `
            --baseline-list (Join-Path $root 'patches-list.json') `
            --release-properties (Join-Path $workdir 'gradle.properties') `
            --release-list (Join-Path $workdir 'patches-list.json') --bundle $bundle
        if ($LASTEXITCODE -ne 0) { throw 'Prepared files failed initial verification.' }
        & git add -- gradle.properties patches-list.json
        if ($LASTEXITCODE -ne 0) { throw 'Could not stage prepared files.' }
        $emptyHooks = Join-Path $workdir '.git/preview-empty-hooks'
        New-Item -ItemType Directory -Path $emptyHooks -Force | Out-Null
        & git -c user.name='Gin Release Preview' -c user.email='preview@example.invalid' -c "core.hooksPath=$emptyHooks" commit --quiet -m "ci: prepare $Version preview"
        if ($LASTEXITCODE -ne 0) { throw 'Could not create disposable preview commit.' }
        $prepared = (& git rev-parse --verify 'HEAD^{commit}').Trim()
        if ($LASTEXITCODE -ne 0 -or $prepared -notmatch '^[0-9a-f]{40}$') { throw 'Could not resolve preview commit.' }
        # Drop every untracked or ignored output in this disposable clone before the final build.
        & git clean -ffdx --quiet
        if ($LASTEXITCODE -ne 0) { throw 'Could not clean disposable clone before final build.' }
        & git diff --quiet HEAD --
        if ($LASTEXITCODE -ne 0) { throw 'Disposable checkout does not match prepared commit.' }
        & .\gradlew.bat :patches:generatePatchesList --no-daemon --max-workers=1 '-Dorg.gradle.parallel=false' '-Pkotlin.compiler.execution.strategy=in-process'
        if ($LASTEXITCODE -ne 0) { throw 'Build from prepared commit failed.' }
        & git diff --exit-code HEAD --
        if ($LASTEXITCODE -ne 0) { throw 'Build changed a tracked file; refusing preview.' }
        $checkLines = & python -B tools/check_release_provenance.py --repo . --baseline $head --prepared $prepared --version $Version --bundle $bundle
        if ($LASTEXITCODE -ne 0) { throw 'Prepared commit provenance check failed.' }
        $out = Join-Path $root 'release-preview/prepared'
        New-Item -ItemType Directory -Force -Path $out | Out-Null
        $bundleCopy = Join-Path $out "patches-$Version.mpp"
        Copy-Item -LiteralPath $bundle -Destination $bundleCopy -Force
        $hash = (Get-FileHash -LiteralPath $bundleCopy -Algorithm SHA256).Hash.ToLowerInvariant()
        $report = ($checkLines -join "`n") | ConvertFrom-Json
        if ($hash -ne $report.bundle_sha256) { throw 'Copied bundle hash differs from verified bundle.' }
        Copy-Item -LiteralPath (Join-Path $workdir 'gradle.properties') -Destination $out -Force
        Copy-Item -LiteralPath (Join-Path $workdir 'patches-list.json') -Destination $out -Force
        [System.IO.File]::WriteAllText((Join-Path $out 'provenance.json'), (($checkLines -join "`n") + "`n"), [System.Text.UTF8Encoding]::new($false))
        # Preserve the commit object and its history in a portable Git bundle; this is not a tag.
        & git update-ref refs/heads/prepared-preview $prepared
        if ($LASTEXITCODE -ne 0) { throw 'Could not pin disposable preview commit.' }
        $sourceBundle = Join-Path $out 'prepared-source.bundle'
        if (Test-Path -LiteralPath $sourceBundle) { Remove-Item -LiteralPath $sourceBundle -Force }
        & git bundle create $sourceBundle refs/heads/prepared-preview
        if ($LASTEXITCODE -ne 0) { throw 'Could not preserve prepared source.' }
        & git bundle verify $sourceBundle
        if ($LASTEXITCODE -ne 0) { throw 'Prepared source bundle verification failed.' }
        $sourceHash = (Get-FileHash -LiteralPath $sourceBundle -Algorithm SHA256).Hash.ToLowerInvariant()
        $manifest = [ordered]@{ mode = 'preview only'; baseline_commit = $head; prepared_commit = $prepared; version = $Version; bundle_file = "patches-$Version.mpp"; bundle_sha256 = $hash; source_file = 'prepared-source.bundle'; source_sha256 = $sourceHash; notice = 'Temporary CI artifacts only. No publication or authorization.' }
        [System.IO.File]::WriteAllText((Join-Path $out 'artifact-manifest.json'), (($manifest | ConvertTo-Json) + "`n"), [System.Text.UTF8Encoding]::new($false))
        Write-Host "Preserved source bundle SHA-256: $sourceHash"
        Write-Host ($checkLines -join "`n")
        Write-Host 'Built from the disposable prepared commit; copied bundle hash verified.'
        Write-Host 'The local clone is discarded; prepared source and bundle are retained only as temporary CI artifacts. No tag, package upload, release or push occurred.'
    }
    finally { Pop-Location }
}
finally {
    if (Test-Path -LiteralPath $workdir) {
        Remove-Item -LiteralPath $workdir -Recurse -Force -ErrorAction Continue
        if (Test-Path -LiteralPath $workdir) { Write-Warning "Could not remove temporary clone: $workdir" }
    }
}

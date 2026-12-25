# Build a preview bundle only. This script does not create a tag, upload, or release.
$ErrorActionPreference = 'Stop'

# Version planning needs the complete commit graph and all stable tags.
& git fetch --tags origin
if ($LASTEXITCODE -ne 0) { throw 'Could not fetch tags.' }

$planLines = & python -B tools/plan_release.py
if ($LASTEXITCODE -ne 0) { throw 'Release planning failed. No preview was built.' }
$planJson = $planLines -join "`n"
$plan = $planJson | ConvertFrom-Json
if (-not $plan.next_version) {
    Write-Host 'No commits after the release tag; nothing to preview.'
    exit 0
}
$version = [string]$plan.next_version
if ($version -notmatch '^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$') {
    throw 'Planner returned an invalid stable version.'
}
Write-Host "Previewing version $version (no release will be published)."
Write-Host $planJson

& .\gradlew.bat :patches:buildAndroid --no-daemon --max-workers=1 '-Dorg.gradle.parallel=false' '-Pkotlin.compiler.execution.strategy=in-process' "-Pversion=$version"
if ($LASTEXITCODE -ne 0) { throw 'Preview bundle build failed.' }

$bundle = "patches/build/libs/patches-$version.mpp"
if (-not (Test-Path -LiteralPath $bundle -PathType Leaf)) { throw 'Expected preview bundle not found.' }
& python -B -c "import sys; from pathlib import Path; sys.path.insert(0, 'tools'); from prepare_release_metadata import bundle_version; v=bundle_version(Path(sys.argv[1])); print('Bundle manifest version:', v); sys.exit(0 if v == sys.argv[2] else 1)" $bundle $version
if ($LASTEXITCODE -ne 0) { throw 'Preview bundle manifest does not match the planned version.' }

New-Item -ItemType Directory -Path release-preview -Force | Out-Null
[System.IO.File]::WriteAllText((Join-Path (Get-Location).Path 'release-preview/plan.json'), ($planJson + "`n"), [System.Text.UTF8Encoding]::new($false))
Copy-Item -LiteralPath $bundle -Destination (Join-Path 'release-preview' "patches-$version.mpp")
$rehearsalLines = & python -B tools/rehearse_release.py --bundle $bundle
if ($LASTEXITCODE -ne 0) { throw 'Release rehearsal failed. Nothing was published.' }
$rehearsalJson = $rehearsalLines -join "`n"
[System.IO.File]::WriteAllText((Join-Path (Get-Location).Path 'release-preview/rehearsal.json'), ($rehearsalJson + "`n"), [System.Text.UTF8Encoding]::new($false))
Write-Host $rehearsalJson
# Read-only live MR identity inspection of this dev candidate; never authorizes publication.
$mrLines = & python -B tools/inspect_merge_requests.py --candidate $env:CI_COMMIT_SHA
if ($LASTEXITCODE -ne 0) { throw 'Live merge-request inspection failed. Nothing was published.' }
$mrJson = $mrLines -join "`n"
[System.IO.File]::WriteAllText((Join-Path (Get-Location).Path 'release-preview/merge-eligibility.json'), ($mrJson + "`n"), [System.Text.UTF8Encoding]::new($false))
Write-Host $mrJson
# Inspect actual main history. The base tag is a preview baseline, not a durable cursor.
& git fetch --quiet origin '+refs/heads/main:refs/remotes/origin/main'
if ($LASTEXITCODE -ne 0) { throw 'Could not fetch main for merge-order preview.' }
$mainHead = (& git rev-parse --verify 'refs/remotes/origin/main^{commit}').Trim()
if ($LASTEXITCODE -ne 0) { throw 'Could not resolve main.' }
$baseCommit = (& git rev-parse --verify ("$($plan.base_tag)^{commit}")).Trim()
if ($LASTEXITCODE -ne 0) { throw 'Could not resolve preview baseline.' }
$orderLines = & python -B tools/inspect_merge_order.py --baseline $baseCommit --head $mainHead
if ($LASTEXITCODE -ne 0) { throw 'Could not inspect first-parent merge order.' }
$orderFile = Join-Path (Get-Location).Path 'release-preview/merge-order.json'
[System.IO.File]::WriteAllText($orderFile, (($orderLines -join "`n") + "`n"), [System.Text.UTF8Encoding]::new($false))
Write-Host ($orderLines -join "`n")
$queueLines = & python -B tools/preview_merge_queue.py $orderFile
if ($LASTEXITCODE -ne 0) { throw 'Hypothetical queue preview failed.' }
[System.IO.File]::WriteAllText((Join-Path (Get-Location).Path 'release-preview/queue-preview.json'), (($queueLines -join "`n") + "`n"), [System.Text.UTF8Encoding]::new($false))
Write-Host ($queueLines -join "`n")
& .\tools\prepare_release_preview.ps1 -Version $version
if ($LASTEXITCODE -ne 0) { throw 'Isolated release preparation failed. Nothing was published.' }
Write-Host 'Preview, rehearsal and prepared inputs saved as temporary CI artifacts. Nothing was published.'

<#
.SYNOPSIS
    Runs a HushThreads release one stage at a time: prepare, preflight, build, publish, index.

.DESCRIPTION
    One command per stage, in this order. Each stage checks that the one before it finished and
    refuses to run otherwise. A stage that stopped part way can be run again after the fix: what it
    already did is checked rather than done twice.

    prepare    The release-prep edits on main, from a clean tree: the CHANGELOG's Unreleased section
               dated as the release, the version in gradle.properties, the README badge and the
               release check test's User-Agent, the patch list, then the README's latest-release
               line with the patch count. Then the release facts with the index still on the
               previous release. Review the diff, README prose that still names the previous
               release included, and commit it as "chore(release): prepare vX.Y.Z". The bug report
               form names the published version, so it moves in the index stage.
    preflight  The release facts with the index still on the previous release, then the prep commit
               pushed to main. The tests run once, in build.
    build      From the pushed, clean prep commit (a tree with changes stamps the bundle 0): the
               runtime and patch tests with --rerun and both lints, the patch list, which
               has to come out unchanged, then the bundle. Each declared Threads build in
               HUSHTHREADS_FIXTURE_DIR is patched once with verify-all-patches.ps1 -KeepIn, and the
               receipt reads those kept runs. The bundle, its SBOM, the receipt and SHA256SUMS.txt
               go to build/release-assets/<version>. Last, the commit is tagged vX.Y.Z and the tag
               pushed.
    publish    First -Walk, the walk-receipt.json of a whole-app walk of the built bundle on a
               release phone or an emulator (walk-receipt.ps1): nothing goes out without one.
               Then the GitHub release, its notes carrying the CHANGELOG section's Threads bullets
               with -Intro above them and -Update after, and the four assets, each downloaded back
               and compared. Then a repository description that names a release, a patch count or
               a Threads build is moved to this release's. One that names none of them stays as
               written.
    index      patches-bundle.json, the bug report form's version placeholder and the README's download
               hash from the receipt, the release facts against the published assets, then the commit
               "chore(release): point the index at vX.Y.Z", pushed.

    Gradle goes through HUSHTHREADS_BUILD_WRAPPER, or through the
    machine's build queue (BUILD_QUEUE_SCRIPT) when no wrapper is set, and each fixture run and the
    receipt wait for a slot of that queue too. Every heavy step runs at release priority, and the
    variables this sets are put back when it ends. The text work is scripts/release/release_text.py,
    run with the Python HUSHTHREADS_PYTHON names, else the py launcher's Python 3, else python.

.EXAMPLE
    scripts/release/release.ps1 -Stage prepare -Version 0.0.13
    scripts/release/release.ps1 -Stage preflight -Version 0.0.13
    scripts/release/release.ps1 -Stage build -Version 0.0.13
    scripts/release/release.ps1 -Stage publish -Version 0.0.13 -Intro intro.md -Update update.md -Walk <walk folder>/walk-receipt.json
    scripts/release/release.ps1 -Stage index -Version 0.0.13 -Summary summary.txt
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][ValidateSet('prepare', 'preflight', 'build', 'publish', 'index')][string]$Stage,
    [Parameter(Mandatory = $true)][ValidatePattern('^\d+\.\d+\.\d+$')][string]$Version,
    # prepare: the CHANGELOG heading's date, today when left out.
    [string]$Date,
    # build: the fixture of each declared build, when the fixture folder holds more than one.
    [string[]]$Fixture,
    # publish: files holding the notes' opening paragraphs and their Update steps.
    [string]$Intro,
    [string]$Update,
    # publish: the walk-receipt.json a whole-app walk of this exact bundle left.
    [string]$Walk,
    # index: a file holding what's new, for the description Morphe Manager shows.
    [string]$Summary,
    # publish: tools used to recheck the walked APK's manifest and embedded identity.
    [string]$Java,
    [string]$DesktopJar,
    [string]$Aapt2
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
. (Join-Path $root 'scripts/common.ps1')
. (Join-Path $root 'scripts/patch-target.ps1')
. (Join-Path $root 'scripts/walk-receipt.ps1')

$tag = "v$Version"
$assets = Join-Path $root "build/release-assets/$Version"
$bundleName = "patches-$Version.mpp"
$sbomName = "patches-$Version.cdx.json"
$receiptName = "release-receipt-$Version.json"
$assetNames = @($bundleName, $sbomName, $receiptName, 'SHA256SUMS.txt')
$indexFiles = @('patches-bundle.json', '.github/ISSUE_TEMPLATE/bug_report.yml', 'README.md')
$indexSubject = "chore(release): point the index at $tag"

. (Join-Path $PSScriptRoot 'release-helpers.ps1')

# The hook imports these from the user's registry the same way: a shell opened before they were
# set doesn't have them. What this run sets or imports is put back at the end, so the shell isn't
# left at release priority or holding a token it didn't have.
$touched = @('HUSHTHREADS_FIXTURE_DIR', 'HUSHTHREADS_BUILD_WRAPPER', 'HUSHTHREADS_DESKTOP_JAR', 'HUSHTHREADS_WORKDIR', 'HUSHTHREADS_PYTHON', 'HUSHTHREADS_BUNDLE_SIGNING_KEY', 'BUILD_QUEUE_SCRIPT', 'BUILD_QUEUE_PRIORITY')
$before = @{}
foreach ($name in $touched) { $before[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }
try {
    foreach ($name in $touched | Where-Object { $_ -like 'HUSHTHREADS_*' -or $_ -eq 'BUILD_QUEUE_SCRIPT' }) {
        if (-not $before[$name]) {
            $value = [Environment]::GetEnvironmentVariable($name, 'User')
            if ($value) { [Environment]::SetEnvironmentVariable($name, $value, 'Process') }
        }
    }
    $env:BUILD_QUEUE_PRIORITY = 'release'

    switch ($Stage) {
        'prepare' {
            Assert-Clean
            Assert-OnMain
            if ((Get-LocalTag) -or (Get-RemoteRef "refs/tags/$tag")) { throw "$tag already exists, so $Version is past prepare." }
            $source = Get-BundleVersion -Root $root
            $prepared = $source -eq $Version -and (Test-Prepared)
            if ($prepared) {
                Step "$Version is prepared at HEAD already, so its edits are checked rather than made again"
            } elseif ($source -eq $Version) {
                throw "gradle.properties says $Version already, but CHANGELOG.md has no dated $Version heading. Put the version back and run -Stage prepare again."
            } else {
                Step "CHANGELOG cut and version strings, $source to $Version"
                $cut = @('cut', '--version', $Version)
                if ($Date) { $cut += @('--date', $Date) }
                Invoke-ReleaseText $cut
            }

            Step 'patch list'
            Invoke-Gradle @(':patches:generatePatchesList')
            if ($prepared) {
                $moved = @(Get-TreeChanges)
                if ($moved.Count -gt 0) {
                    throw (":patches:generatePatchesList changed the prepared tree ($($moved[0].Trim())), so the prep commit's " +
                        'patch list is stale. Fold the change into the prep commit and run -Stage prepare again.')
                }
            } else {
                Step 'README latest-release line'
                Invoke-ReleaseText @('readme', '--version', $Version)
            }

            Invoke-FactsPrecheck
            if ($prepared) {
                Step "$Version is prepared. Run -Stage preflight."
            } else {
                Step ("Review the diff, README prose that names the previous release included, commit it as " +
                    "'chore(release): prepare $tag', then run -Stage preflight")
            }
        }
        'preflight' {
            Assert-Clean
            Assert-Prepared
            Invoke-FactsPrecheck

            $head = Get-GitLine @('rev-parse', 'HEAD') 'HEAD'
            if ((Get-RemoteRef 'refs/heads/main') -eq $head) {
                Step "origin's main is $head already, so there's nothing to push. Run -Stage build"
            } else {
                Step "pushing $head to main"
                Push-Main -What "the prep commit $head"
                Step 'pushed. Run -Stage build'
            }
        }
        'build' {
            Assert-Prepared
            $head = Assert-PushedHead
            $remoteTag = Get-RemoteRef "refs/tags/$tag"
            if ($remoteTag -and $remoteTag -ne $head) { throw "origin's $tag names $remoteTag, not $head." }
            $localTag = Get-LocalTag
            if ($localTag -and $localTag -ne $head) { throw "$tag names $localTag here, not $head." }
            if (-not $env:HUSHTHREADS_FIXTURE_DIR -or -not (Test-Path -LiteralPath $env:HUSHTHREADS_FIXTURE_DIR -PathType Container)) { throw 'HUSHTHREADS_FIXTURE_DIR has to name the folder that holds the declared Threads builds.' }
            $desktopJar = Resolve-DesktopCli -Root $root -Required
            $catalog = Get-Content -LiteralPath (Join-Path $root 'patches-list.json') -Raw | ConvertFrom-Json
            $fixtures = @(Get-ReleaseFixtures -Target (Get-PatchTarget -PatchList $catalog))
            Step 'clearing patches/build/release'
            $releaseFolder = Join-Path $root 'patches/build/release'
            if (Test-Path -LiteralPath $releaseFolder) { Remove-Item -LiteralPath $releaseFolder -Recurse -Force }
            # --rerun, as Gradle calls the same inputs up to date. A fix reruns them only if it reaches what they read (not scripts/, docs or the CHANGELOG).
            $stamp = Join-Path $root "build/release-tested-$Version.txt"
            $tested = if (Test-Path -LiteralPath $stamp) { (Get-Content -LiteralPath $stamp -Raw).Trim() } else { '' }
            $read = @(@(if ($tested) { Invoke-Git @('diff', '--name-only', $tested, $head); if ($LASTEXITCODE) { 'all' } } else { 'all' }) |
                Where-Object { $_ -notmatch '^(scripts/|docs/|\.github/|CHANGELOG\.md$)' -or $_ -eq 'scripts/injected-mutation-contracts.txt' })
            if ($read.Count -eq 0) { Step "tests passed on $tested, and nothing they read has changed since" } else {
                Step "runtime and patch tests from $head, both lints"
                Invoke-Gradle @(':extensions:threads:testDebugUnitTest', '--rerun', ':patches:test', '--rerun',
                    ':extensions:shared:library:lint', ':extensions:threads:lint')
                New-Item -ItemType File -Force -Path $stamp -Value $head | Out-Null
            }

            Step 'patch list'
            Invoke-Gradle @(':patches:generatePatchesList')
            $moved = @(Get-TreeChanges)
            if ($moved.Count -gt 0) {
                throw (":patches:generatePatchesList changed the pushed tree ($($moved[0].Trim())), so the prep commit's " +
                    'patch list is stale. Nothing was built or tagged.')
            }

            Step "bundle, copied to $assets as it's checked, so a later build in the checkout can't swap it"
            Invoke-Gradle @(':patches:buildAndroid')
            if (Test-Path -LiteralPath $assets) { Remove-Item -LiteralPath $assets -Recurse -Force }
            New-Item -ItemType Directory -Force -Path $assets | Out-Null
            Copy-Item -LiteralPath (Join-Path $releaseFolder $bundleName), (Join-Path $releaseFolder $sbomName) -Destination $assets
            Assert-BuiltBundle -Bundle (Join-Path $assets $bundleName) -Commit $head
            # The fixture runs and the receipt read that copy too, so the receipt describes the bundle that's tagged.
            $applied = Join-Path $root 'patches/build/fixture-apply'
            $work = (New-Item -ItemType Directory -Force -Path (Join-Path ([IO.Path]::GetTempPath()) ("hushthreads-release-$Version-" + [guid]::NewGuid().ToString('N')))).FullName
            try {
                foreach ($fixturePath in $fixtures) {
                    $fixtureName = Split-Path -Leaf $fixturePath
                    Step "patching $fixtureName once, kept for the receipt"
                    Invoke-HeavyJob -Label "release verify $fixtureName" -ScriptBlock {
                        & (Join-Path $root 'scripts/verify-all-patches.ps1') -Apk $fixturePath -Bundle (Join-Path $assets $bundleName) `
                            -DesktopJar $desktopJar -WorkDir (Join-Path $work 'verify') -KeepIn (Join-Path $applied $fixtureName)
                    }
                    if ($LASTEXITCODE -ne 0) { throw "verify-all-patches.ps1 did not pass on $fixtureName (exit $LASTEXITCODE)." }
                }
                Step 'release receipt, read from the kept runs'
                Invoke-HeavyJob -Label 'release receipt' -ScriptBlock {
                    & (Join-Path $root 'scripts/build-release-receipt.ps1') -Fixture $fixtures -Bundle (Join-Path $assets $bundleName) `
                        -WorkDir (Join-Path $work 'receipt') -AppliedDir $applied -DesktopJar $desktopJar
                }
                if ($LASTEXITCODE -ne 0) { throw "build-release-receipt.ps1 did not pass (exit $LASTEXITCODE)." }
            } finally {
                Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
            }
            $receiptPath = Join-Path $root $receiptName
            if (-not (Test-Path -LiteralPath $receiptPath -PathType Leaf)) { throw "build-release-receipt.ps1 wrote no $receiptName." }
            $receiptCommit = [string](Get-Content -LiteralPath $receiptPath -Raw | ConvertFrom-Json).release.commit
            if ($receiptCommit -ne $head) { throw "$receiptName names $receiptCommit, not $head." }

            Copy-Item -LiteralPath $receiptPath -Destination $assets
            $sums = foreach ($name in $bundleName, $sbomName, $receiptName) { '{0}  {1}' -f (Get-Sha256 (Join-Path $assets $name)), $name }
            [IO.File]::WriteAllText((Join-Path $assets 'SHA256SUMS.txt'), (($sums -join "`n") + "`n"), (New-Object Text.UTF8Encoding($false)))
            $sums | ForEach-Object { Step $_ }

            # Tagged last, so a stage that stops above leaves no tag on a commit that may need to change.
            # The tag stays local until publish has accepted the walk: a walk that finds a problem
            # then moves a local tag, never one already on GitHub.
            if (-not $localTag) {
                Invoke-Git @('tag', $tag, $head) | Out-Host
                if ($LASTEXITCODE -ne 0) { throw "git could not tag $head as $tag." }
            }
            Step "$tag is $head here, pushed by publish once the walk backs it. Walk the bundle in $assets, write the notes' opening paragraphs and Update steps, then run -Stage publish"
        }
        'publish' {
            Assert-Prepared
            $head = Assert-PushedHead
            $remoteTag = Get-RemoteRef "refs/tags/$tag"; if ((Get-LocalTag) -ne $head -or ($remoteTag -and $remoteTag -ne $head)) { throw "$tag doesn't name $head here, or origin's names another commit. Run -Stage build first, which tags it last." }
            foreach ($name in $assetNames) {
                if (-not (Test-Path -LiteralPath (Join-Path $assets $name) -PathType Leaf)) { throw "No $name in $assets. Run -Stage build first." }
            }
            Assert-AssetSums
            $receiptCommit = [string](Get-Content -LiteralPath (Join-Path $assets $receiptName) -Raw | ConvertFrom-Json).release.commit
            if ($receiptCommit -ne $head) { throw "The receipt in $assets names $receiptCommit, not $head. Run -Stage build again." }
            # Nothing goes public until the whole app has been walked with this exact bundle.
            if (-not $Walk) { throw '-Walk names the walk-receipt.json a whole-app walk of this bundle left on a release phone or an emulator.' }
            $walked = Test-WalkReceipt -Path $Walk -BundlePath (Join-Path $assets $bundleName) -Java $Java -DesktopJar $DesktopJar -Aapt2 $Aapt2 -SourceRoot $root
            if (-not $walked.Valid) {
                throw ("The whole-app walk doesn't back $bundleName, so nothing was published: $($walked.Reason). " +
                    'Patch an APK from this bundle, walk the whole app on a release phone or an emulator, and pass its walk-receipt.json as -Walk.')
            }
            Step "walked on $($walked.Receipt.device): $($walked.Receipt.screens) screens, no crash"
            $repository = Get-RepositorySlug

            $existing = Invoke-Gh -What 'gh release view' -Arguments @('release', 'view', $tag, '-R', $repository, '--json', 'tagName', '--jq', '.tagName') -Probe
            if ([string]($existing | Select-Object -First 1) -eq $tag) {
                Step "$tag is on $repository already, so its assets are checked again"
            } else {
                if (-not $Intro -or -not $Update) { throw '-Intro and -Update name the files that hold the notes'' opening paragraphs and Update steps.' }
                $notes = Join-Path $assets 'notes.md'
                Invoke-ReleaseText @('notes', '--version', $Version, '--intro', (Resolve-Path -LiteralPath $Intro).Path,
                    '--update', (Resolve-Path -LiteralPath $Update).Path, '--out', $notes)
                Step "publishing $tag on $repository"
                Invoke-Gh -What 'gh release create' -Arguments (@('release', 'create', $tag, '-R', $repository, '--target', $head,
                        '--title', $tag, '--notes-file', $notes) + @($bundleName, $sbomName, $receiptName, 'SHA256SUMS.txt' |
                            ForEach-Object { Join-Path $assets $_ })) | Out-Host
            }

            $check = Join-Path ([IO.Path]::GetTempPath()) ("hushthreads-published-$Version-" + [guid]::NewGuid().ToString('N'))
            try {
                Invoke-Gh -What 'gh release download' -Arguments @('release', 'download', $tag, '-R', $repository, '-D', $check) | Out-Host
                $hosted = @(Get-ChildItem -LiteralPath $check -File -ErrorAction SilentlyContinue | ForEach-Object Name | Sort-Object)
                $wanted = @($assetNames | Sort-Object)
                if (($hosted -join '|') -ne ($wanted -join '|')) { throw "$tag carries $($hosted -join ', '), not $($wanted -join ', ')." }
                foreach ($name in $assetNames) {
                    if ((Get-Sha256 (Join-Path $check $name)) -ne (Get-Sha256 (Join-Path $assets $name))) {
                        throw "The hosted $name differs from the one in $assets."
                    }
                    Step "$name matches the hosted copy"
                }
            } finally {
                Remove-Item -LiteralPath $check -Recurse -Force -ErrorAction SilentlyContinue
            }

            # Last, so a release that failed above leaves the description on the one that's out.
            $current = Join-Path $assets 'description-current.txt'
            $next = Join-Path $assets 'description.txt'
            $said = @(Invoke-Gh -What 'gh repo view' -Arguments @('repo', 'view', $repository, '--json', 'description', '--jq', '.description'))
            [IO.File]::WriteAllText($current, (($said -join "`n").Trim() + "`n"), (New-Object Text.UTF8Encoding($false)))
            Invoke-ReleaseText @('description', '--version', $Version, '--current', $current, '--out', $next)
            $wantedDescription = [IO.File]::ReadAllText($next, [Text.Encoding]::UTF8).Trim()
            if ($wantedDescription -ne ($said -join "`n").Trim()) {
                Invoke-Gh -What 'gh repo edit' -Arguments @('repo', 'edit', $repository, '--description', $wantedDescription) | Out-Host
            }
            Step "published. Write the summary Morphe Manager shows, then run -Stage index"
        }
        'index' {
            Assert-Prepared
            $others = @(Get-TreeChanges | Where-Object { $indexFiles -notcontains "$_".Substring(3).Trim('"') })
            if ($others.Count -gt 0) { throw "The working tree has changes beyond the index's own files: $($others[0])" }
            $repository = Get-RepositorySlug
            # Interpolated, not cast: [string] of an empty pipeline is $null, which has no Trim().
            $published = "$(Invoke-Gh -What 'gh release view' -Arguments @('release', 'view', $tag, '-R', $repository,
                    '--json', 'publishedAt', '--jq', '.publishedAt') -Probe | Select-Object -First 1)"
            if (-not $published.Trim()) { throw "$tag isn't published on $repository. Run -Stage publish first." }
            $tagCommit = Get-RemoteRef "refs/tags/$tag"
            $head = Get-GitLine @('rev-parse', 'HEAD') 'HEAD'
            $originMain = Get-RemoteRef 'refs/heads/main'

            # The index push is checked against the bundle -Stage build tagged (its copy in $assets, never
            # patches/build/release, which a later build can replace), its receipt and the test results.
            $bundle = Join-Path $assets $bundleName
            $receiptPath = Join-Path $root $receiptName
            foreach ($path in $bundle, $receiptPath) {
                if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
                    throw "No $(Split-Path -Leaf $path) in this checkout. Run every stage in the checkout -Stage build ran in."
                }
            }
            if ([string](Get-Content -LiteralPath $receiptPath -Raw | ConvertFrom-Json).release.commit -ne $tagCommit) {
                throw "$receiptName isn't the receipt of $tag ($tagCommit)."
            }

            $committed = @(Invoke-Git @('show', 'HEAD:patches-bundle.json'))
            if ($LASTEXITCODE -ne 0) { throw 'git could not read patches-bundle.json at HEAD.' }
            $indexedAtHead = [string](($committed -join "`n") | ConvertFrom-Json).version -eq $Version
            if ($indexedAtHead -and $head -eq $originMain) {
                Step "origin's main points the index at $tag already"
                break
            }
            if ($indexedAtHead) {
                $subject = Get-GitLine @('log', '-1', '--format=%s', 'HEAD') 'the HEAD commit'
                $parent = Get-GitLine @('rev-parse', 'HEAD^') "HEAD's parent"
                if ($subject -ne $indexSubject -or $parent -ne $originMain) {
                    throw "HEAD $head points the index at $tag but isn't the index commit on origin's main ($originMain)."
                }
                Assert-Clean
                Step 'the index commit is made, so it is checked and pushed again'
            } else {
                if ($head -ne $originMain) { throw "HEAD $head isn't origin's main ($originMain). The index commit goes on top of it." }
                Invoke-Git @('merge-base', '--is-ancestor', $tagCommit, $head) | Out-Null
                if ($LASTEXITCODE -ne 0) { throw "$tag ($tagCommit) isn't part of HEAD $head." }
                Assert-OnMain
                if (-not $Summary) { throw '-Summary names the file that holds what''s new, for the description Morphe Manager shows.' }
                if (@(Get-TreeChanges).Count -gt 0) {
                    Step 'putting back the index files an earlier run wrote, to write them again'
                    Invoke-Git (@('checkout', '--') + $indexFiles) | Out-Host
                    if ($LASTEXITCODE -ne 0) { throw 'git could not put the index files back.' }
                }
                $created = [DateTimeOffset]::Parse($published.Trim(), [Globalization.CultureInfo]::InvariantCulture).UtcDateTime.ToString(
                    "yyyy-MM-dd'T'HH:mm:ss", [Globalization.CultureInfo]::InvariantCulture)
                Step "index for $tag, published $created UTC"
                Invoke-ReleaseText @('index', '--version', $Version, '--created', $created, '--summary', (Resolve-Path -LiteralPath $Summary).Path)
            }

            Step 'release facts against the published assets'
            Invoke-FactsCheck -Arguments @{ VerifyPublishedAsset = $true; ArtifactPath = $bundle; Receipt = $receiptPath } `
                -What 'The published release facts check'

            if (-not $indexedAtHead) {
                $catalog = Get-Content -LiteralPath (Join-Path $root 'patches-list.json') -Raw | ConvertFrom-Json
                $target = Get-PatchTarget -PatchList $catalog
                $body = ("Morphe Manager now offers the $tag bundle with $(@($catalog.patches).Count) patches for Threads " +
                    "$($target.PackageVersion). The bug report form names $Version.")
                Invoke-Git (@('add', '--') + $indexFiles) | Out-Host
                if ($LASTEXITCODE -ne 0) { throw 'git could not stage the index files.' }
                Invoke-Git @('commit', '--quiet', '-m', $indexSubject, '-m', $body) | Out-Host
                if ($LASTEXITCODE -ne 0) { throw 'git could not commit the index.' }
            }
            Step 'pushing the index commit'
            Push-Main -What 'the index commit'
            Step "the index points at $tag"
        }
    }
} finally {
    foreach ($name in $touched) { [Environment]::SetEnvironmentVariable($name, $(if ($null -eq $before[$name]) { [NullString]::Value } else { $before[$name] }), 'Process') }
}

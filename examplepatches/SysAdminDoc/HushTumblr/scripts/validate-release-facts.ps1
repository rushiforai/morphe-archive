<#
.SYNOPSIS
    Check public release facts against the generated patch list.

.DESCRIPTION
    The generated patches-list.json is the local source for the release version, target
    package, target version and patch count. This check makes README.md, patches-bundle.json
    and the recorded runtime and patch test counts agree before a release is published. It also checks
    the canonical Morphe add-source link in the README and verifies that its landing page is live. A guarded
    preparation mode lets the source commit reach GitHub while the public index still points
    at the previous working bundle. Published-asset verification remains strict, and it also
    fetches the release SBOM the receipt names, holds it to the bundle and puts the libraries it
    lists to OSV (release-advisories.ps1), and fetches the published receipt, which SHA256SUMS.txt
    has to list and which has to be the receipt checked here. It also refuses a release whose Tumblr source
    census (sources/tumblr-sources.json, refreshed by audit-tumblr-sources.ps1) breaks the
    ledger's rules. A census more than 14 days old, or an index with no listing or dated
    submission, is named in the summary.
#>
[CmdletBinding()]
param(
    [string]$Root,
    [switch]$VerifyPublishedAsset,
    # Pin these independently of the release download. Companion keys are never fetched.
    [string]$TrustedPublicKeyPath = $env:HUSHTUMBLR_RELEASE_PUBLIC_KEY,
    [string]$TrustedFingerprint = $env:HUSHTUMBLR_RELEASE_FINGERPRINT,
    [string]$ArtifactPath,
    # The published asset checked on its own, for an index push from a checkout with no bundle
    # built for the version the index publishes. The indexed asset is downloaded and read wherever
    # a local build would be (the tag pin, the Patcher-Version stamp and the receipt), and only the
    # byte-for-byte comparison is left out, with a line saying so. Only with -VerifyPublishedAsset.
    [switch]$ArtifactIsHosted,
    # The Morphe desktop CLI, the only thing that can read a patch list back out of a bundle
    # this checkout did not build. Falls back to HUSHTUMBLR_DESKTOP_JAR.
    [string]$DesktopJar,
    # The JDK that runs it. Falls back to HUSHTUMBLR_JAVA, then JAVA_HOME.
    [string]$Java,
    # Only for running the rest of the checks with no network. Nothing in the repo
    # passes it; the pre-push escape hatch is HUSHTUMBLR_SKIP_PRE_PUSH=1.
    [switch]$SkipUrlCheck,
    # The published bundle description quotes a test count, which is a fact about the release it
    # describes rather than about the working tree. The two agree at the moment the description
    # is written and drift apart with the next test anyone adds, so a push that only touches
    # README would fail on it for the rest of the release cycle. scripts/pre-push.ps1 passes this
    # when patches-bundle.json is not among the changed files; a release, which rewrites that
    # file, does not. With it, a checkout that has no test results at all (a fresh clone pushing
    # a README edit, which runs no tests) is not held to a run it had no reason to make; any
    # runtime results that are there are still checked for age, completeness, failures and skips.
    # The patch test results are read only without it: their fixture tests skip on any machine
    # with no HUSHTUMBLR_FIXTURE_DIR, and a skip matters only to a count a description quotes. A
    # release and a run by hand check everything.
    [switch]$SkipDescriptionTestCount,
    # Leaves the test results unread. The pre-push hook passes it when it checks a pushed commit in
    # its gate worktree, whose build folders can hold another commit's results. Only with
    # -SkipDescriptionTestCount, since a description's counts are read off those results.
    [switch]$SkipTestResults,
    # Release source changes have to reach GitHub before their tag and bundle can be published.
    # During that preparation, patches-bundle.json still describes the working release. This
    # includes a newer source version and an unreleased catalog change held at the current version.
    # The pre-push gate uses this only when the index itself did not change. Asset verification is
    # refused until the index catches up.
    [switch]$AllowPublishedIndexLag,
    # The release provenance receipt. Defaults to release-receipt-<version>.json in the repo
    # root; checked when it is there, and required for a release.
    [string]$Receipt,
    # Only for running a published asset check with no way to reach OSV: the release SBOM is still
    # held to the receipt and the bundle, but its libraries aren't put to OSV, and the run says so.
    # Nothing in the repo passes it, the pre-push hook included.
    [switch]$SkipAdvisoryCheck
)

$ErrorActionPreference = 'Stop'

# Not a parameter default. Windows PowerShell leaves $PSScriptRoot empty while it evaluates the
# defaults of an advanced script started with -File, and any [CmdletBinding()] or
# [Parameter(...)] attribute makes a script advanced. PowerShell 7 does not do this, and
# the body reads $PSScriptRoot correctly in both.
if (-not $Root) { $Root = Split-Path -Parent $PSScriptRoot }

. (Join-Path $PSScriptRoot 'Resolve-Java.ps1')
. (Join-Path $PSScriptRoot 'patch-target.ps1')
. (Join-Path $PSScriptRoot 'release-receipt.ps1')
. (Join-Path $PSScriptRoot 'release-advisories.ps1')
. (Join-Path $PSScriptRoot 'common.ps1')
. (Join-Path $PSScriptRoot 'tumblr-sources.ps1')
. (Join-Path $PSScriptRoot 'release-checksums.ps1')

function Read-JsonFile {
    param([string]$Path)
    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "Required file is missing: $Path"
    }
    try {
        return Get-Content -LiteralPath $Path -Raw | ConvertFrom-Json
    } catch {
        throw "Could not read JSON from ${Path}: $($_.Exception.Message)"
    }
}

function Require-Match {
    param(
        [string]$Text,
        [string]$Pattern,
        [string]$Description
    )
    if ($Text -notmatch $Pattern) {
        throw "${Description} does not match the generated release facts."
    }
}

function Get-DescriptionFacts {
    <#
    .SYNOPSIS
        The patch count and the Tumblr build a description names, read the one way every check
        here reads them.
    .DESCRIPTION
        Every "N patches" in it has to name the same N, and every "Tumblr <build>" the same build,
        or it says two things and this throws. The lag check used to read the first of each and the
        equality check any of them, so a description quoting the catalog's count in one sentence and
        a stale one in another passed the equality check, whichever the lag check had read. Answers
        @{ PatchCount; TargetVersion; Summary }, with null facts when the summary names none.
        Only prose before the first ### heading supplies facts. Scoped changelog bullets follow
        it and may describe older versions, test counts or Manager requirements.
    #>
    param([string]$Text, [string]$Source)

    $Text = ($Text -split '(?m)^###[ \t]+', 2)[0]
    $counts = @([regex]::Matches($Text, '(?<![\d.])(\d+) patches\b') | ForEach-Object { $_.Groups[1].Value } |
        Select-Object -Unique)
    $builds = @([regex]::Matches($Text, 'Tumblr\s+(\d+(?:\.\d+)+)(?!\d)') | ForEach-Object { $_.Groups[1].Value } |
        Select-Object -Unique)
    if ($counts.Count -gt 1) {
        throw "$Source names $($counts -join ' and ') patches, and it has to name one count."
    }
    if ($builds.Count -gt 1) {
        throw "$Source names Tumblr $($builds -join ' and Tumblr '), and it has to name one build as its target."
    }
    return [pscustomobject]@{
        Summary       = $Text
        PatchCount    = if ($counts.Count -eq 1) { [int]$counts[0] } else { $null }
        TargetVersion = if ($builds.Count -eq 1) { [string]$builds[0] } else { $null }
    }
}

$rootPath = (Resolve-Path -LiteralPath $Root).Path
# The ZipFile reads below would take a relative -ArtifactPath from the process directory, which
# Set-Location doesn't move, after Test-Path had found it in PowerShell's location.
if ($ArtifactPath) { $ArtifactPath = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($ArtifactPath) }
if ($ArtifactIsHosted -and -not $VerifyPublishedAsset) {
    throw '-ArtifactIsHosted checks the published asset on its own, so it needs -VerifyPublishedAsset.'
}
if ($ArtifactIsHosted -and $ArtifactPath) {
    throw 'Pass -ArtifactPath for a bundle built here, or -ArtifactIsHosted to check the published asset on its own, not both.'
}

# The Tumblr source census (sources/tumblr-sources.json). A release is when HushTumblr
# tells people where its code came from, so it goes out only on a ledger that keeps every rule
# tumblr-sources.ps1 holds it to (a dated listing record for every index among them); a census
# past 14 days and an index that doesn't list HushTumblr yet are named, not refused. Checked first, since it needs no network and no build. Only the
# published asset run, which is the release: the lenient pushes between releases change files the
# census doesn't describe, and a README fix shouldn't wait on an audit.
if ($VerifyPublishedAsset) {
    $sourceGate = Test-SourceReleaseGate -Root $rootPath
    if (-not $sourceGate.Valid) {
        throw "The release can't go out on this source census: $($sourceGate.Reason)"
    }
    Write-Host "[release] $($sourceGate.Summary)"
}

$patchListPath = Join-Path $rootPath 'patches-list.json'
$bundlePath = Join-Path $rootPath 'patches-bundle.json'
$propertiesPath = Join-Path $rootPath 'gradle.properties'
$readmePath = Join-Path $rootPath 'README.md'

$patchList = Read-JsonFile $patchListPath
$bundle = Read-JsonFile $bundlePath
# Manager's MorpheAsset uses kotlinx.datetime.LocalDateTime. An Instant-style Z or
# offset makes JSON decoding fail before Manager can read the working download URL.
# Read the literal value: PowerShell 7 can otherwise turn it into a DateTime and
# conceal the suffix that caused the failure. Publish UTC clock time without a zone.
$createdAtMatches = [regex]::Matches(
    (Get-Content -LiteralPath $bundlePath -Raw), '(?<!\\)"created_at"\s*:\s*"([^"\\]*)"')
$createdAt = if ($createdAtMatches.Count -eq 1) { $createdAtMatches[0].Groups[1].Value } else { '' }
$parsedCreatedAt = [datetime]::MinValue
if (-not [datetime]::TryParseExact($createdAt, "yyyy-MM-dd'T'HH:mm:ss",
        [Globalization.CultureInfo]::InvariantCulture, [Globalization.DateTimeStyles]::None,
        [ref]$parsedCreatedAt)) {
    throw 'patches-bundle.json created_at must be a valid UTC clock time in yyyy-MM-ddTHH:mm:ss format, without Z or an offset, for Morphe Manager.'
}
$readme = Get-Content -LiteralPath $readmePath -Raw
$properties = Get-Content -LiteralPath $propertiesPath -Raw

$sourceVersion = [string]$patchList.version
if ($sourceVersion -notmatch '^v\d+\.\d+\.\d+$') {
    throw "patches-list.json has an invalid version: $sourceVersion"
}
$releaseVersion = $sourceVersion.Substring(1)
$propertyMatch = [regex]::Match($properties, '(?m)^\s*version\s*=\s*(\S+)\s*$')
if (-not $propertyMatch.Success -or $propertyMatch.Groups[1].Value -ne $releaseVersion) {
    throw "gradle.properties does not match $sourceVersion."
}

$patches = @($patchList.patches)
if ($patches.Count -eq 0) { throw 'patches-list.json contains no patches.' }
$patchCount = $patches.Count

$target = Get-PatchTarget -PatchList $patchList
$targetPackage = $target.PackageName
$targetVersion = $target.PackageVersion

$bundleVersion = [string]$bundle.version
$publishedFacts = Get-DescriptionFacts -Text ([string]$bundle.description) -Source 'The patches-bundle.json description'
$publishedFactsDifferAtSameVersion = $AllowPublishedIndexLag -and
    $bundleVersion -eq $releaseVersion -and
    $null -ne $publishedFacts.PatchCount -and $null -ne $publishedFacts.TargetVersion -and
    ($publishedFacts.PatchCount -ne $patchCount -or $publishedFacts.TargetVersion -ne $targetVersion)
$indexLagsSource = $bundleVersion -ne $releaseVersion -or $publishedFactsDifferAtSameVersion
if ($indexLagsSource) {
    if (-not $AllowPublishedIndexLag) {
        throw "patches-bundle.json version does not match $sourceVersion."
    }
    if ($bundleVersion -notmatch '^\d+\.\d+\.\d+$') {
        throw "patches-bundle.json has an invalid published version: $bundleVersion"
    }
    if ($bundleVersion -ne $releaseVersion -and [version]$releaseVersion -le [version]$bundleVersion) {
        throw ("patches-bundle.json may lag only while a newer release is being prepared. " +
            "Source is $releaseVersion and the published index is $bundleVersion.")
    }
    if ($VerifyPublishedAsset) {
        throw 'A source artifact cannot be checked against the previous published index. Publish the new release and update patches-bundle.json first.'
    }
    if ($publishedFactsDifferAtSameVersion) {
        Write-Host ("[release] source $releaseVersion has an unreleased catalog while the working index " +
            "remains on its published facts")
    } else {
        Write-Host ("[release] source $releaseVersion is being prepared while the working index remains on $bundleVersion")
    }
}
$publishedVersion = if ($indexLagsSource) { $bundleVersion } else { $releaseVersion }
Require-Match -Text ([string]$bundle.download_url) -Pattern "/v$([regex]::Escape($publishedVersion))/patches-$([regex]::Escape($publishedVersion))\.mpp$" -Description 'patches-bundle.json download URL'

# Matching the pattern only proves the index spells the version right. Reaching the address is
# what catches an index pointed at a tag nobody published, which is how the bundle went missing
# once already, and the hash comparison further down runs only when this checkout built a bundle.
# So the asset URL and the README's Morphe landing page are fetched on every run, not only on a release.
$assetUri = [Uri]$bundle.download_url
if ($assetUri.Scheme -ne 'https') {
    throw "The published bundle URL must use HTTPS: $($bundle.download_url)"
}
$assetName = [IO.Path]::GetFileName($assetUri.AbsolutePath)
if ($assetName -ne "patches-$publishedVersion.mpp") {
    throw "The published bundle URL names $assetName instead of patches-$publishedVersion.mpp."
}
if ($assetUri.Host -ne 'github.com') {
    throw "The indexed bundle URL must be on github.com: $assetUri"
}
$segments = @($assetUri.AbsolutePath.Trim('/') -split '/')
if ($segments.Count -lt 2) {
    throw "Could not read an owner and repository out of the indexed bundle URL: $assetUri"
}
$slug = $segments[0] + '/' + $segments[1]
$encodedSlug = [Uri]::EscapeDataString($slug)
$addSourceUrl = "https://morphe.software/add-source?github=$encodedSlug"
Require-Match -Text $readme -Pattern ([regex]::Escape($addSourceUrl)) -Description 'README Morphe add-source link'
if ($SkipUrlCheck) {
    Write-Host '[release] the indexed URL and Morphe add-source page were not fetched because -SkipUrlCheck was given'
} else {
    Assert-UrlReachable -Uri $assetUri -Description 'indexed bundle URL' `
        -FailureHint 'The Manager fetches that address, so the release it names has to exist first.'
    Assert-UrlReachable -Uri ([Uri]$addSourceUrl) -Description 'Morphe add-source page' `
        -FailureHint 'The README sends Android users through that page, so it must be available before release.'
}
Require-Match -Text $readme -Pattern ([regex]::Escape($targetPackage)) -Description 'README package name'
Require-Match -Text $readme -Pattern "Tumblr\s+$([regex]::Escape($targetVersion))(?!\d)" -Description 'README target version'
$descriptionVersion = $sourceVersion
$descriptionPatchCount = $patchCount
$descriptionTargetVersion = $targetVersion
if ($indexLagsSource) {
    if ($null -eq $publishedFacts.PatchCount -or $null -eq $publishedFacts.TargetVersion) {
        throw 'The published bundle description does not name its patch count and Tumblr target.'
    }
    Require-Match -Text $publishedFacts.Summary -Pattern "\bv$([regex]::Escape($publishedVersion))\b" -Description 'published bundle description version'
    $descriptionVersion = "v$publishedVersion"
    $descriptionPatchCount = $publishedFacts.PatchCount
    $descriptionTargetVersion = $publishedFacts.TargetVersion
} else {
    if ($publishedFacts.PatchCount -ne $patchCount) {
        throw 'bundle description patch count does not match the generated release facts.'
    }
    if ($publishedFacts.TargetVersion -ne $targetVersion) {
        throw 'bundle description target version does not match the generated release facts.'
    }
}

# The version badge and the sentence naming the latest release open the README, and nothing read
# them: a copy with both at 0.1.0 passed. They're held to the release this tree describes. While a
# newer source is prepared over the published index, or a catalog change is held at the published
# version, they may name the source's version and count or the published ones (the badge moves with
# the source, the sentence with the release), and nothing else.
$readmeVersions = @(@($releaseVersion, $publishedVersion) | Select-Object -Unique)
$readmeCounts = @(@($patchCount, $descriptionPatchCount) | Select-Object -Unique)
$readmeExpected = if ($readmeVersions.Count -eq 1) { "this release is $releaseVersion" } else {
    "the source is $releaseVersion and the published release $publishedVersion"
}
$badgeImage = @([regex]::Matches($readme, 'img\.shields\.io/badge/version-(\d+(?:\.\d+)+)-') | ForEach-Object { $_.Groups[1].Value })
$badgeAlt = @([regex]::Matches($readme, '\balt="Version (\d+(?:\.\d+)+)"') | ForEach-Object { $_.Groups[1].Value })
if ($badgeImage.Count -eq 0 -or $badgeAlt.Count -eq 0) {
    throw "README has no version badge: an img.shields.io/badge/version-$releaseVersion picture with the alt text `"Version $releaseVersion`"."
}
$badgeNamed = @(@($badgeImage) + @($badgeAlt) | Select-Object -Unique)
if ($badgeNamed.Count -gt 1 -or $readmeVersions -notcontains $badgeNamed[0]) {
    throw "README's version badge names $($badgeNamed -join ' and '), but $readmeExpected."
}
$latestSaid = @([regex]::Matches($readme, ('(?i)\blatest (?:published )?release is (?:still )?' +
    '(?:\[v(?<version>\d+(?:\.\d+)+)\]\((?<link>[^)\s]*)\)|v(?<version>\d+(?:\.\d+)+))(?:,? with (?<count>\d+) patches)?')))
if ($latestSaid.Count -eq 0) {
    throw ("README does not say which release is the latest. It says so in one sentence: `"The latest release is " +
        "[v$publishedVersion](<release page>), with $descriptionPatchCount patches.`"")
}
foreach ($said in $latestSaid) {
    $saidVersion = $said.Groups['version'].Value
    if ($readmeVersions -notcontains $saidVersion) {
        throw "README says the latest release is v$saidVersion, but $readmeExpected."
    }
    if ($said.Groups['link'].Success -and $said.Groups['link'].Value -notmatch "/releases/tag/v$([regex]::Escape($saidVersion))$") {
        throw "README says the latest release is v$saidVersion and links it to $($said.Groups['link'].Value)."
    }
    if ($said.Groups['count'].Success -and $readmeCounts -notcontains [int]$said.Groups['count'].Value) {
        throw ("README says the latest release has $($said.Groups['count'].Value) patches, but it has " +
            "$($readmeCounts -join ' or ').")
    }
}
# After the sentence naming the latest release, which is often the only place the count appears,
# so a wrong count there is named as that rather than as a missing count.
Require-Match -Text $readme -Pattern "\b$patchCount patches\b" -Description 'README patch count'
Write-Host ("[release] README's version badge names $($badgeNamed[0]), and it names v" +
    (@($latestSaid | ForEach-Object { $_.Groups['version'].Value } | Select-Object -Unique) -join ' and v') +
    ' as the latest release')

# The Verify a download example: a label and the SHA256SUMS.txt line it introduces. The index step
# writes all three parts from the signed bundle, so they name the published release, never the
# source a release is being prepared from. It once named the v0.0.7 digest as v0.0.1's.
$checksumLabels = @([regex]::Matches($readme, "(?m)\bThe v(\d+\.\d+\.\d+) bundle's line:\r?$"))
$checksumLines = @([regex]::Matches($readme, '(?m)^([0-9a-f]{64})  patches-(\d+\.\d+\.\d+)\.mpp\r?$'))
if ($checksumLabels.Count -ne 1 -or $checksumLines.Count -ne 1) {
    throw ("README's Verify a download section needs one `"The v$publishedVersion bundle's line:`" label and one " +
        "checksum line for patches-$publishedVersion.mpp. It has $($checksumLabels.Count) and $($checksumLines.Count).")
}
if ($checksumLabels[0].Groups[1].Value -ne $publishedVersion) {
    throw "README's checksum example is labeled v$($checksumLabels[0].Groups[1].Value), but the published release is v$publishedVersion."
}
if ($checksumLines[0].Groups[2].Value -ne $publishedVersion) {
    throw "README's checksum example names patches-$($checksumLines[0].Groups[2].Value).mpp, but the published release is v$publishedVersion."
}
$readmeChecksum = $checksumLines[0].Groups[1].Value
Write-Host "[release] README's checksum example names patches-$publishedVersion.mpp"

# The one line GitHub shows above the README, which is also what search results, the awesome
# lists and the Manager's community button repeat. Nothing here read it until now, and it had
# gone two releases and two patches stale before anyone noticed. The repository it reads is the
# one the index points at, so this cannot drift onto some other fork.
if ($SkipUrlCheck) {
    Write-Host '[release] the repository description was not read because -SkipUrlCheck was given'
} else {
    if (-not (Get-Command gh -ErrorAction SilentlyContinue)) {
        throw ('The gh CLI is needed to read the repository description of ' + $slug +
            '. Install it, or pass -SkipUrlCheck to run the rest with no network.')
    }
    $description = (& gh api "repos/$slug" --jq '.description' 2>$null)
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($description)) {
        throw ("Could not read the description of $slug through gh. Run gh auth login, or pass " +
            '-SkipUrlCheck to run the rest with no network.')
    }
    $description = $description.Trim()

    # A description written with no version, count or build in it can't go stale, and the
    # release's index step leaves it as it is (2026-10-18, ported from HushTelegram ecb03697
    # after the Hush repos dropped theirs).
    if (-not (Test-RepoDescriptionNamesFacts -Description $description)) {
        Write-Host "[release] the GitHub description of $slug names no version, patch count or Tumblr build"
    } else {
        # Its count and build are read the way the index description's are, all of them at once.
        $githubFacts = Get-DescriptionFacts -Text $description -Source "The GitHub description of $slug"
        $missing = @()
        if ($description -notmatch "\b$([regex]::Escape($descriptionVersion))\b") { $missing += $descriptionVersion }
        if ($githubFacts.PatchCount -ne $descriptionPatchCount) { $missing += "$descriptionPatchCount patches" }
        if ($githubFacts.TargetVersion -ne $descriptionTargetVersion) { $missing += "Tumblr $descriptionTargetVersion" }
        if ($missing.Count -gt 0) {
            throw ("The GitHub description of $slug does not say " + ($missing -join ', ') + '. It reads: ' +
                $description + [Environment]::NewLine +
                'Set it with: gh repo edit ' + $slug + ' --description "HushTumblr ' + $descriptionVersion +
                ': ... ' + $descriptionPatchCount + ' patches for Tumblr ' + $descriptionTargetVersion + '."')
        }
        Write-Host ("[release] the GitHub description of " + $slug + " names " + $descriptionVersion +
            ", " + $descriptionPatchCount + " patches and Tumblr " + $descriptionTargetVersion)
    }
}

$testRoot = Join-Path $rootPath 'extensions/tumblr/build/test-results/testDebugUnitTest'
if ($SkipTestResults -and -not $SkipDescriptionTestCount) {
    throw '-SkipTestResults leaves nothing to hold the description test counts to. Pass -SkipDescriptionTestCount with it.'
}
$testFiles = @(if (-not $SkipTestResults) {
    Get-ChildItem -LiteralPath $testRoot -Filter '*.xml' -File -ErrorAction SilentlyContinue
})
if ($testFiles.Count -eq 0) {
    if (-not $SkipDescriptionTestCount) {
        throw "No runtime test results found under $testRoot. Run :extensions:tumblr:test first."
    }
    if ($SkipTestResults) {
        Write-Host '[release] the test results here were left unread, since they can belong to another commit'
    } else {
        Write-Host ('[release] no runtime test results here, and this push rewrites no release ' +
            'description, so there is no run to check')
    }
}

# Gradle leaves the previous run's XML in place, so results from before the last edit satisfy
# every check below and a release can be validated against code that was never tested.
#
# Only the trees the test task actually reads are compared. patches/src is not one of them:
# :extensions:tumblr:test depends on the shared library and the stub, so editing a patch leaves
# the task up to date, no XML is rewritten, and comparing against it would refuse every release
# from then on with no rerun that could clear it.
#
# The newest result is the one to compare: it is the last evidence of a run, and an older one
# could predate the latest source edit. Orphaned results from deleted or renamed test classes
# are caught separately below.
$sourceRoots = @('extensions/tumblr/src', 'extensions/tumblr/stub/src', 'extensions/shared/library/src') |
    ForEach-Object { Join-Path $rootPath $_ } |
    Where-Object { Test-Path -LiteralPath $_ }
$newestSource = $sourceRoots |
    ForEach-Object { Get-ChildItem -LiteralPath $_ -Recurse -File -ErrorAction SilentlyContinue } |
    Sort-Object LastWriteTimeUtc -Descending |
    Select-Object -First 1
if ($null -ne $newestSource -and $testFiles.Count -gt 0) {
    $newestResult = $testFiles | Sort-Object LastWriteTimeUtc -Descending | Select-Object -First 1
    if ($newestResult.LastWriteTimeUtc -lt $newestSource.LastWriteTimeUtc) {
        throw ("Runtime test results are older than the sources. The newest result " +
            "$($newestResult.Name) was written $($newestResult.LastWriteTimeUtc.ToString('u')) but " +
            "$($newestSource.FullName) changed $($newestSource.LastWriteTimeUtc.ToString('u')). " +
            'Run :extensions:tumblr:testDebugUnitTest --rerun. A checkout that only moves a file''s ' +
            'date leaves Gradle calling the tests up to date, and naming :extensions:tumblr:test reruns ' +
            'only that umbrella task.')
    }
}
# Gradle clears the results directory on every run and writes only the classes that ran, so a
# filtered run such as --tests *SomeTest leaves that one XML and nothing else. Every count below
# then describes part of a run: on 2026-09-08 this summed 83 tests from six files while the index
# said 682. The failure named the index rather than the filtered run, and anyone reconciling the
# index to match would have written down a number no full run ever produced.
$testSourceRoot = Join-Path $rootPath 'extensions/tumblr/src/test'
if ($testFiles.Count -gt 0 -and (Test-Path -LiteralPath $testSourceRoot)) {
    $sourceClasses = @(Get-ChildItem -LiteralPath $testSourceRoot -Recurse -File -Filter '*Test.java' |
        ForEach-Object { $_.BaseName })
    # TEST-<package>.<Class>.xml, and the package is not needed to tell one class from another.
    $ranClasses = @($testFiles | ForEach-Object { ($_.BaseName -replace '^TEST-', '') -replace '^.*\.', '' })
    $missing = @($sourceClasses | Where-Object { $ranClasses -notcontains $_ } | Sort-Object)
    if ($missing.Count -gt 0) {
        throw ("Runtime test results are missing " + $missing.Count + " of " + $sourceClasses.Count +
            " test classes, so the counts here describe part of a run: " +
            (($missing | Select-Object -First 8) -join ', ') +
            ". Run :extensions:tumblr:test unfiltered.")
    }
    # The other way round: a class deleted or renamed since the last run leaves its results until
    # the tests run again, and nothing above notices. No remaining source is newer than the
    # results, and every class that is left has one, so its tests would be counted as passing.
    $orphaned = @($ranClasses | Where-Object { $sourceClasses -notcontains $_ } | Sort-Object)
    if ($orphaned.Count -gt 0) {
        throw ("Runtime test results include " + $orphaned.Count + " test class(es) with no source " +
            "any more, left from a run before they were deleted or renamed: " +
            (($orphaned | Select-Object -First 8) -join ', ') +
            ". Run :extensions:tumblr:testDebugUnitTest --rerun.")
    }
}

$testCount = 0
foreach ($file in $testFiles) {
    try {
        $results = [xml](Get-Content -LiteralPath $file.FullName -Raw)
    } catch {
        throw "Could not read test results from $($file.FullName): $($_.Exception.Message)"
    }
    foreach ($suite in @($results.testsuite)) {
        $failed = [int]$suite.failures
        $errors = [int]$suite.errors
        $skipped = [int]$suite.skipped
        if ($failed -gt 0 -or $errors -gt 0 -or $skipped -gt 0) {
            throw "Runtime test suite $($file.Name) has failures=$failed, errors=$errors, skipped=$skipped."
        }
    }
    $testCount += @($results.testsuite.testcase).Count
}
$testFacts = if ($testFiles.Count -gt 0) { "$testCount runtime tests" } else { 'no runtime test results here' }
if ($SkipDescriptionTestCount) {
    $ranHere = if ($testFiles.Count -gt 0) { "; $testCount tests ran here" } else { '' }
    Write-Host ("[release] patches-bundle.json did not change, so its description is left " +
        "against the release it describes" + $ranHere)
} else {
    Require-Match -Text $publishedFacts.Summary -Pattern "\b$testCount runtime tests passed\b" -Description 'bundle description test count'
}

# The patch module's tests, which the description quotes as "All N patch tests passed". Until
# 2026-09-21 nothing read that number; it was typed by hand. Their fixture tests skip when
# HUSHTUMBLR_FIXTURE_DIR is unset, and Gradle counts a skip as a pass, so a release could quote a
# run that never opened a Tumblr APK. Only a check that holds the description to its counts reads
# them: they are a fact about the release, and a push that rewrites no description has no count
# to compare them with and no reason to have run them.
#
# Two tasks write them. :patches:test holds the quick tests and :patches:fixtureTest the ones that
# open the vendor APKs, each in a folder of its own, and the count is the two together. A test
# class with one fixture test among others has results in both.
if (-not $SkipDescriptionTestCount) {
    # Stale and partial runs, read the same way as the runtime results above: the trees the patch
    # tests build from, and every test class the module has.
    $patchSourceRoots = @('patches/src', 'extensions/tumblr/src/main', 'extensions/shared/library/src/main') |
        ForEach-Object { Join-Path $rootPath $_ } |
        Where-Object { Test-Path -LiteralPath $_ }
    $newestPatchSource = $patchSourceRoots |
        ForEach-Object { Get-ChildItem -LiteralPath $_ -Recurse -File -ErrorAction SilentlyContinue } |
        Sort-Object LastWriteTimeUtc -Descending |
        Select-Object -First 1
    $patchTestFiles = @()
    foreach ($patchTask in @(
            [pscustomobject]@{ Task = ':patches:test'; Folder = 'patches/build/test-results/test' },
            [pscustomobject]@{ Task = ':patches:fixtureTest'; Folder = 'patches/build/test-results/fixtureTest' })) {
        $patchTestRoot = Join-Path $rootPath $patchTask.Folder
        $taskFiles = @(Get-ChildItem -LiteralPath $patchTestRoot -Filter '*.xml' -File -ErrorAction SilentlyContinue)
        if ($taskFiles.Count -eq 0) {
            throw ("No patch test results found under $patchTestRoot. Run $($patchTask.Task) with " +
                'HUSHTUMBLR_FIXTURE_DIR set first.')
        }
        # Each task reads every source the other does, so each reruns after any edit, and each
        # folder's newest result has to be newer than the newest source.
        $newestPatchResult = $taskFiles | Sort-Object LastWriteTimeUtc -Descending | Select-Object -First 1
        if ($null -ne $newestPatchSource -and $newestPatchResult.LastWriteTimeUtc -lt $newestPatchSource.LastWriteTimeUtc) {
            throw ("Patch test results are older than the sources. The newest result " +
                "$($newestPatchResult.Name) from $($patchTask.Task) was written " +
                "$($newestPatchResult.LastWriteTimeUtc.ToString('u')) but " +
                "$($newestPatchSource.FullName) changed $($newestPatchSource.LastWriteTimeUtc.ToString('u')). " +
                "Run $($patchTask.Task) --rerun.")
        }
        $patchTestFiles += $taskFiles
    }
    $patchTestSourceRoot = Join-Path $rootPath 'patches/src/test'
    if (Test-Path -LiteralPath $patchTestSourceRoot) {
        $patchClasses = @(Get-ChildItem -LiteralPath $patchTestSourceRoot -Recurse -File -Filter '*Test.kt' |
            ForEach-Object { $_.BaseName })
        $ranPatchClasses = @($patchTestFiles | ForEach-Object { ($_.BaseName -replace '^TEST-', '') -replace '^.*\.', '' })
        $missing = @($patchClasses | Where-Object { $ranPatchClasses -notcontains $_ } | Sort-Object)
        if ($missing.Count -gt 0) {
            throw ("Patch test results are missing " + $missing.Count + " of " + $patchClasses.Count +
                " test classes, so the counts here describe part of a run: " +
                (($missing | Select-Object -First 8) -join ', ') + ". Run :patches:test and :patches:fixtureTest unfiltered.")
        }
        $orphaned = @($ranPatchClasses | Where-Object { $patchClasses -notcontains $_ } | Sort-Object -Unique)
        if ($orphaned.Count -gt 0) {
            throw ("Patch test results include " + $orphaned.Count + " test class(es) with no source " +
                "any more, left from a run before they were deleted or renamed: " +
                (($orphaned | Select-Object -First 8) -join ', ') + ". Run :patches:test and :patches:fixtureTest --rerun.")
        }
    }
    $patchTestCount = 0
    foreach ($file in $patchTestFiles) {
        try {
            $results = [xml](Get-Content -LiteralPath $file.FullName -Raw)
        } catch {
            throw "Could not read test results from $($file.FullName): $($_.Exception.Message)"
        }
        foreach ($suite in @($results.testsuite)) {
            $failed = [int]$suite.failures
            $errors = [int]$suite.errors
            $skipped = [int]$suite.skipped
            if ($skipped -gt 0) {
                throw ("Patch test suite $($file.Name) skipped $skipped test(s). A fixture test skips " +
                    'when HUSHTUMBLR_FIXTURE_DIR is not set, and a release quotes only a run that read the fixtures.')
            }
            if ($failed -gt 0 -or $errors -gt 0) {
                throw "Patch test suite $($file.Name) has failures=$failed, errors=$errors."
            }
        }
        $patchTestCount += @($results.testsuite.testcase).Count
    }
    Require-Match -Text $publishedFacts.Summary -Pattern "\b$patchTestCount patch tests passed\b" `
        -Description 'bundle description patch test count'
    $testFacts += ", $patchTestCount patch tests"
}

# A hosted asset checked in place of a local build outlives the published asset block, because the
# stamp and receipt checks at the end read it as well. It's removed in the finally around the rest
# of the run, pass or fail, and it's only ever written to the temporary folder. The hosted SBOM the
# receipt check downloads goes the same way.
$hostedArtifact = $null
$hostedSbom = $null
$hostedReceiptDir = $null
$authenticatedChecksumsDir = $null
try {
if ($VerifyPublishedAsset) {
    if ([string]::IsNullOrWhiteSpace($TrustedPublicKeyPath) -or [string]::IsNullOrWhiteSpace($TrustedFingerprint)) {
        throw 'Published asset verification requires an independently pinned public key and full fingerprint.'
    }
    [void](Get-ReleaseChecksumFingerprint $TrustedFingerprint)
    [void](Get-ReleaseChecksumPath -Path $TrustedPublicKeyPath)
    if (-not $ArtifactIsHosted) {
        if ([string]::IsNullOrWhiteSpace($ArtifactPath)) {
            $ArtifactPath = Get-ReleaseBundlePath -Root $rootPath -Version $releaseVersion
        }
        if (-not (Test-Path -LiteralPath $ArtifactPath -PathType Leaf)) {
            throw "The local release artifact is missing: $ArtifactPath"
        }
    }
    $artifactKind = if ($ArtifactIsHosted) { 'hosted' } else { 'local' }

    $temporaryArtifact = Join-Path ([IO.Path]::GetTempPath()) ("hushtumblr-$([Guid]::NewGuid()).mpp")
    if ($ArtifactIsHosted) { $hostedArtifact = $temporaryArtifact }
    try {
        try {
            # -UseBasicParsing on every download here: Windows PowerShell 5.1, the pre-push hook's
            # shell wherever pwsh is off the PATH, otherwise hands the reply to the IE parser, and
            # since its 2025 security update asks first, which a hook can't answer. PowerShell 7
            # accepts the switch and ignores it.
            $assetResponse = Invoke-WebRequest -Uri $assetUri -OutFile $temporaryArtifact -MaximumRedirection 5 -TimeoutSec 60 -PassThru `
                -UseBasicParsing
        } catch {
            throw "Could not download the indexed bundle URL: $($_.Exception.Message)"
        }
        if ($assetResponse.StatusCode -ne 200) {
            throw "The indexed bundle URL returned HTTP $($assetResponse.StatusCode)."
        }

        # Every other check here reads patches-list.json, which describes the bundle this
        # checkout just built. That moves the moment a patch is added; the file people download
        # does not. The index once advertised 70 patches while the published asset carried 68 and
        # nothing complained, because nothing had read the published asset. This does.
        $publishedHash = (Get-FileHash -LiteralPath $temporaryArtifact -Algorithm SHA256).Hash.ToLowerInvariant()
        if ($ArtifactIsHosted) {
            # Nothing built here to compare with. The download stands in for a local build in every
            # check from here on, and SHA256SUMS below and the receipt at the end hold its bytes.
            $ArtifactPath = $temporaryArtifact
            Write-Host ("[release] no bundle built here is compared with the hosted $assetName byte for byte; " +
                'it is checked on its own')
        } else {
            $localHash = (Get-FileHash -LiteralPath $ArtifactPath -Algorithm SHA256).Hash.ToLowerInvariant()
            if ($localHash -ne $publishedHash) {
                throw "The hosted bundle hash $publishedHash does not match the local artifact hash $localHash."
            }
        }

        $checksumUri = [Uri]::new($assetUri, 'SHA256SUMS.txt')
        try {
            $checksumResponse = Invoke-WebRequest -Uri $checksumUri -MaximumRedirection 5 -TimeoutSec 60 -UseBasicParsing
        } catch {
            throw "Could not download the hosted SHA256SUMS.txt: $($_.Exception.Message)"
        }
        if ($checksumResponse.StatusCode -ne 200) {
            throw "The hosted SHA256SUMS.txt returned HTTP $($checksumResponse.StatusCode)."
        }
        $checksumText = [Text.Encoding]::UTF8.GetString([byte[]]$checksumResponse.Content)
        $authenticatedChecksumsDir = Join-Path ([IO.Path]::GetTempPath()) ('hushtumblr-release-auth-' + [guid]::NewGuid().ToString('N'))
        [void][IO.Directory]::CreateDirectory($authenticatedChecksumsDir)
        $checksumPath = Join-Path $authenticatedChecksumsDir 'SHA256SUMS.txt'
        $signaturePath = Join-Path $authenticatedChecksumsDir 'SHA256SUMS.txt.asc'
        [IO.File]::WriteAllBytes($checksumPath, [byte[]]$checksumResponse.Content)
        $signatureUri = [Uri]::new($assetUri, 'SHA256SUMS.txt.asc')
        try {
            $signatureResponse = Invoke-WebRequest -Uri $signatureUri -MaximumRedirection 5 -TimeoutSec 60 -UseBasicParsing
        } catch {
            throw "Could not download the detached checksum signature: $($_.Exception.Message)"
        }
        if ($signatureResponse.StatusCode -ne 200) { throw "The detached checksum signature returned HTTP $($signatureResponse.StatusCode)." }
        [IO.File]::WriteAllBytes($signaturePath, [byte[]]$signatureResponse.Content)
        $authenticatedChecksums = Read-AuthenticatedReleaseChecksums -ChecksumsPath $checksumPath -SignaturePath $signaturePath `
            -TrustedPublicKeyPath $TrustedPublicKeyPath -TrustedFingerprint $TrustedFingerprint
        Write-Host "[release] checksum signature authenticated offline against pinned signer $($authenticatedChecksums.Fingerprint)"
        $checksumMatch = [regex]::Match(
            $checksumText,
            "(?im)^\s*([0-9a-f]{64})\s+\*?$([regex]::Escape($assetName))\s*$"
        )
        if (-not $checksumMatch.Success) {
            throw "SHA256SUMS.txt has no entry for $assetName."
        }
        $listedHash = $checksumMatch.Groups[1].Value.ToLowerInvariant()
        if ($listedHash -ne $publishedHash) {
            throw "SHA256SUMS.txt lists $listedHash for $assetName, but the hosted artifact is $publishedHash."
        }
        if (-not $ArtifactIsHosted) {
            Write-Host "[release] the hosted $assetName matches the bundle built here byte for byte: $ArtifactPath"
        }
        # A matching hash proves the published file is the one this checkout built. It does not
        # prove either of them is what the released commit builds, and on v0.28.0 the two came
        # apart: the bundle was built while HEAD was still two commits back, was published, and
        # then the release commit was made. The hashes agreed at the time and the README's offer
        # to rebuild the bundle and compare checksums was false for the rest of the release.
        #
        # A release is built from the source commit, then its public index is updated in a later
        # commit. HEAD is therefore the wrong comparison during that index push. Resolve the
        # published version's remote tag and hold the local artifact to that commit instead.
        # Held together with the hash comparison above, this gives the whole claim: the hosted
        # bundle is byte-for-byte local and reproducible from the release tag. A hosted bundle
        # checked on its own gets the same pin, and the receipt at the end holds its bytes to the
        # build the release was cut from. The bundle carries a MorpheSig1 signature, and Ed25519
        # signs deterministically, so a rebuild reproduces it byte for byte only where
        # HUSHTUMBLR_BUNDLE_SIGNING_KEY is set; a build without the key comes out unsigned and
        # won't match.
        #
        # SOURCE_DATE_EPOCH is deliberately not consulted. It is the same variable the build
        # reads, so accepting it as the expected value would compare the builder's own input
        # against itself and agree whichever commit the bundle came from.
        $releaseTagRef = "refs/tags/v$publishedVersion"
        $peeledTagRef = "$releaseTagRef^{}"
        $remoteUrl = "https://github.com/$slug.git"
        $remoteTags = @(& git ls-remote $remoteUrl $releaseTagRef $peeledTagRef 2>$null)
        $remoteStatus = $LASTEXITCODE
        if ($remoteStatus -ne 0) {
            throw "Could not read v$publishedVersion from $remoteUrl."
        }
        $tagLine = $remoteTags |
            Where-Object { $_ -match "\s+$([regex]::Escape($peeledTagRef))$" } |
            Select-Object -First 1
        if (-not $tagLine) {
            $tagLine = $remoteTags |
                Where-Object { $_ -match "\s+$([regex]::Escape($releaseTagRef))$" } |
                Select-Object -First 1
        }
        $tagCommitMatch = [regex]::Match([string]$tagLine, '^([0-9a-fA-F]{40,64})\s+')
        if (-not $tagCommitMatch.Success) {
            throw "The published release tag v$publishedVersion does not exist on $remoteUrl."
        }
        $releaseCommit = $tagCommitMatch.Groups[1].Value.ToLowerInvariant()
        $releaseEpoch = (Invoke-RepoGit -Root $rootPath -Arguments @('log', '-1', '--format=%ct', $releaseCommit) |
            Select-Object -First 1)
        $releaseEpoch = "$releaseEpoch".Trim()
        if ($releaseEpoch -notmatch '^\d+$') {
            throw "Could not read tagged release commit $releaseCommit in this checkout."
        }
        $expectedStamp = [long]$releaseEpoch * 1000
        Add-Type -AssemblyName System.IO.Compression.FileSystem -ErrorAction SilentlyContinue
        $localStamp = $null
        $zip = [System.IO.Compression.ZipFile]::OpenRead($ArtifactPath)
        try {
            $manifestEntry = $zip.GetEntry('META-INF/MANIFEST.MF')
            if ($null -eq $manifestEntry) { throw "The $artifactKind $assetName has no META-INF/MANIFEST.MF." }
            $reader = New-Object IO.StreamReader($manifestEntry.Open())
            try { $manifestText = $reader.ReadToEnd() } finally { $reader.Dispose() }
            $stampMatch = [regex]::Match($manifestText, '(?m)^Timestamp: (\d+)')
            if (-not $stampMatch.Success) { throw "The $artifactKind $assetName manifest has no Timestamp line." }
            $localStamp = [long]$stampMatch.Groups[1].Value
        } finally { $zip.Dispose() }
        if ($localStamp -ne $expectedStamp) {
            $pinned = if ($ArtifactIsHosted) { "The hosted $assetName" } else { "The bundle at $ArtifactPath" }
            throw ("$pinned is pinned to $localStamp but release tag " +
                "v$publishedVersion ($releaseCommit) is $expectedStamp. Build the bundle from " +
                'the tagged commit so rebuilding from the tag reproduces the published hash.')
        }
        $publishedStamp = $localStamp
        Write-Host ("[release] published bundle is pinned to v$publishedVersion ($releaseCommit); timestamp=" +
            $publishedStamp)
        Write-Host ("[release] verified " + $assetName + " from the indexed URL; sha256=" + $publishedHash)
        # No caller passed -DesktopJar and nothing in the repo set the variable, so this check
        # printed "NOT COUNTED" and passed on every run it has ever had. A switch named
        # -VerifyPublishedAsset that quietly skips the only check reading the published asset is
        # worse than no switch: look for the CLI, and say so plainly when there is none.
        #
        # Last of the three on purpose. It is the only one needing a tool from outside the
        # repository, so running it first meant a machine without that tool also lost the hash
        # and checksum comparisons, which need nothing but the download.
        # Morphe Manager loads patches from the bundle's classes.dex (loadPatchesFromDex), not from
        # the .class files the desktop CLI and verifyBundle read. A bundle whose classes.dex was
        # dropped, which a stray :patches:jar run after buildAndroid does, still lists every patch
        # to those JVM readers while Manager shows zero. v0.43.0 shipped exactly that. So the
        # published asset is opened here and its classes.dex is required, non-empty, the one thing
        # that reproduces what Manager sees.
        Add-Type -AssemblyName System.IO.Compression.FileSystem -ErrorAction SilentlyContinue
        $assetZip = [System.IO.Compression.ZipFile]::OpenRead($temporaryArtifact)
        try {
            $classesDex = $assetZip.GetEntry('classes.dex')
            if ($null -eq $classesDex) {
                throw ('The published bundle has no classes.dex, so Morphe Manager will load zero ' +
                    'patches from it. It was built without its patch dex (a :patches:jar run after ' +
                    ':patches:buildAndroid strips it). Rebuild with :patches:buildAndroid last and ' +
                    'republish.')
            }
            if ($classesDex.Length -le 0) {
                throw 'The published bundle carries an empty classes.dex, so Morphe Manager loads zero patches.'
            }
            Write-Host ("[release] the published bundle carries classes.dex (" +
                "$($classesDex.Length) bytes), which is what Morphe Manager loads")
        } finally {
            $assetZip.Dispose()
        }

        $countJar = Resolve-DesktopCli -Explicit $DesktopJar -Root $Root
        if (-not $countJar) {
            throw ('The published bundle was downloaded but its patches cannot be counted: no ' +
                'Morphe desktop CLI was found. Pass -DesktopJar, set HUSHTUMBLR_DESKTOP_JAR, or put ' +
                'morphe-desktop*.jar under HUSHTUMBLR_WORKDIR or build/morphe-tools, so the ' +
                $patchCount + ' patches the index describes can be compared against the asset.')
        } elseif (-not (Test-Path -LiteralPath $countJar -PathType Leaf)) {
            throw "The Morphe desktop CLI is missing: $countJar"
        } else {
            $javaCommand = Resolve-Java -Explicit $Java
            $listing = Join-Path ([IO.Path]::GetTempPath()) ("hushtumblr-$([Guid]::NewGuid()).txt")
            try {
                # --out keeps the list clear of the CLI's own log lines, which share stdout. Continue
                # for the call alone: the CLI logs WARNING and SEVERE on stderr, which Windows
                # PowerShell 5.1, the hook's shell wherever pwsh is off the PATH, turns into a
                # terminating error under Stop. The exit code and the listing decide.
                $preference = $ErrorActionPreference
                try {
                    $ErrorActionPreference = 'Continue'
                    $global:LASTEXITCODE = -1
                    $cliOutput = & $javaCommand '-jar' $countJar 'list-patches' "--patches=$temporaryArtifact" `
                        '-d=false' '-i=false' "--out=$listing" 2>&1
                } finally {
                    $ErrorActionPreference = $preference
                }
                if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath $listing -PathType Leaf)) {
                    throw ("Could not list the patches in the published bundle: " +
                        ($cliOutput -join ' '))
                }
                $publishedCount = @(Get-Content -LiteralPath $listing |
                    Where-Object { $_ -match '^Name:\s*\S' }).Count
                if ($publishedCount -eq 0) {
                    throw 'Read no patch names out of the published bundle, so its count could not be compared.'
                }
                if ($publishedCount -ne $patchCount) {
                    throw ("The published bundle carries $publishedCount patches but the index " +
                        "describes $patchCount. Publish the built bundle before the index advertises " +
                        'what the release does not serve.')
                }
                Write-Host "[release] the published bundle carries $publishedCount patches, as described"
            } finally {
                Remove-Item -LiteralPath $listing -Force -ErrorAction SilentlyContinue
            }
        }

    } finally {
        if (-not $ArtifactIsHosted) { Remove-Item -LiteralPath $temporaryArtifact -Force -ErrorAction SilentlyContinue }
    }
}

# Manager refuses a bundle whose Patcher-Version is newer than its own patcher, and the README
# names the Manager release that first shipped the pinned one. The manifest is written by the
# Gradle plugin from the resolved patcher, so a catalog pin that drifts from it means the README
# names the wrong floor and the bundle is refused by a Manager the README says is new enough.
$catalogPath = Join-Path $rootPath 'gradle/libs.versions.toml'
if (-not (Test-Path -LiteralPath $catalogPath -PathType Leaf)) {
    throw "The version catalog is missing: $catalogPath"
}
$catalogText = Get-Content -LiteralPath $catalogPath -Raw
$workingToolchain = Read-CatalogToolchain -Text $catalogText -Source 'gradle/libs.versions.toml'
$pinnedPatcher = $workingToolchain.PatcherVersion
$managerFloor = $workingToolchain.ManagerFloor
# The README names the floor three times: the badge's picture, its alt text, and the install step,
# where a link sits between "Morphe Manager" and the version. A pattern over the words alone was
# satisfied by the alt text, so an install step still naming the old floor passed. Every copy has
# to name this floor, and none of the three may go missing.
$floorText = [regex]::Escape($managerFloor)
$staleFloors = @([regex]::Matches($readme, '\bMorphe Manager(?:\]\([^)\s]*\))?\s+(\d+(?:\.\d+)+)\s+or newer\b') |
    ForEach-Object { $_.Groups[1].Value } | Where-Object { $_ -ne $managerFloor } | Select-Object -Unique)
if ($staleFloors.Count -gt 0) {
    throw ("README names Morphe Manager $($staleFloors -join ', ') or newer, but patcher $pinnedPatcher " +
        "needs $managerFloor, which the catalog pins.")
}
Require-Match -Text $readme -Pattern "alt=`"For Morphe Manager $floorText or newer`"" -Description 'README badge alt Manager floor'
Require-Match -Text $readme -Pattern "Morphe%20Manager%20$floorText%2B" -Description 'README badge Manager floor'
Require-Match -Text $readme -Pattern "(?m)^\d+\.\s+Install \[Morphe Manager\]\([^)\s]+\)\s+$floorText\s+or newer\b" `
    -Description 'README install step Manager floor'
Write-Host "[release] README requires Morphe Manager $managerFloor or newer for patcher $pinnedPatcher"

# The index description names a floor too, and it's what Manager users read before they install.
# It describes the published release, which needs the floor that release's own commit pinned, not
# the one pinned since, so it's held to the catalog at the release tag. Nothing read it before.
$descriptionFloorMatch = [regex]::Match($publishedFacts.Summary, '\bMorphe Manager\s+(\d+(?:\.\d+)+)\s+or newer\b')
if (-not $descriptionFloorMatch.Success) {
    throw 'The bundle description does not say which Morphe Manager it needs ("Morphe Manager X or newer").'
}
$descriptionFloor = $descriptionFloorMatch.Groups[1].Value
# The release is found through its tag, and the push that writes a new description usually comes
# from a clone that doesn't have it yet: `gh release create` makes the tag on GitHub only. The
# published asset run has already read the tag's commit off the remote, and holds the bundle to it,
# so the floor is read there too. Any other run that may use the network asks the repository the
# index names when the clone has no tag of its own. An index push can't go out unchecked, so the
# published asset run refuses a floor it can't read.
$floorArguments = @{ Root = $rootPath; Version = $publishedVersion }
if ($VerifyPublishedAsset) { $floorArguments['Commit'] = $releaseCommit }
if (-not $SkipUrlCheck) { $floorArguments['RemoteUrl'] = "https://github.com/$slug.git" }
$indexFloor = Resolve-IndexManagerFloor @floorArguments
if ($null -eq $indexFloor.Floor) {
    if ($VerifyPublishedAsset) {
        throw ("The published release's Manager floor couldn't be read, and a published asset check " +
            "doesn't pass the index without it: $($indexFloor.Note).")
    }
    Write-Host "[release] $($indexFloor.Note)"
} elseif ($descriptionFloor -ne $indexFloor.Floor) {
    throw ("The bundle description asks for Morphe Manager $descriptionFloor or newer, but $($indexFloor.Source) " +
        "pins $($indexFloor.Floor), so Manager users would be told the wrong version.")
} else {
    Write-Host "[release] the index asks for Morphe Manager $descriptionFloor or newer, as $($indexFloor.Source) pins"
}

# The bug form's placeholders are what a reporter copies when unsure what to write, and they had
# drifted a long way on Hushfeed, where this check comes from (TikTok 46.2.3, Manager 1.29.0 and
# Hushfeed 0.29.0 while the bundle targeted 47.0.3). The version line reads the way the Version row on HushTumblr's About page does, with the version the index
# publishes, and the manager line names the Manager floor.
$bugFormPath = Join-Path $rootPath '.github/ISSUE_TEMPLATE/bug_report.yml'
if (-not (Test-Path -LiteralPath $bugFormPath -PathType Leaf)) {
    throw "The bug report form is missing: $bugFormPath"
}
$bugForm = Get-Content -LiteralPath $bugFormPath -Raw
# Both halves come from the index while it lags the source: a reporter on the published release
# runs the Tumblr build that release targets, not the one source has moved to.
$bugFormTarget = if ($indexLagsSource -and $publishedFacts.TargetVersion) { $publishedFacts.TargetVersion } else { $targetVersion }
$bugFormVersions = "HushTumblr $publishedVersion on Tumblr $bugFormTarget"
Require-Match -Text $bugForm -Pattern "(?m)^\s*placeholder:\s*$([regex]::Escape($bugFormVersions))\s*$" `
    -Description 'bug report form version placeholder'
Require-Match -Text $bugForm -Pattern "(?m)^\s*placeholder:\s*Morphe Manager $([regex]::Escape($managerFloor))\s*$" `
    -Description 'bug report form Manager placeholder'
Write-Host "[release] the bug report form's placeholders say `"$bugFormVersions`" and Morphe Manager $managerFloor"
# Its patch list is what a reporter ticks, so it names the catalog's patches, every one of them
# once and nothing else. A patch added or renamed without it would leave reporters no way to say
# they had it.
$patchField = [regex]::Match($bugForm, '(?ms)^\s*id:\s*selected_patches\s*$.*?^\s*options:\s*$(.*?)(?=^\s*validations:|^\s*-\s*type:|\z)')
if (-not $patchField.Success) { throw 'The bug report form has no patch list to pick from (id: selected_patches, with options).' }
$formPatches = @([regex]::Matches($patchField.Groups[1].Value, '(?m)^\s+-\s+(.+?)\s*$') | ForEach-Object { $_.Groups[1].Value })
$catalogPatches = @($patches | ForEach-Object { [string]$_.name })
$unlisted = @($catalogPatches | Where-Object { $formPatches -cnotcontains $_ })
$unknown = @($formPatches | Where-Object { $catalogPatches -cnotcontains $_ })
$repeated = @($formPatches | Group-Object -CaseSensitive | Where-Object { $_.Count -gt 1 } | ForEach-Object { $_.Name })
if ($unlisted.Count -gt 0 -or $unknown.Count -gt 0 -or $repeated.Count -gt 0) {
    $problems = @()
    if ($unlisted.Count -gt 0) { $problems += 'it leaves out ' + ($unlisted -join ', ') }
    if ($unknown.Count -gt 0) { $problems += 'patches-list.json has no ' + ($unknown -join ', ') }
    if ($repeated.Count -gt 0) { $problems += 'it lists ' + ($repeated -join ', ') + ' more than once' }
    throw ("The bug report form's patch list doesn't match the catalog: " + ($problems -join '; ') + '.')
}
Write-Host "[release] the bug report form's patch list names the catalog's $($catalogPatches.Count) patches"

function Test-ChangelogHere {
    <#
    .SYNOPSIS
        The CHANGELOG still describes what it described at the last tag, and describes this
        version in a form Morphe Manager can show.
    .DESCRIPTION
        Held against the file as it stood at the most recent tag reachable from HEAD, which is
        read with git. Publication requires a dated entry for the built version. An ordinary
        source push ahead of the index may keep pending notes under Unreleased, while the
        published version still needs its dated entry. No tag means no older file to compare.
    #>
    $path = Join-Path $rootPath 'CHANGELOG.md'
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
        throw "There is no CHANGELOG.md at $path, so no release can be described."
    }
    $current = Get-Content -LiteralPath $path -Raw

    $previous = $null
    $label = 'the last release'
    $tag = (Invoke-RepoGit -Root $rootPath -Arguments @('describe', '--tags', '--abbrev=0', 'HEAD') | Select-Object -First 1)
    $tag = "$tag".Trim()
    if ($tag) {
        # 2>$null on its own leaves the error in $LASTEXITCODE, and a tag from before this file
        # existed is a legitimate miss rather than a failure, so the text is what decides.
        $text = (Invoke-RepoGit -Root $rootPath -Arguments @('show', "${tag}:CHANGELOG.md")) -join "`n"
        if (-not [string]::IsNullOrWhiteSpace($text)) {
            $previous = $text
            $label = "tag $tag"
        }
    }

    $changelogVersion = $releaseVersion
    $pending = [regex]::Match($current,
        '(?ms)^##[ \t]+Unreleased[ \t]*\r?\n(?<entry>.*?)(?=^#{1,2}[ \t]|\z)')
    # An ordinary source push can precede release preparation. Keep its notes pending while
    # still requiring the published release's dated entry and all earlier release history.
    # A matching index, a release gate or an empty pending section gets no exception. A pending note
    # is a bullet with no label (a Tumblr change), one with the Tumblr label, or a Tooling one.
    if ($AllowPublishedIndexLag -and $indexLagsSource -and $releaseVersion -ne $publishedVersion -and
            @(Get-ChangelogVersions -Text $current) -notcontains $releaseVersion -and $pending.Success -and
            $pending.Groups['entry'].Value -match '(?m)^\* (?:\*\*(?:Tumblr|Tooling):\*\*\s+|(?!\*\*[^*\r\n]+?:\*\*))\S') {
        $changelogVersion = $publishedVersion
        Write-Host "[release] source $releaseVersion has Unreleased notes; checking published $publishedVersion history"
    }
    $arguments = @{ Current = $current; ExpectedVersion = $changelogVersion }
    if ($null -ne $previous) {
        $arguments['Previous'] = $previous
        $arguments['PreviousLabel'] = $label
    }
    $check = Test-ChangelogVersions @arguments
    if (-not $check.Valid) { throw "The CHANGELOG does not describe this release: $($check.Reason)" }

    $manager = Test-ChangelogManagerEntry -Current $current -ExpectedVersion $changelogVersion
    if (-not $manager.Valid) { throw "Morphe Manager cannot show this release: $($manager.Reason)" }
    Write-Host ("[release] Morphe Manager can read the $changelogVersion entry: dated " +
        "$($manager.Date), $($manager.Bullets) bullets about Tumblr")

    $described = @(Get-ChangelogVersions -Text $current)
    if ($null -eq $previous) {
        Write-Host ("[release] the CHANGELOG describes $changelogVersion and " +
            "$($described.Count) versions in all; there is no earlier tag to compare with")
    } else {
        Write-Host ("[release] the CHANGELOG describes $changelogVersion and keeps every version " +
            "$label described, $($described.Count) in all")
    }
}
Test-ChangelogHere

function Test-ReleaseReceiptHere {
    <#
    .SYNOPSIS
        Checks the provenance receipt this checkout has, if it has one.
    .DESCRIPTION
        A function so both exits run it. It used to sit after the bundle stamp check, which
        returns early when there is no built bundle, so on a clean checkout or any push that did
        not build one, none of the receipt was checked at all: exactly the case the early return
        exists to serve.
    #>
    param([string]$BundleForComparison)

    $receiptPath = if ($Receipt) { $Receipt } else {
        Join-Path $rootPath "release-receipt-$releaseVersion.json"
    }
    if (-not (Test-Path -LiteralPath $receiptPath -PathType Leaf)) {
        if ($VerifyPublishedAsset) {
            throw ("There is no release provenance receipt at $receiptPath. Run " +
                "scripts/build-release-receipt.ps1 against the retained fixtures first.")
        }
        Write-Host "[release] no receipt at $receiptPath, so its facts are not compared"
        return
    }

    # Not $receipt: PowerShell variable names are case-insensitive, so that is the -Receipt
    # parameter, and it is typed [string]. Assigning the parsed document to it coerces the whole
    # object to its string form, and every field then reads as empty.
    $receiptDocument = Read-JsonFile $receiptPath

    # The commit the receipt names, checked against git rather than against the receipt's own
    # other field. Its timestamp and the bundle stamp both come out of the same document, so on
    # their own they prove only that the document agrees with itself; a receipt kept from an
    # earlier release satisfies that and names the wrong commit in the summary line below.
    $receiptCommit = [string]$receiptDocument.release.commit
    $actualEpoch = 0L
    if ($receiptCommit -match '^[0-9a-f]{40}$') {
        $known = (Invoke-RepoGit -Root $rootPath -Arguments @('cat-file', '-t', $receiptCommit) | Select-Object -First 1)
        if ("$known".Trim() -ne 'commit') {
            throw ("The release provenance receipt names commit $receiptCommit, which is not in " +
                "this repository.")
        }
        $epochText = (Invoke-RepoGit -Root $rootPath -Arguments @('log', '-1', '--format=%ct', $receiptCommit) |
            Select-Object -First 1)
        if ("$epochText".Trim() -match '^\d+$') { $actualEpoch = [long]"$epochText".Trim() }
    }
    # Only a release is held to the receipt describing a particular commit, and that commit is
    # the one the published tag names, not HEAD. A release is built from its source commit and
    # its index is pushed in a later commit, so on the push this runs for, HEAD is one past the
    # commit the bundle and the receipt were made from. The tag's commit was resolved from the
    # remote above, which is the same commit the local bundle's stamp is already held to. On an
    # ordinary push the receipt legitimately describes the commit it was generated at.
    $expectedCommit = $null
    if ($VerifyPublishedAsset) {
        if ([string]::IsNullOrWhiteSpace($releaseCommit)) {
            throw ('The published tag was not resolved before the receipt check, so the receipt ' +
                'cannot be held to the release commit.')
        }
        $expectedCommit = $releaseCommit
    }

    # The toolchain a receipt is held to is the one its own commit pinned, not the one pinned
    # now. A receipt describes a release that has already shipped; moving the patcher pin
    # afterwards does not make that receipt wrong, and holding it to the working catalog made
    # every later source push fail with "The receipt was stamped by patcher 1.12.0; the catalog
    # pins 1.13.0" on a machine where the receipt and the catalog were each correct. The only
    # checkout that has a receipt at all is the one that cut the release, so the gate was
    # stopping exactly the machine that did the work. On a release push the receipt's commit is
    # the release commit, so this reads the same catalog as before and nothing is relaxed.
    $resolved = Resolve-ReceiptToolchain -Root $rootPath -Commit $receiptCommit `
        -WorkingToolchain $workingToolchain
    $expectedToolchain = $resolved.Toolchain
    if ($resolved.Note) { Write-Host "[release] $($resolved.Note)" }
    # And the patch list its own commit carried, for the same reason: a patch added or renamed
    # after the release doesn't make the release's receipt wrong.
    $resolvedList = Resolve-ReceiptCatalog -Root $rootPath -Commit $receiptCommit -WorkingPatchList $patchList
    if ($resolvedList.Note) { Write-Host "[release] $($resolvedList.Note)" }
    # And the manifest changes its own commit reviewed. Read from the working tree, an allowlist
    # entry nobody committed approved a change into the release.
    $resolvedAllowlist = Resolve-ReceiptManifestAllowlist -Root $rootPath -Commit $receiptCommit `
        -WorkingPath (Join-Path $PSScriptRoot 'manifest-delta-allowlist.txt') `
        -SelectedPatchNames @($resolvedList.PatchList.patches | ForEach-Object { [string]$_.name })
    if ($resolvedAllowlist.Note) { Write-Host "[release] $($resolvedAllowlist.Note)" }
    $approvedDelta = @($resolvedAllowlist.Entries)
    $receiptTarget = Get-PatchTarget -PatchList $resolvedList.PatchList
    # From schema 2 a receipt names the release SBOM, and which schema is read at the receipt's own
    # commit, so a release cut before there was an SBOM is read as it was written.
    $schema = Resolve-ReceiptSchema -Root $rootPath -Commit $receiptCommit
    if ($schema.Note) { Write-Host "[release] $($schema.Note)" }

    # On a release the SBOM is fetched from beside the published bundle, the copy people can
    # download, under the one name a receipt for this version may give it: SHA256SUMS.txt has to
    # list it, the receipt has to record its hash, and it has to describe the bundle checked above,
    # payloads and all. Its libraries are then put to OSV. Any other run has only the receipt's word
    # for the SBOM, which is held to its shape.
    $sbomName = "patches-$releaseVersion.cdx.json"
    $sbomForComparison = $null
    if ($VerifyPublishedAsset -and $schema.Version -ge 2) {
        # A folder of its own, so the download keeps the name the gate reports it by.
        $script:hostedSbom = Join-Path ([IO.Path]::GetTempPath()) ("hushtumblr-$([Guid]::NewGuid())")
        New-Item -ItemType Directory -Path $script:hostedSbom -Force | Out-Null
        $sbomForComparison = Join-Path $script:hostedSbom $sbomName
        try {
            $sbomResponse = Invoke-WebRequest -Uri ([Uri]::new($assetUri, $sbomName)) -OutFile $sbomForComparison `
                -MaximumRedirection 5 -TimeoutSec 60 -PassThru -UseBasicParsing
        } catch {
            throw "Could not download the hosted $sbomName, which the receipt names: $($_.Exception.Message)"
        }
        if ($sbomResponse.StatusCode -ne 200) {
            throw "The hosted $sbomName returned HTTP $($sbomResponse.StatusCode)."
        }
        $hostedSbomHash = (Get-FileHash -LiteralPath $sbomForComparison -Algorithm SHA256).Hash.ToLowerInvariant()
        $listedSbom = [regex]::Match($checksumText, "(?im)^\s*([0-9a-f]{64})\s+\*?$([regex]::Escape($sbomName))\s*$")
        if (-not $listedSbom.Success) {
            throw "SHA256SUMS.txt has no entry for $sbomName, the SBOM the receipt names."
        }
        if ($listedSbom.Groups[1].Value.ToLowerInvariant() -ne $hostedSbomHash) {
            throw "SHA256SUMS.txt lists $($listedSbom.Groups[1].Value) for $sbomName, but the hosted SBOM is $hostedSbomHash."
        }
    }

    $receiptCheck = Test-ReleaseReceipt -Receipt $receiptDocument -ExpectedVersion $releaseVersion `
        -ExpectedPatchNames @($resolvedList.PatchList.patches | ForEach-Object { [string]$_.name }) `
        -ExpectedPatcherVersion $expectedToolchain.PatcherVersion `
        -ExpectedManagerFloor $expectedToolchain.ManagerFloor `
        -ExpectedPackageName $receiptTarget.PackageName -ExpectedPackageVersions $receiptTarget.PackageVersions `
        -ExpectedPackageVersionCodes $receiptTarget.PackageVersionCodes `
        -BundlePath $BundleForComparison -ApprovedManifestDelta $approvedDelta `
        -ActualCommitTimestamp $actualEpoch -ExpectedCommit $expectedCommit `
        -ExpectedSchemaVersion $schema.Version -SbomPath $sbomForComparison
    if (-not $receiptCheck.Valid) {
        throw "The release provenance receipt does not describe this release: $($receiptCheck.Reason)"
    }
    $proved = @($receiptDocument.targets | ForEach-Object { "$($_.source.versionName)" })
    Write-Host ("[release] the receipt proves $($receiptDocument.release.patchCount) patches on " +
        ($proved -join ', ') + " from commit " + $receiptCommit.Substring(0, 8) +
        ", with no unreviewed manifest change")

    # And it's the receipt the release publishes. CONTRIBUTING.md tells people the receipt goes out
    # beside the bundle and in SHA256SUMS.txt, and nothing read that copy back: a receipt cut again
    # after the upload, or a different one uploaded, left the published proof unchecked. So the
    # hosted copy is fetched from beside the bundle, held to SHA256SUMS.txt, and has to be this
    # file byte for byte.
    if ($VerifyPublishedAsset) {
        $receiptName = "release-receipt-$releaseVersion.json"
        $script:hostedReceiptDir = Join-Path ([IO.Path]::GetTempPath()) ("hushtumblr-$([Guid]::NewGuid())")
        New-Item -ItemType Directory -Path $script:hostedReceiptDir -Force | Out-Null
        $hostedReceipt = Join-Path $script:hostedReceiptDir $receiptName
        try {
            $receiptResponse = Invoke-WebRequest -Uri ([Uri]::new($assetUri, $receiptName)) -OutFile $hostedReceipt `
                -MaximumRedirection 5 -TimeoutSec 60 -PassThru -UseBasicParsing
        } catch {
            throw "Could not download the hosted $receiptName, which a release publishes beside its bundle: $($_.Exception.Message)"
        }
        if ($receiptResponse.StatusCode -ne 200) {
            throw "The hosted $receiptName returned HTTP $($receiptResponse.StatusCode)."
        }
        $hostedReceiptHash = (Get-FileHash -LiteralPath $hostedReceipt -Algorithm SHA256).Hash.ToLowerInvariant()
        $listedReceipt = [regex]::Match($checksumText, "(?im)^\s*([0-9a-f]{64})\s+\*?$([regex]::Escape($receiptName))\s*$")
        if (-not $listedReceipt.Success) {
            throw "SHA256SUMS.txt has no entry for $receiptName, the release's receipt."
        }
        if ($listedReceipt.Groups[1].Value.ToLowerInvariant() -ne $hostedReceiptHash) {
            throw "SHA256SUMS.txt lists $($listedReceipt.Groups[1].Value) for $receiptName, but the hosted receipt is $hostedReceiptHash."
        }
        $localReceiptHash = (Get-FileHash -LiteralPath $receiptPath -Algorithm SHA256).Hash.ToLowerInvariant()
        if ($localReceiptHash -ne $hostedReceiptHash) {
            throw ("The hosted $receiptName is not the receipt checked here: the release publishes $hostedReceiptHash " +
                "and $receiptPath is $localReceiptHash. Publish this receipt, or check the one the release carries.")
        }
        Write-Host "[release] the hosted $receiptName is the receipt checked here, as SHA256SUMS.txt lists it"
    }
    if ($sbomForComparison) {
        $sbomDocument = Read-ReleaseSbom -Path $sbomForComparison
        Write-Host ("[release] the hosted $sbomName is the SBOM the receipt names and SHA256SUMS.txt lists, " +
            "and it describes $assetName, payloads and all")
        Invoke-ReleaseAdvisoryGate -Sbom $sbomDocument -ExceptionsPath (Join-Path $PSScriptRoot 'advisory-exceptions.txt') `
            -SkipAdvisoryCheck:$SkipAdvisoryCheck
    } elseif ($VerifyPublishedAsset) {
        Write-Host "[release] v$releaseVersion was released before its receipt named an SBOM, so no SBOM or advisory check covers it"
    }
}


$bundlePath = if ($ArtifactPath) { $ArtifactPath } else {
    Get-ReleaseBundlePath -Root $rootPath -Version $releaseVersion
}
if (-not (Test-Path -LiteralPath $bundlePath -PathType Leaf)) {
    # The stamp is a fact about a built bundle, and only the hash comparison needs one built
    # here. The pre-push hook runs this with no bundle for any push that rewrites no index, so a
    # clean checkout pushing a README edit must not die here. A release run passes
    # -VerifyPublishedAsset and is held to a bundle, the hosted one when none was built here.
    if ($VerifyPublishedAsset) {
        throw ("The built bundle is missing, so its patcher version cannot be checked against " +
            "the $pinnedPatcher the catalog pins: $bundlePath. Run :patches:buildAndroid first.")
    }
    Write-Host ("[release] no built bundle at $bundlePath, so its patcher stamp is not compared " +
        "against the catalog pin $pinnedPatcher")
    # No bundle to compare bytes against, but everything else the receipt says is
    # still checked.
    Test-ReleaseReceiptHere
    Write-Host ("[facts] " + $sourceVersion + ": " + $patchCount + " patches for " + $targetPackage + " " + $targetVersion + "; " + $testFacts)
    exit 0
}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$manifestText = $null
$bundleZip = [System.IO.Compression.ZipFile]::OpenRead($bundlePath)
try {
    $manifestEntry = $bundleZip.Entries | Where-Object { $_.FullName -eq 'META-INF/MANIFEST.MF' }
    if (-not $manifestEntry) { throw "The bundle has no META-INF/MANIFEST.MF: $bundlePath" }
    $manifestReader = New-Object System.IO.StreamReader($manifestEntry.Open())
    try { $manifestText = $manifestReader.ReadToEnd() } finally { $manifestReader.Dispose() }
} finally {
    $bundleZip.Dispose()
}
# Manifest lines wrap at 72 characters with a leading space on the continuation.
$manifestText = $manifestText -replace "\r?\n ", ''
$stampMatch = [regex]::Match($manifestText, '(?m)^Patcher-Version:\s*(\S+)\s*$')
if (-not $stampMatch.Success) {
    throw "The bundle manifest has no Patcher-Version: $bundlePath"
}
if ($stampMatch.Groups[1].Value -ne $pinnedPatcher) {
    throw ("The bundle stamps Patcher-Version " + $stampMatch.Groups[1].Value + " but the catalog " +
        "pins morphe-patcher " + $pinnedPatcher + ". The README floor is held separately to " +
        "Morphe Manager $managerFloor, so the patcher pin or built bundle is now wrong.")
}
Write-Host "[release] the bundle stamps patcher $pinnedPatcher, as the catalog pins"
if ($VerifyPublishedAsset) {
    if ($readmeChecksum -cne $publishedHash) {
        throw "README's checksum example quotes $readmeChecksum for $assetName, but the hosted bundle is $publishedHash."
    }
    Write-Host "[release] README's checksum example quotes the hosted $assetName"
}

Test-ReleaseReceiptHere -BundleForComparison $(if ($VerifyPublishedAsset) { $bundlePath } else { $null })

Write-Host ("[facts] " + $sourceVersion + ": " + $patchCount + " patches for " + $targetPackage + " " + $targetVersion + "; " + $testFacts)

# Callers check the exit code, and a script invoked with & leaves the previous native
# command's code in $LASTEXITCODE, so a clean run has to say so itself.
exit 0
} finally {
    if ($authenticatedChecksumsDir) { Remove-ReleaseChecksumWorkspace $authenticatedChecksumsDir }
    if ($hostedArtifact) { Remove-Item -LiteralPath $hostedArtifact -Force -ErrorAction SilentlyContinue }
    if ($hostedSbom) { Remove-Item -LiteralPath $hostedSbom -Recurse -Force -ErrorAction SilentlyContinue }
    if ($hostedReceiptDir) { Remove-Item -LiteralPath $hostedReceiptDir -Recurse -Force -ErrorAction SilentlyContinue }
}

<#
.SYNOPSIS
    The Telegram source ledger, sources/telegram-sources.json: reading it, holding it to its rules,
    and the census age a release is held to.

.DESCRIPTION
    Dot-source this. The ledger names every patch source, Xposed module and archive found for
    Telegram (org.telegram.messenger, org.telegram.messenger.web and org.telegram.messenger.beta),
    the branches and commits each was last read at, its licence, and what HushTelegram may take
    from it. A source that also patches a Telegram fork it names beside it (Telegram Plus,
    Cherrygram) names those packages too; a source for a fork alone, or for Telegram X, a separate
    codebase, is recorded as out of scope. Prose can't stop someone calling a source portable when its code was itself a
    port of an unlicensed module. Here the rules are checked:

    - A source with no licence, one whose licence can't be combined with GPL-3.0, or one whose
      Telegram code came from such a source (contaminatedBy) is behavior-only. Its code is never
      read for porting; what it does can be rediscovered from Telegram's own code.
    - An adopted source, one whose code HushTelegram ships, needs a pinned commit, a compatible
      licence with its URL and hash, its repository in NOTICE, a ported rule in provenance.json
      naming that repository and commit, and evidence from two Telegram fixtures, every build the
      catalog declares among them. A provenance rule can't name a source the ledger doesn't allow.
    - Every index people find patch sources through records whether HushTelegram is listed there,
      when that was checked, or the dated submission.
    - Optional patchCounts records counts per declared package, separately from the feature union.
      An outOfScope reference can pin historical client research with the date its archive status
      was verified. An unknown archive date is null, never the verification date.
    - A source on a forge the audit can't read (not GitHub or GitLab) goes in elsewhere, with the
      packages and version an index showed for it and why it isn't used.

    scripts/audit-telegram-sources.ps1 refreshes the ledger against those indexes and the forges.
    validate-release-facts.ps1 names a census more than two weeks old in its summary and refuses a
    ledger that breaks these rules. Nothing in
    this file reads the network or any source's code.
#>

. (Join-Path $PSScriptRoot 'patch-target.ps1')

function Get-SourcePackages {
    # The packages the census covers: what the indexes and code search are read for, and what every
    # entry has to name one of. telegram.org's build, the store build and the beta share one codebase.
    return @('org.telegram.messenger', 'org.telegram.messenger.web', 'org.telegram.messenger.beta')
}

function Get-SourceRelatedPackages {
    # Packages an entry may name beside Telegram, because the same source patches them too: forks
    # built on Telegram's code. They aren't searched for here and their target versions aren't
    # recorded.
    return @('org.telegram.plus', 'uz.unnarsx.cherrygram')
}

function Get-SourceCensusMaxAgeDays {
    # A census older than this is named in the release summary (not refused). Telegram ships weekly
    # and so do the busier sources, so two weeks is one missed cycle, not two.
    return 14
}

function Get-SourceCompatibleLicenses {
    <#
        SPDX identifiers whose code can be combined into HushTelegram's GPL-3.0 work, as GitHub and
        GitLab report them. Anything else, NOASSERTION included, is treated as no licence at all.
    #>
    return @('GPL-3.0', 'GPL-3.0-only', 'GPL-3.0-or-later', 'GPL-2.0-or-later', 'LGPL-2.1-or-later',
        'LGPL-3.0', 'LGPL-3.0-only', 'LGPL-3.0-or-later', 'MIT', 'Apache-2.0', 'BSD-2-Clause',
        'BSD-3-Clause', 'ISC', 'MPL-2.0', 'Unlicense', '0BSD', 'CC0-1.0')
}

function Get-SourceDispositions {
    # adopted: HushTelegram ships code from it. candidate: licensed so a port could happen, after
    # the adopted gates. behavior-only: no code is taken, ever. rejected: licensed, nothing to take.
    return @('adopted', 'candidate', 'behavior-only', 'rejected')
}

function Get-SourceKinds {
    return @('morphe-patches', 'revanced-patches', 'xposed-module', 'apk-distribution', 'source-archive', 'readme-only')
}

function Get-SourceIndexIds {
    # The indexes the audit knows how to read. A new one needs its reader in the audit first.
    return @('morphe-directory', 'awesome-morphe', 'morphe-patch-tracker', 'jman-bundles', 'morphe-archive')
}

function Get-SourceLedgerPath {
    param([Parameter(Mandatory = $true)][string]$Root)
    return Join-Path (Join-Path $Root 'sources') 'telegram-sources.json'
}

function Read-SourceLedger {
    param([Parameter(Mandatory = $true)][string]$Path)
    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "The Telegram source ledger is missing: $Path"
    }
    try {
        return [System.IO.File]::ReadAllText($Path) | ConvertFrom-Json
    } catch {
        throw "The Telegram source ledger is not JSON: $($_.Exception.Message)"
    }
}

function ConvertTo-SourceKey {
    <#
    .SYNOPSIS
        One spelling for a repository: host/owner/name in lower case, or $null when it isn't a
        GitHub or GitLab repository address.
    .DESCRIPTION
        The indexes spell the same repository several ways: ShuhaibNC and shuhaibnc, an API URL,
        a .git suffix, owner/name with no host. Two spellings of one repository must never count
        as two sources. A bare owner/name is read as GitHub's.
    #>
    param([string]$Repository)

    $text = "$Repository".Trim()
    if (-not $text) { return $null }
    $sourceHost = 'github.com'
    $path = $text
    if ($text -match '^(?i)https?://') {
        $uri = $null
        if (-not [Uri]::TryCreate($text, [UriKind]::Absolute, [ref]$uri)) { return $null }
        $sourceHost = $uri.Host.ToLowerInvariant() -replace '^www\.', ''
        $path = [Uri]::UnescapeDataString($uri.AbsolutePath)
        if ($sourceHost -eq 'api.github.com') {
            if ($path -notmatch '^/repos/') { return $null }
            $sourceHost = 'github.com'
            $path = $path.Substring(6)
        } elseif ($sourceHost -eq 'gitlab.com' -and $path -match '^/api/v4/projects/(.+)$') {
            $path = $Matches[1]
        }
    }
    $path = ($path.Trim('/') -replace '\.git$', '') -replace '/-/.*$', ''
    $segments = @($path -split '/' | Where-Object { $_ })
    if ($sourceHost -eq 'github.com') {
        if ($segments.Count -lt 2) { return $null }
        $segments = $segments[0..1]
    } elseif ($sourceHost -eq 'gitlab.com') {
        if ($segments.Count -lt 2) { return $null }
    } else {
        return $null
    }
    return ($sourceHost + '/' + ($segments -join '/')).ToLowerInvariant()
}

function ConvertTo-ElsewhereKey {
    <#
    .SYNOPSIS
        host/path in lower case for a repository on a forge the audit can't read, such as a
        Forgejo or Gitea server, or $null when it isn't an https address with a path.
    #>
    param([string]$Repository)

    $uri = $null
    if (-not [Uri]::TryCreate("$Repository".Trim(), [UriKind]::Absolute, [ref]$uri) -or $uri.Scheme -ne 'https') { return $null }
    $path = ([Uri]::UnescapeDataString($uri.AbsolutePath).Trim('/') -replace '\.git$', '').ToLowerInvariant()
    if (-not $path) { return $null }
    return ($uri.Host.ToLowerInvariant() -replace '^www\.', '') + '/' + $path
}

function Test-SourceDate {
    # A yyyy-MM-dd date, returned as a DateTime, or $null.
    param($Value)
    if ($Value -is [datetime]) { return $null }
    $parsed = [datetime]::MinValue
    if ([datetime]::TryParseExact("$Value", 'yyyy-MM-dd', [Globalization.CultureInfo]::InvariantCulture,
            [Globalization.DateTimeStyles]::None, [ref]$parsed)) {
        return $parsed
    }
    return $null
}

function Get-SourceToday {
    param([string]$Today)
    if ($Today) {
        $parsed = Test-SourceDate $Today
        if ($null -eq $parsed) { throw "-Today must be a yyyy-MM-dd date: $Today" }
        return $parsed
    }
    return [datetime]::UtcNow.Date
}

function Get-SourceProperty {
    # A property of a parsed JSON object, or $null when it isn't there. StrictMode-safe, and a
    # missing property reads the same in both editions.
    param($Object, [string]$Name)
    if ($null -eq $Object) { return $null }
    $property = $Object.PSObject.Properties[$Name]
    if ($null -eq $property) { return $null }
    return $property.Value
}

function Test-SourceHttpsUrl {
    param($Value, [string[]]$Hosts)
    $uri = $null
    if (-not [Uri]::TryCreate("$Value", [UriKind]::Absolute, [ref]$uri)) { return $false }
    if ($uri.Scheme -ne 'https') { return $false }
    if ($Hosts -and ($Hosts -notcontains $uri.Host.ToLowerInvariant())) { return $false }
    return $true
}

function Test-SourceLedger {
    <#
    .SYNOPSIS
        Every rule the ledger is held to, offline. Returns Valid and the Problems found.
    .DESCRIPTION
        NOTICE, provenance.json and patches-list.json are read from -Root: an adopted source is
        held to all three, and provenance.json is held to the ledger in turn.
    #>
    param(
        [Parameter(Mandatory = $true)]$Ledger,
        [Parameter(Mandatory = $true)][string]$Root,
        [string]$Today
    )

    $problems = New-Object System.Collections.Generic.List[string]
    $todayDate = Get-SourceToday $Today
    $packages = Get-SourcePackages
    $related = Get-SourceRelatedPackages
    $compatible = Get-SourceCompatibleLicenses
    $dispositions = Get-SourceDispositions
    $kinds = Get-SourceKinds

    function Add-DateProblem($Value, [string]$What) {
        $date = Test-SourceDate $Value
        if ($null -eq $date) {
            $problems.Add("$What is not a yyyy-MM-dd date: '$Value'.")
        } elseif ($date -gt $todayDate) {
            $problems.Add("$What is $($date.ToString('yyyy-MM-dd')), after today ($($todayDate.ToString('yyyy-MM-dd'))).")
        }
    }

    if ((Get-SourceProperty $Ledger 'schemaVersion') -ne 1) {
        $problems.Add("schemaVersion must be 1, not '$(Get-SourceProperty $Ledger 'schemaVersion')'.")
    }
    $census = Get-SourceProperty $Ledger 'census'
    if ($null -eq $census) {
        $problems.Add('The ledger has no census, so nothing says when the sources were last checked.')
    } else {
        Add-DateProblem (Get-SourceProperty $census 'checkedAt') 'census.checkedAt'
        foreach ($skipped in @(Get-SourceProperty $census 'skipped')) {
            if ($null -ne $skipped -and "$skipped" -notin @('gitlab-code-search')) {
                $problems.Add("census.skipped names '$skipped', which is not a part of the census that can be skipped.")
            }
        }
    }
    $self = Get-SourceProperty $Ledger 'self'
    $selfKey = ConvertTo-SourceKey (Get-SourceProperty $self 'repository')
    if (-not $selfKey -or $selfKey -notlike 'github.com/*') {
        $problems.Add('self.repository must name HushTelegram''s own GitHub repository.')
    }

    $official = Get-SourceProperty $Ledger 'officialBundle'
    if (-not (ConvertTo-SourceKey (Get-SourceProperty $official 'repository'))) {
        $problems.Add('officialBundle.repository must name the official Morphe patch bundle.')
    }
    foreach ($package in @(Get-SourceProperty $official 'packages')) {
        if ($null -ne $package -and $packages -notcontains "$package") {
            $problems.Add("officialBundle.packages names '$package', which is not a package the census covers.")
        }
    }

    # Indexes, and whether HushTelegram is on each.
    $indexIds = Get-SourceIndexIds
    $seenIndexes = @{}
    foreach ($index in @(Get-SourceProperty $Ledger 'indexes')) {
        if ($null -eq $index) { continue }
        $id = [string](Get-SourceProperty $index 'id')
        $label = "Index '$id'"
        if ($indexIds -notcontains $id) {
            $problems.Add("$label is not one the audit can read ($($indexIds -join ', ')).")
            continue
        }
        if ($seenIndexes.ContainsKey($id)) { $problems.Add("$label is listed twice.") }
        $seenIndexes[$id] = $true
        if (-not (Test-SourceHttpsUrl (Get-SourceProperty $index 'url'))) { $problems.Add("$label has no https url.") }
        $listing = Get-SourceProperty $index 'hushtelegram'
        $status = [string](Get-SourceProperty $listing 'status')
        switch -Exact ($status) {
            'listed' {
                if (-not (Test-SourceHttpsUrl (Get-SourceProperty $listing 'url'))) {
                    $problems.Add("$label says HushTelegram is listed but records no https listing url.")
                }
                Add-DateProblem (Get-SourceProperty $listing 'checked') "$label listing checked date"
            }
            'submitted' {
                if (-not (Test-SourceHttpsUrl (Get-SourceProperty $listing 'url'))) {
                    $problems.Add("$label says HushTelegram was submitted but records no https submission url.")
                }
                Add-DateProblem (Get-SourceProperty $listing 'submitted') "$label submission date"
            }
            'not-listed' {
                Add-DateProblem (Get-SourceProperty $listing 'checked') "$label listing checked date"
            }
            default {
                $problems.Add("$label records no HushTelegram listing: status must be listed, submitted or not-listed, not '$status'.")
            }
        }
    }
    foreach ($id in $indexIds) {
        if (-not $seenIndexes.ContainsKey($id)) { $problems.Add("The ledger has no record of index '$id'.") }
    }

    # Every repository once, whichever list it sits in.
    $keys = @{}
    function Add-Key([string]$Repository, [string]$Where) {
        $key = ConvertTo-SourceKey $Repository
        if (-not $key) {
            $problems.Add("$Where names '$Repository', which is not a GitHub or GitLab repository address.")
            return $null
        }
        if ($keys.ContainsKey($key)) {
            $problems.Add("$Where names $key, which $($keys[$key]) already names.")
        } else {
            $keys[$key] = $Where
        }
        return $key
    }
    if ($selfKey) { $keys[$selfKey] = 'self' }

    $entriesByKey = @{}
    # Recorded forks and mirrors carry their entry's code, so they carry its disposition too.
    $copiesByKey = @{}
    $ids = @{}
    $entries = @(Get-SourceProperty $Ledger 'entries' | Where-Object { $null -ne $_ })
    if ($entries.Count -eq 0) { $problems.Add('The ledger has no entries.') }
    foreach ($entry in $entries) {
        $id = [string](Get-SourceProperty $entry 'id')
        $label = "Entry '$id'"
        if ($id -notmatch '^[a-z0-9][a-z0-9-]*$') { $problems.Add("$label needs an id of lower-case letters, digits and dashes.") }
        if ($ids.ContainsKey($id)) { $problems.Add("$label is listed twice.") }
        $ids[$id] = $true
        $repository = [string](Get-SourceProperty $entry 'repository')
        $key = Add-Key $repository $label
        if ($key) { $entriesByKey[$key] = $entry }
        if (-not (Test-SourceHttpsUrl $repository @('github.com', 'gitlab.com'))) {
            $problems.Add("$label repository must be an https GitHub or GitLab address.")
        }
        if ([string]::IsNullOrWhiteSpace([string](Get-SourceProperty $entry 'lineage'))) {
            $problems.Add("$label names no lineage, so its copies can't be told from independent work.")
        }
        $upstream = Get-SourceProperty $entry 'upstream'
        if ($null -ne $upstream -and -not (ConvertTo-SourceKey $upstream)) {
            $problems.Add("$label upstream '$upstream' is not a repository address.")
        }
        $kind = [string](Get-SourceProperty $entry 'kind')
        if ($kinds -notcontains $kind) { $problems.Add("$label kind '$kind' is not one of $($kinds -join ', ').") }

        $entryPackages = @(Get-SourceProperty $entry 'packages' | Where-Object { $null -ne $_ } | ForEach-Object { "$_" })
        if (@($entryPackages | Where-Object { $packages -contains $_ }).Count -eq 0) {
            $problems.Add("$label names no Telegram package. A source for a fork alone belongs in outOfScope.")
        }
        foreach ($package in $entryPackages) {
            if ($packages -notcontains $package -and $related -notcontains $package) {
                $problems.Add("$label names '$package', which is neither Telegram nor a fork this ledger allows beside it.")
            }
        }
        $targets = Get-SourceProperty $entry 'targetVersions'
        # Only the census packages' builds: a fork's aren't recorded.
        foreach ($package in @($entryPackages | Where-Object { $packages -contains $_ })) {
            $declared = Get-SourceProperty $targets $package
            if ($null -eq $targets -or $null -eq $targets.PSObject.Properties[$package]) {
                $problems.Add("$label records no declared target versions for $package (an empty list says it declares none).")
            } else {
                foreach ($version in @($declared | Where-Object { $null -ne $_ })) {
                    if ("$version" -notmatch '^\d+(\.\d+)+$') { $problems.Add("$label declares '$version' for $package, which is not a version.") }
                }
            }
        }
        if (@(Get-SourceProperty $entry 'features' | Where-Object { -not [string]::IsNullOrWhiteSpace("$_") }).Count -eq 0) {
            $problems.Add("$label names no features.")
        }
        if ($null -ne $entry.PSObject.Properties['patchCounts']) {
            # Keep the JSON container type. The general property helper enumerates arrays.
            $counts = $entry.PSObject.Properties['patchCounts'].Value
            if ($null -eq $counts -or $counts -isnot [pscustomobject]) {
                $problems.Add("$label patchCounts must be an object of per-package counts.")
            } else {
                foreach ($package in $entryPackages) {
                    if ($null -eq $counts.PSObject.Properties[$package]) {
                        $problems.Add("$label patchCounts records no count for $package.")
                    }
                }
                foreach ($count in $counts.PSObject.Properties) {
                    if ($entryPackages -notcontains $count.Name) {
                        $problems.Add("$label patchCounts names undeclared package '$($count.Name)'.")
                    }
                    if (($count.Value -isnot [int] -and $count.Value -isnot [long]) -or $count.Value -lt 1) {
                        $problems.Add("$label patchCounts for $($count.Name) must be a positive integer.")
                    }
                }
            }
        }

        $branches = @(Get-SourceProperty $entry 'branches' | Where-Object { $null -ne $_ })
        if ($branches.Count -eq 0) { $problems.Add("$label pins no branch.") }
        $branchNames = @{}
        foreach ($branch in $branches) {
            $name = [string](Get-SourceProperty $branch 'name')
            if (-not $name) { $problems.Add("$label has a branch with no name.") }
            elseif ($branchNames.ContainsKey($name)) { $problems.Add("$label pins branch '$name' twice.") }
            $branchNames[$name] = $true
            if ([string](Get-SourceProperty $branch 'commit') -notmatch '^[0-9a-f]{40}$') {
                $problems.Add("$label branch '$name' has no pinned commit (40 hex characters).")
            }
        }
        foreach ($path in @(Get-SourceProperty $entry 'watchPaths')) {
            if ($null -ne $path -and ("$path" -match '^[/\\]' -or "$path" -match '\.\.' -or [string]::IsNullOrWhiteSpace("$path"))) {
                $problems.Add("$label watch path '$path' must be a path inside the repository.")
            }
        }

        $license = Get-SourceProperty $entry 'license'
        $spdx = $null
        if ($null -ne $license) {
            $spdx = [string](Get-SourceProperty $license 'spdx')
            if (-not $spdx) { $problems.Add("$label has a licence with no SPDX identifier.") }
            if (-not (Test-SourceHttpsUrl (Get-SourceProperty $license 'url'))) { $problems.Add("$label licence has no https url.") }
            if ([string](Get-SourceProperty $license 'sha256') -notmatch '^[0-9a-f]{64}$') {
                $problems.Add("$label licence has no sha256 of its text.")
            }
        }
        $contamination = Get-SourceProperty $entry 'contaminatedBy'
        if ($null -ne $contamination) {
            if (-not (ConvertTo-SourceKey (Get-SourceProperty $contamination 'source'))) {
                $problems.Add("$label contaminatedBy names no source repository.")
            }
            if (-not (Test-SourceHttpsUrl (Get-SourceProperty $contamination 'evidence'))) {
                $problems.Add("$label contaminatedBy has no https evidence link.")
            }
        }
        $disposition = [string](Get-SourceProperty $entry 'disposition')
        if ($dispositions -notcontains $disposition) {
            $problems.Add("$label disposition '$disposition' is not one of $($dispositions -join ', ').")
        }
        $licensed = $null -ne $license -and $compatible -contains $spdx
        if ($null -eq $license -and $disposition -ne 'behavior-only') {
            $problems.Add("$label has no licence, so it is behavior-only, not $disposition.")
        } elseif ($null -ne $license -and -not $licensed -and $disposition -ne 'behavior-only') {
            $problems.Add("$label is licensed $spdx, which can't be combined with GPL-3.0, so it is behavior-only, not $disposition.")
        }
        if ($null -ne $contamination -and $disposition -ne 'behavior-only') {
            $problems.Add("$label carries code from $(Get-SourceProperty $contamination 'source'), so it is behavior-only, not $disposition.")
        }
        if ([string]::IsNullOrWhiteSpace([string](Get-SourceProperty $entry 'reason'))) {
            $problems.Add("$label gives no reason for its disposition.")
        }
        if ((Get-SourceProperty $entry 'archived') -isnot [bool]) { $problems.Add("$label must say whether it is archived.") }
        foreach ($fork in @(Get-SourceProperty $entry 'forks')) {
            if ($null -ne $fork -and "$fork" -notmatch '^[A-Za-z0-9_.-]+(/[A-Za-z0-9_.-]+)+$') {
                $problems.Add("$label fork '$fork' must be written owner/name.")
            } elseif ($null -ne $fork -and $key) {
                $copiesByKey["$(($key -split '/')[0])/$fork".ToLowerInvariant()] = [pscustomobject]@{ Entry = $entry; What = 'fork' }
            }
        }
        foreach ($hash in @(Get-SourceProperty $entry 'contentHashes')) {
            if ($null -ne $hash -and "$hash" -notmatch '^[0-9a-f]{40}$') { $problems.Add("$label content hash '$hash' is not a git blob id.") }
        }
        foreach ($mirror in @(Get-SourceProperty $entry 'mirrors' | Where-Object { $null -ne $_ })) {
            $mirrorRepository = [string](Get-SourceProperty $mirror 'repository')
            $mirrorKey = Add-Key $mirrorRepository "$label mirror"
            if ($mirrorKey) { $copiesByKey[$mirrorKey] = [pscustomobject]@{ Entry = $entry; What = 'mirror' } }
            if ([string]::IsNullOrWhiteSpace([string](Get-SourceProperty $mirror 'reason'))) {
                $problems.Add("$label mirror $mirrorRepository gives no reason it is a copy.")
            }
            foreach ($hash in @(Get-SourceProperty $mirror 'blobs')) {
                if ($null -ne $hash -and "$hash" -notmatch '^[0-9a-f]{40}$') { $problems.Add("$label mirror $mirrorRepository blob '$hash' is not a git blob id.") }
            }
        }
        Add-DateProblem (Get-SourceProperty $entry 'lastChecked') "$label lastChecked"

        $adopted = Get-SourceProperty $entry 'adopted'
        if ($disposition -ne 'adopted' -and $null -ne $adopted) {
            $problems.Add("$label records adoption evidence but is $disposition.")
        }
    }
    foreach ($item in @(Get-SourceProperty $Ledger 'outOfScope' | Where-Object { $null -ne $_ })) {
        $repository = [string](Get-SourceProperty $item 'repository')
        Add-Key $repository 'outOfScope' | Out-Null
        if ([string]::IsNullOrWhiteSpace([string](Get-SourceProperty $item 'reason'))) {
            $problems.Add("outOfScope $repository gives no reason.")
        }
        Add-DateProblem (Get-SourceProperty $item 'lastChecked') "outOfScope $repository lastChecked"
        if ($null -ne $item.PSObject.Properties['reference']) {
            $reference = $item.PSObject.Properties['reference'].Value
            $label = "outOfScope $repository reference"
            if ($null -eq $reference -or $reference -isnot [pscustomobject]) {
                $problems.Add("$label must be an object.")
                continue
            }
            foreach ($name in @('kind', 'branch', 'commit', 'verifiedAt')) {
                $property = $reference.PSObject.Properties[$name]
                if ($null -eq $property -or $property.Value -isnot [string]) {
                    $problems.Add("$label $name must be a string.")
                }
            }
            $referenceKind = [string](Get-SourceProperty $reference 'kind')
            if ($referenceKind -notin @('historical', 'maintained')) {
                $problems.Add("$label kind must be historical or maintained.")
            }
            if ([string]::IsNullOrWhiteSpace([string](Get-SourceProperty $reference 'branch')) -or
                    [string](Get-SourceProperty $reference 'commit') -notmatch '^[0-9a-f]{40}$') {
                $problems.Add("$label needs a branch and pinned commit (40 hex characters).")
            }
            $archiveProperty = $reference.PSObject.Properties['archived']
            $archived = Get-SourceProperty $reference 'archived'
            if ($null -eq $archiveProperty -or $archiveProperty.Value -isnot [bool]) {
                $problems.Add("$label must say whether it is archived.")
            }
            if ($archived -eq $true -and $referenceKind -ne 'historical') {
                $problems.Add("$label is archived, so its kind must be historical.")
            }
            $verifiedAt = Get-SourceProperty $reference 'verifiedAt'
            Add-DateProblem $verifiedAt "$label verifiedAt"
            $archiveDateProperty = $reference.PSObject.Properties['archivedAt']
            $archivedAt = Get-SourceProperty $reference 'archivedAt'
            if ($null -eq $archiveDateProperty) {
                $problems.Add("$label must record archivedAt as a date or null when unknown.")
            } elseif ($null -ne $archiveDateProperty.Value -and $archiveDateProperty.Value -isnot [string]) {
                $problems.Add("$label archivedAt must be a date string or null when unknown.")
            } elseif ($null -ne $archivedAt) {
                Add-DateProblem $archivedAt "$label archivedAt"
                if ($archived -ne $true) { $problems.Add("$label records archivedAt but is not archived.") }
                $archiveDate = Test-SourceDate $archivedAt
                $verificationDate = Test-SourceDate $verifiedAt
                if ($null -ne $archiveDate -and $null -ne $verificationDate -and $archiveDate -gt $verificationDate) {
                    $problems.Add("$label archivedAt is after verifiedAt.")
                }
            }
        }
    }
    # Sources on a forge the audit can't read. An index listing one is a finding until it's
    # recorded here, and again whenever the index shows a version other than the recorded one.
    $elsewhereKeys = @{}
    foreach ($item in @(Get-SourceProperty $Ledger 'elsewhere' | Where-Object { $null -ne $_ })) {
        $repository = [string](Get-SourceProperty $item 'repository')
        $label = "elsewhere $repository"
        $key = ConvertTo-ElsewhereKey $repository
        if (-not $key) {
            $problems.Add("$label is not an https repository address.")
            continue
        }
        if (ConvertTo-SourceKey $repository) { $problems.Add("$label is on GitHub or GitLab, so it belongs in entries or outOfScope.") }
        if ($elsewhereKeys.ContainsKey($key)) { $problems.Add("$label is listed twice.") }
        $elsewhereKeys[$key] = $true
        $listed = @(Get-SourceProperty $item 'packages' | Where-Object { $null -ne $_ })
        if ($listed.Count -eq 0) { $problems.Add("$label names no Telegram package.") }
        foreach ($package in $listed) {
            if ($packages -notcontains "$package") { $problems.Add("$label names '$package', which is not a package the census covers.") }
        }
        if ([string]::IsNullOrWhiteSpace([string](Get-SourceProperty $item 'version'))) {
            $problems.Add("$label records no version, so a new release would go unnoticed.")
        }
        if ([string]::IsNullOrWhiteSpace([string](Get-SourceProperty $item 'reason'))) { $problems.Add("$label gives no reason.") }
        Add-DateProblem (Get-SourceProperty $item 'lastChecked') "$label lastChecked"
    }

    # The adopted gates, and provenance.json held to the ledger.
    $adoptedEntries = @($entries | Where-Object { [string](Get-SourceProperty $_ 'disposition') -eq 'adopted' })
    $noticePath = Join-Path $Root 'NOTICE'
    $provenancePath = Join-Path $Root 'provenance.json'
    $catalogPath = Join-Path $Root 'patches-list.json'
    $notice = if (Test-Path -LiteralPath $noticePath -PathType Leaf) { [System.IO.File]::ReadAllText($noticePath) } else { $null }
    $rules = @()
    if (Test-Path -LiteralPath $provenancePath -PathType Leaf) {
        try {
            $rules = @(([System.IO.File]::ReadAllText($provenancePath) | ConvertFrom-Json).rules | Where-Object { $null -ne $_ })
        } catch {
            $problems.Add("provenance.json is not JSON: $($_.Exception.Message)")
        }
    } else {
        $problems.Add("provenance.json is missing, so the ledger can't be held to what HushTelegram ships.")
    }
    $declaredBuilds = @()
    if ($adoptedEntries.Count -gt 0) {
        try {
            $declaredBuilds = @(foreach ($target in @(Get-PatchTargets -PatchList (
                    [System.IO.File]::ReadAllText($catalogPath) | ConvertFrom-Json))) {
                foreach ($version in @($target.PackageVersions)) {
                    foreach ($code in @($target.PackageVersionCodes[$version])) { "$($target.PackageName) $version ($code)" }
                }
            })
        } catch {
            $problems.Add("The declared Telegram builds could not be read from patches-list.json: $($_.Exception.Message)")
        }
    }
    foreach ($entry in $adoptedEntries) {
        $label = "Adopted entry '$(Get-SourceProperty $entry 'id')'"
        $repository = [string](Get-SourceProperty $entry 'repository')
        $key = ConvertTo-SourceKey $repository
        $adopted = Get-SourceProperty $entry 'adopted'
        $commit = [string](Get-SourceProperty $adopted 'commit')
        if ($commit -notmatch '^[0-9a-f]{40}$') {
            $problems.Add("$label has no pinned commit its code was taken from (adopted.commit, 40 hex characters).")
        }
        $license = Get-SourceProperty $entry 'license'
        if ($null -eq $license -or (Get-SourceCompatibleLicenses) -notcontains [string](Get-SourceProperty $license 'spdx')) {
            $problems.Add("$label has no licence compatible with GPL-3.0.")
        }
        if ($null -eq $notice -or $notice.IndexOf($repository.TrimEnd('/'), [StringComparison]::OrdinalIgnoreCase) -lt 0) {
            $problems.Add("$label is not in NOTICE: $repository has to be named there.")
        }
        $rule = @($rules | Where-Object {
            [string](Get-SourceProperty $_ 'origin') -eq 'ported' -and
            (ConvertTo-SourceKey (Get-SourceProperty $_ 'upstream')) -eq $key -and
            [string](Get-SourceProperty $_ 'commit') -eq $commit })
        if ($rule.Count -eq 0) {
            $problems.Add("$label has no provenance rule: provenance.json needs a ported rule with upstream $repository and commit $commit.")
        }
        $fixtures = Get-SourceProperty $adopted 'fixtures'
        $builds = @(Get-SourceProperty $fixtures 'builds' | Where-Object { $null -ne $_ } | ForEach-Object { "$_" } | Sort-Object -Unique)
        $receipt = Get-SourceProperty $fixtures 'receipt'
        if (-not (Test-SourceHttpsUrl $receipt @('github.com')) -or "$receipt" -notmatch '/releases/download/v[^/]+/release-receipt-[^/]+\.json$') {
            $problems.Add("$label names no release receipt as fixture evidence (a github.com release-receipt-<version>.json).")
        }
        $unproved = @($declaredBuilds | Where-Object { $builds -notcontains $_ })
        if ($builds.Count -lt 2 -or $unproved.Count -gt 0) {
            $missing = if ($unproved.Count -gt 0) { $unproved -join ', ' } else { 'a second fixture' }
            $problems.Add("$label lacks two-fixture evidence: it names $(@($builds).Count) build(s) and is missing $missing.")
        }
    }
    foreach ($rule in $rules) {
        $origin = [string](Get-SourceProperty $rule 'origin')
        $upstreamKey = ConvertTo-SourceKey (Get-SourceProperty $rule 'upstream')
        if ($upstreamKey -and $entriesByKey.ContainsKey($upstreamKey)) {
            $entry = $entriesByKey[$upstreamKey]
            $disposition = [string](Get-SourceProperty $entry 'disposition')
            if ($origin -eq 'ported' -and $disposition -ne 'adopted') {
                $problems.Add(("provenance.json ports files from $(Get-SourceProperty $rule 'upstream'), which the ledger " +
                    "lists as $disposition, not adopted."))
            }
        } elseif ($upstreamKey -and $copiesByKey.ContainsKey($upstreamKey) -and $origin -eq 'ported') {
            # Only an entry is pinned, licensed and proved on two builds; its copies are none of those.
            $copy = $copiesByKey[$upstreamKey]
            $problems.Add(("provenance.json ports files from $(Get-SourceProperty $rule 'upstream'), which the ledger records " +
                "only as a $($copy.What) of $(Get-SourceProperty $copy.Entry 'repository') " +
                "($(Get-SourceProperty $copy.Entry 'disposition')). Port from an adopted entry."))
        }
        foreach ($via in @(Get-SourceProperty $rule 'via')) {
            $viaKey = ConvertTo-SourceKey $via
            $viaEntry = $null
            $through = ''
            if ($viaKey -and $entriesByKey.ContainsKey($viaKey)) {
                $viaEntry = $entriesByKey[$viaKey]
            } elseif ($viaKey -and $copiesByKey.ContainsKey($viaKey)) {
                $viaEntry = $copiesByKey[$viaKey].Entry
                $through = " as a $($copiesByKey[$viaKey].What) of $(Get-SourceProperty $viaEntry 'repository'),"
            }
            if ($null -ne $viaEntry) {
                $disposition = [string](Get-SourceProperty $viaEntry 'disposition')
                if ($disposition -notin @('adopted', 'candidate')) {
                    $problems.Add("provenance.json credits $via for shipped files, but the ledger lists it$through as $disposition.")
                }
            }
        }
    }

    return [pscustomobject]@{ Valid = ($problems.Count -eq 0); Problems = [string[]]$problems.ToArray() }
}

function Test-SourceCensus {
    <#
    .SYNOPSIS
        Whether the census is recent enough for a release: at most Get-SourceCensusMaxAgeDays old,
        and not dated in the future.
    #>
    param([Parameter(Mandatory = $true)]$Ledger, [string]$Today)

    $todayDate = Get-SourceToday $Today
    $checked = Test-SourceDate (Get-SourceProperty (Get-SourceProperty $Ledger 'census') 'checkedAt')
    $limit = Get-SourceCensusMaxAgeDays
    if ($null -eq $checked) {
        return [pscustomobject]@{ Valid = $false; AgeDays = $null; CheckedAt = $null
            Reason = 'the ledger records no census date' }
    }
    $age = [int]($todayDate - $checked).TotalDays
    $checkedText = $checked.ToString('yyyy-MM-dd')
    if ($age -lt 0) {
        return [pscustomobject]@{ Valid = $false; AgeDays = $age; CheckedAt = $checkedText
            Reason = "the census is dated $checkedText, after today" }
    }
    if ($age -gt $limit) {
        return [pscustomobject]@{ Valid = $false; AgeDays = $age; CheckedAt = $checkedText
            Reason = "the census is $age days old (checked $checkedText) and a release needs one from the last $limit days" }
    }
    return [pscustomobject]@{ Valid = $true; AgeDays = $age; CheckedAt = $checkedText; Reason = $null }
}

function Test-SourceListings {
    <#
    .SYNOPSIS
        Whether every index records HushTelegram as listed, or a dated submission to it.
    #>
    param([Parameter(Mandatory = $true)]$Ledger)
    $pending = @(Get-SourceProperty $Ledger 'indexes' | Where-Object { $null -ne $_ } | Where-Object {
        [string](Get-SourceProperty (Get-SourceProperty $_ 'hushtelegram') 'status') -notin @('listed', 'submitted') } |
        ForEach-Object { [string](Get-SourceProperty $_ 'name') })
    return [pscustomobject]@{ Valid = ($pending.Count -eq 0); Pending = [string[]]$pending }
}

function Test-SourceReleaseGate {
    <#
    .SYNOPSIS
        What a release is held to: a ledger that passes every rule, including a dated record of
        whether each index lists HushTelegram. A census older than two weeks is named in the
        summary rather than holding the release: the audit reads other people's projects, and a
        fix users are waiting for can't wait on a third-party page answering. An index that
        doesn't list it yet is named the same way: submitting is a request made in public on
        someone else's project, and a release can't wait on it.
    #>
    param([Parameter(Mandatory = $true)][string]$Root, [string]$Today)

    $path = Get-SourceLedgerPath -Root $Root
    try {
        $ledger = Read-SourceLedger -Path $path
    } catch {
        return [pscustomobject]@{ Valid = $false; Reason = $_.Exception.Message; Summary = $null }
    }
    $rules = Test-SourceLedger -Ledger $ledger -Root $Root -Today $Today
    if (-not $rules.Valid) {
        return [pscustomobject]@{ Valid = $false; Summary = $null
            Reason = "the Telegram source ledger breaks its rules: $(($rules.Problems | Select-Object -First 5) -join ' ')" }
    }
    $census = Test-SourceCensus -Ledger $ledger -Today $Today
    $staleCensus = (-not $census.Valid) -and ($null -ne $census.AgeDays) -and ($census.AgeDays -gt 0)
    if (-not $census.Valid -and -not $staleCensus) {
        return [pscustomobject]@{ Valid = $false; Summary = $null
            Reason = "$($census.Reason). Run scripts/audit-telegram-sources.ps1, settle what it reports, and commit the ledger it stamps." }
    }
    $censusText = "the Telegram source census is $($census.AgeDays) day(s) old ($($census.CheckedAt))"
    if ($staleCensus) {
        $censusText += ', past the two-week mark (run scripts/audit-telegram-sources.ps1, settle what it reports, and commit the ledger it stamps)'
    }
    $listings = Test-SourceListings -Ledger $ledger
    $entries = @(Get-SourceProperty $ledger 'entries' | Where-Object { $null -ne $_ })
    $lineages = @($entries | ForEach-Object { [string](Get-SourceProperty $_ 'lineage') } | Sort-Object -Unique)
    $indexes = if ($listings.Valid) { 'every index lists HushTelegram or has its submission' } else {
        'HushTelegram is not listed on ' + ($listings.Pending -join ', ') +
            ' yet and has no submission recorded there (submit it, then record the URL and date)'
    }
    return [pscustomobject]@{ Valid = $true; Reason = $null
        Summary = ("$censusText, " +
            "$($entries.Count) sources in $($lineages.Count) lineages, and $indexes") }
}

<#
.SYNOPSIS
    The release provenance receipt: how it is built, and what makes one valid.

.DESCRIPTION
    Dot-sourced by build-release-receipt.ps1 and validate-release-facts.ps1. A checksum on its
    own says a file has not changed since somebody hashed it. It cannot say which APK the patches
    were proved against, which commit built the bundle, which toolchain stamped it, or what the
    patches did to the Android manifest, and those are the facts that decide whether a local
    patch run is the one the release describes.

    Everything here is read back out of files rather than taken on trust: the APK hashes off the
    fixtures, the bundle hash and size off the .mpp, the patch verdicts out of the desktop CLI's
    own result report, and the manifest delta out of aapt2's reading of both APKs.

    The manifest delta is the part that needs a human. A patch that adds a permission or exports
    a component changes what the patched app can do and what other apps can reach, so every entry
    has to be reviewed in scripts/manifest-delta-allowlist.txt. From schema 4 the selected templates
    describe exact transformations, including an existing browser query that needs no duplicate.

    The SBOM :patches:releaseSbom writes beside the bundle says what the bundle carries: every
    library and the version it resolved to. The receipt records its hash, and the SBOM records the
    bundle's, so neither can be swapped for another build's without the pair coming apart.

    From schema 5 each target also records its native library alignment for 16 KB memory pages
    (native-alignment.ps1): the ELF load alignment of every library, zipalign -c -P 16 on both
    APKs, and whether anything patching did moved or changed a library. What Pinterest ships
    unaligned is a host finding; what repackaging broke stops the build.
#>

function Get-ReleaseReceiptSchemaVersion {
    <#
    .SYNOPSIS
        Bumped when the shape changes in a way a reader has to know about.
    .DESCRIPTION
        Validation refuses a receipt written to a different version rather than guessing which
        fields moved. A function rather than a variable because this file is dot-sourced into
        several scripts, and a script-scoped variable in a dot-sourced file belongs to whichever
        one sourced it. Resolve-ReceiptSchema reads the number out of this function's body at an
        older commit, so it stays a bare return.

        2 added sbom: the file name, SHA-256 and component count of the release SBOM.
        3 added each target's stock and patched binary minSdk, held to max(stock, 29) (28 before the Android 10 floor of 2026-10-10).
        4 added canonical stock/patched manifest facts and full declaration deltas, checked per target.
        5 added each target's native library alignment for 16 KB pages (native-alignment.ps1).
    #>
    return 5
}

function Resolve-ReceiptSchema {
    <#
    .SYNOPSIS
        The schema a receipt should be held to: the one its own commit's builder wrote.
    .DESCRIPTION
        A receipt describes a release that has shipped. One cut before schema 2 has no SBOM,
        one cut before schema 3 has no binary SDK facts, one before 4 has no compiled
        declaration attestation, and one before 5 has no native library alignment. Holding it
        to today's schema would
        refuse every later push from the checkout that cut it, which is the trap
        Resolve-ReceiptToolchain describes for the patcher pin. So the
        number is read out of scripts/release-receipt.ps1 at the receipt's commit. On a release
        push the receipt's commit is the commit being released, whose builder writes this
        checkout's schema, so nothing is relaxed for a new release.

        A commit with no receipt script this can read is held to this checkout's schema, and one
        whose script writes a newer schema than this checkout reads throws. Answers
        @{ Version; Note }, where Note is a line worth printing or $null.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Root,
        [string]$Commit
    )

    $current = Get-ReleaseReceiptSchemaVersion
    if ($Commit -notmatch '^[0-9a-f]{40}$') { return [pscustomobject]@{ Version = $current; Note = $null } }
    $script = (Invoke-RepoGit -Root $Root -Arguments @('show', "${Commit}:scripts/release-receipt.ps1")) -join "`n"
    $written = [regex]::Match($script, '(?s)function\s+Get-ReleaseReceiptSchemaVersion\b.*?#>\s*return\s+(\d+)\s*\}')
    if (-not $written.Success) { return [pscustomobject]@{ Version = $current; Note = $null } }
    $version = [int]$written.Groups[1].Value
    $short = $Commit.Substring(0, 8)
    if ($version -gt $current) {
        throw "Commit $short writes receipt schema $version, newer than the $current this checkout reads."
    }
    if ($version -eq $current) { return [pscustomobject]@{ Version = $version; Note = $null } }
    return [pscustomobject]@{
        Version = $version
        Note = ("the receipt is held to schema $version, which its own commit $short wrote, so " +
            $(if ($version -lt 2) { 'it names no SBOM, binary SDK or compiled declaration facts and those are not checked for its release' }
              elseif ($version -lt 3) { 'it names no binary SDK or compiled declaration facts and those are not checked for its release' }
              elseif ($version -lt 4) { 'it names no compiled declaration facts and those are not checked for its release' }
              else { 'it names no native library alignment and that is not checked for its release' }))
    }
}

function ConvertTo-UtcStamp {
    <#
    .SYNOPSIS
        A date read out of JSON, as yyyy-MM-ddTHH:mm:ssZ in either shell.
    .DESCRIPTION
        PowerShell 7's ConvertFrom-Json turns an ISO 8601 string into a DateTime and Windows
        PowerShell leaves it a string, so a date is compared in this one form.
    #>
    param($Value)
    if ($Value -is [datetime]) {
        return $Value.ToUniversalTime().ToString("yyyy-MM-dd'T'HH:mm:ss'Z'", [Globalization.CultureInfo]::InvariantCulture)
    }
    return [string]$Value
}

function Get-SbomSha256 {
    <#
    .SYNOPSIS
        The SHA-256 a CycloneDX component records for itself, in lower case, or $null.
    #>
    param($Component, [string]$Label)

    $recorded = @(@($Component.hashes) | Where-Object { $null -ne $_ -and "$($_.alg)" -eq 'SHA-256' })
    if ($recorded.Count -gt 1) { throw "$Label records two SHA-256 hashes." }
    if ($recorded.Count -eq 0) { return $null }
    $value = "$($recorded[0].content)".ToLowerInvariant()
    if ($value -notmatch '^[0-9a-f]{64}$') { throw "$Label records a SHA-256 that isn't one: $($recorded[0].content)" }
    return $value
}

function Read-ReleaseSbom {
    <#
    .SYNOPSIS
        The CycloneDX SBOM :patches:releaseSbom writes beside the bundle, read into what the receipt
        and the advisory gate need.
    .DESCRIPTION
        Answers @{ Path; Sha256; BundleName; BundleVersion; BundleSha256; Timestamp; Components;
        Libraries; Payloads }. Libraries are the components with a package URL, the ones OSV is
        asked about, and Payloads the extension payload files with their SHA-256.

        Held to the shape the task writes, and refused where it differs rather than read around.
        A library whose package URL isn't a Maven one naming its own group, name and version
        would be asked about under a name OSV answers {} for, which reads as no advisories. So
        would a library with no package URL at all, which only the modules built from this
        repository may be, marked hushpinterest:first-party.
    #>
    param([Parameter(Mandatory = $true)][string]$Path)

    $Path = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Path)
    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) { throw "There is no SBOM at $Path." }
    $name = Split-Path -Leaf $Path
    try {
        $document = [System.IO.File]::ReadAllText($Path) | ConvertFrom-Json
    } catch {
        throw "$name is not JSON: $($_.Exception.Message)"
    }
    if ("$($document.bomFormat)" -ne 'CycloneDX' -or "$($document.specVersion)" -ne '1.6') {
        throw "$name is not a CycloneDX 1.6 SBOM."
    }
    $subject = $document.metadata.component
    $subjectHash = if ($subject) { Get-SbomSha256 -Component $subject -Label "$name's bundle" } else { $null }
    if (-not $subject -or -not $subject.name -or -not $subject.version -or -not $subjectHash) {
        throw "$name does not name the bundle it describes, its version and its SHA-256."
    }

    $components = New-Object System.Collections.Generic.List[object]
    $refs = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::Ordinal)
    foreach ($component in @($document.components | Where-Object { $null -ne $_ })) {
        $ref = [string]$component.'bom-ref'
        if (-not $ref) { throw "$name lists a component with no bom-ref." }
        if (-not $refs.Add($ref)) { throw "$name lists $ref twice." }
        $entry = [pscustomobject]@{
            Ref        = $ref
            Type       = [string]$component.type
            Group      = [string]$component.group
            Name       = [string]$component.name
            Version    = [string]$component.version
            Purl       = [string]$component.purl
            FirstParty = @(@($component.properties) | Where-Object { $null -ne $_ -and "$($_.name)" -eq 'hushpinterest:first-party' }).Count -gt 0
            Sha256     = Get-SbomSha256 -Component $component -Label "$name's $ref"
        }
        switch ($entry.Type) {
            'library' {
                if ($entry.Purl) {
                    $purl = [regex]::Match($entry.Purl, '^pkg:maven/([^/@?#]+)/([^/@?#]+)@([^/@?#]+)$')
                    if (-not $purl.Success -or [Uri]::UnescapeDataString($purl.Groups[1].Value) -cne $entry.Group -or
                            [Uri]::UnescapeDataString($purl.Groups[2].Value) -cne $entry.Name -or
                            [Uri]::UnescapeDataString($purl.Groups[3].Value) -cne $entry.Version) {
                        throw ("$name lists $ref with the package URL $($entry.Purl), which doesn't name its own " +
                            'group, name and version, so OSV couldn''t be asked about it.')
                    }
                } elseif (-not $entry.FirstParty) {
                    throw "$name lists the library $ref with no package URL, so OSV couldn't be asked about it."
                }
            }
            'file' {
                if (-not $entry.Sha256) { throw "$name lists the file $ref with no SHA-256." }
            }
            default { throw "$name lists $ref as a $($entry.Type), which a release SBOM doesn't hold." }
        }
        $components.Add($entry)
    }
    if ($components.Count -eq 0) { throw "$name lists no component." }

    return [pscustomobject]@{
        Path          = $Path
        Sha256        = Get-Sha256Hex -Path $Path
        BundleName    = [string]$subject.name
        BundleVersion = [string]$subject.version
        BundleSha256  = $subjectHash
        Timestamp     = ConvertTo-UtcStamp $document.metadata.timestamp
        Components    = $components.ToArray()
        Libraries     = @($components | Where-Object { $_.Type -eq 'library' -and $_.Purl })
        Payloads      = @($components | Where-Object { $_.Type -eq 'file' })
    }
}

function Test-ReleaseSbom {
    <#
    .SYNOPSIS
        Whether an SBOM describes this bundle: @{ Valid; Reason }.
    .DESCRIPTION
        The bundle it names and that bundle's SHA-256, the version and pinned timestamp in the
        bundle's manifest, and every extension payload the bundle carries with the SHA-256 of its
        bytes. An SBOM left beside a newer build fails on the hash, and one dated from the clock
        rather than from the pinned stamp fails on the timestamp. -BundleName is the name the
        bundle is published under, since a downloaded copy has a temporary one.
    #>
    param(
        [Parameter(Mandatory = $true)]$Sbom,
        [Parameter(Mandatory = $true)][string]$BundlePath,
        [Parameter(Mandatory = $true)][string]$BundleName
    )

    function Fail { param([string]$Reason) return [pscustomobject]@{ Valid = $false; Reason = $Reason } }

    $sbomName = Split-Path -Leaf $Sbom.Path
    if ($Sbom.BundleName -cne $BundleName) { return Fail "$sbomName describes $($Sbom.BundleName), not $BundleName." }
    $BundlePath = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($BundlePath)
    $bundleHash = (Get-Sha256Hex -Path $BundlePath).ToLowerInvariant()
    if ($Sbom.BundleSha256 -ne $bundleHash) {
        return Fail ("$sbomName describes a $BundleName that hashes to $($Sbom.BundleSha256), and the bundle " +
            "hashes to $bundleHash. It was written for another build.")
    }
    $manifest = Get-BundleManifestFacts -BundlePath $BundlePath
    if ($Sbom.BundleVersion -ne $manifest.version) {
        return Fail "$sbomName says $BundleName is version $($Sbom.BundleVersion); its manifest says $($manifest.version)."
    }
    $stamp = [DateTimeOffset]::FromUnixTimeMilliseconds($manifest.timestamp).UtcDateTime.ToString(
        "yyyy-MM-dd'T'HH:mm:ss'Z'", [Globalization.CultureInfo]::InvariantCulture)
    if ($Sbom.Timestamp -ne $stamp) {
        return Fail ("$sbomName is dated $($Sbom.Timestamp), and $BundleName is stamped $stamp. The build " +
            'that pinned the bundle did not write it.')
    }

    $carried = [System.Collections.Generic.Dictionary[string, string]]::new([System.StringComparer]::Ordinal)
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($BundlePath)
    try {
        foreach ($entry in @($archive.Entries | Where-Object { $_.FullName -like 'extensions/*.mpe' })) {
            $stream = $entry.Open()
            $sha = [System.Security.Cryptography.SHA256]::Create()
            try {
                $carried[$entry.FullName] = ($sha.ComputeHash($stream) | ForEach-Object { '{0:x2}' -f $_ }) -join ''
            } finally {
                $sha.Dispose()
                $stream.Dispose()
            }
        }
    } finally {
        $archive.Dispose()
    }
    $described = [System.Collections.Generic.Dictionary[string, string]]::new([System.StringComparer]::Ordinal)
    foreach ($payload in @($Sbom.Payloads)) { $described[$payload.Ref] = $payload.Sha256 }
    foreach ($payload in @($carried.Keys | Sort-Object)) {
        if (-not $described.ContainsKey($payload)) { return Fail "$BundleName carries $payload, which $sbomName doesn't describe." }
        if ($described[$payload] -ne $carried[$payload]) {
            return Fail "$sbomName describes $payload hashing to $($described[$payload]); the one $BundleName carries hashes to $($carried[$payload])."
        }
    }
    foreach ($payload in @($described.Keys | Sort-Object)) {
        if (-not $carried.ContainsKey($payload)) { return Fail "$sbomName describes $payload, which $BundleName doesn't carry." }
    }
    return [pscustomobject]@{ Valid = $true; Reason = $null }
}

function Get-Sha256Hex {
    <#
    .SYNOPSIS
        A file's SHA-256 in upper-case hex, which is the form the release notes use.
    #>
    param([Parameter(Mandatory = $true)][string]$Path)

    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "Cannot hash a file that is not there: $Path"
    }
    return (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToUpperInvariant()
}

function Get-BundleManifestFacts {
    <#
    .SYNOPSIS
        Version, timestamp and patcher stamp out of a bundle's META-INF/MANIFEST.MF.
    .DESCRIPTION
        patches/build.gradle.kts pins the timestamp to the time of the commit it builds, in
        milliseconds, and to 0 when the tree had uncommitted changes as the build started. That's
        what makes a published hash reproducible from a tag. Read back here so a receipt cannot
        describe a bundle that was built from something other than the commit it names.
    #>
    param([Parameter(Mandatory = $true)][string]$BundlePath)

    # ZipFile reads a relative path against the process directory, not PowerShell's location.
    $BundlePath = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($BundlePath)
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $text = $null
    $archive = [System.IO.Compression.ZipFile]::OpenRead($BundlePath)
    try {
        $entry = $archive.Entries | Where-Object { $_.FullName -eq 'META-INF/MANIFEST.MF' }
        if (-not $entry) { throw "The bundle has no META-INF/MANIFEST.MF: $BundlePath" }
        $reader = New-Object System.IO.StreamReader($entry.Open())
        try { $text = $reader.ReadToEnd() } finally { $reader.Dispose() }
    } finally { $archive.Dispose() }

    # Manifest lines wrap at 72 characters with a leading space on the continuation.
    $text = $text -replace "\r?\n ", ''
    $timestamp = [regex]::Match($text, '(?m)^Timestamp:\s*(\d+)\s*$')
    $version = [regex]::Match($text, '(?m)^Version:\s*(\S+)\s*$')
    $patcher = [regex]::Match($text, '(?m)^Patcher-Version:\s*(\S+)\s*$')
    if (-not $timestamp.Success) { throw "The bundle manifest has no Timestamp: $BundlePath" }
    if (-not $version.Success) { throw "The bundle manifest has no Version: $BundlePath" }
    if (-not $patcher.Success) { throw "The bundle manifest has no Patcher-Version: $BundlePath" }

    return [pscustomobject]@{
        version        = $version.Groups[1].Value
        timestamp      = [long]$timestamp.Groups[1].Value
        patcherVersion = $patcher.Groups[1].Value
    }
}

function Resolve-Aapt2 {
    <#
    .SYNOPSIS
        The aapt2 that reads a binary AndroidManifest.xml, or a throw saying where to get one.
    .DESCRIPTION
        Taken in order from -Explicit, HUSHPINTEREST_AAPT2, and the newest build-tools directory of
        the SDK named in local.properties or ANDROID_HOME. Newest by version number, not by text:
        sorting build-tools as strings puts 9.0.0 above 37.0.0.
    #>
    param([string]$Explicit, [string]$Root)

    if ($Explicit) {
        if (-not (Test-Path -LiteralPath $Explicit -PathType Leaf)) {
            throw "No aapt2 at the path given: $Explicit"
        }
        return $Explicit
    }
    if ($env:HUSHPINTEREST_AAPT2 -and (Test-Path -LiteralPath $env:HUSHPINTEREST_AAPT2 -PathType Leaf)) {
        return $env:HUSHPINTEREST_AAPT2
    }

    $sdk = $env:ANDROID_HOME
    $localProperties = if ($Root) { Join-Path $Root 'local.properties' } else { $null }
    if ($localProperties -and (Test-Path -LiteralPath $localProperties -PathType Leaf)) {
        $line = @(Get-Content -LiteralPath $localProperties |
            Where-Object { $_ -match '^\s*sdk\.dir\s*=' }) | Select-Object -First 1
        if ($line) { $sdk = ($line -replace '^\s*sdk\.dir\s*=\s*', '') -replace '\\\\', '\' }
    }
    if (-not $sdk) { throw 'No Android SDK: set ANDROID_HOME, sdk.dir or HUSHPINTEREST_AAPT2.' }

    $buildTools = Join-Path $sdk 'build-tools'
    if (-not (Test-Path -LiteralPath $buildTools -PathType Container)) {
        throw "The SDK has no build-tools directory: $buildTools"
    }
    $candidate = Get-ChildItem -LiteralPath $buildTools -Directory |
        Where-Object { $_.Name -match '^\d+\.\d+\.\d+$' } |
        Sort-Object { [version]$_.Name } -Descending |
        Select-Object -First 1
    if (-not $candidate) { throw "No versioned build-tools under $buildTools." }

    $aapt2 = Join-Path $candidate.FullName 'aapt2.exe'
    if (-not (Test-Path -LiteralPath $aapt2 -PathType Leaf)) {
        $aapt2 = Join-Path $candidate.FullName 'aapt2'
    }
    if (-not (Test-Path -LiteralPath $aapt2 -PathType Leaf)) {
        throw "build-tools $($candidate.Name) carries no aapt2."
    }
    return $aapt2
}

function ConvertFrom-XmlTreeValue {
    <#
    .SYNOPSIS
        The value of one aapt2 xmltree attribute, without its decoration.
    .DESCRIPTION
        aapt2 prints a string as `="text" (Raw: "text")` and everything else bare. The quoted
        half is taken when it is there, because the raw half repeats it and an attribute whose
        value contains a quote would otherwise be cut at the wrong place.
    #>
    param([string]$Text)

    if ($null -eq $Text) { return $null }
    $value = $Text.Trim()
    $rawAt = $value.IndexOf(' (Raw: ')
    if ($rawAt -ge 0) { $value = $value.Substring(0, $rawAt).Trim() }
    if ($value.Length -ge 2 -and $value.StartsWith('"') -and $value.EndsWith('"')) {
        return $value.Substring(1, $value.Length - 2)
    }
    return $value
}

function Get-ApkManifestFacts {
    <#
    .SYNOPSIS
        Identity, SDK, permissions and canonical compiled declarations, read off an APK.
    .DESCRIPTION
        Components count as exported only when the manifest says so. Every target this project
        patches is above API 31, where an intent filter without an explicit android:exported is
        refused at install time, so there is no implicit case left to infer.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Apk,
        [Parameter(Mandatory = $true)][string]$Aapt2
    )

    if (-not (Test-Path -LiteralPath $Apk -PathType Leaf)) { throw "APK not found: $Apk" }

    $dump = @(& $Aapt2 dump xmltree --file AndroidManifest.xml $Apk 2>&1)
    if ($LASTEXITCODE -ne 0) {
        throw "aapt2 could not read the manifest of ${Apk}: $($dump -join ' ')"
    }
    return ConvertFrom-ManifestXmlTree -Lines $dump -Source (Split-Path -Leaf $Apk)
}

function ConvertTo-ManifestDeclaration {
    <# Canonical JSON retains attributes, child declarations and duplicate children, but not XML order. #>
    param([Parameter(Mandatory = $true)]$Node, [string]$Owner, [string[]]$SkipChildTags = @())

    $attributes = [ordered]@{}
    $keys = [string[]]@(if ($Node.attributes -is [System.Collections.IDictionary]) { $Node.attributes.Keys }
        else { foreach ($property in $Node.attributes.PSObject.Properties) { $property.Name } })
    [Array]::Sort($keys, [StringComparer]::Ordinal)
    foreach ($key in $keys) { $attributes[$key] = [string]$Node.attributes.$key }
    $children = [string[]]@(@($Node.children) | Where-Object { $null -ne $_ -and $SkipChildTags -cnotcontains $_.tag } |
        ForEach-Object { ConvertTo-ManifestDeclaration -Node $_ })
    [Array]::Sort($children, [StringComparer]::Ordinal)
    $json = '{"tag":' + (ConvertTo-Json -InputObject ([string]$Node.tag) -Compress) +
        ',"attributes":' + (ConvertTo-Json -InputObject $attributes -Compress) +
        ',"children":[' + ($children -join ',') + ']}'
    if ($Owner) { return '{"owner":' + (ConvertTo-Json -InputObject $Owner -Compress) + ',"declaration":' + $json + '}' }
    return $json
}

function ConvertFrom-ManifestXmlTree {
    <#
    .SYNOPSIS
        The same reading, from lines already in hand, so the parser can be tested without an APK.
    #>
    param([string[]]$Lines, [string]$Source)

    $roots = [System.Collections.Generic.List[object]]::new()
    $stack = [System.Collections.Generic.List[object]]::new()
    foreach ($raw in $Lines) {
        $line = [string]$raw
        $elementMatch = [regex]::Match($line, '^(\s*)E:\s*([A-Za-z0-9_\-]+)\s*\(line=')
        if ($elementMatch.Success) {
            $indent = $elementMatch.Groups[1].Length
            while ($stack.Count -gt 0 -and $stack[$stack.Count - 1].indent -ge $indent) { $stack.RemoveAt($stack.Count - 1) }
            $node = [pscustomobject]@{ tag = $elementMatch.Groups[2].Value; indent = $indent
                attributes = [System.Collections.Generic.SortedDictionary[string,string]]::new([StringComparer]::Ordinal)
                children = [System.Collections.Generic.List[object]]::new() }
            if ($stack.Count -gt 0) { $stack[$stack.Count - 1].children.Add($node) } else { $roots.Add($node) }
            $stack.Add($node)
            continue
        }
        $attributeMatch = [regex]::Match($line,
            '^(\s*)A:\s*([^\s(=]+)(?:\(0x[0-9a-fA-F]+\))?=(.*)$')
        if (-not $attributeMatch.Success) { continue }
        # Attributes can return to an ancestor after a child in synthetic dumps too.
        $indent = $attributeMatch.Groups[1].Length
        while ($stack.Count -gt 0 -and $stack[$stack.Count - 1].indent -ge $indent) { $stack.RemoveAt($stack.Count - 1) }
        if ($stack.Count -eq 0) { throw "An attribute has no element in the manifest of $Source." }
        $name = $attributeMatch.Groups[2].Value -creplace '^http://schemas\.android\.com/apk/res/android:', 'android:'
        $attributes = $stack[$stack.Count - 1].attributes
        if ($attributes.ContainsKey($name)) { throw "Repeated attribute $name in the manifest of $Source." }
        $attributes.Add($name, (ConvertFrom-XmlTreeValue -Text $attributeMatch.Groups[3].Value))
    }
    $manifest = @($roots | Where-Object { $_.tag -ceq 'manifest' })
    if ($manifest.Count -ne 1) { throw "No unique manifest element in $Source." }
    $manifest = $manifest[0]
    $packageName = $manifest.attributes['package']
    if (-not $packageName) { throw "No package name in the manifest of $Source." }
    $sdk = @($manifest.children | Where-Object { $_.tag -ceq 'uses-sdk' })
    if ($sdk.Count -gt 1) { throw "More than one uses-sdk element in the manifest of $Source." }
    $minSdk = 1
    if ($sdk.Count -eq 1 -and $sdk[0].attributes.ContainsKey('android:minSdkVersion')) {
        $value = $sdk[0].attributes['android:minSdkVersion']
        $parsed = 0
        if ($value -notmatch '^\d+$' -or -not [int]::TryParse($value, [ref]$parsed) -or $parsed -lt 1) {
            throw "Invalid minSdkVersion in the manifest of ${Source}: $value"
        }
        $minSdk = $parsed
    }
    function Get-QualifiedName([string]$name) {
        if ($name.StartsWith('.')) { $name = $packageName + $name }
        elseif ($name -notmatch '\.') { $name = $packageName + '.' + $name }
        return $name
    }
    $componentElements = @('activity', 'activity-alias', 'service', 'receiver', 'provider')
    $components = [System.Collections.Generic.List[string]]::new()
    $metadata = [System.Collections.Generic.List[string]]::new()
    $queries = [System.Collections.Generic.List[string]]::new()
    $filters = [System.Collections.Generic.List[string]]::new()
    $exported = [System.Collections.Generic.List[string]]::new()
    foreach ($application in @($manifest.children | Where-Object { $_.tag -ceq 'application' })) {
        foreach ($component in @($application) + @($application.children | Where-Object { $componentElements -ccontains $_.tag })) {
            foreach ($key in @('android:name', 'android:targetActivity')) {
                if ($component.attributes.ContainsKey($key)) { $component.attributes[$key] = Get-QualifiedName $component.attributes[$key] }
            }
            $owner = if ($component.tag -ceq 'application') { 'application' }
                else { "$($component.tag):$($component.attributes['android:name'])" }
            $skip = @('meta-data', 'intent-filter')
            if ($component.tag -ceq 'application') { $skip += $componentElements }
            $components.Add((ConvertTo-ManifestDeclaration -Node $component -SkipChildTags $skip))
            foreach ($child in $component.children) {
                if ($child.tag -ceq 'meta-data') { $metadata.Add((ConvertTo-ManifestDeclaration -Node $child -Owner $owner)) }
                elseif ($child.tag -ceq 'intent-filter') { $filters.Add((ConvertTo-ManifestDeclaration -Node $child -Owner $owner)) }
            }
            if ($component.tag -cne 'application' -and $component.attributes['android:exported'] -ceq 'true') { $exported.Add($owner) }
        }
    }
    $block = 0
    foreach ($query in @($manifest.children | Where-Object { $_.tag -ceq 'queries' })) {
        $owner = "queries#$block"
        # A separate container entry preserves empty blocks and their attributes as well.
        $queries.Add((ConvertTo-ManifestDeclaration -Node $query -Owner $owner -SkipChildTags @($query.children.tag)))
        foreach ($child in $query.children) { $queries.Add((ConvertTo-ManifestDeclaration -Node $child -Owner $owner)) }
        $block++
    }
    return [pscustomobject]@{
        package     = $packageName
        versionName = $manifest.attributes['android:versionName']
        versionCode = $manifest.attributes['android:versionCode']
        minSdk      = $minSdk
        permissions = @($manifest.children | Where-Object { $_.tag -cin @('uses-permission', 'uses-permission-sdk-23') } |
            ForEach-Object { $_.attributes['android:name'] } | Where-Object { $_ } | Sort-Object -Unique -CaseSensitive)
        exported    = @($exported | Sort-Object -Unique -CaseSensitive)
        components  = @($components | Sort-Object -CaseSensitive)
        metadata    = @($metadata | Sort-Object -CaseSensitive)
        queries     = @($queries | Sort-Object -CaseSensitive)
        intentFilters = @($filters | Sort-Object -CaseSensitive)
    }
}

function Test-PatchedMinSdk {
    <#
    .SYNOPSIS
        The binary installation floor must be API 29 or the stock floor, whichever is higher.
    #>
    param($StockMinSdk, $PatchedMinSdk)

    foreach ($value in @($StockMinSdk, $PatchedMinSdk)) {
        if (($value -isnot [int] -and $value -isnot [long]) -or $value -lt 1 -or $value -gt [int]::MaxValue) {
            return [pscustomobject]@{ Valid = $false; Reason = 'The binary minSdk facts are missing or invalid.' }
        }
    }
    $expected = [Math]::Max([int]$StockMinSdk, 29)
    if ($PatchedMinSdk -ne $expected) {
        return [pscustomobject]@{ Valid = $false
            Reason = "The patched binary minSdk is $PatchedMinSdk; stock is $StockMinSdk, so it must be $expected (max(stock, 29))." }
    }
    return [pscustomobject]@{ Valid = $true; Reason = 'ok' }
}

function Get-ManifestExtractNativeLibs {
    <# android:extractNativeLibs off Get-ApkManifestFacts' application declaration: 'true', 'false' or 'unset'. #>
    param([Parameter(Mandatory = $true)]$Manifest)

    foreach ($declaration in @($Manifest.components)) {
        $parsed = "$declaration" | ConvertFrom-Json
        if ($parsed.tag -cne 'application') { continue }
        $property = $parsed.attributes.PSObject.Properties['android:extractNativeLibs']
        if ($null -eq $property) { return 'unset' }
        $value = "$($property.Value)".Trim()
        if ($value -cmatch '^(true|(\(type 0x12\))?0xffffffff|-1)$') { return 'true' }
        if ($value -cmatch '^(false|(\(type 0x12\))?0x0+|0)$') { return 'false' }
        return $value
    }
    return 'unset'
}

function Test-NativeAlignmentRecord {
    <#
    .SYNOPSIS
        Whether a recorded native library alignment (native-alignment.ps1) holds together and
        shows no damage from repackaging.
    .DESCRIPTION
        Answers @{ Valid; Reason }. The record is the builder's own measurement of the stock and
        patched APKs, so what can be held here is that zipalign ran on both, that the verdict is
        the one its findings give, that its counts agree, and that the extractNativeLibs it read
        is what the recorded manifest facts declare. Host findings pass: they describe libraries
        Pinterest ships, which this project doesn't rebuild.
    #>
    param([AllowNull()]$Record, $StockManifest, $PatchedManifest, [string]$Label = 'the target')

    function Fail { param([string]$Reason) return [pscustomobject]@{ Valid = $false; Reason = $Reason } }
    function Test-Count { param($Value) return ($Value -is [int] -or $Value -is [long]) -and $Value -ge 0 }

    if ($null -eq $Record) { return Fail "The receipt records no native library alignment for $Label." }
    if ($Record.schema -ne 1 -or $Record.pageSize -ne 16384) {
        return Fail "The native library alignment for $Label isn't schema 1 measured against 16384-byte pages."
    }
    foreach ($list in @('damage', 'hostFindings')) {
        $values = $Record.$list
        if ($values -isnot [array] -or @($values | Where-Object { $_ -isnot [string] -or [string]::IsNullOrWhiteSpace($_) }).Count -gt 0) {
            return Fail "The native library alignment for $Label records no valid $list list."
        }
    }
    if (@($Record.damage).Count -gt 0) {
        return Fail "Patching damaged the native libraries of ${Label}: $(@($Record.damage) -join '; ')"
    }
    $findings = @($Record.hostFindings).Count
    $verdict = if ($findings -gt 0) { 'host not 16 KB ready' } else { 'aligned' }
    if ($Record.verdict -cne $verdict) {
        return Fail "The native library alignment for $Label says '$($Record.verdict)', and its findings make it '$verdict'."
    }
    foreach ($side in @('stock', 'patched')) {
        if ($null -eq $Record.zipalign -or @('pass', 'fail') -cnotcontains [string]$Record.zipalign.$side) {
            return Fail "zipalign -c -P 16 4 didn't run on the $side APK of $Label."
        }
    }
    if ($Record.zipalign.patched -ceq 'fail' -and $Record.zipalign.stock -ceq 'pass') {
        return Fail "zipalign -c -P 16 4 fails on the patched APK of $Label and passes on the stock one."
    }
    if ($Record.zipalign.stock -ceq 'fail' -and $findings -eq 0) {
        return Fail "zipalign fails on the stock APK of $Label, and the alignment records no host finding for it."
    }
    $extract = $Record.extractNativeLibs
    if ($null -eq $extract -or [string]::IsNullOrWhiteSpace([string]$extract.stock) -or [string]$extract.stock -cne [string]$extract.patched) {
        return Fail "The native library alignment for $Label records extractNativeLibs '$($extract.stock)' stock and '$($extract.patched)' patched."
    }
    foreach ($pair in @(@('stock', $StockManifest), @('patched', $PatchedManifest))) {
        if ($null -ne $pair[1] -and (Get-ManifestExtractNativeLibs -Manifest $pair[1]) -cne [string]$extract.($pair[0])) {
            return Fail "The $($pair[0]) manifest facts of $Label declare another extractNativeLibs than the alignment read."
        }
    }
    foreach ($count in @('libraries', 'identical', 'sixtyFourBit', 'sixtyFourBitAligned')) {
        if (-not (Test-Count $Record.$count)) { return Fail "The native library alignment for $Label records no $count count." }
    }
    if ($Record.identical -ne $Record.libraries -or $Record.sixtyFourBit -gt $Record.libraries -or
        $Record.sixtyFourBitAligned -gt $Record.sixtyFourBit) {
        return Fail ("The native library counts for $Label don't add up: $($Record.identical) of $($Record.libraries) identical, " +
            "$($Record.sixtyFourBitAligned) of $($Record.sixtyFourBit) 64-bit libraries aligned.")
    }
    if ($Record.sixtyFourBitAligned -lt $Record.sixtyFourBit -and $findings -eq 0) {
        return Fail "$Label has 64-bit libraries under 16 KB alignment, and the alignment records no host finding for them."
    }
    # 'pending' until a 16 KB device has run the build. A pass names the device it ran on.
    if (@('pending', 'passed', 'failed') -cnotcontains [string]$Record.runtime) {
        return Fail "The native library alignment for $Label doesn't say whether it was checked on a 16 KB device."
    }
    if ($Record.runtime -ceq 'failed') { return Fail "$Label failed its check on a 16 KB device." }
    if ($Record.runtime -ceq 'passed' -and ($Record.runtimeDevice -isnot [string] -or [string]::IsNullOrWhiteSpace($Record.runtimeDevice))) {
        return Fail "The native library alignment for $Label says it passed on a 16 KB device without naming the device."
    }
    return [pscustomobject]@{ Valid = $true; Reason = 'ok' }
}

function Get-ManifestDelta {
    <#
    .SYNOPSIS
        What patching did to the compiled manifest. Canonical declarations retain multiplicity.
    #>
    param([Parameter(Mandatory = $true)]$Stock, [Parameter(Mandatory = $true)]$Patched)

    return [pscustomobject]@{
        permissionsAdded          = @(Compare-Sets -Left $Patched.permissions -Right $Stock.permissions)
        permissionsRemoved        = @(Compare-Sets -Left $Stock.permissions -Right $Patched.permissions)
        exportedComponentsAdded   = @(Compare-Sets -Left $Patched.exported -Right $Stock.exported)
        exportedComponentsRemoved = @(Compare-Sets -Left $Stock.exported -Right $Patched.exported)
        componentsAdded           = @(Compare-Sets -Left $Patched.components -Right $Stock.components -PreserveDuplicates)
        componentsRemoved         = @(Compare-Sets -Left $Stock.components -Right $Patched.components -PreserveDuplicates)
        metadataAdded             = @(Compare-Sets -Left $Patched.metadata -Right $Stock.metadata -PreserveDuplicates)
        metadataRemoved           = @(Compare-Sets -Left $Stock.metadata -Right $Patched.metadata -PreserveDuplicates)
        queriesAdded              = @(Compare-Sets -Left $Patched.queries -Right $Stock.queries -PreserveDuplicates)
        queriesRemoved            = @(Compare-Sets -Left $Stock.queries -Right $Patched.queries -PreserveDuplicates)
        intentFiltersAdded        = @(Compare-Sets -Left $Patched.intentFilters -Right $Stock.intentFilters -PreserveDuplicates)
        intentFiltersRemoved      = @(Compare-Sets -Left $Stock.intentFilters -Right $Patched.intentFilters -PreserveDuplicates)
    }
}

function Compare-Sets {
    <#
    .SYNOPSIS
        Everything in Left that Right does not have, sorted.
    #>
    param([string[]]$Left, [string[]]$Right, [switch]$PreserveDuplicates)
    if ($PreserveDuplicates) {
        $counts = [System.Collections.Generic.Dictionary[string,int]]::new([StringComparer]::Ordinal)
        foreach ($value in @($Right)) { if ($null -ne $value) { $counts[$value] = $counts[$value] + 1 } }
        $difference = [System.Collections.Generic.List[string]]::new()
        foreach ($value in @($Left)) {
            if ($null -eq $value) { continue }
            if ($counts[$value] -gt 0) { $counts[$value]-- } else { $difference.Add($value) }
        }
        $sorted = $difference.ToArray()
        [Array]::Sort($sorted, [StringComparer]::Ordinal)
        return $sorted
    }
    $other = [System.Collections.Generic.HashSet[string]]::new(
        [string[]]@($Right), [System.StringComparer]::Ordinal)
    return @(@($Left) | Where-Object { -not $other.Contains($_) } | Sort-Object -Unique -CaseSensitive)
}

function ConvertTo-ManifestDeltaEntries {
    <#
    .SYNOPSIS
        One delta as the flat `kind value` lines the allowlist is written in.
    #>
    param([Parameter(Mandatory = $true)]$Delta, [int]$SchemaVersion = (Get-ReleaseReceiptSchemaVersion))

    $entries = New-Object System.Collections.Generic.List[string]
    foreach ($value in @($Delta.permissionsAdded)) { $entries.Add("permission-added $value") }
    foreach ($value in @($Delta.permissionsRemoved)) { $entries.Add("permission-removed $value") }
    foreach ($value in @($Delta.exportedComponentsAdded)) { $entries.Add("exported-added $value") }
    foreach ($value in @($Delta.exportedComponentsRemoved)) { $entries.Add("exported-removed $value") }
    if ($SchemaVersion -ge 4) {
        foreach ($pair in @(@('component', 'components'), @('metadata', 'metadata'), @('query', 'queries'), @('filter', 'intentFilters'))) {
            foreach ($value in @($Delta.($pair[1] + 'Added'))) { if ($null -ne $value) { $entries.Add("$($pair[0])-added $value") } }
            foreach ($value in @($Delta.($pair[1] + 'Removed'))) { if ($null -ne $value) { $entries.Add("$($pair[0])-removed $value") } }
        }
        return @($entries | Sort-Object -CaseSensitive)
    }
    return @($entries | Sort-Object -Unique -CaseSensitive)
}

function Read-ManifestDeltaAllowlist {
    <#
    .SYNOPSIS
        The reviewed manifest changes. Blank lines and # comments are ignored.
    #>
    param([Parameter(Mandatory = $true)][string]$Path, [AllowEmptyCollection()][string[]]$SelectedPatchNames)

    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "The manifest delta allowlist is missing: $Path"
    }
    $selection = @{}
    if ($PSBoundParameters.ContainsKey('SelectedPatchNames')) { $selection.SelectedPatchNames = $SelectedPatchNames }
    return ConvertFrom-ManifestDeltaAllowlist -Lines @(Get-Content -LiteralPath $Path) @selection
}

function ConvertFrom-ManifestDeltaAllowlist {
    <#
    .SYNOPSIS
        The reviewed manifest changes out of an allowlist's lines, wherever they were read from.
    .DESCRIPTION
        -Source says where, for a failure: " at <commit>" for one read out of git.
    #>
    param([AllowEmptyCollection()][string[]]$Lines = @(), [string]$Source = '', [AllowEmptyCollection()][string[]]$SelectedPatchNames)

    $entries = New-Object System.Collections.Generic.List[string]
    $section = $null
    foreach ($line in @($Lines)) {
        # A byte order mark is read as text when the lines come out of git rather than Get-Content.
        $text = ([string]$line).TrimStart([char]0xFEFF).Trim()
        if (-not $text -or $text.StartsWith('#')) { continue }
        if ($text -match '^\[([^\[\]]+)\]$') { $section = $Matches[1]; continue }
        if ($text -notmatch '^(permission-added|permission-removed|exported-added|exported-removed) \S+$' -and
            $text -notmatch '^(component|metadata|query|filter)-(added|removed) \{.*\}$') {
            throw "The manifest delta allowlist$Source has a line that is not `"<kind> <value>`": $text"
        }
        if ($text -match '^(component|metadata|query|filter)-(added|removed) (.*)$') {
            try { $null = $Matches[3] | ConvertFrom-Json -ErrorAction Stop } catch { throw "Invalid manifest JSON$Source`: $text" }
        }
        if ($section -and $PSBoundParameters.ContainsKey('SelectedPatchNames') -and $SelectedPatchNames -cnotcontains $section) { continue }
        $entries.Add($text)
    }
    # An allowlist with no entries comes back as $null, not an empty array: a PowerShell function
    # returning @() hands back nothing. Comma wrapping it would fix that and break every
    # `@(Read-ManifestDeltaAllowlist ...)` call site instead, which would then see one array
    # inside an array. Test-ReleaseReceipt drops the null on the way in.
    return @($entries | Sort-Object -Unique -CaseSensitive)
}

function Test-ManifestDelta {
    <#
    .SYNOPSIS
        Compare compiled facts with the exact resource edits the selected named families make.
    .DESCRIPTION
        Pass requested names plus named dependencies. The templates in the selected allowlist
        authorize only these transformations. Existing matching browser queries are retained,
        Analytics may change only its application metadata values and remove their resources, and
        Remove ad tracking permissions may drop only its three permissions and the application's
        ad services configuration property. Spoof signature for Google sign-in may add only its three
        application metadata entries, and only to a manifest that has none of them. GmsCore support adds
        the same three, moves every com.google.android.c2dm. name to the vendor its MicroG version
        option names, app.revanced or app.morphe, and adds a package query for each one's
        android.gms to the first query block. Download pins may add only its unexported share
        preview provider, under the package's own authority.
        Change package name may give the build a package of its own. Every permission asked for
        under the stock package then moves under the new one wherever a declaration names it, as
        does every provider authority under the stock package. The application and each activity
        or alias a launcher lists take the copy's name as their label.
        All other declarations, including duplicates and separate vendor query blocks, survive.
    #>
    param(
        [Parameter(Mandatory = $true)]$Stock,
        [Parameter(Mandatory = $true)]$Patched,
        [Parameter(Mandatory = $true)][AllowEmptyCollection()][string[]]$SelectedPatchNames,
        [AllowEmptyCollection()][string[]]$ApprovedManifestDelta = @()
    )
    function Fail([string]$reason) { return [pscustomobject]@{ Valid = $false; Reason = $reason; Delta = $null; Entries = @() } }
    function Node([string]$tag, $attributes, [object[]]$children = @()) {
        return [pscustomobject]@{ tag = $tag; attributes = $attributes; children = $children }
    }
    $fields = @('permissions', 'exported', 'components', 'metadata', 'queries', 'intentFilters')
    foreach ($facts in @($Stock, $Patched)) {
        foreach ($field in $fields) {
            $property = $facts.PSObject.Properties[$field]
            if ($null -eq $property -or $property.Value -isnot [array]) { return Fail "Missing compiled manifest facts: $field." }
            foreach ($entry in $property.Value) {
                if ($entry -isnot [string] -or [string]::IsNullOrWhiteSpace($entry)) { return Fail "Invalid compiled manifest fact: $field." }
                if ($field -cin @('permissions', 'exported')) { continue }
                try {
                    $parsed = $entry | ConvertFrom-Json -ErrorAction Stop
                    $declaration = if ($field -ceq 'components') { $parsed } else { $parsed.declaration }
                    if ($null -eq $declaration -or $declaration.tag -isnot [string] -or
                        $null -eq $declaration.attributes -or $declaration.children -isnot [array]) { throw 'Incomplete declaration.' }
                    $owner = if ($field -ceq 'components') { $null } else { [string]$parsed.owner }
                    if ($field -cne 'components' -and [string]::IsNullOrWhiteSpace($owner)) { throw 'Missing declaration owner.' }
                    if ((ConvertTo-ManifestDeclaration -Node $declaration -Owner $owner) -cne $entry) { throw 'Noncanonical declaration.' }
                } catch { return Fail "Invalid canonical compiled manifest fact in $field`: $($_.Exception.Message)" }
            }
        }
    }
    $selected = [System.Collections.Generic.HashSet[string]]::new([string[]]$SelectedPatchNames, [StringComparer]::Ordinal)
    $copy = $selected.Contains('Change package name')
    foreach ($field in @('package', 'versionName', 'versionCode')) {
        if ($copy -and $field -ceq 'package') { continue }
        if ([string]$Stock.$field -cne [string]$Patched.$field) { return Fail "The patched manifest changed $field." }
    }
    if ($copy -and ([string]$Patched.package -ceq [string]$Stock.package -or
            [string]$Patched.package -cnotmatch '\A[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+\z')) {
        return Fail "Change package name left the build as $($Patched.package), not a package of its own."
    }
    $settings = $selected.Contains('HushPinterest settings')
    $analytics = $selected.Contains('Disable analytics')
    $browser = $selected.Contains('Open links in your browser')
    $adTracking = $selected.Contains('Remove ad tracking permissions')
    $signature = $selected.Contains('Spoof signature for Google sign-in')
    $downloads = $selected.Contains('Download pins')
    $gmsCore = $selected.Contains('GmsCore support')
    if (($analytics -or $browser -or $adTracking -or $signature -or $downloads -or $gmsCore -or $copy) -and -not $settings) {
        return Fail 'The selection omits the HushPinterest settings dependency.'
    }
    if ($settings) {
        $floor = Test-PatchedMinSdk -StockMinSdk $Stock.minSdk -PatchedMinSdk $Patched.minSdk
        if (-not $floor.Valid) { return Fail $floor.Reason }
    } elseif ($Stock.minSdk -ne $Patched.minSdk) { return Fail 'A selection without settings changed the binary minimum SDK.' }

    $expected = @{}
    foreach ($field in $fields) {
        $expected[$field] = [System.Collections.Generic.List[string]]::new()
        foreach ($entry in $Stock.$field) { $expected[$field].Add($entry) }
    }
    $reviewed = [System.Collections.Generic.HashSet[string]]::new(
        [string[]]@($ApprovedManifestDelta | Where-Object { -not [string]::IsNullOrWhiteSpace($_) }), [StringComparer]::Ordinal)
    $policies = [System.Collections.Generic.List[string]]::new()
    if ($settings) {
        $alias = 'activity-alias:app.hushpinterest.extension.pinterest.settings.OpenSettings'
        $component = ConvertTo-ManifestDeclaration -Node (Node 'activity-alias' @{
            'android:name' = 'app.hushpinterest.extension.pinterest.settings.OpenSettings'
            'android:targetActivity' = 'com.pinterest.activity.PinterestActivity'; 'android:exported' = 'true' })
        $filter = ConvertTo-ManifestDeclaration -Owner $alias -Node (Node 'intent-filter' @{} @(
            (Node 'action' @{ 'android:name' = 'android.intent.action.APPLICATION_PREFERENCES' }),
            (Node 'category' @{ 'android:name' = 'android.intent.category.DEFAULT' })))
        if (@($Stock.components | Where-Object { ($_ | ConvertFrom-Json).attributes.'android:name' -ceq
                    'app.hushpinterest.extension.pinterest.settings.OpenSettings' }).Count -gt 0) {
            return Fail 'The stock manifest already declares the settings alias.'
        }
        $policies.Add("exported-added $alias"); $policies.Add("component-added $component"); $policies.Add("filter-added $filter")
        $expected.exported.Add($alias); $expected.components.Add($component); $expected.intentFilters.Add($filter)
    }
    if ($analytics) {
        # Each documented collection switch is added, or set in place when the input declares it.
        $flags = [ordered]@{
            'firebase_analytics_collection_deactivated' = 'true'
            'firebase_crashlytics_collection_enabled' = 'false'
            'firebase_performance_collection_deactivated' = 'true'
            'google_analytics_adid_collection_enabled' = 'false'
            'google_analytics_default_allow_analytics_storage' = 'false'
            'google_analytics_default_allow_ad_storage' = 'false'
            'google_analytics_default_allow_ad_user_data' = 'false'
            'google_analytics_default_allow_ad_personalization_signals' = 'false'
        }
        foreach ($name in $flags.Keys) {
            $value = $flags[$name]
            $template = ConvertTo-ManifestDeclaration -Owner 'application' -Node (Node 'meta-data' @{
                'android:name' = $name; 'android:value' = $value })
            $policies.Add("metadata-added $template")
            $original = @($Stock.metadata | Where-Object {
                $entry = $_ | ConvertFrom-Json
                $entry.owner -ceq 'application' -and $entry.declaration.attributes.'android:name' -ceq $name })
            if ($original.Count -gt 1) { return Fail "The stock manifest has repeated $name metadata." }
            $replacement = $template
            if ($original.Count -eq 1) {
                $node = ($original[0] | ConvertFrom-Json).declaration
                $node.attributes.PSObject.Properties.Remove('android:resource')
                $node.attributes | Add-Member -MemberType NoteProperty -Name 'android:value' -Value $value -Force
                $replacement = ConvertTo-ManifestDeclaration -Node $node -Owner 'application'
                [void]$expected.metadata.Remove($original[0])
            }
            $expected.metadata.Add($replacement)
        }
    }
    if ($adTracking) {
        # Google's ad ID permission and the Privacy Sandbox ad services permissions go wherever the
        # input asks for them, and so does the application's ad services configuration property.
        # The application keeps every other attribute and child, its other properties included.
        foreach ($permission in @('com.google.android.gms.permission.AD_ID',
                'android.permission.ACCESS_ADSERVICES_AD_ID', 'android.permission.ACCESS_ADSERVICES_ATTRIBUTION')) {
            $policies.Add("permission-removed $permission")
            [void]$expected.permissions.Remove($permission)
        }
        $config = 'android.adservices.AD_SERVICES_CONFIG'
        $policies.Add('component-removed ' + (ConvertTo-ManifestDeclaration -Owner 'application' -Node (Node 'property' @{
            'android:name' = $config })))
        foreach ($application in @($Stock.components | Where-Object { ($_ | ConvertFrom-Json).tag -ceq 'application' })) {
            $node = $application | ConvertFrom-Json
            $kept = @(@($node.children) | Where-Object { -not ($_.tag -ceq 'property' -and $_.attributes.'android:name' -ceq $config) })
            if ($kept.Count -eq @($node.children).Count) { continue }
            $node.children = $kept
            [void]$expected.components.Remove($application)
            $expected.components.Add((ConvertTo-ManifestDeclaration -Node $node))
        }
    }
    if ($signature -or $gmsCore) {
        # Pinterest's own package and certificate: the package and the certificate's SHA-1 for
        # microG-RE, the certificate as DER hex for signature modules. The package stays
        # com.pinterest on a renamed copy (#28). The input names none of them, so all three are new
        # application metadata and nothing else changes. GmsCore support brings the same three
        # along, once whichever of the pair is selected.
        $spoofed = [ordered]@{
            'app.revanced.android.gms.SPOOFED_PACKAGE_NAME' = 'com.pinterest'
            'app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE' = 'b6a74dbcb894b0f73d8c485c72eb1247a8f027ca'
            'fake-signature' = '3082024f308201b8a00302010202044f96d518300d06092a864886f70d0101050500306c310b3009060355040613025553310b3009060355040813024341311230100603550407130950616c6f20416c746f31163014060355040a130d50696e74657265737420496e633110300e060355040b1307416e64726f696431123010060355040313094361726c2052696365301e170d3132303432343136333031365a170d3337303431383136333031365a306c310b3009060355040613025553310b3009060355040813024341311230100603550407130950616c6f20416c746f31163014060355040a130d50696e74657265737420496e633110300e060355040b1307416e64726f696431123010060355040313094361726c205269636530819f300d06092a864886f70d010101050003818d0030818902818100bd8b325a2eb8ade0e16e44971e75130ec98f2c37c8a477044382a1c5c18aa3078bede3c1a49776441617f3bb6711d1a7d764785ea20bf8c694d78fdc82d575f88f340fc87b948558385636f80dba536481a9c8bf03505781adbbca1ef65b2f59281ca92e352d9f685d04024c19cb3b4e3e14e6eb69ca113e55b55d766ea860170203010001300d06092a864886f70d0101050500038181009e6766c1071e383b75c520221b502e4701d7a110933a9fe7e7417679be71581ad24a09c42bb5190acfb7e487969f843a634eac015424adc4380cdc0eb21b47616b4459f11a018b4f5185bfb75764d95c1d8bd01c21932911578a3406caf8d317bc65f2d4d5caef1b59e59ed695e235a672460b2ccff2d0a8f3c3b2604c599714'
        }
        foreach ($name in $spoofed.Keys) {
            if (@($Stock.metadata | Where-Object { ($_ | ConvertFrom-Json).declaration.attributes.'android:name' -ceq $name }).Count -gt 0) {
                return Fail "The stock manifest already declares $name metadata."
            }
            $template = ConvertTo-ManifestDeclaration -Owner 'application' -Node (Node 'meta-data' @{
                'android:name' = $name; 'android:value' = $spoofed[$name] })
            $policies.Add("metadata-added $template")
            $expected.metadata.Add($template)
        }
    }
    if ($downloads) {
        # Share file hands a saved video out through this provider so the share sheet can show a
        # frame. It isn't exported, and its authority follows the package.
        $provider = 'app.hushpinterest.extension.pinterest.actions.SharePreviewProvider'
        if (@($Stock.components | Where-Object { ($_ | ConvertFrom-Json).attributes.'android:name' -ceq $provider }).Count -gt 0) {
            return Fail 'The stock manifest already declares the share preview provider.'
        }
        $component = ConvertTo-ManifestDeclaration -Node (Node 'provider' @{
            'android:name' = $provider; 'android:authorities' = "$($Stock.package).hushpinterest.share"
            'android:exported' = 'false'; 'android:grantUriPermissions' = 'true' })
        $policies.Add("component-added $component"); $expected.components.Add($component)
    }
    if ($browser) {
        $container = ConvertTo-ManifestDeclaration -Owner 'queries#0' -Node (Node 'queries' @{})
        $policies.Add("query-added $container")
        if (@($Stock.queries | Where-Object { ($_ | ConvertFrom-Json).declaration.tag -ceq 'queries' }).Count -eq 0) {
            $expected.queries.Add($container)
        }
        foreach ($scheme in @('http', 'https')) {
            $intent = ConvertTo-ManifestDeclaration -Owner 'queries#0' -Node (Node 'intent' @{} @(
                (Node 'action' @{ 'android:name' = 'android.intent.action.VIEW' }),
                (Node 'category' @{ 'android:name' = 'android.intent.category.BROWSABLE' }),
                (Node 'data' @{ 'android:scheme' = $scheme })))
            $policies.Add("query-added $intent")
            $existing = @($Stock.queries | Where-Object {
                $query = ($_ | ConvertFrom-Json).declaration
                $actions = @($query.children | Where-Object { $_.tag -ceq 'action' -and
                    $_.attributes.'android:name' -ceq 'android.intent.action.VIEW' })
                $categories = @($query.children | Where-Object { $_.tag -ceq 'category' -and
                    $_.attributes.'android:name' -ceq 'android.intent.category.BROWSABLE' })
                $data = @($query.children | Where-Object { $_.tag -ceq 'data' })
                $query.tag -ceq 'intent' -and $actions.Count -gt 0 -and $categories.Count -gt 0 -and
                    $data.Count -eq 1 -and @($data[0].attributes.PSObject.Properties).Count -eq 1 -and
                    $data[0].attributes.'android:scheme' -ceq $scheme })
            if ($existing.Count -eq 0) { $expected.queries.Add($intent) }
        }
    }
    if ($gmsCore) {
        # Firebase messaging's c2dm names move to microG-RE's wherever the input has them: the
        # permission Pinterest asks for, the one its receiver demands of a sender, and the action
        # it listens for. Both microG-RE packages join the first query block, which may be new. The
        # allowlist holds the names of either version the patch's option takes, and only the one
        # this build was patched for is expected in it.
        $google = 'com.google.android.c2dm.'
        $vendors = @('app.revanced', 'app.morphe')
        $picked = if ($Patched.permissions -ccontains 'app.morphe.android.c2dm.permission.RECEIVE') { 'app.morphe' } else { 'app.revanced' }
        function Move-C2dm($node, [string]$microG) {
            foreach ($attribute in @($node.attributes.PSObject.Properties | Where-Object { $null -ne $_ })) {
                $value = [string]$attribute.Value
                if ($value.StartsWith($google, [StringComparison]::Ordinal)) { $attribute.Value = $microG + $value.Substring($google.Length) }
            }
            foreach ($child in @($node.children)) { if ($null -ne $child) { Move-C2dm $child $microG } }
        }
        foreach ($field in $fields) {
            foreach ($vendor in $vendors) {
                if (@($Stock.$field | Where-Object { $_.Contains("$vendor.android.c2dm.") -or $_.Contains('"' + "$vendor.android.gms" + '"') }).Count -gt 0) {
                    return Fail "The stock manifest already names microG-RE in $field."
                }
            }
        }
        if ($Stock.permissions -cnotcontains ($google + 'permission.RECEIVE')) {
            return Fail "GmsCore support needs a stock manifest that asks for $($google)permission.RECEIVE."
        }
        foreach ($permission in @($Stock.permissions | Where-Object { $_.StartsWith($google, [StringComparison]::Ordinal) })) {
            $policies.Add("permission-removed $permission")
            [void]$expected.permissions.Remove($permission)
            foreach ($vendor in $vendors) {
                $moved = "$vendor.android.c2dm." + $permission.Substring($google.Length)
                $policies.Add("permission-added $moved")
                if ($vendor -ceq $picked) { $expected.permissions.Add($moved) }
            }
        }
        foreach ($pair in @(@('component', 'components'), @('metadata', 'metadata'), @('filter', 'intentFilters'))) {
            foreach ($entry in @($Stock.($pair[1]))) {
                foreach ($vendor in $vendors) {
                    $parsed = $entry | ConvertFrom-Json
                    if ($pair[1] -ceq 'components') {
                        Move-C2dm $parsed "$vendor.android.c2dm."
                        $moved = ConvertTo-ManifestDeclaration -Node $parsed
                    } else {
                        Move-C2dm $parsed.declaration "$vendor.android.c2dm."
                        $moved = ConvertTo-ManifestDeclaration -Node $parsed.declaration -Owner ([string]$parsed.owner)
                    }
                    if ($moved -ceq $entry) { continue }
                    $policies.Add("$($pair[0])-removed $entry"); $policies.Add("$($pair[0])-added $moved")
                    if ($vendor -cne $picked) { continue }
                    [void]$expected.($pair[1]).Remove($entry); $expected.($pair[1]).Add($moved)
                }
            }
        }
        $container = ConvertTo-ManifestDeclaration -Owner 'queries#0' -Node (Node 'queries' @{})
        $policies.Add("query-added $container")
        if (@($Stock.queries | Where-Object { ($_ | ConvertFrom-Json).declaration.tag -ceq 'queries' }).Count -eq 0 -and
                $expected.queries -cnotcontains $container) {
            $expected.queries.Add($container)
        }
        foreach ($vendor in $vendors) {
            $package = ConvertTo-ManifestDeclaration -Owner 'queries#0' -Node (Node 'package' @{ 'android:name' = "$vendor.android.gms" })
            $policies.Add("query-added $package"); $expected.queries.Add($package)
        }
    }
    if ($copy) {
        # Change package name renames the manifest last, after every other patch made its changes
        # under the stock name. Pinterest's own permissions are signature permissions named after
        # its package, and its provider authorities sit under it, so both move to the copy's
        # package or Android refuses a copy beside Pinterest. Each move is approved by its owner
        # and the attributes it changes, since the declarations around them differ between builds,
        # and a label by its new value alone, since the stock one is a resource id.
        $stockPrefix = "$($Stock.package)."
        $copyPackage = [string]$Patched.package
        function Move-Own([string]$name) { return $copyPackage + $name.Substring(([string]$Stock.package).Length) }
        $ownPermissions = @($expected.permissions | Where-Object { $_.StartsWith($stockPrefix, [StringComparison]::Ordinal) })
        foreach ($permission in $ownPermissions) {
            $policies.Add("permission-removed $permission"); $policies.Add("permission-added $(Move-Own $permission)")
            [void]$expected.permissions.Remove($permission); $expected.permissions.Add((Move-Own $permission))
        }
        $applications = @($Patched.components | Where-Object { ($_ | ConvertFrom-Json).tag -ceq 'application' })
        if ($applications.Count -ne 1) { return Fail 'Change package name needs one application in the patched manifest.' }
        $label = [string](($applications[0] | ConvertFrom-Json).attributes.'android:label')
        if ($label.Length -eq 0 -or $label.Length -gt 30 -or $label -cne $label.Trim() -or $label[0] -in @('@', '?')) {
            return Fail "Change package name gave the copy the label '$label', not a name of its own."
        }
        # The activities and aliases a launcher lists: any of their intent filters has the category.
        $launchers = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
        foreach ($entry in $expected.intentFilters) {
            $filter = $entry | ConvertFrom-Json
            if ([string]$filter.owner -cnotmatch '\Aactivity(-alias)?:') { continue }
            if (@($filter.declaration.children | Where-Object { $_.tag -ceq 'category' -and
                        $_.attributes.'android:name' -ceq 'android.intent.category.LAUNCHER' }).Count -gt 0) {
                [void]$launchers.Add([string]$filter.owner)
            }
        }
        function Move-OwnNames($node, [bool]$provider) {
            foreach ($attribute in @($node.attributes.PSObject.Properties | Where-Object { $null -ne $_ })) {
                $value = [string]$attribute.Value
                if ($ownPermissions -ccontains $value) { $attribute.Value = Move-Own $value; continue }
                if (-not $provider -or $attribute.Name -cne 'android:authorities') { continue }
                $attribute.Value = (@($value.Split(';') | ForEach-Object {
                    $authority = $_.Trim()
                    if ($authority.StartsWith($stockPrefix, [StringComparison]::Ordinal)) { $_.Replace($authority, (Move-Own $authority)) } else { $_ }
                }) -join ';')
            }
            foreach ($child in @($node.children)) { if ($null -ne $child) { Move-OwnNames $child $false } }
        }
        # Only what changed: the attributes with their old values on the removed side (a label's
        # left out) and their new ones on the added side, plus any child declaration that changed.
        function Get-MoveTemplates([string]$kind, [string]$owner, $before, $after) {
            $old = [ordered]@{}; $new = [ordered]@{}
            foreach ($property in @($after.attributes.PSObject.Properties | Where-Object { $null -ne $_ })) {
                $was = $before.attributes.PSObject.Properties[$property.Name]
                if ($null -ne $was -and [string]$was.Value -ceq [string]$property.Value) { continue }
                if ($property.Name -cne 'android:label' -and $null -ne $was) { $old[$property.Name] = [string]$was.Value }
                $new[$property.Name] = [string]$property.Value
            }
            $beforeChildren = @(@($before.children) | Where-Object { $null -ne $_ })
            $afterChildren = @(@($after.children) | Where-Object { $null -ne $_ })
            $beforeForms = @($beforeChildren | ForEach-Object { ConvertTo-ManifestDeclaration -Node $_ })
            $afterForms = @($afterChildren | ForEach-Object { ConvertTo-ManifestDeclaration -Node $_ })
            $gone = @($beforeChildren | Where-Object { $afterForms -cnotcontains (ConvertTo-ManifestDeclaration -Node $_) })
            $came = @($afterChildren | Where-Object { $beforeForms -cnotcontains (ConvertTo-ManifestDeclaration -Node $_) })
            if ($old.Count -gt 0 -or $gone.Count -gt 0) {
                "$kind-removed " + (ConvertTo-ManifestDeclaration -Owner $owner -Node (Node $before.tag $old $gone))
            }
            "$kind-added " + (ConvertTo-ManifestDeclaration -Owner $owner -Node (Node $after.tag $new $came))
        }
        foreach ($entry in @($expected.components.ToArray())) {
            $before = $entry | ConvertFrom-Json
            $after = $entry | ConvertFrom-Json
            Move-OwnNames $after ($after.tag -ceq 'provider')
            $owner = if ($after.tag -ceq 'application') { 'application' } else { "$($after.tag):$($after.attributes.'android:name')" }
            if ($after.tag -ceq 'application' -or $launchers.Contains($owner)) {
                $after.attributes | Add-Member -MemberType NoteProperty -Name 'android:label' -Value $label -Force
            }
            $moved = ConvertTo-ManifestDeclaration -Node $after
            if ($moved -ceq $entry) { continue }
            foreach ($template in @(Get-MoveTemplates 'component' $owner $before $after)) { $policies.Add($template) }
            [void]$expected.components.Remove($entry); $expected.components.Add($moved)
        }
        # Elsewhere a mention of an own permission is approved as the whole declaration, the way
        # GmsCore support's c2dm moves are. Pinterest's declared builds have none.
        foreach ($pair in @(@('metadata', 'metadata'), @('query', 'queries'), @('filter', 'intentFilters'))) {
            foreach ($entry in @($expected.($pair[1]).ToArray())) {
                $parsed = $entry | ConvertFrom-Json
                Move-OwnNames $parsed.declaration $false
                $moved = ConvertTo-ManifestDeclaration -Node $parsed.declaration -Owner ([string]$parsed.owner)
                if ($moved -ceq $entry) { continue }
                $policies.Add("$($pair[0])-removed $entry"); $policies.Add("$($pair[0])-added $moved")
                [void]$expected.($pair[1]).Remove($entry); $expected.($pair[1]).Add($moved)
            }
        }
    }
    foreach ($policy in $policies) {
        if (-not $reviewed.Contains($policy)) { return Fail "The selected manifest edit has no exact reviewed template: $policy" }
    }
    $extraPolicies = @($reviewed | Where-Object { $policies -cnotcontains $_ })
    if ($extraPolicies.Count -gt 0) { return Fail ('The allowlist approves changes outside this selection: ' + ($extraPolicies -join ', ')) }
    foreach ($field in $fields) {
        $extra = @(Compare-Sets -Left $Patched.$field -Right $expected[$field].ToArray() -PreserveDuplicates)
        $missing = @(Compare-Sets -Left $expected[$field].ToArray() -Right $Patched.$field -PreserveDuplicates)
        if ($extra.Count -gt 0 -or $missing.Count -gt 0) {
            return Fail ("Unexpected compiled manifest $field changes. Added: $($extra -join '; '). Missing: $($missing -join '; ').")
        }
    }
    $delta = Get-ManifestDelta -Stock $Stock -Patched $Patched
    return [pscustomobject]@{ Valid = $true; Reason = $null; Delta = $delta
        Entries = @(ConvertTo-ManifestDeltaEntries -Delta $delta -SchemaVersion 4) }
}

function Resolve-ReceiptManifestAllowlist {
    <#
    .SYNOPSIS
        The reviewed manifest changes a receipt is held to: the allowlist its own commit carried.
    .DESCRIPTION
        The allowlist is the review of what a release's patches do to the manifest, so the one a
        receipt answers to is the one committed with it, for the reason Resolve-ReceiptToolchain
        gives. Read from the working tree, an entry added and never committed approved a change no
        commit ever reviewed, and one pruned after the release (an entry nothing produces fails the
        next receipt) refused the release that had needed it. On a release push the receipt's
        commit is the release commit, so the list is the one the tree carries and nothing is
        relaxed. A commit with no allowlist, and a receipt naming no commit, are held to the one at
        -WorkingPath, the first with a note. Answers @{ Entries; Note }.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Root,
        [string]$Commit,
        [Parameter(Mandatory = $true)][string]$WorkingPath,
        [AllowEmptyCollection()][string[]]$SelectedPatchNames
    )

    $selection = @{}
    if ($PSBoundParameters.ContainsKey('SelectedPatchNames')) { $selection.SelectedPatchNames = $SelectedPatchNames }
    if ($Commit -notmatch '^[0-9a-f]{40}$') {
        return [pscustomobject]@{ Entries = @(Read-ManifestDeltaAllowlist -Path $WorkingPath @selection); Note = $null }
    }
    $short = $Commit.Substring(0, 8)
    $path = 'scripts/manifest-delta-allowlist.txt'
    $kind = "$(Invoke-RepoGit -Root $Root -Arguments @('cat-file', '-t', "${Commit}:$path") | Select-Object -First 1)".Trim()
    if ($kind -ne 'blob') {
        return [pscustomobject]@{
            Entries = @(Read-ManifestDeltaAllowlist -Path $WorkingPath @selection)
            Note = "commit $short has no manifest delta allowlist, so the receipt is held to the working one"
        }
    }
    $atCommit = @(ConvertFrom-ManifestDeltaAllowlist -Lines @(Invoke-RepoGit -Root $Root -Arguments @('show', "${Commit}:$path")) `
        -Source " at $short" @selection)
    $working = @(if (Test-Path -LiteralPath $WorkingPath -PathType Leaf) { Read-ManifestDeltaAllowlist -Path $WorkingPath @selection })
    $note = if ((@($atCommit) -join "`n") -ceq (@($working) -join "`n")) { $null } else {
        "the receipt is held to the $($atCommit.Count) manifest change(s) the allowlist at its own commit $short " +
            "reviews; the working allowlist has $($working.Count)"
    }
    return [pscustomobject]@{ Entries = $atCommit; Note = $note }
}

function Get-ChangelogVersions {
    <#
    .SYNOPSIS
        The versions a CHANGELOG names, in the order it names them.
    .DESCRIPTION
        Both shapes this file carries: a bare "## 0.32.0", a dated "## 0.14.0 (2026-09-05)", and
        the linked "## [0.1.5](compare/...) (2026-06-01)" the upstream generator wrote. Anything
        else under a level-two heading, "Unreleased" among them, is not a version and is ignored
        here; it is the absence of a version that this exists to notice.
    #>
    param([string]$Text)

    $found = New-Object System.Collections.Generic.List[string]
    foreach ($match in [regex]::Matches($Text, '(?m)^##\s+\[?v?(\d+\.\d+\.\d+(?:-[0-9A-Za-z.]+)?)')) {
        $found.Add($match.Groups[1].Value)
    }
    # No comma wrap. Every caller writes @(Get-ChangelogVersions ...), and @(,$array) is an
    # array holding one array: the membership test then finds nothing and the first element
    # prints as the whole list.
    return $found.ToArray()
}

function Test-ChangelogVersions {
    <#
    .SYNOPSIS
        Whether the CHANGELOG still describes every version it described at the last release,
        and describes the version being released now.
    .DESCRIPTION
        A released version's heading is the only record a reader has that it shipped. On
        2026-09-14 a post-release commit renamed "## 0.31.0" to "## Unreleased", so the file
        said that release never happened, and nothing noticed until the next release was cut by
        hand. No gate read this file at all.

        Held against the CHANGELOG as it stood at the last tag rather than against the tag list,
        so it needs no list of exceptions for versions that never had an entry: whatever was
        described then has to still be described now. Answers @{ Valid; Reason }.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Current,
        [Parameter(Mandatory = $true)][string]$ExpectedVersion,
        # The same file at the last release tag. Absent on a checkout with no tag yet, in which
        # case only the version being released is checked.
        [string]$Previous,
        [string]$PreviousLabel = 'the last release'
    )

    function Fail { param([string]$Reason) return [pscustomobject]@{ Valid = $false; Reason = $Reason } }

    $now = @(Get-ChangelogVersions -Text $Current)
    if ($now.Count -eq 0) { return Fail 'The CHANGELOG names no version at all.' }
    if ($now -notcontains $ExpectedVersion) {
        return Fail ("The CHANGELOG has no heading for $ExpectedVersion, the version this " +
            "checkout builds. It names $($now[0]) first.")
    }

    if ($PSBoundParameters.ContainsKey('Previous') -and $null -ne $Previous) {
        $then = @(Get-ChangelogVersions -Text $Previous)
        $present = [System.Collections.Generic.HashSet[string]]::new(
            [string[]]$now, [System.StringComparer]::Ordinal)
        $lost = @($then | Where-Object { -not $present.Contains($_) })
        if ($lost.Count -gt 0) {
            return Fail ("The CHANGELOG described " + ($lost -join ', ') + " at $PreviousLabel " +
                "and does not now. A shipped version cannot stop having an entry.")
        }
    }

    return [pscustomobject]@{ Valid = $true; Reason = 'ok' }
}

function Test-ChangelogManagerEntry {
    <#
    .SYNOPSIS
        Whether Morphe Manager can show the entry for the version being released.
    .DESCRIPTION
        Manager fetches this file from main and reads it with its own parser (ChangelogParser,
        Manager 1.30.0). A heading only counts when it ends in a date, "## 0.41.0 (2026-09-18)",
        and an app only gets its update badge when the section has a bullet for it. This repo
        patches one app, so a bullet with no label is a Pinterest change ("* Hide ads now covers ..."),
        and Manager 2.2.0 and newer show it for a single-app source. A bullet that still opens
        with "* **Pinterest:** " counts as well. Bullets are kept one line at a time, so a bullet
        wrapped onto a second line loses the rest. Every heading from 0.23.0 to 0.40.0 was bare, Manager's list stopped at 0.22.0
        and every update showed nothing, and no gate noticed, because Test-ChangelogVersions
        reads its own heading pattern, which the bare headings matched.

        Only the section being released is held to this. Older sections are frozen as shipped.
        "* **Tooling:** ..." bullets, the development-only entries, are allowed and not counted.
        Answers @{ Valid; Reason; Date; Bullets }.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Current,
        [Parameter(Mandatory = $true)][string]$ExpectedVersion,
        [string]$App = 'Pinterest'
    )

    function Fail { param([string]$Reason) return [pscustomobject]@{ Valid = $false; Reason = $Reason; Date = $null; Bullets = 0 } }

    # Manager's VERSION_HEADING and BULLET_SCOPE_RE, as its source spells them.
    $managerHeading = '^#{1,3}\s+(?:\S+\s+)?(?:\[([^\]]+)\]\([^)]*\)|([^\s\[(]+))\s+\((\d{4}-\d{2}-\d{2})\)'
    $managerScope = '^\* \*\*(.+?):\*\*'

    $lines = @($Current -split '\r?\n')
    $start = -1
    for ($i = 0; $i -lt $lines.Count; $i++) {
        $version = [regex]::Match($lines[$i], '^##\s+\[?v?(\d+\.\d+\.\d+(?:-[0-9A-Za-z.]+)?)')
        if ($version.Success -and $version.Groups[1].Value -eq $ExpectedVersion) { $start = $i; break }
    }
    if ($start -lt 0) { return Fail "The CHANGELOG has no heading for $ExpectedVersion." }

    $heading = [regex]::Match($lines[$start], $managerHeading)
    if (-not $heading.Success) {
        return Fail ("The $ExpectedVersion heading has no date, so Morphe Manager skips the whole " +
            "entry. Write it as ""## $ExpectedVersion (YYYY-MM-DD)"".")
    }
    $named = if ($heading.Groups[1].Success) { $heading.Groups[1].Value } else { $heading.Groups[2].Value }
    if ($named.TrimStart('v') -ne $ExpectedVersion) {
        return Fail ("Morphe Manager reads the $ExpectedVersion heading as version $named.")
    }

    $bullets = 0
    $previousWasBullet = $false
    for ($i = $start + 1; $i -lt $lines.Count; $i++) {
        $line = $lines[$i]
        # The next level-one or level-two heading ends the section. "### Settings" inside it
        # groups bullets and is read by Manager as an ordinary line.
        if ($line -match '^#{1,2}(?!#)\s') { break }
        if ($line -match '^\s*[*+-]\s') {
            $scope = [regex]::Match($line, $managerScope)
            # A development-only change, the CHANGELOG's other scope. Manager shows a line only to
            # the app it's scoped to, so it shows these to nobody: allowed, and not counted.
            if ($scope.Success -and $scope.Groups[1].Value -ceq 'Tooling') {
                $previousWasBullet = $true
                continue
            }
            # No label is a change to the app. The app's own label is the same thing, spelled out.
            if ($scope.Success -and -not ($scope.Groups[1].Value -eq $App -or
                    $scope.Groups[1].Value.StartsWith("$App - "))) {
                return Fail ("Line $($i + 1) is a $ExpectedVersion bullet with a label other than " +
                    "Tooling or $App, so it is not counted as a $App change. Drop the label: $line")
            }
            $bullets++
            $previousWasBullet = $true
            continue
        }
        if ($previousWasBullet -and -not [string]::IsNullOrWhiteSpace($line) -and $line -notmatch '^#') {
            return Fail ("Line $($i + 1) continues the bullet above it, and Morphe Manager keeps " +
                "scoped lines one at a time, so it would drop this text. Join it onto one line: $line")
        }
        $previousWasBullet = $false
    }
    if ($bullets -eq 0) {
        return Fail ("The $ExpectedVersion entry has no bullet about $App (one without a " +
            """**Tooling:**"" label), so Morphe Manager shows no update for $App.")
    }

    return [pscustomobject]@{ Valid = $true; Reason = 'ok'; Date = $heading.Groups[3].Value; Bullets = $bullets }
}

function Invoke-RepoGit {
    <#
    .SYNOPSIS
        git against the repository a caller names, with no inherited git environment.
    .DESCRIPTION
        `git -C <path>` sets the working directory and does not override GIT_DIR. Every script
        here runs from the pre-push hook, and a hook is a git child process with GIT_DIR and
        GIT_WORK_TREE already in its environment, so without this a -Root parameter is a
        suggestion rather than an instruction: git reads whichever repository the hook came from.
        On 2026-09-15 that turned a temporary fixture into three commits on the real branch.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Root,
        [Parameter(Mandatory = $true)][string[]]$Arguments
    )

    $saved = @{}
    foreach ($variable in @(Get-ChildItem Env: | Where-Object { $_.Name -like 'GIT_*' })) {
        $saved[$variable.Name] = $variable.Value
        Remove-Item -LiteralPath ('Env:\' + $variable.Name) -ErrorAction SilentlyContinue
    }
    # Windows PowerShell 5.1 turns a native command's stderr into a terminating error under
    # Stop even when it is redirected. Relax for the call and restore afterwards.
    # git writes a file's bytes as they are, and PowerShell decodes a native command's output with
    # the console's code page, which is 437 in the console Windows opens for a hidden or scheduled
    # run. A UTF-8 byte order mark then came back as three characters nothing trims, and the
    # allowlist read at a commit refused its own first line. The call reads UTF-8 and puts the
    # console's encoding back after.
    $preference = $ErrorActionPreference
    $consoleEncoding = [Console]::OutputEncoding
    try {
        $ErrorActionPreference = 'Continue'
        [Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)
        return & git -C $Root @Arguments 2>$null
    } finally {
        [Console]::OutputEncoding = $consoleEncoding
        $ErrorActionPreference = $preference
        foreach ($name in $saved.Keys) { Set-Item -LiteralPath ('Env:\' + $name) -Value $saved[$name] }
    }
}

function Read-CatalogToolchain {
    <#
    .SYNOPSIS
        The patcher pin and Manager floor out of a version catalog's text.
    .DESCRIPTION
        Takes text rather than a path, so the same reading applies to the catalog in the working
        tree and to the one at an older commit. Every failure names where the text came from,
        because "does not pin morphe-patcher" means something different in the working tree than
        at a commit from a release that shipped months ago.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Text,
        [Parameter(Mandatory = $true)][string]$Source
    )

    $patcherMatch = [regex]::Match($Text, '(?m)^\s*morphe-patcher\s*=\s*"([^"]+)"')
    if (-not $patcherMatch.Success) { throw "$Source does not pin morphe-patcher." }
    $floorMatch = [regex]::Match($Text, '(?m)^\s*manager-floor\s*=\s*"([^"]+)"')
    if (-not $floorMatch.Success) {
        throw "$Source does not pin manager-floor beside morphe-patcher."
    }
    $floor = $floorMatch.Groups[1].Value
    if ($floor -notmatch '^\d+\.\d+\.\d+$') {
        throw "$Source has an invalid manager-floor: $floor"
    }
    return [pscustomobject]@{
        PatcherVersion = $patcherMatch.Groups[1].Value
        ManagerFloor   = $floor
    }
}

function Resolve-ReceiptToolchain {
    <#
    .SYNOPSIS
        The toolchain a receipt should be held to: the one its own commit pinned.
    .DESCRIPTION
        A receipt describes a release that has already shipped. Moving the patcher pin afterwards
        does not make it wrong, but holding it to the working catalog said it was: after the pin
        moved to 1.13.0 while the tree still carried the receipt for the 0.32.0 release, every
        source push failed with "The receipt was stamped by patcher 1.12.0; the catalog pins
        1.13.0", with both files correct. Only the checkout that cut the release has a receipt at
        all, so the gate stopped exactly the machine that had done the work, and the way through
        was to move the receipt out of the tree, which turns the check off altogether.

        On a release push the receipt's commit is the release commit, so this reads the same
        catalog the working tree has and nothing is relaxed.

        Answers @{ Toolchain; Note }, where Note is a line worth printing or $null when the
        answer is simply the working catalog.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Root,
        [string]$Commit,
        [Parameter(Mandatory = $true)]$WorkingToolchain
    )

    if ($Commit -notmatch '^[0-9a-f]{40}$') {
        return [pscustomobject]@{ Toolchain = $WorkingToolchain; Note = $null }
    }

    # Stderr is dropped inside the helper, because git writes "path does not exist in commit"
    # there and an empty result here has to mean "no catalog at that commit", not "git said
    # something".
    $catalogAtCommit = (Invoke-RepoGit -Root $Root -Arguments @('show', "${Commit}:gradle/libs.versions.toml")) -join "`n"
    $short = $Commit.Substring(0, 8)
    if ([string]::IsNullOrWhiteSpace($catalogAtCommit)) {
        return [pscustomobject]@{
            Toolchain = $WorkingToolchain
            Note = "commit $short has no version catalog, so the receipt is held to the working one"
        }
    }

    $atCommit = Read-CatalogToolchain -Text $catalogAtCommit `
        -Source "gradle/libs.versions.toml at $short"
    if ($atCommit.PatcherVersion -eq $WorkingToolchain.PatcherVersion -and
        $atCommit.ManagerFloor -eq $WorkingToolchain.ManagerFloor) {
        return [pscustomobject]@{ Toolchain = $atCommit; Note = $null }
    }
    return [pscustomobject]@{
        Toolchain = $atCommit
        Note = ("the receipt is held to patcher $($atCommit.PatcherVersion) and Manager floor " +
            "$($atCommit.ManagerFloor), which its own commit $short pinned; the catalog now pins " +
            "$($WorkingToolchain.PatcherVersion) and $($WorkingToolchain.ManagerFloor)")
    }
}

function Resolve-IndexManagerFloor {
    <#
    .SYNOPSIS
        The Manager floor the index description has to name: the one the published release's own
        commit pinned, found through its tag.
    .DESCRIPTION
        The index describes a release that has shipped, and that release needs the Manager its own
        commit pinned, whatever the catalog pins since. 0.1.1 was stamped by patcher 1.14.0 and
        needs Manager 1.31.0 after the catalog moved on to 1.14.1 and 1.32.0 for the next release,
        so neither the working catalog nor the index version alone gives the answer. The tag
        v<version> says which commit it was.

        -Commit is that commit when the caller has read the published tag already, as the release
        check's published asset run does. Without it, -RemoteUrl is asked first: a local tag can
        name another commit than GitHub's after a release is re-cut there, and git fetch won't move
        it, and `gh release create` makes the tag on GitHub only, so the push that writes a new
        description comes from a clone without one. The clone's own tag answers when no remote is
        named, or when the remote doesn't have the tag or can't be asked. A tag found nowhere, a
        commit this clone doesn't hold, or one with no catalog can't tell, and answers Floor $null
        with a Note saying the check didn't run.

        Answers @{ Floor; Source; Note }.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Root,
        [Parameter(Mandatory = $true)][string]$Version,
        [string]$Commit,
        [string]$RemoteUrl
    )

    $tag = "v$Version"
    $source = "tag $tag"
    $unchecked = 'so the Manager floor the index names wasn''t checked'
    $remoteSaid = ''
    if ($Commit -notmatch '^[0-9a-f]{40}$' -and $RemoteUrl) {
        $advertised = @(Invoke-RepoGit -Root $Root -Arguments @('ls-remote', $RemoteUrl, "refs/tags/$tag", "refs/tags/$tag^{}"))
        $asked = $LASTEXITCODE -eq 0
        # An annotated tag's own line names the tag object; the peeled line names its commit.
        $escaped = [regex]::Escape("refs/tags/$tag")
        $line = @(@($advertised | Where-Object { "$_" -match "^[0-9a-f]{40}\s+$escaped\^\{\}$" }) +
            @($advertised | Where-Object { "$_" -match "^[0-9a-f]{40}\s+$escaped$" })) | Select-Object -First 1
        if (-not $asked) {
            $remoteSaid = " and $RemoteUrl couldn't be asked for it"
        } elseif (-not $line) {
            $remoteSaid = " or on $RemoteUrl"
        } else {
            $Commit = ([string]$line).Substring(0, 40)
            $source = "tag $tag on $RemoteUrl"
        }
    }
    if ($Commit -notmatch '^[0-9a-f]{40}$') {
        $Commit = "$(Invoke-RepoGit -Root $Root -Arguments @('rev-parse', '--verify', '--quiet', "refs/tags/$tag^{commit}") |
            Select-Object -First 1)".Trim()
    }
    if ($Commit -notmatch '^[0-9a-f]{40}$') {
        return [pscustomobject]@{ Floor = $null; Source = $null
            Note = "tag $tag isn't in this clone$remoteSaid, $unchecked" }
    }
    $held = "$(Invoke-RepoGit -Root $Root -Arguments @('rev-parse', '--verify', '--quiet', "$Commit^{commit}") |
        Select-Object -First 1)".Trim()
    if ($held -notmatch '^[0-9a-f]{40}$') {
        return [pscustomobject]@{ Floor = $null; Source = $null
            Note = "$source names commit $($Commit.Substring(0, 8)), which this clone doesn't have, $unchecked" }
    }
    $catalogAtTag = (Invoke-RepoGit -Root $Root -Arguments @('show', "${held}:gradle/libs.versions.toml")) -join "`n"
    if ([string]::IsNullOrWhiteSpace($catalogAtTag)) {
        return [pscustomobject]@{ Floor = $null; Source = $null; Note = "$source has no version catalog, $unchecked" }
    }
    $atTag = Read-CatalogToolchain -Text $catalogAtTag -Source "gradle/libs.versions.toml at $source"
    return [pscustomobject]@{ Floor = $atTag.ManagerFloor; Source = $source; Note = $null }
}

function Resolve-ReceiptCatalog {
    <#
    .SYNOPSIS
        The patch list a receipt should be held to: the one its own commit carried.
    .DESCRIPTION
        The same reasoning as Resolve-ReceiptToolchain, for the patch names and the target. A patch
        added or renamed after a release doesn't make that release's receipt wrong, but holding
        the receipt to the working patch list said it was. While the source version stays on the
        released one, as it did through the hold after 0.58.0, every such push failed on the one
        machine that has a receipt. On Hushfeed that read: "The receipt reports com.zhiliaoapp.musically
        46.2.3 patch Hide quick comment reactions, which the catalog does not list."

        On a release push the receipt's commit is the release commit, so this reads the list the
        working tree has and nothing is relaxed.

        Answers @{ PatchList; Note }: the parsed patches-list.json to hold the receipt to, and a
        line worth printing, or $null when the answer is simply the working list.
    #>
    param(
        [Parameter(Mandatory = $true)][string]$Root,
        [string]$Commit,
        [Parameter(Mandatory = $true)]$WorkingPatchList
    )

    if ($Commit -notmatch '^[0-9a-f]{40}$') {
        return [pscustomobject]@{ PatchList = $WorkingPatchList; Note = $null }
    }
    $listAtCommit = (Invoke-RepoGit -Root $Root -Arguments @('show', "${Commit}:patches-list.json")) -join "`n"
    $short = $Commit.Substring(0, 8)
    if ([string]::IsNullOrWhiteSpace($listAtCommit)) {
        return [pscustomobject]@{
            PatchList = $WorkingPatchList
            Note = "commit $short has no patch list, so the receipt is held to the working one"
        }
    }
    try {
        $atCommit = $listAtCommit | ConvertFrom-Json
    } catch {
        throw "patches-list.json at $short is not readable: $($_.Exception.Message)"
    }
    $namesThen = @($atCommit.patches | ForEach-Object { [string]$_.name } | Sort-Object) -join "`n"
    $namesNow = @($WorkingPatchList.patches | ForEach-Object { [string]$_.name } | Sort-Object) -join "`n"
    $targetsThen = ($atCommit.patches | ForEach-Object { $_.compatiblePackages | ConvertTo-Json -Compress -Depth 4 } | Sort-Object -Unique) -join "`n"
    $targetsNow = ($WorkingPatchList.patches | ForEach-Object { $_.compatiblePackages | ConvertTo-Json -Compress -Depth 4 } | Sort-Object -Unique) -join "`n"
    if ($namesThen -eq $namesNow -and $targetsThen -eq $targetsNow) {
        return [pscustomobject]@{ PatchList = $atCommit; Note = $null }
    }
    return [pscustomobject]@{
        PatchList = $atCommit
        Note = ("the receipt is held to the $(@($atCommit.patches).Count) patches and the target its " +
            "own commit $short carried; the working list has $(@($WorkingPatchList.patches).Count)")
    }
}

function Test-ReleaseReceipt {
    <#
    .SYNOPSIS
        Whether a receipt describes this checkout's release, and whether its manifest changes
        were reviewed.
    .DESCRIPTION
        Answers @{ Valid; Reason }. Every failure names the one fact that did not line up,
        because the point of the receipt is to say which input was wrong, not that something was.
    #>
    param(
        [Parameter(Mandatory = $true)]$Receipt,
        [Parameter(Mandatory = $true)][string]$ExpectedVersion,
        [Parameter(Mandatory = $true)][string[]]$ExpectedPatchNames,
        [Parameter(Mandatory = $true)][string]$ExpectedPatcherVersion,
        [Parameter(Mandatory = $true)][string]$ExpectedManagerFloor,
        # The package and every version the catalog declares. Without them a receipt built only
        # from forced runs against newer builds reads as proof of the release, when nothing in it
        # was patched the way a user's Manager patches it. Each declared version needs its own
        # run: the README says the patches were checked on every one of them.
        [Parameter(Mandatory = $true)][string]$ExpectedPackageName,
        [Parameter(Mandatory = $true)][string[]]$ExpectedPackageVersions,
        # The version codes the catalog pins those versions to (Get-PatchTarget's PackageVersionCodes).
        # Another build of a declared version isn't the declared build, so a run of it proves nothing
        # without -f. A version pinned to no code is matched by its name.
        [System.Collections.IDictionary]$ExpectedPackageVersionCodes,
        [string]$BundlePath,
        [string[]]$ApprovedManifestDelta = @(),
        # When the commit the receipt names was made, read out of git by the caller. Without it
        # the receipt's commit and its timestamp are only checked against each other, which any
        # receipt agrees with, including one left over from an earlier release.
        [long]$ActualCommitTimestamp = 0,
        # The commit this run is about. Only a release is held to it: on an ordinary push the
        # receipt legitimately describes the commit it was generated at, not HEAD.
        [string]$ExpectedCommit,
        # The schema the receipt's own commit writes (Resolve-ReceiptSchema). From 2 a receipt
        # names the release SBOM; 3 proves the SDK floor; 4 attests compiled declarations; 5 records
        # native library alignment for 16 KB pages.
        [int]$ExpectedSchemaVersion = (Get-ReleaseReceiptSchemaVersion),
        # The SBOM itself, when the caller has it: its hash and component count have to be what
        # the receipt records, and with -BundlePath it has to describe that bundle.
        [string]$SbomPath
    )

    function Fail { param([string]$Reason) return [pscustomobject]@{ Valid = $false; Reason = $Reason } }

    if ($null -eq $Receipt) { return Fail 'There is no receipt to check.' }
    if ([int]$Receipt.schemaVersion -ne $ExpectedSchemaVersion) {
        return Fail ("The receipt is schema version $($Receipt.schemaVersion); its release is read at " +
            "version $ExpectedSchemaVersion.")
    }
    if ($Receipt.release.version -ne $ExpectedVersion) {
        return Fail "The receipt is for $($Receipt.release.version), not $ExpectedVersion."
    }
    if ($Receipt.release.tag -ne "v$ExpectedVersion") {
        return Fail "The receipt names tag $($Receipt.release.tag) for version $ExpectedVersion."
    }
    if ($Receipt.release.commit -notmatch '^[0-9a-f]{40}$') {
        return Fail "The receipt has no full commit: $($Receipt.release.commit)"
    }
    if ([long]$Receipt.release.commitTimestamp -le 0) {
        return Fail 'The receipt does not say when the commit it names was made.'
    }
    if ($ExpectedCommit -and $Receipt.release.commit -ne $ExpectedCommit) {
        return Fail ("The receipt describes commit $($Receipt.release.commit); this release is " +
            "$ExpectedCommit.")
    }
    # Against git, not against the receipt's own other field. The bundle stamp check below
    # compares two numbers that both came out of this document, so on its own it proves only
    # that the document agrees with itself.
    if ($ActualCommitTimestamp -gt 0 -and
            [long]$Receipt.release.commitTimestamp -ne $ActualCommitTimestamp) {
        return Fail ("The receipt says commit $($Receipt.release.commit) was made at " +
            "$($Receipt.release.commitTimestamp); git says $ActualCommitTimestamp.")
    }
    if ([int]$Receipt.release.patchCount -ne $ExpectedPatchNames.Count) {
        return Fail ("The receipt counts $($Receipt.release.patchCount) patches; the catalog " +
            "has $($ExpectedPatchNames.Count).")
    }
    if ($Receipt.toolchain.patcherVersion -ne $ExpectedPatcherVersion) {
        return Fail ("The receipt was stamped by patcher $($Receipt.toolchain.patcherVersion); " +
            "the catalog pins $ExpectedPatcherVersion.")
    }
    if ($Receipt.toolchain.managerFloor -ne $ExpectedManagerFloor) {
        return Fail ("The receipt names Manager floor $($Receipt.toolchain.managerFloor); " +
            "the catalog pins $ExpectedManagerFloor.")
    }
    if ($ExpectedSchemaVersion -ge 2) {
        $sbom = $Receipt.sbom
        if ($null -eq $sbom) { return Fail 'The receipt names no SBOM, so nothing records what the bundle carries.' }
        if ([string]$sbom.file -cne "patches-$ExpectedVersion.cdx.json") {
            return Fail ("The receipt names the SBOM $($sbom.file); the one for $ExpectedVersion is " +
                "patches-$ExpectedVersion.cdx.json.")
        }
        if ([string]$sbom.sha256 -cnotmatch '^[0-9A-F]{64}$') {
            return Fail "The receipt records no SHA-256 for $($sbom.file)."
        }
        $sbomCount = 0L
        if (-not [long]::TryParse("$($sbom.components)", [ref]$sbomCount) -or $sbomCount -le 0) {
            return Fail "The receipt counts no component in $($sbom.file)."
        }
    }

    if ($BundlePath) {
        if (-not (Test-Path -LiteralPath $BundlePath -PathType Leaf)) {
            return Fail "The receipt cannot be checked against a bundle that is not there: $BundlePath"
        }
        $actualSize = (Get-Item -LiteralPath $BundlePath).Length
        if ([long]$Receipt.bundle.sizeBytes -ne $actualSize) {
            return Fail ("The receipt says the bundle is $($Receipt.bundle.sizeBytes) bytes; " +
                "$BundlePath is $actualSize.")
        }
        $actualHash = Get-Sha256Hex -Path $BundlePath
        if ([string]$Receipt.bundle.sha256 -ne $actualHash) {
            return Fail ("The receipt says the bundle hashes to $($Receipt.bundle.sha256); " +
                "$BundlePath hashes to $actualHash.")
        }

        $manifest = Get-BundleManifestFacts -BundlePath $BundlePath
        if ($manifest.version -ne $ExpectedVersion) {
            return Fail "The bundle's manifest says version $($manifest.version), not $ExpectedVersion."
        }
        if ($manifest.patcherVersion -ne $ExpectedPatcherVersion) {
            return Fail ("The bundle was stamped by patcher $($manifest.patcherVersion); the " +
                "catalog pins $ExpectedPatcherVersion.")
        }
        if ([long]$Receipt.bundle.timestamp -ne $manifest.timestamp) {
            return Fail ("The receipt says the bundle is stamped $($Receipt.bundle.timestamp); " +
                "$BundlePath is stamped $($manifest.timestamp).")
        }
        # The one fact that makes a published hash reproducible from a tag. patches/build.gradle.kts
        # pins this to the time of the commit it builds, and to 0 when the tree had uncommitted
        # changes as the build started, so anything else means the bundle was built from a
        # different commit, or from a tree with uncommitted changes in it, and nobody can rebuild
        # it from the source the receipt names. v0.28.0 shipped exactly that way. Until 2026-09-26
        # a tree with changes got HEAD's time as well, so a match didn't rule them out. It still
        # can't for an edit made after the build started, which build-release-receipt.ps1 catches
        # by refusing a bundle older than any of its sources.
        $expectedStamp = [long]$Receipt.release.commitTimestamp * 1000
        if ($manifest.timestamp -ne $expectedStamp) {
            return Fail ("The bundle is stamped $($manifest.timestamp) but the commit it is " +
                "attributed to was made at $expectedStamp. It was built from a different " +
                "commit, or from a tree that had uncommitted changes.")
        }
    }

    if ($SbomPath) {
        if ($ExpectedSchemaVersion -lt 2) { return Fail "A schema $ExpectedSchemaVersion receipt names no SBOM to hold $SbomPath to." }
        if (-not (Test-Path -LiteralPath $SbomPath -PathType Leaf)) {
            return Fail "The receipt cannot be checked against an SBOM that is not there: $SbomPath"
        }
        $actualSbomHash = Get-Sha256Hex -Path $SbomPath
        if ([string]$Receipt.sbom.sha256 -ne $actualSbomHash) {
            return Fail ("The receipt says $($Receipt.sbom.file) hashes to $($Receipt.sbom.sha256); " +
                "$SbomPath hashes to $actualSbomHash.")
        }
        try {
            $document = Read-ReleaseSbom -Path $SbomPath
        } catch {
            return Fail "The SBOM the receipt names can't be read: $($_.Exception.Message)"
        }
        if ($document.Components.Count -ne [long]$Receipt.sbom.components) {
            return Fail ("The receipt counts $($Receipt.sbom.components) components in $($Receipt.sbom.file); " +
                "it lists $($document.Components.Count).")
        }
        if ($BundlePath) {
            $bound = Test-ReleaseSbom -Sbom $document -BundlePath $BundlePath -BundleName ([string]$Receipt.bundle.file)
            if (-not $bound.Valid) { return Fail $bound.Reason }
        }
    }

    # Nulls dropped first. A receipt with the key missing altogether gives $null here, and
    # @($null) is an array holding one null, so the count guard below would walk past a truncated
    # document and then blame the nameless entry it found instead of the missing section.
    $payloads = @(@($Receipt.extension.dexPayloads) | Where-Object { $null -ne $_ })
    if ($payloads.Count -eq 0) {
        return Fail 'The receipt records no extension DEX payload, so it identifies no extension.'
    }
    foreach ($payload in $payloads) {
        if (-not $payload.name) { return Fail 'A recorded DEX payload has no name.' }
        if ([long]$payload.sizeBytes -le 0) {
            return Fail "The recorded DEX payload $($payload.name) is empty."
        }
        if ([string]$payload.sha256 -notmatch '^[0-9A-F]{64}$') {
            return Fail "The recorded DEX payload $($payload.name) has no SHA-256."
        }
    }

    $targets = @(@($Receipt.targets) | Where-Object { $null -ne $_ })
    if ($targets.Count -eq 0) { return Fail 'The receipt records no target, so nothing was proved.' }

    $expected = [System.Collections.Generic.HashSet[string]]::new(
        [string[]]$ExpectedPatchNames, [System.StringComparer]::Ordinal)
    $produced = New-Object System.Collections.Generic.List[string]
    $provedVersions = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::Ordinal)
    # What Test-DeclaredBuild (patch-target.ps1) reads.
    $declaredTarget = [pscustomobject]@{
        PackageVersions = $ExpectedPackageVersions
        PackageVersionCodes = if ($null -ne $ExpectedPackageVersionCodes) { $ExpectedPackageVersionCodes } else { @{} }
    }
    foreach ($target in $targets) {
        $label = "$($target.source.package) $($target.source.versionName)"
        if ([string]$target.source.sha256 -notmatch '^[0-9A-F]{64}$') {
            return Fail "The receipt records no source APK hash for $label."
        }
        if ([string]$target.source.package -ne $ExpectedPackageName) {
            return Fail ("The receipt records a run against $($target.source.package); the " +
                "catalog targets $ExpectedPackageName.")
        }
        if ([string]::IsNullOrWhiteSpace([string]$target.source.versionName)) {
            return Fail "The receipt records a $ExpectedPackageName run with no version name."
        }
        if ($ExpectedSchemaVersion -ge 3) {
            $sdk = $target.PSObject.Properties['sdk']
            if ($null -eq $sdk -or $null -eq $sdk.Value) {
                return Fail "The receipt records no binary SDK facts for $label."
            }
            $floor = Test-PatchedMinSdk -StockMinSdk $sdk.Value.stockMinSdk -PatchedMinSdk $sdk.Value.patchedMinSdk
            if (-not $floor.Valid) { return Fail "${label}: $($floor.Reason)" }
        }
        # Whether the CLI was told to ignore the declared version. Recorded as a boolean by the
        # builder; a receipt that leaves it out cannot say which of its runs were the real one.
        $forcedProperty = $target.source.PSObject.Properties['forced']
        if ($null -eq $forcedProperty -or $forcedProperty.Value -isnot [bool]) {
            return Fail "The receipt does not say whether $label was patched under -f."
        }
        $atDeclaredVersion = Test-DeclaredBuild -Target $declaredTarget -VersionName ([string]$target.source.versionName) `
            -VersionCode ([string]$target.source.versionCode)
        if ($forcedProperty.Value -eq $atDeclaredVersion) {
            return Fail ("The receipt says $label (version code $($target.source.versionCode)) was " +
                $(if ($forcedProperty.Value) { 'forced past' } else { 'patched without -f at' }) +
                " a declared build, but the catalog declares $(Format-DeclaredBuilds -Target $declaredTarget).")
        }
        if ($atDeclaredVersion) { [void]$provedVersions.Add([string]$target.source.versionName) }
        $verdicts = @($target.patches)
        if ($verdicts.Count -ne $ExpectedPatchNames.Count) {
            return Fail ("The receipt records $($verdicts.Count) patch verdicts for $label; " +
                "the catalog has $($ExpectedPatchNames.Count).")
        }
        $seen = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::Ordinal)
        foreach ($verdict in $verdicts) {
            $name = [string]$verdict.name
            if (-not $expected.Contains($name)) {
                return Fail "The receipt reports $label patch $name, which the catalog does not list."
            }
            if (-not $seen.Add($name)) {
                return Fail "The receipt reports $label patch $name twice."
            }
            if (-not $verdict.applied) {
                return Fail "The receipt reports $label patch $name as not applied."
            }
        }
        if ($ExpectedSchemaVersion -ge 4) {
            if ($null -eq $target.manifest -or $null -eq $target.manifest.stock -or $null -eq $target.manifest.patched) {
                return Fail "The receipt records no compiled manifest facts for $label."
            }
            $manifestCheck = Test-ManifestDelta -Stock $target.manifest.stock -Patched $target.manifest.patched `
                -SelectedPatchNames $ExpectedPatchNames -ApprovedManifestDelta $ApprovedManifestDelta
            if (-not $manifestCheck.Valid) { return Fail "${label}: $($manifestCheck.Reason)" }
            if ($target.manifest.stock.minSdk -ne $target.sdk.stockMinSdk -or
                $target.manifest.patched.minSdk -ne $target.sdk.patchedMinSdk) {
                return Fail "The compiled manifest and recorded SDK facts disagree for $label."
            }
            foreach ($field in @('package', 'versionName', 'versionCode')) {
                if ([string]$target.manifest.stock.$field -cne [string]$target.source.$field) {
                    return Fail "The compiled stock manifest and source $field disagree for $label."
                }
            }
            if ($null -eq $target.manifestDelta) { return Fail "The receipt records no manifest delta for $label." }
            foreach ($property in $manifestCheck.Delta.PSObject.Properties) {
                $recorded = $target.manifestDelta.PSObject.Properties[$property.Name]
                if ($null -eq $recorded -or $recorded.Value -isnot [array] -or
                    @($recorded.Value | Where-Object { $_ -isnot [string] -or [string]::IsNullOrWhiteSpace($_) }).Count -gt 0) {
                    return Fail "The receipt records no valid $($property.Name) manifest delta array for $label."
                }
                if (@(Compare-Sets -Left $recorded.Value -Right $property.Value -PreserveDuplicates).Count -gt 0 -or
                    @(Compare-Sets -Left $property.Value -Right $recorded.Value -PreserveDuplicates).Count -gt 0) {
                    return Fail "The recorded $($property.Name) manifest delta disagrees with compiled facts for $label."
                }
            }
            if ($ExpectedSchemaVersion -ge 5) {
                $alignmentProperty = $target.PSObject.Properties['nativeAlignment']
                $alignment = Test-NativeAlignmentRecord -Record $(if ($alignmentProperty) { $alignmentProperty.Value } else { $null }) `
                    -StockManifest $target.manifest.stock -PatchedManifest $target.manifest.patched -Label $label
                if (-not $alignment.Valid) { return $alignment }
            }
        } else {
            foreach ($entry in ConvertTo-ManifestDeltaEntries -Delta $target.manifestDelta -SchemaVersion $ExpectedSchemaVersion) {
                $produced.Add($entry)
            }
        }
    }
    # Every declared version, not just one of them. With two declared, a receipt that ran only
    # the newest still found one declared target, and the release would claim a build nothing
    # in it had patched.
    $unproved = @($ExpectedPackageVersions | Where-Object { -not $provedVersions.Contains([string]$_) })
    if ($unproved.Count -gt 0) {
        $ran = @($targets | ForEach-Object { [string]$_.source.versionName }) -join ', '
        return Fail ("No target in the receipt is the declared $ExpectedPackageName " +
            "$($unproved -join ', ') patched without -f; it only records $ran.")
    }
    if ($ExpectedSchemaVersion -ge 4) { return [pscustomobject]@{ Valid = $true; Reason = $null } }

    # A PowerShell function that returns an empty array hands back nothing, so an allowlist with
    # no entries arrives here as $null, and @($null) is an array holding one null. Left alone,
    # that null is an approved entry no delta produces and every clean run fails on it.
    $approvedEntries = @(@($ApprovedManifestDelta) | Where-Object { -not [string]::IsNullOrWhiteSpace($_) })
    $approved = [System.Collections.Generic.HashSet[string]]::new(
        [string[]]$approvedEntries, [System.StringComparer]::Ordinal)
    $unapproved = @(@($produced | Sort-Object -Unique -CaseSensitive) | Where-Object { -not $approved.Contains($_) })
    if ($unapproved.Count -gt 0) {
        return Fail ('The patched manifest changed in ways nobody reviewed: ' +
            ($unapproved -join ', '))
    }
    $seenEntries = [System.Collections.Generic.HashSet[string]]::new(
        [string[]]@($produced), [System.StringComparer]::Ordinal)
    $stale = @($approvedEntries | Where-Object { -not $seenEntries.Contains($_) })
    if ($stale.Count -gt 0) {
        return Fail ('The manifest delta allowlist approves changes no patch makes any more: ' +
            ($stale -join ', '))
    }

    return [pscustomobject]@{ Valid = $true; Reason = $null }
}

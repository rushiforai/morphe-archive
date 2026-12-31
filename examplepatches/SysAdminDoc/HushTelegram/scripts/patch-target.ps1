<#
.SYNOPSIS
    Read the app target and the exact versions shared by every patch in a generated catalog, with
    the version codes the catalog pins them to.

.DESCRIPTION
    Device patching, fixture verification, heap measurements and release validation all need
    the package and version that the bundle supports. Keeping that fact in patches-list.json,
    which is generated from AppCompatibilities.kt, prevents those callers from drifting apart.
#>

function Get-PatchTargets {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory = $true)][object]$PatchList,
        # The packages only some patches declare (Plus Messenger) instead, in the same shape. They're
        # held to the same rules, but no release script takes one for a target unless it asks.
        [switch]$Partial
    )

    $patches = @($PatchList.patches)
    if ($patches.Count -eq 0) { throw 'patches-list.json contains no patches.' }

    $targets = @{}
    # The version codes the first patch to name each package pins its builds to, by version name.
    $targetCodes = @{}
    $targetSignatures = @{}
    # The first patch to name each package, and the builds it declared. Every other patch has to
    # declare the same ones: a build only some patches support is one the bundle can't fully patch,
    # and a union of them would hand the release scripts that build as a declared target.
    $declaredBy = @{}
    # How many patches name each package. A target is a package every patch declares: Plus Messenger
    # is declared by most patches but not the few that only fit Telegram's own builds, so it's
    # patched by Manager users without being a release target the scripts verify every patch on.
    $declareCount = @{}
    foreach ($patch in $patches) {
        if ($null -eq $patch) { throw 'patches-list.json contains a null patch.' }
        $nameProperty = $patch.PSObject.Properties['name']
        $patchName = if ($null -ne $nameProperty -and -not [string]::IsNullOrWhiteSpace([string]$nameProperty.Value)) {
            [string]$nameProperty.Value
        } else {
            '<unnamed patch>'
        }
        $compatible = $patch.PSObject.Properties['compatiblePackages']
        if ($null -eq $compatible -or $null -eq $compatible.Value) {
            throw "$patchName has no compatible package in patches-list.json."
        }
        $packages = @($compatible.Value.PSObject.Properties)
        if ($packages.Count -eq 0) {
            throw "$patchName has no compatible package in patches-list.json."
        }
        foreach ($packageName in @($packages.Name | Sort-Object -Unique)) {
            $declareCount[$packageName] = 1 + [int]$declareCount[$packageName]
        }
        foreach ($property in $packages) {
            $versions = @($property.Value | ForEach-Object { [string]$_ } |
                Where-Object { -not [string]::IsNullOrWhiteSpace($_) })
            if ($versions.Count -eq 0) {
                throw "$patchName has no exact compatible version for $($property.Name)."
            }
            # The version codes its compatibility block pins each of those builds to. APKMirror
            # lists several arm64 builds of one Telegram version, each with its own dex, so the name
            # alone doesn't say which of them the patches were proved on. A patch that pins none is
            # read by the name, as before.
            $codes = @{}
            $signatures = @()
            $compatibility = $patch.PSObject.Properties['compatibility']
            foreach ($entry in @(if ($null -ne $compatibility) { $compatibility.Value })) {
                if ($null -eq $entry -or [string]$entry.packageName -ne $property.Name) { continue }
                $signatures += @($entry.signatures | Where-Object { $_ } | ForEach-Object { ([string]$_).ToLowerInvariant() })
                foreach ($appTarget in @($entry.targets)) {
                    if ($null -eq $appTarget -or $null -eq $appTarget.versionCodes) { continue }
                    $version = [string]$appTarget.version
                    $pinned = @($appTarget.versionCodes.PSObject.Properties | ForEach-Object { [string]$_.Value })
                    $codes[$version] = @(@($codes[$version]) + $pinned | Where-Object { $_ } | Sort-Object -Unique)
                }
            }
            $signatures = @($signatures | Sort-Object -Unique)
            if (@($signatures | Where-Object { $_ -notmatch '^[0-9a-f]{64}$' }).Count -gt 0) {
                throw "$patchName declares an invalid signing certificate for $($property.Name)."
            }
            $declared = @(foreach ($version in @($versions | Sort-Object -Unique)) {
                if ($codes.ContainsKey($version)) { "$version ($($codes[$version] -join ', '))" } else { $version }
            }) -join ', '
            if (-not $targets.ContainsKey($property.Name)) {
                $targets[$property.Name] = $versions
                $targetCodes[$property.Name] = $codes
                $targetSignatures[$property.Name] = $signatures
                $declaredBy[$property.Name] = @($patchName, $declared)
            } elseif ($declaredBy[$property.Name][1] -ne $declared) {
                throw ("Every patch has to declare the same $($property.Name) builds: " +
                    "$($declaredBy[$property.Name][0]) declares $($declaredBy[$property.Name][1]), " +
                    "but $patchName declares $declared.")
            } elseif (($targetSignatures[$property.Name] -join ',') -cne ($signatures -join ',')) {
                throw "Every patch has to declare the same signing certificates for $($property.Name)."
            }
        }
    }

    $packages = @($targets.Keys | Where-Object { $declareCount[$_] -eq $patches.Count } | Sort-Object)
    if ($packages.Count -eq 0) {
        throw ("Every patch has to declare the same packages, but no package is declared by all " +
            "$($patches.Count) patches: $(@($targets.Keys | Sort-Object) -join ', ').")
    }
    $partialPackages = @($targets.Keys | Where-Object { $declareCount[$_] -lt $patches.Count } | Sort-Object)
    foreach ($partialPackage in $partialPackages) {
        Write-Verbose "$partialPackage is declared by $($declareCount[$partialPackage]) of $($patches.Count) patches, so it isn't a release target."
    }
    if ($Partial) { $packages = $partialPackages }
    foreach ($packageName in @($packages | Sort-Object @{ Expression = { $_ -cne 'org.telegram.messenger.web' } }, { $_ })) {
    # Every version the catalog declares, newest first. Telegram moves a release a week, so the
    # bundle declares the build it was last proved on and can keep the one before it; the newest is
    # the one a device build and the README name. Compared part by part as numbers, every part:
    # Telegram's versions have three (12.10.6), but a fork with a longer scheme sorts fine too, and
    # two builds that only differ past where one of them runs out of parts sort the shorter one
    # lower, the way 12.10 sorts below 12.10.0.
    $declared = @($targets[$packageName] | Sort-Object -Unique)
    if ($declared.Count -eq 0) {
        throw "No compatible version for $packageName."
    }
    foreach ($version in $declared) {
        if ($version -notmatch '^\d+(?:\.\d+)*$') {
            throw "$packageName is declared at $version, which isn't a version of dotted numbers."
        }
    }
    $width = ($declared | ForEach-Object { @($_ -split '\.').Count } | Measure-Object -Maximum).Maximum
    # One sort key per part, a missing part below any number, so 449.0.0.54 comes after 449.0.0.54.0.
    $keys = @(0..($width - 1) | ForEach-Object {
        $part = $_
        { $parts = @($_ -split '\.'); if ($part -lt $parts.Count) { [decimal]$parts[$part] } else { [decimal]-1 } }.GetNewClosure()
    })
    $versions = @($declared | Sort-Object -Descending -Property $keys)
    # Every declared version has an entry, empty when the catalog pins it to no code.
    $versionCodes = @{}
    foreach ($version in $versions) {
        $versionCodes[$version] = [string[]]@($targetCodes[$packageName][$version] | Where-Object { $_ })
    }
    [pscustomobject]@{
        PackageName = $packageName
        PackageVersion = $versions[0]
        PackageVersions = [string[]]$versions
        PackageVersionCodes = $versionCodes
        PackageSignatures = [string[]]$targetSignatures[$packageName]
    }
    }
}

function Get-PatchTarget {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory = $true)][object]$PatchList,
        [string]$PackageName,
        # The one package only some patches declare, Plus Messenger, with the patches that declare it.
        # The shared Hush release driver asks for it by this name (TikTok Lite in Hushfeed): it applies
        # those patches to it at release and doesn't walk it.
        [switch]$Lite
    )
    if ($Lite) {
        $partials = @(Get-PatchTargets -PatchList $PatchList -Partial)
        if ($partials.Count -ne 1) {
            throw "Expected one package only some patches declare, found $(if ($partials.Count) { $partials.PackageName -join ', ' } else { 'none' })."
        }
        $partialTarget = $partials[0]
        $partialTarget | Add-Member -NotePropertyName PatchNames -NotePropertyValue ([string[]]@(Get-PackagePatchNames -PatchList $PatchList -PackageName $partialTarget.PackageName))
        return $partialTarget
    }
    $targets = @(Get-PatchTargets -PatchList $PatchList)
    if ([string]::IsNullOrWhiteSpace($PackageName)) {
        # Adding the Play build must not switch existing device and release commands to a different app.
        if (@($targets | Where-Object { $_.PackageName -ceq 'org.telegram.messenger.web' }).Count -eq 1) {
            $PackageName = 'org.telegram.messenger.web'
        } elseif ($targets.Count -eq 1) {
            $PackageName = $targets[0].PackageName
        } else {
            throw 'The catalog has no default web target. Pass an exact -PackageName.'
        }
    }
    $selected = @($targets | Where-Object { $_.PackageName -ceq $PackageName })
    if ($selected.Count -ne 1) {
        throw "The catalog does not declare package $PackageName. It declares $($targets.PackageName -join ', ')."
    }
    return $selected[0]
}

function Get-PackagePatchNames {
    <# The names of the patches that declare -PackageName, in catalog order. #>
    param([Parameter(Mandatory = $true)][object]$PatchList, [Parameter(Mandatory = $true)][string]$PackageName)

    return @($PatchList.patches | Where-Object {
        $_.compatiblePackages -and $null -ne $_.compatiblePackages.PSObject.Properties[$PackageName]
    } | ForEach-Object { [string]$_.name })
}

function Get-DeclaredPatchTargets {
    <#
    .SYNOPSIS
        Every Telegram build the release patches and walks, telegram.org's first, each with the
        patches that declare it.
    .DESCRIPTION
        The shared Hush release driver reads its targets this way in every repo: Get-PatchTargets'
        answer plus PatchNames. Plus Messenger isn't one of them; Get-PatchTarget -Lite gives it.
    #>
    [CmdletBinding()]
    param([Parameter(Mandatory = $true)][object]$PatchList)

    foreach ($target in @(Get-PatchTargets -PatchList $PatchList)) {
        [pscustomobject]@{
            PackageName = $target.PackageName
            PackageVersion = $target.PackageVersion
            PackageVersions = [string[]]@($target.PackageVersions)
            PackageVersionCodes = $target.PackageVersionCodes
            PackageSignatures = $target.PackageSignatures
            PatchNames = [string[]]@(Get-PackagePatchNames -PatchList $PatchList -PackageName $target.PackageName)
        }
    }
}

function Get-UpdatePatchNames {
    <#
    .SYNOPSIS
        Every patch the catalog lists that keeps the app's own ID, in catalog order.
    .DESCRIPTION
        A patch with an option keyed packageName installs the app as a copy under another ID, which
        is how Morphe Manager tells a copy too. A build with everything in it is held to the
        original's ID and goes on over it, so that patch stays out and is checked on its own.
    #>
    param([object]$PatchList)

    return @($PatchList.patches | Where-Object {
        $options = $_.PSObject.Properties['options']
        $null -eq $options -or @(@($options.Value) | Where-Object { $_ -and $_.key -ceq 'packageName' }).Count -eq 0
    } | ForEach-Object { [string]$_.name })
}

function Get-VendorFixtureName {
    param(
        [Parameter(Mandatory = $true)]$Target,
        [Parameter(Mandatory = $true)][string]$VersionName,
        [Parameter(Mandatory = $true)][string]$VersionCode
    )
    $prefix = switch -CaseSensitive ($Target.PackageName) {
        'org.telegram.messenger.web' { 'telegram-web' }
        'org.telegram.messenger' { 'telegram-play' }
        'org.telegram.plus' { 'plus' }
        default { throw "Patch verification has no retained fixture naming rule for $($Target.PackageName)." }
    }
    if (-not (Test-DeclaredBuild -Target $Target -VersionName $VersionName -VersionCode $VersionCode)) {
        throw "$($Target.PackageName) $VersionName ($VersionCode) is not a declared build."
    }
    return "$prefix-$VersionName-$VersionCode.apk"
}

function Find-DefaultVendorApk {
    <#
    .SYNOPSIS
        The declared build of -Target's newest version in -FixtureDirectory, $null when there's
        none or no folder. More than one is refused: which one a run patched has to be exact.
    #>
    param([Parameter(Mandatory = $true)]$Target, [string]$FixtureDirectory)
    if (-not $FixtureDirectory -or -not (Test-Path -LiteralPath $FixtureDirectory -PathType Container)) { return $null }
    $fixtureNames = @(foreach ($code in @($Target.PackageVersionCodes[$Target.PackageVersion])) {
        Get-VendorFixtureName -Target $Target -VersionName $Target.PackageVersion -VersionCode $code
    })
    $matching = @(Get-ChildItem -LiteralPath $FixtureDirectory -File |
        Where-Object { $fixtureNames -ccontains $_.Name })
    if ($matching.Count -gt 1) { throw 'More than one declared default fixture is present. Pass an exact -Apk.' }
    if ($matching.Count -eq 1) { return $matching[0].FullName }
    return $null
}

function Test-DeclaredBuild {
    <#
    .SYNOPSIS
        Whether an APK is one of the builds a catalog declares.
    .DESCRIPTION
        Its version name has to be declared, and so does its version code wherever the catalog pins
        codes to that name. Another arm64 build of Telegram 12.10.6 shares the declared name and was
        never proved, so only a declared build is patched without -f, and only a run of one proves
        a release. Takes Get-PatchTarget's answer, or anything carrying its PackageVersions and
        PackageVersionCodes.
    #>
    param(
        [Parameter(Mandatory = $true)]$Target,
        [string]$VersionName,
        [string]$VersionCode
    )

    if (@($Target.PackageVersions) -cnotcontains $VersionName) { return $false }
    $pinned = @($Target.PackageVersionCodes[$VersionName] | Where-Object { $_ })
    return ($pinned.Count -eq 0 -or $pinned -ccontains $VersionCode)
}

function Format-DeclaredBuilds {
    # The declared builds the way a refusal names them: 12.10.6 (71129), 12.10.5 (71077).
    param([Parameter(Mandatory = $true)]$Target)

    $named = foreach ($version in @($Target.PackageVersions)) {
        $pinned = @($Target.PackageVersionCodes[$version] | Where-Object { $_ })
        if ($pinned.Count -gt 0) { "$version ($($pinned -join ' or '))" } else { $version }
    }
    return (@($named) -join ', ')
}

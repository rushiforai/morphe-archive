[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$DecodedDirectory,

    [ValidateSet('1.10.4', '1.13.1')]
    [string]$Version = '1.10.4'
)

$ErrorActionPreference = 'Stop'

$workspace = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..\..')).Path
$decoded = (Resolve-Path -LiteralPath $DecodedDirectory).Path
$patchName = if ($Version -eq '1.10.4') { 'patch.patch' } else { "patch-$Version.patch" }
$patch = Join-Path $PSScriptRoot $patchName
$decodedRelative = [IO.Path]::GetRelativePath($workspace, $decoded).Replace('\', '/') + '/'

if ($decodedRelative.StartsWith('../', [StringComparison]::Ordinal)) {
    throw "The decoded directory must be inside the repository: $decoded"
}
if (-not (Test-Path -LiteralPath $patch)) {
    throw "The addon-reordering diff does not exist: $patch"
}

Push-Location $workspace
try {
    & git apply --check --ignore-space-change "--directory=$decodedRelative" $patch
    if ($LASTEXITCODE -ne 0) {
        throw 'The addon-reordering patch is incompatible with this decoded APK.'
    }

    & git apply --ignore-space-change "--directory=$decodedRelative" $patch
    if ($LASTEXITCODE -ne 0) {
        throw 'Failed to apply the addon-reordering patch.'
    }
}
finally {
    Pop-Location
}

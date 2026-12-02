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
$patch = Join-Path $PSScriptRoot 'patch.patch'
$decodedRelative = [IO.Path]::GetRelativePath($workspace, $decoded).Replace('\', '/') + '/'

if ($decodedRelative.StartsWith('../', [StringComparison]::Ordinal)) {
    throw "The decoded directory must be inside the repository: $decoded"
}
if ($Version -eq '1.10.4') {
    Push-Location $workspace
    try {
        & git apply --check --ignore-space-change "--directory=$decodedRelative" $patch
        if ($LASTEXITCODE -ne 0) { throw 'Incompatible 1.10.4 manifest.' }
        & git apply --ignore-space-change "--directory=$decodedRelative" $patch
        if ($LASTEXITCODE -ne 0) { throw 'Failed to apply the 1.10.4 identity diff.' }
    }
    finally {
        Pop-Location
    }
}
else {
    $path = Join-Path $decoded 'AndroidManifest.xml'
    $xml = [xml]::new()
    $xml.PreserveWhitespace = $true
    $xml.Load($path)
    $ns = 'http://schemas.android.com/apk/res/android'
    $manifest = $xml.DocumentElement
    if ($manifest.GetAttribute('package') -cne 'com.stremio.one') { throw 'Unexpected stock package.' }
    $manifest.SetAttribute('package', 'com.stremio.morphe')
    $manifest.SelectSingleNode('application').SetAttribute('label', $ns, 'Stremio Morphe') | Out-Null
    foreach ($node in $manifest.SelectNodes('permission')) {
        $original = $node.GetAttribute('name', $ns)
        if (!$original.StartsWith('com.stremio.one.')) { throw "Unexpected permission: $original" }
        $renamed = $original.Replace('com.stremio.one.', 'com.stremio.morphe.')
        $references = @($manifest.SelectNodes('uses-permission') | Where-Object { $_.GetAttribute('name', $ns) -ceq $original })
        if (!$references.Count) { throw "Missing permission reference: $original" }
        foreach ($reference in @($node) + $references) { $reference.SetAttribute('name', $ns, $renamed) | Out-Null }
    }
    foreach ($provider in $manifest.SelectNodes('application/provider')) {
        $authorities = foreach ($name in $provider.GetAttribute('authorities', $ns).Split(';')) {
            if (!$name.StartsWith('com.stremio.one.')) { throw "Unexpected provider authority: $name" }
            $name.Replace('com.stremio.one.', 'com.stremio.morphe.')
        }
        $provider.SetAttribute('authorities', $ns, ($authorities -join ';')) | Out-Null
    }
    $xml.Save($path)
}

$providerClass = @(Get-ChildItem -Path (Join-Path $decoded 'smali*/com/stremio/tv/providers/MediaContentProvider.smali') -File)
if ($providerClass.Count -ne 1) { throw 'Expected one MediaContentProvider class.' }
$patterns = @{
    (Join-Path $decoded 'res/xml/searchable.xml') = 'android:searchSuggestAuthority="com\.stremio\.one\.content"'
    $providerClass[0].FullName = '(?m)^\s*const-string(?:/jumbo)?\s+v\d+, "com\.stremio\.one\.content"'
}
foreach ($target in $patterns.Keys) {
    $content = [IO.File]::ReadAllText($target)
    $hits = [regex]::Matches($content, $patterns[$target])
    if ($hits.Count -ne 1) {
        throw "Unexpected search authority references in $target"
    }
    $from = $hits[0].Value
    [IO.File]::WriteAllText($target, $content.Replace($from, $from.Replace('com.stremio.one.content', 'com.stremio.morphe.content')))
}

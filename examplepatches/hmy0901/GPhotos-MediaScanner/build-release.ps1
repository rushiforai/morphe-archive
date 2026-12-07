$ErrorActionPreference = "Stop"

Write-Host "=== Building Morphe Google Photos Independent Media Scanner (.mpp) ==="
.\gradlew.bat buildAndroid generatePatchesList test --no-daemon

$mppFile = Get-ChildItem -Path "patches\build\libs\patches-*.mpp" | Where-Object { $_.Name -notmatch "sources|javadoc" } | Select-Object -First 1
if (-not $mppFile) {
    throw "Failed to locate built .mpp bundle under patches/build/libs/"
}

New-Item -ItemType Directory -Force -Path "release" | Out-Null
$destMpp = Join-Path "release" $mppFile.Name
Copy-Item -Path $mppFile.FullName -Destination $destMpp -Force

$hash = (Get-FileHash -Path $destMpp -Algorithm SHA256).Hash.ToLower()
"$hash  $($mppFile.Name)" | Set-Content -Path "release\SHA256SUMS.txt" -Encoding UTF8

Write-Host "Release bundle copied to: $destMpp"
Write-Host "SHA-256: $hash"

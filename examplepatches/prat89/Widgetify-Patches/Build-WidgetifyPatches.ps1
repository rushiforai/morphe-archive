$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$version = '9.9.4'
$expected = 'b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b'
$cache = Join-Path $env:LOCALAPPDATA 'WidgetifyPatches\BuildTools'
New-Item -ItemType Directory -Force $cache | Out-Null
$env:GRADLE_USER_HOME = Join-Path $cache 'gradle-user-home'
$gradle = Join-Path $cache "gradle-$version\bin\gradle.bat"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'JDK 21 is required. Set JAVA_HOME and PATH.' }
if (-not (Test-Path $gradle)) {
    $archive = Join-Path $cache "gradle-$version-bin.zip"
    if (-not (Test-Path $archive)) {
        Invoke-WebRequest -Uri "https://services.gradle.org/distributions/gradle-$version-bin.zip" -OutFile $archive
    }
    if ((Get-FileHash $archive -Algorithm SHA256).Hash.ToLowerInvariant() -ne $expected) {
        Remove-Item $archive -Force
        throw 'Gradle archive SHA-256 mismatch; run again to redownload.'
    }
    Expand-Archive $archive -DestinationPath $cache -Force
}
& $gradle ':patches:buildAndroid' '--stacktrace'
if ($LASTEXITCODE -ne 0) { throw "Gradle failed ($LASTEXITCODE)." }
$mpp = Get-Item 'patches\build\libs\Widgetify-Patches-1.0.0.mpp' -ErrorAction SilentlyContinue
if (-not $mpp) { throw 'No .mpp generated.' }
$out = Join-Path $env:USERPROFILE 'Downloads\Widgetify-Patches-1.0.0.mpp'
Copy-Item $mpp.FullName $out -Force
Write-Host "MPP: $out"

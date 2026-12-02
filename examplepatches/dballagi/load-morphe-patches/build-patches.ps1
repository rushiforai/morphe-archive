param(
    [Parameter(Mandatory = $true)]
    [string]$JavaHome,
    [string]$AndroidSdk = "$env:LOCALAPPDATA\Android\Sdk",
    [string]$ToolsDirectory = "$PSScriptRoot\build\tools",
    [switch]$RunTests
)

$ErrorActionPreference = 'Stop'
$configuration = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'bundle.json') -Raw | ConvertFrom-Json
$version = $configuration.version
$repository = $configuration.repository
if ($version -notmatch '^(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)$') {
    throw 'bundle.json must specify a stable major.minor.patch version.'
}
if ($repository -notmatch '^[A-Za-z0-9][A-Za-z0-9-]*/[A-Za-z0-9._-]+$') {
    throw 'bundle.json must specify a GitHub owner/repository.'
}
$java = Join-Path $JavaHome 'bin\java.exe'
$jar = Join-Path $JavaHome 'bin\jar.exe'
$javac = Join-Path $JavaHome 'bin\javac.exe'
foreach ($tool in @($java, $jar, $javac)) {
    if (-not (Test-Path -LiteralPath $tool -PathType Leaf)) {
        throw "Required JDK tool not found: $tool"
    }
}
$javaVersion = & $java --version
if ($LASTEXITCODE -ne 0 -or ($javaVersion[0] -notmatch ' (\d+)') -or [int]$Matches[1] -lt 21) {
    throw 'Morphe Desktop requires JDK 21 or newer. Pass its location with -JavaHome.'
}
$buildTools = Get-ChildItem (Join-Path $AndroidSdk 'build-tools') -Directory |
    Where-Object { $_.Name -match '^\d+\.\d+\.\d+$' } |
    Sort-Object { [version]$_.Name } -Descending | Select-Object -First 1
$platform = Get-ChildItem (Join-Path $AndroidSdk 'platforms') -Directory |
    Where-Object { $_.Name -match '^android-\d+$' } |
    Sort-Object { [int]($_.Name -replace '^android-', '') } -Descending | Select-Object -First 1
if (-not $buildTools -or -not $platform) {
    throw "Android SDK build-tools and a platform are required at $AndroidSdk."
}
$d8 = Join-Path $buildTools.FullName 'lib\d8.jar'
$androidJar = Join-Path $platform.FullName 'android.jar'
foreach ($tool in @($d8, $androidJar)) {
    if (-not (Test-Path -LiteralPath $tool -PathType Leaf)) {
        throw "Android SDK file not found: $tool"
    }
}

function Get-ToolFile([string]$Name, [string]$Url, [string]$Sha256) {
    $target = Join-Path $ToolsDirectory $Name
    if (-not (Test-Path -LiteralPath $target -PathType Leaf)) {
        Invoke-WebRequest -UseBasicParsing -Uri $Url -OutFile "$target.download"
        Move-Item -LiteralPath "$target.download" -Destination $target
    }
    if ($Sha256 -and (Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash -ne $Sha256) {
        throw "Checksum mismatch for $target. Remove that cached file and retry."
    }
    return $target
}

function Invoke-Checked([string]$Executable, [string[]]$Arguments) {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$Executable exited with code $LASTEXITCODE."
    }
}

$build = Join-Path $PSScriptRoot 'build'
$classes = Join-Path $build 'bbc-classes'
$dex = Join-Path $build 'bbc-dex'
$libs = Join-Path $build 'libs'
New-Item -ItemType Directory -Force -Path $ToolsDirectory, $classes, $dex, $libs | Out-Null
$cli = Get-ToolFile 'morphe-desktop-2.0.0-all.jar' 'https://github.com/MorpheApp/morphe-desktop/releases/download/v2.0.0/morphe-desktop-2.0.0-all.jar'
$compilerZip = Get-ToolFile 'kotlin-compiler-2.4.21.zip' 'https://github.com/JetBrains/kotlin/releases/download/v2.4.21/kotlin-compiler-2.4.21.zip'
$kotlinHome = Join-Path $ToolsDirectory 'kotlin-compiler\kotlinc'
if (-not (Test-Path -LiteralPath (Join-Path $kotlinHome 'lib\kotlin-compiler.jar'))) {
    Expand-Archive -LiteralPath $compilerZip -DestinationPath (Join-Path $ToolsDirectory 'kotlin-compiler') -Force
}
$compilerArgs = @(
    '-cp', (Join-Path $kotlinHome 'lib\*'), 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler',
    '-no-stdlib', '-no-reflect', '-jvm-target', '17', '-language-version', '2.2', '-api-version', '2.2'
)
$source = Join-Path $PSScriptRoot 'src\main\kotlin'
$patchSources = @(Get-ChildItem -LiteralPath $source -Filter '*.kt' -Recurse -File |
    Sort-Object FullName | ForEach-Object { $_.FullName })
# Remove stale compiled exports when patches move between packages.
Get-ChildItem -LiteralPath $classes -Recurse -File |
    ForEach-Object { Remove-Item -LiteralPath $_.FullName }
Invoke-Checked $java ($compilerArgs + @(
    '-classpath', $cli, '-d', $classes
) + $patchSources)
$jvmJar = Join-Path $build 'bbc-compiled.jar'
Invoke-Checked $jar @('--create', '--file', $jvmJar, '-C', $classes, '.')
Invoke-Checked $java @(
    '-cp', $d8, 'com.android.tools.r8.D8', '--release', '--min-api', '26',
    '--lib', $androidJar, '--classpath', $cli, '--output', $dex, $jvmJar
)
foreach ($app in @('bbc', 'evie')) {
    $extensionClasses = Join-Path $build "$app-extension-classes"
    $extensionDex = Join-Path $build "$app-extension-dex"
    New-Item -ItemType Directory -Force -Path $extensionClasses, $extensionDex | Out-Null
    Get-ChildItem -LiteralPath $extensionClasses -Recurse -File |
        ForEach-Object { Remove-Item -LiteralPath $_.FullName }
    $extensionSources = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot "src\extension\java\app\${app}patches\extension") -Filter '*.java' -Recurse -File |
        Sort-Object FullName | ForEach-Object { $_.FullName })
    Invoke-Checked $javac (@('--release', '8', '-classpath', $androidJar, '-d', $extensionClasses) + $extensionSources)
    $extensionJar = Join-Path $build "$app-extension.jar"
    Invoke-Checked $jar @('--create', '--file', $extensionJar, '-C', $extensionClasses, '.')
    Invoke-Checked $java @(
        '-cp', $d8, 'com.android.tools.r8.D8', '--release', '--min-api', '26',
        '--lib', $androidJar, '--output', $extensionDex, $extensionJar
    )
    $extensionName = if ($app -eq 'bbc') { 'bbc-live-extension.dex' } else { 'evie-extension.dex' }
    Copy-Item -LiteralPath (Join-Path $extensionDex 'classes.dex') -Destination (Join-Path $build $extensionName) -Force
}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$nativeResources = Join-Path $build 'evie-native'
New-Item -ItemType Directory -Force -Path $nativeResources | Out-Null
if ((Get-Item -LiteralPath $nativeResources).Attributes -band [IO.FileAttributes]::ReparsePoint) {
    throw 'Native staging directory must not be a link.'
}
Get-ChildItem -LiteralPath $nativeResources -Recurse -Force | ForEach-Object {
    if ($_.Attributes -band [IO.FileAttributes]::ReparsePoint) {
        throw "Linked entry in native staging directory: $($_.FullName)"
    }
}
Get-ChildItem -LiteralPath $nativeResources -Recurse -File -Force |
    ForEach-Object { Remove-Item -LiteralPath $_.FullName }
Get-ChildItem -LiteralPath $nativeResources -Recurse -Directory -Force |
    Sort-Object { $_.FullName.Length } -Descending |
    ForEach-Object { Remove-Item -LiteralPath $_.FullName }
$dependencies = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'evie-native-libraries.json') -Raw | ConvertFrom-Json
foreach ($dependency in $dependencies) {
    $name = [System.IO.Path]::GetFileName($dependency.artifact)
    $archive = Get-ToolFile $name "https://repo.maven.apache.org/maven2/$($dependency.artifact)" $dependency.sha256
    $zip = [System.IO.Compression.ZipFile]::OpenRead($archive)
    try {
        foreach ($abi in @('arm64-v8a', 'x86_64')) {
            $destination = Join-Path $nativeResources $abi
            New-Item -ItemType Directory -Force -Path $destination | Out-Null
            $entry = $zip.GetEntry("jni/$abi/$($dependency.library)")
            if (-not $entry) { throw "Required $abi native library missing from $archive." }
            [System.IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $destination $dependency.library), $true)
        }
    } finally { $zip.Dispose() }
}
$nativeNotice = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'src\main\resources\evie-native-NOTICE.txt') -Raw
foreach ($license in @(
    @('duktape-LICENSE.txt', 'https://raw.githubusercontent.com/square/duktape-android/duktape-android-1.1.0/LICENSE', 'cfc7749b96f63bd31c3c42b5c471bf756814053e847c10f3eb003417bc523d30'),
    @('fresco-LICENSE.txt', 'https://raw.githubusercontent.com/facebook/fresco/v1.4.0/LICENSE', '94089471c7d5f3ef83f33fdd0ddf5ee4797469981a81031568dd80331c5bcb71'),
    @('fresco-PATENTS.txt', 'https://raw.githubusercontent.com/facebook/fresco/v1.4.0/PATENTS', '7c5f9a2b3890baa6736a30fe7f8f65e143c5a41705cb9ca92965659456ff9155')
)) {
    $file = Get-ToolFile $license[0] $license[1] $license[2]
    $nativeNotice += "`n`n$($license[0])`n" + (Get-Content -LiteralPath $file -Raw)
}
[System.IO.File]::WriteAllText((Join-Path $nativeResources 'NOTICE.txt'), $nativeNotice, [System.Text.UTF8Encoding]::new($false))
$manifest = Join-Path $build 'bbc-manifest.mf'
@(
    'Manifest-Version: 1.0',
    'Name: Load patches',
    'Description: BBC News and Evie Launcher patches.',
    "Version: $version",
    'Patcher-Version: 2.0.0',
    'License: GPL-3.0',
    ''
) | Set-Content -LiteralPath $manifest -Encoding ASCII
$bundle = Join-Path $libs "patches-$version.mpp"
[System.IO.File]::WriteAllText((Join-Path $build 'evie-build-info.properties'), "version=$version`n", [System.Text.UTF8Encoding]::new($false))
Invoke-Checked $jar @(
    '--create', '--file', $bundle, '--manifest', $manifest,
    '-C', $classes, '.', '-C', $dex, 'classes.dex',
    '-C', $build, 'bbc-live-extension.dex',
    '-C', $build, 'evie-extension.dex', '-C', $build, 'evie-native',
    '-C', $build, 'evie-build-info.properties',
    '-C', (Join-Path $PSScriptRoot 'src\main\resources'), 'bbc-live-webview.js',
    '-C', $PSScriptRoot, 'LICENSE', '-C', $PSScriptRoot, 'NOTICE'
)

$exporter = Join-Path $build 'bbc-metadata-exporter.jar'
Invoke-Checked $java ($compilerArgs + @(
    '-classpath', $cli, '-d', $exporter,
    (Join-Path $PSScriptRoot 'src\tools\kotlin\app\bbcpatches\ExportMetadata.kt')
))
$patchListFile = Join-Path $libs 'patches-list.json'
Invoke-Checked $java @(
    '-cp', "$cli;$exporter", 'app.bbcpatches.ExportMetadataKt', $bundle, $patchListFile
)
$patchList = Get-Content -LiteralPath $patchListFile -Raw | ConvertFrom-Json
$releaseInfo = [ordered]@{
    version = $version
    download_url = "https://github.com/$repository/releases/download/v$version/patches-$version.mpp"
    # Manager reads UTC using LocalDateTime.parse, which rejects an offset or Z suffix.
    created_at = [DateTime]::UtcNow.ToString("yyyy-MM-dd'T'HH:mm:ss")
    description = "BBC News and Evie Launcher patches.`n`n" + (($patchList.patches |
        ForEach-Object { "- $($_.name): $($_.description)" }) -join "`n")
}
$utf8 = [System.Text.UTF8Encoding]::new($false)
$releaseInfoFile = Join-Path $libs 'patches-bundle.json'
[System.IO.File]::WriteAllText($releaseInfoFile, ($releaseInfo | ConvertTo-Json) + "`n", $utf8)
$checksums = foreach ($file in @($bundle, $patchListFile, $releaseInfoFile)) {
    $hash = (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()
    "$hash  $([System.IO.Path]::GetFileName($file))"
}
[System.IO.File]::WriteAllLines((Join-Path $libs 'SHA256SUMS'), [string[]]$checksums, $utf8)

if ($RunTests) {
    $scriptTests = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src\test\js') -Filter '*.cjs' -File |
        Sort-Object FullName | ForEach-Object { $_.FullName })
    Invoke-Checked 'node' (@('--test') + $scriptTests)
    Invoke-Checked 'powershell.exe' @(
        '-NoProfile', '-ExecutionPolicy', 'RemoteSigned', '-File',
        (Join-Path $PSScriptRoot 'src\test\powershell\PublishTest.ps1')
    )
    $junit = Get-ToolFile 'junit-platform-console-standalone-1.12.2.jar' 'https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.12.2/junit-platform-console-standalone-1.12.2.jar'
    if (-not (Test-Path -LiteralPath (Join-Path $PSScriptRoot 'apks\bbcnews\base.apk'))) {
        throw 'Tests require the original apks\bbcnews\base.apk; refusing to report skipped tests as validation.'
    }
    if (-not (Test-Path -LiteralPath (Join-Path $PSScriptRoot 'apks\evie\base.apk'))) {
        throw 'Tests require the original apks\evie\base.apk.'
    }
    $tests = Join-Path $build 'patch-tests.jar'
    $testSource = Join-Path $PSScriptRoot 'src\test\kotlin'
    $testSources = @(Get-ChildItem -LiteralPath $testSource -Filter '*.kt' -Recurse -File |
        Sort-Object FullName | ForEach-Object { $_.FullName })
    $extensionTestClasses = (Join-Path $build 'evie-extension-classes') + ';' +
        (Join-Path $build 'bbc-extension-classes')
    Invoke-Checked $java ($compilerArgs + @(
        "-Xfriend-paths=$bundle", '-classpath', "$cli;$junit;$bundle;$extensionTestClasses", '-d', $tests
    ) + $testSources)
    Push-Location $PSScriptRoot
    try {
        Invoke-Checked $java @(
            "-Dbbc.patches.bundle=$bundle",
            '-cp', "$junit;$cli;$bundle;$tests;$extensionTestClasses",
            'org.junit.platform.console.ConsoleLauncher', 'execute', '--disable-banner', '--details=tree',
            '--select-class', 'app.bbcpatches.BbcSubscriptionPromptsTest',
            '--select-class', 'app.eviepatches.EviePatchesTest'
        )
    } finally {
        Pop-Location
    }
}
Write-Host "Built patch bundle: $bundle"

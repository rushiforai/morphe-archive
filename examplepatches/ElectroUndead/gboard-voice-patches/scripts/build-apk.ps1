[CmdletBinding()]
param(
    [string]$BaseApk = 'C:\Users\ElectroUndead\Projects\gboard-voice-patches\build-cache\gboard-18.8.3-arm64-v8a.apk',
    [string]$UpstreamMpp = 'C:\Users\ElectroUndead\Projects\gboard-voice-patches\build-cache\patches-4.27.2.mpp',
    [string]$OutApk = 'C:\Users\ElectroUndead\Desktop\Gboard-GigaAM\Gboard-18.8.3-Samsung-GigaAM-Dev-signed.apk',
    [string]$PackageName = 'gboardsamsung.com.google.android.inputmethod.latin',
    [int]$VersionCode = 176125100,
    [switch]$SkipGradleBuild
)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

$repoRoot = Split-Path -Parent $PSScriptRoot
$gradlew = Join-Path $repoRoot 'gradlew.bat'
$sdkRoot = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$buildTools = Get-ChildItem (Join-Path $sdkRoot 'build-tools') -Directory | Sort-Object Name -Descending | Select-Object -First 1
$zipalign = Join-Path $buildTools.FullName 'zipalign.exe'
$apksigner = Join-Path $buildTools.FullName 'apksigner.bat'
$aapt2 = Join-Path $buildTools.FullName 'aapt2.exe'

$releaseKs = Join-Path $env:USERPROFILE '.android\gboard-gigaam-release.keystore'
$debugKs = Join-Path $env:USERPROFILE '.android\debug.keystore'
$keystore = if (Test-Path $releaseKs) { $releaseKs } else { $debugKs }
$ksProps = [System.IO.Path]::ChangeExtension($keystore, '.properties')
$ksPass = 'android'
$keyAlias = ''
$keyPass = 'android'
if (Test-Path $ksProps) {
    foreach ($line in Get-Content $ksProps -Encoding UTF8) {
        if ($line -match '^\s*([^#=]+?)\s*=\s*(.+?)\s*$') {
            if ($matches[1] -eq 'storePass') { $ksPass = $matches[2] }
            elseif ($matches[1] -eq 'keyAlias') { $keyAlias = $matches[2] }
            elseif ($matches[1] -eq 'keyPass') { $keyPass = $matches[2] }
        }
    }
}

$env:GITHUB_ACTOR = if ($env:GITHUB_ACTOR) { $env:GITHUB_ACTOR } else { 'ElectroUndead' }
if (-not $env:GITHUB_TOKEN) { $env:GITHUB_TOKEN = (gh auth token).Trim() }

$workDir = Join-Path $env:TEMP ("gboard-voice-build-" + [guid]::NewGuid().ToString('N').Substring(0, 8))
New-Item -ItemType Directory -Force -Path $workDir | Out-Null
$utf8 = [System.Text.UTF8Encoding]::new($false)

try {
    Push-Location $repoRoot
    try {
        if (-not $SkipGradleBuild) {
            Write-Host "[build-apk] Building :patches:buildAndroid..."
            & $gradlew ':patches:buildAndroid'
            if ($LASTEXITCODE -ne 0) { throw "Gradle :patches:buildAndroid failed" }
        }
        $ourMpp = (Get-ChildItem "$repoRoot\patches\build\libs\*.mpp" | Where-Object { $_.Name -notmatch '-(sources|javadoc)\.mpp$' } | Sort-Object LastWriteTime -Descending | Select-Object -First 1).FullName
        if (-not $ourMpp) { throw "No .mpp found in patches/build/libs" }
        Write-Host "[build-apk] Our MPP: $ourMpp"

        $initScript = Join-Path $workDir 'cp.init.gradle.kts'
        $initContent = 'allprojects { afterEvaluate { if (project.path == ":patches") { tasks.register("printPatcherCp") { doLast { configurations.getByName("testRuntimeClasspath").files.forEach { println(it.absolutePath) } } } } } }'
        [System.IO.File]::WriteAllText($initScript, $initContent, $utf8)
        $cpLines = & $gradlew --init-script $initScript ':patches:printPatcherCp' '-q'
        $cp = (@($cpLines | ForEach-Object { $_.Trim() } | Where-Object { $_ -and (Test-Path -LiteralPath $_ -PathType Leaf) })) -join ';'
    } finally {
        Pop-Location
    }

    & javac -cp $cp -d $workDir "$repoRoot\scripts\PatchTwoPass.java"
    if ($LASTEXITCODE -ne 0) { throw "javac failed" }

    $repacked = Join-Path $workDir 'repacked.apk'
    $aligned = Join-Path $workDir 'aligned.apk'
    & java -Xmx4g -cp "$workDir;$cp" PatchTwoPass $BaseApk $UpstreamMpp $ourMpp $repacked (Join-Path $workDir 'run') $VersionCode $PackageName
    if ($LASTEXITCODE -ne 0) { throw "PatchTwoPass failed" }

    Write-Host "[build-apk] zipalign -p -f 4..."
    & $zipalign -p -f 4 $repacked $aligned
    if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

    $outDir = Split-Path -Parent $OutApk
    if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Force -Path $outDir | Out-Null }
    Write-Host "[build-apk] apksigner..."
    $signArgs = @('sign', '--ks', $keystore, '--ks-pass', "pass:$ksPass", '--key-pass', "pass:$keyPass", '--out', $OutApk)
    if ($keyAlias) { $signArgs += @('--ks-key-alias', $keyAlias) }
    $signArgs += $aligned
    & $apksigner @signArgs
    if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

    $item = Get-Item $OutApk
    Write-Host ("[build-apk] DONE: {0} ({1:N2} MB)" -f $item.FullName, ($item.Length / 1MB))
    & $aapt2 dump badging $OutApk | Select-String -Pattern "package:|native-code:"
} finally {
    if (Test-Path $workDir) { Remove-Item -Recurse -Force $workDir -ErrorAction SilentlyContinue }
}
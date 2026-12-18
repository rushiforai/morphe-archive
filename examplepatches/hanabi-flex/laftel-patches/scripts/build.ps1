#Requires -Version 7.0
<#
.SYNOPSIS
    패치 번들(.mpp)을 빌드한다: .\gradlew.bat :patches:buildAndroid

.DESCRIPTION
    - JDK 21+ 와 Android SDK 를 먼저 확인하고, 없으면 무엇을 설치해야 하는지 알려 주고 끝낸다.
    - Gradle 은 찾은 JDK 를 JAVA_HOME 으로 받는다. SDK 가 local.properties / ANDROID_HOME / ANDROID_SDK_ROOT 로
      지정되지 않았으면(gradle plugin 에 Windows 기본 경로 없음) 찾은 SDK 를 ANDROID_HOME 으로 넘긴다.
    - GITHUB_ACTOR 와 GITHUB_TOKEN 이 둘 다 설정돼 있으면 plugin 이 GitHub Packages 저장소를 추가해 의존성 해석이
      깨질 수 있으므로 Gradle 자식 프로세스에서만 제거한다 (템플릿 빌드에는 토큰이 필요 없음).
    - 오래된 patches\build\libs\patches*.mpp 를 먼저 지운다 (stale .mpp / "already signed" 문제 회피).
    - 빌드 후 .mpp 에 extensions/extension.mpe 가 있는지, Patcher-Version 이 morphe-desktop 2.7.0 의 번들 patcher(2.9.0)와
      맞는지 확인한다.

.PARAMETER Clean
    clean 을 먼저 실행한다 (.\gradlew.bat clean :patches:buildAndroid).

.PARAMETER Full
    :patches:build 까지 실행한다 (checkAndroidApi, sources/javadoc .mpp 포함). CI 는 :patches:buildAndroid 만 실행.

.EXAMPLE
    .\scripts\build.ps1
    개발 루프용 증분 빌드.

.EXAMPLE
    .\scripts\build.ps1 -Clean -Full
    전체 검사 포함 클린 빌드.
#>
[CmdletBinding()]
param(
    [switch]$Clean,
    [switch]$Full
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$root = Get-RepoRoot
Write-Step 'build: 사전 점검'

$java = Find-Java
if (-not $java) {
    $any = @(Find-Java -All)
    $found = if ($any.Count) { '발견된 Java: ' + (($any | ForEach-Object { "$($_.Major) ($($_.Exe))" }) -join ', ') } else { '발견된 Java 없음 (JAVA_HOME / PATH / Android Studio jbr / Program Files)' }
    Stop-Script "JDK $($script:RequiredJavaMajor)+ 를 찾을 수 없어 빌드할 수 없습니다." -Hint (@($found) + (Get-JavaMissingHint))
}
Write-Ok "Java $($java.Version) [$($java.Source)] $($java.Exe)"

$sdk = Find-AndroidSdk
if (-not $sdk) {
    Stop-Script 'Android SDK 를 찾을 수 없습니다 (extension 모듈이 AGP 9.5.3 로 빌드되므로 필수).' -Hint @(
        '.\scripts\setup-tools.ps1 -InstallAndroidSdk   (cmdline-tools + platforms;android-37.0 + build-tools;36.0.0)',
        '또는 Android Studio 설치 후 SDK Manager 로 설치',
        '찾는 순서: local.properties sdk.dir -> ANDROID_HOME -> ANDROID_SDK_ROOT -> %LOCALAPPDATA%\Android\Sdk'
    )
}
Write-Ok "Android SDK $($sdk.Path) [$($sdk.Source)]"
if (-not $sdk.Platform) { Write-Warning "platforms;$($script:RequiredSdkPlatform) 가 없습니다. 라이선스에 동의돼 있으면 AGP 가 내려받을 수 있지만, 실패하면 setup-tools.ps1 -InstallAndroidSdk 를 실행하세요." }
if (-not $sdk.BuildTools) { Write-Warning "build-tools;$($script:RequiredBuildTools) 가 없습니다 (AGP 9.5 최소/기본 버전)." }
if (-not $sdk.Licenses) { Write-Warning 'SDK 라이선스 동의 기록(licenses\android-sdk-license)이 없습니다. sdkmanager --licenses 를 실행하세요.' }

$gradleProps = Join-Path $root 'gradle.properties'
if (-not (Test-Path -LiteralPath $gradleProps)) {
    Stop-Script 'gradle.properties 가 없습니다 (version= 이 들어 있는 필수 파일).' -Hint '.gitignore 에 걸려 있으므로 git 에는 git add -f gradle.properties 로 추가해야 합니다.'
}
$gradlew = Join-Path $root 'gradlew.bat'
if (-not (Test-Path -LiteralPath $gradlew)) { Stop-Script "gradlew.bat 이 없습니다: $gradlew" }

$childEnv = @{ JAVA_HOME = $java.Home }
if ($sdk.Source -notin @('local.properties', 'ANDROID_HOME', 'ANDROID_SDK_ROOT')) {
    $childEnv['ANDROID_HOME'] = $sdk.Path
    Write-Detail "ANDROID_HOME=$($sdk.Path) 를 Gradle 에만 전달 (영구 설정: setup-tools.ps1 이 local.properties 생성)"
}
if ($env:GITHUB_ACTOR -and $env:GITHUB_TOKEN) {
    Write-Warning 'GITHUB_ACTOR/GITHUB_TOKEN 이 둘 다 설정돼 있어 Gradle 자식 프로세스에서 제거합니다 (GitHub Packages 함정 회피).'
    $childEnv['GITHUB_ACTOR'] = $null
    $childEnv['GITHUB_TOKEN'] = $null
}

$libs = Join-Path $root 'patches\build\libs'
if (Test-Path -LiteralPath $libs) {
    foreach ($f in @(Get-ChildItem -LiteralPath $libs -Filter 'patches*.mpp' -File)) {
        Remove-Item -LiteralPath $f.FullName -Force
        Write-Detail "이전 산출물 삭제: $($f.Name)"
    }
}

$tasks = @()
if ($Clean) { $tasks += 'clean' }
if ($Full) { $tasks += ':patches:build' }
$tasks += ':patches:buildAndroid'

Write-Step ('gradlew.bat ' + ($tasks -join ' '))
$sw = [System.Diagnostics.Stopwatch]::StartNew()
$code = Invoke-NativeLive -FilePath $gradlew -ArgumentList $tasks -WorkingDirectory $root -Environment $childEnv
$sw.Stop()
if ($code -ne 0) {
    Stop-Script "Gradle 빌드 실패 (exit $code, $([math]::Round($sw.Elapsed.TotalSeconds))s)." -Hint @(
        'JitPack 5xx / 타임아웃이면 그대로 다시 실행하세요 (첫 해석 후에는 캐시 사용).',
        'SDK location not found -> local.properties sdk.dir 또는 ANDROID_HOME',
        'Extension "..." not found -> extensions\extension 에 Java 클래스가 하나 이상 있는지 확인',
        'docs\workflow.md 의 문제 해결 표 참고'
    )
}

Write-Step '산출물 확인'
$mpp = Get-NewestMpp -Directory $libs
if (-not $mpp) { Stop-Script "빌드는 성공했지만 $libs 에 .mpp 가 없습니다." }
Write-Ok ("{0} ({1:N0} bytes, {2:N0}s)" -f $mpp.FullName, $mpp.Length, $sw.Elapsed.TotalSeconds)

$names = Get-ZipEntryNames -ZipPath $mpp.FullName
$mpe = @($names | Where-Object { $_ -like 'extensions/*.mpe' })
if ($mpe.Count) { Write-Ok ('extension: ' + ($mpe -join ', ')) }
else { Write-Warning '.mpp 에 extensions/*.mpe 가 없습니다. extendWith("extensions/extension.mpe") 를 쓰는 패치는 "Extension ... not found" 로 실패합니다.' }
if (-not ($names | Where-Object { $_ -like 'classes*.dex' })) { Write-Warning '.mpp 에 classes*.dex 가 없습니다 (buildAndroid D8 단계 확인). Morphe Manager(Android)에서 로드되지 않습니다.' }

$manifest = Read-ZipEntryText -ZipPath $mpp.FullName -EntryName 'META-INF/MANIFEST.MF'
if ($manifest) {
    $pv = [regex]::Match($manifest, '(?m)^Patcher-Version:\s*(\S+)')
    $ver = [regex]::Match($manifest, '(?m)^Version:\s*(\S+)')
    if ($ver.Success) { Write-Detail "Version: $($ver.Groups[1].Value)" }
    if ($pv.Success) {
        $patcher = $pv.Groups[1].Value
        if ($patcher -ne $script:DesktopBundledPatcher) {
            Write-Warning "Patcher-Version $patcher != morphe-desktop 2.7.0 번들 patcher $($script:DesktopBundledPatcher). gradle\libs.versions.toml 의 morphe-patcher 를 $($script:DesktopBundledPatcher) 로 유지하세요."
        }
        else { Write-Ok "Patcher-Version $patcher (morphe-desktop 2.7.0 과 일치)" }
    }
}

Write-Host ''
Write-Host '다음: .\scripts\patch.ps1 [-Include "<패치 이름>" -Exclusive] [-Validate]' -ForegroundColor Green
$desktop = Get-ToolPath 'morphe-desktop'
if ($desktop) {
    Write-Detail "패치 목록: & `"$($java.Exe)`" -jar `"$desktop`" list-patches --patches `"$libs`" -f $($script:LaftelPackage) --with-options"
}

param(
    [Parameter(Mandatory)][string]$JavaHome,
    [Parameter(Mandatory)][string]$KotlinHome,
    [Parameter(Mandatory)][string]$AndroidJar,
    [Parameter(Mandatory)][string]$BuildTools,
    [Parameter(Mandatory)][string]$MorpheDesktop
)

$ErrorActionPreference = 'Stop'

function Run([string]$Program, [string[]]$Arguments) {
    & $Program @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$(Split-Path -Leaf $Program) failed ($LASTEXITCODE)." }
}

$java = Join-Path $JavaHome 'bin/java.exe'
$javac = Join-Path $JavaHome 'bin/javac.exe'
$jar = Join-Path $JavaHome 'bin/jar.exe'
$compiler = Join-Path $KotlinHome 'lib/kotlin-compiler.jar'
$d8 = Join-Path $BuildTools 'lib/d8.jar'
$src = Join-Path $PSScriptRoot 'src'
$dist = Join-Path $PSScriptRoot 'dist'
$temp = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
$stage = Join-Path $temp ('aura-launch-' + [guid]::NewGuid().ToString('N'))
$extensionClasses = Join-Path $stage 'extension-classes'
$patchClasses = Join-Path $stage 'patch-classes'
$extension = Join-Path $stage 'extensions'
$extensionJar = Join-Path $stage 'extension.jar'
$patchJar = Join-Path $stage 'patch.jar'
$output = Join-Path $dist 'aura-launch-motion-0.1.0.mpp'

New-Item -ItemType Directory -Path $extensionClasses,$patchClasses,$extension,$dist -Force | Out-Null
try {
    Run $javac @('--release','11','-classpath',$AndroidJar,'-d',$extensionClasses,(Join-Path $src 'LaunchMotion.java'))
    Run $jar @('cf',$extensionJar,'-C',$extensionClasses,'.')
    Run $java @('-cp',$d8,'com.android.tools.r8.D8','--release','--min-api','30','--lib',$AndroidJar,'--output',$extension,$extensionJar)
    Rename-Item -LiteralPath (Join-Path $extension 'classes.dex') -NewName 'aura-launch.dex'

    Run $java @('-cp',$compiler,'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler','-kotlin-home',$KotlinHome,
        '-jvm-target','11','-Xmetadata-version=2.2.0','-classpath',$MorpheDesktop,'-d',$patchClasses,(Join-Path $src 'AuraLaunchPatch.kt'))
    Run $jar @('cf',$patchJar,'-C',$patchClasses,'.')
    Run $java @('-cp',$d8,'com.android.tools.r8.D8','--release','--min-api','26','--lib',$AndroidJar,
        '--classpath',$MorpheDesktop,'--output',$stage,$patchJar)

    $metadata = Join-Path $stage 'MANIFEST.MF'
    @'
Manifest-Version: 1.0
Name: AURA Launch Motion
Description: Startup animation for Spotify on Android
Version: 0.1.0
Source: https://github.com/GiulioFreitaS/aura-vinland-mobile
Author: GiulioFreitaS
Patcher-Version: 1.14.1

'@ | Set-Content -LiteralPath $metadata -Encoding ascii
    Run $jar @('cfm',$output,$metadata,'-C',$patchClasses,'.','-C',$stage,'classes.dex','-C',$stage,'extensions')
    Write-Output $output
} finally {
    $resolved = (Resolve-Path -LiteralPath $stage).Path
    if ($resolved -eq $stage -and (Split-Path -Leaf $resolved) -match '^aura-launch-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $resolved -Recurse -Force
    }
}

param(
 [Parameter(Mandatory=$true)][string]$DesiredApk,
 [Parameter(Mandatory=$true)][string]$StockApk,
 [Parameter(Mandatory=$true)][string]$LegacyBundle,
 [Parameter(Mandatory=$true)][string]$JavaBin,
 [Parameter(Mandatory=$true)][string]$MorpheJar,
 [Parameter(Mandatory=$true)][string]$AndroidBuild,
 [Parameter(Mandatory=$true)][string]$Python,
 [Parameter(Mandatory=$true)][string]$Output
)
$ErrorActionPreference='Stop'
if(Test-Path -LiteralPath $Output){throw 'Use a new output directory'}
$stage=[IO.Path]::GetFullPath($Output)
New-Item -ItemType Directory -Path $stage,"$stage/classes","$stage/patch-dex","$stage/resources/ai133" | Out-Null
function Run([string]$Exe,[string[]]$Arguments){ & $Exe @Arguments; if($LASTEXITCODE -ne 0){throw "Tool failed ($LASTEXITCODE): $Exe"} }
$nativeSources=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../../patches/src/main/java/vbook/ai133'))
$sources=@(Get-ChildItem -LiteralPath $PSScriptRoot -Filter '*.java' | ForEach-Object FullName)+@(Get-ChildItem -LiteralPath $nativeSources -Filter '*.java' | ForEach-Object FullName)
Run "$JavaBin/javac.exe" (@('--release','8','-cp',$MorpheJar,'-d',"$stage/classes")+$sources)
Run "$JavaBin/java.exe" @('-Xmx4g','-cp',"$MorpheJar;$stage/classes",'vbook.ai133.ListChanges',$StockApk,$DesiredApk,"$stage/methods.txt")
Run "$JavaBin/java.exe" @('-Xmx4g','-cp',"$MorpheJar;$stage/classes",'vbook.ai133.PreparePayload',$StockApk,$DesiredApk,"$stage/methods.txt",'Lhaodh/',"$stage/resources/ai133")
Copy-Item -LiteralPath (Join-Path $PSScriptRoot '../../../patches/src/main/resources/ai133/crypto-v132-arm64.so') -Destination "$stage/resources/ai133/crypto-v132-arm64.so"
Run "$JavaBin/jar.exe" @('cf',"$stage/harness.jar",'-C',"$stage/classes",'vbook/ai133/ApplyMorphe.class','-C',"$stage/classes",'vbook/ai133/PreparePayload.class','-C',"$stage/classes",'vbook/ai133/VerifyRoundtrip.class','-C',"$stage/classes",'vbook/ai133/DexSupport.class')
Run "$JavaBin/java.exe" @('-cp',"$AndroidBuild/r8.jar",'com.android.tools.r8.D8','--min-api','26','--classpath',$MorpheJar,'--output',"$stage/patch-dex","$stage/classes/vbook/ai133/NativeAiPatch.class","$stage/classes/vbook/ai133/DexSupport.class")
[IO.File]::WriteAllText("$stage/manifest.mf","Manifest-Version: 1.0`r`nName: vBook Native Reader AI`r`nVersion: 1.11.1`r`nAuthor: HaoDH`r`nPatcher-Version: 2.4.0`r`n`r`n",[Text.UTF8Encoding]::new($false))
Run "$JavaBin/jar.exe" @('cfm',"$stage/native-ai7.mpp","$stage/manifest.mf",'-C',"$stage/classes",'vbook/ai133/NativeAiPatch.class','-C',"$stage/classes",'vbook/ai133/DexSupport.class','-C',"$stage/resources",'ai133','-C',"$stage/patch-dex",'classes.dex')
Run "$JavaBin/java.exe" @('-cp',"$MorpheJar;$stage/classes",'vbook.ai133.MergeBundle',$LegacyBundle,"$stage/native-ai7.mpp","$stage/merged.dex")
Run $Python @((Join-Path $PSScriptRoot 'combine.py'),$LegacyBundle,"$stage/native-ai7.mpp","$stage/merged.dex","$stage/patches-1.11.1.mpp")
Run "$JavaBin/java.exe" @('-Xmx4g','-cp',"$MorpheJar;$stage/harness.jar",'vbook.ai133.ApplyMorphe',"$stage/patches-1.11.1.mpp",$StockApk,"$stage/roundtrip","$stage/morphe-unsigned.apk")
Run "$JavaBin/java.exe" @('-Xmx4g','-cp',"$MorpheJar;$stage/harness.jar",'vbook.ai133.VerifyRoundtrip',$StockApk,$DesiredApk,"$stage/morphe-unsigned.apk","$stage/resources/ai133/guards.properties")
Write-Output "Verified combined Morphe bundle: $stage/patches-1.11.1.mpp"

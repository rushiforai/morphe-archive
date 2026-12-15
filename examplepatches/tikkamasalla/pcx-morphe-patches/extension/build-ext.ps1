# toolchain: the JDK 21 bin folder and the Android SDK folder (platform android-35, build-tools 36.0.0); set JDK_BIN and ANDROID_SDK or edit the defaults
$jdk=if ($env:JDK_BIN) { $env:JDK_BIN } else { 'C:\jdk21\bin' }; $sdk=if ($env:ANDROID_SDK) { $env:ANDROID_SDK } else { 'C:\android-sdk' }
$root=$PSScriptRoot
$res=Join-Path $root '..\patches\src\main\resources\extensions'
$cls="$root\build\classes"; $dex="$root\build\dex"; $dexd="$root\build\dexdark"; $dexi="$root\build\dexdarkimg"; $dexp="$root\build\dexprefs"; $dexs="$root\build\dexsettings"; $dexr="$root\build\dexrev"; $dexc="$root\build\dexcache"; $dexb="$root\build\dexsubs"; $dexo="$root\build\dexcompile"
New-Item -ItemType Directory -Force $cls,$dex,$dexd,$dexi,$dexp,$dexs,$dexr,$dexc,$dexb,$dexo | Out-Null
& "$jdk\javac.exe" --release 8 -Xlint:-options -cp "$sdk\platforms\android-35\android.jar" -d $cls (Get-ChildItem "$root\src\app\pcx\ext\*.java").FullName (Get-ChildItem "$root\stubs" -Recurse -Filter *.java).FullName
if ($LASTEXITCODE -ne 0) { Write-Host "JAVAC FAILED"; exit 1 }
# the reviews extension (package app.pcx.rev, UTF-8 sources) is compiled against the classes above (it reads PcxPrefs)
& "$jdk\javac.exe" -encoding UTF-8 --release 8 -Xlint:-options -cp "$sdk\platforms\android-35\android.jar;$cls" -d $cls (Get-ChildItem "$root\src\app\pcx\rev\*.java").FullName
if ($LASTEXITCODE -ne 0) { Write-Host "JAVAC (rev) FAILED"; exit 1 }
$env:JAVA_HOME=(Split-Path $jdk -Parent)
# nine extension dex files: extension.mpe (PcxFilter, SduiLog, PcxScroll, PcxTip; sponsored, home, scroll, tip and mod settings patches), pcxdark.mpe (PcxDark, PcxDarkTheme; dark mode patch),
# pcxdarkimg.mpe (PcxDarkImg, PcxDarkImgCore; dark product photos patch), pcxprefs.mpe (PcxPrefs, PcxTrackers: the settings getters every patch reads),
# pcxsettings.mpe (PcxSettingsActivity, PcxSettingsHooks; mod settings patch), pcxreviews.mpe (app.pcx.rev: outside reviews and the zero sugar tag),
# pcxcache.mpe (PcxCache; catalogue cache patch), pcxsubs.mpe (PcxSubs; substitutions patch) and pcxcompile.mpe (PcxCompile; compile after install patch).
# Every dex is compiled against all classes (--classpath) and holds only its own.
$all = Get-ChildItem "$cls\app\pcx\ext\*.class"
$isPrefs = { $_.Name -like 'PcxPrefs*' -or $_.Name -like 'PcxTrackers*' }
$isDark = { $_.Name -like 'PcxDark*' -and $_.Name -notlike 'PcxDarkImg*' }
$isImg = { $_.Name -like 'PcxDarkImg*' }
$isSet = { $_.Name -like 'PcxSettings*' }
$isOwn = { $_.Name -like 'PcxCache*' -or $_.Name -like 'PcxSubs*' -or $_.Name -like 'PcxCompile*' }
function Dex($out, $files) { & "$sdk\build-tools\36.0.0\d8.bat" --release --min-api 23 --lib "$sdk\platforms\android-35\android.jar" --classpath $cls --output $out ($files | ForEach-Object { $_.FullName }) }
Dex $dex ($all | Where-Object { -not (& $isPrefs) -and -not (& $isDark) -and -not (& $isImg) -and -not (& $isSet) -and -not (& $isOwn) })
Dex $dexd ($all | Where-Object $isDark)
Dex $dexi ($all | Where-Object $isImg)
Dex $dexp ($all | Where-Object $isPrefs)
Dex $dexs ($all | Where-Object $isSet)
Dex $dexr (Get-ChildItem "$cls\app\pcx\rev\*.class")
Dex $dexc ($all | Where-Object { $_.Name -like 'PcxCache*' })
Dex $dexb ($all | Where-Object { $_.Name -like 'PcxSubs*' })
Dex $dexo ($all | Where-Object { $_.Name -like 'PcxCompile*' })
Copy-Item "$dex\classes.dex" "$res\extension.mpe" -Force
Copy-Item "$dexd\classes.dex" "$res\pcxdark.mpe" -Force
Copy-Item "$dexi\classes.dex" "$res\pcxdarkimg.mpe" -Force
Copy-Item "$dexp\classes.dex" "$res\pcxprefs.mpe" -Force
Copy-Item "$dexs\classes.dex" "$res\pcxsettings.mpe" -Force
Copy-Item "$dexr\classes.dex" "$res\pcxreviews.mpe" -Force
Copy-Item "$dexc\classes.dex" "$res\pcxcache.mpe" -Force
Copy-Item "$dexb\classes.dex" "$res\pcxsubs.mpe" -Force
Copy-Item "$dexo\classes.dex" "$res\pcxcompile.mpe" -Force
Write-Host "OK extensions"

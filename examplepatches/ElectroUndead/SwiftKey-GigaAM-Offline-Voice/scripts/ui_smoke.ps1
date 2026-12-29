param(
    [string]$Package = "com.touchtype.swiftkey.themeziptest",
    [string]$Device = "",
    [string]$OutDir = "shots\smoke",
    [string[]]$Screens = @("mods", "appearance", "typing", "backup", "theme_studio", "gigaam")
)

$ErrorActionPreference = "Stop"

if (-not $Device) {
    $lines = @(adb devices -l | Where-Object { $_ -match "\sdevice\s" })
    if (-not $lines -or $lines.Count -eq 0) { throw "No connected ADB device in 'device' state." }
    $Device = ($lines[0] -split "\s+")[0]
}
Write-Host "[ui_smoke] Device: $Device | Package: $Package"

New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
adb -s $Device logcat -c

$activity = "$Package/hooman.morphe.extension.swiftkey.gigaam.GigaAmSettingsActivity"

foreach ($screen in $Screens) {
    Write-Host "[ui_smoke] Opening screen: $screen"
    if ($screen -eq "gigaam") {
        adb -s $Device shell am start -W -n $activity | Out-Null
    } else {
        adb -s $Device shell am start -W -n $activity --es mod_screen $screen | Out-Null
    }
    Start-Sleep -Milliseconds 1400
    $remotePng = "/sdcard/Download/_smoke_$screen.png"
    $localPng = Join-Path $OutDir "smoke_$screen.png"
    adb -s $Device shell screencap -p $remotePng
    adb -s $Device pull $remotePng $localPng | Out-Null
    adb -s $Device shell rm -f $remotePng
    adb -s $Device shell input keyevent KEYCODE_BACK | Out-Null
    Start-Sleep -Milliseconds 400
}

$crashes = adb -s $Device logcat -d -s AndroidRuntime:E *:F | Select-String -Pattern "FATAL EXCEPTION|Process: $Package" -Context 0,5
if ($crashes) {
    Write-Host "[ui_smoke] CRASH DETECTED:" -ForegroundColor Red
    $crashes | ForEach-Object { Write-Host $_ }
    exit 1
}

Write-Host "[ui_smoke] OK: $($Screens.Count) screens captured in $OutDir, 0 crashes in logcat." -ForegroundColor Green

<#
.SYNOPSIS
  Adds the Skip Intro, Subtitles and Audio plugins to the normal Stremio desktop app.

.DESCRIPTION
  Watches for Stremio (stremio-shell-ng.exe). While it runs, checks its page
  every few seconds through the local WebView2 debugging port (127.0.0.1:9334,
  enabled once with Enable-StremioDebugPort.ps1) and injects each plugin
  that is missing (first start, page reloads). Plugins are independent: turn
  one off or on with Set-StremioPlugin.ps1.
  Stremio itself is not modified: it still loads https://web.stremio.com and
  plays through mpv.

.PARAMETER StartStremio
  Also start Stremio if it is not running.

.PARAMETER Once
  Exit when Stremio exits (default: keep watching for the next start).
#>
param(
  [switch]$StartStremio,
  [switch]$Once
)

$ErrorActionPreference = 'Stop'
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path $here 'StremioCdp.ps1')
$root = Split-Path -Parent $here
# Loaded / Build / Global are the names each plugin uses on Stremio's window object.
$plugins = @(
  @{ Name = 'skip-intro'; File = 'skip-intro.plugin.js'; Marker = '@name Skip Intro'; Loaded = '__skipIntroLoaded'; Build = '__SKIPINTRO_BUILD'; Global = 'SkipIntro' },
  @{ Name = 'subtitles'; File = 'subtitles.plugin.js'; Marker = '@name Subtitles'; Loaded = '__stremioSubsLoaded'; Build = '__STREMIOSUBS_BUILD'; Global = 'StremioSubtitles' },
  @{ Name = 'audio'; File = 'audio.plugin.js'; Marker = '@name Audio'; Loaded = '__stremioAudioLoaded'; Build = '__STREMIOAUDIO_BUILD'; Global = 'StremioAudio' }
)
$disabledFile = Join-Path $here 'disabled.txt'
$stremioExe = Join-Path $env:LOCALAPPDATA 'Programs\Stremio\stremio-shell-ng.exe'
$logPath = Join-Path $env:TEMP 'stremio-skip-intro.log'

function Write-Log([string]$line) {
  try { Add-Content -Path $logPath -Value ((Get-Date).ToString('HH:mm:ss') + '  ' + $line) } catch { }
}

# Only one watcher at a time.
$mutex = New-Object System.Threading.Mutex($false, 'Local\StremioSkipIntroWatcher')
if (-not $mutex.WaitOne(0)) { Write-Log 'watcher already running'; return }

if ($StartStremio -and -not (Get-Process stremio-shell-ng -ErrorAction SilentlyContinue)) {
  Start-Process -FilePath $stremioExe
}
Write-Log 'watcher started'

# Installed copies (not the dev checkout) get plugin updates from GitHub.
$updateUrlFile = Join-Path $here 'update-url.txt'
$lastUpdateCheck = [DateTime]::MinValue
function Update-Plugins {
  if (-not (Test-Path $updateUrlFile)) { return }
  $url = (Get-Content $updateUrlFile -TotalCount 1).Trim()
  if (-not $url) { return }
  $baseUrl = $url.Substring(0, $url.LastIndexOf('/') + 1)
  [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
  foreach ($p in $plugins) {
    $path = Join-Path $root $p.File
    if (-not (Test-Path $path)) { continue } # not installed
    try {
      $new = (Invoke-WebRequest -UseBasicParsing -TimeoutSec 20 -Uri ($baseUrl + $p.File)).Content
      if ($new -is [byte[]]) { $new = [Text.Encoding]::UTF8.GetString($new) }
      if ($new.Length -lt 10000 -or -not $new.Contains($p.Marker)) { Write-Log ($p.Name + ' update skipped: unexpected download'); continue }
      if ($new -ne [IO.File]::ReadAllText($path)) {
        [IO.File]::WriteAllText($path, $new, (New-Object Text.UTF8Encoding($false)))
        Write-Log ($p.Name + ' updated from GitHub')
      }
    } catch {
      Write-Log ($p.Name + ' update check failed: ' + $_.Exception.Message)
    }
  }
}

function Sync-Plugin($page, $p) {
  $path = Join-Path $root $p.File
  $off = (Test-Path $disabledFile) -and (@(Get-Content $disabledFile) -contains $p.Name)
  $current = Invoke-StremioEval $page "window.$($p.Loaded) ? String(window.$($p.Build) || 'old') : ''"
  $remove = "if (window.$($p.Global) && window.$($p.Global).destroy) window.$($p.Global).destroy();"
  if ($off -or -not (Test-Path $path)) {
    if ($current) {
      Invoke-StremioEval $page "$remove 'ok'" | Out-Null
      Write-Log ($p.Name + ' turned off')
    }
    return
  }
  # The file's timestamp + size identifies the build; a changed file is hot-swapped.
  $file = Get-Item $path
  $build = '' + $file.LastWriteTimeUtc.Ticks + '-' + $file.Length
  if ($current -eq $build) { return }
  $src = [IO.File]::ReadAllText($path)
  # Remove the old build, then make sure Stremio's own postMessage is the native one
  # (the shell keeps a copy in window.qt.webChannelTransport.send).
  $prefix = $remove + "`n"
  if ($p.Name -eq 'skip-intro') {
    $prefix += @"
(function () {
  var wv = window.chrome && window.chrome.webview;
  var nat = window.qt && window.qt.webChannelTransport && window.qt.webChannelTransport.send;
  if (wv && typeof nat === 'function' && /native code/.test(String(nat)) && wv.postMessage !== nat) wv.postMessage = nat;
})();

"@
  }
  $prefix += "window.$($p.Build) = '$build';`n"
  Invoke-StremioEval $page ($prefix + $src + "`n;'ok'") | Out-Null
  Write-Log ("$($p.Name) $build injected into " + ($page.url -replace '(#/player/).*', '$1...') + $(if ($current) { " (replaced $current)" } else { '' }))
}

# The Audio plugin waits for the path of a file the user picked in its panel.
function Resolve-AudioFile($page) {
  if (-not (Invoke-StremioEval $page '!!(window.StremioAudio && window.StremioAudio.picked.file)')) { return }
  $path = Get-StremioFilePath $page 'window.StremioAudio.picked.file'
  Invoke-StremioEval $page ('window.StremioAudio.picked.finish(' + (ConvertTo-Json ([string]$path)) + ')') | Out-Null
}

$wasRunning = $false
$warnedNoPort = $false
while ($true) {
  if (((Get-Date) - $lastUpdateCheck).TotalHours -ge 6) {
    $lastUpdateCheck = Get-Date
    Update-Plugins
  }
  $running = [bool](Get-Process stremio-shell-ng -ErrorAction SilentlyContinue)
  if ($running) {
    $wasRunning = $true
    $page = Get-StremioPage
    if ($page) {
      $warnedNoPort = $false
      foreach ($p in $plugins) {
        try { Sync-Plugin $page $p } catch { Write-Log ($p.Name + ' inject failed: ' + $_.Exception.Message) }
      }
      try { Resolve-AudioFile $page } catch { Write-Log ('audio file lookup failed: ' + $_.Exception.Message) }
    } elseif (-not $warnedNoPort) {
      $warnedNoPort = $true
      Write-Log 'Stremio is running but its debug port is not reachable (run Enable-StremioDebugPort.ps1 once, then restart Stremio)'
    }
    Start-Sleep -Seconds 2
  } else {
    if ($wasRunning -and $Once) { break }
    $wasRunning = $false
    Start-Sleep -Seconds 3
  }
}
Write-Log 'watcher stopped'

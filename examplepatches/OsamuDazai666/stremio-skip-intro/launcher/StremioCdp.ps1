# Minimal Chrome DevTools Protocol client for Stremio's WebView2 (127.0.0.1:9334).
# Dot-source this file.

$script:CdpPort = 9334

function Get-StremioPage {
  try {
    $list = Invoke-RestMethod -UseBasicParsing -TimeoutSec 3 -Uri "http://127.0.0.1:$script:CdpPort/json/list"
  } catch { return $null }
  return $list | Where-Object { $_.type -eq 'page' -and $_.url -like 'https://web.stremio.com/*' } | Select-Object -First 1
}

function Connect-Cdp([string]$WsUrl, [int]$TimeoutMs = 15000) {
  $ws = New-Object System.Net.WebSockets.ClientWebSocket
  if (-not $ws.ConnectAsync([Uri]$WsUrl, [Threading.CancellationToken]::None).Wait($TimeoutMs)) { $ws.Dispose(); throw 'CDP connect timeout' }
  return $ws
}

function Invoke-Cdp {
  # Pass an open -Socket to make several calls on one connection (the caller closes it).
  param([string]$WsUrl, [string]$Method, [hashtable]$Params = @{}, [int]$TimeoutMs = 15000, $Socket)
  $ws = if ($Socket) { $Socket } else { Connect-Cdp $WsUrl $TimeoutMs }
  $ct = [Threading.CancellationToken]::None
  try {
    $json = @{ id = 1; method = $Method; params = $Params } | ConvertTo-Json -Depth 20 -Compress
    $bytes = [Text.Encoding]::UTF8.GetBytes($json)
    $seg = New-Object 'System.ArraySegment[byte]' -ArgumentList @(, $bytes)
    if (-not $ws.SendAsync($seg, [System.Net.WebSockets.WebSocketMessageType]::Text, $true, $ct).Wait($TimeoutMs)) { throw 'CDP send timeout' }
    $buffer = New-Object byte[] 65536
    while ($true) {
      $ms = New-Object System.IO.MemoryStream
      do {
        $rseg = New-Object 'System.ArraySegment[byte]' -ArgumentList @(, $buffer)
        $task = $ws.ReceiveAsync($rseg, $ct)
        if (-not $task.Wait($TimeoutMs)) { throw 'CDP receive timeout' }
        $ms.Write($buffer, 0, $task.Result.Count)
      } while (-not $task.Result.EndOfMessage)
      $reply = [Text.Encoding]::UTF8.GetString($ms.ToArray()) | ConvertFrom-Json
      if ($reply.id -eq 1) { return $reply }
    }
  } finally {
    if (-not $Socket) { $ws.Dispose() }
  }
}

# A page can't see where a chosen file is on disk. Returns the path of the File object
# that $Expression evaluates to, or nothing.
function Get-StremioFilePath($Page, [string]$Expression) {
  $ws = Connect-Cdp $Page.webSocketDebuggerUrl # object ids only live as long as the connection
  try {
    $r = Invoke-Cdp -Socket $ws -Method 'Runtime.evaluate' -Params @{ expression = $Expression }
    $id = $r.result.result.objectId
    if ($id) { return (Invoke-Cdp -Socket $ws -Method 'DOM.getFileInfo' -Params @{ objectId = $id }).result.path }
  } finally {
    $ws.Dispose()
  }
}

function Invoke-StremioEval {
  param($Page, [string]$Expression)
  $r = Invoke-Cdp -WsUrl $Page.webSocketDebuggerUrl -Method 'Runtime.evaluate' -Params @{
    expression = $Expression; returnByValue = $true; awaitPromise = $true
  }
  if ($r.result.exceptionDetails) { throw ('page exception: ' + ($r.result.exceptionDetails | ConvertTo-Json -Depth 5 -Compress)) }
  return $r.result.result.value
}

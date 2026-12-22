<#
.SYNOPSIS
  Turns one of the Stremio plugins on or off. The others are not affected.

.EXAMPLE
  .\Set-StremioPlugin.ps1 subtitles off
#>
param(
  [Parameter(Mandatory)][ValidateSet('skip-intro', 'subtitles', 'audio')][string]$Name,
  [Parameter(Mandatory)][ValidateSet('on', 'off')][string]$State
)

$file = Join-Path (Split-Path -Parent $MyInvocation.MyCommand.Path) 'disabled.txt'
$off = @(if (Test-Path $file) { Get-Content $file | Where-Object { $_ -and $_ -ne $Name } })
if ($State -eq 'off') { $off += $Name }
Set-Content -Path $file -Value $off -Encoding ASCII
Write-Host "$Name is $State. An open Stremio window changes within a few seconds."

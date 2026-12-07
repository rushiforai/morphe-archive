# Usage: scripts/adb.ps1 <adb args...>   e.g. devices -l
. (Join-Path $PSScriptRoot 'tools.ps1')
& $Adb @args
exit $LASTEXITCODE

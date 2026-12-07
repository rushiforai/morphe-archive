# Usage: scripts/dex2jar.ps1 <input.apk|classes.dex> [-o out.jar]
. (Join-Path $PSScriptRoot 'tools.ps1')
& (Join-Path $Tools 'dex-tools-v2.4\d2j-dex2jar.bat') @args
exit $LASTEXITCODE

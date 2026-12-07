# Usage: scripts/morphe-cli.ps1 <morphe-cli args...>
. (Join-Path $PSScriptRoot 'tools.ps1')
& $Java -jar $MorpheCli @args
exit $LASTEXITCODE

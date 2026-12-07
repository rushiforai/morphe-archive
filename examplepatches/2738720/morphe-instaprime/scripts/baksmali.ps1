# Usage: scripts/baksmali.ps1 <baksmali args...>   e.g. d classes.dex -o work\smali
. (Join-Path $PSScriptRoot 'tools.ps1')
& $Java -cp "$SmaliDir\*" org.jf.baksmali.Main @args
exit $LASTEXITCODE

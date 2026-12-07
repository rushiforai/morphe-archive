# Usage: scripts/smali.ps1 <smali args...>   e.g. a -o classes.dex work\smali
. (Join-Path $PSScriptRoot 'tools.ps1')
& $Java -cp "$SmaliDir\*" org.jf.smali.Main @args
exit $LASTEXITCODE

# Usage: scripts/jadx.ps1 <jadx args...>   e.g. --deobf -d work\jadx --deobf-min 3 base.apk
. (Join-Path $PSScriptRoot 'tools.ps1')
& jadx @args
exit $LASTEXITCODE

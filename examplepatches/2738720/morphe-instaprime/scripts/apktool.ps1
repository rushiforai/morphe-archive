# Usage: scripts/apktool.ps1 <apktool args...>   e.g. d -s -f -o work\decoded base.apk
. (Join-Path $PSScriptRoot 'tools.ps1')
& apktool @args
exit $LASTEXITCODE

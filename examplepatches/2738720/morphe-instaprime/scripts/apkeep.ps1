# Usage: scripts/apkeep.ps1 <apkeep args...>   e.g. -a com.instaprime.android@<versionCode> -d apk-pure .
. (Join-Path $PSScriptRoot 'tools.ps1')
& $Apkeep @args
exit $LASTEXITCODE

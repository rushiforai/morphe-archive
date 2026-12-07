# Usage: scripts/apkeditor.ps1 <APKEditor args...>   e.g. m -i split_dir -o base-merged.apk
. (Join-Path $PSScriptRoot 'tools.ps1')
& $Java -jar $APKEditor @args
exit $LASTEXITCODE

$ErrorActionPreference = 'Stop'
$taskRepo = Split-Path -Parent $PSScriptRoot
$taskPatch = Get-Content -Raw -LiteralPath (Join-Path $taskRepo 'patches/src/main/kotlin/app/morphe/patches/chmate/ImageVpnResourcesPatch.kt')
$taskHaiagaru = Get-Content -Raw -LiteralPath (Join-Path $taskRepo 'patches/src/main/kotlin/app/morphe/patches/chmate/HaiagaruPatch.kt')
if ($taskPatch -notmatch 'internal val imageVpnResourcesPatch = resourcePatch\s*\{') { throw 'VPN must be an unnamed dependency' }
if ($taskPatch -notmatch 'dependsOn\(imageVpnTransportPatch\)' -or $taskPatch -notmatch 'image-vpn/downloadable') { throw 'VPN download or transport is missing' }
if ($taskHaiagaru -notmatch 'dependsOn\([^)]*imageVpnResourcesPatch[^)]*imageModerationPatch') { throw 'Haiagaru must include both download capabilities' }
Write-Output 'PASS VPN and image moderation download capabilities included by Haiagaru'

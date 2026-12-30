# Architecture boundary guard for the Harpy extension.
# Fails (exit 1) if the patch grows unapproved host hooks, the backend contract
# leaks host/stock imports, UI code references the stock layer outside the
# allowlist, or any legacy capture/refresh symbols come back.
$ErrorActionPreference = 'Stop'

$repo = if ($PSScriptRoot) { Split-Path -Parent $PSScriptRoot } else { (Get-Location).Path }
$extRoot = Join-Path $repo 'extensions/twitter/src/main/java/app/ra1nify/f4t/extension/twitter'
$patchFile = Join-Path $repo 'patches/src/main/kotlin/app/ra1nify/f4t/twitter/HarpyPatch.kt'
$failures = @()

function Report([bool]$ok, [string]$label) {
    if ($ok) {
        Write-Host "PASS $label"
    } else {
        Write-Host "FAIL $label"
        $script:failures += $label
    }
}

function Find-InFiles($files, [string]$pattern) {
    $hits = @()
    foreach ($f in $files) {
        $m = Select-String -Path $f.FullName -Pattern $pattern -AllMatches -ErrorAction SilentlyContinue
        if ($m) { $hits += $f.Name }
    }
    return ($hits | Sort-Object -Unique)
}

# 1. Patch hooks must match the strict 3-probe headless allowlist exactly.
$raw = Get-Content -Raw -Path $patchFile
$hooks = @([regex]::Matches($raw, 'HARPY_ENTRY->([A-Za-z0-9_]+)') | ForEach-Object { $_.Groups[1].Value } | Sort-Object -Unique)
$expected = @('captureAccountManager','captureUserComponentProvider','onDmEntryWritten') | Sort-Object
Report (($hooks -join ',') -eq ($expected -join ',')) "patch hooks allowlist (found: $($hooks -join ','))"

# 2. Removed passive-capture and UI-trampoline installs must stay gone from the patch.
$oldInstalls = @('installSuccessCapture','installHostCapture','installRepositoryCapture','installPostActionsCapture','installProfileUserCapture','minimalGraph','captureGraphqlRepo(','HARPY_ENTRY->onSuccess','installMainLaunch','onMainCreate','f4tRegisterHarpyCompose','registerCreatePostClass','registerGraphqlRepoClass','registerGraphqlClasses','registerXChatClasses')
$oldHits = @()
foreach ($pat in $oldInstalls) {
    if ($raw.Contains($pat)) { $oldHits += $pat }
}
Report ($oldHits.Count -eq 0) "removed patch installs absent ($($oldHits -join ','))"

# 3. backend/ contract layer stays host-free.
$backendFiles = Get-ChildItem -Path (Join-Path $extRoot 'backend') -Filter '*.java' -File
$backendLeaks = Find-InFiles $backendFiles '^import (com\.x\.|okhttp3\.|app\.ra1nify\.f4t\.extension\.twitter\.stock\.)'
Report ($backendLeaks.Count -eq 0) "backend imports host-free ($($backendLeaks -join ','))"

# 4. Root UI files may reference stock/ only from the composition/adapters.
$rootFiles = Get-ChildItem -Path $extRoot -Filter '*.java' -File
$stockAllowed = @('HarpyEntry.java','HarpyAccount.java','BackendInstaller.java','XChatBridge.java')
$stockOffenders = @()
foreach ($f in $rootFiles) {
    if ($stockAllowed -contains $f.Name) { continue }
    if (Select-String -Path $f.FullName -Pattern 'twitter\.stock\.' -Quiet) { $stockOffenders += $f.Name }
}
Report ($stockOffenders.Count -eq 0) "stock references allowlisted ($($stockOffenders -join ','))"

# 5. Legacy capture/refresh/rawPost/PoC symbols must not return.
$allJava = @($rootFiles) + @(Get-ChildItem -Path (Join-Path $extRoot 'stock') -Filter '*.java' -File) + @($backendFiles)
$legacyPatterns = @(
    'void onSuccess\(Object',
    '\bcaptureHost\s*\(', '\bcaptureRepository\s*\(', '\bcapturePostActions\s*\(',
    '\bcaptureGraphqlRepo\s*\(', '\bcaptureGraphqlApi\s*\(', '\bonProfileUser\s*\(',
    '\bperformPostAction\s*\(', '\brawPost\b', 'StockPoCProbe', '\bcaptureGraph\s*\(',
    'HarpyEntry\.(getItemsForType|getLatestItems|getLatestType|addListener|removeListener|publishItems|getListItems|setActiveListStreamId|getActiveListStreamId)',
    'HarpyEntry\.refresh', 'HarpyEntry\.loadOlder',
    '\bgetItemsForType\s*\(', '\bpublishItems\s*\(', '\brefreshType\s*\(', '\bloadOlder\s*\(',
    'EXTRA_STOCK_HANDOFF', 'stockHandoffPending', 'pendingDeepLinkUrl', 'captureHostActivity'
)
$legacyHits = @()
foreach ($pat in $legacyPatterns) {
    $hits = Find-InFiles $allJava $pat
    if ($hits.Count -gt 0) { $legacyHits += "$pat -> $($hits -join ',')" }
}
Report ($legacyHits.Count -eq 0) "legacy symbols absent ($($legacyHits -join '; '))"

# 6. No literal host class loading from the UI root package.
$hostLoads = Find-InFiles $rootFiles 'Class\.forName\("com\.x\.'
Report ($hostLoads.Count -eq 0) "no Class.forName(com.x.*) in UI root ($($hostLoads -join ','))"

# 7. The GraphqlClient compatibility bridge must stay deleted; pages call HarpyBackend directly.
Report (-not (Test-Path (Join-Path $extRoot 'GraphqlClient.java'))) "GraphqlClient bridge deleted"

# 8. DM store/bridge access only through the backend facade composition root.
$dmAllowed = @('HarpyEntry.java','BackendInstaller.java','DmStore.java','XChatBridge.java')
$dmOffenders = @()
foreach ($f in $rootFiles) {
    if ($dmAllowed -contains $f.Name) { continue }
    if (Select-String -Path $f.FullName -Pattern '\b(DmStore|XChatBridge)\.' -Quiet) { $dmOffenders += $f.Name }
}
Report ($dmOffenders.Count -eq 0) "DM access facade-only ($($dmOffenders -join ','))"

# 9. No direct unsigned HTTP in the UI root; fetching goes through the backend MediaService.
$httpOffenders = Find-InFiles $rootFiles 'openConnection\('
Report ($httpOffenders.Count -eq 0) "no direct HTTP in UI root ($($httpOffenders -join ','))"

# 10. Recursive scan: new subpackages under twitter/ must not escape checks 4/6/8/9.
# backend/ and stock/ are the sanctioned implementation layers; the composition
# root files are exempt by name.
$recursiveExempt = @('HarpyEntry.java','HarpyAccount.java','BackendInstaller.java','DmStore.java','XChatBridge.java')
$recursiveOffenders = @()
$recursiveFiles = Get-ChildItem -Path $extRoot -Filter '*.java' -File -Recurse |
    Where-Object { $_.FullName -notmatch '\\(backend|stock)\\' -and $recursiveExempt -notcontains $_.Name }
foreach ($f in $recursiveFiles) {
    if (Select-String -Path $f.FullName -Pattern '\b(DmStore|XChatBridge)\.|openConnection\(|twitter\.stock\.|Class\.forName\("' -Quiet -ErrorAction SilentlyContinue) {
        $recursiveOffenders += $f.Name
    }
}
Report ($recursiveOffenders.Count -eq 0) "recursive facade scan ($(($recursiveOffenders | Sort-Object -Unique) -join ','))"

# 11. MessagesModel store mutations/reads only through DmService (BackendInstaller composition root).
$mmAllowed = @('BackendInstaller.java','DmStore.java','MessagesModel.java','XChatBridge.java')
$mmOffenders = @()
foreach ($f in $rootFiles) {
    if ($mmAllowed -contains $f.Name) { continue }
    if (Select-String -Path $f.FullName -Pattern 'MessagesModel\.(addListener|removeListener|getConversations|markRead|appendOptimisticMessage|ensureConversation|clearConversations|submitConversations)' -Quiet) { $mmOffenders += $f.Name }
}
Report ($mmOffenders.Count -eq 0) "MessagesModel facade-only ($($mmOffenders -join ','))"

# 12. No direct DisplayMetrics.widthPixels in UI root; layout width goes through
# HarpyLayout (window/content width) or measured container widths.
$widthOffenders = @()
foreach ($f in $recursiveFiles) {
    if ($f.Name -eq 'HarpyLayout.java') { continue }
    if (Select-String -Path $f.FullName -Pattern '\.widthPixels\b' -Quiet -ErrorAction SilentlyContinue) {
        $widthOffenders += $f.Name
    }
}
foreach ($f in $rootFiles) {
    if ($f.Name -eq 'HarpyLayout.java') { continue }
    if ($widthOffenders -contains $f.Name) { continue }
    if (Select-String -Path $f.FullName -Pattern '\.widthPixels\b' -Quiet -ErrorAction SilentlyContinue) {
        $widthOffenders += $f.Name
    }
}
Report ($widthOffenders.Count -eq 0) "no direct widthPixels in UI root ($(($widthOffenders | Sort-Object -Unique) -join ','))"

# 13. Zero MainActivity bytecode hooks in HarpyPatch.kt (manifest XML only).
$mainActivityHookHit = $raw.Contains('Lcom/x/android/main/MainActivity;') -or ($raw -match 'mutableClassDefByOrNull\([^)]*MainActivity')
Report (-not $mainActivityHookHit) "zero MainActivity bytecode hooks"

if ($failures.Count -gt 0) {
    Write-Host "ARCHITECTURE CHECK FAILED ($($failures.Count))"
    exit 1
}
Write-Host "ARCHITECTURE CHECK PASSED"
exit 0

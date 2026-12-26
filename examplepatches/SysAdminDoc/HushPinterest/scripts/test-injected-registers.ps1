<#
.SYNOPSIS
    Exercise DexDiff.java against dex files that break one check each.

.DESCRIPTION
    BadDexFixture.java writes a clean host, a patched build of it that passes every check, and one
    patched build per check that breaks that check and nothing else: a branch into an instruction,
    a branch to itself, a switch case into an instruction, a switch pointed at the other kind of
    table, a branch or switch case onto a payload (a packed or sparse switch's, or
    fill-array-data's) or a move-result, flow that falls into a payload, starts at one or runs off
    the end of the code, an invoke with too few registers, a wide argument split across two
    registers, the static off-by-one, the upper half of a wide parameter read as an object, a
    narrow constant read as a long and the reverse (the Facebook sibling's AMOLED sweep bug on its
    580), either half of a live long overwritten and the other half still read, a broken pair or a
    narrow constant on one arm of a branch or on a loop's back edge, either half of a pair broken
    on one arm moved where the arms meet, a zero on one arm read as a long, a conflict (an object on one arm, an
    int on the other) read by each instruction and in each register that takes a value, or read
    through a copy, a wide move of a conflict, a long and a lone upper half tested against zero,
    an int and an object tested for equality in either order, a move-result the patch separated
    from its invoke, bad try ranges and handlers (a handler at a switch or array payload among
    them), and a move-exception the method's entry reaches. A register out of range fails as its
    own finding: named by a helper added to a host class, as the upper half of a long read from
    the last register, as a long an extension method writes there, and in a guard the patch put
    in a host method. Each of the five ShortcutManager calls the settings patch sends to the
    extension is left in the app's code by a build of its own, which has to fail that call's
    no-call rule and no other. The contract file may hold no no-call rule without such a build,
    and no rule of any other kind, since nothing here builds bad fixtures for one; a malformed
    line of every kind the grammar knows is refused.
    The good build carries the joins, copies and reads ART accepts, a zero tested against
    an object among them, so a check made stricter still has to pass them. Each bad build has to
    fail with findings of its own category only, so a check that fires for the wrong reason fails
    here too. Removed methods and DEX entries, the removal allowlist, and the device tally
    comparison are held to what they did before.
    verify-injected-registers.ps1 also runs end to end with stand-in tools, and its wiring is read
    through the parser (script-wiring.ps1), with the wiring checks themselves tried on copies that
    drop the calls but keep their text, at least one for each rule of what a script can't reach.
#>
[CmdletBinding()]
param(
    [string]$Root,
    [string]$Java,
    [string]$DesktopJar
)

$ErrorActionPreference = 'Stop'
if (-not $Root) { $Root = Split-Path -Parent $PSScriptRoot }
. (Join-Path $PSScriptRoot 'Resolve-Java.ps1')
. (Join-Path $PSScriptRoot 'injected-register-contracts.ps1')
. (Join-Path $PSScriptRoot 'common.ps1')
. (Join-Path $PSScriptRoot 'script-wiring.ps1')

function Assert-True {
    param([bool]$Condition, [string]$Message)
    if (-not $Condition) { throw $Message }
}

# Native calls run with Continue: Windows PowerShell 5.1, which the push hook uses when pwsh isn't
# on git's PATH, turns any line a program writes to stderr into a terminating error under Stop,
# and several cases here are meant to make a program fail. The exit code is what gets judged.
function Invoke-Checked {
    param([string]$Program, [string[]]$Arguments, [string]$Description)
    $ErrorActionPreference = 'Continue'
    $output = @(& $Program @Arguments 2>&1 | ForEach-Object { "$_" })
    if ($LASTEXITCODE -ne 0) {
        throw "$Description exited $LASTEXITCODE.`n$($output -join "`n")"
    }
}

function New-DexApk {
    param([string]$Name, [System.Collections.IDictionary]$Entries)
    $path = Join-Path $caseRoot "$Name.apk"
    $archive = [System.IO.Compression.ZipFile]::Open(
        $path, [System.IO.Compression.ZipArchiveMode]::Create)
    try {
        foreach ($entry in $Entries.GetEnumerator()) {
            [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
                $archive, $entry.Value, $entry.Key,
                [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
        }
    } finally {
        $archive.Dispose()
    }
    return $path
}

function Invoke-DexDiff {
    param([string]$Clean, [string]$Patched, [string]$Allowlist, [string]$Name, [string]$Contracts, [string]$Base, [string]$Selected)
    $report = Join-Path $caseRoot "$Name-report.txt"
    $arguments = @('-Xmx1g', '-cp', $classPath, 'DexDiff', $Clean, $Patched, $report, $Allowlist)
    if ($Contracts) { $arguments += $Contracts }
    if ($Base) { $arguments += $Base } elseif ($Selected) { $arguments += '-' }
    if ($Selected) { $arguments += $Selected }
    $ErrorActionPreference = 'Continue'
    $global:LASTEXITCODE = 0
    $output = @(& $Java @arguments 2>&1 | ForEach-Object { "$_" })
    [pscustomobject]@{ ExitCode = $LASTEXITCODE; Output = $output; Report = $report }
}

# The category of every finding line, and every FAIL line at all, so a fixture that fails for a
# second reason is caught as well as one that fails for none.
function Get-Findings {
    param($Result)
    $fails = @($Result.Output | Where-Object { $_ -like '`[diff`] FAIL*' })
    $categories = @($fails | ForEach-Object {
        if ($_ -match '^\[diff\] FAIL: (register|branch|invoke|parameter|width|try|result|contract): ') { $Matches[1] } else { '?' }
    })
    [pscustomobject]@{ Fails = $fails; Categories = $categories }
}

$equal = Compare-VerifierTallies -Clean @{ lock = 2; class = 1 } -Patched @{ class = 1; lock = 2 }
Assert-True $equal.Valid 'Equal verifier message multisets were rejected.'
$extra = Compare-VerifierTallies -Clean @{ lock = 2 } -Patched @{ lock = 2; verify = 1 }
Assert-True (-not $extra.Valid -and $extra.Deltas.Count -eq 1 -and `
    $extra.Deltas[0].Kind -eq 'extra') 'An extra verifier message was accepted.'
$missing = Compare-VerifierTallies -Clean @{ lock = 2; verify = 1 } -Patched @{ lock = 2 }
Assert-True (-not $missing.Valid -and $missing.Deltas.Count -eq 1 -and `
    $missing.Deltas[0].Kind -eq 'missing') 'A missing verifier message was accepted.'
$reduced = Compare-VerifierTallies -Clean @{ lock = 3 } -Patched @{ lock = 1 }
Assert-True (-not $reduced.Valid -and $reduced.Deltas[0].Difference -eq 2 -and `
    $reduced.Deltas[0].Kind -eq 'missing') 'A reduced verifier message count was accepted.'
$caseChanged = Compare-VerifierTallies -Clean @{ VerifyError = 1 } -Patched @{ verifyerror = 1 }
Assert-True (-not $caseChanged.Valid -and $caseChanged.Deltas.Count -eq 2) `
    'A case-changed verifier message was treated as the same message.'
# The Facebook sibling's 580 raised no verifier message on the emulator, and a patched build that
# adds none is the pass. The device helper proves each run read its file, so the tallies don't have to.
$bothEmpty = Compare-VerifierTallies -Clean @{} -Patched @{}
Assert-True ($bothEmpty.Valid -and $bothEmpty.Deltas.Count -eq 0) 'Two empty verifier tallies were rejected.'
$newError = Compare-VerifierTallies -Clean @{} -Patched @{ 'Verification error in void fixture.Host.<clinit>()' = 1 }
Assert-True (-not $newError.Valid -and $newError.Deltas[0].Kind -eq 'extra') `
    'A verifier error the clean build does not raise was accepted.'

# The calls themselves, as the scripts run them (script-wiring.ps1). Help text, comments, log
# lines, functions nothing calls and dead branches can all name these files too.
$verifier = Join-Path $PSScriptRoot 'verify-injected-registers.ps1'
$allPatches = Join-Path $PSScriptRoot 'verify-all-patches.ps1'
$prePush = Join-Path $PSScriptRoot 'pre-push.ps1'
Assert-True ((Test-DotSourcesFile $verifier 'injected-register-contracts.ps1') -and (Test-TalliesBothSides $verifier)) `
    'The device verifier does not use the exact tally comparison contract.'
Assert-True (Test-RunsDexDiffWithContracts $verifier) 'The verifier does not hold the patched APK to the mutation contracts.'
Assert-True (Test-VerifiesWhatItPatched $allPatches) `
    'verify-all-patches.ps1 does not run the structural checks on the APK it patched.'
Assert-True (Test-PushGateRunsSuite $prePush 'scripts/test-injected-registers.ps1') `
    'The push gate does not run the injected-register fixture test.'
Assert-True ((Get-Content -LiteralPath $prePush -Raw) -notmatch 'so it has nothing to run there') `
    'The push gate still skips a suite it expects when the file is missing.'

# The checks themselves, on copies of those scripts with the wiring taken out in the ways that
# leave its text behind. Each copy has to fail the check it was made for, and an untouched copy
# has to pass it, so a check can't pass here by failing everything.
$wiringCopies = [System.IO.Path]::GetFullPath((Join-Path ([System.IO.Path]::GetTempPath()) `
    ("hushpinterest-wiring-" + [guid]::NewGuid().ToString('N'))))
try {
    New-Item -ItemType Directory -Path $wiringCopies | Out-Null
    $verifierText = [System.IO.File]::ReadAllText($verifier)
    $allPatchesText = [System.IO.File]::ReadAllText($allPatches)
    $prePushSource = [System.IO.File]::ReadAllText($prePush)
    $runsDexDiff = { param($Path) Test-RunsDexDiffWithContracts $Path }
    $dotSourcesContracts = { param($Path) Test-DotSourcesFile $Path 'injected-register-contracts.ps1' }
    $talliesBothSides = { param($Path) Test-TalliesBothSides $Path }
    $verifiesPatched = { param($Path) Test-VerifiesWhatItPatched $Path }
    $gateRunsSuite = { param($Path) Test-PushGateRunsSuite $Path 'scripts/test-injected-registers.ps1' }
    # The nodes the copies take the wiring out around: the & $Java DexDiff call in Invoke-DexDiff,
    # the call to Invoke-DexDiff, the contracts helper's dot-source, verify-all-patches' verifier
    # call, and the pre-push line that runs this suite.
    $dexDiffCall = { param($Node)
        $Node -is [System.Management.Automation.Language.AssignmentStatementAst] -and
        $Node.Extent.Text -like '*DexDiff.java*' }
    $dexDiffRun = { param($Node)
        $Node -is [System.Management.Automation.Language.AssignmentStatementAst] -and
        $Node.Extent.Text -eq '$diff = Invoke-DexDiff' }
    $contractsDotSource = { param($Node)
        $Node -is [System.Management.Automation.Language.CommandAst] -and
        $Node.InvocationOperator -eq [System.Management.Automation.Language.TokenKind]::Dot -and
        $Node.Extent.Text -like '*injected-register-contracts.ps1*' }
    $verifierCall = { param($Node)
        $Node -is [System.Management.Automation.Language.CommandAst] -and
        $Node.Extent.Text -like '*verify-injected-registers.ps1*' }
    $suiteLine = { param($Node)
        $Node -is [System.Management.Automation.Language.AssignmentStatementAst] -and
        $Node.Left.Extent.Text -eq '$suites' -and
        $Node.Extent.Text -like "*'scripts/test-injected-registers.ps1'*" }
    $dexDiffFunction = { param($Node)
        $Node -is [System.Management.Automation.Language.FunctionDefinitionAst] -and $Node.Name -eq 'Invoke-DexDiff' }
    $contractsArgument = "(Join-Path `$PSScriptRoot 'injected-mutation-contracts.txt')"
    # The DexDiff call without the contracts, and the old call kept after it between -Open and
    # -Close: code that can't run for the copies expected to fail, code that can for the rest.
    $parkOldCall = { param([string]$Open, [string]$Close)
        # A local copy, so GetNewClosure takes it along with the two parameters.
        $contracts = $contractsArgument
        Edit-ScriptNode $verifierText $dexDiffCall { param($Text)
            $Text.Replace($contracts, '') + "`n    $Open`n    $Text`n    $Close" }.GetNewClosure() }
    $wiringCases = @(
        @{ Name = 'the untouched verifier'; Check = $runsDexDiff; Expect = $true; Text = $verifierText }
        @{ Name = 'the untouched verifier'; Check = $dotSourcesContracts; Expect = $true; Text = $verifierText }
        @{ Name = 'the untouched verifier'; Check = $talliesBothSides; Expect = $true; Text = $verifierText }
        @{ Name = 'the untouched verify-all-patches.ps1'; Check = $verifiesPatched; Expect = $true; Text = $allPatchesText }
        @{ Name = 'the untouched pre-push.ps1'; Check = $gateRunsSuite; Expect = $true; Text = $prePushSource }
        @{ Name = 'the contracts dropped from the DexDiff call and named in a log line'; Check = $runsDexDiff
            Text = (Edit-ScriptNode $verifierText { param($Node)
                $Node -is [System.Management.Automation.Language.ParenExpressionAst] -and
                $Node.Extent.Text -like '*injected-mutation-contracts.txt*' } { param($Text) '' }) +
                "`nWrite-Host '[registers] DexDiff.java runs without injected-mutation-contracts.txt now'`n" }
        @{ Name = 'the DexDiff function left uncalled'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText { param($Node)
                $Node -is [System.Management.Automation.Language.CommandAst] -and $Node.GetCommandName() -eq 'Invoke-DexDiff'
            } { param($Text) '[pscustomobject]@{ ExitCode = 0; Output = @() }' } }
        @{ Name = 'the DexDiff call behind a return'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffCall { param($Text) "return`n    $Text" } }
        @{ Name = 'the contracts helper dot-sourced in a dead branch'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "if (`$false) { $Text }" } }
        @{ Name = 'the patched tally compared with itself'; Check = $talliesBothSides
            Text = Edit-ScriptNode $verifierText { param($Node)
                $Node -is [System.Management.Automation.Language.CommandAst] -and
                $Node.GetCommandName() -eq 'Compare-VerifierTallies'
            } { param($Text) 'Compare-VerifierTallies -Clean $patchedTally -Patched $patchedTally' } }
        @{ Name = 'the verifier call replaced by a log line naming it'; Check = $verifiesPatched
            Text = Edit-ScriptNode $allPatchesText $verifierCall { param($Text)
                "Write-Host '[verify] skipped verify-injected-registers.ps1 -PatchedApk `$out'" } }
        @{ Name = 'the verifier run on the stock APK'; Check = $verifiesPatched
            Text = Edit-ScriptNode $allPatchesText $verifierCall { param($Text)
                $Text.Replace('-PatchedApk $out', '-PatchedApk $stockApk') } }
        @{ Name = 'the suite line in a block comment'; Check = $gateRunsSuite
            Text = Edit-ScriptNode $prePushSource $suiteLine { param($Text) "<#`n$Text`n#>" } }
        # One copy for each rule of what a script can't reach, each taking the wiring out by that
        # rule alone, so none of them can be dropped without a copy here passing its check.
        @{ Name = 'the contracts helper dot-sourced in a while ($false) body'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "while (`$false) { $Text }" } }
        @{ Name = 'the contracts helper dot-sourced in the else of if ($true)'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "if (`$true) { } else { $Text }" } }
        @{ Name = 'the contracts helper dot-sourced behind if (-not $true)'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "if (-not `$true) { $Text }" } }
        @{ Name = 'the contracts helper dot-sourced behind if (0)'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "if (0) { $Text }" } }
        @{ Name = 'the contracts helper dot-sourced inside a function the script calls'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text)
                "function Import-Contracts { $Text }`nImport-Contracts" } }
        # A script block run with & has a scope of its own too, even around a . { } block, while
        # . { } and ForEach-Object run in the script's.
        @{ Name = 'the contracts helper dot-sourced inside & { }'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "& { $Text }" } }
        @{ Name = 'the contracts helper dot-sourced inside . { } inside & { }'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "& { . { $Text } }" } }
        @{ Name = 'the contracts helper dot-sourced inside & { } inside . { }'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) ". { & { $Text } }" } }
        @{ Name = 'the contracts helper dot-sourced behind if ($false) inside . { }'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) ". { if (`$false) { $Text } }" } }
        @{ Name = 'the contracts helper dot-sourced inside . { }'; Check = $dotSourcesContracts; Expect = $true
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) ". { $Text }" } }
        @{ Name = 'the contracts helper dot-sourced inside ForEach-Object { }'; Check = $dotSourcesContracts; Expect = $true
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "1 | ForEach-Object { $Text }" } }
        @{ Name = 'the DexDiff call behind exit'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffCall { param($Text) "exit 0`n    $Text" } }
        @{ Name = 'the DexDiff call behind throw'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffCall { param($Text) "throw 'stopped'`n    $Text" } }
        @{ Name = 'the DexDiff call behind break'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffCall { param($Text) "break`n    $Text" } }
        @{ Name = 'the DexDiff call behind continue'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffCall { param($Text) "continue`n    $Text" } }
        @{ Name = 'the DexDiff function called only in a dead branch'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text)
                "if (`$false) { $Text }`n`$diff = [pscustomobject]@{ ExitCode = 0; Output = @() }" } }
        @{ Name = 'the patched APK moved off its place in the DexDiff call'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffCall { param($Text)
                $Text.Replace('$CleanMerged $PatchedApk', '$PatchedApk $CleanMerged') } }
        @{ Name = 'the verifier run on the stock APK, which follows -o only in a dead branch'; Check = $verifiesPatched
            Text = Edit-ScriptNode (Edit-ScriptNode $allPatchesText $verifierCall { param($Text)
                $Text.Replace('-PatchedApk $out', '-PatchedApk $stockApk') }) { param($Node)
                $Node -is [System.Management.Automation.Language.AssignmentStatementAst] -and
                $Node.Extent.Text -like "`$arguments = @('patch'*" } { param($Text)
                "$Text`nif (`$false) { `$arguments = @('-o', `$stockApk) }" } }
        @{ Name = 'the suite line behind if ($false)'; Check = $gateRunsSuite
            Text = Edit-ScriptNode $prePushSource $suiteLine { param($Text) "if (`$false) { $Text }" } }
        @{ Name = 'the suite line in an elseif after if ($true)'; Check = $gateRunsSuite
            Text = Edit-ScriptNode $prePushSource { param($Node)
                $Node -is [System.Management.Automation.Language.IfStatementAst] -and
                $Node.Clauses[0].Item1.Extent.Text -eq '$touchesInjectedRegisterVerifier' } { param($Text)
                "if (`$true) { } else$Text" } }
        # Code that never runs though no constant or return right before it says so: a script block
        # nothing runs, an exit in a function that never returns or in an if or a loop that always
        # reaches it, and a condition that compares two constants. The copies expected to pass keep
        # those rules off code that does run: a block run by & or by ForEach-Object, a function
        # that can return, and a loop a break leaves.
        @{ Name = 'the DexDiff call without the contracts, and the old one kept in a script block nothing runs'
            Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffCall { param($Text)
                $Text.Replace("(Join-Path `$PSScriptRoot 'injected-mutation-contracts.txt')", '') +
                "`n    `$previous = { $Text }" } }
        @{ Name = 'the DexDiff function run through & { }'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = & { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff function run through ForEach-Object'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | ForEach-Object { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff call after a function that ends in one that exits'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text)
                "function Stop-Early { Stop-Now }`nfunction Stop-Now { exit 0 }`n`$stopped = Stop-Early`n$Text" } }
        @{ Name = 'the DexDiff call after a function that can return before its exit'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text)
                "function Stop-Early { if (`$Serial) { return }`n    exit 0 }`nStop-Early`n$Text" } }
        @{ Name = 'the DexDiff call after an exit behind if ($true)'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "if (`$true) { exit 0 }`n$Text" } }
        @{ Name = 'the DexDiff call after an exit on every arm that can run'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text)
                "if (`$false) { } elseif (`$Serial) { exit 1 } else { exit 0 }`n$Text" } }
        @{ Name = 'the DexDiff call after while ($true) { exit 0 }'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "while (`$true) { exit 0 }`n$Text" } }
        @{ Name = 'the DexDiff call after a while ($true) a break leaves'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "while (`$true) { break }`n$Text" } }
        @{ Name = 'the contracts helper dot-sourced behind if (1 -gt 2)'; Check = $dotSourcesContracts
            Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "if (1 -gt 2) { $Text }" } }
        @{ Name = 'the suite line behind if (0 -eq 1)'; Check = $gateRunsSuite
            Text = Edit-ScriptNode $prePushSource $suiteLine { param($Text) "if (0 -eq 1) { $Text }" } }
        # The old call kept where a constant settles that it can't run: an -and or -or one side
        # settles, the right of an -and or -or the left side settles, a switch clause that can't
        # match or a default a clause always takes, a foreach over nothing, a catch of a try that
        # can't throw, and a function defined a second time, whose first body never runs.
        @{ Name = 'the old DexDiff call kept behind if ($false -and $Serial)'; Check = $runsDexDiff
            Text = & $parkOldCall 'if ($false -and $Serial) {' '}' }
        @{ Name = 'the old DexDiff call kept behind if ($Serial -and $false)'; Check = $runsDexDiff
            Text = & $parkOldCall 'if ($Serial -and $false) {' '}' }
        @{ Name = 'the old DexDiff call kept behind if (-not ($Serial -or $true))'; Check = $runsDexDiff
            Text = & $parkOldCall 'if (-not ($Serial -or $true)) {' '}' }
        @{ Name = 'the old DexDiff call kept behind if ($true -xor $true)'; Check = $runsDexDiff
            Text = & $parkOldCall 'if ($true -xor $true) {' '}' }
        @{ Name = 'the old DexDiff call kept behind if (-not ($true -and $true))'; Check = $runsDexDiff
            Text = & $parkOldCall 'if (-not ($true -and $true)) {' '}' }
        @{ Name = 'the old DexDiff call kept behind if ($false -or $false)'; Check = $runsDexDiff
            Text = & $parkOldCall 'if ($false -or $false) {' '}' }
        @{ Name = 'the old DexDiff call kept on the right of $false -and'; Check = $runsDexDiff
            Text = & $parkOldCall '$null = $false -and $(' ')' }
        @{ Name = 'the old DexDiff call kept on the right of $true -or'; Check = $runsDexDiff
            Text = & $parkOldCall '$null = $true -or $(' ')' }
        @{ Name = "the old DexDiff call kept in switch ('current') { 'previous' { } }"; Check = $runsDexDiff
            Text = & $parkOldCall "switch ('current') { 'previous' {" '} }' }
        @{ Name = 'the old DexDiff call kept in the default of switch (1) { 1 { } }'; Check = $runsDexDiff
            Text = & $parkOldCall 'switch (1) { 1 { } default {' '} }' }
        @{ Name = 'the old DexDiff call kept in the default of a switch over @()'; Check = $runsDexDiff
            Text = & $parkOldCall 'switch (@()) { default {' '} }' }
        @{ Name = 'the old DexDiff call kept in a foreach over @()'; Check = $runsDexDiff
            Text = & $parkOldCall 'foreach ($unused in @()) {' '}' }
        @{ Name = 'the old DexDiff call kept in a foreach over $null'; Check = $runsDexDiff
            Text = & $parkOldCall 'foreach ($unused in $null) {' '}' }
        @{ Name = 'the old DexDiff call kept in the catch of an empty try'; Check = $runsDexDiff
            Text = & $parkOldCall 'try { } catch {' '}' }
        @{ Name = 'the old DexDiff call kept in the catch of try { return }'; Check = $runsDexDiff
            Text = & $parkOldCall 'try { return } catch {' '}' }
        @{ Name = 'Invoke-DexDiff defined again below it, without the contracts'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffFunction { param($Text) "$Text`n`n" + $Text.Replace($contractsArgument, '') } }
        @{ Name = 'Invoke-DexDiff defined again below it as script:Invoke-DexDiff, without the contracts'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffFunction { param($Text)
                "$Text`n`n" + $Text.Replace($contractsArgument, '').Replace('function Invoke-DexDiff', 'function script:Invoke-DexDiff') } }
        @{ Name = 'Invoke-DexDiff set again through ${function:}, without the contracts'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffFunction { param($Text)
                "$Text`n`n" + $Text.Replace($contractsArgument, '').Replace('function Invoke-DexDiff {', '${function:Invoke-DexDiff} = {') } }
        @{ Name = 'the DexDiff call after a call to function script:Stop-Now { exit 0 }'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "function script:Stop-Now { exit 0 }`nStop-Now`n$Text" } }
        # And where it still runs, so none of those rules reaches code that does.
        @{ Name = 'the old DexDiff call kept behind if ($true -and $Serial)'; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall 'if ($true -and $Serial) {' '}' }
        @{ Name = 'the old DexDiff call kept behind if ($false -or $Serial)'; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall 'if ($false -or $Serial) {' '}' }
        @{ Name = 'the old DexDiff call kept on the right of $Serial -and'; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall '$null = $Serial -and $(' ')' }
        @{ Name = "the old DexDiff call kept in switch ('current') { 'current' { } }"; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall "switch ('current') { 'current' {" '} }' }
        @{ Name = 'the old DexDiff call kept in the default of switch (1) { 2 { } }'; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall 'switch (1) { 2 { } default {' '} }' }
        @{ Name = "the old DexDiff call kept in switch (`$Serial) { 'previous' { } }"; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall "switch (`$Serial) { 'previous' {" '} }' }
        @{ Name = 'the old DexDiff call kept in a foreach over @(1)'; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall 'foreach ($once in @(1)) {' '}' }
        @{ Name = 'the old DexDiff call kept in the catch of a try that can throw'; Check = $runsDexDiff; Expect = $true
            Text = & $parkOldCall 'try { Get-Item -LiteralPath $PatchedApk | Out-Null } catch {' '}' }
        @{ Name = 'Invoke-DexDiff defined once, as script:Invoke-DexDiff'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffFunction { param($Text)
                $Text.Replace('function Invoke-DexDiff', 'function script:Invoke-DexDiff') } }
        # The rules the copies above leave untried: every comparison the parser folds, $null as a
        # constant, an ending call past the first element of a pipeline, a for with no condition
        # at all, and the other ways ForEach-Object and Where-Object get written. The copies
        # expected to pass keep a loop and an if to ending only when they certainly do.
        foreach ($condition in '1 -ne 1', '0 -ge 1', '2 -lt 1', '1 -le 0', "'a' -ceq 'A'", "'a' -cne 'a'",
                "'a' -cgt 'b'", "'a' -cge 'b'", "'b' -clt 'a'", "'b' -cle 'a'", '$null') {
            @{ Name = "the contracts helper dot-sourced behind if ($condition)"; Check = $dotSourcesContracts
                Text = Edit-ScriptNode $verifierText $contractsDotSource { param($Text) "if ($condition) { $Text }" } }
        }
        @{ Name = 'the DexDiff call after $null | Stop-Now, a function that exits'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "function Stop-Now { exit 0 }`n`$null | Stop-Now`n$Text" } }
        @{ Name = 'the DexDiff call after for (;;) { exit 0 }'; Check = $runsDexDiff
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "for (;;) { exit 0 }`n$Text" } }
        # ForEach-Object and Where-Object run only the blocks they're given to run, and only for
        # an item: a block handed to -ArgumentList is a value, and @() gives them nothing.
        @{ Name = 'the old DexDiff call kept in a block handed to ForEach-Object -ArgumentList'; Check = $runsDexDiff
            Text = & $parkOldCall '$null = @(1) | ForEach-Object -ArgumentList {' '} -Process { }' }
        @{ Name = 'the old DexDiff call kept in ForEach-Object over @()'; Check = $runsDexDiff
            Text = & $parkOldCall '$null = @() | ForEach-Object {' '}' }
        @{ Name = 'the old DexDiff call kept in Where-Object over @()'; Check = $runsDexDiff
            Text = & $parkOldCall '$null = @() | Where-Object {' '}' }
        @{ Name = 'the DexDiff function run through ForEach-Object -Process { }'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | ForEach-Object -Process { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff function run through ForEach-Object -Begin { }'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | ForEach-Object -Begin { Invoke-DexDiff } -Process { }' } }
        @{ Name = 'the DexDiff function run through ForEach-Object -End { }'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | ForEach-Object -Process { } -End { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff function run through Where-Object -FilterScript { }'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | Where-Object -FilterScript { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff function run through ForEach-Object over $null, which is one item'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = $null | ForEach-Object { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff function run through ForEach-Object -Process:{ }'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | ForEach-Object -Process:{ Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff function run through Where-Object'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | Where-Object { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff function run through %'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) '$diff = @(1) | % { Invoke-DexDiff }' } }
        @{ Name = 'the DexDiff call after while ($Serial) { exit 0 }'; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "while (`$Serial) { exit 0 }`n$Text" } }
        @{ Name = "the DexDiff call after if (`$Serial) { 'x' } else { exit 0 }"; Check = $runsDexDiff; Expect = $true
            Text = Edit-ScriptNode $verifierText $dexDiffRun { param($Text) "if (`$Serial) { 'x' } else { exit 0 }`n$Text" } }
    )
    $wiringFailures = @()
    $copy = Join-Path $wiringCopies 'copy.ps1'
    foreach ($case in $wiringCases) {
        [System.IO.File]::WriteAllText($copy, $case.Text)
        $expect = $case.ContainsKey('Expect') -and $case.Expect
        if ((& $case.Check $copy) -ne $expect) {
            $wiringFailures += "$($case.Name): the check said $(-not $expect)"
        }
    }
    if ($wiringFailures.Count -ne 0) { throw ("The wiring checks misjudged:`n" + ($wiringFailures -join "`n")) }
} finally {
    Remove-Item -LiteralPath $wiringCopies -Recurse -Force -ErrorAction SilentlyContinue
}

# The verifier run end to end, with stand-ins for the tools it starts: a java that answers the
# version probe and plays DexDiff with the given exit code, an aapt2 that describes Pinterest
# 14.39.0, and an apksigner that reports a Pinterest signer from patches-list.json. With
# -JavaGone the apksigner also deletes that java, which leaves it unable to start by the time
# DexDiff runs, as a JDK replaced mid-run would. A Continue preference around the DexDiff call
# once turned exactly that into '[registers] success.'.
$standIns = [System.IO.Path]::GetFullPath((Join-Path ([System.IO.Path]::GetTempPath()) `
    ("hushpinterest-verifier-standins-" + [guid]::NewGuid().ToString('N'))))
$standInPackage = 'com.pinterest'
$metaSigner = @((Get-Content -LiteralPath (Join-Path (Split-Path -Parent $PSScriptRoot) 'patches-list.json') -Raw |
    ConvertFrom-Json).patches | ForEach-Object { $_.compatibility } |
    Where-Object { $_.packageName -eq $standInPackage } | ForEach-Object { $_.signatures } |
    Sort-Object -Unique | Select-Object -First 1)
Assert-True ($metaSigner.Count -eq 1) "patches-list.json declares no $standInPackage signer for the stand-in apksigner."

function Write-StandIn {
    param([string]$Path, [string]$Text)
    [System.IO.File]::WriteAllText($Path, (($Text -replace "`r`n", "`n") -replace "`n", "`r`n"),
        [System.Text.Encoding]::ASCII)
}

function Invoke-VerifierWithStandIns {
    param([string]$Name, [int]$DexDiffExit, [switch]$JavaGone)
    $case = Join-Path $standIns $Name
    New-Item -ItemType Directory -Path $case -Force | Out-Null
    $javaStandIn = Join-Path $case 'java.cmd'
    Write-StandIn $javaStandIn @"
@echo off
if "%~1"=="-version" (
  echo openjdk version "21.0.0"
  exit /b 0
)
echo [diff] structural findings: 0
exit /b $DexDiffExit
"@
    Write-StandIn (Join-Path $case 'javac.cmd') "@echo off`nexit /b 0`n"
    Write-StandIn (Join-Path $case 'aapt2.cmd') @"
@echo off
echo   E: manifest (line=2)
echo     A: http://schemas.android.com/apk/res/android:versionCode(0x0101021b)=511908382
echo     A: http://schemas.android.com/apk/res/android:versionName(0x0101021c)="14.39.0" (Raw: "14.39.0")
echo     A: package="$standInPackage" (Raw: "$standInPackage")
exit /b 0
"@
    $delete = if ($JavaGone) { "del /f /q `"$javaStandIn`"" } else { 'rem' }
    Write-StandIn (Join-Path $case 'apksigner.bat') @"
@echo off
$delete
echo Signer #1 certificate SHA-256 digest: $($metaSigner[0])
exit /b 0
"@
    foreach ($file in 'clean.apk', 'patched.apk', 'desktop.jar', 'android.jar', 'api-versions.xml') {
        [System.IO.File]::WriteAllText((Join-Path $case $file), 'stand-in')
    }
    $ErrorActionPreference = 'Continue'
    $global:LASTEXITCODE = 0
    $output = @(& (Get-Process -Id $PID).Path -NoProfile -NonInteractive -ExecutionPolicy Bypass -File $verifier `
        -CleanApk (Join-Path $case 'clean.apk') -PatchedApk (Join-Path $case 'patched.apk') `
        -ReportPath (Join-Path $case 'report.txt') -Java $javaStandIn -DesktopJar (Join-Path $case 'desktop.jar') `
        -Aapt2 (Join-Path $case 'aapt2.cmd') -AndroidJar (Join-Path $case 'android.jar') `
        -ApiVersions (Join-Path $case 'api-versions.xml') 2>&1 | ForEach-Object { "$_" })
    [pscustomobject]@{ ExitCode = $LASTEXITCODE; Output = $output; Text = $output -join "`n" }
}

# The verifier's two 8 GB checks each wait for a slot in the machine's build queue. Here a stand-in
# queue takes the real one's place: it lets each job straight through and writes down what took a
# slot and what gave one back, a java that never started included.
$savedQueueScript = $env:BUILD_QUEUE_SCRIPT
$savedQueuePriority = $env:BUILD_QUEUE_PRIORITY
try {
    New-Item -ItemType Directory -Path $standIns | Out-Null
    $queueLog = Join-Path $standIns 'queue.log'
    $quotedLog = "'" + $queueLog.Replace("'", "''") + "'"
    $fakeQueue = Join-Path $standIns 'build-queue.ps1'
    Set-Content -LiteralPath $fakeQueue -Encoding ASCII -Value @(
        'param([switch]$Status, [string]$Label, [string]$Priority, [string]$Run)',
        'function Enter-BuildQueue {',
        '    param([string]$Label = ''build'', [string]$Priority)',
        "    Add-Content -LiteralPath $quotedLog -Value ""enter `$Label""",
        '    return [pscustomobject]@{ slot = 0; label = $Label }',
        '}',
        'function Exit-BuildQueue { param($Ticket) ' + "Add-Content -LiteralPath $quotedLog -Value ""exit `$(`$Ticket.label)"" }",
        'function Get-BuildQueueMask { param([int]$Slot) [System.Diagnostics.Process]::GetCurrentProcess().ProcessorAffinity }')
    $env:BUILD_QUEUE_SCRIPT = $fakeQueue
    $env:BUILD_QUEUE_PRIORITY = $null
    # Each run has to reach the DexDiff call, or a stand-in that broke early would pass the checks below.
    $reached = '(?m)^\[registers\] patched '
    $passed = Invoke-VerifierWithStandIns -Name 'passed' -DexDiffExit 0
    Assert-True ($passed.ExitCode -eq 0 -and $passed.Text -match $reached -and
        $passed.Output -contains '[registers] success.') `
        "The verifier did not pass a comparison DexDiff passed.`n$($passed.Text)"
    $queued = @(Get-Content -LiteralPath $queueLog) -join '|'
    Assert-True ($queued -ceq ('enter hushpinterest dex diff|exit hushpinterest dex diff|' +
        'enter hushpinterest host references|exit hushpinterest host references')) `
        "The verifier did not run each check in a build queue slot of its own: $queued"
    Remove-Item -LiteralPath $queueLog -Force
    $refused = Invoke-VerifierWithStandIns -Name 'refused' -DexDiffExit 1
    Assert-True ($refused.ExitCode -eq 1 -and $refused.Text -match $reached -and
        $refused.Text -match 'FAIL: the dex comparison exited 1' -and
        $refused.Output -notcontains '[registers] success.') `
        "The verifier did not fail a comparison DexDiff failed.`n$($refused.Text)"
    Remove-Item -LiteralPath $queueLog -Force -ErrorAction SilentlyContinue
    $gone = Invoke-VerifierWithStandIns -Name 'java-gone' -DexDiffExit 0 -JavaGone
    Assert-True ($gone.ExitCode -ne 0 -and $gone.Text -match $reached -and
        $gone.Output -notcontains '[registers] success.' -and $gone.Text -notmatch '\[registers\] static: ') `
        "The verifier passed a run whose java could not start for DexDiff (exit $($gone.ExitCode)).`n$($gone.Text)"
    $queued = @(Get-Content -LiteralPath $queueLog) -join '|'
    Assert-True ($queued -ceq 'enter hushpinterest dex diff|exit hushpinterest dex diff') `
        "A DexDiff whose java could not start kept its build queue slot: $queued"
} finally {
    $env:BUILD_QUEUE_SCRIPT = $savedQueueScript
    $env:BUILD_QUEUE_PRIORITY = $savedQueuePriority
    Remove-Item -LiteralPath $standIns -Recurse -Force -ErrorAction SilentlyContinue
}

$Java = Resolve-Java -Explicit $Java
$DesktopJar = Resolve-DesktopCli -Explicit $DesktopJar -Root $Root -Required
$javac = Join-Path (Split-Path -Parent $Java) 'javac.exe'
if (-not (Test-Path -LiteralPath $javac -PathType Leaf)) { throw "Required tool not found: $javac" }
$contracts = Join-Path $PSScriptRoot 'injected-mutation-contracts.txt'
$featureContracts = $contracts

$tempBase = [System.IO.Path]::GetFullPath([System.IO.Path]::GetTempPath())
$caseRoot = [System.IO.Path]::GetFullPath((Join-Path $tempBase `
    ("hushpinterest-register-test-" + [guid]::NewGuid().ToString('N'))))
$requiredPrefix = $tempBase.TrimEnd([System.IO.Path]::DirectorySeparatorChar) + `
    [System.IO.Path]::DirectorySeparatorChar
if (-not $caseRoot.StartsWith($requiredPrefix, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "Refusing to create test files outside the temporary directory: $caseRoot"
}

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
try {
    New-Item -ItemType Directory -Path $caseRoot | Out-Null
    # Compiled once rather than launched from source per case: the same code, a fraction of the time.
    $classes = Join-Path $caseRoot 'classes'
    Invoke-Checked -Program $javac -Arguments @('-encoding', 'UTF-8', '-cp', $DesktopJar, '-sourcepath', $PSScriptRoot, '-d', $classes,
        (Join-Path $PSScriptRoot 'DexDiff.java'), (Join-Path $PSScriptRoot 'BadDexFixture.java'),
        (Join-Path $PSScriptRoot 'FeatureDexFixture.java'), (Join-Path $PSScriptRoot 'ControlFlowFixture.java')) `
        -Description 'javac for DexDiff and its fixtures'
    $classPath = $DesktopJar + [System.IO.Path]::PathSeparator + $classes
    Invoke-Checked -Program $Java -Arguments @('-Xmx256m', '-cp', $classPath, 'ControlFlowFixture') `
        -Description 'ControlFlowFixture object and wide disabled paths'
    $dexDir = Join-Path $caseRoot 'dex'
    Invoke-Checked -Program $Java -Arguments @('-cp', $classPath, 'BadDexFixture', $dexDir) `
        -Description 'BadDexFixture'
    function Get-Dex([string]$Name) { Join-Path $dexDir "$Name.dex" }

    $emptyAllowlist = Join-Path $caseRoot 'empty-allowlist.txt'
    [System.IO.File]::WriteAllText($emptyAllowlist, "# nothing reviewed`n")
    # Neutral instruction fixtures carry no Pinterest status class. Use the legacy grammar for
    # those cases; production feature contracts must reject a missing status class, not skip it.
    $contracts = Join-Path $caseRoot 'legacy-contracts.txt'
    [IO.File]::WriteAllLines($contracts, [string[]]@(Get-Content -LiteralPath $featureContracts |
        Where-Object { $_ -match '^\s*no-call\s' }), [Text.UTF8Encoding]::new($false))
    $cleanApk = New-DexApk -Name 'clean' -Entries ([ordered]@{ 'classes.dex' = (Get-Dex 'clean') })

    $good = Invoke-DexDiff -Clean $cleanApk -Patched (New-DexApk -Name 'good' -Entries ([ordered]@{
        'classes.dex' = (Get-Dex 'good') })) -Allowlist $emptyAllowlist -Name 'good' -Contracts $contracts
    Assert-True ($good.ExitCode -eq 0) "The patched build that breaks nothing failed.`n$($good.Output -join "`n")"
    Assert-True ((Get-Findings $good).Fails.Count -eq 0) "The good build printed a FAIL line.`n$($good.Output -join "`n")"
    Assert-True (($good.Output -join "`n") -match 'structural findings: 0') `
        "The good build did not report its structural count.`n$($good.Output -join "`n")"
    # The settings patch sends each of these ShortcutManager calls to SettingsEntry, and the fixture's
    # publisher makes each one from a method of its own (Caller). Every no-call rule in the contract
    # file has to be one of them, or a rule with no bad build below would pass on "0 call sites".
    $shortcutCalls = @(
        [pscustomobject]@{ Case = 'push'; Call = 'pushDynamicShortcut'; Takes = 'Landroid/content/pm/ShortcutInfo;'; Answers = 'V'; Caller = 'push' }
        [pscustomobject]@{ Case = 'add'; Call = 'addDynamicShortcuts'; Takes = 'Ljava/util/List;'; Answers = 'Z'; Caller = 'add' }
        [pscustomobject]@{ Case = 'set'; Call = 'setDynamicShortcuts'; Takes = 'Ljava/util/List;'; Answers = 'Z'; Caller = 'set' }
        [pscustomobject]@{ Case = 'update'; Call = 'updateShortcuts'; Takes = 'Ljava/util/List;'; Answers = 'Z'; Caller = 'update' }
        [pscustomobject]@{ Case = 'remove-all'; Call = 'removeAllDynamicShortcuts'; Takes = ''; Answers = 'V'; Caller = 'removeAll' }
    )
    foreach ($shortcut in $shortcutCalls) {
        $shortcut | Add-Member -NotePropertyName Callee -NotePropertyValue (
            "Landroid/content/pm/ShortcutManager;->$($shortcut.Call)($($shortcut.Takes))$($shortcut.Answers)")
        $shortcut | Add-Member -NotePropertyName Site -NotePropertyValue (
            "Lfixture/Shortcuts;->$($shortcut.Caller)(Landroid/content/pm/ShortcutManager;$($shortcut.Takes))$($shortcut.Answers)")
    }
    $noCallRules = @(Get-Content -LiteralPath $contracts | Where-Object { $_ -match '^\s*no-call\s' } |
        ForEach-Object { ($_.Trim() -split '\s+')[1] } | Sort-Object)
    $shortcutCallees = @($shortcutCalls | ForEach-Object { $_.Callee } | Sort-Object)
    Assert-True (($noCallRules -join "`n") -ceq ($shortcutCallees -join "`n")) `
        ("The contract file's no-call rules and this suite's shortcut builds name different calls.`n" +
        "Contract file:`n$($noCallRules -join "`n")`nThis suite:`n$($shortcutCallees -join "`n")")
    foreach ($shortcut in $shortcutCalls) {
        Assert-True (($good.Output -join "`n") -match [regex]::Escape(
            "no-call $($shortcut.Callee) outside Lapp/hushpinterest/extension/: 0 call sites")) `
            ("The good build's $($shortcut.Call), sent to the stand-in whose own call is inside the extension, " +
            "was not reported clean.`n$($good.Output -join "`n")")
    }
    # Family fixtures exercise final flags and actual bytecode. Every declared capability needs a
    # mutation rule, and every production flag needs a declared owner, so new rules cannot pass unused.
    $otherRules = @(Get-Content -LiteralPath $featureContracts | ForEach-Object { $_.Trim() } |
        Where-Object { $_ -and -not $_.StartsWith('#') -and $_ -notmatch '^(no-call\s|family\||mutation\|)' })
    Assert-True ($otherRules.Count -eq 0) `
        ("The contract file holds rules this suite builds no bad fixtures for:`n$($otherRules -join "`n")")
    $families = @(Get-Content -LiteralPath $featureContracts | Where-Object { $_.StartsWith('family|') } |
        ForEach-Object { $values = $_ -split '\|'; [pscustomobject]@{ Flag = $values[1]; Name = $values[2]; Caps = @($values[3] -split ',' | Where-Object { $_ }) } })
    Assert-True ($families.Count -eq 59) 'Every one of the 59 installed families needs a compiled contract.'
    # A family with no capability is applied whole when patching or fails the patch, and only these four are.
    $manifestOnly = @($families | Where-Object { $_.Caps.Count -eq 0 } | ForEach-Object { $_.Flag })
    Assert-True (($manifestOnly -join ',') -ceq 'hideRecentsPreview,removeAdTrackingPermissions,spoofSignature,changePackageName,customFont') "Only Hide recent apps preview, Remove ad tracking permissions, Spoof signature for Google sign-in, Change package name and Custom font have no capability, not: $($manifestOnly -join ', ')"
    $declaredFlags = @($families | ForEach-Object { $_.Flag; $_.Caps } | Sort-Object)
    $statusSource = Join-Path $Root 'extensions/pinterest/src/main/java/app/hushpinterest/extension/pinterest/settings/SettingsStatus.java'
    $sourceFlags = @([regex]::Matches([IO.File]::ReadAllText($statusSource), 'public static boolean ([A-Za-z0-9]+)\(\)') |
        ForEach-Object { $_.Groups[1].Value } | Sort-Object)
    Assert-True (($declaredFlags -join "`n") -ceq ($sourceFlags -join "`n")) 'Compiled contracts and production installed/capability flags differ.'
    $mutationCaps = @(Get-Content -LiteralPath $featureContracts | Where-Object { $_.StartsWith('mutation|') } |
        ForEach-Object { ($_ -split '\|')[1] -split ',' } | Where-Object { $_ -ne 'settings' -and $manifestOnly -cnotcontains $_ } | Sort-Object)
    $familyCaps = @($families | ForEach-Object { $_.Caps } | Sort-Object)
    Assert-True (($mutationCaps -join "`n") -ceq ($familyCaps -join "`n")) 'A capability has no mutation rule or has duplicated ownership.'
    Invoke-Checked -Program $Java -Arguments @('-cp', $classPath, 'FeatureDexFixture', $dexDir, $featureContracts) `
        -Description 'FeatureDexFixture'
    $featureApks = @{}
    function Get-FeatureApk([string]$Name) {
        if (-not $featureApks.ContainsKey($Name)) { $featureApks[$Name] = New-DexApk -Name $Name -Entries ([ordered]@{ 'classes.dex' = (Get-Dex $Name) }) }
        $featureApks[$Name]
    }
    $featureCases = [ordered]@{
        'feature-unselected' = $true
        'feature-settings-missing-home-intent' = $false
        'feature-native-settings-good' = $true
        'feature-native-settings-missing-row' = $false
        'feature-native-settings-duplicate-row' = $false
        'feature-native-settings-missing-click' = $false
        'feature-native-settings-wrong-identity' = $false
        'feature-native-settings-wrong-title' = $false
        'feature-native-settings-wrong-view-type' = $false
        'feature-native-settings-missing-interface' = $false
        'feature-internal-dependencies' = $true
        'feature-unknown-public' = $false
        'feature-no-status' = $false
        'feature-nonboolean-status' = $false
        'feature-guard-good' = $true
        'feature-guard-missing' = $false
        'feature-guard-duplicate' = $false
        'feature-guard-misrouted' = $false
        'feature-guard-bad-fallback' = $false
        'feature-guard-changed-original' = $false
        'feature-guard-false-capability' = $false
        'feature-guard-unselected-call' = $false
        'feature-guard-missing-callee' = $false
        'feature-guard-unreachable-control' = $false
        'feature-guard-interior-good' = $true
        'feature-guard-interior-bad' = $false
        'feature-profile-good' = $true
        'feature-profile-missing-header' = $false
        'feature-profile-missing-about' = $false
        'feature-profile-duplicate' = $false
        'feature-profile-wrong-argument' = $false
        'feature-profile-bad-fallback' = $false
        'feature-browser-id-good' = $true
        'feature-browser-id-missing' = $false
        'feature-browser-id-misrouted' = $false
        'feature-browser-id-bad-fallback' = $false
        'feature-browser-id-save-missing' = $false
        'feature-browser-id-save-bad-fallback' = $false
        'feature-browser-id-changed-original' = $false
        'feature-browser-id-false-capability' = $false
        'feature-browser-id-bad-stub' = $false
        'feature-browser-id-gmscore-renamed' = $true
        'feature-browser-id-gmscore-eight' = $true
        'feature-browser-id-gmscore-unselected' = $false
        'feature-browser-id-gmscore-other-package' = $false
        'feature-sign-in-failure-good' = $true
        'feature-sign-in-failure-missing' = $false
        'feature-sign-in-failure-late' = $false
        'feature-sign-in-failure-wrong-argument' = $false
        'feature-sign-in-failure-false-capability' = $false
        'feature-feed-ads' = $true
        'feature-feed-ai' = $true
        'feature-feed-shopping' = $true
        'feature-feed-videos' = $true
        'feature-feed-shared' = $true
        'feature-feed-duplicate' = $false
        'feature-feed-wrong-register' = $false
        'feature-feed-wrong-result' = $false
        'feature-feed-unreachable-control' = $false
        'feature-links-good' = $true
        'feature-links-left-original' = $false
        'feature-links-wrong-register' = $false
        'feature-links-missing-original-fallback' = $false
        'feature-links-partial' = $true
        'feature-links-false-capability' = $false
        'feature-links-unreachable-putStringExtra-fallback' = $false
        'feature-links-unreachable-putTextExtra-fallback' = $false
        'feature-links-unreachable-newPlainText-fallback' = $false
        'feature-links-unreachable-control' = $false
        'feature-links-unreachable-helper-control' = $false
        'feature-links-disabled-misses-fallback' = $false
        'feature-links-guarded-fallback-good' = $true
        'feature-links-branch-fallback-good' = $true
        'feature-links-doubled-host-good' = $true
        'feature-links-doubled-bad' = $false
        'feature-shortcuts-branch-good' = $true
        'feature-optional-absent' = $true
        'feature-optional-unrelated' = $true
        'feature-save-toasts-good' = $true
        'feature-save-toasts-bad-text-stub' = $false
        'feature-save-toasts-no-text' = $true
        'feature-save-toasts-no-text-claimed' = $false
        'feature-amoled-partial' = $true
        'feature-amoled-partial-claimed' = $false
        'feature-amoled-no-glass' = $true
        'feature-amoled-doubled' = $false
    }
    # A whole family whose mutation rule gives it code of its own (Change package name, Custom font)
    # needs that code, so FeatureDexFixture's bare build of it is a missing one.
    $mutatedFlags = @(Get-Content -LiteralPath $featureContracts | Where-Object { $_.StartsWith('mutation|') } |
        ForEach-Object { ($_ -split '\|')[1] -split ',' })
    foreach ($family in $families) {
        if ($family.Caps.Count -eq 0 -and $mutatedFlags -cnotcontains $family.Flag) {
            $featureCases["feature-installed-only-$($family.Flag)"] = $true
            $featureCases["feature-installed-unselected-$($family.Flag)"] = $false
        } else {
            $featureCases["feature-installed-missing-$($family.Flag)"] = $false
        }
        $featureCases["feature-selected-missing-$($family.Flag)"] = $false
    }
    foreach ($shortcut in $shortcutCalls) { $featureCases["feature-shortcuts-unreachable-$($shortcut.Call)"] = $false }
    foreach ($shape in 'copied-fallback', 'copied-from16-fallback', 'copied-16-fallback', 'copied-two-register-fallback',
            'copied-prezero-fallback', 'copied-overwrite-alias', 'copied-overwrite-source', 'copied-branch-fallback', 'copied-loop-fallback') {
        $featureCases["feature-links-$shape-good"] = $true
        $featureCases["feature-links-$shape-bad"] = $false
    }
    $integerShapes = @(foreach ($operation in 'and', 'or', 'xor', 'xor-not') {
        foreach ($form in 'register', 'twoaddr', 'lit8', 'lit16') { "integer-$operation-$form" }
    }) + @('or-set', 'and-unknown', 'chain', 'overwrite', 'branch', 'loop', 'neg', 'not', 'narrow', 'add', 'rsub', 'shift', 'div', 'zero-divisor' |
        ForEach-Object { "integer-$_" })
    foreach ($shape in $integerShapes) {
        $featureCases["feature-links-$shape-good"] = $true
        $featureCases["feature-links-$shape-bad"] = $false
    }
    $compiledCases = @(Get-ChildItem -LiteralPath $dexDir -Filter '*.selected' | ForEach-Object { $_.BaseName } | Sort-Object)
    $coveredCases = @($featureCases.Keys | Sort-Object)
    Assert-True (($compiledCases -join "`n") -ceq ($coveredCases -join "`n")) 'A compiled family fixture has no result assertion.'
    foreach ($entry in $featureCases.GetEnumerator()) {
        $name = $entry.Key
        $cleanName = if ($name -eq 'feature-links-partial') { 'feature-links-partial-clean' }
            elseif ($name -eq 'feature-links-doubled-host-good') { 'feature-links-doubled-clean' }
            elseif ($name -like 'feature-profile-*') { 'feature-profile-clean' }
            elseif ($name -like 'feature-native-settings-*') { 'feature-native-settings-clean' }
            elseif ($name -like 'feature-browser-id-*') { 'feature-browser-id-clean' }
            elseif ($name -like 'feature-sign-in-failure-*') { 'feature-sign-in-failure-clean' }
            elseif ($name -like 'feature-guard-interior-*') { 'feature-guard-interior-clean' }
            elseif ($name -like 'feature-save-toasts-no-text*') { 'feature-save-toasts-no-text-clean' }
            elseif ($name -like 'feature-save-toasts-*') { 'feature-save-toasts-clean' }
            elseif ($name -like 'feature-amoled-partial*') { 'feature-amoled-partial-clean' }
            elseif ($name -like 'feature-amoled-*') { "$name-clean" }
            elseif ($name -eq 'feature-optional-unrelated') { 'feature-optional-unrelated-clean' }
            elseif ($name -eq 'feature-optional-absent') { 'feature-optional-clean' } else { 'feature-clean' }
        $result = Invoke-DexDiff -Clean (Get-FeatureApk $cleanName) -Patched (Get-FeatureApk $name) `
            -Allowlist $emptyAllowlist -Name $name -Contracts $featureContracts -Selected (Join-Path $dexDir "$name.selected")
        $findings = Get-Findings $result
        $text = $result.Output -join "`n"
        if ($entry.Value) {
            Assert-True ($result.ExitCode -eq 0 -and $findings.Fails.Count -eq 0) "Valid family fixture $name failed.`n$text"
        } else {
            Assert-True ($result.ExitCode -ne 0 -and $findings.Categories.Count -gt 0 -and
                @($findings.Categories | Where-Object { $_ -ne 'contract' }).Count -eq 0) "Unsafe family fixture $name was not refused for contracts alone.`n$text"
        }
        if ($name -like 'feature-selected-missing-*' -or $name -like 'feature-installed-unselected-*') {
            Assert-True ($text.Contains('installed flag disagrees with selected patches and clean capability')) "Selected failed family $name was not distinguished from an intentionally unselected family.`n$text"
        }
        if ($name -eq 'feature-guard-interior-bad') {
            Assert-True ($text.Contains('middle of an injected block')) "An original back edge redirected into an enabled-only return was accepted.`n$text"
        }
        if ($name -eq 'feature-links-doubled-bad') {
            Assert-True ($text.Contains('passes one register twice')) "A hook given one register twice, where the host passed two, was accepted.`n$text"
        }
        if ($name -eq 'feature-unknown-public') {
            Assert-True ($text.Contains('unknown selected patch Hide imaginary pins')) "An unknown public patch selection was accepted.`n$text"
        }
        if ($name -like 'feature-links-unreachable-*-fallback' -or $name -like 'feature-shortcuts-unreachable-*') {
            Assert-True ($text.Contains('no reachable original framework call fallback')) "A disconnected original framework call in $name passed as a fallback.`n$text"
        }
        if ($name -like '*unreachable-control' -or $name -eq 'feature-links-unreachable-helper-control') {
            Assert-True ($text.Contains('unreachable required family control')) "An early return disconnected the family control in $name without detection.`n$text"
        }
        if ($name -eq 'feature-links-disabled-misses-fallback' -or $name -like 'feature-links-copied-*-bad' -or $name -like 'feature-links-integer-*-bad') {
            Assert-True ($text.Contains('fallback after its disabled family control')) "An original call disconnected from the disabled family path passed as a fallback.`n$text"
        }
        $shortBuildReason = switch ($name) {
            'feature-save-toasts-bad-text-stub' { "text toast stub doesn't ask each of" }
            'feature-save-toasts-no-text-claimed' { 'saveToasts flag is true, clean target requires false' }
            'feature-amoled-partial-claimed' { 'blackComments flag is true, clean target requires false' }
            'feature-amoled-doubled' { 'has 2 clean targets, expected 1' }
        }
        if ($shortBuildReason) {
            Assert-True ($text.Contains($shortBuildReason)) "The fixture $name wasn't refused for its own fault ($shortBuildReason).`n$text"
        }
        $signInReason = switch ($name) {
            'feature-sign-in-failure-missing' { 'requestFailed(Ljava/lang/Exception;)V has 0 calls' }
            'feature-sign-in-failure-late' { "doesn't get the exception ahead of" }
            'feature-sign-in-failure-wrong-argument' { "doesn't get the exception ahead of" }
            'feature-sign-in-failure-false-capability' { 'signInFailure flag is false, clean target requires true' }
        }
        if ($signInReason) {
            Assert-True ($text.Contains($signInReason)) "The sign-in fixture $name wasn't refused for its own fault ($signInReason).`n$text"
        }
        $browserIdReason = switch ($name) {
            'feature-browser-id-missing' { 'skipBrowserId(Ljava/lang/String;)Z has 0 calls' }
            'feature-browser-id-misrouted' { 'misrouted call' }
            'feature-browser-id-bad-fallback' { "isn't a guarded prefix with a null answer" }
            'feature-browser-id-save-missing' { 'saveBrowserId(Ljava/lang/Object;Ljava/lang/String;[BLjava/lang/Object;)Ljava/lang/Object; has 0 calls' }
            'feature-browser-id-save-bad-fallback' { "isn't a guarded prefix with its own answer" }
            'feature-browser-id-changed-original' { 'beyond its validated mutations' }
            'feature-browser-id-false-capability' { 'browserId flag is false, clean target requires true' }
            'feature-browser-id-bad-stub' { 'where the clean APK has' }
            'feature-browser-id-gmscore-unselected' { 'beyond its validated mutations' }
            'feature-browser-id-gmscore-other-package' { 'beyond its validated mutations' }
        }
        if ($browserIdReason) {
            Assert-True ($text.Contains($browserIdReason)) "The Block Store fixture $name wasn't refused for its own fault ($browserIdReason).`n$text"
        }
    }
    $duplicateFlags = Invoke-DexDiff -Clean (Get-FeatureApk 'feature-clean') -Patched (New-DexApk -Name 'feature-duplicate-flags' -Entries ([ordered]@{
        'classes.dex' = (Get-Dex 'feature-unselected'); 'classes2.dex' = (Get-Dex 'feature-status-copy') })) `
        -Allowlist $emptyAllowlist -Name 'feature-duplicate-flags' -Contracts $featureContracts -Selected (Join-Path $dexDir 'feature-unselected.selected')
    Assert-True ($duplicateFlags.ExitCode -ne 0 -and ($duplicateFlags.Output -join "`n").Contains('duplicated compiled method')) `
        "Duplicated installed flags were accepted.`n$($duplicateFlags.Output -join "`n")"

    $bad = [ordered]@{
        'bad-branch' = 'branch'
        'bad-branch-self' = 'branch'
        'bad-switch-case' = 'branch'
        'bad-switch-to-payload' = 'branch'
        'bad-switch-to-result' = 'branch'
        'bad-goto-to-payload' = 'branch'
        'bad-goto-to-array-payload' = 'branch'
        'bad-switch-to-array-payload' = 'branch'
        'bad-sparse-case-to-payload' = 'branch'
        'bad-packed-switch-sparse-table' = 'branch'
        'bad-sparse-switch-packed-table' = 'branch'
        'bad-fallthrough-into-payload' = 'branch'
        'bad-payload-at-entry' = 'branch'
        'bad-branch-to-result' = 'branch'
        'bad-walk-off-end' = 'branch'
        'bad-goto-to-handler' = 'branch'
        'bad-fallthrough-handler' = 'try'
        'bad-move-exception-entry' = 'try'
        'bad-wide-high-clobber' = 'width'
        'bad-wide-high-clobber-branch' = 'width'
        'bad-wide-high-clobber-loop' = 'width'
        'bad-wide-low-clobber' = 'width'
        'bad-wide-below-pair' = 'width'
        'bad-invoke-count' = 'invoke'
        'bad-wide-split' = 'invoke'
        'bad-static-parameter' = 'parameter'
        'bad-wide-parameter' = 'parameter'
        'bad-narrow-for-wide' = 'width'
        'bad-narrow-for-wide-branch' = 'width'
        'bad-narrow-shift' = 'width'
        'bad-wide-for-narrow' = 'width'
        'bad-conflict-if-eqz' = 'width'
        'bad-conflict-if-ne' = 'width'
        'bad-conflict-if-lt' = 'width'
        'bad-conflict-switch' = 'width'
        'bad-conflict-monitor-enter' = 'width'
        'bad-conflict-throw' = 'width'
        'bad-conflict-check-cast' = 'width'
        'bad-conflict-instance-of' = 'width'
        'bad-conflict-array-length' = 'width'
        'bad-conflict-new-array' = 'width'
        'bad-conflict-filled-new-array' = 'width'
        'bad-conflict-fill-array-data' = 'width'
        'bad-conflict-if-nez' = 'width'
        'bad-conflict-if-eq' = 'width'
        'bad-conflict-if-eq-second' = 'width'
        'bad-conflict-if-gez' = 'width'
        'bad-conflict-if-lt-second' = 'width'
        'bad-conflict-sparse-switch' = 'width'
        'bad-conflict-monitor-exit' = 'width'
        'bad-conflict-filled-new-array-range' = 'width'
        'bad-broken-high-if-eqz' = 'width'
        'bad-if-eq-int-object' = 'width'
        'bad-if-ne-object-int' = 'width'
        'bad-wide-if-eqz' = 'width'
        'bad-broken-low-move' = 'width'
        'bad-broken-high-move' = 'width'
        'bad-conflict-object-copy' = 'width'
        'bad-conflict-plain-copy' = 'width'
        'bad-zero-for-wide-branch' = 'width'
        'bad-move-wide-conflict' = 'width'
        'bad-move-result' = 'result'
        'bad-try-range' = 'try'
        'bad-try-handler' = 'try'
        'bad-try-handler-result' = 'try'
        'bad-try-handler-payload' = 'try'
        'bad-try-handler-array-payload' = 'try'
        'bad-register-added-helper' = 'register'
        'bad-register-wide-source' = 'register'
        'bad-register-own-wide' = 'register'
        'bad-register-changed' = 'register'
    }
    foreach ($shortcut in $shortcutCalls) { $bad["bad-shortcut-$($shortcut.Case)-left"] = 'contract' }
    $failures = @()
    $badResults = @{}
    foreach ($case in $bad.GetEnumerator()) {
        $apk = New-DexApk -Name $case.Key -Entries ([ordered]@{ 'classes.dex' = (Get-Dex $case.Key) })
        $result = Invoke-DexDiff -Clean $cleanApk -Patched $apk -Allowlist $emptyAllowlist `
            -Name $case.Key -Contracts $contracts
        $badResults[$case.Key] = $result
        $findings = Get-Findings $result
        $others = @($findings.Categories | Where-Object { $_ -ne $case.Value })
        if ($result.ExitCode -eq 0) {
            $failures += "$($case.Key) was accepted"
        } elseif ($findings.Categories.Count -eq 0) {
            $failures += "$($case.Key) failed without a $($case.Value) finding: $($result.Output -join ' | ')"
        } elseif ($others.Count -ne 0) {
            $failures += "$($case.Key) failed for more than $($case.Value): $($findings.Fails -join ' | ')"
        } elseif ((Get-Content -LiteralPath $result.Report -Raw) -notmatch "FAIL  $($case.Value): ") {
            $failures += "$($case.Key)'s report did not list its finding"
        }
    }
    if ($failures.Count -ne 0) { throw ($failures -join "`n") }

    # Each shortcut build fails on its own call's no-call rule alone, naming the one method that still
    # makes the call, so a rule that fires for another call, or for every call, fails here too.
    foreach ($shortcut in $shortcutCalls) {
        $name = "bad-shortcut-$($shortcut.Case)-left"
        $fails = @((Get-Findings $badResults[$name]).Fails)
        $expected = "[diff] FAIL: contract: $($shortcut.Callee) is still called outside Lapp/hushpinterest/extension/, in $($shortcut.Site)"
        Assert-True ($fails.Count -eq 1 -and $fails[0] -ceq $expected) `
            "$name did not fail with its own no-call finding alone.`nExpected: $expected`nGot:`n$($fails -join "`n")"
        foreach ($other in $shortcutCalls) {
            $count = if ($other.Call -eq $shortcut.Call) { '1 call site, in ' } else { '0 call sites' }
            Assert-True (($badResults[$name].Output -join "`n") -match [regex]::Escape(
                "no-call $($other.Callee) outside Lapp/hushpinterest/extension/: $count")) `
                "$name reported $($other.Call) wrong: expected '$count'.`n$($badResults[$name].Output -join "`n")"
        }
    }

    # A register out of range names the instruction, the register it reaches and the count, in the
    # method it sits in. Each FAIL line has to be one of these.
    $registerFindings = [ordered]@{
        'bad-register-added-helper' = @('*register: const/4 at 0 reaches v1, and the method declares 1 register  in Lfixture/Host;->helper()V')
        'bad-register-wide-source' = @('*register: move-wide at 0 reaches v2, and the method declares 2 registers  in Lfixture/Host;->copyWide()V')
        'bad-register-own-wide' = @(('*register: const-wide/16 at 0 reaches v2, and the method declares 2 registers  in ' +
            'Lapp/hushpinterest/extension/pinterest/fixture/Pack;->pack()V'))
        'bad-register-changed' = @(
            '*register: move-result at 3 reaches v4, and the method declares 4 registers  in Lfixture/Host;->addItem(*',
            '*register: if-eqz at 4 reaches v4, and the method declares 4 registers  in Lfixture/Host;->addItem(*')
    }
    foreach ($case in $registerFindings.GetEnumerator()) {
        $fails = @((Get-Findings $badResults[$case.Key]).Fails)
        $unmatched = @($fails | Where-Object { $line = $_; @($case.Value | Where-Object { $line -like $_ }).Count -eq 0 })
        $missing = @($case.Value | Where-Object { $pattern = $_; @($fails | Where-Object { $_ -like $pattern }).Count -eq 0 })
        Assert-True ($fails.Count -eq $case.Value.Count -and $unmatched.Count -eq 0 -and $missing.Count -eq 0) `
            "$($case.Key) did not fail with the findings expected.`nExpected:`n$($case.Value -join "`n")`nGot:`n$($fails -join "`n")"
    }
    # The added helper is read against its own count in the report too, beside the extension's
    # methods, which were the only added ones read there before.
    $helperReport = Get-Content -LiteralPath $badResults['bad-register-added-helper'].Report -Raw
    Assert-True ($helperReport -match '(?m)^==== added Lfixture/Host;->helper\(\)V\r?$' -and
        $helperReport -match 'const/4 v1, #0 \|maxreg=1   <<< REGISTER >= registerCount') `
        "The report did not hold the helper added to a host class to its register count.`n$helperReport"
    Assert-True (($badResults['bad-register-added-helper'].Output -join "`n") -match 'injected lines naming an out-of-range register: 1') `
        "The helper added to a host class was not counted among the out-of-range lines.`n$($badResults['bad-register-added-helper'].Output -join "`n")"

    # Without a contract file the structural checks still run; only the call-site rules are off.
    $noContract = Invoke-DexDiff -Clean $cleanApk -Patched (Join-Path $caseRoot 'bad-shortcut-push-left.apk') `
        -Allowlist $emptyAllowlist -Name 'no-contract-file'
    Assert-True ($noContract.ExitCode -eq 0) `
        "A build with a shortcut call left in the app's code failed with no contract to hold it to.`n$($noContract.Output -join "`n")"
    $noContractBranch = Invoke-DexDiff -Clean $cleanApk -Patched (Join-Path $caseRoot 'bad-branch.apk') `
        -Allowlist $emptyAllowlist -Name 'no-contract-branch'
    Assert-True ($noContractBranch.ExitCode -ne 0) 'A bad branch passed when no contract file was given.'

    $badContract = Join-Path $caseRoot 'bad-contract.txt'
    [System.IO.File]::WriteAllText($badContract, "single-call hide`n")
    $unreadable = Invoke-DexDiff -Clean $cleanApk -Patched (Join-Path $caseRoot 'good.apk') `
        -Allowlist $emptyAllowlist -Name 'bad-contract' -Contracts $badContract
    Assert-True ($unreadable.ExitCode -ne 0 -and ($unreadable.Output -join "`n") -match 'Invalid contract line 1') `
        "A malformed contract line was accepted.`n$($unreadable.Output -join "`n")"
    # A malformed line of every kind the grammar knows, each broken one way. The method references
    # are neutral: what's tried is the parser, which DexDiff keeps for every kind.
    $stubRef = 'Lapp/hushpinterest/extension/pinterest/fixture/Stub;->fill(Ljava/lang/Object;)Ljava/lang/Object;'
    $hookRef = 'Lapp/hushpinterest/extension/pinterest/fixture/Hook;->ask(I)Z'
    $standInRef = 'Lapp/hushpinterest/extension/pinterest/fixture/Hook;->standIn(Landroid/view/View;)V'
    $afterRef = 'Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V'
    $shapeRef = '(Landroid/content/Context;Lfixture/Host;)V'
    $sendRef = 'Lapp/hushpinterest/extension/pinterest/fixture/Hook;->send(Ljava/util/concurrent/Executor;Ljava/lang/Runnable;)V'
    $executeRef = 'Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V'
    foreach ($line in @(
            # first-call needs its method, "on" and a class descriptor.
            "first-call $stubRef on Host",
            "first-call $stubRef in Lfixture/Host;",
            'first-call fill on Lfixture/Host;',
            "start-call $hookRef in addItem",
            'start-call ask holding alpha',
            "start-call $hookRef holding",
            "start-call $hookRef holding alpha alpha",
            "start-call $hookRef in static holding alpha",
            "start-call $hookRef in (I)Z",
            "start-call $hookRef in static (I)Z holding",
            "start-call $hookRef in sometimes (I)Z holding alpha",
            "start-call $hookRef in static I)Z holding alpha",
            "start-call $hookRef alpha holding alpha",
            "first-call $stubRef on-type-named Lfixture/Host;",
            "first-call $stubRef on-type-named",
            'first-call fill on-type-named HostUnit',
            "first-call $stubRef outside Lapp/hushpinterest/extension",
            'first-call fill outside Lapp/hushpinterest/extension/',
            "first-call $stubRef outside",
            'no-call Landroid/content/pm/ShortcutManager;->pushDynamicShortcut(Landroid/content/pm/ShortcutInfo;)V in Lapp/hushpinterest/extension/',
            'no-call pushDynamicShortcut outside Lapp/hushpinterest/extension/',
            'no-call Landroid/content/pm/ShortcutManager;->pushDynamicShortcut(Landroid/content/pm/ShortcutInfo;)V outside',
            'no-call Landroid/content/pm/ShortcutManager;->pushDynamicShortcut(Landroid/content/pm/ShortcutInfo;)V outside Lapp/hushpinterest/extension',
            "next-call $standInRef after setOnClickListener holding alpha",
            "next-call standIn after $afterRef holding alpha",
            "next-call $standInRef after $afterRef in addItem",
            "next-call $standInRef before $afterRef holding alpha",
            "next-call $standInRef after $afterRef holding",
            "next-call $standInRef holding alpha",
            "next-call $standInRef after $afterRef holding alpha alpha",
            "next-call $standInRef after $afterRef in static holding alpha",
            "next-call $standInRef after $afterRef in static $shapeRef",
            "next-call $standInRef after $afterRef in sometimes $shapeRef holding alpha",
            "next-call $standInRef after $afterRef in static Landroid/content/Context;)V holding alpha",
            "next-call $standInRef after $afterRef alpha holding alpha",
            "sole-call $sendRef holding alpha beta",
            "sole-call $sendRef replacing execute holding alpha beta",
            "sole-call send replacing $executeRef holding alpha beta",
            "sole-call $sendRef after $executeRef holding alpha beta",
            "sole-call $sendRef replacing $executeRef holding",
            "sole-call $sendRef replacing $executeRef holding beta beta",
            "sole-call $sendRef replacing $executeRef in instance holding beta",
            "sole-call $sendRef replacing $executeRef in instance ()V",
            'once-call ask holding alpha beta',
            "once-call $hookRef holding",
            "once-call $hookRef holding alpha alpha",
            "once-call $hookRef after $executeRef holding alpha",
            "once-call $hookRef in instance ()V",
            "once-call $hookRef in sometimes ()V holding alpha",
            "once-call $hookRef in instance holding alpha",
            # A family may leave only its capability column empty, and only all of it.
            'family|hideAds|Hide ads',
            'family||Hide ads|feedAds',
            'family|hideAds||feedAds',
            'family|hideAds|Hide ads|feedAds,',
            'family|hideAds|Hide ads|,',
            'family|hideAds|Hide ads| feedAds',
            'family|hideAds|Hide ads||')) {
        [System.IO.File]::WriteAllText($badContract, "# a comment line first`n$line`n")
        $unreadableFirstCall = Invoke-DexDiff -Clean $cleanApk -Patched (Join-Path $caseRoot 'good.apk') `
            -Allowlist $emptyAllowlist -Name 'bad-first-call-contract' -Contracts $badContract
        Assert-True ($unreadableFirstCall.ExitCode -ne 0 -and ($unreadableFirstCall.Output -join "`n") -match 'Invalid contract line 2') `
            "A malformed contract line was accepted: $line`n$($unreadableFirstCall.Output -join "`n")"
    }

    $removedMethodApk = New-DexApk -Name 'removed-method' -Entries ([ordered]@{ 'classes.dex' = (Get-Dex 'removed-method') })
    $methodResult = Invoke-DexDiff -Clean $cleanApk -Patched $removedMethodApk `
        -Allowlist $emptyAllowlist -Name 'removed-method' -Contracts $contracts
    Assert-True ($methodResult.ExitCode -ne 0) 'A removed host method was accepted.'
    Assert-True (($methodResult.Output -join "`n") -match 'Lfixture/Host;->removable\(\)V') `
        'The removed-method failure did not name the method.'

    $methodAllowlist = Join-Path $caseRoot 'method-allowlist.txt'
    [System.IO.File]::WriteAllText($methodAllowlist, "method Lfixture/Host;->removable()V`n")
    $methodAllowed = Invoke-DexDiff -Clean $cleanApk -Patched $removedMethodApk `
        -Allowlist $methodAllowlist -Name 'allowed-method' -Contracts $contracts
    Assert-True ($methodAllowed.ExitCode -eq 0) "An exact reviewed method removal was rejected.`n$($methodAllowed.Output -join "`n")"

    $staleAllowlist = Join-Path $caseRoot 'stale-allowlist.txt'
    [System.IO.File]::WriteAllText($staleAllowlist, "method Lfixture/Host;->notRemoved()V`n")
    $staleResult = Invoke-DexDiff -Clean $cleanApk -Patched $removedMethodApk `
        -Allowlist $staleAllowlist -Name 'stale-allowlist' -Contracts $contracts
    Assert-True ($staleResult.ExitCode -ne 0) 'A stale removal allowlist entry was accepted.'
    Assert-True (($staleResult.Output -join "`n") -match 'notRemoved') `
        'The stale allowlist failure did not name the stale entry.'
    Assert-True ((Get-Content -LiteralPath $staleResult.Report -Raw) -match 'notRemoved') `
        'The stale allowlist report did not name the stale entry.'

    $dexCleanApk = New-DexApk -Name 'dex-clean' -Entries ([ordered]@{
        'classes.dex' = (Get-Dex 'clean')
        'classes2.dex' = (Get-Dex 'secondary')
    })
    $dexPatchedApk = New-DexApk -Name 'dex-patched' -Entries ([ordered]@{
        'classes.dex' = (Get-Dex 'good-with-secondary')
    })
    $dexResult = Invoke-DexDiff -Clean $dexCleanApk -Patched $dexPatchedApk `
        -Allowlist $emptyAllowlist -Name 'removed-dex' -Contracts $contracts
    Assert-True ($dexResult.ExitCode -ne 0) 'A removed DEX was accepted.'
    Assert-True (($dexResult.Output -join "`n") -match 'classes2\.dex') `
        'The removed-DEX failure did not name the DEX.'
    $dexAllowlist = Join-Path $caseRoot 'dex-allowlist.txt'
    [System.IO.File]::WriteAllText($dexAllowlist, "dex classes2.dex`n")
    $dexAllowed = Invoke-DexDiff -Clean $dexCleanApk -Patched $dexPatchedApk `
        -Allowlist $dexAllowlist -Name 'allowed-dex' -Contracts $contracts
    Assert-True ($dexAllowed.ExitCode -eq 0) "An exact reviewed DEX removal was rejected.`n$($dexAllowed.Output -join "`n")"

    # A signature defined in two dex entries, the way the Facebook sibling's 580 merged bundle
    # defined its browser's methods: the host class again in a later entry, as it ships, on both sides. The
    # patch's definition in classes.dex is the one held to the checks, so the good build passes
    # with the same host changes as on its own, and the guard's answer put out of range fails as a
    # register finding and nothing else. Read one body per signature, the copy would stand for both.
    $copyEntry = 'lib/arm64-v8a/libcopy.dex.so'
    $twiceClean = New-DexApk -Name 'twice-clean' -Entries ([ordered]@{
        'classes.dex' = (Get-Dex 'clean'); $copyEntry = (Get-Dex 'host-copy') })
    $twiceBad = Invoke-DexDiff -Clean $twiceClean -Patched (New-DexApk -Name 'twice-bad' -Entries ([ordered]@{
        'classes.dex' = (Get-Dex 'bad-register-changed'); $copyEntry = (Get-Dex 'host-copy') })) `
        -Allowlist $emptyAllowlist -Name 'twice-bad' -Contracts $contracts
    $twiceBadFindings = Get-Findings $twiceBad
    Assert-True ($twiceBad.ExitCode -ne 0 -and $twiceBadFindings.Categories.Count -ne 0 -and
        @($twiceBadFindings.Categories | Where-Object { $_ -ne 'register' }).Count -eq 0) `
        "An out-of-range register in classes.dex, with an untouched copy of its method in another entry, wasn't refused as a register finding alone.`n$($twiceBad.Output -join "`n")"
    $twiceGood = Invoke-DexDiff -Clean $twiceClean -Patched (New-DexApk -Name 'twice-good' -Entries ([ordered]@{
        'classes.dex' = (Get-Dex 'good'); $copyEntry = (Get-Dex 'host-copy') })) `
        -Allowlist $emptyAllowlist -Name 'twice-good' -Contracts $contracts -Base $cleanApk
    $twiceGoodText = $twiceGood.Output -join "`n"
    Assert-True ($twiceGood.ExitCode -eq 0 -and (Get-Findings $twiceGood).Fails.Count -eq 0) `
        "The good build with a second copy of the host class failed.`n$twiceGoodText"
    Assert-True ($twiceGoodText -match "the clean APK carries clean\.apk's classes\*\.dex byte for byte") `
        "A merge carrying its base's classes.dex and a split's dex under another name wasn't matched to the base.`n$twiceGoodText"
    Assert-True ($twiceGoodText -match 'signatures defined in more than one dex entry: clean 6, patched 6') `
        "The host class's six methods were not counted as defined twice.`n$twiceGoodText"
    $changedAlone = [regex]::Match(($good.Output -join "`n"), 'host methods changed: (\d+)').Groups[1].Value
    Assert-True ($changedAlone -and $twiceGoodText -match "host methods changed: $changedAlone\b") `
        "The good build with a second copy of the host class didn't change the $changedAlone host methods it changes alone.`n$twiceGoodText"

    # A clean side carrying the bundle's own code is a patched build, whatever else differs.
    $patchedClean = Invoke-DexDiff -Clean (Join-Path $caseRoot 'good.apk') -Patched (Join-Path $caseRoot 'bad-branch.apk') `
        -Allowlist $emptyAllowlist -Name 'patched-clean' -Contracts $contracts
    Assert-True ($patchedClean.ExitCode -ne 0 -and ($patchedClean.Output -join "`n") -match
        'the clean APK carries \d+ methods under Lapp/hushpinterest/extension/ .*so it is a patched build') `
        "A clean side holding the bundle's code was accepted.`n$($patchedClean.Output -join "`n")"

    # Handed the signed base.apk, DexDiff holds the merge it reads to base.apk's classes*.dex as they
    # are, and no other classes*.dex; a split's dex under another name is what a merge adds. The
    # base itself as the clean side passes.
    $asBase = Invoke-DexDiff -Clean $cleanApk -Patched (Join-Path $caseRoot 'good.apk') `
        -Allowlist $emptyAllowlist -Name 'merge-is-base' -Contracts $contracts -Base $cleanApk
    Assert-True ($asBase.ExitCode -eq 0) "A clean APK held to itself as its base was refused.`n$($asBase.Output -join "`n")"
    $changedClean = New-DexApk -Name 'clean-changed' -Entries ([ordered]@{ 'classes.dex' = (Get-Dex 'clean-changed') })
    foreach ($case in @(
            @{ Name = 'merge-changes'; Clean = $changedClean; Base = $cleanApk; Says = 'changes classes.dex' },
            @{ Name = 'merge-adds'; Clean = $dexCleanApk; Base = $cleanApk; Says = 'adds classes2.dex' },
            @{ Name = 'merge-lacks'; Clean = $cleanApk; Base = $dexCleanApk; Says = 'lacks classes2.dex' })) {
        $refused = Invoke-DexDiff -Clean $case.Clean -Patched (Join-Path $caseRoot 'good.apk') `
            -Allowlist $emptyAllowlist -Name $case.Name -Contracts $contracts -Base $case.Base
        $expected = "[diff] FAIL: the clean APK $(Split-Path -Leaf $case.Clean) doesn't carry " +
            "$(Split-Path -Leaf $case.Base)'s code as it is: it $($case.Says)."
        Assert-True ($refused.ExitCode -ne 0 -and @($refused.Output | Where-Object { $_.StartsWith($expected) }).Count -eq 1) `
            "A merge that $($case.Says) was not refused for it.`n$($refused.Output -join "`n")"
    }

    $same = Invoke-DexDiff -Clean $cleanApk -Patched $cleanApk -Allowlist $emptyAllowlist `
        -Name 'same-file' -Contracts $contracts
    Assert-True ($same.ExitCode -ne 0 -and ($same.Output -join "`n") -match 'no host method differs') `
        'One APK compared with itself was accepted.'
} finally {
    if ($caseRoot.StartsWith($requiredPrefix, [System.StringComparison]::OrdinalIgnoreCase) -and `
        (Test-Path -LiteralPath $caseRoot)) {
        Remove-Item -LiteralPath $caseRoot -Recurse -Force
    }
}

& (Join-Path $PSScriptRoot 'test-host-references.ps1') -Root $Root -Java $Java -DesktopJar $DesktopJar
if ($LASTEXITCODE -ne 0) { throw 'Host reference fixture contracts failed.' }
$global:LASTEXITCODE = 0
Write-Host "[scripts] injected-register and mutation contracts passed ($($bad.Count) structural bad fixtures, $($featureCases.Count) compiled family cases)"

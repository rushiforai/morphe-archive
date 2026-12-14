# Creates the GitHub repository for this patch set and pushes the release-ready branches.
#
#   gh auth login            # once, interactive
#   .\publish.ps1 -Owner <your-github-login>
#
# Everything after authentication is automated: placeholder replacement, signing key,
# repository creation, the Actions permissions semantic-release needs, the signing secret,
# and both branches. The first push cuts v1.0.0 through .github/workflows/release.yml.

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$Owner,

    [string]$Repo = "patches",

    [string]$Description = "Morphe patches for apps I use",

    [switch]$Private,

    [switch]$SkipSigningKey
)

$ErrorActionPreference = "Stop"

function Fail([string]$message) {
    Write-Host "error: $message" -ForegroundColor Red
    exit 1
}

function Gh {
    param([string[]]$Arguments)
    & $script:gh @Arguments
    if ($LASTEXITCODE -ne 0) { throw "gh $($Arguments -join ' ') failed with exit code $LASTEXITCODE" }
}

# Runs a native command that is expected to fail sometimes (a missing remote, an absent
# repository, a branch that does not exist yet) without turning its stderr into a
# terminating error under $ErrorActionPreference = 'Stop'.
function Test-Native {
    param([scriptblock]$Block)
    $previous = $ErrorActionPreference
    $ErrorActionPreference = "SilentlyContinue"
    try {
        & $Block *> $null
        return $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $previous
    }
}

# --- preconditions --------------------------------------------------------------------------

$script:gh = (Get-Command gh -ErrorAction SilentlyContinue).Source
if (-not $script:gh) {
    $candidate = Join-Path ${env:ProgramFiles} "GitHub CLI\gh.exe"
    if (Test-Path $candidate) { $script:gh = $candidate } else { Fail "gh is not installed. Run: winget install --id GitHub.cli" }
}

& $script:gh auth status *> $null
if ($LASTEXITCODE -ne 0) { Fail "gh is not authenticated. Run: gh auth login" }

if (-not (Test-Path ".releaserc") -or -not (Test-Path "patches\build.gradle.kts")) {
    Fail "run this from the root of the patches repository"
}
if (-not (Test-Path "gradlew.bat")) { Fail "gradlew.bat is missing" }

$full = "$Owner/$Repo"
Write-Host "target repository: $full" -ForegroundColor Cyan

# --- identity -------------------------------------------------------------------------------

$login = (& $script:gh api user -q .login).Trim()
if (-not $login) { Fail "could not read the GitHub login for the current token" }
$name = (& $script:gh api user -q .name) 2>$null
if ([string]::IsNullOrWhiteSpace($name)) { $name = $login }
$email = "$login@users.noreply.github.com"

$currentName = git config user.name 2>$null
if ([string]::IsNullOrWhiteSpace($currentName) -or $currentName -eq "FILL_OWNER") {
    git config user.name $name
    git config user.email $email
    Write-Host "git identity set to $name <$email>"
}
# --- placeholder replacement ----------------------------------------------------------------

foreach ($file in @("README.md", "patches/build.gradle.kts")) {
    if (-not (Test-Path $file)) { continue }
    $text = [IO.File]::ReadAllText((Resolve-Path $file))
    if ($text.Contains("FILL_OWNER")) {
        [IO.File]::WriteAllText((Resolve-Path $file), $text.Replace("FILL_OWNER", $Owner))
        Write-Host "updated $file"
    }
}

# --- signing key ----------------------------------------------------------------------------

if (-not $SkipSigningKey) {
    if (-not (Test-Path "morphe-signing.pub")) {
        Write-Host "generating the Ed25519 signing key"
        & .\gradlew.bat generateSigningKey --no-daemon --console=plain
        if ($LASTEXITCODE -ne 0) { Fail "generateSigningKey failed" }
    }
    if (-not (Test-Path "morphe-signing.key")) { Fail "morphe-signing.key is missing but morphe-signing.pub exists" }
    if (-not (Test-Path "morphe-signing.pub")) { Fail "morphe-signing.pub was not created" }
}

# --- fold the setup into the prepared commit ------------------------------------------------

git add -A
$pending = git status --porcelain
if ($pending) {
    git commit --amend --no-edit *> $null
    if ($LASTEXITCODE -ne 0) { Fail "could not amend the prepared commit" }
    Test-Native { git branch -f dev HEAD } | Out-Null
    Write-Host "folded setup into the release commit"
}

# --- repository -----------------------------------------------------------------------------

$exists = (Test-Native { & $script:gh repo view $full }) -eq 0
if ($exists) {
    Write-Host "repository $full already exists, reusing it"
} else {
    $visibility = if ($Private) { "--private" } else { "--public" }
    Gh @("repo", "create", $full, $visibility, "--description", $Description, "--disable-wiki")
}

Test-Native { git remote remove origin } | Out-Null
git remote add origin "https://github.com/$full.git"
Write-Host "origin -> https://github.com/$full.git"

# Semantic-release pushes tags, release commits and the main->dev back-merge.
Gh @(
    "api", "--method", "PUT", "repos/$full/actions/permissions/workflow",
    "-f", "default_workflow_permissions=write",
    "-F", "can_approve_pull_request_reviews=true"
) *> $null
Write-Host "Actions workflow permissions: read/write, PRs allowed"

if (-not $SkipSigningKey) {
    $key = ([IO.File]::ReadAllText((Resolve-Path "morphe-signing.key"))).Trim()
    Gh @("secret", "set", "MORPHE_SIGNING_KEY", "--repo", $full, "--body", $key)
    Write-Host "secret MORPHE_SIGNING_KEY set"
}

# --- push -----------------------------------------------------------------------------------

git push -u origin main
if ($LASTEXITCODE -ne 0) { Fail "push of main failed" }
git push origin dev
if ($LASTEXITCODE -ne 0) { Fail "push of dev failed" }

Write-Host ""
Write-Host "done. The Release workflow is running; watch it with:" -ForegroundColor Green
Write-Host "  gh run watch --repo $full"
Write-Host ""
Write-Host "Once v1.0.0 is published, add this source in Morphe:"
Write-Host "  https://github.com/$full" -ForegroundColor Cyan

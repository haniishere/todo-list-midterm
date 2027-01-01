# Run from PowerShell on your own computer. Git and GitHub CLI (gh) are required.
# This script creates actual GitHub Pull Requests and merges them in sequence.
$ErrorActionPreference = 'Stop'
$Repo = 'haniishere/todo-list-midterm'
$Root = Split-Path -Parent $PSScriptRoot
Set-Location $Root
function Check-Native([string]$Step) {
    if ($LASTEXITCODE -ne 0) { throw "$Step failed (exit $LASTEXITCODE). Stop; do not force push." }
}
foreach ($Command in @('git','gh')) {
    if (-not (Get-Command $Command -ErrorAction SilentlyContinue)) {
        throw "Install $Command first, then reopen PowerShell and rerun."
    }
}
git rev-parse --is-inside-work-tree | Out-Null
Check-Native 'Check extracted Git repository'
gh auth status --hostname github.com
if ($LASTEXITCODE -ne 0) {
    gh auth login --hostname github.com --git-protocol https --web
    Check-Native 'Sign in to GitHub'
}
$Login = (gh api user --jq '.login').Trim()
Check-Native 'Check GitHub account'
if ($Login -ine 'haniishere') { throw "Signed in as $Login, expected haniishere. Switch GitHub accounts." }
gh auth setup-git --hostname github.com
Check-Native 'Configure GitHub Git authentication'
gh repo view $Repo --json nameWithOwner 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    gh repo create $Repo --private --description 'Software Design Practical Midterm - Java To Do List'
    Check-Native 'Create private GitHub repository'
}
$Url = "https://github.com/$Repo.git"
$Existing = git remote get-url origin 2>$null
if ($LASTEXITCODE -ne 0) {
    git remote add origin $Url
    Check-Native 'Add GitHub remote'
} elseif ($Existing -ne $Url) {
    throw "An unexpected remote exists: $Existing"
}
$Base = (git rev-parse project-base).Trim()
Check-Native 'Resolve base commit'
foreach ($Branch in @('main','develop')) {
    $Remote = git ls-remote --heads origin "refs/heads/$Branch"
    Check-Native "Check remote $Branch"
    if (-not $Remote) {
        git push origin "${Base}:refs/heads/$Branch"
        Check-Native "Create remote $Branch"
    } else {
        git fetch origin $Branch
        Check-Native "Fetch $Branch"
        git merge-base --is-ancestor $Base "origin/$Branch"
        if ($LASTEXITCODE -ne 0) { throw "Existing $Branch does not belong to this project. Stop." }
    }
}
gh repo edit $Repo --default-branch main --enable-merge-commit
Check-Native 'Set default branch and enable merge commits'
$Stages = @(
    @('feature/01-domain','Design domain and domain stories'),
    @('feature/02-initial','Implement initial CLI application'),
    @('feature/03-refactor','Refactor services and repositories'),
    @('feature/04-uml','Document final UML diagrams'),
    @('feature/05-git','Document version control workflow'),
    @('feature/06-delivery','Add final report and run instructions')
)
function Merge-Stage([string]$Head,[string]$BaseBranch,[string]$Title) {
    git fetch origin $BaseBranch
    Check-Native "Fetch $BaseBranch"
    $Target = $Head
    if ($Head -eq 'develop') { $Target = 'origin/develop' }
    git merge-base --is-ancestor $Target "origin/$BaseBranch"
    if ($LASTEXITCODE -eq 0) { Write-Host "$Head already merged into $BaseBranch."; return }
    if ($Head -ne 'develop') {
        git push origin "${Head}:refs/heads/$Head"
        Check-Native "Push $Head"
    }
    $Number = gh pr list --repo $Repo --base $BaseBranch --head $Head --state open --json number --jq '.[0].number'
    Check-Native "Find open PR for $Head"
    if (-not $Number) {
        gh pr create --repo $Repo --base $BaseBranch --head $Head --title $Title --body 'Review this completed project stage and merge it into the target branch.'
        Check-Native "Create PR for $Head"
        $Number = gh pr list --repo $Repo --base $BaseBranch --head $Head --state open --json number --jq '.[0].number'
        Check-Native "Get PR number for $Head"
    }
    if (-not $Number) { throw "No PR number for $Head." }
    gh pr merge $Number --repo $Repo --merge
    Check-Native "Merge PR #$Number"
}
foreach ($Stage in $Stages) { Merge-Stage $Stage[0] 'develop' $Stage[1] }
git fetch origin develop
Check-Native 'Fetch final develop'
Merge-Stage 'develop' 'main' 'Release final practical midterm project'
git push origin refs/tags/project-base refs/tags/initial-version
Check-Native 'Push version tags'
git fetch origin main
Check-Native 'Fetch final main'
git diff --exit-code main origin/main
Check-Native 'Confirm remote final content matches local project'
gh pr list --repo $Repo --state merged --limit 20
Check-Native 'List merged pull requests'
Write-Host "SUCCESS: https://github.com/$Repo"
Write-Host 'Repository is private. Grant instructor access if required before submission.'

# Simple Weekly Commits Checker
# Works even with new repositories

Write-Host "=== WEEKLY COMMITS CHECKER ===" -ForegroundColor Cyan
Write-Host "Generated on: $(Get-Date)" -ForegroundColor Gray
Write-Host "===============================" -ForegroundColor Cyan
Write-Host ""

# Check if we're in a git repository
if (!(Test-Path ".git")) {
    Write-Host "❌ Error: Not in a git repository!" -ForegroundColor Red
    Write-Host "Run 'git init' to initialize a repository." -ForegroundColor Yellow
    exit 1
}

# Check git status
Write-Host "📋 REPOSITORY STATUS:" -ForegroundColor Green
Write-Host "====================" -ForegroundColor Green
try {
    git status --porcelain
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Repository is ready for commits." -ForegroundColor Green
    }
} catch {
    Write-Host "Repository status check failed." -ForegroundColor Red
}

Write-Host ""

# Try to get commits
Write-Host "📅 CHECKING FOR COMMITS:" -ForegroundColor Green
Write-Host "========================" -ForegroundColor Green

try {
    $commits = git log --since="7 days ago" --oneline 2>$null
    if ($LASTEXITCODE -eq 0 -and $commits) {
        Write-Host "Commits from last 7 days:" -ForegroundColor Yellow
        $commits | ForEach-Object { Write-Host "   $_" -ForegroundColor White }
        
        # Count commits
        $count = ($commits | Measure-Object).Count
        Write-Host ""
        Write-Host "Total commits: $count" -ForegroundColor Cyan
    } else {
        Write-Host "No commits found in the last 7 days." -ForegroundColor Yellow
        Write-Host "This might be a new repository." -ForegroundColor Gray
    }
} catch {
    Write-Host "No commits exist yet in this repository." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "📁 FILES IN WORKING DIRECTORY:" -ForegroundColor Green
Write-Host "==============================" -ForegroundColor Green
Get-ChildItem -Name | Where-Object { $_ -notmatch "^\.git$" } | ForEach-Object { 
    Write-Host "   $_" -ForegroundColor White 
}

Write-Host ""
Write-Host "💡 NEXT STEPS:" -ForegroundColor Green
Write-Host "==============" -ForegroundColor Green
Write-Host "1. Add files: git add ." -ForegroundColor Yellow
Write-Host "2. Make first commit: git commit -m 'Initial commit'" -ForegroundColor Yellow
Write-Host "3. Run this script again to see commits" -ForegroundColor Yellow

Write-Host ""
Write-Host "=== END REPORT ===" -ForegroundColor Cyan

Read-Host "Press Enter to continue..."
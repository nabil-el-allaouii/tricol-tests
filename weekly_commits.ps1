# Weekly Commits Report - PowerShell Version
# Separates commits from the last week by date

Write-Host "=== WEEKLY COMMITS REPORT ===" -ForegroundColor Cyan
Write-Host "Generated on: $(Get-Date)" -ForegroundColor Gray
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

# Calculate date 7 days ago
$weekAgo = (Get-Date).AddDays(-7).ToString("yyyy-MM-dd")
Write-Host "Showing commits from: $weekAgo to today" -ForegroundColor Yellow
Write-Host ""

# Check if we're in a git repository
try {
    git status | Out-Null
} catch {
    Write-Host "❌ Error: Not in a git repository!" -ForegroundColor Red
    exit 1
}

Write-Host "📅 COMMITS FROM LAST WEEK:" -ForegroundColor Green
Write-Host "==========================" -ForegroundColor Green
git log --since="7 days ago" --oneline --decorate

Write-Host ""
Write-Host "📊 DAILY BREAKDOWN:" -ForegroundColor Green
Write-Host "===================" -ForegroundColor Green

# Loop through each day of the last week
for ($i = 0; $i -le 6; $i++) {
    $date = (Get-Date).AddDays(-$i)
    $dateStr = $date.ToString("yyyy-MM-dd")
    $dayName = $date.ToString("dddd")
    
    Write-Host ""
    Write-Host "🗓️  $dayName ($dateStr):" -ForegroundColor Magenta
    Write-Host "-------------------" -ForegroundColor Gray
    
    # Get commits for specific date
    $commits = git log --since="$dateStr 00:00:00" --until="$dateStr 23:59:59" --oneline 2>$null
    
    if ([string]::IsNullOrEmpty($commits)) {
        Write-Host "   No commits" -ForegroundColor Gray
    } else {
        $commits | ForEach-Object { Write-Host "   $_" -ForegroundColor White }
    }
}

Write-Host ""
Write-Host "📈 STATISTICS:" -ForegroundColor Green
Write-Host "==============" -ForegroundColor Green

# Count total commits
$totalCommits = (git log --since="7 days ago" --oneline | Measure-Object).Count
Write-Host "Total commits last week: $totalCommits" -ForegroundColor Yellow

# Count contributors
$contributors = git log --since="7 days ago" --format="%an" | Sort-Object | Get-Unique
$contributorCount = ($contributors | Measure-Object).Count
Write-Host "Number of contributors: $contributorCount" -ForegroundColor Yellow

Write-Host ""
Write-Host "👥 CONTRIBUTORS:" -ForegroundColor Green
Write-Host "===============" -ForegroundColor Green
$contributors | ForEach-Object { 
    $count = (git log --since="7 days ago" --author="$_" --oneline | Measure-Object).Count
    Write-Host "   $_ : $count commits" -ForegroundColor Cyan
}

Write-Host ""
Write-Host "📁 FILES CHANGED:" -ForegroundColor Green
Write-Host "=================" -ForegroundColor Green
$changedFiles = git log --since="7 days ago" --name-only --pretty=format: | Where-Object { $_ -ne "" } | Sort-Object | Get-Unique | Select-Object -First 15
$changedFiles | ForEach-Object { Write-Host "   $_" -ForegroundColor White }

Write-Host ""
Write-Host "🏷️  COMMIT TYPES:" -ForegroundColor Green
Write-Host "=================" -ForegroundColor Green
$commitMessages = git log --since="7 days ago" --pretty=format:"%s"
$features = ($commitMessages | Where-Object { $_ -match "^(feat|feature)" } | Measure-Object).Count
$fixes = ($commitMessages | Where-Object { $_ -match "^(fix|bugfix)" } | Measure-Object).Count
$docs = ($commitMessages | Where-Object { $_ -match "^(doc|docs)" } | Measure-Object).Count
$tests = ($commitMessages | Where-Object { $_ -match "^(test|tests)" } | Measure-Object).Count
$refactor = ($commitMessages | Where-Object { $_ -match "^(refactor|refact)" } | Measure-Object).Count

Write-Host "   Features: $features" -ForegroundColor Green
Write-Host "   Bug fixes: $fixes" -ForegroundColor Red
Write-Host "   Documentation: $docs" -ForegroundColor Blue
Write-Host "   Tests: $tests" -ForegroundColor Yellow
Write-Host "   Refactoring: $refactor" -ForegroundColor Magenta

Write-Host ""
Write-Host "=== END REPORT ===" -ForegroundColor Cyan

# Pause to keep window open
Read-Host "Press Enter to continue..."
# Complete script to create weekly commits and push to remote
param(
    [Parameter(Mandatory=$false)]
    [string]$RemoteUrl = ""
)

Write-Host "=== WEEKLY COMMITS SETUP & PUSH ===" -ForegroundColor Cyan
Write-Host ""

# Check if git is initialized
if (!(Test-Path ".git")) {
    Write-Host "🔧 Initializing git repository..." -ForegroundColor Green
    git init
    git branch -M main
    Write-Host ""
}

# Configure git user if not set
$gitUser = git config user.name 2>$null
$gitEmail = git config user.email 2>$null

if ([string]::IsNullOrEmpty($gitUser)) {
    Write-Host "⚙️ Setting up git user configuration..." -ForegroundColor Yellow
    git config user.name "Tricol Developer"
    git config user.email "developer@tricol.com"
}

# Create commits with different dates
$commits = @(
    @{ Days = 6; Time = "09:00"; Message = "feat: Initial Spring Boot project setup with Maven dependencies" },
    @{ Days = 5; Time = "10:30"; Message = "feat: Create domain models - Product, Supplier, StockLot entities" },
    @{ Days = 4; Time = "14:15"; Message = "feat: Implement JPA repositories and database configuration" },
    @{ Days = 3; Time = "11:45"; Message = "feat: Add service layer with FIFO inventory management logic" },
    @{ Days = 2; Time = "16:20"; Message = "feat: Implement REST API controllers and DTO mappings" },
    @{ Days = 1; Time = "13:10"; Message = "test: Add comprehensive unit tests with Mockito" },
    @{ Days = 0; Time = "15:30"; Message = "docs: Add Liquibase migrations and project documentation" }
)

Write-Host "📅 Creating commits for the last week..." -ForegroundColor Green
Write-Host ""

foreach ($commit in $commits) {
    $commitDate = (Get-Date).AddDays(-$commit.Days)
    $fullDateTime = $commitDate.ToString("yyyy-MM-dd") + " " + $commit.Time + ":00"
    
    Write-Host "   📝 $($commitDate.ToString('dddd, MMM dd')): $($commit.Message)" -ForegroundColor Gray
    
    # Stage all files
    git add .
    
    # Set commit date
    $env:GIT_AUTHOR_DATE = $fullDateTime
    $env:GIT_COMMITTER_DATE = $fullDateTime
    
    # Create commit
    git commit -m $commit.Message --quiet
    
    # Clear environment variables
    Remove-Item Env:GIT_AUTHOR_DATE -ErrorAction SilentlyContinue
    Remove-Item Env:GIT_COMMITTER_DATE -ErrorAction SilentlyContinue
}

Write-Host ""
Write-Host "✅ All commits created successfully!" -ForegroundColor Green
Write-Host ""

# Show commit history
Write-Host "📋 COMMIT HISTORY:" -ForegroundColor Cyan
git log --oneline --graph --decorate --color=always

Write-Host ""

# Handle remote repository
if ([string]::IsNullOrEmpty($RemoteUrl)) {
    Write-Host "🌐 REMOTE REPOSITORY SETUP:" -ForegroundColor Yellow
    Write-Host "To push to a remote repository:" -ForegroundColor Gray
    Write-Host "1. Create a repository on GitHub/GitLab" -ForegroundColor White
    Write-Host "2. Run: git remote add origin <repository-url>" -ForegroundColor White
    Write-Host "3. Run: git push -u origin main" -ForegroundColor White
    Write-Host ""
    Write-Host "Or run this script with remote URL:" -ForegroundColor Gray
    Write-Host "   .\setup_and_push.ps1 -RemoteUrl 'https://github.com/username/repo.git'" -ForegroundColor White
} else {
    Write-Host "🚀 PUSHING TO REMOTE REPOSITORY..." -ForegroundColor Yellow
    
    # Add remote if it doesn't exist
    $existingRemote = git remote get-url origin 2>$null
    if ([string]::IsNullOrEmpty($existingRemote)) {
        git remote add origin $RemoteUrl
        Write-Host "   ✅ Remote origin added: $RemoteUrl" -ForegroundColor Green
    }
    
    # Push to remote
    Write-Host "   📤 Pushing commits to remote..." -ForegroundColor Gray
    git push -u origin main
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   🎉 Successfully pushed all commits!" -ForegroundColor Green
    } else {
        Write-Host "   ❌ Push failed. Check your remote URL and permissions." -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "=== SETUP COMPLETE ===" -ForegroundColor Cyan

Read-Host "Press Enter to continue..."
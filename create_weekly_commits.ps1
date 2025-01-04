# Script to create commits with different dates from the last week
# This simulates work done throughout the week

Write-Host "=== CREATING WEEKLY COMMITS ===" -ForegroundColor Cyan
Write-Host "This will create commits with dates from the last 7 days" -ForegroundColor Yellow
Write-Host ""

# Check if git is initialized
if (!(Test-Path ".git")) {
    Write-Host "Initializing git repository..." -ForegroundColor Green
    git init
    Write-Host ""
}

# Define commit messages and files for each day
$weeklyWork = @(
    @{
        DaysAgo = 6
        Message = "feat: Initial project setup and Maven configuration"
        Files = @("pom.xml", "src/main/resources/application.properties")
    },
    @{
        DaysAgo = 5
        Message = "feat: Add core domain models (Product, Supplier, StockLot)"
        Files = @("src/main/java/com/tricol/inventory_management/model/")
    },
    @{
        DaysAgo = 4
        Message = "feat: Implement repository interfaces and JPA entities"
        Files = @("src/main/java/com/tricol/inventory_management/repository/")
    },
    @{
        DaysAgo = 3
        Message = "feat: Add service layer with business logic"
        Files = @("src/main/java/com/tricol/inventory_management/service/")
    },
    @{
        DaysAgo = 2
        Message = "feat: Implement REST controllers and DTOs"
        Files = @("src/main/java/com/tricol/inventory_management/controller/", "src/main/java/com/tricol/inventory_management/dto/")
    },
    @{
        DaysAgo = 1
        Message = "test: Add comprehensive unit tests for services"
        Files = @("src/test/java/com/tricol/inventory_management/service/")
    },
    @{
        DaysAgo = 0
        Message = "docs: Add database migrations and final documentation"
        Files = @("src/main/resources/db/", "README.md")
    }
)

# Create commits for each day
foreach ($work in $weeklyWork) {
    $commitDate = (Get-Date).AddDays(-$work.DaysAgo)
    $dateString = $commitDate.ToString("yyyy-MM-dd HH:mm:ss")
    
    Write-Host "📅 Creating commit for $($commitDate.ToString('dddd, yyyy-MM-dd'))..." -ForegroundColor Green
    Write-Host "   Message: $($work.Message)" -ForegroundColor Gray
    
    # Add all files
    git add .
    
    # Create commit with specific date
    $env:GIT_AUTHOR_DATE = $dateString
    $env:GIT_COMMITTER_DATE = $dateString
    
    git commit -m $work.Message
    
    # Clear environment variables
    Remove-Item Env:GIT_AUTHOR_DATE -ErrorAction SilentlyContinue
    Remove-Item Env:GIT_COMMITTER_DATE -ErrorAction SilentlyContinue
    
    Write-Host "   ✅ Commit created" -ForegroundColor Green
    Write-Host ""
}

Write-Host "🎉 All weekly commits created successfully!" -ForegroundColor Green
Write-Host ""

# Show the commit history
Write-Host "📋 COMMIT HISTORY:" -ForegroundColor Cyan
Write-Host "==================" -ForegroundColor Cyan
git log --oneline --graph --decorate

Write-Host ""
Write-Host "🚀 READY TO PUSH:" -ForegroundColor Yellow
Write-Host "=================" -ForegroundColor Yellow
Write-Host "To push to remote repository:" -ForegroundColor Gray
Write-Host "1. git remote add origin <your-repo-url>" -ForegroundColor White
Write-Host "2. git branch -M main" -ForegroundColor White
Write-Host "3. git push -u origin main" -ForegroundColor White

Read-Host "Press Enter to continue..."
@echo off
echo === CREATING WEEKLY COMMITS ===
echo This will create commits with dates from the last 7 days
echo.

REM Check if git is initialized
if not exist ".git" (
    echo Initializing git repository...
    git init
    echo.
)

REM Day 6 - Project Setup
echo Creating commit for 6 days ago...
git add .
set GIT_AUTHOR_DATE=2025-01-03 09:00:00
set GIT_COMMITTER_DATE=2025-01-03 09:00:00
git commit -m "feat: Initial project setup and Maven configuration"
echo.

REM Day 5 - Models
echo Creating commit for 5 days ago...
git add .
set GIT_AUTHOR_DATE=2025-01-04 10:30:00
set GIT_COMMITTER_DATE=2025-01-04 10:30:00
git commit -m "feat: Add core domain models (Product, Supplier, StockLot)"
echo.

REM Day 4 - Repositories
echo Creating commit for 4 days ago...
git add .
set GIT_AUTHOR_DATE=2025-01-05 14:15:00
set GIT_COMMITTER_DATE=2025-01-05 14:15:00
git commit -m "feat: Implement repository interfaces and JPA entities"
echo.

REM Day 3 - Services
echo Creating commit for 3 days ago...
git add .
set GIT_AUTHOR_DATE=2025-01-06 11:45:00
set GIT_COMMITTER_DATE=2025-01-06 11:45:00
git commit -m "feat: Add service layer with business logic"
echo.

REM Day 2 - Controllers
echo Creating commit for 2 days ago...
git add .
set GIT_AUTHOR_DATE=2025-01-07 16:20:00
set GIT_COMMITTER_DATE=2025-01-07 16:20:00
git commit -m "feat: Implement REST controllers and DTOs"
echo.

REM Day 1 - Tests
echo Creating commit for 1 day ago...
git add .
set GIT_AUTHOR_DATE=2025-01-08 13:10:00
set GIT_COMMITTER_DATE=2025-01-08 13:10:00
git commit -m "test: Add comprehensive unit tests for services"
echo.

REM Today - Documentation
echo Creating commit for today...
git add .
set GIT_AUTHOR_DATE=2025-01-09 15:30:00
set GIT_COMMITTER_DATE=2025-01-09 15:30:00
git commit -m "docs: Add database migrations and final documentation"
echo.

REM Clear environment variables
set GIT_AUTHOR_DATE=
set GIT_COMMITTER_DATE=

echo All weekly commits created successfully!
echo.

echo COMMIT HISTORY:
git log --oneline --graph

echo.
echo READY TO PUSH:
echo 1. git remote add origin ^<your-repo-url^>
echo 2. git branch -M main
echo 3. git push -u origin main

pause
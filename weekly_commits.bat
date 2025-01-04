@echo off
setlocal enabledelayedexpansion

echo === WEEKLY COMMITS REPORT ===
echo Generated on: %date% %time%
echo ================================

REM Calculate date 7 days ago (simplified for Windows)
for /f "tokens=1-3 delims=/" %%a in ('date /t') do (
    set today=%%c-%%a-%%b
)

echo Showing commits from last 7 days
echo.

echo 📅 COMMITS FROM LAST WEEK:
echo ==========================
git log --since="7 days ago" --oneline --decorate

echo.
echo 📊 DAILY BREAKDOWN:
echo ===================

REM Show commits for each of the last 7 days
for /L %%i in (0,1,6) do (
    echo.
    echo 🗓️  %%i days ago:
    echo -------------------
    
    git log --since="%%i days ago" --until="%%i days ago" --oneline 2>nul
    if errorlevel 1 (
        echo    No commits
    )
)

echo.
echo 📈 STATISTICS:
echo ==============

REM Count total commits
for /f %%i in ('git log --since="7 days ago" --oneline ^| find /c /v ""') do (
    echo Total commits last week: %%i
)

echo.
echo 👥 CONTRIBUTORS:
echo ===============
git log --since="7 days ago" --format="%%an" | sort | uniq

echo.
echo 📁 RECENT FILES CHANGED:
echo =======================
git log --since="7 days ago" --name-only --pretty=format: | sort | uniq | findstr /v "^$"

echo.
echo === END REPORT ===
pause
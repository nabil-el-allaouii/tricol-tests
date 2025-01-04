#!/bin/bash

# Weekly Commits Separator Script
# Separates commits from the last week by date

echo "=== WEEKLY COMMITS REPORT ==="
echo "Generated on: $(date)"
echo "================================"

# Calculate date 7 days ago
WEEK_AGO=$(date -d "7 days ago" +%Y-%m-%d)
echo "Showing commits from: $WEEK_AGO to today"
echo ""

# Get commits from last week
echo "📅 COMMITS FROM LAST WEEK:"
echo "=========================="
git log --since="$WEEK_AGO" --oneline --decorate

echo ""
echo "📊 DAILY BREAKDOWN:"
echo "==================="

# Loop through each day of the last week
for i in {0..6}; do
    DATE=$(date -d "$i days ago" +%Y-%m-%d)
    DAY_NAME=$(date -d "$i days ago" +%A)
    
    echo ""
    echo "🗓️  $DAY_NAME ($DATE):"
    echo "-------------------"
    
    # Get commits for specific date
    COMMITS=$(git log --since="$DATE 00:00:00" --until="$DATE 23:59:59" --oneline)
    
    if [ -z "$COMMITS" ]; then
        echo "   No commits"
    else
        echo "$COMMITS" | sed 's/^/   /'
    fi
done

echo ""
echo "📈 STATISTICS:"
echo "=============="
TOTAL_COMMITS=$(git log --since="$WEEK_AGO" --oneline | wc -l)
TOTAL_AUTHORS=$(git log --since="$WEEK_AGO" --format="%an" | sort | uniq | wc -l)

echo "Total commits last week: $TOTAL_COMMITS"
echo "Number of contributors: $TOTAL_AUTHORS"

echo ""
echo "👥 CONTRIBUTORS:"
echo "==============="
git log --since="$WEEK_AGO" --format="%an" | sort | uniq -c | sort -nr

echo ""
echo "📁 FILES CHANGED:"
echo "================="
git log --since="$WEEK_AGO" --name-only --pretty=format: | sort | uniq | grep -v '^$' | head -10

echo ""
echo "=== END REPORT ==="
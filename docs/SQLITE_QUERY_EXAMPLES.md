# SQLite Aspect Database - Query Examples

## Overview

This document provides practical SQL query examples for the Thaumcraft aspect database exported by ThaumicJade. The database uses a normalized relational schema optimized for powerful aspect queries.

---

## Database Schema

### Tables

#### `items`
```sql
CREATE TABLE items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    mod_id TEXT NOT NULL,
    item_name TEXT NOT NULL,
    display_name TEXT NOT NULL,
    metadata INTEGER NOT NULL
);
```

#### `aspects`
```sql
CREATE TABLE aspects (
    item_id INTEGER NOT NULL,
    aspect TEXT NOT NULL,
    amount INTEGER NOT NULL,
    PRIMARY KEY (item_id, aspect),
    FOREIGN KEY (item_id) REFERENCES items(id)
);
```

#### `metadata`
```sql
CREATE TABLE metadata (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL
);
```

### Views

#### `item_aspects`
```sql
CREATE VIEW item_aspects AS
SELECT
    i.id,
    i.mod_id,
    i.item_name,
    i.display_name,
    i.metadata,
    COUNT(a.aspect) AS aspect_count
FROM items i
LEFT JOIN aspects a ON a.item_id = i.id
GROUP BY i.id;
```

### Indexes
- `idx_items_mod_id` - Search by mod
- `idx_items_item_name` - Search by internal name
- `idx_items_display_name` - Search by display name
- `idx_aspects_aspect` - Filter by aspect
- `idx_aspects_amount` - Filter by aspect and amount

---

## Opening the Database

### Using SQLite CLI
```bash
sqlite3 thaumcraft_aspects_2026-08-17_20-47-30.db
```

### Using DB Browser for SQLite (GUI)
1. Download from https://sqlitebrowser.org/
2. Open the .db file
3. Use "Execute SQL" tab for queries

### Using Python
```python
import sqlite3
conn = sqlite3.connect('thaumcraft_aspects_2026-08-17_20-47-30.db')
cursor = conn.cursor()
cursor.execute("SELECT * FROM items LIMIT 5")
print(cursor.fetchall())
```

---

## Basic Queries

### View Database Metadata
```sql
SELECT * FROM metadata;
```

**Example Output:**
```
export_date          | 2026-08-17 20:47:30
total_items          | 1234
minecraft_version    | 1.7.10
thaumicjade_version  | 1.0.0
```

---

### Count Total Items
```sql
SELECT COUNT(*) AS total_items FROM items;
```

---

### Count Total Aspects
```sql
SELECT COUNT(DISTINCT aspect) AS total_aspects FROM aspects;
```

---

### List All Aspects
```sql
SELECT DISTINCT aspect
FROM aspects
ORDER BY aspect;
```

---

### View First 10 Items
```sql
SELECT * FROM items LIMIT 10;
```

---

### View Items with Their Aspects
```sql
SELECT
    i.display_name,
    a.aspect,
    a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
ORDER BY i.display_name, a.aspect
LIMIT 20;
```

---

## Searching by Aspect

### Find Items Containing Specific Aspect

**Find all items with `terra`:**
```sql
SELECT i.display_name, a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect = 'terra'
ORDER BY a.amount DESC;
```

---

### Find Items with Minimum Amount

**Items with at least 2 `terra`:**
```sql
SELECT i.display_name, a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect = 'terra'
  AND a.amount >= 2
ORDER BY a.amount DESC;
```

---

### Find Items Containing Multiple Aspects (AND)

**Items with both `terra` AND `herba`:**
```sql
SELECT i.display_name
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect IN ('terra', 'herba')
GROUP BY i.id, i.display_name
HAVING COUNT(DISTINCT a.aspect) = 2
ORDER BY i.display_name;
```

---

### Find Items Containing Any of Multiple Aspects (OR)

**Items with `terra` OR `herba`:**
```sql
SELECT DISTINCT i.display_name
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect IN ('terra', 'herba')
ORDER BY i.display_name;
```

---

### Find Items with Aspect But Not Another

**Items with `terra` but NOT `ignis`:**
```sql
SELECT i.display_name
FROM items i
WHERE EXISTS (
    SELECT 1 FROM aspects a
    WHERE a.item_id = i.id AND a.aspect = 'terra'
)
AND NOT EXISTS (
    SELECT 1 FROM aspects a
    WHERE a.item_id = i.id AND a.aspect = 'ignis'
)
ORDER BY i.display_name;
```

---

### Find Items with ONLY Specific Aspect

**Items that ONLY have `terra` (no other aspects):**
```sql
SELECT i.display_name, a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
GROUP BY i.id, i.display_name, a.amount
HAVING COUNT(*) = 1
   AND MAX(a.aspect) = 'terra'
ORDER BY a.amount DESC;
```

---

### Find Items with Exactly N Aspects

**Items with exactly 1 aspect:**
```sql
SELECT i.display_name, a.aspect, a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
GROUP BY i.id, i.display_name, a.aspect, a.amount
HAVING COUNT(*) = 1
ORDER BY i.display_name;
```

**Items with exactly 2 aspects (using view):**
```sql
SELECT display_name
FROM item_aspects
WHERE aspect_count = 2
ORDER BY display_name;
```

---

### Find Items with Exact Aspect Composition

**Items with exactly `{terra, herba}` and nothing else:**
```sql
SELECT i.display_name
FROM items i
JOIN aspects a ON a.item_id = i.id
GROUP BY i.id, i.display_name
HAVING COUNT(*) = 2
   AND SUM(CASE WHEN a.aspect IN ('terra', 'herba') THEN 1 ELSE 0 END) = 2
ORDER BY i.display_name;
```

---

## Aspect Statistics

### Most Common Aspects
```sql
SELECT
    a.aspect,
    COUNT(*) AS item_count,
    SUM(a.amount) AS total_amount,
    AVG(a.amount) AS avg_amount,
    MAX(a.amount) AS max_amount
FROM aspects a
GROUP BY a.aspect
ORDER BY item_count DESC;
```

---

### Rarest Aspects
```sql
SELECT
    a.aspect,
    COUNT(*) AS item_count
FROM aspects a
GROUP BY a.aspect
ORDER BY item_count ASC
LIMIT 10;
```

---

### Items with Most Aspects
```sql
SELECT
    display_name,
    aspect_count
FROM item_aspects
ORDER BY aspect_count DESC
LIMIT 10;
```

---

### Items with Most Total Aspect Value
```sql
SELECT
    i.display_name,
    SUM(a.amount) AS total_aspects
FROM items i
JOIN aspects a ON a.item_id = i.id
GROUP BY i.id, i.display_name
ORDER BY total_aspects DESC
LIMIT 10;
```

---

### Average Aspects per Item
```sql
SELECT AVG(aspect_count) AS avg_aspects_per_item
FROM item_aspects;
```

---

## Searching by Item

### Search by Display Name
```sql
SELECT * FROM items
WHERE display_name LIKE '%stone%'
ORDER BY display_name;
```

---

### Search by Mod
```sql
SELECT * FROM items
WHERE mod_id = 'minecraft'
ORDER BY display_name
LIMIT 20;
```

---

### Count Items per Mod
```sql
SELECT
    mod_id,
    COUNT(*) AS item_count
FROM items
GROUP BY mod_id
ORDER BY item_count DESC;
```

---

### Find Items from Specific Mod with Aspect
```sql
SELECT
    i.display_name,
    a.aspect,
    a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE i.mod_id = 'thaumcraft'
  AND a.aspect = 'praecantatio'
ORDER BY a.amount DESC;
```

---

## Advanced Queries

### Find Items Sharing Same Aspect Composition

**Find all items that have the exact same set of aspects:**
```sql
WITH aspect_signatures AS (
    SELECT
        i.id,
        i.display_name,
        GROUP_CONCAT(a.aspect || ':' || a.amount, ',') AS signature
    FROM items i
    JOIN aspects a ON a.item_id = i.id
    GROUP BY i.id, i.display_name
)
SELECT
    s1.display_name AS item1,
    s2.display_name AS item2,
    s1.signature
FROM aspect_signatures s1
JOIN aspect_signatures s2 ON s1.signature = s2.signature
WHERE s1.id < s2.id
ORDER BY s1.signature, s1.display_name;
```

---

### Best Sources for Each Aspect

**For each aspect, find the item with the highest amount:**
```sql
WITH ranked_items AS (
    SELECT
        a.aspect,
        i.display_name,
        a.amount,
        ROW_NUMBER() OVER (PARTITION BY a.aspect ORDER BY a.amount DESC) AS rank
    FROM aspects a
    JOIN items i ON i.id = a.item_id
)
SELECT aspect, display_name, amount
FROM ranked_items
WHERE rank = 1
ORDER BY aspect;
```

---

### Find Aspect Combinations

**What aspects frequently appear together?**
```sql
SELECT
    a1.aspect AS aspect1,
    a2.aspect AS aspect2,
    COUNT(*) AS co_occurrence
FROM aspects a1
JOIN aspects a2 ON a1.item_id = a2.item_id
WHERE a1.aspect < a2.aspect  -- Avoid duplicates
GROUP BY a1.aspect, a2.aspect
ORDER BY co_occurrence DESC
LIMIT 20;
```

---

### Items Valuable for Research

**Items with rare aspects (appearing in less than 10 items):**
```sql
WITH rare_aspects AS (
    SELECT aspect
    FROM aspects
    GROUP BY aspect
    HAVING COUNT(*) < 10
)
SELECT DISTINCT
    i.display_name,
    a.aspect,
    a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
JOIN rare_aspects ra ON ra.aspect = a.aspect
ORDER BY i.display_name, a.aspect;
```

---

### Aspect Diversity by Mod

**Which mods have the most diverse aspect usage?**
```sql
SELECT
    i.mod_id,
    COUNT(DISTINCT a.aspect) AS unique_aspects,
    COUNT(DISTINCT i.id) AS item_count
FROM items i
JOIN aspects a ON a.item_id = i.id
GROUP BY i.mod_id
ORDER BY unique_aspects DESC
LIMIT 10;
```

---

## Export Queries

### Export to CSV

**Export items with terra to CSV:**
```bash
sqlite3 -header -csv thaumcraft_aspects.db \
  "SELECT i.display_name, a.amount FROM items i JOIN aspects a ON a.item_id = i.id WHERE a.aspect = 'terra'" \
  > terra_items.csv
```

---

### Export Aspect Summary
```sql
.mode csv
.output aspect_summary.csv
SELECT
    a.aspect,
    COUNT(*) AS item_count,
    AVG(a.amount) AS avg_amount,
    MAX(a.amount) AS max_amount
FROM aspects a
GROUP BY a.aspect
ORDER BY item_count DESC;
.output stdout
```

---

## Optimization Tips

### Use EXPLAIN QUERY PLAN
```sql
EXPLAIN QUERY PLAN
SELECT i.display_name
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect = 'terra';
```

This shows how SQLite will execute the query and whether it's using indexes.

---

### Useful Settings
```sql
-- Show column headers
.headers on

-- Better output formatting
.mode column

-- Show execution time
.timer on

-- Show NULL as text
.nullvalue NULL
```

---

## Example Workflow

### 1. Find Best Terra Sources
```sql
SELECT
    i.display_name,
    i.mod_id,
    a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect = 'terra'
ORDER BY a.amount DESC
LIMIT 10;
```

### 2. Find Items for Multiple Aspects
```sql
-- Need terra >= 2 AND herba >= 1
SELECT
    i.display_name,
    MAX(CASE WHEN a.aspect = 'terra' THEN a.amount END) AS terra,
    MAX(CASE WHEN a.aspect = 'herba' THEN a.amount END) AS herba
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect IN ('terra', 'herba')
GROUP BY i.id, i.display_name
HAVING terra >= 2 AND herba >= 1
ORDER BY terra DESC, herba DESC;
```

### 3. Find Efficient Items (High Aspect Density)
```sql
-- Items with 3+ total aspects
SELECT
    i.display_name,
    GROUP_CONCAT(a.aspect || '(' || a.amount || ')', ', ') AS aspects,
    SUM(a.amount) AS total
FROM items i
JOIN aspects a ON a.item_id = i.id
GROUP BY i.id, i.display_name
HAVING total >= 3
ORDER BY total DESC
LIMIT 20;
```

---

## Python Integration

### Simple Query Script
```python
import sqlite3

def search_aspect(db_path, aspect, min_amount=1):
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()
    
    cursor.execute("""
        SELECT i.display_name, a.amount
        FROM items i
        JOIN aspects a ON a.item_id = i.id
        WHERE a.aspect = ? AND a.amount >= ?
        ORDER BY a.amount DESC
    """, (aspect, min_amount))
    
    results = cursor.fetchall()
    conn.close()
    
    return results

# Usage
results = search_aspect('thaumcraft_aspects.db', 'terra', 2)
for name, amount in results:
    print(f"{name}: {amount}")
```

---

### Multi-Aspect Search
```python
def find_items_with_aspects(db_path, required_aspects):
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()
    
    placeholders = ','.join('?' * len(required_aspects))
    query = f"""
        SELECT i.display_name
        FROM items i
        JOIN aspects a ON a.item_id = i.id
        WHERE a.aspect IN ({placeholders})
        GROUP BY i.id, i.display_name
        HAVING COUNT(DISTINCT a.aspect) = ?
        ORDER BY i.display_name
    """
    
    cursor.execute(query, required_aspects + [len(required_aspects)])
    results = cursor.fetchall()
    conn.close()
    
    return [row[0] for row in results]

# Usage
items = find_items_with_aspects('thaumcraft_aspects.db', ['terra', 'herba'])
print(f"Found {len(items)} items with both terra and herba")
```

---

## Common Patterns

### Pattern 1: "Show me X"
```sql
SELECT i.display_name, [columns]
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE [conditions]
ORDER BY [sort]
LIMIT [n];
```

### Pattern 2: "Count/Sum/Avg X"
```sql
SELECT
    [group_column],
    COUNT(*) / SUM(x) / AVG(x)
FROM [table]
GROUP BY [group_column]
ORDER BY [aggregate] DESC;
```

### Pattern 3: "Find items with ALL of {X, Y, Z}"
```sql
SELECT i.display_name
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect IN ('X', 'Y', 'Z')
GROUP BY i.id, i.display_name
HAVING COUNT(DISTINCT a.aspect) = 3;
```

### Pattern 4: "Find items with X but NOT Y"
```sql
SELECT i.display_name
FROM items i
WHERE EXISTS (SELECT 1 FROM aspects WHERE item_id = i.id AND aspect = 'X')
  AND NOT EXISTS (SELECT 1 FROM aspects WHERE item_id = i.id AND aspect = 'Y');
```

---

## Tips & Tricks

### 1. Use the View
The `item_aspects` view is great for quick aspect count queries:
```sql
SELECT * FROM item_aspects WHERE aspect_count = 1;
```

### 2. GROUP_CONCAT for Aspect Lists
```sql
SELECT
    display_name,
    GROUP_CONCAT(aspect || ':' || amount, ', ') AS all_aspects
FROM items i
JOIN aspects a ON a.item_id = i.id
GROUP BY i.id, display_name
LIMIT 10;
```

### 3. CASE for Pivoting
```sql
SELECT
    i.display_name,
    MAX(CASE WHEN a.aspect = 'terra' THEN a.amount ELSE 0 END) AS terra,
    MAX(CASE WHEN a.aspect = 'aqua' THEN a.amount ELSE 0 END) AS aqua,
    MAX(CASE WHEN a.aspect = 'ignis' THEN a.amount ELSE 0 END) AS ignis
FROM items i
LEFT JOIN aspects a ON a.item_id = i.id
GROUP BY i.id, i.display_name
LIMIT 10;
```

---

## Performance Notes

- All indexed columns have O(log n) lookup time
- Joins on indexed foreign keys are very fast
- GROUP BY and aggregate functions are efficient on this data size
- For modpacks with 1000-5000 items, all queries should be instant
- Batch inserts (used during export) ensure fast database creation

---

## Next Steps

1. **Explore your data** - Run basic queries to understand the dataset
2. **Find patterns** - Look for aspect co-occurrences
3. **Build tools** - Create Python/web interfaces for common queries
4. **Automate** - Script regular exports and comparisons

---

**Happy Querying! 🗃️✨**

# JSON to SQLite Converter - Quick Guide

## Quick Start

### Step 1: Export JSON from Minecraft
```
/exportaspects json
```

Output: `thaumcraft_aspects_2026-08-17_22-05-19.json`

### Step 2: Convert to SQLite
```bash
python json_to_sqlite.py thaumcraft_aspects_2026-08-17_22-05-19.json
```

Output: `thaumcraft_aspects_2026-08-17_22-05-19.db`

### Step 3: Query the Database
```bash
sqlite3 thaumcraft_aspects_2026-08-17_22-05-19.db
```

Or use the Python UI:
```bash
python aspect_search_ui.py thaumcraft_aspects_2026-08-17_22-05-19.db
```

---

## What It Does

The converter:
- ✅ Reads your JSON export
- ✅ Creates SQLite database with same schema as native export
- ✅ Creates all tables: `items`, `aspects`, `metadata`
- ✅ Creates all indexes for fast queries
- ✅ Creates `item_aspects` view for convenience
- ✅ Preserves all data: mod IDs, item names, aspects, amounts
- ✅ Shows progress for large exports

---

## Example Usage

### Basic Conversion
```bash
python json_to_sqlite.py thaumcraft_aspects_2026-08-17_22-05-19.json
```

Output:
```
============================================================
 ThaumicJade JSON to SQLite Converter
============================================================

Converting: thaumcraft_aspects_2026-08-17_22-05-19.json
To:         thaumcraft_aspects_2026-08-17_22-05-19.db

Loading JSON file...
✓ Loaded 11512 items from JSON

Creating SQLite database...
✓ Database schema created
✓ Metadata inserted

Inserting items and aspects...
  Inserted 500 items so far...
  Inserted 1000 items so far...
  ...
✓ Inserted 11,512 items with 45,234 total aspects

Committing transaction...

============================================================
✓ Conversion successful!
============================================================
Items:   11,512
Aspects: 45,234
Output:  thaumcraft_aspects_2026-08-17_22-05-19.db
Size:    4,567,890 bytes
============================================================
```

---

## Schema Created

The converter creates the exact same schema as the native SQLite export:

### Tables
```sql
-- Items
CREATE TABLE items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    mod_id TEXT NOT NULL,
    item_name TEXT NOT NULL,
    display_name TEXT NOT NULL,
    metadata INTEGER NOT NULL
);

-- Aspects (normalized)
CREATE TABLE aspects (
    item_id INTEGER NOT NULL,
    aspect TEXT NOT NULL,
    amount INTEGER NOT NULL,
    PRIMARY KEY (item_id, aspect),
    FOREIGN KEY (item_id) REFERENCES items(id)
);

-- Metadata
CREATE TABLE metadata (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL
);
```

### Indexes
```sql
CREATE INDEX idx_items_mod_id ON items(mod_id);
CREATE INDEX idx_items_item_name ON items(item_name);
CREATE INDEX idx_items_display_name ON items(display_name);
CREATE INDEX idx_aspects_aspect ON aspects(aspect);
CREATE INDEX idx_aspects_amount ON aspects(aspect, amount);
```

### View
```sql
CREATE VIEW item_aspects AS
SELECT
    i.id, i.mod_id, i.item_name, i.display_name, i.metadata,
    COUNT(a.aspect) AS aspect_count
FROM items i
LEFT JOIN aspects a ON a.item_id = i.id
GROUP BY i.id;
```

---

## Query Examples

After conversion, you can use all the queries from `SQLITE_QUERY_EXAMPLES.md`:

### Find items with terra
```sql
SELECT i.display_name, a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect = 'terra'
ORDER BY a.amount DESC;
```

### Find items with both terra AND herba
```sql
SELECT i.display_name
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect IN ('terra', 'herba')
GROUP BY i.id
HAVING COUNT(DISTINCT a.aspect) = 2;
```

### Items with exactly one aspect
```sql
SELECT display_name, aspect_count
FROM item_aspects
WHERE aspect_count = 1;
```

---

## Error Handling

### File Not Found
```
Error: File not found: thaumcraft_aspects.json
```
**Fix:** Check the filename and path

### Invalid JSON
```
Error: Invalid JSON file: Expecting value: line 1 column 1
```
**Fix:** Make sure the file is a valid JSON export from ThaumicJade

### Database Exists
```
Database thaumcraft_aspects.db already exists. Overwrite? (y/n):
```
**Options:**
- Type `y` to overwrite
- Type `n` to cancel
- Or delete the .db file first

---

## Performance

### Conversion Speed
- **Small exports** (1,000 items): ~1-2 seconds
- **Medium exports** (5,000 items): ~5-10 seconds
- **Large exports** (11,500 items like GTNH): ~20-30 seconds

### Progress Updates
Shows progress every 500 items:
```
Inserting items and aspects...
  Inserted 500 items so far...
  Inserted 1000 items so far...
  Inserted 1500 items so far...
```

### Database Size
- **JSON**: ~2.8 MB for 11,500 items
- **SQLite**: ~4-5 MB for 11,500 items
- SQLite is slightly larger but MUCH faster to query

---

## Next Steps

After conversion:

### 1. Query with SQLite CLI
```bash
sqlite3 thaumcraft_aspects_2026-08-17_22-05-19.db

# Interactive queries
sqlite> SELECT COUNT(*) FROM items;
sqlite> SELECT DISTINCT aspect FROM aspects ORDER BY aspect;
sqlite> .quit
```

### 2. Use Python UI
```bash
python aspect_search_ui.py thaumcraft_aspects_2026-08-17_22-05-19.db
```
Interactive menu for searching, statistics, etc.

### 3. Use DB Browser (GUI)
Download from: https://sqlitebrowser.org/
- Visual interface
- Query builder
- Export results
- Browse tables

### 4. Use in Python Scripts
```python
import sqlite3

conn = sqlite3.connect('thaumcraft_aspects_2026-08-17_22-05-19.db')
cursor = conn.cursor()

cursor.execute("SELECT display_name FROM items WHERE mod_id = 'thaumcraft'")
for row in cursor.fetchall():
    print(row[0])

conn.close()
```

---

## Advantages Over JSON

| Feature | JSON | SQLite (converted) |
|---------|------|-------------------|
| **Query Speed** | Slow (load all) | Fast (indexed) |
| **Complex Queries** | Very hard | Easy (SQL) |
| **Memory Usage** | High | Low |
| **Find terra AND herba** | ~100 lines code | 1 SQL query |
| **Aspect statistics** | Manual calculation | Instant aggregate |
| **Tools** | Limited | Many (sqlite3, DB Browser, Python) |

---

## Troubleshooting

### Python Not Found
**Windows:**
```bash
py json_to_sqlite.py thaumcraft_aspects.json
```

**Or install Python:**
https://www.python.org/downloads/

### Permission Denied
Run as administrator or move files to a folder you have write access to.

### Slow Conversion
Normal for large modpacks. GTNH with 11,500 items takes ~30 seconds.

---

## Requirements

- Python 3.6+
- No additional packages needed (uses built-in `sqlite3` module)

---

## Files Provided

1. **json_to_sqlite.py** - Converter script
2. **aspect_search_ui.py** - Interactive query UI
3. **SQLITE_QUERY_EXAMPLES.md** - 50+ query examples

---

**Happy Querying! 🗃️✨**

Now you can use the powerful SQLite database even if the in-game export doesn't work!

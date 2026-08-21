# Aspect Database Export Feature

## Overview

ThaumicJade now includes a powerful in-game command that exports all items and blocks along with their Thaumcraft aspects to an external database file. This feature works dynamically with any modpack, making it perfect for:

- Documenting aspect values across modpacks
- Creating external databases for web tools
- Analyzing modpack balance
- Creating guides and wikis
- Data mining and research

---

## Quick Start

### Basic Usage

1. Load your Minecraft world/server
2. Open chat and run:
   ```
   /exportaspects
   ```
3. Wait for the export to complete
4. Find your export file in `config/thaumicjade/exports/`

### With Format Option

Export as CSV instead of JSON:
```
/exportaspects csv
```

Export as JSON (default):
```
/exportaspects json
```

---

## Command Reference

### Syntax
```
/exportaspects [format]
```

### Parameters
- `format` (optional): Output format
  - `json` - JSON format (default, structured data)
  - `csv` - CSV format (flat, spreadsheet-friendly)
  - `sqlite` - SQLite database (relational, powerful queries) **✨ RECOMMENDED**

### Permissions
- Requires OP level 2 or higher
- Single player: Enable cheats
- Server: OP status required

### Output
- Files saved to: `config/thaumicjade/exports/`
- Filename format: `thaumcraft_aspects_YYYY-MM-DD_HH-mm-ss.[format]`
- Example: `thaumcraft_aspects_2026-08-17_20-30-45.json`

---

## Output Formats

### JSON Format

**Structure:**
```json
{
  "exportDate": "2026-08-17 20:30:45",
  "totalItems": 1234,
  "items": [
    {
      "modId": "minecraft",
      "itemName": "stone",
      "displayName": "Stone",
      "metadata": 0,
      "aspects": {
        "terra": 5,
        "saxum": 1
      }
    },
    {
      "modId": "thaumcraft",
      "itemName": "ItemShard",
      "displayName": "Air Shard",
      "metadata": 0,
      "aspects": {
        "aer": 3,
        "vitreus": 1
      }
    }
  ]
}
```

**Features:**
- Hierarchical structure
- Easy to parse programmatically
- Includes metadata
- Nested aspect data
- Human-readable

**Use Cases:**
- Web applications
- Data processing scripts
- API consumption
- JSON databases

---

### CSV Format

**Structure:**
```csv
ModId,ItemName,DisplayName,Metadata,AspectTag,AspectAmount
minecraft,stone,Stone,0,terra,5
minecraft,stone,Stone,0,saxum,1
thaumcraft,ItemShard,Air Shard,0,aer,3
thaumcraft,ItemShard,Air Shard,0,vitreus,1
```

**Features:**
- Flat structure
- One row per aspect
- Easy to import to Excel/Google Sheets
- Simple text format
- Good for filtering/sorting

**Use Cases:**
- Spreadsheet analysis
- Database import
- Simple parsing
- Data visualization tools
- Reporting

---

### SQLite Format ✨ **RECOMMENDED**

**Structure:**
```
Database: thaumcraft_aspects_YYYY-MM-DD_HH-mm-ss.db

Tables:
  - items (id, mod_id, item_name, display_name, metadata)
  - aspects (item_id, aspect, amount)
  - metadata (key, value)

Views:
  - item_aspects (aggregated aspect counts)

Indexes:
  - Fast searches on all fields
```

**Example Queries:**
```sql
-- Find items with terra
SELECT i.display_name, a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect = 'terra'
ORDER BY a.amount DESC;

-- Find items with both terra AND herba
SELECT i.display_name
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE a.aspect IN ('terra', 'herba')
GROUP BY i.id
HAVING COUNT(DISTINCT a.aspect) = 2;

-- Find items with exactly 1 aspect
SELECT display_name, aspect_count
FROM item_aspects
WHERE aspect_count = 1;
```

**Features:**
- Normalized relational schema
- Lightning-fast queries with indexes
- Complex aspect filtering (AND, OR, NOT)
- Aspect statistics and aggregations
- Find exact aspect compositions
- No need to load entire file into memory
- Industry-standard format

**Use Cases:**
- Complex aspect queries
- Finding optimal items
- Aspect statistics and analysis
- Building search interfaces
- Research planning tools
- Modpack comparison
- **Best for power users and developers**

**Tools:**
- SQLite CLI: `sqlite3 database.db`
- DB Browser for SQLite (GUI)
- Python: `sqlite3` module
- Many other languages
- See `SQLITE_QUERY_EXAMPLES.md` for 50+ examples
- See `aspect_search_ui.py` for ready-to-use Python UI

---

## Format Comparison

| Feature | JSON | CSV | SQLite |
|---------|------|-----|--------|
| **Readability** | ✅ High | ✅ High | ⚠️ Needs tool |
| **File size** | Medium | Small | Medium |
| **Query speed** | ❌ Slow | ❌ Slow | ✅ **Very fast** |
| **Complex queries** | ❌ Hard | ❌ Hard | ✅ **Easy** |
| **Excel import** | ⚠️ Possible | ✅ Easy | ✅ Easy |
| **Programming** | ✅ Easy | ✅ Easy | ✅ **Best** |
| **Multiple aspects AND** | ❌ Hard | ❌ Hard | ✅ **Trivial** |
| **Aspect statistics** | ❌ Hard | ⚠️ Possible | ✅ **Easy** |
| **Best for** | Web APIs | Spreadsheets | **Everything** |

**Recommendation:** Use **SQLite** unless you have a specific reason to use JSON/CSV.

---

## What Gets Exported

### Included Items
- ✅ All registered items from all mods
- ✅ All registered blocks
- ✅ Items with metadata variants (e.g., different colored wool)
- ✅ Items with subtypes (e.g., different wood types)
- ✅ Only items that have Thaumcraft aspects

### Excluded Items
- ❌ Items without any aspects
- ❌ Invalid metadata variants
- ❌ Items that cause errors (safely skipped)

### Data Collected
For each item variant:
- `modId`: The mod that adds the item
- `itemName`: Internal registry name
- `displayName`: User-visible name
- `metadata`: Item metadata/damage value
- `aspects`: Map of aspect tag → amount

### Metadata Handling
The exporter automatically:
- Checks metadata 0-15 for blocks and items with subtypes
- Only includes metadata values with different display names
- Handles invalid metadata gracefully
- Exports each variant separately

---

## Configuration

### Config File Location
`config/ThaumicJade.cfg`

### Configuration Option
```ini
aspectExportPath=config/thaumicjade/exports
```

**Description:** Directory where export files are saved

**Default:** `config/thaumicjade/exports`

**Examples:**
```ini
# Default location
aspectExportPath=config/thaumicjade/exports

# Custom location
aspectExportPath=exports/aspects

# Absolute path
aspectExportPath=C:/MinecraftData/exports
```

### Changing Export Location

1. Stop Minecraft/server
2. Edit `config/ThaumicJade.cfg`
3. Change `aspectExportPath` value
4. Save file
5. Restart Minecraft/server
6. Run `/exportaspects`

The directory will be created automatically if it doesn't exist.

---

## Performance

### Export Process

**Async Processing:**
- Export runs in a separate thread
- Game doesn't freeze during export
- You can continue playing
- Chat messages show progress

**Timing:**
- Small modpacks (50-100 mods): 5-10 seconds
- Medium modpacks (100-200 mods): 10-30 seconds
- Large modpacks (200+ mods): 30-60+ seconds

**Memory:**
- Low memory footprint
- Data collected incrementally
- Safe for large modpacks

### Chat Feedback

**Starting:**
```
[ThaumicJade] Starting aspect database export...
```

**Success:**
```
[ThaumicJade] Export completed! File saved to: C:\...\thaumcraft_aspects_2026-08-17_20-30-45.json
```

**Failure:**
```
[ThaumicJade] Export failed: [error message]
```

### Log Output

Check `logs/latest.log` for detailed information:
```
[ThaumicJade] Beginning aspect database export in format: json
[ThaumicJade] Scanned 5432 items, found 1234 with aspects
[ThaumicJade] Export completed. File written to: ...
```

---

## Use Cases

### 1. Modpack Documentation

Export aspects to create comprehensive guides:
```bash
/exportaspects json
```

Import the JSON into a web application to create an interactive aspect reference.

---

### 2. Balance Analysis

Export to CSV and analyze in Excel:
```bash
/exportaspects csv
```

Use pivot tables to find:
- Which aspects are most/least common
- Which mods contribute most aspects
- Outliers with unusually high values

---

### 3. Wiki Creation

Export data to automatically generate wiki pages:
```bash
/exportaspects json
```

Parse the JSON to create MediaWiki pages for each item with aspect information.

---

### 4. Modpack Comparison

Export from multiple modpacks and compare:
```bash
# Modpack A
/exportaspects json

# Modpack B
/exportaspects json
```

Diff the files to see:
- Added/removed items
- Changed aspect values
- New mods

---

### 5. External Tools

Feed data to external tools:
- Recipe calculators
- Research planners
- Aspect cost calculators
- Item lookup databases

---

### 6. Research & Testing

For mod developers and researchers:
- Verify aspect assignments
- Check consistency
- Find missing aspects
- Test aspect changes

---

## Examples

### Example 1: Export for Web Tool

**Goal:** Create a web-based aspect lookup tool

**Steps:**
1. Run `/exportaspects json`
2. Copy the JSON file to your web server
3. Create a simple HTML/JS page that loads the JSON
4. Add search functionality
5. Display aspect icons and amounts

**Benefits:**
- Always up-to-date with your modpack
- Easy to search and filter
- No manual data entry

---

### Example 2: Find Items with Specific Aspect

**Goal:** Find all items with "praecantatio" aspect

**Steps:**
1. Run `/exportaspects csv`
2. Open in Excel/Google Sheets
3. Filter AspectTag column for "praecantatio"
4. Sort by AspectAmount descending

**Result:** List of best items for that aspect

---

### Example 3: Modpack Update Changelog

**Goal:** Document aspect changes in a modpack update

**Steps:**
1. Export before update: `/exportaspects json`
2. Update modpack
3. Export after update: `/exportaspects json`
4. Use a JSON diff tool to compare
5. Document changes in changelog

---

## Troubleshooting

### "Unknown command" Error

**Problem:** Command not recognized

**Solutions:**
- ✅ Check mod is installed (`thaumicjade-*.jar` in mods folder)
- ✅ Restart Minecraft/server after installing
- ✅ Check logs for load errors
- ✅ Verify Thaumcraft is installed

---

### "You do not have permission" Error

**Problem:** Insufficient permissions

**Solutions:**
- **Single Player:** Enable cheats when creating world
- **Server:** Get OP status from admin
- **Server Admin:** `/op <username>`

---

### Export Takes Too Long

**Problem:** Export seems stuck

**Solutions:**
- ✅ Wait - large modpacks take time
- ✅ Check log file for progress
- ✅ Ensure enough disk space
- ✅ Don't spam the command - one export at a time

---

### File Not Created

**Problem:** No export file generated

**Solutions:**
1. Check the full error message in chat
2. Check `logs/latest.log` for details
3. Verify export directory is writable
4. Check disk space available
5. Try different export path in config

---

### Incomplete Data

**Problem:** Some items missing

**Explanation:** Only items WITH aspects are exported. This is intentional.

**To verify:**
- Items without aspects are not shown
- Check NEI/JEI to verify item has aspects
- Some items don't have aspects in your modpack

---

### CSV Encoding Issues

**Problem:** Special characters look wrong

**Solutions:**
- Open CSV in Notepad++
- Save with UTF-8 encoding
- Or use a proper CSV editor

---

## Technical Details

### Threading

The export runs in a separate thread:
- Thread name: `ThaumicJade-AspectExport`
- Allows game to continue
- Thread-safe implementation
- Proper error handling

### Error Handling

Errors are handled at multiple levels:
1. **Command level:** Invalid format rejected
2. **Item level:** Problem items skipped
3. **Metadata level:** Invalid metadata skipped
4. **File level:** IOException caught and reported

### Character Escaping

**JSON:**
- Backslashes: `\` → `\\`
- Quotes: `"` → `\"`
- Newlines: escaped properly

**CSV:**
- Commas: wrapped in quotes
- Quotes: doubled (`"` → `""`)
- Newlines: wrapped in quotes

### Filename Format

Pattern: `thaumcraft_aspects_YYYY-MM-DD_HH-mm-ss.[ext]`

Example: `thaumcraft_aspects_2026-08-17_20-30-45.json`

**Features:**
- Sortable by name
- Includes date and time
- No conflicts (timestamped)
- Clear naming

---

## Integration Examples

### Python Script

```python
import json

# Load exported data
with open('thaumcraft_aspects_2026-08-17_20-30-45.json', 'r') as f:
    data = json.load(f)

# Find items with most aspects
for item in sorted(data['items'], key=lambda x: len(x['aspects']), reverse=True)[:10]:
    print(f"{item['displayName']}: {len(item['aspects'])} aspects")

# Find items with specific aspect
praecantatio_items = [
    item for item in data['items']
    if 'praecantatio' in item['aspects']
]
print(f"Found {len(praecantatio_items)} items with praecantatio")
```

---

### JavaScript (Web)

```javascript
// Load exported data
fetch('thaumcraft_aspects_2026-08-17_20-30-45.json')
  .then(response => response.json())
  .then(data => {
    // Create searchable table
    const items = data.items;
    
    // Search function
    function search(query) {
      return items.filter(item =>
        item.displayName.toLowerCase().includes(query.toLowerCase())
      );
    }
    
    // Display aspects for item
    function showAspects(itemName) {
      const item = items.find(i => i.displayName === itemName);
      console.log(item.aspects);
    }
  });
```

---

### SQL Import

```sql
-- Create table
CREATE TABLE thaumcraft_aspects (
    mod_id VARCHAR(100),
    item_name VARCHAR(100),
    display_name VARCHAR(200),
    metadata INT,
    aspect_tag VARCHAR(50),
    aspect_amount INT
);

-- Import CSV
LOAD DATA INFILE 'thaumcraft_aspects_2026-08-17_20-30-45.csv'
INTO TABLE thaumcraft_aspects
FIELDS TERMINATED BY ','
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS;

-- Query examples
SELECT display_name, SUM(aspect_amount) as total_aspects
FROM thaumcraft_aspects
GROUP BY display_name
ORDER BY total_aspects DESC
LIMIT 10;

SELECT display_name, aspect_amount
FROM thaumcraft_aspects
WHERE aspect_tag = 'praecantatio'
ORDER BY aspect_amount DESC;
```

---

## Changelog

### Version 1.0.0 (2026-08-17)

**Added:**
- `/exportaspects` command
- JSON export format
- CSV export format
- Async processing
- Metadata variant support
- Configuration option for export path
- Comprehensive error handling
- Chat feedback
- Detailed logging

---

## FAQ

### Q: Does this work with custom mods?
**A:** Yes! It works with any mod that registers items and uses Thaumcraft's aspect system.

### Q: Can I automate exports?
**A:** Yes, use server console or command blocks (if permissions allow).

### Q: What if Thaumcraft is not installed?
**A:** The command will fail gracefully. Thaumcraft is required.

### Q: Can I export from a server?
**A:** Yes! The file is saved on the server, not client.

### Q: How do I get the file from a server?
**A:** Ask the server admin, or use FTP/file access.

### Q: Does this affect game performance?
**A:** Minimal impact. Export runs in background thread.

### Q: Can I run multiple exports at once?
**A:** Not recommended. Wait for current export to finish.

### Q: Is the data always accurate?
**A:** Yes, it reads directly from the game's aspect registry.

### Q: What about modpack-specific aspect changes?
**A:** Fully supported! Exports whatever is currently loaded.

### Q: Can I edit the exported file?
**A:** Yes, but ThaumicJade only reads from game data, not exported files.

---

## Credits

**Feature Created:** 2026-08-17
**Mod:** ThaumicJade
**Developer:** xXseesXx
**AI Assistant:** Claude (Anthropic)

---

## Support

### Getting Help
1. Check this documentation
2. Check `logs/latest.log` for errors
3. Report issues on GitHub
4. Ask in modpack Discord

### Reporting Issues
Include:
- Minecraft version
- ThaumicJade version
- Thaumcraft version
- Modpack name (if applicable)
- Full error message
- Log excerpt

---

**Happy Exporting! 📊✨**

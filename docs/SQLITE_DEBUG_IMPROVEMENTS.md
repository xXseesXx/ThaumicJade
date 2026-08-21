# SQLite Export Error Debugging Improvements

## Issue
When running `/exportaspects sqlite` on GTNH modpack, getting error:
```
Failed to write SQLite database
```

The error message doesn't provide enough detail to diagnose the problem.

## Improvements Added

### 1. Detailed SQL Error Logging
Added comprehensive error information:
```java
catch (SQLException e) {
    ThaumicJade.LOG.error("SQL error during export: " + e.getMessage(), e);
    ThaumicJade.LOG.error("SQL State: " + e.getSQLState());
    ThaumicJade.LOG.error("Error Code: " + e.getErrorCode());
    // ...
}
```

This shows:
- **Error message**: What went wrong
- **SQL State**: Standard SQL error code
- **Error code**: SQLite-specific error number
- **Stack trace**: Where the error occurred

### 2. Progress Logging
Added step-by-step logging to identify which operation fails:
```
[ThaumicJade] Creating SQLite database at: <path>
[ThaumicJade] Database connection established
[ThaumicJade] Creating database schema...
[ThaumicJade] Schema created successfully
[ThaumicJade] Inserting metadata...
[ThaumicJade] Metadata inserted
[ThaumicJade] Inserting 1234 items and their aspects...
[ThaumicJade] Inserted 500 items so far...
[ThaumicJade] Inserted 1000 items so far...
[ThaumicJade] Successfully inserted 1234 items with 5678 total aspects
[ThaumicJade] Committing transaction...
[ThaumicJade] SQLite database created successfully
```

### 3. Individual Item Error Tracking
If a specific item causes a problem, it's now logged:
```java
catch (SQLException e) {
    ThaumicJade.LOG.error(
        "Failed to insert item: " + item.displayName + 
        " (" + item.modId + ":" + item.itemName + ")", e);
    throw e;
}
```

### 4. Progress Updates for Large Exports
For modpacks like GTNH with thousands of items:
```java
if (itemCount % 500 == 0) {
    ThaumicJade.LOG.info("Inserted " + itemCount + " items so far...");
}
```

### 5. Fixed Java Compatibility
Changed `var` to explicit `ResultSet` type for Java 8 compatibility:
```java
// Before (Java 10+ only):
var rs = itemStmt.getGeneratedKeys();

// After (Java 8 compatible):
ResultSet rs = itemStmt.getGeneratedKeys();
```

## How to Debug

### Step 1: Run the Export
```
/exportaspects sqlite
```

### Step 2: Check the Log
Open `logs/latest.log` or `logs/fml-client-latest.log`

Look for lines starting with `[ThaumicJade]`

### Step 3: Identify the Failure Point

**If it fails at "Database connection established":**
- Issue with file permissions
- Disk full
- Invalid file path

**If it fails at "Creating database schema":**
- SQL syntax issue (unlikely)
- Database corruption

**If it fails at "Inserting items":**
- Problem with specific item data
- Check which item was being inserted
- Look for: "Failed to insert item: [item name]"

**If it fails at "Committing transaction":**
- Disk space issue
- File system limitation

### Step 4: Common Issues

**Issue: "disk I/O error"**
- **Cause:** Disk full or write permission denied
- **Fix:** Free up disk space or check folder permissions

**Issue: "database is locked"**
- **Cause:** Another process has the .db file open
- **Fix:** Close DB Browser or other SQLite tools

**Issue: "Failed to insert item: [specific item]"**
- **Cause:** Item has malformed display name or invalid characters
- **Fix:** This will show which exact item causes the problem

**Issue: "Out of memory"**
- **Cause:** Too many items for available RAM
- **Fix:** Increase JVM memory (`-Xmx` setting)

## Expected Log Output (Success)

```
[21:58:53] [Server thread/INFO] [ThaumicJade]: Beginning aspect database export in format: sqlite
[21:58:53] [Server thread/INFO] [ThaumicJade]: Scanned 5432 items, found 1234 with aspects
[21:58:53] [Server thread/INFO] [ThaumicJade]: Creating SQLite database at: C:\...\thaumcraft_aspects_2026-08-17_21-58-53.db
[21:58:53] [Server thread/INFO] [ThaumicJade]: Database connection established
[21:58:53] [Server thread/INFO] [ThaumicJade]: Creating database schema...
[21:58:53] [Server thread/INFO] [ThaumicJade]: Schema created successfully
[21:58:53] [Server thread/INFO] [ThaumicJade]: Inserting metadata...
[21:58:53] [Server thread/INFO] [ThaumicJade]: Metadata inserted
[21:58:53] [Server thread/INFO] [ThaumicJade]: Inserting 1234 items and their aspects...
[21:58:54] [Server thread/INFO] [ThaumicJade]: Inserted 500 items so far...
[21:58:55] [Server thread/INFO] [ThaumicJade]: Inserted 1000 items so far...
[21:58:56] [Server thread/INFO] [ThaumicJade]: Successfully inserted 1234 items with 5678 total aspects
[21:58:56] [Server thread/INFO] [ThaumicJade]: Committing transaction...
[21:58:56] [Server thread/INFO] [ThaumicJade]: SQLite database created successfully with 1234 items
[21:58:56] [Server thread/INFO] [ThaumicJade]: Export completed. File written to: C:\...\thaumcraft_aspects_2026-08-17_21-58-53.db
```

## Next Steps

1. **Install the new jar** with improved logging
2. **Run the export** in your GTNH instance
3. **Check the log file** for detailed error information
4. **Report back** with:
   - Which step failed
   - The SQL error message
   - The SQL State and Error Code
   - Which item failed (if applicable)

This information will help diagnose the exact issue!

---

**Build Status:** ✅ BUILD SUCCESSFUL in 6s  
**Date:** 2026-08-17 21:58  
**Status:** Ready for testing with improved diagnostics

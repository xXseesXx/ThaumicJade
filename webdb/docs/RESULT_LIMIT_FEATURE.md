# 1000+ Results Display Feature

## What It Does

When your search matches more than 1000 items, the application will:
- Display the first 1000 results
- Show "**Found 1000+ items**" instead of the exact count
- Avoid overwhelming your browser with too many results

## Examples

### Example 1: Less than 1000 results
**Search:** `max_aspects=1`
**Display:** "Found 847 items"
**Behavior:** Shows exact count

### Example 2: More than 1000 results
**Search:** No filters (all items)
**Display:** "Found 1000+ items"
**Behavior:** Shows 1000+ indicator

### Example 3: Exactly 1000 results
**Search:** Some specific filter
**Display:** "Found 1000 items"
**Behavior:** Shows exact count (not truncated)

## How It Works

### Backend Logic
```python
# Request 1001 results from database
query += " LIMIT 1001"

# Check if more than 1000 results exist
truncated = len(rows) > 1000

# Only return first 1000 to client
if truncated:
    rows = rows[:1000]

# Return data with truncated flag
return {
    'results': results,     # Array of 1000 items
    'count': 1000,          # Number returned
    'truncated': True       # Flag indicating more exist
}
```

### Frontend Logic
```javascript
// Display count based on truncated flag
const countText = truncated ? '1000+' : count;
resultsCount.textContent = `Found ${countText} items`;
```

## Why This Helps

1. **Performance**: Rendering 10,000+ items in the browser would be slow
2. **Usability**: Scrolling through thousands of results is not practical
3. **Clarity**: Users know when they should refine their search
4. **Honesty**: Shows "1000+" instead of misleading with "1000" when more exist

## Tips for Users

If you see "**Found 1000+ items**", consider:
- Adding aspect filters to narrow results
- Setting min/max aspect counts
- Filtering by specific mod
- Searching for item names
- Using more specific criteria

## API Response Format

```json
{
  "results": [...],      // Array of up to 1000 items
  "count": 1000,         // Number of items in results array
  "truncated": true      // True if more than 1000 matches exist
}
```

When `truncated: false`, the count is the total number of matches.
When `truncated: true`, there are actually more than 1000 matches.

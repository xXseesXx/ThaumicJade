# Stacked Multi-Column Sorting

## Overview

The stacked sorting feature allows you to create complex, multi-level sort orders. Instead of sorting by just one field, you can sort by multiple fields in sequence.

## How It Works

### The Stack Concept

Think of sort options as a stack:
- The **most recent** selection is at the **top** (highest priority)
- Previous selections act as **tie-breakers** for equal values
- Up to **3 sort levels** are supported

### Example Workflow

1. **First:** Select "Item Name" → Items sorted A-Z
2. **Then:** Select "Number of Aspects" → Items sorted by aspect count, items with same count sorted A-Z
3. **Finally:** Select "Total Amount" → Items sorted by total amount, same amount by aspect count, same count by name

## Visual Example

Let's say you want to find items sorted by:
1. Most aspects first (descending)
2. Within same aspect count, highest total amount first (descending)
3. Within same amount, alphabetically (ascending)

**Steps:**
1. Select "Number of Aspects" sort
2. Toggle to descending (↑ button)
3. Select "Total Aspect Amount" sort
4. Keep descending
5. Select "Item Name" sort
6. Toggle to ascending (↓ button)

**Result Display:**
```
Sort order: 1. Total Amount ↓ → 2. Number of Aspects ↓ → 3. Item Name ↑
```

**Sample Results:**
```
5 aspects, 15 total - Diamond Pickaxe
5 aspects, 15 total - Diamond Sword
5 aspects, 12 total - Iron Pickaxe
4 aspects, 10 total - Gold Ingot
4 aspects, 10 total - Redstone
3 aspects, 8 total - Coal
```

Notice how:
- Items are primarily sorted by total amount (15, 12, 10, 8)
- Items with same amount (15, 15) are then sorted by aspect count
- Items with same count (4, 4) and amount (10, 10) are sorted alphabetically

## UI Elements

### Sort Stack Display
Located below the "Sort By" dropdown, shows your current sort order:
```
Sort order: 1. Number of Aspects ↓ → 2. Item Name ↑
```

### How to Read It
- **Numbers (1, 2, 3):** Priority order (1 = highest)
- **Arrows (↑/↓):** Sort direction
  - ↑ = Descending (highest first)
  - ↓ = Ascending (lowest first)
- **→ Symbol:** "then sort by"

## Practical Examples

### Example 1: Find Items with Most Aspects, Alphabetically
**Goal:** Show items with many aspects, A-Z within each count

**Steps:**
1. Select "Number of Aspects" → Descending
2. Select "Item Name" → Ascending

**Result:** Items with 7 aspects (A-Z), then 6 aspects (A-Z), then 5 aspects (A-Z)...

### Example 2: Find Valuable Items by Total Amount
**Goal:** Show items with highest total aspect points, organized by aspect count

**Steps:**
1. Select "Total Aspect Amount" → Descending
2. Select "Number of Aspects" → Descending
3. Select "Item Name" → Ascending

**Result:** Highest total amount first, if tied then most aspects, if still tied then A-Z

### Example 3: Browse by Complexity
**Goal:** Start with simple items (few aspects), showing least powerful first

**Steps:**
1. Select "Number of Aspects" → Ascending
2. Select "Total Aspect Amount" → Ascending
3. Select "Item Name" → Ascending

**Result:** 1-aspect items sorted by amount (low to high), then names A-Z

## Tips

1. **Start with most important sort** - The last thing you select becomes #1 priority
2. **Clear and restart** - Use "Clear Filters" to reset your sort stack
3. **Watch the display** - The sort stack indicator shows exactly what will happen
4. **Experiment** - Try different combinations to find what works for you
5. **Limit: 3 levels** - Only the 3 most recent sort selections are kept

## Technical Details

### API Usage

Send a `sort_stack` parameter with your search:

```javascript
// Example sort stack
const sortStack = [
  {
    "field": "total_aspects",
    "direction": "DESC",
    "displayName": "Number of Aspects"
  },
  {
    "field": "total_amount", 
    "direction": "DESC",
    "displayName": "Total Aspect Amount"
  },
  {
    "field": "name",
    "direction": "ASC",
    "displayName": "Item Name"
  }
];

// Send as JSON
fetch(`/api/search?sort_stack=${encodeURIComponent(JSON.stringify(sortStack))}`);
```

### SQL Translation

The backend converts your sort stack into SQL ORDER BY clauses:

```sql
ORDER BY 
  aspect_count DESC,      -- Priority 1
  total_amount DESC,      -- Priority 2 (tie-breaker)
  display_name ASC        -- Priority 3 (final tie-breaker)
```

### Field Names

| UI Name | Field Value | SQL Column |
|---------|-------------|------------|
| Item Name | `name` | `i.display_name` |
| Number of Aspects | `total_aspects` | `aspect_count` |
| Total Aspect Amount | `total_amount` | `total_amount` |

## Comparison: Single vs Stacked

### Single Sort (Old Behavior)
```
Sort by: Number of Aspects (DESC)
Result: 5, 5, 5, 4, 4, 3, 3, 3, 2, 2, 1
```
Items with same count appear in database order (unpredictable)

### Stacked Sort (New Behavior)
```
Sort by: Number of Aspects (DESC) → Item Name (ASC)
Result: 
  5 - Apple
  5 - Banana  
  5 - Cherry
  4 - Diamond
  4 - Emerald
  3 - Gold
  3 - Iron
  3 - Silver
```
Items with same count appear alphabetically (predictable, organized)


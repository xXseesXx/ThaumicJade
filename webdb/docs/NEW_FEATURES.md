# New Features Summary - Version 1.1

## What's New?

### 1. Reverse Sort Button ⬆️⬇️

**Location:** Next to the "Sort By" dropdown

**What it does:**
- Toggle between ascending (↓) and descending (↑) order
- Visual feedback: Button turns purple when in descending mode
- Works with all sort options: Name, Number of Aspects, Total Amount

**How to use:**
- Click the sort order button to toggle
- Current state is always visible (Ascending/Descending with arrow)

---

### 2. Smart Default for Aspect Count Sorting

**What changed:**
- When you select "Number of Aspects" as sort option, it automatically switches to **descending** order
- This means items with MORE aspects appear first (which is usually what you want)
- Other sort options (Name, Total Amount) stay in ascending order by default

**Why this helps:**
- Most common use case: "Show me items with the most aspects"
- No need to manually toggle the sort order every time
- Still fully controllable - you can toggle back to ascending if needed

---

### 3. Clickable Aspect Areas

**What changed:**
- Before: Had to click the tiny checkbox to select an aspect
- Now: Click **anywhere** on the aspect name area to toggle selection

**Benefits:**
- Much easier and faster to select multiple aspects
- Better mobile experience (larger touch targets)
- More intuitive user interface

**Example:**
```
┌─────────────────────┐
│ ☐ terra            │  ← Click anywhere in this box
└─────────────────────┘
```

---

## Technical Details

### API Changes

The `/api/search` endpoint now accepts a `reverse` parameter:

```
# Ascending order (default)
/api/search?sort_by=name&reverse=false

# Descending order
/api/search?sort_by=name&reverse=true

# Smart default for aspect count (UI auto-sets reverse=true)
/api/search?sort_by=total_aspects
```

### Backward Compatibility

✓ All existing queries still work
✓ No breaking changes
✓ Default behavior preserved (ascending for name and total_amount)
✓ Only new feature is the smart default for total_aspects in the UI

---

## Testing

To test the new features:

1. **Test Reverse Sort:**
   - Search for items (e.g., max_aspects=1)
   - Try each sort option
   - Toggle the sort order button
   - Observe the order changes

2. **Test Smart Default:**
   - Change sort to "Number of Aspects"
   - Notice it automatically switches to descending
   - Results show items with most aspects first

3. **Test Clickable Aspects:**
   - Click on aspect names (not just checkboxes)
   - Verify they toggle on/off
   - Select multiple aspects this way

---

## User Experience Improvements

| Feature | Before | After |
|---------|--------|-------|
| Sort order control | Fixed/hardcoded | Fully controllable with toggle button |
| Aspect count default | Ascending | Descending (more intuitive) |
| Aspect selection | Click tiny checkbox | Click anywhere on aspect name |
| Visual feedback | None for sort order | Button highlights + arrows |


# In-Game Testing Checklist

## Build Information
- **Build Date:** August 17, 2026
- **Jar File:** `thaumicjade-master-packages-master+33f0cf7609-dirty.jar` (34,892 bytes)
- **Build Status:** ✅ SUCCESSFUL
- **Location:** `build/libs/`

---

## Pre-Testing Setup

### 1. Install the Mod
- [ ] Copy jar to `.minecraft/mods/` folder
- [ ] Ensure Thaumcraft 4 is installed
- [ ] Ensure NEI is installed
- [ ] Start Minecraft 1.7.10

### 2. Enable Thaumcraft Tooltips
- [ ] In-game, press the configured keybind (or edit config)
- [ ] Verify tooltips are enabled
- [ ] Check console for: "Thaumcraft tooltips enabled"

### 3. Configure Keybinding
- [ ] Open Options → Controls
- [ ] Find "ThaumicJade" category
- [ ] Bind "Cycle Aspect Sort Mode" to a key (suggest `]` or `[`)
- [ ] Bind "Toggle Thaumcraft Tooltips" if desired

---

## Core Feature Testing

### Test 1: Grid Layout (6 Items)
**Expected:** 6 items displayed in 3x2 grid

**Steps:**
1. [ ] Open NEI
2. [ ] Find any Thaumcraft item (e.g., dirt, wood, stone)
3. [ ] Press **R** (Recipe/Usage)
4. [ ] Look for "Aspect Origins" tab
5. [ ] Click to open Aspect Origins page

**Verify:**
- [ ] 6 items visible on screen
- [ ] Items arranged in 3 columns, 2 rows
- [ ] Items evenly spaced
- [ ] No overlapping elements
- [ ] All items have icons above them

**Visual Check:**
```
Expected Layout:
  [Icon] [Icon] [Icon]
  [Item] [Item] [Item]
  
  [Icon] [Icon] [Icon]
  [Item] [Item] [Item]
```

---

### Test 2: Aspect Icon Rendering
**Expected:** Colorful graphical aspect icons above items

**Steps:**
1. [ ] Open Aspect Origins page
2. [ ] Look above each item

**Verify:**
- [ ] Icons are 16x16 pixels
- [ ] Icons show correct aspect colors
- [ ] Icons have numbers showing amounts
- [ ] Icons don't overlap with items
- [ ] Icons render smoothly (no flickering)

**Try Different Aspects:**
- [ ] Primal aspects (Aer, Terra, Ignis, Aqua, Ordo, Perditio)
- [ ] Compound aspects (Victus, Mortuus, Metallum, etc.)
- [ ] Rare aspects (Alienis, Praecantatio, etc.)

---

### Test 3: Sort Mode Indicator
**Expected:** Button in top-right showing "T"

**Steps:**
1. [ ] Open Aspect Origins page
2. [ ] Look at top-right corner

**Verify:**
- [ ] Small button visible at coordinates (145, 3)
- [ ] Shows letter "T" (default BY_ASPECT_TYPE mode)
- [ ] Button has dark background
- [ ] Text is white and readable

---

### Test 4: Sort Mode Cycling
**Expected:** Sort mode changes, items reorder

**Steps:**
1. [ ] Open Aspect Origins page (default: T mode)
2. [ ] Press your configured keybind
3. [ ] Observe items reorder
4. [ ] Note indicator changes to "#"
5. [ ] Press keybind again → "A"
6. [ ] Press keybind again → "R"
7. [ ] Press keybind again → "T" (cycled back)

**Verify Each Mode:**

**Mode T (BY_ASPECT_TYPE):**
- [ ] Items grouped by aspect type
- [ ] Within each aspect, highest amounts first
- [ ] Button shows "T"

**Mode # (BY_AMOUNT):**
- [ ] All items sorted by amount
- [ ] Highest amounts first
- [ ] Different aspects mixed together
- [ ] Button shows "#"

**Mode A (BY_ITEM_NAME):**
- [ ] Items in alphabetical order
- [ ] Sorted by display name
- [ ] Button shows "A"

**Mode R (BY_RARITY):**
- [ ] Items with rarest aspects first
- [ ] Common items (like dirt) appear later
- [ ] Button shows "R"

---

### Test 5: Tooltips - Sort Button
**Expected:** Tooltip appears on hover

**Steps:**
1. [ ] Open Aspect Origins page
2. [ ] Move mouse over sort button (top-right)
3. [ ] Wait ~0.5 seconds

**Verify:**
- [ ] Tooltip appears
- [ ] Shows "Cycle Sort Mode" (yellow text)
- [ ] Shows "Current: [mode name]" (gray text)
- [ ] Shows "Press keybind to cycle" (gray text)
- [ ] Tooltip follows NEI style

---

### Test 6: Tooltips - Aspect Icons
**Expected:** Aspect name and amount shown

**Steps:**
1. [ ] Open Aspect Origins page
2. [ ] Move mouse over any aspect icon
3. [ ] Wait ~0.5 seconds

**Verify:**
- [ ] Tooltip appears
- [ ] Shows aspect name (colored)
- [ ] Shows "Amount: [number]" (gray text)
- [ ] Color matches aspect color
- [ ] Works for all 6 visible icons

---

### Test 7: Page Navigation
**Expected:** Can navigate through multiple pages

**Steps:**
1. [ ] Open Aspect Origins for common aspect (e.g., Terra)
2. [ ] Note page indicator (e.g., "1/50")
3. [ ] Click next page arrow
4. [ ] Verify new 6 items appear
5. [ ] Click previous page arrow

**Verify:**
- [ ] 6 new items per page
- [ ] Aspect icons render on all pages
- [ ] Sort mode persists across pages
- [ ] No lag when changing pages
- [ ] Page counter updates correctly

---

### Test 8: Configuration - Grid Layout
**Expected:** Can switch to 9-item layout

**Steps:**
1. [ ] Close Minecraft
2. [ ] Open `config/ThaumicJade.cfg`
3. [ ] Change `aspectGridLayout=6` to `aspectGridLayout=9`
4. [ ] Save file
5. [ ] Restart Minecraft
6. [ ] Open Aspect Origins page

**Verify:**
- [ ] 9 items visible (3x3 grid)
- [ ] Items arranged in 3 columns, 3 rows
- [ ] All icons render correctly
- [ ] No overlapping
- [ ] Spacing looks good (might be tighter)

**Visual Check:**
```
Expected 9-item Layout:
  [Icon] [Icon] [Icon]
  [Item] [Item] [Item]
  
  [Icon] [Icon] [Icon]
  [Item] [Item] [Item]
  
  [Icon] [Icon] [Icon]
  [Item] [Item] [Item]
```

---

### Test 9: Configuration - Sort Mode Persistence
**Expected:** Sort mode remembered across sessions

**Steps:**
1. [ ] Open Aspect Origins page
2. [ ] Cycle to "# (BY_AMOUNT)" mode
3. [ ] Close Minecraft completely
4. [ ] Restart Minecraft
5. [ ] Open Aspect Origins page again

**Verify:**
- [ ] Sort mode still shows "#"
- [ ] Items still sorted by amount
- [ ] Config file shows `aspectSortMode=BY_AMOUNT`
- [ ] Setting persists across restarts

---

## Performance Testing

### Test 10: Large Modpack Performance
**Required:** Modpack with 100+ mods

**Steps:**
1. [ ] Open Aspect Origins for common aspect (Terra, Ignis, etc.)
2. [ ] Note number of pages (e.g., 50+ pages)
3. [ ] Navigate through several pages quickly
4. [ ] Cycle through sort modes
5. [ ] Monitor F3 debug screen

**Verify:**
- [ ] No lag when opening page
- [ ] Smooth page transitions
- [ ] No frame drops when cycling sort
- [ ] Console shows cache build time < 500ms
- [ ] Rendering smooth (60 FPS maintained)

**Check Console:**
- [ ] Look for: "Building aspect to items cache for NEI..."
- [ ] Should show: "Built cache for X aspects" (fast)
- [ ] No error messages or stack traces

---

### Test 11: Memory Usage
**Steps:**
1. [ ] Open Aspect Origins page
2. [ ] Press F3 to view debug info
3. [ ] Note memory usage
4. [ ] Navigate through 10+ pages
5. [ ] Check memory again

**Verify:**
- [ ] No memory leaks (usage stays stable)
- [ ] Garbage collection not excessive
- [ ] Java heap usage reasonable

---

## Edge Case Testing

### Test 12: Single Item with Multiple Aspects
**Steps:**
1. [ ] Find item with 3+ aspects (e.g., Thaumcraft research notes)
2. [ ] Press R to view recipes
3. [ ] Open Aspect Origins

**Verify:**
- [ ] All aspects shown for the item
- [ ] Each aspect icon renders correctly
- [ ] Amounts shown correctly
- [ ] Can navigate if more than 6 aspects

---

### Test 13: Items with Same Aspect Amount
**Steps:**
1. [ ] Find items with identical aspect amounts
2. [ ] Open Aspect Origins
3. [ ] Switch to # (BY_AMOUNT) mode

**Verify:**
- [ ] Items with same amount grouped together
- [ ] Stable sort order (doesn't randomly shuffle)
- [ ] Secondary sort by aspect name works

---

### Test 14: Fallback Rendering
**Optional - Only if UtilsFX unavailable**

**Steps:**
1. [ ] (This tests if Thaumcraft's UtilsFX fails)
2. [ ] Icons should still appear via fallback
3. [ ] Color tinting applied
4. [ ] Amount numbers visible

---

### Test 15: Config Validation
**Expected:** Invalid values handled gracefully

**Steps:**
1. [ ] Edit config: `aspectGridLayout=7` (invalid)
2. [ ] Restart Minecraft
3. [ ] Check console

**Verify:**
- [ ] Warning logged: "Invalid grid layout '7', using default: 6"
- [ ] Falls back to 6-item layout
- [ ] No crash

**Steps:**
1. [ ] Edit config: `aspectSortMode=INVALID` (invalid)
2. [ ] Restart Minecraft
3. [ ] Check console

**Verify:**
- [ ] Warning logged: "Invalid sort mode 'INVALID', using default: BY_ASPECT_TYPE"
- [ ] Falls back to BY_ASPECT_TYPE
- [ ] No crash

---

## Compatibility Testing

### Test 16: With Other Mods
**Test with common mods:**
- [ ] Tinker's Construct (adds items with aspects)
- [ ] Botania (adds items with aspects)
- [ ] GregTech (many items with aspects)
- [ ] Any mod that adds aspects to items

**Verify:**
- [ ] All items appear in Aspect Origins
- [ ] Icons render for custom aspects
- [ ] Sorting works correctly
- [ ] No conflicts or crashes

---

### Test 17: NEI Integration
**Steps:**
1. [ ] Search for item in NEI search bar
2. [ ] Open Aspect Origins
3. [ ] Verify filtering works with NEI search

**Verify:**
- [ ] NEI search doesn't conflict
- [ ] Recipe handler registered correctly
- [ ] Transfer rects work (if applicable)
- [ ] No NEI errors in console

---

## Regression Testing

### Test 18: Original Functionality Still Works
**Steps:**
1. [ ] Verify tooltip system still works
2. [ ] Press tooltip keybind
3. [ ] Check aspects show on items

**Verify:**
- [ ] Original tooltip feature intact
- [ ] No features broken by changes
- [ ] Cache still clears properly

---

## Bug Discovery

### Common Issues to Watch For:

**Visual Issues:**
- [ ] Icons overlapping with items
- [ ] Icons cut off at screen edges
- [ ] Wrong colors on icons
- [ ] Flickering or z-fighting
- [ ] Text rendering issues

**Functional Issues:**
- [ ] Sort mode not changing
- [ ] Keybind not working
- [ ] Config not loading
- [ ] Tooltips not appearing
- [ ] Wrong item counts

**Performance Issues:**
- [ ] Lag when opening page
- [ ] Stuttering when cycling sort
- [ ] Memory leaks
- [ ] Long cache build times
- [ ] Frame rate drops

**Crash Conditions:**
- [ ] Opening with no aspects
- [ ] Cycling sort too fast
- [ ] Invalid config values
- [ ] Missing dependencies

---

## Test Results Template

```markdown
## Test Session Results

**Date:** ___________
**Minecraft Version:** 1.7.10
**Forge Version:** ___________
**Thaumcraft Version:** ___________
**NEI Version:** ___________
**Modpack:** ___________

### Tests Passed: ___ / 18

### Issues Found:
1. 
2. 
3. 

### Performance Notes:
- Cache build time: ___ms
- Average FPS: ___
- Memory usage: ___MB

### Screenshots:
- [ ] Grid layout (6 items)
- [ ] Grid layout (9 items)
- [ ] Each sort mode (T, #, A, R)
- [ ] Tooltips
- [ ] Large modpack test

### Overall Assessment:
☐ Ready for release
☐ Minor issues (can release with notes)
☐ Major issues (needs fixes)

### Notes:
```

---

## Post-Testing

### If All Tests Pass:
1. ✅ Mark as production-ready
2. 📸 Take screenshots for documentation
3. 📝 Update README with new features
4. 🚀 Prepare for release

### If Issues Found:
1. 🐛 Document each issue clearly
2. 🔍 Reproduce consistently
3. 🛠️ Prioritize fixes (critical/major/minor)
4. 🔄 Fix and re-test

---

**Happy Testing!** 🎮

Remember: The goal is to break it and find issues BEFORE users do!

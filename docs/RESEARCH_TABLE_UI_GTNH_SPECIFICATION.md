# Thaumcraft 4 Research Table UI - GTNH Specification

## Overview

This specification documents the GTNH (GregTech New Horizons) version of the Thaumcraft 4 research table UI, based on actual screenshot analysis. The core hexagon minigame is identical to vanilla TC4, but the UI layout is significantly different.

---

## UI Layout - GTNH Version

### Window Dimensions
- **Estimated Total Size**: ~1400×820 pixels (full screen UI)
- **Usable Area**: Full screen with dark wood texture background
- **Layout**: Three-column design (Left palette | Center grid | Right palette)

### Three Main Regions

```
┌──────────────────────────────────────────────────────────────────┐
│  [Primal Aspects]     [Scribe][?]  [RESEARCH SHEET]  [Notes][Notes]  [Aspect Palette]   │
│      (4 aspects)                                                         (Right side)     │
│                                                                                           │
│  ┌──────────────┐              ┌──────────────────────┐          ┌──────────────┐      │
│  │   LEFT       │              │    PARCHMENT         │          │    RIGHT     │      │
│  │   ASPECT     │              │    HEXAGON GRID      │          │    ASPECT    │      │
│  │   PALETTE    │              │                      │          │    PALETTE   │      │
│  │   (~8×8)     │              │   (Large central     │          │    (~8×8)    │      │
│  │              │              │    puzzle area)      │          │              │      │
│  │   Scrollable │              │                      │          │   Scrollable │      │
│  │              │              │                      │          │              │      │
│  └──────────────┘              └──────────────────────┘          └──────────────┘      │
│                                                                                           │
│                       [Inventory Slots - 9 slots]                                       │
└──────────────────────────────────────────────────────────────────┘
```

---

## Key Differences from Vanilla TC4

### Layout Changes

1. **Dual Aspect Palettes**:
   - **Left Panel**: ~8 columns × 8+ rows of aspects
   - **Right Panel**: ~8 columns × 8+ rows of aspects
   - Both panels are scrollable (more than 64 aspects visible)
   - Aspects displayed with large icons and numeric counters

2. **No Bottom Combination Area**:
   - No visible "select slot 1 + select slot 2 = combine" UI
   - Aspect combination likely done differently (shift-click or right-click)

3. **Top Bar Items**:
   - **Left side**: 4 primal aspects (Air, Entropy, Water, Earth) with large counters
   - **Center-left**: Scribe tools icon (ink/quill) with counter (78)
   - **Center**: Question mark button (Help/Info)
   - **Center-right**: Two note/paper items (research notes)
   - **Right side**: Another set of 4 aspects (Fire, Order, Life/Plant, Crystal)

4. **Larger Central Grid**:
   - Parchment sheet is much larger
   - More hexagons visible at once
   - Better readability

5. **No Copy Button Visible**:
   - Research duplication feature likely removed or moved

---

## Detailed Component Analysis

### Top Bar (40-50px tall)

**Left Section - Primal Aspects:**
```
Position: Top-left corner
Layout: Horizontal row
Items:
  1. Air (Aer) - White/light blue icon - Count: 247
  2. Entropy (Perditio) - Green spiral - Count: 196  
  3. Water (Aqua) - Blue wave - Count: 124
  4. Earth (Terra) - Gray/brown cube - Count: 129
```

**Center-Left - Tools:**
```
  5. Scribe Tools (Quill) - Icon - Count: 78
  6. Help Button (?) - Purple/blue button with question mark
```

**Center-Right - Research Notes:**
```
  7. Research Note #1 - Folded paper icon
  8. Research Note #2 - Scroll/paper icon
```

**Right Section - More Aspects:**
```
  9. Fire (Ignis) - Orange flame - Count: 173
  10. Order (Ordo) - Orange/red lattice - Count: 145
  11. Life/Plant (Herba?) - Green spiral - Count: 126
  12. Crystal (Vitrum?) - Light blue crystal - Count: 169
```

### Left Aspect Palette Panel

**Position**: Left side of screen, below top bar
**Dimensions**: ~300-320px wide × ~650px tall
**Background**: Dark wood texture

**Grid Layout**:
- **Columns**: 4 aspects wide
- **Rows**: 8+ visible rows (scrollable)
- **Cell Size**: ~70-80px per aspect
- **Total Aspects Visible**: ~32 at once

**Aspect Display**:
- Large aspect icon (48-64px)
- Numeric counter in bottom-right corner
- White text with drop shadow
- No border when not selected

**Visible Aspects** (from screenshot, top-to-bottom, left-to-right):
```
Row 1: Gelum(172), Infernus(125), Metallum(557), Saxum(101)
Row 2: Alienis(101), Fames(112), Mortuus(105), Herba(103)
Row 3: Bestia(101), Arbor(106), Aqua(100), Tenebrae(120)
Row 4: Instrumentum(103), Iter(101), Sano(102), Corpus(100)
Row 5: Motus(215), Machina(104), Fabrico(101), Victus(104)
Row 6: Cognitio(146), Lux(101), Messis(101), Perfodio(162)
Row 7: Tempestas(117), Vitreus(101), Auram(112), Praecantatio(251)
Row 8: Tutamen(108), Granum(106)
```

### Right Aspect Palette Panel

**Position**: Right side of screen, below top bar
**Dimensions**: ~300-320px wide × ~650px tall
**Background**: Dark wood texture

**Grid Layout**: Same as left panel
- **Columns**: 4 aspects wide
- **Rows**: 8+ visible rows (scrollable)
- **Cell Size**: ~70-80px per aspect

**Visible Aspects** (from screenshot, top-to-bottom, left-to-right):
```
Row 1: Permutatio(102), Aer(103), Venenum(111), Lucrum(110)
Row 2: Praecantatio(104), Volatus(101), Exanimis(103), Strontio(103)
Row 3: Potentia(144), Vinculum(101), Sano(111), Telum(105)
Row 4: Fames(129), Spiritus(103), Vitium(101), Humanus(102)
Row 5: Mortuus(101), Bestia(126), Auram(101), Cognitio(107)
Row 6: Pannus(101), Gelum(111), [Unknown](101), Terminus(183)
Row 7: Sensus(105), Tenebrae(101), Victus(101), [Unknown](101)
Row 8: Tutamen(101), Infernus(101), Telum(120)
```

### Central Research Sheet

**Position**: Center of screen
**Dimensions**: ~620px wide × ~580px tall
**Background**: Parchment texture with torn/weathered edges

**Hexagon Grid**:
- **Visible Area**: Approximately 11×11 hexagon grid
- **Hex Size**: Appears to be ~40-45px per hex (larger than vanilla's 18px)
- **Background**: All empty hexagons visible as light brown outlines
- **Center**: Estimated at x=700, y=400 (absolute screen coordinates)

**Goal Hexagons** (visible in screenshot):
- Top-center: Blue/gear aspect
- Right side: Blue striped/electric aspect  
- Bottom-left: Blue pickaxe aspect
- Bottom-right: Teal/aqua axe or tool aspect

**Rendering**:
- Empty hexagons: Light brown outlines on parchment
- Goal hexagons: Colored aspect orbs (same animation as vanilla)
- No visible placed aspects in this screenshot
- No visible connections

### Research Note Selector

**Question Mark Button (Top Center)**:
- **Position**: Top bar, center-left area
- **Size**: ~32×32px
- **Icon**: Question mark on purple/blue background
- **Function**: Opens research selection dialog

**When clicked**, this button likely opens a modal/overlay that shows:
- List of all discovered research
- Research categories
- Ability to select which research to load onto the table
- Search/filter functionality

**Note Slots (Top Center-Right)**:
- Two note/paper icons
- These represent research notes currently loaded
- Clicking these may also open the research selector
- Or may show details of current loaded research

---

## Interaction Differences from Vanilla

### Aspect Selection

**No visible combination slots**, so aspect interactions likely work differently:

**Possible Mechanics**:
1. **Direct placement**: Click aspect, then click hex (no drag-and-drop)
2. **Right-click**: Right-click aspect to auto-place on next empty hex
3. **Hotbar**: Use number keys to quick-select aspects
4. **Shift-click**: Shift-click to add to working set

### No Pagination Arrows

Both aspect palettes appear to be **scrollable** (mouse wheel) rather than using pagination buttons.

### Combination System

Without visible combination slots, aspect combination likely uses:
- **Shift-click compound aspects** (RESEARCHER_2 mechanic from vanilla)
- **Right-click two aspects in sequence** to combine
- **Dedicated combination button** elsewhere (not visible)

---

## Hexagonal Grid Specifications (Unchanged)

The core hexagon math remains identical to vanilla TC4:

### Coordinates
- **Axial system** (q, r)
- **Hex Size**: Appears to be ~20-22px radius (vs vanilla's 9px)
- **Scaling factor**: ~2.4× larger than vanilla

### Pixel to Hex Conversion

```javascript
// Adjusted for larger hex size
const HEX_SIZE = 21; // Estimated from screenshot

function pixelToHex(x, y) {
    const q = (2.0/3.0) * x / HEX_SIZE;
    const r = ((-1.0/3.0) * x + (Math.sqrt(3)/3.0) * y) / HEX_SIZE;
    return roundHex(q, r);
}

function hexToPixel(q, r) {
    const x = HEX_SIZE * 1.5 * q;
    const y = HEX_SIZE * Math.sqrt(3) * (r + q / 2.0);
    return {x, y};
}
```

### Connection Logic

**Identical to vanilla**:
- Aspects connect if adjacent
- One must be component of the other
- Recursive pathfinding from goal hexagons
- Lines drawn between connected hexagons

---

## Visual Styling

### Colors & Themes

**Background**:
- Dark wood texture (almost black)
- Adds depth and contrast

**Parchment**:
- Warm tan/beige color
- Weathered edges with tears and stains
- More realistic than vanilla

**Aspect Icons**:
- Larger and more detailed
- Better color saturation
- Clearer symbols

**Text**:
- White with dark outline/shadow
- Larger font size (~14-16pt vs vanilla's ~10pt)
- Better readability

### Hexagon Rendering

**Empty Hexagons**:
- Light brown outline
- Subtle texture from parchment showing through
- Slightly darker than parchment background

**Goal Hexagons**:
- Full-color aspect orb
- Animated (cycling through frames)
- Glow/shadow effect around orb

**Placed Aspects**:
- Aspect icon at 66-100% alpha
- Connected aspects at full brightness
- Unconnected aspects dimmed

**Connection Lines**:
- Cyan/blue color (same as vanilla)
- 3-4px width (slightly thicker due to scale)
- Pulsing animation

---

## Research Note Selector System

### Purpose

The **question mark button** and **note slots** provide access to the **research selection interface**. This allows players to:

1. Choose which research to work on
2. View available incomplete research
3. Load research notes from inventory
4. Switch between multiple research projects

### Expected Behavior

**Click Question Mark Button**:
```
Opens modal dialog with:
  - List of all discovered research (scrollable)
  - Categories (BASICS, THAUMATURGY, ARTIFICE, etc.)
  - Filter: Complete / Incomplete / All
  - Search bar
  - Research preview (requirements, aspects needed)
  - "Load Research" button
```

**Click Note Slot**:
```
If empty:
  - Opens research selector (same as ? button)
  
If occupied:
  - Shows current research details
  - Option to remove/unload
  - Progress indicator
```

### Research Selector Dialog (Proposed)

```
┌────────────────────────────────────────────────────┐
│  Research Selection              [Search: ___]  [X]│
├────────────────────────────────────────────────────┤
│                                                     │
│  Category: [All ▼] [BASICS ▼] [THAUMATURGY ▼]     │
│  Filter: ( ) All  (•) Incomplete  ( ) Complete     │
│                                                     │
│  ┌──────────────────────────────────────────────┐ │
│  │ ☐ THAUMIUM            ⚙ Complexity: 2        │ │
│  │   Aspects: ⚙3 ✨3                            │ │
│  │   Status: Not started                        │ │
│  │                              [Load Research] │ │
│  ├──────────────────────────────────────────────┤ │
│  │ ☑ NITOR               ⚙ Complexity: 1        │ │
│  │   Aspects: 🔥2 💡2                           │ │
│  │   Status: ✓ Complete                         │ │
│  ├──────────────────────────────────────────────┤ │
│  │ ☐ GOLEM ANIMATION     ⚙ Complexity: 3        │ │
│  │   Aspects: 🤖4 🎯3 💪2                       │ │
│  │   Status: 3/9 aspects placed                 │ │
│  │                              [Load Research] │ │
│  └──────────────────────────────────────────────┘ │
│                                                     │
│                    [Close]                          │
└────────────────────────────────────────────────────┘
```

### Implementation Details

**Dialog Dimensions**:
- Width: 600-700px
- Height: 500-600px
- Centered on screen
- Semi-transparent background overlay

**Research List Item**:
- Research name (large, bold)
- Complexity indicator (1-3 stars or number)
- Required aspects with icons
- Status: Not started / In progress (X/Y) / Complete
- Load button (disabled if complete or no note available)

**Filtering**:
- By category (dropdown)
- By completion status (radio buttons)
- By search text (live filtering)

**Sorting**:
- Alphabetical
- By complexity
- By progress
- By category

---

## Coordinate Reference (Estimated)

Based on screenshot analysis:

### Absolute Screen Coordinates

```javascript
const UI = {
    // Window
    totalWidth: 1400,
    totalHeight: 820,
    
    // Top bar
    topBarHeight: 50,
    
    // Left aspect palette
    leftPanel: {
        x: 20,
        y: 50,
        width: 320,
        height: 650,
        columns: 4,
        rows: 8,
        cellWidth: 80,
        cellHeight: 80
    },
    
    // Right aspect palette
    rightPanel: {
        x: 1060,
        y: 50,
        width: 320,
        height: 650,
        columns: 4,
        rows: 8,
        cellWidth: 80,
        cellHeight: 80
    },
    
    // Central research sheet
    researchSheet: {
        x: 360,
        y: 120,
        width: 680,
        height: 580,
        
        // Hexagon grid center
        gridCenterX: 700,
        gridCenterY: 410,
        
        hexSize: 21
    },
    
    // Top bar items
    topBar: {
        primalAspects: {
            x: 20,
            y: 10,
            spacing: 70
        },
        scribeTools: {
            x: 380,
            y: 10
        },
        helpButton: {
            x: 470,
            y: 10,
            width: 50,
            height: 40
        },
        noteSlots: {
            x: 850,
            y: 10,
            spacing: 60
        },
        rightAspects: {
            x: 1060,
            y: 10,
            spacing: 70
        }
    }
};
```

---

## Aspect Palette Scrolling

### Scroll Mechanics

**Mouse Wheel**:
```javascript
let scrollOffset = 0;
const rowHeight = 80;
const visibleRows = 8;
const totalAspects = 150; // Example
const totalRows = Math.ceil(totalAspects / 4);
const maxScroll = Math.max(0, totalRows - visibleRows);

canvas.addEventListener('wheel', (event) => {
    if (isMouseOverPalette(event.clientX, event.clientY)) {
        scrollOffset += event.deltaY > 0 ? 1 : -1;
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset));
        event.preventDefault();
    }
});
```

**Render with Offset**:
```javascript
function renderAspectPalette(panel, aspects, scrollOffset) {
    const startRow = scrollOffset;
    const endRow = startRow + visibleRows;
    
    for (let row = startRow; row < endRow; row++) {
        for (let col = 0; col < 4; col++) {
            const index = row * 4 + col;
            if (index >= aspects.length) break;
            
            const aspect = aspects[index];
            const x = panel.x + col * panel.cellWidth;
            const y = panel.y + (row - startRow) * panel.cellHeight;
            
            drawAspect(x, y, aspect);
        }
    }
}
```

### Scroll Indicator

**Optional scroll bar**:
- Position: Right edge of palette panel
- Width: 8-10px
- Height: Proportional to visible/total ratio
- Drag to scroll

---

## Web Implementation Guidelines

### Recommended Layout Structure

```html
<div class="research-table-container">
    <!-- Top Bar -->
    <div class="top-bar">
        <div class="primal-aspects">
            <div class="aspect-icon" data-aspect="aer">247</div>
            <div class="aspect-icon" data-aspect="perditio">196</div>
            <div class="aspect-icon" data-aspect="aqua">124</div>
            <div class="aspect-icon" data-aspect="terra">129</div>
        </div>
        
        <div class="center-tools">
            <div class="scribe-tools">78</div>
            <button class="help-button" id="researchSelector">?</button>
        </div>
        
        <div class="note-slots">
            <div class="note-slot" id="noteSlot1"></div>
            <div class="note-slot" id="noteSlot2"></div>
        </div>
        
        <div class="right-aspects">
            <div class="aspect-icon" data-aspect="ignis">173</div>
            <div class="aspect-icon" data-aspect="ordo">145</div>
            <div class="aspect-icon" data-aspect="herba">126</div>
            <div class="aspect-icon" data-aspect="vitrum">169</div>
        </div>
    </div>
    
    <!-- Main Content -->
    <div class="main-content">
        <!-- Left Palette -->
        <div class="aspect-palette left-palette">
            <canvas id="leftPaletteCanvas"></canvas>
        </div>
        
        <!-- Research Sheet -->
        <div class="research-sheet">
            <canvas id="hexGridCanvas"></canvas>
        </div>
        
        <!-- Right Palette -->
        <div class="aspect-palette right-palette">
            <canvas id="rightPaletteCanvas"></canvas>
        </div>
    </div>
</div>

<!-- Research Selector Modal -->
<div id="researchSelectorModal" class="modal hidden">
    <div class="modal-content">
        <h2>Select Research</h2>
        <input type="text" id="researchSearch" placeholder="Search...">
        <div class="research-list" id="researchList"></div>
        <button class="close-modal">Close</button>
    </div>
</div>
```

### CSS Structure

```css
.research-table-container {
    width: 100vw;
    height: 100vh;
    background: url('textures/wood_background.png');
    display: flex;
    flex-direction: column;
}

.top-bar {
    height: 50px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;
}

.main-content {
    flex: 1;
    display: flex;
    gap: 20px;
    padding: 20px;
}

.aspect-palette {
    width: 320px;
    background: url('textures/wood_panel.png');
    border-radius: 8px;
    overflow: hidden;
}

.research-sheet {
    flex: 1;
    background: url('textures/parchment.png') no-repeat center;
    background-size: contain;
    position: relative;
}

#hexGridCanvas {
    width: 100%;
    height: 100%;
}

.help-button {
    width: 50px;
    height: 40px;
    background: #5544aa;
    color: #ffff00;
    font-size: 24px;
    border: 2px solid #8877cc;
    border-radius: 4px;
    cursor: pointer;
}
```

---

## Testing Checklist (GTNH Specific)

1. **Layout**:
   - [ ] Dual aspect palettes render correctly
   - [ ] Central grid is properly centered
   - [ ] Top bar items aligned correctly
   - [ ] Responsive to window resize

2. **Aspect Palettes**:
   - [ ] All aspects load and display
   - [ ] Aspect counters update correctly
   - [ ] Scroll with mouse wheel works
   - [ ] Click aspect to select/place

3. **Research Selector**:
   - [ ] Question mark button opens modal
   - [ ] Research list loads correctly
   - [ ] Filtering works (category, status, search)
   - [ ] Load research button functional
   - [ ] Modal closes properly

4. **Hexagon Grid**:
   - [ ] All hexagons render at correct positions
   - [ ] Goal hexagons show correct aspects
   - [ ] Aspect placement works
   - [ ] Connections calculate correctly
   - [ ] Completion check triggers

5. **Interactions**:
   - [ ] Click aspect then hex to place
   - [ ] Click placed aspect to remove
   - [ ] Hover shows tooltips
   - [ ] Mouse tracking accurate
   - [ ] Sounds play correctly

---

## Key Differences Summary

| Feature | Vanilla TC4 | GTNH |
|---------|-------------|------|
| **Layout** | Single column (palette left) | Three columns (palettes both sides) |
| **Aspect Display** | 5×5 grid, paginated | 4×8+ grid, scrollable |
| **Combination** | Visible slots + button | Hidden/alternate method |
| **Grid Size** | Small (~150×150px) | Large (~680×580px) |
| **Hex Scale** | 9px radius | ~21px radius (2.3× larger) |
| **Top Bar** | Simple icons | Extensive aspect display |
| **Research Selector** | N/A | Question mark button |
| **Background** | Light gray | Dark wood texture |
| **Overall Feel** | Compact, crowded | Spacious, readable |

---

## Conclusion

The GTNH research table UI is a **massive upgrade** in terms of usability and visual clarity:

✅ **Larger hexagon grid** - Easier to see and interact with
✅ **Dual aspect palettes** - More aspects visible at once, less scrolling
✅ **Better visual design** - Dark theme with high contrast
✅ **Research selector** - Easy access to all research without inventory management
✅ **Scalable layout** - Works well at higher resolutions

For web implementation:
1. Use the three-column layout
2. Implement scrollable aspect palettes (not pagination)
3. Create the research selector modal dialog
4. Scale hexagons to ~2× vanilla size for better visibility
5. Focus on clean, dark theme with parchment accents

The core hexagon minigame logic remains **100% identical** to vanilla TC4, so all the connection algorithms, completion checks, and aspect relationship rules from the original specification still apply!

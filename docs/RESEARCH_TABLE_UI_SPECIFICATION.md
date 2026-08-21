# Thaumcraft 4 Research Table UI - Complete Specification

## Executive Summary

This document provides complete technical specifications for recreating the Thaumcraft 4 research table minigame UI in a web browser, based on decompiled source code analysis.

---

## UI Layout & Dimensions

### Overall Window
- **Total Size**: 255×255 pixels
- **GUI Type**: Container-based (extends GuiContainer)
- **Background**: Parchment texture with decorative borders

### Main UI Regions

```
┌─────────────────────────────────────────────────────┐
│  [Copy Button]                     [Research Note]  │  ← Top bar
│                                                      │
│  ┌──────────┐                    ┌──────────────┐  │
│  │  Aspect  │                    │   Hexagon    │  │
│  │  Palette │                    │     Grid     │  │
│  │  5×5     │                    │   (Research  │  │
│  │  Grid    │                    │    Sheet)    │  │
│  └──────────┘                    └──────────────┘  │
│  [◄] Page [►]                                       │
│                                                      │
│  [Slot1] + [Slot2] = [Combine]                     │  ← Bottom bar
│                                                      │
│  [Paper]    [Ink]     [Note]                        │  ← Inventory slots
└─────────────────────────────────────────────────────┘
```

### Region Coordinates (relative to GUI top-left)

**Aspect Palette Region:**
- Position: `x=10, y=40`
- Size: `80×80` pixels
- Grid: 5 columns × 5 rows
- Cell size: `16×16` pixels
- Displays: 25 aspects per page

**Research Sheet/Hexagon Grid:**
- Position: `x=94, y=8`
- Size: `150×150` pixels  
- **Center of hex grid**: `x=169, y=83` (absolute coordinates)
- Background: Parchment texture (`parchment3.png`)

**Combination Area:**
- Select Slot 1: `x=10+3, y=40+99` (x=13, y=139)
- Select Slot 2: `x=10+61, y=40+99` (x=71, y=139)
- Combine Button: `x=35, y=139`, Size: `32×16`

**Pagination:**
- Previous button: `x=27, y=121`, Size: `24×8`
- Next button: `x=51, y=121`, Size: `24×8`

**Copy Button** (if research complete + RESEARCHDUPE research unlocked):
- Position: `x=37, y=5`
- Size: `24×24`

---

## Hexagonal Grid System

### Coordinate System

**Axial Coordinates** (q, r):
- Uses cube coordinate system projected to 2D
- Origin (0, 0) at center
- Six neighbors for any hex

**Neighbor Directions** (0-5):
```java
{{1, 0}, {1, -1}, {0, -1}, {-1, 0}, {-1, 1}, {0, 1}}
```

Visual representation:
```
       (-1,-1)  ( 0,-1)
    (-1, 0)  ( 0, 0)  ( 1,-1)
       ( 0, 1)  ( 1, 0)
```

### Hex Size & Rendering

**HEX_SIZE constant**: `9` pixels

**Pixel to Hex conversion:**
```javascript
function pixelToHex(x, y, size) {
    const q = (2.0/3.0) * x / size;
    const r = ((-1.0/3.0) * x + (Math.sqrt(3)/3.0) * y) / size;
    return roundHex(q, r);
}
```

**Hex to Pixel conversion:**
```javascript
function hexToPixel(q, r, size) {
    const x = size * 1.5 * q;
    const y = size * Math.sqrt(3) * (r + q / 2.0);
    return {x, y};
}
```

**Hex rounding** (for mouse cursor snapping):
```javascript
function roundHex(q, r) {
    const x = q;
    const y = r;
    const z = -q - r;
    
    let rx = Math.round(x);
    let ry = Math.round(y);
    let rz = Math.round(z);
    
    const x_diff = Math.abs(rx - x);
    const y_diff = Math.abs(ry - y);
    const z_diff = Math.abs(rz - z);
    
    if (x_diff > y_diff && x_diff > z_diff) {
        rx = -ry - rz;
    } else if (y_diff > z_diff) {
        ry = -rx - rz;
    } else {
        rz = -rx - ry;
    }
    
    return {q: rx, r: rz};
}
```

### Hex Visual Assets

**Empty hexagon**: `textures/gui/hex1.png`
- Size: 16×16 pixels (8px from center)
- Rendered with 25% alpha: `rgba(255, 255, 255, 0.25)`

**Highlighted hexagon**: `textures/gui/hex2.png`
- Size: 16×16 pixels
- Rendered on hover
- Blend mode: Additive (`GL_ONE`)
- Full alpha: `rgba(255, 255, 255, 1.0)`

**Goal/Aspect orb**: Animated texture from particle atlas
- Animates through 8 frames
- Frame calculation: `currentFrame = tickCount % 8`
- Texture coordinates: Row 4, frame index 0-7
- Colors based on aspect RGB value
- For colorblind mode: divide RGB by 1.8

---

## Hex Entry Types

### Type Values
```java
type = 0: Empty hexagon (can place aspects here)
type = 1: Goal hexagon (contains required aspect)
type = 2: Player-placed aspect (during solving)
```

### Visual Representation

**Type 0 (Empty)**:
- Shows hex outline (`hex1.png`)
- Highlighted on mouseover
- Can accept dragged aspects

**Type 1 (Goal)**:
- Shows animated aspect orb
- Position offset: `x-8, y-8` from center for orb centering
- Always visible
- Cannot be modified

**Type 2 (Player-placed)**:
- Shows aspect tag/icon
- Rendered at 66% alpha if not connected: `alpha=0.66`
- Full alpha if part of valid connection: `alpha=1.0`
- Can be clicked to remove (plays erase sound)

---

## Aspect Display System

### Aspect Palette (5×5 Grid)

**Layout**:
```
Row 0: Aspects 0-4   (page*5 + 0)
Row 1: Aspects 5-9   (page*5 + 1)
Row 2: Aspects 10-14 (page*5 + 2)
Row 3: Aspects 15-19 (page*5 + 3)
Row 4: Aspects 20-24 (page*5 + 4)
```

**Rendering logic**:
```javascript
for (let drawn = 0; drawn < 25; drawn++) {
    const aspectIndex = page * 5 + drawn;
    if (aspectIndex >= discoveredAspects.length) break;
    
    const col = Math.floor(drawn / 5);
    const row = drawn % 5;
    const x = baseX + col * 16;
    const y = baseY + row * 16;
    
    const aspect = discoveredAspects[aspectIndex];
    const amount = playerAspects[aspect] || 0;
    const bonusAmount = bonusAspects[aspect] || 0;
    const faded = (amount <= 0 && bonusAmount <= 0);
    
    drawAspectTag(x, y, aspect, amount, bonusAmount, faded ? 0.33 : 1.0);
}
```

**Aspect Tag Rendering**:
- Base image: `textures/aspects/${aspectTag}.png` (16×16)
- Amount displayed as text overlay (if > 0)
- Bonus amount (from table) in different color
- Faded to 33% alpha if amount is 0

**Pagination**:
- Shows if more than 25 aspects discovered
- `lastPage = Math.floor((aspectCount - 20) / 5)`
- Previous arrow visible if `page > 0`
- Next arrow visible if `page < lastPage`

### Aspect Tooltips

**On hover over aspect in palette**:
```
Line 1: Aspect name (translated)
Line 2: Aspect description (localized)
```

**With RESEARCHER_1 research** (show composition):
- Shows two component aspects below tooltip
- Background circles behind components
- Only for compound aspects (not primal)

### Selected Aspects (Combination Slots)

**Slot 1**: Position `x=13, y=139`
**Slot 2**: Position `x=71, y=139`

**Rendering**:
- Shows aspect icon at 16×16
- No amount displayed
- Can click to deselect (cleared on click)

---

## Drag & Drop Interaction

### States

**`isMouseButtonDown`**:
```
0 = No interaction
1 = Dragging aspect from palette
```

**`draggedAspect`**: Currently dragged aspect (null if none)

### Drag Flow

1. **Mouse down** on aspect in palette:
   - Check if aspect amount > 0
   - Set `draggedAspect = aspect`
   - Set `isMouseButtonDown = 1`
   - Play "aspect" sound

2. **While dragging** (mouse button held):
   - Draw orb at cursor position: `drawOrb(mouseX - 8, mouseY - 8, aspect.color)`
   - Orb follows cursor

3. **Mouse release**:
   - **If over hexagon grid**:
     - Convert mouse position to hex coordinates
     - Check if hex exists and is empty (type=0)
     - Send packet to place aspect
     - Play "combine" + "write" sounds
   
   - **If over combination slot 1/2**:
     - Set selected aspect for that slot
     - Play "aspect" sound
   
   - **If over same aspect in palette**:
     - Auto-select to combination slots
     - Slot 1 if empty, else Slot 2 if empty
   
   - Reset `isMouseButtonDown = 0`, `draggedAspect = null`

---

## Connection System

### Connection Rules

**Aspects connect if**:
1. Both hexagons are adjacent (neighbors)
2. Both aspects are discovered by player
3. One aspect is a component of the other:
   - `aspect1.components[0] == aspect2` OR
   - `aspect1.components[1] == aspect2` OR
   - `aspect2.components[0] == aspect1` OR
   - `aspect2.components[1] == aspect1`

### Connection Rendering

**Line Drawing**:
```javascript
// Start from each goal hex
for (const goalHex of goalHexes) {
    checkConnections(goalHex, [], new Set(), []);
}

function checkConnections(hex, checkedList, highlightSet, lines) {
    checkedList.push(hex.toString());
    
    for (let dir = 0; dir < 6; dir++) {
        const neighbor = hex.getNeighbour(dir);
        const neighborKey = neighbor.toString();
        
        if (checkedList.includes(neighborKey)) continue;
        if (!hexEntries.has(neighborKey)) continue;
        if (hexEntries.get(neighborKey).type < 1) continue; // Must be goal or placed
        
        const aspect1 = hexEntries.get(hex.toString()).aspect;
        const aspect2 = hexEntries.get(neighborKey).aspect;
        
        if (aspectsConnect(aspect1, aspect2)) {
            const lineKey = `${hex}:${neighbor}`;
            const reverseKey = `${neighbor}:${hex}`;
            
            if (!lines.has(lineKey) && !lines.has(reverseKey)) {
                lines.set(lineKey, [hex, neighbor]);
                highlightSet.add(neighborKey);
            }
            
            checkConnections(neighbor, checkedList, highlightSet, lines);
        }
    }
}
```

**Line visual**:
- Width: 3 pixels
- Color: Cyan `rgb(0, 153, 204)` with pulsing alpha
- Alpha calculation: `0.3 + sin(tickCount + x) * 0.3 + 0.3`
- Blend mode: Additive (`GL_ONE`)

**Highlight effect**:
- Connected hexagons render at full alpha (1.0)
- Non-connected player-placed aspects render at 66% alpha
- Goal hexagons always full alpha

---

## Aspect Combination System

### Combine Button

**Position**: `x=35, y=139`, Size: `32×16`

**States**:
- **Disabled**: Both `select1` and `select2` are null
- **Ready**: Both slots filled, shows orb animation
- **Pressed**: Button click animation (200ms cooldown)

**Visual**:
- Base texture: Coordinates `184, 184` in `guiresearchtable2.png`
- Pressed overlay: Coordinates `184, 168` (darker)
- Animated orb in center when ready

### Combination Logic

**On button click**:
```javascript
if (select1 && select2) {
    // Check if aspects can combine
    const result = combineAspects(select1, select2);
    
    if (result) {
        // Consume 1 of each aspect
        playerAspects[select1]--;
        playerAspects[select2]--;
        
        // Add result aspect
        playerAspects[result]++;
        
        // Clear selection
        select1 = null;
        select2 = null;
        
        // Play sound
        playCombineSound();
    }
}
```

**Shift-click shortcut** (with RESEARCHER_2):
- Shift-click compound aspect in palette
- Automatically combines its two components
- Instant combination if components available

---

## Decorative Elements

### Background Runes

**Purpose**: Atmospheric animated runes behind hexagons

**Spawn logic**:
```javascript
// Every 250ms
if (currentTime > lastRuneCheck + 250) {
    lastRuneCheck = currentTime;
    
    // Random position within ±60 pixels of center
    const x = Math.random() * 120 - 60;
    const y = Math.random() * 120 - 60;
    const hex = pixelToHex(x, y, 9);
    
    // Don't spawn on occupied hexagons
    if (!hexEntries.has(hex.toString()) && !runes.has(hex.toString())) {
        runes.set(hex.toString(), {
            q: hex.q,
            r: hex.r,
            start: currentTime,
            decay: currentTime + 15000 + Math.random() * 10000, // 15-25 seconds
            rune: Math.floor(Math.random() * 16) // Rune texture index
        });
    }
}
```

**Rune rendering**:
- Texture: `textures/misc/script.png` (16 runes in sheet)
- Size: 10×10 pixels
- Color: Black with alpha fade-in/fade-out
- Alpha calculation:
  ```javascript
  const progress = (currentTime - rune.start) / (rune.decay - rune.start);
  let alpha = 0.5;
  if (progress < 0.25) {
      alpha = progress * 2.0; // Fade in
  } else if (progress > 0.5) {
      alpha = 1.0 - progress; // Fade out
  }
  alpha *= 0.66; // Max alpha is 66%
  ```

### Parchment Background

**Texture**: `textures/misc/parchment3.png`
- Size: 150×150 (covers entire research sheet area)
- Position: `x=94, y=8`
- Rendered behind all hex elements

---

## Sound Effects

### Sound Files

**Button clicks**:
- `thaumcraft:cameraclack` - General button click (volume: 0.4)
- `thaumcraft:key` - Page scroll (volume: 0.3)

**Aspect interactions**:
- `thaumcraft:hhoff` - Aspect selection/deselection (volume: 0.2, pitch: 1.0 + random*0.1)
- `thaumcraft:hhon` - Aspect combination (volume: 0.3)

**Grid interactions**:
- `thaumcraft:write` - Place aspect on grid (volume: 0.2)
- `thaumcraft:erase` - Remove aspect from grid (volume: 0.2, pitch: 1.0 + random*0.1)

### Sound Trigger Points

```javascript
// Selection/deselection
playSound('hhoff', 0.2, 1.0 + Math.random() * 0.1);

// Combination
playSound('hhon', 0.3, 1.0);

// Place on grid
playSound('write', 0.2, 1.0);

// Remove from grid
playSound('erase', 0.2, 1.0 + Math.random() * 0.1);

// Scroll pages
playSound('key', 0.3, 1.0);

// Click button
playSound('cameraclack', 0.4, 1.0);
```

---

## Research Note Data Structure

### Data Stored in Research Note

```javascript
{
    key: "THAUMIUM",              // Research key
    color: 0x00FF00,              // Primary aspect color
    complete: false,              // Puzzle solved?
    copies: 0,                    // Duplicates made
    hexEntries: Map<string, {     // Map of "q:r" => HexEntry
        aspect: Aspect,           // Aspect object (or null)
        type: number              // 0=empty, 1=goal, 2=placed
    }>,
    hexes: Map<string, {q, r}>    // Map of "q:r" => Hex coordinate
}
```

### Loading Research Note

**On note placed in research table**:
```javascript
function loadResearchNote(itemStack) {
    const nbt = itemStack.nbt;
    
    return {
        key: nbt.getString("key"),
        color: nbt.getInteger("color"),
        complete: nbt.getBoolean("complete"),
        copies: nbt.getInteger("copies"),
        hexEntries: parseHexGrid(nbt.getTagList("hexgrid"))
    };
}

function parseHexGrid(gridTag) {
    const hexEntries = new Map();
    const hexes = new Map();
    
    for (const hexNBT of gridTag) {
        const q = hexNBT.getByte("hexq");
        const r = hexNBT.getByte("hexr");
        const type = hexNBT.getByte("type");
        const aspectTag = hexNBT.getString("aspect");
        
        const key = `${q}:${r}`;
        hexes.set(key, {q, r});
        hexEntries.set(key, {
            aspect: aspectTag ? getAspect(aspectTag) : null,
            type: type
        });
    }
    
    return {hexEntries, hexes};
}
```

---

## Completion Check

### Win Condition

**Research is complete when**:
1. All goal hexagons (type=1) are connected
2. Connections form a valid path via aspect relationships
3. No isolated goal hexagons remain

**Check algorithm**:
```javascript
function checkCompletion(noteData) {
    const goalHexes = [];
    const checked = new Set();
    const connected = new Set();
    
    // Find all goals
    for (const [key, entry] of noteData.hexEntries) {
        if (entry.type === 1) {
            goalHexes.push(key);
        }
    }
    
    if (goalHexes.length === 0) return false;
    
    // Start from first goal, traverse connections
    checkConnectionsRecursive(goalHexes[0], checked, connected, noteData);
    
    // Check if all goals were reached
    for (const goalKey of goalHexes) {
        if (!connected.has(goalKey)) {
            return false; // Isolated goal found
        }
    }
    
    // Remove orphaned player-placed aspects
    for (const [key, entry] of noteData.hexEntries) {
        if (entry.type === 2 && !connected.has(key)) {
            noteData.hexEntries.delete(key);
            noteData.hexes.delete(key);
        }
    }
    
    noteData.complete = true;
    return true;
}
```

---

## Advanced Features

### RESEARCHER_1 Research

**Effect**: Shows aspect composition on hover

**Implementation**:
- When hovering aspect in palette
- If aspect is compound (not primal)
- Display two circles with component aspects below tooltip

### RESEARCHER_2 Research

**Effect**: Shift-click to auto-combine

**Implementation**:
- Shift-click compound aspect
- Automatically selects and combines components
- Bypasses manual slot selection

### RESEARCHDUPE Research

**Effect**: Enables research note duplication

**Implementation**:
- Shows copy button at top-left of sheet
- Clicking duplicates the completed note
- Costs aspects equal to original requirements × (copies + 1)

---

## Responsive Behavior

### Mouse Interactions

**Hex hover**:
- Highlight empty hexagons (type=0) on mouseover
- Convert mouse position to hex coordinate every frame
- Only highlight if hex exists in grid

**Click handling priorities**:
1. Combination button
2. Pagination buttons
3. Selection slot clear
4. Hex grid interaction (place/remove)
5. Aspect palette selection
6. Copy button (if visible)

### Cursor States

**Default**: Normal cursor

**Dragging aspect**: Draw orb at cursor position

**Over valid drop target**: Highlight hex

---

## Mobile/Touch Considerations

While the original is mouse-based, for web implementation:

1. **Touch drag**: Treat touch as mouse for drag operations
2. **Tap vs drag**: 150ms threshold to distinguish
3. **Visual feedback**: Show touched aspect immediately
4. **Zoom**: Optional pinch-to-zoom on hex grid
5. **Tooltips**: Tap-and-hold for tooltip display

---

## Performance Optimization

### Rendering Tips

1. **Batch hex rendering**: Draw all hexagons in single pass
2. **Cache aspect textures**: Preload all aspect images
3. **Line pooling**: Reuse line objects, don't recreate each frame
4. **Cull off-screen**: Skip rendering hexes outside visible area
5. **Throttle rune spawns**: Max 20-30 runes simultaneously

### Update Frequency

- **Grid state**: Update on interaction only (not every frame)
- **Connections**: Recalculate only when aspects placed/removed
- **Runes**: Update every 250ms (not every frame)
- **Animations**: Use CSS/GPU acceleration where possible

---

## Implementation Checklist

### Core Systems
- [ ] Hexagonal coordinate system (axial)
- [ ] Pixel ↔ Hex conversion
- [ ] Hex neighbor calculation
- [ ] Aspect registry loading

### Visual Rendering
- [ ] Hex grid rendering (empty hexagons)
- [ ] Aspect orb rendering (goals)
- [ ] Aspect tag rendering (placed)
- [ ] Connection line rendering
- [ ] Background rune system
- [ ] Parchment texture

### Interaction
- [ ] Drag and drop from palette
- [ ] Drop on hex grid
- [ ] Drop on combination slots
- [ ] Click to remove aspect from grid
- [ ] Combination button
- [ ] Pagination buttons

### Logic
- [ ] Aspect connection validation
- [ ] Connection path finding
- [ ] Completion check
- [ ] Aspect combination calculation

### Audio
- [ ] Sound effect system
- [ ] Trigger points for each sound

### Data
- [ ] Research note loading
- [ ] Player aspect pool
- [ ] Discovered aspects list
- [ ] Research progress tracking

---

## Testing Scenarios

1. **Empty grid**: Place first aspect on any empty hex
2. **Valid connection**: Place two related aspects adjacently
3. **Invalid connection**: Place unrelated aspects (no line)
4. **Remove aspect**: Click placed aspect to erase
5. **Complete puzzle**: Connect all goal hexagons
6. **Pagination**: Scroll through aspect palette
7. **Combination**: Combine two aspects in slots
8. **Drag to slot**: Drag aspect to combination slot
9. **Shift-click**: (RESEARCHER_2) Shift-click compound aspect
10. **Hover tooltip**: Hover aspects to see description

---

## Reference Assets

### Textures Required
- `guiresearchtable2.png` - Main GUI elements
- `parchment3.png` - Research sheet background
- `hex1.png` - Empty hexagon outline
- `hex2.png` - Highlighted hexagon
- `script.png` - Background rune sprites
- `textures/aspects/*.png` - All aspect icons
- `textures/aspects/_unknown.png` - Undiscovered aspect placeholder
- `textures/aspects/_back.png` - Aspect background circle
- Particle texture atlas (for orbs)

### Fonts
- Standard Minecraft font (for amounts, tooltips)
- Standard Galactic Alphabet (decorative, optional)

---

## Web-Specific Recommendations

### Technology Stack

**Rendering**:
- HTML5 Canvas or WebGL
- Library: PixiJS, Phaser, or Three.js

**State Management**:
- React/Vue for UI structure
- Redux/Vuex for game state

**Audio**:
- Web Audio API
- Howler.js for cross-browser support

### Canvas Setup

```javascript
const canvas = document.getElementById('research-grid');
const ctx = canvas.getContext('2d');

// Set resolution
canvas.width = 255;
canvas.height = 255;

// Scale for high DPI
const dpr = window.devicePixelRatio || 1;
canvas.style.width = '255px';
canvas.style.height = '255px';
canvas.width = 255 * dpr;
canvas.height = 255 * dpr;
ctx.scale(dpr, dpr);
```

### Animation Loop

```javascript
let lastTime = 0;
let tickCount = 0;

function gameLoop(currentTime) {
    const deltaTime = currentTime - lastTime;
    lastTime = currentTime;
    tickCount++;
    
    // Update rune spawning
    if (tickCount % 15 === 0) { // ~250ms at 60fps
        trySpawnRune();
    }
    
    // Clear canvas
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    
    // Render
    renderBackground();
    renderRunes();
    renderHexGrid();
    renderConnections();
    renderAspects();
    renderUI();
    
    requestAnimationFrame(gameLoop);
}

requestAnimationFrame(gameLoop);
```

---

## Conclusion

This specification provides everything needed to recreate the Thaumcraft 4 research minigame UI pixel-perfectly. The hexagonal grid system, aspect connection logic, drag-and-drop interactions, and visual effects are all detailed with exact coordinates and algorithms from the source code.

For a web implementation, focus on:
1. **Hexagonal math** - Get pixel↔hex conversion working perfectly
2. **Connection algorithm** - Implement recursive aspect relationship checking
3. **Drag & drop** - Smooth cursor-following orb animation
4. **Visual polish** - Pulsing connection lines, animated orbs, fading runes

The center hexagon grid gameplay is identical across all Thaumcraft versions and modpacks (including GTNH), so this specification applies universally.

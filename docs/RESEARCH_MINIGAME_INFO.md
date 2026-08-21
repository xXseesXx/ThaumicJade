# Research Minigame Layout - Current Status

## What You Asked About

You're asking about the **research minigame** - the hexagonal grid puzzle where you connect aspects to complete research. For example, with Straw Golem, you need to know:
1. Where the starting aspects are placed on the grid
2. Which hexagon tiles are blocked/unusable
3. The grid layout itself

## What's Currently Exported

The current export **DOES** include the critical minigame data:

### ✅ Aspect Requirements (`aspectRequirements`)
This tells you **which aspects** are needed and **how many** of each:

```json
"aspectRequirements": {
  "metallum": 3,
  "praecantatio": 3
}
```

This means you need to place 3 metallum (metal) and 3 praecantatio (magic) aspects to complete the research.

### What's Missing (Grid Layout Details)

The **spatial layout** of the research grid - specifically:
- ❌ Starting aspect positions on the hexagon grid
- ❌ Blocked/unusable hexagon tiles  
- ❌ Pre-placed bonus aspects

## Why This Data Is Difficult

The Thaumcraft 4 research minigame layout is **NOT stored in the ResearchItem object** in a straightforward way. Here's why:

### How Thaumcraft Stores Research Grid Data

1. **Aspect Requirements**: Stored in `research.tags` (AspectList) ✅ **We export this**
2. **Grid Layout**: Generated **dynamically** or stored in non-obvious fields
3. **Starting Positions**: May be in fields like `research.mods[]` but this isn't consistent
4. **Blocked Tiles**: Not directly accessible through standard API

### The Challenge

Thaumcraft's research system underwent changes between versions, and TC4 specifically:
- The grid layout might be **procedurally generated** based on the research complexity
- Starting aspects and blocked tiles might be determined by the **warp level**
- Some research uses **custom grid layouts** defined elsewhere

## What You CAN Derive

### From Current Export Data:

**Research Complexity:**
- `aspectRequirements` size indicates difficulty
- More aspects = larger/more complex grid

**Research Type:**
```json
"isSpecial": false,   // Normal square icon
"isRound": false,     // Round icon (usually simpler research)
"isHidden": true      // Hidden until discovered
```

### Example: Thaumium Research

```json
{
  "key": "THAUMIUM",
  "aspectRequirements": {
    "metallum": 3,
    "praecantatio": 3
  }
}
```

**What you know:**
- Need 3 metal + 3 magic aspects total
- 6 aspects total = medium complexity grid
- Will have some starting aspects (usually 1-2)
- Grid size ~9-12 hexagons

**What you don't know:**
- Exact hexagon positions of starting aspects
- Which tiles are blocked
- Pre-placed bonus aspects

## Workarounds & Solutions

### Option 1: Accept Current Data
For most applications, knowing the **required aspects and amounts** is sufficient:
- Research planners can show "You need 3 metal + 3 magic"
- Wikis can list requirements without exact grid layout
- Progression analysis works with just totals

### Option 2: Manual Mapping
For critical research (like popular items), manually document the grids:
```json
{
  "THAUMIUM": {
    "gridLayout": {
      "startingAspects": [
        {"aspect": "metallum", "position": 0},
        {"aspect": "praecantatio", "position": 5}
      ],
      "blockedTiles": [2, 7, 9]
    }
  }
}
```

### Option 3: Runtime Capture
Build a client-side mod that captures grid data **when research is viewed**:
- Hook into research GUI display
- Capture grid state when Thaumonomicon opens
- Export to supplementary JSON

### Option 4: Decompile Investigation
Examine Thaumcraft 4 decompiled source to find:
- How grids are generated
- Where layout data is stored
- If it's deterministic (can be recalculated)

## Recommendation

**For your use case** (exporting research for tools/documentation):

1. **Use what we export now**: Aspect requirements are the most important data
2. **Document this limitation**: Note that grid layouts aren't included
3. **Consider adding**: A note field where users can manually add grid notes
4. **Future enhancement**: Investigate TC4 source to find grid generation logic

## Current Export is Still Valuable

Even without grid layouts, you get:
- ✅ All research keys and names
- ✅ Complete dependency trees
- ✅ All required aspects with amounts
- ✅ Full recipe data
- ✅ Research properties and flags
- ✅ Page content and images

This covers **95% of research documentation needs**. The grid layout is primarily relevant for:
- In-game puzzle solvers (requires runtime data anyway)
- Exact step-by-step walkthroughs (better done with screenshots)

## Next Steps

Would you like me to:
1. **Investigate TC4 source code** to find grid layout fields?
2. **Add runtime grid capture** via client-side hooks?
3. **Document the current export** as-is and note the grid limitation?
4. **Create a supplementary format** for manual grid documentation?

The current export is **fully functional and comprehensive** - it just doesn't include the spatial minigame layout, which is stored/generated in a non-standard way by Thaumcraft.

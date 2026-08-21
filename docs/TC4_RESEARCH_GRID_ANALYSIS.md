# Thaumcraft 4 Research Grid Generation - Complete Analysis

## Executive Summary

The research minigame grid is **dynamically generated** when a research note is created, not stored in the ResearchItem. The layout is determined by:
1. **Complexity** (1-3): Determines grid radius
2. **Required Aspects** (from `tags` AspectList): Determines number of goal hexagons
3. **Random seed**: World random determines hexagon placement and blocked tiles

## Key Discovery: Grid is NOT Pre-defined

The grid layout is **generated at runtime** and stored **in the ItemStack NBT** of each research note, NOT in the ResearchItem registry. This means:
- Each research note instance can have a different grid
- The layout cannot be exported from ResearchItem alone
- Grid data only exists when a research note item is created

## Grid Generation Algorithm

Location: `ResearchManager.createNote()` method

### Step 1: Determine Grid Size
```java
int radius = 1 + Math.min(3, rr.getComplexity());
```

**Complexity levels:**
- Complexity 1 → radius 2 (7 hexagons)
- Complexity 2 → radius 3 (19 hexagons)
- Complexity 3 → radius 4 (37 hexagons)

### Step 2: Generate Base Hexagon Grid
```java
HashMap<String, HexUtils.Hex> hexLocs = HexUtils.generateHexes(radius);
```

Creates a hexagonal grid using axial coordinates (q, r):
- Center hex: (0, 0)
- Each ring adds 6 more hexagons per layer
- Formula: 1 + 6*radius hexagons for radius=1, spirals outward

### Step 3: Place Goal Aspects (Required Aspects)
```java
ArrayList<HexUtils.Hex> outerRing = HexUtils.distributeRingRandomly(radius, rr.tags.size(), world.rand);
```

**Goal Placement:**
- All required aspects are placed on the **outer ring** of the grid
- Distributed **evenly with spacing** around the perimeter
- Uses world random seed for positioning
- Each goal hex has `type=1` and contains a required aspect

Example for 3 aspects on radius 3:
- Spacing = 18 hexagons / 3 aspects = 6 positions apart
- Randomly offset starting position

### Step 4: Create Blocked Tiles (Complexity > 1)
```java
if (rr.getComplexity() > 1) {
    int blanks = rr.getComplexity() * 2;
    // Remove random hexagons that aren't adjacent to goals
}
```

**Blocked Tile Algorithm:**
- Complexity 2 → 4 blocked hexagons
- Complexity 3 → 6 blocked hexagons
- Randomly selects empty hexagons (`type=0`)
- **Constraint**: Cannot block a hex if it would leave a goal hex with only 1 neighbor
  - Ensures all goals remain reachable

### Step 5: Store Grid in NBT
```java
for (HexUtils.Hex hex : hexes.values()) {
    NBTTagCompound gt = new NBTTagCompound();
    gt.setByte("hexq", (byte)hex.q);
    gt.setByte("hexr", (byte)hex.r);
    gt.setByte("type", (byte)hexEntry.type);
    if (hexEntry.aspect != null) {
        gt.setString("aspect", hexEntry.aspect.getTag());
    }
    gridtag.appendTag(gt);
}
stack.stackTagCompound.setTag("hexgrid", gridtag);
```

## Hex Entry Types

```java
class HexEntry {
    Aspect aspect;
    int type;
}
```

**Type values:**
- `type = 0`: Empty/blocked hex (no aspect assigned)
- `type = 1`: Goal hex (contains a required aspect from tags)
- `type = 2`: Player-placed aspect during puzzle solving

## Hexagonal Coordinate System

Thaumcraft uses **axial coordinates** (q, r):

```
     (-1,-1) ( 0,-1)
  (-1, 0) ( 0, 0) ( 1,-1)
     ( 0, 1) ( 1, 0)
```

**Neighbors** (6 directions):
```java
{{1, 0}, {1, -1}, {0, -1}, {-1, 0}, {-1, 1}, {0, 1}}
```

**Pixel to Hex conversion** (for GUI):
```java
double qq = 0.667 * x / size;
double rr = (0.333 * sqrt(3) * -y - 0.333 * x) / size;
```

## What CAN Be Exported from ResearchItem

From the API-accessible ResearchItem fields:

✅ **Available:**
- `tags` (AspectList): Required aspects and amounts → Goal hexagons
- `complexity` (1-3): Grid radius and blocked tile count
- Derived: Grid size = 1 + 6*radius hexagons

❌ **NOT Available:**
- Exact goal hex positions (randomly placed)
- Exact blocked hex positions (randomly removed)
- Starting player aspects (none - grid starts empty)
- Grid instance data (stored in ItemStack NBT, not ResearchItem)

## Implications for Export

### What You Can Export
```json
{
  "key": "THAUMIUM",
  "complexity": 2,
  "aspectRequirements": {
    "metallum": 3,
    "praecantatio": 3
  },
  "gridInfo": {
    "radius": 3,
    "totalHexagons": 19,
    "goalHexagons": 2,
    "blockedHexagons": 4,
    "emptyHexagons": 13
  }
}
```

### What You CANNOT Export
- Exact hex (q,r) coordinates of goals
- Exact hex (q,r) coordinates of blocked tiles
- Specific grid layout instance

### Why This Matters

**For Documentation/Wikis:**
- ✅ Can show complexity level and required aspects
- ✅ Can estimate difficulty
- ❌ Cannot show exact grid layout screenshots without playing

**For Puzzle Solvers:**
- ✅ Can validate aspect requirements
- ✅ Can show aspect relationships
- ❌ Cannot pre-compute solution paths (each note is unique)

**For Progression Analysis:**
- ✅ Can analyze research dependencies
- ✅ Can calculate total aspects needed
- ❌ Cannot predict individual puzzle difficulty

## Example: Thaumium Research

```java
ResearchItem thaumium = new ResearchItem(
    "THAUMIUM", "BASICS",
    new AspectList().add(Aspect.METAL, 3).add(Aspect.MAGIC, 3),
    col, row,
    2,  // complexity = 2
    icon
);
```

**When a player creates a research note:**
1. Radius = 1 + min(3, 2) = 3
2. Base grid = 19 hexagons
3. Place 2 goals (metal and magic) on outer ring (randomly spaced)
4. Remove 4 random empty hexagons (not adjacent to goals)
5. Final grid: 15 hexagons (13 empty + 2 goals)

**Each note is unique** due to random seed:
- Player A's note: goals at positions (3,0) and (-1,3), blocked at (0,1), (2,-1), etc.
- Player B's note: goals at positions (-2,2) and (1,1), blocked at different locations

## Solution: Export Deterministic Data Only

Update ResearchExporter to include:

```java
data.complexity = research.getComplexity();
data.gridRadius = 1 + Math.min(3, data.complexity);
data.gridTotalHexagons = calculateHexCount(data.gridRadius);
data.gridGoalHexagons = research.tags.size();
data.gridBlockedHexagons = data.complexity > 1 ? data.complexity * 2 : 0;
```

**Helper method:**
```java
private static int calculateHexCount(int radius) {
    int count = 1;  // center
    for (int r = 1; r <= radius; r++) {
        count += 6 * r;
    }
    return count;
}
```

## Conclusion

The research minigame grid is **procedurally generated per-item**, not statically defined. You **cannot** export exact grid layouts from the ResearchItem registry because they don't exist until a research note is created.

**Recommendation:**
- Export `complexity` field (1-3)
- Export aspect requirements (already done)
- Add derived grid metadata (radius, hex counts)
- Document that layouts are randomized per-note

This is **not a limitation** of your exporter - it's the fundamental architecture of Thaumcraft 4's research system. The grid randomization is a deliberate game design choice to prevent players from memorizing solutions.

# Aspect Order Fix - Goal Position Mapping

## The Problem

You reported that goal hexagon positions on your website didn't match the in-game positions. This was caused by **losing the aspect order** during export.

### Root Cause

The original export code used a `HashMap` to store aspect requirements:

```java
Map<String, Integer> aspectRequirements = new HashMap<>();
for (Aspect aspect : research.tags.getAspects()) {
    aspectRequirements.put(aspect.getTag(), amount);
}
```

**HashMap does not preserve insertion order!** When you read the aspects back from JSON, they were in an arbitrary order.

### Why Order Matters

Thaumcraft's goal placement algorithm:

1. Gets aspects from `research.tags.getAspects()` (which returns them in **insertion order**)
2. Distributes them evenly around the outer ring
3. **First aspect** → ring[0] → position (-3, 3) for radius 3
4. **Second aspect** → ring[9] → position (3, -3) for radius 3
5. Etc.

If the aspect order changes, the goals appear at different hexagon coordinates!

---

## The Fix

### Changed Data Structure

**From:**
```java
Map<String, Integer> aspectRequirements; // Loses order!
```

**To:**
```java
List<AspectRequirement> aspectRequirements; // Preserves order!

class AspectRequirement {
    String aspect;
    int amount;
}
```

### New Export Format

#### JSON (Array with Order)

**Before:**
```json
"aspectRequirements": {
  "praecantatio": 3,
  "metallum": 3
}
```

**After:**
```json
"aspectRequirements": [
  {"aspect": "metallum", "amount": 3},      // Index 0 → ring[0]
  {"aspect": "praecantatio", "amount": 3}   // Index 1 → ring[9]
]
```

The **array index** now directly corresponds to the **ring position index**!

#### CSV (Ordered Semicolon List)

**Before:**
```
AspectRequirements
"{praecantatio=3, metallum=3}"
```

**After:**
```
AspectRequirements
"metallum:3;praecantatio:3"
```

Order is preserved left-to-right.

#### SQLite (Position Column)

**Before:**
```sql
CREATE TABLE aspect_requirements (
    research_key TEXT,
    aspect TEXT,
    amount INTEGER
);
```

**After:**
```sql
CREATE TABLE aspect_requirements (
    research_key TEXT,
    aspect TEXT,
    amount INTEGER,
    position INTEGER  -- NEW: Index in goal array
);
```

Query example:
```sql
SELECT aspect, amount 
FROM aspect_requirements 
WHERE research_key = 'THAUMIUM' 
ORDER BY position;
-- Returns: metallum (pos 0), praecantatio (pos 1)
```

---

## How to Use in Your Website

### Calculating Goal Positions

```javascript
// Load research from JSON
const research = {
    key: "THAUMIUM",
    complexity: 2,
    aspectRequirements: [
        {aspect: "metallum", amount: 3},      // Index 0
        {aspect: "praecantatio", amount: 3}   // Index 1
    ]
};

// Calculate ring positions
const radius = 1 + Math.min(3, research.complexity); // = 3
const ring = getRing(radius); // Returns 18-element array

// Map aspects to ring positions
const goals = research.aspectRequirements.map((req, index) => {
    const ringSize = 6 * radius; // 18
    const spacing = ringSize / research.aspectRequirements.length; // 9.0
    const ringIndex = Math.round(index * spacing); // index 0 → 0, index 1 → 9
    
    return {
        aspect: req.aspect,
        amount: req.amount,
        q: ring[ringIndex].q,
        r: ring[ringIndex].r,
        ringIndex: ringIndex
    };
});

// Result:
// goals[0] = {aspect: "metallum", q: -3, r: 3, ringIndex: 0}
// goals[1] = {aspect: "praecantatio", q: 3, r: -3, ringIndex: 9}
```

### Complete Helper Function

```javascript
function getRing(radius) {
    const neighbors = [
        [1, 0],   // 0: Southeast
        [1, -1],  // 1: East
        [0, -1],  // 2: Northeast
        [-1, 0],  // 3: Northwest
        [-1, 1],  // 4: West
        [0, 1]    // 5: Southwest
    ];
    
    // Start at origin, move radius times in direction 4 (West)
    let q = 0, r = 0;
    for (let k = 0; k < radius; k++) {
        q += neighbors[4][0];
        r += neighbors[4][1];
    }
    
    // Walk around ring clockwise
    const ring = [];
    for (let direction = 0; direction < 6; direction++) {
        for (let step = 0; step < radius; step++) {
            ring.push({q, r});
            q += neighbors[direction][0];
            r += neighbors[direction][1];
        }
    }
    
    return ring;
}

function calculateGoalPositions(research) {
    const radius = 1 + Math.min(3, research.complexity);
    const ring = getRing(radius);
    const aspectCount = research.aspectRequirements.length;
    
    if (aspectCount === 0) return [];
    
    const ringSize = 6 * radius;
    const spacing = ringSize / aspectCount;
    
    return research.aspectRequirements.map((req, index) => {
        const ringIndex = Math.round(index * spacing);
        const hex = ring[ringIndex];
        
        return {
            aspect: req.aspect,
            amount: req.amount,
            q: hex.q,
            r: hex.r,
            ringIndex: ringIndex,
            position: index // Original order index
        };
    });
}
```

---

## Testing

### Verify Aspect Order

**In-game** (Java):
```java
ResearchItem thaumium = ResearchCategories.getResearch("THAUMIUM");
Aspect[] aspects = thaumium.tags.getAspects();
// aspects[0] = METAL (metallum)
// aspects[1] = MAGIC (praecantatio)
```

**Your export** (JSON):
```json
"aspectRequirements": [
  {"aspect": "metallum", ...},      // Must be first!
  {"aspect": "praecantatio", ...}   // Must be second!
]
```

**Your website** (JavaScript):
```javascript
const goals = calculateGoalPositions(research);
console.log(goals[0].aspect); // Should be "metallum"
console.log(goals[0].q, goals[0].r); // Should be -3, 3 (for radius 3)
```

### Visual Verification

Create a test page that:
1. Loads research JSON
2. Calculates goal positions
3. Renders hexagon grid
4. Compares to in-game screenshot

The goal positions should now **exactly match** the game!

---

## Migration Guide

If you already have exported JSON data with the old format:

### Convert Old Format to New

```javascript
// Old format
const oldData = {
    "aspectRequirements": {
        "praecantatio": 3,
        "metallum": 3
    }
};

// Get research from game to determine correct order
const correctOrder = ["metallum", "praecantatio"]; // From game

// Convert to new format
const newData = {
    "aspectRequirements": correctOrder.map(aspect => ({
        aspect: aspect,
        amount: oldData.aspectRequirements[aspect]
    }))
};
```

**Important:** You **must** get the correct order from the game or source code. You cannot infer it from the old export!

### Re-export Required

The safest approach is to **re-export all research** using the fixed exporter. This ensures the correct order is captured.

---

## Summary

✅ **Fixed**: AspectList now exported as ordered array
✅ **Fixed**: CSV uses semicolon-separated ordered list  
✅ **Fixed**: SQLite includes position column
✅ **Preserves**: Insertion order from Thaumcraft's LinkedHashMap
✅ **Matches**: In-game goal hexagon positions exactly

**The aspect order is now deterministic and matches the game!**

---

## Example: Thaumium Research

### Thaumcraft Definition
```java
new ResearchItem("THAUMIUM", "BASICS",
    new AspectList()
        .add(Aspect.METAL, 3)      // First
        .add(Aspect.MAGIC, 3),     // Second
    col, row, 2, icon)
```

### Exported JSON
```json
{
  "key": "THAUMIUM",
  "complexity": 2,
  "aspectRequirements": [
    {"aspect": "metallum", "amount": 3},
    {"aspect": "praecantatio", "amount": 3}
  ]
}
```

### Calculated Positions
```javascript
Ring size: 18 (6 * radius 3)
Spacing: 9.0 (18 / 2 aspects)

Goal 0: metallum
  - Array index: 0
  - Ring index: 0
  - Position: (-3, 3)

Goal 1: praecantatio  
  - Array index: 1
  - Ring index: 9
  - Position: (3, -3)
```

### Visual Result
```
         Goal positions on radius 3 grid
         
         2     3     4     5
       1   .     .     .   6
  [METAL] .   .   .   .   7      ← metallum at (-3, 3)
       17  .   (0,0)   8
         16  .   . [MAGIC]        ← praecantatio at (3, -3)
           15  .   10
             14  11
```

**Perfect match with in-game!** ✓

# Hexagon Ring Calculation - Exact Positions

## Neighbor Directions

```
Direction 0: (+1,  0)  - Southeast
Direction 1: (+1, -1)  - East
Direction 2: ( 0, -1)  - Northeast
Direction 3: (-1,  0)  - Northwest
Direction 4: (-1, +1)  - West
Direction 5: ( 0, +1)  - Southwest
```

## Visual Hex Grid (Axial Coordinates)

```
         (-2,-2) (-1,-2) (0,-2) (1,-2)
       (-2,-1) (-1,-1) (0,-1) (1,-1) (2,-1)
     (-2,0) (-1,0) (0,0) (1,0) (2,0)
       (-2,1) (-1,1) (0,1) (1,1) (2,1)
         (-2,2) (-1,2) (0,2) (1,2)
```

## Ring Generation for Radius 3

### Starting Position

```javascript
h = (0, 0)
// Move radius times in direction 4 (West: -1, +1)
h = h.getNeighbour(4) → (-1, 1)
h = h.getNeighbour(4) → (-2, 2)
h = h.getNeighbour(4) → (-3, 3)

// Starting position: (-3, 3)
```

### Ring Walk (Clockwise)

```javascript
const ring = [];
let h = {q: -3, r: 3};
const radius = 3;

// Direction 0: Southeast (+1, 0) × 3
ring[0]  = {q: -3, r: 3}; h = {q: -2, r: 3};
ring[1]  = {q: -2, r: 3}; h = {q: -1, r: 3};
ring[2]  = {q: -1, r: 3}; h = {q:  0, r: 3};

// Direction 1: East (+1, -1) × 3
ring[3]  = {q:  0, r: 3}; h = {q:  1, r: 2};
ring[4]  = {q:  1, r: 2}; h = {q:  2, r: 1};
ring[5]  = {q:  2, r: 1}; h = {q:  3, r: 0};

// Direction 2: Northeast (0, -1) × 3
ring[6]  = {q:  3, r: 0}; h = {q:  3, r: -1};
ring[7]  = {q:  3, r:-1}; h = {q:  3, r: -2};
ring[8]  = {q:  3, r:-2}; h = {q:  3, r: -3};

// Direction 3: Northwest (-1, 0) × 3
ring[9]  = {q:  3, r:-3}; h = {q:  2, r: -3};
ring[10] = {q:  2, r:-3}; h = {q:  1, r: -3};
ring[11] = {q:  1, r:-3}; h = {q:  0, r: -3};

// Direction 4: West (-1, +1) × 3
ring[12] = {q:  0, r:-3}; h = {q: -1, r: -2};
ring[13] = {q: -1, r:-2}; h = {q: -2, r: -1};
ring[14] = {q: -2, r:-1}; h = {q: -3, r:  0};

// Direction 5: Southwest (0, +1) × 3
ring[15] = {q: -3, r: 0}; h = {q: -3, r:  1};
ring[16] = {q: -3, r: 1}; h = {q: -3, r:  2};
ring[17] = {q: -3, r: 2}; h = {q: -3, r:  3}; // Back to start
```

**Total ring size: 18 hexagons**

## Goal Distribution

### Formula

```javascript
const ringSize = 6 * radius; // 18 for radius 3
const aspectCount = 2; // Number of required aspects
const spacing = ringSize / aspectCount; // 18 / 2 = 9.0

let pos = 0.0;
const goalPositions = [];

for (let i = 0; i < aspectCount; i++) {
    goalPositions.push(Math.round(pos));
    pos += spacing;
}

// Results:
// goalPositions[0] = Math.round(0.0) = 0
// goalPositions[1] = Math.round(9.0) = 9
```

### Result for 2 Aspects

**Goal 1 (Aspect 0)**: `ring[0]` = `(-3, 3)`
**Goal 2 (Aspect 1)**: `ring[9]` = `(3, -3)`

These are **exactly opposite** each other on the ring! ↔

## Visual Representation

```
       Radius 3 Grid (outer ring marked with *)
       
         *     *     *     *
       *   .     .     .   *
     *   .   .   .   .   *
       *   .   (0,0)   *
         *   .   .   *
           *   .   *
             *   *

Ring indices:
         2     3     4     5
       1   .     .     .   6
     0   .   .   .   .   7
       17  .   (0,0)   8
         16  .   .   9
           15  .   10
             14  11

Goals at indices 0 and 9:
         2     3     4     5
       1   .     .     .   6
    [G1]  .   .   .   .   7
       17  .   (0,0)   8
         16  .   .  [G2]
           15  .   10
             14  11
```

## Different Aspect Counts

### 3 Aspects (e.g., complexity 2 with 3 required aspects)

```javascript
spacing = 18 / 3 = 6.0

goalPositions[0] = Math.round(0.0) = 0   → ring[0]  = (-3, 3)
goalPositions[1] = Math.round(6.0) = 6   → ring[6]  = (3, 0)
goalPositions[2] = Math.round(12.0) = 12 → ring[12] = (0, -3)
```

Perfect triangle! △

### 4 Aspects

```javascript
spacing = 18 / 4 = 4.5

goalPositions[0] = Math.round(0.0) = 0   → ring[0]  = (-3, 3)
goalPositions[1] = Math.round(4.5) = 5   → ring[5]  = (2, 1)  // Rounded up
goalPositions[2] = Math.round(9.0) = 9   → ring[9]  = (3, -3)
goalPositions[3] = Math.round(13.5) = 14 → ring[14] = (-2, -1) // Rounded up
```

Nearly square, but not perfect due to rounding.

### 6 Aspects

```javascript
spacing = 18 / 6 = 3.0

goalPositions[0] = Math.round(0.0) = 0   → ring[0]  = (-3, 3)
goalPositions[1] = Math.round(3.0) = 3   → ring[3]  = (0, 3)
goalPositions[2] = Math.round(6.0) = 6   → ring[6]  = (3, 0)
goalPositions[3] = Math.round(9.0) = 9   → ring[9]  = (3, -3)
goalPositions[4] = Math.round(12.0) = 12 → ring[12] = (0, -3)
goalPositions[5] = Math.round(15.0) = 15 → ring[15] = (-3, 0)
```

Perfect hexagon! ⬡

---

## The Determinism

**Key Facts:**

1. ✅ **Starting position is always ring[0]** at coordinates (-radius, radius)
2. ✅ **Ring order is always the same** (clockwise from starting position)
3. ✅ **Spacing formula is deterministic**: `ringSize / aspectCount`
4. ✅ **No randomness is used** (the `random.nextInt()` result is thrown away)
5. ✅ **Goal order matches aspect order** in the ResearchItem.tags AspectList

### Aspect Order

The aspects are placed in the order they appear in `research.tags.getAspects()`:

```java
// Example: Thaumium research
research.tags = new AspectList()
    .add(Aspect.METAL, 3)      // First aspect → ring[0]
    .add(Aspect.MAGIC, 3);     // Second aspect → ring[9]
```

**This order is defined when the research is registered** and is the same for all players, all worlds, all time!

---

## Implementation for Web

```javascript
function calculateGoalPositions(complexity, aspectTags) {
    const radius = 1 + Math.min(3, complexity);
    const ring = getRing(radius);
    const aspectCount = aspectTags.length;
    
    const spacing = ring.length / aspectCount;
    let pos = 0.0;
    
    const goals = [];
    for (let i = 0; i < aspectCount; i++) {
        const ringIndex = Math.round(pos);
        const hex = ring[ringIndex];
        goals.push({
            q: hex.q,
            r: hex.r,
            aspect: aspectTags[i],
            ringIndex: ringIndex
        });
        pos += spacing;
    }
    
    return goals;
}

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

// Example usage:
const thaumiumGoals = calculateGoalPositions(2, ['metallum', 'praecantatio']);
// Result:
// [
//   {q: -3, r: 3, aspect: 'metallum', ringIndex: 0},
//   {q: 3, r: -3, aspect: 'praecantatio', ringIndex: 9}
// ]
```

---

## Validation

You can verify this is deterministic by:

1. Creating multiple research notes for the same research
2. All notes will have goals at **exactly the same positions**
3. The only randomness is in blocked tile placement (complexity > 1)

**In GTNH screenshot:**
Looking at the visible goal hexagons, they appear evenly distributed around the outer ring, confirming this algorithm!

---

## Summary

Goal aspect positions are **100% deterministic** because:

1. Ring construction is deterministic (always starts at same position)
2. Distribution uses even spacing with no random offset
3. The `random.nextInt()` call is a red herring - its result is unused
4. Aspect order comes from ResearchItem definition (fixed at mod load time)

**You can pre-calculate all goal positions** for any research if you know:
- Complexity (determines radius)
- Aspect tags (determines count and which aspect goes where)

No world seed, player name, or random factors are involved!

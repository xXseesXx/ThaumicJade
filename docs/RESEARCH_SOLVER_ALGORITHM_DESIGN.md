# Research Puzzle Solver - Algorithm Design

## Problem Statement

**Goal**: Automatically solve Thaumcraft research minigame by connecting all goal aspects on a hexagonal grid.

**Constraints**:
1. **Primary Objective**: Minimize total primal aspect cost
2. **Secondary Objective**: Prefer solutions using primals with higher available stock
3. **Tertiary Objective**: Synthesize missing compound aspects as needed
4. **Grid Constraint**: Hexagons must form valid connections (adjacent, matching aspects)

---

## Problem Space Analysis

### 1. Input Data

**From ResearchNoteData:**
- `hexEntries` - Map of already placed aspects (String "q@r" → HexEntry)
- Required aspects (goals) on the outer ring
- Grid complexity (determines radius)

**From Game Runtime:**
- Aspect decomposition tree (e.g., `vacuos = aer + perditio`)
- Player's available aspect inventory with quantities

**Grid Structure:**
- Hexagonal grid with axial coordinates (q, r)
- 6 neighbors per hex: directions 0-5
- Outer ring at `radius = 1 + min(3, complexity)`
- Goals distributed evenly on ring: `ring[Math.round(i * spacing)]`

### 2. Valid Solution Requirements

A valid solution must:
1. ✅ Place aspects on hexagons forming a connected graph
2. ✅ Connect all goal aspects to the center or to each other
3. ✅ Each connection must have matching aspects on adjacent hexagons
4. ✅ Use only available or synthesizable aspects

### 3. Cost Model

**Primal Cost Calculation:**
```
For compound aspect (e.g., metallum = terra + ordo):
  cost = cost(terra) + cost(ordo)
  
For primal aspect (aer, terra, ignis, aqua, ordo, perditio):
  cost = 1
  
Example:
  metallum = terra + ordo = 1 + 1 = 2 primals
  vacuos = aer + perditio = 1 + 1 = 2 primals
  praecantatio = vacuos + potentia 
                = (aer + perditio) + (ordo + ignis)
                = 1 + 1 + 1 + 1 = 4 primals
```

**Stock Preference:**
```
Given two solutions with equal primal cost:
  Solution A uses: 3×aer, 2×terra (stock: aer=100, terra=50)
  Solution B uses: 2×aer, 3×terra (stock: aer=100, terra=50)
  
  Score A = 3×100 + 2×50 = 400
  Score B = 2×100 + 3×50 = 350
  
  → Prefer Solution A (uses more of high-stock primal)
```

---

## Algorithm Approaches

### Approach 1: Steiner Tree Problem (Exact but NP-Hard)

**Description**: Find minimum-cost tree connecting all goal nodes.

**Pros:**
- Theoretically optimal
- Well-studied problem

**Cons:**
- NP-hard complexity
- Doesn't handle aspect synthesis elegantly
- Overkill for small grids (radius ≤ 4)

**Verdict**: ❌ Too complex for this use case

---

### Approach 2: Greedy Path Merging

**Description**: Connect goals pairwise, then merge overlapping paths.

**Algorithm:**
```
1. Find shortest path between each pair of goals
2. Merge paths with common segments
3. Optimize merged tree
```

**Pros:**
- Simple to implement
- Fast for small graphs

**Cons:**
- May miss global optimum
- Path merging is tricky with aspect constraints

**Verdict**: ⚠️ Possible but suboptimal

---

### Approach 3: Modified A* Multi-Goal Search

**Description**: Extend A* to find paths connecting all goals simultaneously.

**Algorithm:**
```
1. Start from center (0,0)
2. Search state = (current_hex, connected_goals_set, placed_aspects)
3. Expand states by placing compatible aspects on neighbors
4. Goal: state where all goals are connected
5. Heuristic: Manhattan distance to nearest unconnected goal
```

**Pros:**
- Finds optimal solution with good heuristic
- Handles aspect constraints naturally

**Cons:**
- Large state space (exponential in number of goals)
- Complex state representation

**Verdict**: ⚠️ Good but potentially slow

---

### Approach 4: Hierarchical Star Connection (RECOMMENDED)

**Description**: Connect all goals to center (0,0) using optimal paths, leveraging aspect reuse.

**Key Insight**: 
- Research grid has small radius (≤4)
- Goals are on outer ring, center is at (0,0)
- Many optimal solutions exist due to multiple paths

**Algorithm:**

#### Phase 1: Aspect Decomposition Graph
```java
class AspectGraph {
    Map<Aspect, Aspect[]> components;  // aspect → [component1, component2]
    Map<Aspect, Integer> primalCost;   // cached decomposition cost
    
    void buildFromRuntime() {
        for (Aspect a : Aspect.aspects.values()) {
            if (a.isPrimal()) {
                primalCost.put(a, 1);
            } else {
                Aspect[] comp = a.getComponents();
                components.put(a, comp);
                primalCost.put(a, getCost(comp[0]) + getCost(comp[1]));
            }
        }
    }
}
```

#### Phase 2: Pathfinding with Aspect Compatibility
```java
class HexPath {
    List<HexNode> nodes;  // sequence of (q, r, aspect)
    int primalCost;
    Map<Aspect, Integer> primalUsage;  // how many of each primal needed
    
    // Find path from start to goal hex
    // Constraint: each hex must have aspect compatible with next
    static HexPath findPath(Hex start, Hex goal, Aspect requiredAspectAtGoal) {
        PriorityQueue<State> open = new PriorityQueue<>();
        // State = (hex, aspect_placed_here, path_so_far, cost)
        
        // Start with aspects that can lead to goal aspect
        for (Aspect startAspect : getCompatibleAspects(requiredAspectAtGoal)) {
            open.add(new State(start, startAspect, 0));
        }
        
        while (!open.isEmpty()) {
            State current = open.poll();
            
            if (current.hex.equals(goal)) {
                return current.path;
            }
            
            // Expand to neighbors
            for (Hex neighbor : getNeighbors(current.hex)) {
                for (Aspect nextAspect : getCompatibleAspects(current.aspect)) {
                    int cost = current.cost + primalCost.get(nextAspect);
                    open.add(new State(neighbor, nextAspect, cost));
                }
            }
        }
    }
}
```

#### Phase 3: Path Merging & Optimization
```java
class ResearchSolver {
    Solution solve(ResearchNoteData note, Map<Aspect, Integer> availableStock) {
        // 1. Extract goal positions and required aspects
        List<Goal> goals = extractGoals(note);
        
        // 2. Find individual paths from center to each goal
        List<HexPath> paths = new ArrayList<>();
        for (Goal goal : goals) {
            HexPath path = findPath(new Hex(0, 0), goal.hex, goal.aspect);
            paths.add(path);
        }
        
        // 3. Merge overlapping paths (same hex + aspect = reuse)
        Map<String, HexNode> merged = new HashMap<>();
        for (HexPath path : paths) {
            for (HexNode node : path.nodes) {
                String key = node.q + "@" + node.r;
                // If same hex has same aspect in multiple paths, merge
                if (!merged.containsKey(key)) {
                    merged.put(key, node);
                } else if (!merged.get(key).aspect.equals(node.aspect)) {
                    // Conflict: need different aspects at same hex
                    // Try rerouting one path
                    handleConflict(paths, merged, key);
                }
            }
        }
        
        // 4. Calculate total cost
        Map<Aspect, Integer> totalUsage = new HashMap<>();
        for (HexNode node : merged.values()) {
            countPrimals(node.aspect, totalUsage);
        }
        
        int totalCost = totalUsage.values().stream().mapToInt(i -> i).sum();
        
        // 5. Apply stock preference
        double stockScore = 0.0;
        for (Map.Entry<Aspect, Integer> entry : totalUsage.entrySet()) {
            if (entry.getKey().isPrimal()) {
                stockScore += entry.getValue() * availableStock.getOrDefault(entry.getKey(), 0);
            }
        }
        
        return new Solution(merged.values(), totalCost, stockScore);
    }
}
```

#### Phase 4: Aspect Compatibility Check
```java
// Two aspects are compatible if they share a common component in decomposition tree
boolean areCompatible(Aspect a1, Aspect a2) {
    Set<Aspect> primals1 = getAllPrimalComponents(a1);
    Set<Aspect> primals2 = getAllPrimalComponents(a2);
    return !Collections.disjoint(primals1, primals2);
}

Set<Aspect> getAllPrimalComponents(Aspect aspect) {
    if (aspect.isPrimal()) {
        return Set.of(aspect);
    }
    Set<Aspect> primals = new HashSet<>();
    Aspect[] components = aspect.getComponents();
    primals.addAll(getAllPrimalComponents(components[0]));
    primals.addAll(getAllPrimalComponents(components[1]));
    return primals;
}
```

**Pros:**
- ✅ Natural for research grid structure
- ✅ Handles aspect compatibility elegantly
- ✅ Easy to optimize for cost and stock
- ✅ Efficient for small grids (radius ≤ 4)
- ✅ Can handle path conflicts gracefully

**Cons:**
- May not find absolute global optimum
- Requires conflict resolution logic

**Verdict**: ✅ **BEST CHOICE**

---

### Approach 5: Dynamic Programming on Connection Tree

**Description**: Build connection tree bottom-up, caching optimal sub-solutions.

**Algorithm:**
```
DP[subset_of_goals] = min cost to connect goals in subset
Base case: DP[{single_goal}] = cost to reach from center
Transition: DP[S] = min(DP[S1] + DP[S2] + merge_cost) for all splits
```

**Pros:**
- Guarantees optimal solution
- Works for any goal arrangement

**Cons:**
- O(2^n) states where n = number of goals
- Complex implementation
- Overkill for n ≤ 6 typical goals

**Verdict**: ⚠️ Overkill

---

## Recommended Implementation Plan

### Phase 1: Data Structures ✅
```java
class AspectNode {
    Aspect aspect;
    Aspect[] components;  // null for primals
    int primalCost;
    Set<Aspect> primalSet;
}

class HexNode {
    int q, r;
    Aspect aspect;
}

class Goal {
    int q, r;
    Aspect requiredAspect;
    int amount;  // how many connections needed (usually 1)
}

class Solution {
    List<HexNode> placements;
    int totalPrimalCost;
    double stockScore;
    Map<Aspect, Integer> primalUsage;
}
```

### Phase 2: Aspect Graph Builder ✅
```java
class AspectDecomposer {
    static Map<Aspect, AspectNode> buildGraph() {
        Map<Aspect, AspectNode> graph = new HashMap<>();
        for (Aspect aspect : Aspect.aspects.values()) {
            AspectNode node = new AspectNode();
            node.aspect = aspect;
            if (aspect.isPrimal()) {
                node.primalCost = 1;
                node.primalSet = Set.of(aspect);
            } else {
                Aspect[] comp = aspect.getComponents();
                node.components = comp;
                AspectNode c1 = graph.get(comp[0]);
                AspectNode c2 = graph.get(comp[1]);
                node.primalCost = c1.primalCost + c2.primalCost;
                node.primalSet = union(c1.primalSet, c2.primalSet);
            }
            graph.put(aspect, node);
        }
        return graph;
    }
}
```

### Phase 3: Hexagonal Grid Utilities ✅
```java
class HexUtils {
    static final int[][] NEIGHBORS = {
        {1, 0}, {1, -1}, {0, -1}, {-1, 0}, {-1, 1}, {0, 1}
    };
    
    static List<Hex> getNeighbors(int q, int r) {
        List<Hex> neighbors = new ArrayList<>();
        for (int[] dir : NEIGHBORS) {
            neighbors.add(new Hex(q + dir[0], r + dir[1]));
        }
        return neighbors;
    }
    
    static int distance(int q1, int r1, int q2, int r2) {
        // Cube coordinates: x + y + z = 0
        int x1 = q1, z1 = r1, y1 = -x1 - z1;
        int x2 = q2, z2 = r2, y2 = -x2 - z2;
        return (Math.abs(x1 - x2) + Math.abs(y1 - y2) + Math.abs(z1 - z2)) / 2;
    }
}
```

### Phase 4: Pathfinding with Aspect Constraints ✅
```java
class ResearchPathfinder {
    HexPath findPath(Hex start, Hex goal, Aspect goalAspect, 
                     Map<String, Aspect> occupied, AspectGraph aspectGraph) {
        
        PriorityQueue<PathState> open = new PriorityQueue<>(
            Comparator.comparingInt(s -> s.cost + s.heuristic)
        );
        
        Set<String> closed = new HashSet<>();
        
        // Try all aspects compatible with goal
        for (Aspect startAspect : getCompatibleAspects(goalAspect, aspectGraph)) {
            PathState initial = new PathState();
            initial.hex = start;
            initial.aspect = startAspect;
            initial.cost = aspectGraph.get(startAspect).primalCost;
            initial.heuristic = HexUtils.distance(start, goal);
            initial.path = List.of(new HexNode(start.q, start.r, startAspect));
            open.add(initial);
        }
        
        while (!open.isEmpty()) {
            PathState current = open.poll();
            String key = current.hex.q + "@" + current.hex.r + ":" + current.aspect.getTag();
            
            if (closed.contains(key)) continue;
            closed.add(key);
            
            // Reached goal?
            if (current.hex.equals(goal)) {
                return new HexPath(current.path, current.cost);
            }
            
            // Expand neighbors
            for (Hex neighbor : HexUtils.getNeighbors(current.hex.q, current.hex.r)) {
                String hexKey = neighbor.q + "@" + neighbor.r;
                
                // Skip occupied hexes
                if (occupied.containsKey(hexKey)) continue;
                
                // Try aspects compatible with current aspect
                for (Aspect nextAspect : getCompatibleAspects(current.aspect, aspectGraph)) {
                    PathState next = new PathState();
                    next.hex = neighbor;
                    next.aspect = nextAspect;
                    next.cost = current.cost + aspectGraph.get(nextAspect).primalCost;
                    next.heuristic = HexUtils.distance(neighbor, goal);
                    next.path = new ArrayList<>(current.path);
                    next.path.add(new HexNode(neighbor.q, neighbor.r, nextAspect));
                    open.add(next);
                }
            }
        }
        
        return null; // No path found
    }
    
    Set<Aspect> getCompatibleAspects(Aspect aspect, AspectGraph graph) {
        // Return all aspects that share at least one primal component
        AspectNode node = graph.get(aspect);
        Set<Aspect> compatible = new HashSet<>();
        
        for (Aspect candidate : Aspect.aspects.values()) {
            AspectNode candNode = graph.get(candidate);
            if (!Collections.disjoint(node.primalSet, candNode.primalSet)) {
                compatible.add(candidate);
            }
        }
        
        return compatible;
    }
}
```

### Phase 5: Solution Merger & Optimizer ✅
```java
class SolutionMerger {
    Solution merge(List<HexPath> paths, Map<Aspect, Integer> availableStock) {
        Map<String, HexNode> merged = new HashMap<>();
        
        // First pass: merge all paths
        for (HexPath path : paths) {
            for (HexNode node : path.nodes) {
                String key = node.q + "@" + node.r;
                if (!merged.containsKey(key)) {
                    merged.put(key, node);
                } else {
                    // Conflict: different aspect at same hex
                    // Choose cheaper aspect
                    HexNode existing = merged.get(key);
                    if (aspectGraph.get(node.aspect).primalCost < 
                        aspectGraph.get(existing.aspect).primalCost) {
                        merged.put(key, node);
                    }
                }
            }
        }
        
        // Calculate costs
        Map<Aspect, Integer> primalUsage = new HashMap<>();
        for (HexNode node : merged.values()) {
            countPrimals(node.aspect, primalUsage);
        }
        
        int totalCost = primalUsage.values().stream()
            .filter(a -> a.isPrimal())
            .mapToInt(Integer::intValue)
            .sum();
        
        double stockScore = primalUsage.entrySet().stream()
            .filter(e -> e.getKey().isPrimal())
            .mapToDouble(e -> e.getValue() * availableStock.getOrDefault(e.getKey(), 0))
            .sum();
        
        return new Solution(merged.values(), totalCost, stockScore, primalUsage);
    }
}
```

---

## Algorithm Complexity Analysis

**Time Complexity:**
- Aspect graph building: O(A) where A = number of aspects (~50)
- Pathfinding per goal: O(H × A × log(H×A)) where H = hex count (~50 for radius 4)
- Total: O(G × H × A × log(H×A)) where G = goals (~2-6)
- **Worst case: ~50,000 operations** - perfectly acceptable

**Space Complexity:**
- O(H × A) for search states
- **~2,500 states** - no problem

---

## Edge Cases to Handle

1. **No valid solution exists**: Return error message
2. **Multiple optimal solutions**: Pick one with best stock score
3. **Insufficient aspects**: Auto-synthesize from available primals
4. **Pre-placed hexes**: Integrate into pathfinding
5. **Path conflicts**: Reroute or find alternative aspect choices

---

## Testing Strategy

### Unit Tests:
1. Aspect decomposition (metallum → terra + ordo → 2 primals)
2. Hexagonal distance calculation
3. Neighbor finding
4. Aspect compatibility check

### Integration Tests:
1. Simple research (2 goals, radius 3)
2. Complex research (6 goals, radius 4)
3. Pre-placed aspects
4. Limited aspect availability

### Validation:
- Compare solutions to manual optimal play
- Verify all goals are connected
- Verify no invalid aspect placements

---

## Next Steps

1. ✅ Implement AspectDecomposer
2. ✅ Implement HexUtils
3. ✅ Implement ResearchPathfinder
4. ✅ Implement SolutionMerger
5. ✅ Integrate into ResearchTableOverlayHandler
6. ✅ Test with real research notes
7. ✅ Optimize based on performance profiling

**Ready to implement!** 🚀

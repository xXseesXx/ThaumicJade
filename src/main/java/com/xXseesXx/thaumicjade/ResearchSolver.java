package com.xXseesXx.thaumicjade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.lib.research.ResearchManager;
import thaumcraft.common.lib.research.ResearchNoteData;

/**
 * Solves Thaumcraft research puzzles optimally by connecting goal aspects
 * with minimum primal cost, preferring aspects with higher available stock.
 */
public class ResearchSolver {

    // ==================== Data Structures ====================

    /** Node in aspect decomposition graph */
    public static class AspectNode {

        public Aspect aspect;
        public Aspect[] components; // null for primals
        public int primalCost; // 1 for primals, sum of components for compounds
        public Set<Aspect> primalSet; // all primal components (recursive)

        public AspectNode(Aspect aspect) {
            this.aspect = aspect;
            this.components = aspect.getComponents();
            this.primalSet = new HashSet<>();
        }

        public boolean isPrimal() {
            return components == null || components.length == 0;
        }
    }

    /** Hexagon coordinate (axial system) */
    public static class Hex {

        public int q, r;

        public Hex(int q, int r) {
            this.q = q;
            this.r = r;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Hex)) return false;
            Hex h = (Hex) o;
            return q == h.q && r == h.r;
        }

        @Override
        public int hashCode() {
            return Objects.hash(q, r);
        }

        @Override
        public String toString() {
            return q + ":" + r;
        }

        public String toKey() {
            return q + ":" + r;
        }
    }

    /** Hexagon with aspect placed on it */
    public static class HexNode {

        public int q, r;
        public Aspect aspect;

        public HexNode(int q, int r, Aspect aspect) {
            this.q = q;
            this.r = r;
            this.aspect = aspect;
        }

        public Hex toHex() {
            return new Hex(q, r);
        }

        @Override
        public String toString() {
            return aspect.getTag() + ":(" + q + "," + r + ")";
        }
    }

    /** Goal aspect position on outer ring */
    public static class Goal {

        public Hex hex;
        public Aspect aspect;
        public int amount;

        public Goal(Hex hex, Aspect aspect, int amount) {
            this.hex = hex;
            this.aspect = aspect;
            this.amount = amount;
        }
    }

    /** Search state for pathfinding */
    private static class PathState implements Comparable<PathState> {

        Hex hex;
        Aspect aspect;
        int cost;
        int heuristic;
        List<HexNode> path;

        public PathState(Hex hex, Aspect aspect, int cost, int heuristic, List<HexNode> path) {
            this.hex = hex;
            this.aspect = aspect;
            this.cost = cost;
            this.heuristic = heuristic;
            this.path = path;
        }

        @Override
        public int compareTo(PathState other) {
            int fThis = this.cost + this.heuristic;
            int fOther = other.cost + other.heuristic;
            return Integer.compare(fThis, fOther);
        }

        public String getStateKey() {
            return hex.toKey() + ":" + aspect.getTag();
        }
    }

    /** Complete solution */
    public static class Solution {

        public List<HexNode> placements;
        public int totalPrimalCost;
        public double stockScore;
        public Map<Aspect, Integer> primalUsage;

        public Solution(List<HexNode> placements, int totalPrimalCost, double stockScore,
            Map<Aspect, Integer> primalUsage) {
            this.placements = placements;
            this.totalPrimalCost = totalPrimalCost;
            this.stockScore = stockScore;
            this.primalUsage = primalUsage;
        }

        @Override
        public String toString() {
            return String.format(
                "Solution[cost=%d, stockScore=%.1f, placements=%d]",
                totalPrimalCost,
                stockScore,
                placements.size());
        }
    }

    // ==================== Core Algorithm ====================

    private Map<Aspect, AspectNode> aspectGraph;

    public ResearchSolver() {
        buildAspectGraph();
    }

    /** Build decomposition graph for all aspects */
    private void buildAspectGraph() {
        aspectGraph = new HashMap<>();

        // Process aspects in dependency order (primals first)
        List<Aspect> sortedAspects = new ArrayList<>(Aspect.aspects.values());

        // Sort: primals first, then by component depth
        sortedAspects.sort((a, b) -> {
            boolean aPrimal = a.getComponents() == null || a.getComponents().length == 0;
            boolean bPrimal = b.getComponents() == null || b.getComponents().length == 0;
            if (aPrimal && !bPrimal) return -1;
            if (!aPrimal && bPrimal) return 1;
            return 0;
        });

        for (Aspect aspect : sortedAspects) {
            AspectNode node = new AspectNode(aspect);

            if (node.isPrimal()) {
                node.primalCost = 1;
                node.primalSet.add(aspect);
            } else {
                Aspect[] comps = aspect.getComponents();
                if (comps != null && comps.length >= 2) {
                    AspectNode comp1 = aspectGraph.get(comps[0]);
                    AspectNode comp2 = aspectGraph.get(comps[1]);

                    if (comp1 != null && comp2 != null) {
                        node.primalCost = comp1.primalCost + comp2.primalCost;
                        node.primalSet.addAll(comp1.primalSet);
                        node.primalSet.addAll(comp2.primalSet);
                    } else {
                        // Fallback if components not yet processed
                        node.primalCost = 2;
                        System.err.println("[ResearchSolver] Warning: components not ready for " + aspect.getTag());
                    }
                } else {
                    // Treat as primal if no components
                    node.primalCost = 1;
                    node.primalSet.add(aspect);
                }
            }

            aspectGraph.put(aspect, node);
        }

        System.out.println("[ResearchSolver] Built aspect graph with " + aspectGraph.size() + " aspects");
    }

    /** Main solve method */
    public Solution solve(ResearchNoteData note, AspectList availableAspects) {
        // Extract goals from note
        List<Goal> goals = extractGoals(note);

        System.out.println("[ResearchSolver] Total hexEntries in note: " + note.hexEntries.size());

        if (goals.isEmpty()) {
            System.out.println("[ResearchSolver] No goals to connect");
            return new Solution(new ArrayList<>(), 0, 0.0, new HashMap<>());
        }

        System.out.println("[ResearchSolver] Found " + goals.size() + " goals");
        for (Goal g : goals) {
            System.out.println("[ResearchSolver]   Goal: " + g.aspect.getTag() + " at " + g.hex);
        }

        // Get occupied hexes from existing placements (but NOT the goals themselves)
        Map<String, Aspect> occupied = new HashMap<>();
        for (Map.Entry<String, ResearchManager.HexEntry> entry : note.hexEntries.entrySet()) {
            ResearchManager.HexEntry hex = entry.getValue();
            // Only mark as occupied if it's NOT a goal (type != 1)
            if (hex.type != 1) {
                occupied.put(entry.getKey(), hex.aspect);
            }
        }

        System.out.println("[ResearchSolver] Occupied (non-goal) hexes: " + occupied.size());

        // If only one goal, just return it
        if (goals.size() == 1) {
            List<HexNode> singleNode = new ArrayList<>();
            Goal g = goals.get(0);
            singleNode.add(new HexNode(g.hex.q, g.hex.r, g.aspect));
            return new Solution(singleNode, 0, 0.0, new HashMap<>());
        }

        // Find path between first two goals (simple approach for now)
        Goal goal1 = goals.get(0);
        Goal goal2 = goals.get(1);

        System.out.println(
            "[ResearchSolver] Finding path from " + goal1.aspect
                .getTag() + " at " + goal1.hex + " to " + goal2.aspect.getTag() + " at " + goal2.hex);

        List<HexNode> path = findPath(goal1.hex, goal2.hex, goal2.aspect, occupied);

        if (path == null || path.isEmpty()) {
            System.err.println("[ResearchSolver] No path found between goals!");
            return null;
        }

        System.out.println("[ResearchSolver] Found path with " + path.size() + " hexes");

        // For now, just return this single path
        List<List<HexNode>> paths = new ArrayList<>();
        paths.add(path);

        // Merge paths and calculate costs
        return mergePaths(paths, availableAspects);
    }

    /** Extract goal aspects and positions from note */
    private List<Goal> extractGoals(ResearchNoteData note) {
        List<Goal> goals = new ArrayList<>();

        // Goals are the hexEntries with type == 1
        for (Map.Entry<String, ResearchManager.HexEntry> entry : note.hexEntries.entrySet()) {
            ResearchManager.HexEntry hex = entry.getValue();
            if (hex.type == 1) {
                String[] parts = entry.getKey()
                    .split(":");
                int q = Integer.parseInt(parts[0]);
                int r = Integer.parseInt(parts[1]);
                goals.add(new Goal(new Hex(q, r), hex.aspect, 1));
            }
        }

        return goals;
    }

    /** Find path from start to goal using A* with aspect constraints */
    private List<HexNode> findPath(Hex start, Hex goal, Aspect goalAspect, Map<String, Aspect> occupied) {
        System.out.println(
            "[ResearchSolver] Pathfinding from " + start + " to " + goal + " for aspect " + goalAspect.getTag());

        // Priority queue for A*
        PriorityQueue<PathState> open = new PriorityQueue<>();
        Set<String> closed = new HashSet<>();

        // Get aspects compatible with goal
        Set<Aspect> compatibleWithGoal = getCompatibleAspects(goalAspect);
        System.out.println(
            "[ResearchSolver] Found " + compatibleWithGoal.size() + " aspects compatible with " + goalAspect.getTag());

        if (compatibleWithGoal.isEmpty()) {
            System.err.println("[ResearchSolver] No compatible aspects found for goal!");
            return null;
        }

        // Initialize search with compatible starting aspects
        for (Aspect startAspect : compatibleWithGoal) {
            int cost = aspectGraph.get(startAspect).primalCost;
            int h = hexDistance(start, goal);
            List<HexNode> initialPath = new ArrayList<>();
            initialPath.add(new HexNode(start.q, start.r, startAspect));
            open.add(new PathState(start, startAspect, cost, h, initialPath));
        }

        System.out.println("[ResearchSolver] Starting A* search with " + open.size() + " initial states");

        int iterations = 0;
        int maxIterations = 10000; // Safety limit

        while (!open.isEmpty() && iterations < maxIterations) {
            PathState current = open.poll();
            String stateKey = current.getStateKey();

            if (closed.contains(stateKey)) continue;
            closed.add(stateKey);
            iterations++;

            // Reached goal?
            if (current.hex.equals(goal)) {
                System.out.println(
                    "[ResearchSolver] Found path after " + iterations + " iterations, length=" + current.path.size());
                return current.path;
            }

            // Expand to neighbors
            List<Hex> neighbors = getNeighbors(current.hex);

            if (iterations == 1) {
                System.out.println(
                    "[ResearchSolver] Iteration 1: expanding from " + current.hex
                        + ", found "
                        + neighbors.size()
                        + " neighbors");
            }

            for (Hex neighbor : neighbors) {
                String hexKey = neighbor.toKey();

                // Skip occupied hexes (except goal)
                if (!neighbor.equals(goal) && occupied.containsKey(hexKey)) {
                    if (iterations == 1) {
                        System.out.println("[ResearchSolver]   Neighbor " + neighbor + " is OCCUPIED, skipping");
                    }
                    continue;
                }

                // Try aspects compatible with current aspect
                Set<Aspect> nextAspects = getCompatibleAspects(current.aspect);

                if (iterations == 1) {
                    // Debug first iteration
                    System.out.println(
                        "[ResearchSolver]   Neighbor " + neighbor
                            + " is FREE, compatible aspects="
                            + nextAspects.size());
                }

                for (Aspect nextAspect : nextAspects) {
                    int nextCost = current.cost + aspectGraph.get(nextAspect).primalCost;
                    int nextH = hexDistance(neighbor, goal);

                    List<HexNode> nextPath = new ArrayList<>(current.path);
                    nextPath.add(new HexNode(neighbor.q, neighbor.r, nextAspect));

                    open.add(new PathState(neighbor, nextAspect, nextCost, nextH, nextPath));
                }
            }
        }

        System.err
            .println("[ResearchSolver] No path found after " + iterations + " iterations, closed=" + closed.size());
        return null; // No path found
    }

    /** Get all aspects compatible with given aspect (share primal components) */
    private Set<Aspect> getCompatibleAspects(Aspect aspect) {
        Set<Aspect> compatible = new HashSet<>();
        AspectNode node = aspectGraph.get(aspect);

        if (node == null) return compatible;

        for (Map.Entry<Aspect, AspectNode> entry : aspectGraph.entrySet()) {
            AspectNode candidate = entry.getValue();

            // Check if they share any primal components
            boolean sharesComponent = false;
            for (Aspect primal : node.primalSet) {
                if (candidate.primalSet.contains(primal)) {
                    sharesComponent = true;
                    break;
                }
            }

            if (sharesComponent) {
                compatible.add(entry.getKey());
            }
        }

        return compatible;
    }

    /** Merge multiple paths into single solution */
    private Solution mergePaths(List<List<HexNode>> paths, AspectList availableAspects) {
        Map<String, HexNode> merged = new HashMap<>();

        // Merge all paths (reuse hexes with same aspect)
        for (List<HexNode> path : paths) {
            for (HexNode node : path) {
                String key = node.toHex()
                    .toKey();

                if (!merged.containsKey(key)) {
                    merged.put(key, node);
                } else {
                    HexNode existing = merged.get(key);
                    // If different aspects at same hex, keep cheaper one
                    if (!existing.aspect.equals(node.aspect)) {
                        AspectNode existingNode = aspectGraph.get(existing.aspect);
                        AspectNode newNode = aspectGraph.get(node.aspect);
                        if (newNode.primalCost < existingNode.primalCost) {
                            merged.put(key, node);
                        }
                    }
                }
            }
        }

        // Calculate total primal usage
        Map<Aspect, Integer> primalUsage = new HashMap<>();
        for (HexNode node : merged.values()) {
            countPrimals(node.aspect, primalUsage);
        }

        // Calculate total cost
        int totalCost = 0;
        for (Map.Entry<Aspect, Integer> entry : primalUsage.entrySet()) {
            totalCost += entry.getValue();
        }

        // Calculate stock score (prefer using primals with higher stock)
        double stockScore = 0.0;
        for (Map.Entry<Aspect, Integer> entry : primalUsage.entrySet()) {
            Aspect primal = entry.getKey();
            int used = entry.getValue();
            int available = availableAspects.getAmount(primal);
            stockScore += used * available;
        }

        return new Solution(new ArrayList<>(merged.values()), totalCost, stockScore, primalUsage);
    }

    /** Recursively count primal components of an aspect */
    private void countPrimals(Aspect aspect, Map<Aspect, Integer> primalUsage) {
        AspectNode node = aspectGraph.get(aspect);
        if (node == null) return;

        if (node.isPrimal()) {
            primalUsage.put(aspect, primalUsage.getOrDefault(aspect, 0) + 1);
        } else {
            if (node.components != null && node.components.length >= 2) {
                countPrimals(node.components[0], primalUsage);
                countPrimals(node.components[1], primalUsage);
            }
        }
    }

    // ==================== Hex Grid Utilities ====================

    private static final int[][] NEIGHBOR_OFFSETS = { { 1, 0 }, // Southeast
        { 1, -1 }, // East
        { 0, -1 }, // Northeast
        { -1, 0 }, // Northwest
        { -1, 1 }, // West
        { 0, 1 } // Southwest
    };

    /** Get 6 neighbors of a hex */
    private List<Hex> getNeighbors(Hex hex) {
        List<Hex> neighbors = new ArrayList<>();
        for (int[] offset : NEIGHBOR_OFFSETS) {
            neighbors.add(new Hex(hex.q + offset[0], hex.r + offset[1]));
        }
        return neighbors;
    }

    /** Calculate hexagonal distance between two hexes */
    private int hexDistance(Hex a, Hex b) {
        // Convert to cube coordinates
        int x1 = a.q;
        int z1 = a.r;
        int y1 = -x1 - z1;

        int x2 = b.q;
        int z2 = b.r;
        int y2 = -x2 - z2;

        return (Math.abs(x1 - x2) + Math.abs(y1 - y2) + Math.abs(z1 - z2)) / 2;
    }
}

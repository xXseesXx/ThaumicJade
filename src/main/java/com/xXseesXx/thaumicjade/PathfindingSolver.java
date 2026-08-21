package com.xXseesXx.thaumicjade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.lib.research.ResearchManager;
import thaumcraft.common.lib.research.ResearchNoteData;

/**
 * Research solver using A* pathfinding with parent/child aspect connections.
 */
public class PathfindingSolver {

    private static final int MAX_RADIUS = 4;

    public static class Solution {

        public List<Placement> placements;

        public Solution(List<Placement> placements) {
            this.placements = placements;
        }
    }

    public static class Placement {

        public int q, r;
        public Aspect aspect;

        public Placement(int q, int r, Aspect aspect) {
            this.q = q;
            this.r = r;
            this.aspect = aspect;
        }
    }

    private static class Hex {

        int q, r;

        Hex(int q, int r) {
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

        String key() {
            return q + ":" + r;
        }

        int distance(Hex other) {
            int x1 = q, z1 = r, y1 = -x1 - z1;
            int x2 = other.q, z2 = other.r, y2 = -x2 - z2;
            return (Math.abs(x1 - x2) + Math.abs(y1 - y2) + Math.abs(z1 - z2)) / 2;
        }

        List<Hex> neighbors() {
            return Arrays.asList(
                new Hex(q + 1, r),
                new Hex(q + 1, r - 1),
                new Hex(q, r - 1),
                new Hex(q - 1, r),
                new Hex(q - 1, r + 1),
                new Hex(q, r + 1));
        }
    }

    private static class Goal {

        Hex hex;
        Aspect aspect;

        Goal(Hex hex, Aspect aspect) {
            this.hex = hex;
            this.aspect = aspect;
        }
    }

    private static class State implements Comparable<State> {

        Hex hex;
        Aspect aspect;
        int cost;
        int heuristic;
        State parent;

        State(Hex hex, Aspect aspect, int cost, int heuristic, State parent) {
            this.hex = hex;
            this.aspect = aspect;
            this.cost = cost;
            this.heuristic = heuristic;
            this.parent = parent;
        }

        int totalCost() {
            return cost + heuristic;
        }

        @Override
        public int compareTo(State o) {
            return Integer.compare(totalCost(), o.totalCost());
        }
    }

    private Map<String, Integer> aspectStock;
    private Set<String> discoveredAspects;

    public Solution solve(ResearchNoteData note, Map<String, Integer> aspectStock, Set<String> discoveredAspects) {
        this.aspectStock = aspectStock;
        this.discoveredAspects = discoveredAspects;

        // Build the solution
        Solution solution = buildSolution(note);

        // Validate we have all required aspects (legit mode only)
        if (Config.legitMode && !solution.placements.isEmpty()) {
            if (!validateSolutionAspects(solution)) {
                System.err.println("[PathfindingSolver] Solution requires aspects not available!");
                return new Solution(new ArrayList<>());
            }
        }

        return solution;
    }

    /**
     * Validate that all aspects in the solution can be obtained.
     * Returns true if all aspects are available (from stock or synthesis).
     */
    private boolean validateSolutionAspects(Solution solution) {
        Map<String, Integer> required = new HashMap<>();

        // Count how many of each aspect we need
        for (Placement p : solution.placements) {
            String tag = p.aspect.getTag();
            required.put(tag, required.getOrDefault(tag, 0) + 1);
        }

        System.out.println("[PathfindingSolver] Validating solution requires " + required.size() + " aspect types");

        // Calculate total cost recursively (flattens to primals)
        Map<String, Integer> totalCost = new HashMap<>();
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            Aspect aspect = Aspect.getAspect(entry.getKey());
            if (aspect == null) {
                System.err.println("[PathfindingSolver] Unknown aspect: " + entry.getKey());
                return false;
            }

            addAspectCost(aspect, entry.getValue(), totalCost);
        }

        // Check if we have enough of each aspect
        for (Map.Entry<String, Integer> entry : totalCost.entrySet()) {
            String tag = entry.getKey();
            int needed = entry.getValue();
            int available = aspectStock.getOrDefault(tag, 0);

            if (available < needed) {
                System.err.println("[PathfindingSolver] Need " + needed + "x " + tag + " but only have " + available);
                return false;
            } else {
                System.out.println("[PathfindingSolver] Need " + needed + "x " + tag + " (have " + available + ")");
            }
        }

        System.out.println("[PathfindingSolver] Solution validation passed!");
        return true;
    }

    /**
     * Add the cost of N instances of an aspect to the total cost map.
     * Recursively expands compound aspects into their components.
     */
    private void addAspectCost(Aspect aspect, int count, Map<String, Integer> totalCost) {
        Aspect[] components = aspect.getComponents();

        if (components == null || components.length == 0) {
            // Primal aspect - add directly
            String tag = aspect.getTag();
            totalCost.put(tag, totalCost.getOrDefault(tag, 0) + count);
        } else {
            // Compound aspect - check if we have any in stock
            String tag = aspect.getTag();
            int inStock = aspectStock.getOrDefault(tag, 0);
            int fromStock = Math.min(inStock, count);
            int needToSynth = count - fromStock;

            // Use what we have from stock
            if (fromStock > 0) {
                totalCost.put(tag, totalCost.getOrDefault(tag, 0) + fromStock);
            }

            // Synthesize the rest
            if (needToSynth > 0) {
                addAspectCost(components[0], needToSynth, totalCost);
                addAspectCost(components[1], needToSynth, totalCost);
            }
        }
    }

    private Solution buildSolution(ResearchNoteData note) {
        // Extract goals and available hexes
        List<Goal> goals = new ArrayList<>();
        Set<String> occupied = new HashSet<>();
        Map<String, Aspect> alreadyPlaced = new HashMap<>(); // Track pre-existing placements

        System.out.println("[PathfindingSolver] === Hex Analysis ===");
        for (Map.Entry<String, ResearchManager.HexEntry> entry : note.hexEntries.entrySet()) {
            ResearchManager.HexEntry hex = entry.getValue();

            boolean inPlaceableHexes = note.hexes.containsKey(entry.getKey());

            System.out.println(
                "[PathfindingSolver] Hex " + entry.getKey()
                    + ": type="
                    + hex.type
                    + ", aspect="
                    + (hex.aspect != null ? hex.aspect.getTag() : "null")
                    + ", placeable="
                    + inPlaceableHexes);

            if (hex.type == 1) {
                // Goal - target aspect to connect
                if (hex.aspect != null) {
                    String[] parts = entry.getKey()
                        .split(":");
                    goals.add(new Goal(new Hex(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])), hex.aspect));
                } else {
                    System.err.println("[PathfindingSolver] Goal hex has null aspect at " + entry.getKey());
                }
            } else if (!inPlaceableHexes) {
                // Not in note.hexes = blocked (no UI circle, can't place here)
                occupied.add(entry.getKey());
            } else if (hex.type == 2) {
                // Already placed by player - add to network!
                occupied.add(entry.getKey());
                if (hex.aspect != null) {
                    alreadyPlaced.put(entry.getKey(), hex.aspect);
                    System.out.println(
                        "[PathfindingSolver] Found pre-placed aspect: " + hex.aspect.getTag()
                            + " at "
                            + entry.getKey());
                }
            } else if (hex.type != 0) {
                // Other non-placeable type
                occupied.add(entry.getKey());
            }
            // If in note.hexes AND type == 0: it's placeable!
        }

        System.out.println(
            "[PathfindingSolver] Found " + goals
                .size() + " goals, " + occupied.size() + " occupied/blocked, " + alreadyPlaced.size() + " pre-placed");

        if (goals.size() < 2) {
            return new Solution(new ArrayList<>());
        }

        // Use Minimum Spanning Tree to connect all goals into one network
        List<Placement> allPlacements = new ArrayList<>();
        Set<Integer> connectedGoals = new HashSet<>();
        Map<String, Aspect> placedAspects = new HashMap<>(); // Track network

        // Initialize network with pre-existing placements
        placedAspects.putAll(alreadyPlaced);

        // Check if any goals are already connected through existing placements
        for (int i = 0; i < goals.size(); i++) {
            Goal goal = goals.get(i);
            if (isGoalConnectedToNetwork(goal, placedAspects)) {
                connectedGoals.add(i);
                placedAspects.put(goal.hex.key(), goal.aspect);
                System.out.println(
                    "[PathfindingSolver] Goal " + goal.aspect.getTag() + " already connected via existing placements");
            }
        }

        // Start with first unconnected goal if no goals are connected yet
        if (connectedGoals.isEmpty()) {
            connectedGoals.add(0);
            Goal firstGoal = goals.get(0);
            placedAspects.put(firstGoal.hex.key(), firstGoal.aspect);
        }

        while (connectedGoals.size() < goals.size()) {
            // Find cheapest connection from ANY part of network to unconnected goal
            List<Placement> bestPath = null;
            int bestCost = Integer.MAX_VALUE;
            int bestGoalIdx = -1;

            // Try each unconnected goal
            for (int i = 0; i < goals.size(); i++) {
                if (connectedGoals.contains(i)) continue;

                Goal targetGoal = goals.get(i);

                // Try connecting from EACH hex in our network (not just goals!)
                for (Map.Entry<String, Aspect> entry : placedAspects.entrySet()) {
                    String[] parts = entry.getKey()
                        .split(":");
                    Hex hex = new Hex(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                    Goal fromNetwork = new Goal(hex, entry.getValue());

                    List<Placement> path = findPath(fromNetwork, targetGoal, occupied);
                    if (path != null) {
                        int cost = calculatePathCost(path);
                        if (cost < bestCost) {
                            bestCost = cost;
                            bestPath = path;
                            bestGoalIdx = i;
                        }
                    }
                }
            }

            if (bestPath == null) {
                System.err.println("[PathfindingSolver] Cannot connect all goals!");
                break;
            }

            System.out.println(
                "[PathfindingSolver] Connecting goal " + goals.get(bestGoalIdx).aspect
                    .getTag() + " with cost " + bestCost + " (" + bestPath.size() + " placements)");

            // Add new placements to network
            for (Placement p : bestPath) {
                String key = p.q + ":" + p.r;
                if (!placedAspects.containsKey(key)) {
                    allPlacements.add(p);
                    placedAspects.put(key, p.aspect);
                    occupied.add(key);
                }
            }

            // Mark goal as connected and add to network
            connectedGoals.add(bestGoalIdx);
            Goal newGoal = goals.get(bestGoalIdx);
            placedAspects.put(newGoal.hex.key(), newGoal.aspect);
        }

        System.out.println("[PathfindingSolver] Total placements: " + allPlacements.size());
        return new Solution(allPlacements);
    }

    private int calculatePathCost(List<Placement> path) {
        int total = 0;
        for (Placement p : path) {
            total += getAspectCost(p.aspect);
        }
        return total;
    }

    /**
     * A* pathfinding from start goal to end goal.
     */
    private List<Placement> findPath(Goal start, Goal end, Set<String> occupied) {
        PriorityQueue<State> open = new PriorityQueue<>();
        Map<String, Integer> bestCost = new HashMap<>();

        // Start from a neighbor of the start goal (can't place on goal itself)
        for (Hex neighbor : start.hex.neighbors()) {
            if (occupied.contains(neighbor.key())) continue;
            if (!inBounds(neighbor)) continue;

            // Find aspects that connect to start goal
            for (Aspect aspect : getConnectingAspects(start.aspect)) {
                int cost = getAspectCost(aspect);
                int h = neighbor.distance(end.hex);
                open.add(new State(neighbor, aspect, cost, h, null));
            }
        }

        while (!open.isEmpty()) {
            State current = open.poll();

            // Check if we reached the end goal (adjacent to it)
            if (current.hex.distance(end.hex) == 1) {
                // Check if current aspect connects to end goal
                if (canConnect(current.aspect, end.aspect)) {
                    return reconstructPath(current);
                }
            }

            String key = current.hex.key() + ":" + current.aspect.getTag();
            if (bestCost.containsKey(key) && bestCost.get(key) <= current.cost) {
                continue;
            }
            bestCost.put(key, current.cost);

            // Explore neighbors
            for (Hex neighbor : current.hex.neighbors()) {
                if (occupied.contains(neighbor.key())) continue;
                if (!inBounds(neighbor)) continue;

                // Try aspects that connect to current aspect
                for (Aspect nextAspect : getConnectingAspects(current.aspect)) {
                    int newCost = current.cost + getAspectCost(nextAspect);
                    int h = neighbor.distance(end.hex);
                    open.add(new State(neighbor, nextAspect, newCost, h, current));
                }
            }
        }

        return null;
    }

    /**
     * Get aspects that can connect to the given aspect (parents + children).
     * Only returns aspects that the player has discovered.
     * In legit mode, also checks if the aspect is available in stock or can be synthesized.
     */
    private List<Aspect> getConnectingAspects(Aspect aspect) {
        List<Aspect> result = new ArrayList<>();

        // Add parents (components)
        Aspect[] components = aspect.getComponents();
        if (components != null) {
            for (Aspect parent : components) {
                if (discoveredAspects.contains(parent.getTag()) && canUseAspect(parent)) {
                    result.add(parent);
                }
            }
        }

        // Add children (aspects that have this as a component)
        for (Aspect candidate : Aspect.aspects.values()) {
            if (!discoveredAspects.contains(candidate.getTag())) {
                continue; // Skip unknown aspects
            }

            // Check if can be used (from stock or via synthesis)
            if (!canUseAspect(candidate)) {
                continue; // Skip aspects that can't be obtained
            }

            Aspect[] candComponents = candidate.getComponents();
            if (candComponents != null) {
                for (Aspect comp : candComponents) {
                    if (comp.equals(aspect)) {
                        result.add(candidate);
                        break;
                    }
                }
            }
        }

        return result;
    }

    /**
     * Check if an aspect is available to use from stock.
     * In legit mode: checks stock availability.
     * In non-legit mode: always returns true.
     */
    private boolean isAspectAvailable(Aspect aspect) {
        if (!Config.legitMode) {
            return true; // Exploit mode - ignore stock
        }

        String tag = aspect.getTag();
        int inStock = aspectStock.getOrDefault(tag, 0);

        return inStock > 0; // Have stock
    }

    /**
     * Check if aspect can be used - either from stock OR by synthesizing.
     * This is the main check for pathfinding.
     */
    private boolean canUseAspect(Aspect aspect) {
        if (!Config.legitMode) {
            return true; // Exploit mode
        }

        // Check if available in stock
        if (isAspectAvailable(aspect)) {
            return true;
        }

        // Check if can be synthesized
        return canSynthesize(aspect);
    }

    /**
     * Check if an aspect can be synthesized from its components.
     * Returns true if both parent aspects are available (or can themselves be synthesized).
     */
    private boolean canSynthesize(Aspect aspect) {
        if (!Config.legitMode) {
            return false; // Not needed in exploit mode
        }

        Aspect[] components = aspect.getComponents();
        if (components == null || components.length != 2) {
            return false; // Primal aspects can't be synthesized
        }

        // Check if BOTH parents can be used (recursively handles multi-level synthesis)
        return canUseAspect(components[0]) && canUseAspect(components[1]);
    }

    /**
     * Mark an aspect as used (for legit mode stock tracking).
     * If the aspect isn't available but can be synthesized, uses its components instead.
     */
    /**
     * Check if a goal is already connected to the network through placed aspects.
     * A goal is connected if it has a neighbor with a compatible aspect.
     */
    private boolean isGoalConnectedToNetwork(Goal goal, Map<String, Aspect> network) {
        if (network.isEmpty()) {
            return false;
        }

        for (Hex neighbor : goal.hex.neighbors()) {
            Aspect neighborAspect = network.get(neighbor.key());
            if (neighborAspect != null && canConnect(goal.aspect, neighborAspect)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if two aspects can connect (parent/child relationship).
     */
    private boolean canConnect(Aspect a1, Aspect a2) {
        // Check if a2 is parent of a1
        Aspect[] components1 = a1.getComponents();
        if (components1 != null) {
            for (Aspect comp : components1) {
                if (comp.equals(a2)) return true;
            }
        }

        // Check if a1 is parent of a2
        Aspect[] components2 = a2.getComponents();
        if (components2 != null) {
            for (Aspect comp : components2) {
                if (comp.equals(a1)) return true;
            }
        }

        return false;
    }

    /**
     * Calculate cost of using an aspect (primal cost, prefer high stock).
     */
    private int getAspectCost(Aspect aspect) {
        int primalCost = getPrimalCost(aspect);

        // Prefer aspects we have in stock
        Integer stock = aspectStock.get(aspect.getTag());
        int stockBonus = (stock != null && stock > 0) ? -1 : 0;

        return primalCost * 10 + stockBonus;
    }

    private int getPrimalCost(Aspect aspect) {
        Aspect[] components = aspect.getComponents();
        if (components == null || components.length == 0) {
            return 1; // Primal
        }
        return getPrimalCost(components[0]) + getPrimalCost(components[1]);
    }

    private boolean inBounds(Hex hex) {
        return Math.abs(hex.q) <= MAX_RADIUS && Math.abs(hex.r) <= MAX_RADIUS;
    }

    private List<Placement> reconstructPath(State end) {
        List<Placement> path = new ArrayList<>();
        State current = end;
        while (current != null) {
            path.add(new Placement(current.hex.q, current.hex.r, current.aspect));
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
    }
}

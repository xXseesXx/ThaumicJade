package com.xXseesXx.thaumicjade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.lib.research.ResearchManager;
import thaumcraft.common.lib.research.ResearchNoteData;

/**
 * Simple, correct research solver.
 * Strategy: Connect goals pairwise with straight lines using compatible aspects.
 */
public class SimpleResearchSolver {

    private static final int MAX_RADIUS = 4; // Grid boundary

    public static class Solution {

        public List<HexNode> placements;

        public Solution(List<HexNode> placements) {
            this.placements = placements;
        }
    }

    public static class HexNode {

        public int q, r;
        public Aspect aspect;

        public HexNode(int q, int r, Aspect aspect) {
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

        String toKey() {
            return q + ":" + r;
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

    public Solution solve(ResearchNoteData note) {
        // Extract goals
        List<Goal> goals = new ArrayList<>();
        Set<String> occupied = new HashSet<>();

        for (Map.Entry<String, ResearchManager.HexEntry> entry : note.hexEntries.entrySet()) {
            ResearchManager.HexEntry hex = entry.getValue();
            if (hex.type == 1) {
                // Goal
                String[] parts = entry.getKey()
                    .split(":");
                goals.add(new Goal(new Hex(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])), hex.aspect));
            } else if (hex.type == 0) {
                // Empty slot - available for placement (type=0 means empty)
                // Don't add to occupied!
            } else {
                // Other types - mark as occupied
                occupied.add(entry.getKey());
            }
        }

        System.out.println("[SimpleSolver] Found " + goals.size() + " goals, " + occupied.size() + " truly occupied");
        System.out.println("[SimpleSolver] Total hexes in grid: " + note.hexEntries.size());

        if (goals.size() < 2) {
            return new Solution(new ArrayList<>());
        }

        // Connect first two goals with a straight line
        Goal g1 = goals.get(0);
        Goal g2 = goals.get(1);

        System.out.println(
            "[SimpleSolver] Connecting " + g1.aspect.getTag()
                + " at ("
                + g1.hex.q
                + ","
                + g1.hex.r
                + ") to "
                + g2.aspect.getTag()
                + " at ("
                + g2.hex.q
                + ","
                + g2.hex.r
                + ")");

        List<HexNode> path = connectTwoGoals(g1, g2, occupied);

        if (path == null) {
            System.err.println("[SimpleSolver] Failed to connect goals");
            return new Solution(new ArrayList<>());
        }

        System.out.println("[SimpleSolver] Created path with " + path.size() + " hexes");
        return new Solution(path);
    }

    /**
     * Connect two goals with a line using aspects that share components with both goals.
     */
    private List<HexNode> connectTwoGoals(Goal g1, Goal g2, Set<String> occupied) {
        List<HexNode> result = new ArrayList<>();

        // Find an aspect that can bridge between g1 and g2
        Aspect bridgeAspect = findBridgeAspect(g1.aspect, g2.aspect);

        if (bridgeAspect == null) {
            System.err.println("[SimpleSolver] No bridge aspect found between goals");
            return null;
        }

        System.out.println("[SimpleSolver] Using bridge aspect: " + bridgeAspect.getTag());

        // Generate line from g1 to g2
        List<Hex> line = hexLine(g1.hex, g2.hex);

        System.out.println("[SimpleSolver] Line has " + line.size() + " hexes");

        for (Hex hex : line) {
            // Check if within bounds
            if (Math.abs(hex.q) > MAX_RADIUS || Math.abs(hex.r) > MAX_RADIUS) {
                System.out.println("[SimpleSolver] Hex " + hex.toKey() + " out of bounds, skipping");
                continue;
            }

            // Check if occupied
            if (occupied.contains(hex.toKey())) {
                System.out.println("[SimpleSolver] Hex " + hex.toKey() + " occupied, skipping");
                continue;
            }

            // Place bridge aspect
            result.add(new HexNode(hex.q, hex.r, bridgeAspect));
        }

        return result;
    }

    /**
     * Find aspect that shares components with both aspects.
     */
    private Aspect findBridgeAspect(Aspect a1, Aspect a2) {
        // Get primal components
        Set<Aspect> primals1 = getPrimalComponents(a1);
        Set<Aspect> primals2 = getPrimalComponents(a2);

        // Find common primals
        Set<Aspect> common = new HashSet<>(primals1);
        common.retainAll(primals2);

        System.out.println(
            "[SimpleSolver] Common primals between " + a1.getTag() + " and " + a2.getTag() + ": " + common.size());

        if (common.isEmpty()) {
            return null;
        }

        // Try to find a compound aspect that uses these primals
        Aspect bestAspect = common.iterator()
            .next(); // Fallback to primal
        int lowestCost = 1;

        for (Aspect aspect : Aspect.aspects.values()) {
            Set<Aspect> aspectPrimals = getPrimalComponents(aspect);

            // Check if this aspect can bridge (shares components with both)
            boolean connectsTo1 = !Collections.disjoint(aspectPrimals, primals1);
            boolean connectsTo2 = !Collections.disjoint(aspectPrimals, primals2);

            if (connectsTo1 && connectsTo2) {
                Aspect[] components = aspect.getComponents();
                int cost = (components != null && components.length > 0) ? 2 : 1;

                // Prefer compound aspects over primals
                if (cost > lowestCost || (cost == lowestCost && components != null)) {
                    bestAspect = aspect;
                    lowestCost = cost;
                }
            }
        }

        return bestAspect;
    }

    /**
     * Get all primal components of an aspect recursively.
     */
    private Set<Aspect> getPrimalComponents(Aspect aspect) {
        Set<Aspect> primals = new HashSet<>();
        collectPrimals(aspect, primals);
        return primals;
    }

    private void collectPrimals(Aspect aspect, Set<Aspect> primals) {
        Aspect[] components = aspect.getComponents();
        if (components == null || components.length == 0) {
            primals.add(aspect);
        } else {
            for (Aspect comp : components) {
                collectPrimals(comp, primals);
            }
        }
    }

    /**
     * Generate hexes in a line from start to end using linear interpolation.
     */
    private List<Hex> hexLine(Hex start, Hex end) {
        List<Hex> line = new ArrayList<>();

        // Convert to cube coordinates
        int x1 = start.q, z1 = start.r, y1 = -x1 - z1;
        int x2 = end.q, z2 = end.r, y2 = -x2 - z2;

        int distance = (Math.abs(x1 - x2) + Math.abs(y1 - y2) + Math.abs(z1 - z2)) / 2;

        for (int i = 0; i <= distance; i++) {
            double t = distance == 0 ? 0.0 : (double) i / distance;

            double x = x1 + (x2 - x1) * t;
            double y = y1 + (y2 - y1) * t;
            double z = z1 + (z2 - z1) * t;

            // Round to nearest hex
            int rx = (int) Math.round(x);
            int ry = (int) Math.round(y);
            int rz = (int) Math.round(z);

            // Adjust for rounding errors
            int dx = Math.abs(rx - (int) x);
            int dy = Math.abs(ry - (int) y);
            int dz = Math.abs(rz - (int) z);

            if (dx > dy && dx > dz) {
                rx = -ry - rz;
            } else if (dy > dz) {
                ry = -rx - rz;
            } else {
                rz = -rx - ry;
            }

            int q = rx;
            int r = rz;

            line.add(new Hex(q, r));
        }

        return line;
    }
}

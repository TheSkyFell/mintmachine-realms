package com.mintmachine.realms;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Where to put a player back beside a flat portal (the Twilight Forest's pool), in plain Java so it can be tested
 * without the game: the portal's cells at one height are found from the one the player stands in, then the rim cell
 * closest to the player that has somewhere to stand. That is the side they walked in from, since they stepped into
 * the pool from there.
 */
final class PoolRim {
    private PoolRim() {}

    /** The most portal cells looked at: TF's pools are 2x2 to a few blocks across. */
    static final int MAX_CELLS = 256;

    interface Cells {
        boolean portal(int x, int z);
    }

    interface Footing {
        /** The height a player can stand at in this column beside the pool, or null if there's nowhere. */
        Integer feet(int x, int z);
    }

    record Spot(int x, int y, int z) {}

    static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    /** The cells of the flat portal that contains (x0, z0), joined side to side, up to MAX_CELLS. */
    static Set<Long> pool(int x0, int z0, Cells cells) {
        Set<Long> seen = new HashSet<>();
        if (!cells.portal(x0, z0)) {
            return seen;
        }
        ArrayDeque<int[]> todo = new ArrayDeque<>();
        todo.add(new int[] {x0, z0});
        seen.add(key(x0, z0));
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!todo.isEmpty() && seen.size() < MAX_CELLS) {
            int[] c = todo.poll();
            for (int[] d : sides) {
                int x = c[0] + d[0];
                int z = c[1] + d[1];
                if (!seen.contains(key(x, z)) && cells.portal(x, z)) {
                    seen.add(key(x, z));
                    todo.add(new int[] {x, z});
                }
            }
        }
        return seen;
    }

    /**
     * The cell next to the pool (sides and corners) closest to (px, pz) where the player can stand, or null. Ties go
     * to the cell found first, so the result doesn't depend on hash order: the pool's cells are visited sorted.
     */
    static Spot closest(Set<Long> pool, double px, double pz, Footing footing) {
        Spot best = null;
        double bestD = Double.MAX_VALUE;
        Long[] cells = pool.toArray(new Long[0]);
        Arrays.sort(cells);
        for (long k : cells) {
            int cx = (int) (k >> 32);
            int cz = (int) k;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int x = cx + dx;
                    int z = cz + dz;
                    if ((dx == 0 && dz == 0) || pool.contains(key(x, z))) {
                        continue;
                    }
                    double ex = x + 0.5 - px;
                    double ez = z + 0.5 - pz;
                    double d = ex * ex + ez * ez;
                    if (d >= bestD) {
                        continue;
                    }
                    Integer y = footing.feet(x, z);
                    if (y != null) {
                        best = new Spot(x, y, z);
                        bestD = d;
                    }
                }
            }
        }
        return best;
    }
}

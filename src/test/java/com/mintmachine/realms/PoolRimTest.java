package com.mintmachine.realms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

class PoolRimTest {
    // A 2x2 pool: cells x 0..1, z 0..1
    private static final PoolRim.Cells SQUARE = (x, z) -> x >= 0 && x <= 1 && z >= 0 && z <= 1;
    private static final PoolRim.Footing ANYWHERE = (x, z) -> 65;

    @Test
    void findsTheWholePoolFromAnyCell() {
        Set<Long> pool = PoolRim.pool(1, 1, SQUARE);
        assertEquals(4, pool.size());
        assertTrue(pool.contains(PoolRim.key(0, 0)));
        assertEquals(0, PoolRim.pool(5, 5, SQUARE).size());
    }

    @Test
    void cellsTouchingOnlyAtACornerAreAnotherPool() {
        PoolRim.Cells two = (x, z) -> (x == 0 && z == 0) || (x == 1 && z == 1);
        assertEquals(1, PoolRim.pool(0, 0, two).size());
    }

    @Test
    void stopsAtTheCellLimit() {
        assertEquals(PoolRim.MAX_CELLS, PoolRim.pool(0, 0, (x, z) -> true).size());
    }

    @Test
    void picksTheRimCellNearestThePlayer() {
        Set<Long> pool = PoolRim.pool(0, 0, SQUARE);
        // Standing near the north-west corner of cell (0, 0), a little closer to its north edge
        assertEquals(new PoolRim.Spot(0, 65, -1), PoolRim.closest(pool, 0.3, 0.2, ANYWHERE));
        // On the east side of the pool
        assertEquals(new PoolRim.Spot(2, 65, 1), PoolRim.closest(pool, 1.9, 1.4, ANYWHERE));
    }

    @Test
    void skipsCellsWithNowhereToStand() {
        Set<Long> pool = PoolRim.pool(0, 0, SQUARE);
        // The whole north side is blocked (a mana pool on the rim, say)
        PoolRim.Footing northBlocked = (x, z) -> z < 0 ? null : 66;
        assertEquals(new PoolRim.Spot(-1, 66, 0), PoolRim.closest(pool, 0.3, 0.2, northBlocked));
        assertNull(PoolRim.closest(pool, 0.3, 0.2, (x, z) -> null));
    }

    @Test
    void noPoolNoSpot() {
        assertNull(PoolRim.closest(PoolRim.pool(9, 9, SQUARE), 9.5, 9.5, ANYWHERE));
    }

    @Test
    void negativeCoordinatesRoundTrip() {
        Set<Long> pool = PoolRim.pool(-3001, -12, (x, z) -> x == -3001 && z == -12);
        assertEquals(new PoolRim.Spot(-3002, 65, -12), PoolRim.closest(pool, -3000.9, -11.5, ANYWHERE));
    }
}

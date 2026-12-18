package com.mintmachine.realms;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CaveArrivalTest {
    // The Caving Dimension: Y -64 up to 128 (exclusive)
    private static final int MIN = -64;
    private static final int MAX = 128;

    @Test
    void keepsTheSourceHeightInsideTheStone() {
        assertEquals(64, CaveArrival.y(64, MIN, MAX));
        assertEquals(-20, CaveArrival.y(-20, MIN, MAX));
    }

    @Test
    void staysClearOfTheBedrockFloorAndRoof() {
        assertEquals(-48, CaveArrival.y(-60, MIN, MAX));
        assertEquals(104, CaveArrival.y(180, MIN, MAX));
        // A portal high in the Overworld's mountains still lands well under the roof
        assertEquals(104, CaveArrival.y(250, MIN, MAX));
    }
}

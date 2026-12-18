package com.mintmachine.realms;

/** Where in the Caving Dimension's stone a new arrival room goes (the numbers only; PortalLinks does the building). */
final class CaveArrival {
    private CaveArrival() {}

    /** How far the arrival room keeps from the bedrock floor and roof. */
    static final int FLOOR_GAP = 16;
    static final int ROOF_GAP = 24;
    /** How far apart along X arrival rooms are tried when another portal is already in the way. */
    static final int[] NUDGES = {0, 8, -8, 16, -16, 24, -24};

    /**
     * The floor height of an arrival room for a portal at height sourceY: the same height, kept within the stone
     * between minY + FLOOR_GAP and maxY - ROOF_GAP (maxY is the top of the world, exclusive).
     */
    static int y(int sourceY, int minY, int maxY) {
        return Math.max(minY + FLOOR_GAP, Math.min(maxY - ROOF_GAP, sourceY));
    }
}

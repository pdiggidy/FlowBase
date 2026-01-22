package com.flow.flowmod.components;

/**
 * Enum for the 6 cardinal directions.
 * Ordinal values match bit positions in connection mask.
 */
public enum Direction {
    DOWN(0, -1, 0),
    UP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    WEST(-1, 0, 0),
    EAST(1, 0, 0);

    public final int dx;
    public final int dy;
    public final int dz;

    Direction(int dx, int dy, int dz) {
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
    }

    /**
     * Gets the opposite direction.
     * @return The direction opposite to this one
     */
    public Direction getOpposite() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }

    /**
     * Gets the bit mask for this direction.
     * @return The bit mask (1 shifted by ordinal)
     */
    public int getBitMask() {
        return 1 << ordinal();
    }
}

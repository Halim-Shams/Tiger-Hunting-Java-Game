package com.tigerhunting.model;

/**
 * Side controlling pieces in a local hot-seat match.
 */
public enum Player {
    /** Controls the 16 dogs; moves first. */
    DOGS,
    /** Controls the single tiger. */
    TIGER;

    /**
     * @return the opponent of this player
     */
    public Player opponent() {
        return this == DOGS ? TIGER : DOGS;
    }
}

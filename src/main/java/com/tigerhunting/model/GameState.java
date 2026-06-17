package com.tigerhunting.model;

/**
 * High-level lifecycle of a match.
 */
public enum GameState {
    /** Waiting for player role selection. */
    SETUP,
    /** Normal alternating play. */
    PLAYING,
    /** Dogs have won. */
    DOG_VICTORY,
    /** Tiger has won. */
    TIGER_VICTORY
}

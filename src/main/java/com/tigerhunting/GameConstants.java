package com.tigerhunting;

/**
 * Global constants for the Tiger Hunting (捕虎棋) game.
 * <p>
 * The board uses a 5×5 grid of intersection points (25 total). Point IDs are
 * assigned in row-major order: {@code id = row * 5 + col}, with rows and cols
 * in {@code [0, 4]}.
 * </p>
 *
 * @author Tiger Hunting Game Project
 */
public final class GameConstants {

    /** Board dimension (5×5 intersections). */
    public static final int BOARD_SIZE = 5;

    /** Intersections on the 5×5 grid (ids 0–24). */
    public static final int GRID_POINT_COUNT = BOARD_SIZE * BOARD_SIZE;

    /** Middle row of diamond extension (left, center, right above grid). */
    public static final int DIAMOND_MIDDLE_LEFT = GRID_POINT_COUNT;      // 25
    public static final int DIAMOND_MIDDLE_CENTER = GRID_POINT_COUNT + 1; // 26
    public static final int DIAMOND_MIDDLE_RIGHT = GRID_POINT_COUNT + 2;  // 27

    /** Trap apex (peak of diamond above the grid / 陷阱). */
    public static final int TRAP_POINT_ID = GRID_POINT_COUNT + 3;         // 28

    /** Total intersections including diamond extension and trap apex. */
    public static final int POINT_COUNT = TRAP_POINT_ID + 1;             // 29

    /** Grid center — tiger starting position (row 2, col 2). */
    public static final int CENTER_POINT_ID = 12;

    /** Tiger starting position (grid center). */
    public static final int TIGER_START_ID = CENTER_POINT_ID;

    /** Number of dog pieces at game start. */
    public static final int INITIAL_DOG_COUNT = 16;

    /** Remaining dogs at or below which the tiger wins automatically. */
    public static final int TIGER_AUTO_WIN_DOG_THRESHOLD = 2;

    /** Piece movement animation duration in milliseconds. */
    public static final int MOVE_ANIMATION_MS = 250;

    /** Fade-out duration for captured dogs in milliseconds. */
    public static final int CAPTURE_FADE_MS = 300;

    /** Default window width in pixels. */
    public static final int WINDOW_WIDTH = 800;

    /** Default window height in pixels. */
    public static final int WINDOW_HEIGHT = 900;

    private GameConstants() {
    }
}

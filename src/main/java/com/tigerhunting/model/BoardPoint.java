package com.tigerhunting.model;

import com.tigerhunting.GameConstants;

import java.io.Serializable;
import java.util.Objects;

/**
 * One intersection on the Tiger Hunting board.
 * <p>
 * IDs 0–24 lie on the 5×5 grid.
 * IDs 25–27 form the middle row of the diamond extension.
 * ID 28 is the apex above the diamond.
 * </p>
 */
public final class BoardPoint implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final int row;
    private final int col;

    /**
     * Creates a board point from its unique ID.
     *
     * @param id intersection id in {@code [0, POINT_COUNT)}
     */
    public BoardPoint(int id) {
        if (id < 0 || id >= GameConstants.POINT_COUNT) {
            throw new IllegalArgumentException("Invalid point id: " + id);
        }
        this.id = id;
        switch (id) {

            // Top apex
            case GameConstants.TRAP_POINT_ID -> {
                this.row = -2;
                this.col = 2;
            }

            // Diamond middle row
            case GameConstants.DIAMOND_MIDDLE_LEFT -> {
                this.row = -1;
                this.col = 1;
            }

            case GameConstants.DIAMOND_MIDDLE_CENTER -> {
                this.row = -1;
                this.col = 2;
            }

            case GameConstants.DIAMOND_MIDDLE_RIGHT -> {
                this.row = -1;
                this.col = 3;
            }

            // Normal 5×5 grid
            default -> {
                this.row = id / GameConstants.BOARD_SIZE;
                this.col = id % GameConstants.BOARD_SIZE;
            }
        }
    }

    /**
     * Creates a grid point from coordinates on the 5×5 board.
     *
     * @param row row index {@code [0, 4]}
     * @param col column index {@code [0, 4]}
     */
    public BoardPoint(int row, int col) {
        if (row < 0 || row >= GameConstants.BOARD_SIZE
                || col < 0 || col >= GameConstants.BOARD_SIZE) {
            throw new IllegalArgumentException("Invalid coordinates: (" + row + ", " + col + ")");
        }
        this.row = row;
        this.col = col;
        this.id = row * GameConstants.BOARD_SIZE + col;
    }

    public int getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isTrapApex() {
        return id == GameConstants.TRAP_POINT_ID;
    }

    /**
     * Chebyshev distance on the logical coordinate plane.
     */
    public int gridDistanceTo(BoardPoint other) {
        return Math.max(Math.abs(row - other.row), Math.abs(col - other.col));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BoardPoint that)) {
            return false;
        }
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "P" + id + "(" + row + "," + col + ")";
    }
}

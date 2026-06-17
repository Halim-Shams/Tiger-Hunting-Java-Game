package com.tigerhunting.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * A piece occupying an intersection, or an empty cell marker.
 */
public class Piece implements Serializable {

    private static final long serialVersionUID = 1L;

    private final PieceType type;
    private final int positionId;

    public Piece(PieceType type, int positionId) {
        this.type = Objects.requireNonNull(type);
        this.positionId = positionId;
    }

    public static Piece empty(int positionId) {
        return new Piece(PieceType.EMPTY, positionId);
    }

    public static Piece tiger(int positionId) {
        return new Piece(PieceType.TIGER, positionId);
    }

    public static Piece dog(int positionId) {
        return new Piece(PieceType.DOG, positionId);
    }

    public PieceType getType() {
        return type;
    }

    public int getPositionId() {
        return positionId;
    }

    public boolean isEmpty() {
        return type == PieceType.EMPTY;
    }

    public Piece withPosition(int newPositionId) {
        return new Piece(type, newPositionId);
    }
}

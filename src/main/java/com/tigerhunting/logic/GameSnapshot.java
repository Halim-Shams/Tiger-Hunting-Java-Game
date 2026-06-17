package com.tigerhunting.logic;

import com.tigerhunting.model.GameState;
import com.tigerhunting.model.PieceType;
import com.tigerhunting.model.Player;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Memento holding a full copy of game state for undo and save/load.
 */
public class GameSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    private final PieceType[] board;
    private final Player currentPlayer;
    private final GameState gameState;
    private final boolean tigerCaptureBlocked;
    private final long elapsedMillis;
    private final boolean timerStarted;
    private final int moveHistorySize;

    public GameSnapshot(
            PieceType[] board,
            Player currentPlayer,
            GameState gameState,
            boolean tigerCaptureBlocked,
            long elapsedMillis,
            boolean timerStarted,
            int moveHistorySize) {
        this.board = Arrays.copyOf(board, board.length);
        this.currentPlayer = currentPlayer;
        this.gameState = gameState;
        this.tigerCaptureBlocked = tigerCaptureBlocked;
        this.elapsedMillis = elapsedMillis;
        this.timerStarted = timerStarted;
        this.moveHistorySize = moveHistorySize;
    }

    public PieceType[] getBoard() {
        return Arrays.copyOf(board, board.length);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public GameState getGameState() {
        return gameState;
    }

    public boolean isTigerCaptureBlocked() {
        return tigerCaptureBlocked;
    }

    public long getElapsedMillis() {
        return elapsedMillis;
    }

    public boolean isTimerStarted() {
        return timerStarted;
    }

    public int getMoveHistorySize() {
        return moveHistorySize;
    }
}

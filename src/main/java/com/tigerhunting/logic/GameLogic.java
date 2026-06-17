package com.tigerhunting.logic;

import com.tigerhunting.GameConstants;
import com.tigerhunting.model.BoardGraph;
import com.tigerhunting.model.BoardPoint;
import com.tigerhunting.model.GameState;
import com.tigerhunting.model.PieceType;
import com.tigerhunting.model.Player;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Stack;

/**
 * Core rule engine for Tiger Hunting (捕虎棋).
 * <p>
 * Rules implemented:
 * </p>
 * <ul>
 *   <li>Dogs move first; one step along a line to an empty point.</li>
 *   <li>Tiger moves one step, or lands on empty between two dogs on a line and removes both.</li>
 *   <li>If a dog move creates Dog–Tiger–Dog on a line, tiger cannot capture on the following turn.</li>
 *   <li>≤2 dogs remaining → automatic tiger victory.</li>
 *   <li>Tiger with no legal moves → dog victory (surround / trap).</li>
 * </ul>
 *
 * @author Tiger Hunting Game Project
 */
public class GameLogic implements Serializable {

    private static final long serialVersionUID = 1L;

    private final PieceType[] board;
    private Player currentPlayer;
    private GameState gameState;

    /** True when the last dog move formed Dog–Tiger–Dog; blocks tiger sandwich capture once. */
    private boolean tigerCaptureBlocked;

    private final Stack<GameSnapshot> undoStack = new Stack<>();
    private final List<Move> moveHistory = new ArrayList<>();

    private long elapsedMillis;
    private boolean timerStarted;
    private long turnStartMillis;

    /** Human hot-seat preference (cosmetic / labels). */
    private Player humanPreference = Player.DOGS;

    public GameLogic() {
        board = new PieceType[GameConstants.POINT_COUNT];
        resetToInitial();
    }

    /**
     * Initializes board per Figure 2: tiger center, dogs on outer ring.
     */
    public final void resetToInitial() {
        Arrays.fill(board, PieceType.EMPTY);
        board[BoardGraph.TIGER_START_ID] = PieceType.TIGER;
        for (int dogPos : BoardGraph.getInitialDogPositions()) {
            board[dogPos] = PieceType.DOG;
        }
        currentPlayer = Player.DOGS;
        gameState = GameState.PLAYING;
        tigerCaptureBlocked = false;
        undoStack.clear();
        moveHistory.clear();
        elapsedMillis = 0;
        timerStarted = false;
        turnStartMillis = System.currentTimeMillis();
        pushSnapshot();
    }

    public void setHumanPreference(Player preference) {
        this.humanPreference = preference;
    }

    public Player getHumanPreference() {
        return humanPreference;
    }

    public PieceType getPieceAt(int pointId) {
        return board[pointId];
    }

    public int getTigerPosition() {
        for (int i = 0; i < board.length; i++) {
            if (board[i] == PieceType.TIGER) {
                return i;
            }
        }
        return -1;
    }

    public int getDogCount() {
        int count = 0;
        for (PieceType type : board) {
            if (type == PieceType.DOG) {
                count++;
            }
        }
        return count;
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

    public List<Move> getMoveHistory() {
        return Collections.unmodifiableList(moveHistory);
    }

    public long getElapsedMillis() {
        if (!timerStarted) {
            return 0;
        }
        return elapsedMillis + (System.currentTimeMillis() - turnStartMillis);
    }

    public boolean isTimerStarted() {
        return timerStarted;
    }

    public boolean isPlaying() {
        return gameState == GameState.PLAYING;
    }

    /**
     * Legal destination IDs for the piece at {@code fromId} for the current player.
     */
    public List<Integer> getLegalDestinations(int fromId) {
        if (!isPlaying()) {
            return List.of();
        }
        PieceType piece = board[fromId];
        if (piece == PieceType.EMPTY) {
            return List.of();
        }
        if (piece == PieceType.DOG && currentPlayer != Player.DOGS) {
            return List.of();
        }
        if (piece == PieceType.TIGER && currentPlayer != Player.TIGER) {
            return List.of();
        }

        List<Integer> destinations = new ArrayList<>();
        for (int neighbor : BoardGraph.getNeighborIds(fromId)) {
            if (board[neighbor] == PieceType.EMPTY) {
                if (piece == PieceType.TIGER) {
                    List<Integer> capture = detectSandwichCapture(fromId, neighbor);
                    if (!capture.isEmpty() && tigerCaptureBlocked) {
                        // Blocked by Figure 6 — still allow move without capture
                        destinations.add(neighbor);
                    } else {
                        destinations.add(neighbor);
                    }
                } else {
                    destinations.add(neighbor);
                }
            }
        }
        return destinations;
    }

    /**
     * Selectable piece IDs for the current player.
     */
    public List<Integer> getSelectablePieceIds() {
        if (!isPlaying()) {
            return List.of();
        }
        List<Integer> ids = new ArrayList<>();
        if (currentPlayer == Player.DOGS) {
            for (int i = 0; i < board.length; i++) {
                if (board[i] == PieceType.DOG && !getLegalDestinations(i).isEmpty()) {
                    ids.add(i);
                }
            }
        } else {
            int tiger = getTigerPosition();
            if (tiger >= 0 && !getLegalDestinations(tiger).isEmpty()) {
                ids.add(tiger);
            }
        }
        return ids;
    }

    /**
     * Applies a move if legal. Returns the executed move (with capture info) or empty.
     */
    public Optional<Move> tryMove(int fromId, int toId) {
        if (!isPlaying()) {
            return Optional.empty();
        }
        List<Integer> legal = getLegalDestinations(fromId);
        if (!legal.contains(toId)) {
            return Optional.empty();
        }

        PieceType moving = board[fromId];
        if ((moving == PieceType.DOG && currentPlayer != Player.DOGS)
                || (moving == PieceType.TIGER && currentPlayer != Player.TIGER)) {
            return Optional.empty();
        }

        pushSnapshot();

        List<Integer> captured = Collections.emptyList();
        if (moving == PieceType.TIGER) {
            captured = detectSandwichCapture(fromId, toId);
            if (!captured.isEmpty() && tigerCaptureBlocked) {
                captured = Collections.emptyList();
            }
        }

        board[fromId] = PieceType.EMPTY;
        board[toId] = moving;
        for (int dogId : captured) {
            board[dogId] = PieceType.EMPTY;
        }

        Move move = new Move(currentPlayer, fromId, toId, captured);
        moveHistory.add(move);

        if (!timerStarted) {
            timerStarted = true;
            turnStartMillis = System.currentTimeMillis();
        } else {
            elapsedMillis += System.currentTimeMillis() - turnStartMillis;
            turnStartMillis = System.currentTimeMillis();
        }

        boolean dogJustMoved = currentPlayer == Player.DOGS;
        Player previous = currentPlayer;
        currentPlayer = currentPlayer.opponent();
        tigerCaptureBlocked = false;

        if (dogJustMoved) {
            if (formsDogTigerDog()) {
                tigerCaptureBlocked = true;
            }
        }

        evaluateVictory(previous, toId);

        if (isPlaying()) {
            // After tiger turn, immunity expires (already cleared above before dog sets it)
        }

        return Optional.of(move);
    }

    /**
     * Dog–empty–Dog on a line with tiger landing on empty: capture both dogs.
     */
    List<Integer> detectSandwichCapture(int tigerFrom, int tigerTo) {
        if (board[tigerTo] != PieceType.EMPTY) {
            return List.of();
        }
        List<Integer> captured = new ArrayList<>();
        for (int neighbor : BoardGraph.getNeighborIds(tigerTo)) {
            if (board[neighbor] != PieceType.DOG) {
                continue;
            }
            BoardPoint to = new BoardPoint(tigerTo);
            BoardPoint dog = new BoardPoint(neighbor);
            int dr = Integer.signum(dog.getRow() - to.getRow());
            int dc = Integer.signum(dog.getCol() - to.getCol());
            int oppositeRow = to.getRow() - dr;
            int oppositeCol = to.getCol() - dc;
            
            Integer oppositeId = null;

            // Diamond row
            if (oppositeRow == -1) {
                if (oppositeCol == 1)
                    oppositeId = GameConstants.DIAMOND_MIDDLE_LEFT;
                else if (oppositeCol == 2)
                    oppositeId = GameConstants.DIAMOND_MIDDLE_CENTER;
                else if (oppositeCol == 3)
                    oppositeId = GameConstants.DIAMOND_MIDDLE_RIGHT;
            }
            // Apex
            else if (oppositeRow == -2 && oppositeCol == 2) {
                oppositeId = GameConstants.TRAP_POINT_ID;
            }
            // Normal grid
            else if (oppositeRow >= 0 && oppositeRow < GameConstants.BOARD_SIZE
                    && oppositeCol >= 0 && oppositeCol < GameConstants.BOARD_SIZE) {
                oppositeId = oppositeRow * GameConstants.BOARD_SIZE + oppositeCol;
            }

            if (oppositeId == null) {
                continue;
            }

            if (board[oppositeId] == PieceType.DOG) {
                if (!captured.contains(neighbor)) {
                    captured.add(neighbor);
                }
                if (!captured.contains(oppositeId)) {
                    captured.add(oppositeId);
                }
            }
        }
        return captured;
    }

    /**
     * Checks whether the tiger is adjacent to dogs on both sides of any line (Figure 6).
     */
    boolean formsDogTigerDog() {
        int tiger = getTigerPosition();
        if (tiger < 0) {
            return false;
        }
        for (int neighbor : BoardGraph.getNeighborIds(tiger)) {
            if (board[neighbor] != PieceType.DOG) {
                continue;
            }
            BoardPoint t = new BoardPoint(tiger);
            BoardPoint dog = new BoardPoint(neighbor);
            int dr = Integer.signum(dog.getRow() - t.getRow());
            int dc = Integer.signum(dog.getCol() - t.getCol());
            int oppositeRow = t.getRow() - dr;
            int oppositeCol = t.getCol() - dc;
            
            Integer oppositeId = null;

            // Diamond row
            if (oppositeRow == -1) {
                if (oppositeCol == 1)
                    oppositeId = GameConstants.DIAMOND_MIDDLE_LEFT;
                else if (oppositeCol == 2)
                    oppositeId = GameConstants.DIAMOND_MIDDLE_CENTER;
                else if (oppositeCol == 3)
                    oppositeId = GameConstants.DIAMOND_MIDDLE_RIGHT;
            }
            // Apex
            else if (oppositeRow == -2 && oppositeCol == 2) {
                oppositeId = GameConstants.TRAP_POINT_ID;
            }
            // Normal grid
            else if (oppositeRow >= 0 && oppositeRow < GameConstants.BOARD_SIZE
                    && oppositeCol >= 0 && oppositeCol < GameConstants.BOARD_SIZE) {
                oppositeId = oppositeRow * GameConstants.BOARD_SIZE + oppositeCol;
            }

            if (oppositeId == null) {
                continue;
            }

            if (board[oppositeId] == PieceType.DOG) {
                return true;
            }
        }
        return false;
    }

    private void evaluateVictory(Player playerWhoMoved, int landingId) {
        int dogs = getDogCount();
        if (dogs <= GameConstants.TIGER_AUTO_WIN_DOG_THRESHOLD) {
            gameState = GameState.TIGER_VICTORY;
            return;
        }

        if (!hasAnyLegalMove(Player.TIGER)) {
            gameState = GameState.DOG_VICTORY;
            return;
        }

        // Tiger in trap with no escape is covered by no legal moves; highlight trap for UI
        if (playerWhoMoved == Player.DOGS && BoardGraph.isTrap(getTigerPosition())) {
            if (!hasAnyLegalMove(Player.TIGER)) {
                gameState = GameState.DOG_VICTORY;
            }
        }
    }

    public boolean hasAnyLegalMove(Player player) {
        Player saved = currentPlayer;
        currentPlayer = player;
        boolean any = false;
        for (int id : getSelectablePieceIds()) {
            if (!getLegalDestinations(id).isEmpty()) {
                any = true;
                break;
            }
        }
        currentPlayer = saved;
        return any;
    }

    /**
     * Undo last move (one ply). Returns true if undone.
     */
    public boolean undo() {
        if (undoStack.size() <= 1) {
            return false;
        }
        undoStack.pop();
        GameSnapshot snapshot = undoStack.peek();
        restore(snapshot);
        if (!moveHistory.isEmpty()) {
            moveHistory.remove(moveHistory.size() - 1);
        }
        return true;
    }

    /**
     * Undo a full round (dog + tiger) when both exist in history.
     */
    public int undoFullTurn() {
        int undone = 0;
        if (moveHistory.isEmpty()) {
            return 0;
        }
        Player last = moveHistory.get(moveHistory.size() - 1).getPlayer();
        if (undo()) {
            undone++;
        }
        if (last == Player.TIGER && !moveHistory.isEmpty()
                && moveHistory.get(moveHistory.size() - 1).getPlayer() == Player.DOGS) {
            if (undo()) {
                undone++;
            }
        }
        return undone;
    }

    private void pushSnapshot() {
        undoStack.push(createSnapshot());
    }

    public GameSnapshot createSnapshot() {
        return new GameSnapshot(
                board,
                currentPlayer,
                gameState,
                tigerCaptureBlocked,
                getElapsedMillis(),
                timerStarted,
                moveHistory.size());
    }

    public void restore(GameSnapshot snapshot) {
        PieceType[] copy = snapshot.getBoard();
        System.arraycopy(copy, 0, board, 0, board.length);
        currentPlayer = snapshot.getCurrentPlayer();
        gameState = snapshot.getGameState();
        tigerCaptureBlocked = snapshot.isTigerCaptureBlocked();
        elapsedMillis = snapshot.getElapsedMillis();
        timerStarted = snapshot.isTimerStarted();
        turnStartMillis = System.currentTimeMillis();
        while (moveHistory.size() > snapshot.getMoveHistorySize()) {
            moveHistory.remove(moveHistory.size() - 1);
        }
    }

    public PieceType[] getBoardCopy() {
        return Arrays.copyOf(board, board.length);
    }

    /**
     * Test-only board setup (package-private for unit tests).
     */
    void setBoardStateForTest(PieceType[] boardState, Player turn, GameState state) {
        if (boardState.length != board.length) {
            throw new IllegalArgumentException("Board size mismatch");
        }
        System.arraycopy(boardState, 0, board, 0, board.length);
        currentPlayer = turn;
        gameState = state;
        tigerCaptureBlocked = false;
    }
}

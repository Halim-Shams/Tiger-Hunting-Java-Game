package com.tigerhunting.controller;

import com.tigerhunting.logic.GameLogic;
import com.tigerhunting.logic.Move;
import com.tigerhunting.model.GameState;
import com.tigerhunting.model.PieceType;
import com.tigerhunting.model.Player;
import com.tigerhunting.util.SoundManager;
import com.tigerhunting.view.BoardPanel;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Mediates mouse input, {@link GameLogic}, and the Swing view.
 */
public class GameController {

    private final GameLogic logic;
    private final BoardPanel boardPanel;
    private final JLabel turnLabel;
    private final JLabel dogCountLabel;
    private final JLabel timerLabel;
    private final DefaultListModel<String> historyModel;
    private final Runnable onStateChanged;

    private int selectedId = -1;

    public GameController(
            GameLogic logic,
            BoardPanel boardPanel,
            JLabel turnLabel,
            JLabel dogCountLabel,
            JLabel timerLabel,
            DefaultListModel<String> historyModel,
            Runnable onStateChanged) {
        this.logic = logic;
        this.boardPanel = boardPanel;
        this.turnLabel = turnLabel;
        this.dogCountLabel = dogCountLabel;
        this.timerLabel = timerLabel;
        this.historyModel = historyModel;
        this.onStateChanged = onStateChanged;
        boardPanel.setClickListener(this::handlePointClick);
    }

    public GameLogic getLogic() {
        return logic;
    }

    public void handlePointClick(int pointId) {
        if (!logic.isPlaying() || boardPanel.getAnimation().isActive()) {
            return;
        }

        PieceType piece = logic.getPieceAt(pointId);
        boolean ownsPiece = (logic.getCurrentPlayer() == Player.DOGS && piece == PieceType.DOG)
                || (logic.getCurrentPlayer() == Player.TIGER && piece == PieceType.TIGER);

        if (selectedId < 0) {
            if (ownsPiece && logic.getLegalDestinations(pointId).size() > 0) {
                selectedId = pointId;
                boardPanel.setSelectedId(selectedId);
            }
            return;
        }

        if (pointId == selectedId) {
            selectedId = -1;
            boardPanel.clearSelection();
            return;
        }

        List<Integer> legal = logic.getLegalDestinations(selectedId);
        if (legal.contains(pointId)) {
            executeMove(selectedId, pointId);
        } else if (ownsPiece) {
            selectedId = pointId;
            boardPanel.setSelectedId(selectedId);
        }
    }

    private void executeMove(int from, int to) {
        PieceType moving = logic.getPieceAt(from);
        Optional<Move> result = logic.tryMove(from, to);
        if (result.isEmpty()) {
            return;
        }
        Move move = result.get();
        selectedId = -1;
        boardPanel.clearSelection();

        Runnable afterAnim = () -> {
            refreshUi();
            handleVictory();
        };

        boardPanel.startAnimationForMove(moving, from, to, move.getCapturedDogIds(), () -> {
            if (move.isCapture()) {
                SoundManager.getInstance().play(SoundManager.EAT);
            } else {
                SoundManager.getInstance().play(SoundManager.MOVE);
            }
            historyModel.addElement(move.toString());
            afterAnim.run();
        });
    }

    private void handleVictory() {
        if (logic.getGameState() == GameState.DOG_VICTORY) {
            SoundManager.getInstance().play(SoundManager.WIN);
            boardPanel.playConfetti();
            JOptionPane.showMessageDialog(boardPanel, "The dogs have surrounded the tiger!\n\nDog Victory",
                    "Dog Victory", JOptionPane.INFORMATION_MESSAGE);
        } else if (logic.getGameState() == GameState.TIGER_VICTORY) {
            SoundManager.getInstance().play(SoundManager.WIN);
            boardPanel.playConfetti();
            JOptionPane.showMessageDialog(boardPanel,
                    "The tiger dominates the hunt!\n\nTiger Victory",
                    "Tiger Victory", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void refreshUi() {
        Player p = logic.getCurrentPlayer();
        if (logic.isPlaying()) {
            turnLabel.setText(p == Player.DOGS ? "Dogs' Turn" : "Tiger's Turn");
            turnLabel.setForeground(p == Player.DOGS ? com.tigerhunting.view.Theme.DOG_PIECE
                    : com.tigerhunting.view.Theme.TIGER_PIECE);
        } else {
            turnLabel.setText(logic.getGameState() == GameState.DOG_VICTORY ? "Dogs Win!" : "Tiger Wins!");
        }
        dogCountLabel.setText("Dogs remaining: " + logic.getDogCount());
        long ms = logic.getElapsedMillis();
        timerLabel.setText(String.format("Time: %02d:%02d", ms / 60000, (ms / 1000) % 60));
        onStateChanged.run();
        boardPanel.repaint();
    }

    public void newGame() {
        logic.resetToInitial();
        selectedId = -1;
        boardPanel.clearSelection();
        historyModel.clear();
        refreshUi();
    }

    public void undo() {
        if (boardPanel.getAnimation().isActive()) {
            return;
        }
        int n = logic.undoFullTurn();
        if (n == 0 && logic.undo()) {
            n = 1;
        }
        if (n > 0) {
            selectedId = -1;
            boardPanel.clearSelection();
            refreshUi();
        }
    }
}

package com.tigerhunting;

import com.tigerhunting.controller.GameController;
import com.tigerhunting.logic.GameLogic;
import com.tigerhunting.model.GameState;
import com.tigerhunting.model.Player;
import com.tigerhunting.util.SaveGameUtil;
import com.tigerhunting.util.SoundManager;
import com.tigerhunting.view.BoardPanel;
import com.tigerhunting.view.RulesDialog;
import com.tigerhunting.view.Theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Main entry point — Tiger Hunting (捕虎棋) desktop application.
 * <p>
 * MVC layout: {@link GameLogic} (model), {@link BoardPanel} (view),
 * {@link GameController} (controller).
 * </p>
 *
 * @author Tiger Hunting Game Project
 */
public class TigerHuntingGame extends JFrame {

    private final GameLogic logic = new GameLogic();
    private GameController controller;
    private Timer clockTimer;

    public TigerHuntingGame() {
        super("捕虎棋 — Tiger Hunting Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initLookAndFeel();
        if (!showPlayerSelection()) {
            System.exit(0);
        }
        buildUi();
        pack();
        setMinimumSize(new Dimension(GameConstants.WINDOW_WIDTH, GameConstants.WINDOW_HEIGHT));
        setLocationRelativeTo(null);
    }

    private void initLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default L&F
        }
    }

    private boolean showPlayerSelection() {
        Object[] options = {"Play as Dogs (犬方)", "Play as Tiger (虎方)"};
        int choice = JOptionPane.showOptionDialog(
                null,
                "Local hot-seat: choose your preferred side.\nDogs always move first.",
                "Select Your Side",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        if (choice == JOptionPane.CLOSED_OPTION) {
            return false;
        }
        logic.setHumanPreference(choice == 0 ? Player.DOGS : Player.TIGER);
        logic.resetToInitial();
        return true;
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(Theme.PANEL_BG);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Tiger Hunting Chess 捕虎棋");
        title.setFont(Theme.TITLE_FONT.deriveFont(24f));
        title.setForeground(Theme.TEXT_GOLD);
        title.setHorizontalAlignment(JLabel.CENTER);
        root.add(title, BorderLayout.NORTH);

        BoardPanel boardPanel = new BoardPanel(logic);
        JPanel boardHost = new JPanel(new BorderLayout());
        boardHost.setOpaque(false);
        boardHost.add(boardPanel, BorderLayout.CENTER);
        JPanel center = new JPanel(new BorderLayout(12, 0));
        center.setOpaque(false);
        center.add(boardHost, BorderLayout.CENTER);

        JPanel side = buildSidePanel(boardPanel);
        center.add(side, BorderLayout.EAST);
        root.add(center, BorderLayout.CENTER);

        JPanel bottom = buildBottomBar();
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);

        JLabel turnLabel = (JLabel) side.getClientProperty("turnLabel");
        JLabel dogCountLabel = (JLabel) side.getClientProperty("dogCountLabel");
        JLabel timerLabel = (JLabel) side.getClientProperty("timerLabel");
        @SuppressWarnings("unchecked")
        DefaultListModel<String> historyModel =
                (DefaultListModel<String>) side.getClientProperty("historyModel");

        controller = new GameController(
                logic, boardPanel, turnLabel, dogCountLabel, timerLabel, historyModel,
                boardPanel::repaint);
        controller.refreshUi();

        clockTimer = new Timer(500, e -> {
            if (logic.isTimerStarted()) {
                controller.refreshUi();
            }
        });
        clockTimer.start();

        registerShortcuts(bottom);
    }

    private JPanel buildSidePanel(BoardPanel boardPanel) {
        JPanel side = new JPanel();
        side.setLayout(new javax.swing.BoxLayout(side, javax.swing.BoxLayout.Y_AXIS));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(200, 560));
        side.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 18));

        JLabel turnLabel = new JLabel("Dogs' Turn");
        turnLabel.setFont(Theme.LABEL_FONT);
        turnLabel.setForeground(Theme.DOG_PIECE);
        side.add(turnLabel);

        JLabel dogCountLabel = new JLabel("Dogs remaining: 16");
        dogCountLabel.setFont(Theme.BUTTON_FONT);
        dogCountLabel.setForeground(Theme.TEXT_LIGHT);
        side.add(dogCountLabel);

        JLabel timerLabel = new JLabel("Time: 00:00");
        timerLabel.setFont(Theme.BUTTON_FONT);
        timerLabel.setForeground(Theme.TEXT_GOLD);
        side.add(timerLabel);

        side.add(javax.swing.Box.createVerticalStrut(12));

        JLabel histTitle = new JLabel("Move History");
        histTitle.setForeground(Theme.TEXT_GOLD);
        side.add(histTitle);
        DefaultListModel<String> historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        historyList.setBackground(new java.awt.Color(50, 36, 28));
        historyList.setForeground(Theme.TEXT_LIGHT);
        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setPreferredSize(new Dimension(190, 320));
        side.add(scroll);

        JCheckBox unicode = new JCheckBox("Unicode piece icons (虎/犬)", true);
        unicode.setOpaque(false);
        unicode.setForeground(Theme.TEXT_LIGHT);
        unicode.addActionListener(e -> boardPanel.setUseUnicodeIcons(unicode.isSelected()));
        side.add(unicode);

        side.putClientProperty("turnLabel", turnLabel);
        side.putClientProperty("dogCountLabel", dogCountLabel);
        side.putClientProperty("timerLabel", timerLabel);
        side.putClientProperty("historyModel", historyModel);
        return side;
    }

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        bar.setOpaque(false);

        JButton undoBtn = styledButton("Undo (Ctrl+Z)");
        undoBtn.addActionListener(e -> controller.undo());

        JButton restartBtn = styledButton("New Game (Ctrl+R)");
        restartBtn.addActionListener(e -> controller.newGame());

        JButton rulesBtn = styledButton("Rules");
        rulesBtn.addActionListener(e -> RulesDialog.show(this));

        JButton saveBtn = styledButton("Save");
        saveBtn.addActionListener(e -> saveGame());

        JButton loadBtn = styledButton("Load");
        loadBtn.addActionListener(e -> loadGame());

        JCheckBox sound = new JCheckBox("Sound", true);
        sound.setOpaque(false);
        sound.setForeground(Theme.TEXT_LIGHT);
        sound.addActionListener(e -> SoundManager.getInstance().setEnabled(sound.isSelected()));

        bar.add(undoBtn);
        bar.add(restartBtn);
        bar.add(rulesBtn);
        bar.add(saveBtn);
        bar.add(loadBtn);
        bar.add(sound);
        bar.putClientProperty("undoBtn", undoBtn);
        return bar;
    }

    private JButton styledButton(String text) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setFont(Theme.BUTTON_FONT);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorderPainted(true);
        b.setBackground(Theme.BUTTON_BG);
        b.setForeground(Theme.TEXT_GOLD);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BUTTON_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void registerShortcuts(JPanel bottom) {
        getRootPane().registerKeyboardAction(
                e -> controller.undo(),
                KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(
                e -> controller.newGame(),
                KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void saveGame() {
        Path path = Path.of("saves", "game.ser");
        try {
            java.nio.file.Files.createDirectories(path.getParent());
            SaveGameUtil.save(logic, path);
            JOptionPane.showMessageDialog(this, "Saved to " + path.toAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadGame() {
        Path path = Path.of("saves", "game.ser");
        try {
            SaveGameUtil.load(logic, path);
            controller.refreshUi();
            JOptionPane.showMessageDialog(this, "Loaded from " + path.toAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Load failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Launches the application.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TigerHuntingGame game = new TigerHuntingGame();
            game.setVisible(true);
        });
    }
}

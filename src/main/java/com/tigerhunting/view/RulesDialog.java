package com.tigerhunting.view;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * Popup summarizing key rules and figure references.
 */
public final class RulesDialog {

    private RulesDialog() {
    }

    public static void show(JFrame parent) {
        JDialog dialog = new JDialog(parent, "捕虎棋 Rules", true);
        dialog.setLayout(new BorderLayout(12, 12));
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.PANEL_BG);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Tiger Hunting (捕虎棋 / Bǔ Hǔ Qí)");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT_GOLD);
        content.add(title, BorderLayout.NORTH);

        String rules = """
                BOARD
                • 25 intersections (5×5 grid with horizontal, vertical, and diagonal lines).
                • 5×5 grid plus a trap apex (陷阱) above the top row.
                • Tiger starts at the grid center; the trap is the top-most point.

                PIECES
                • 1 Tiger (虎) vs 16 Dogs (犬). Dogs move first.

                MOVEMENT
                • Alternate turns; click a piece then a highlighted destination.
                • Each move is exactly one step along a line to an empty point.

                TIGER CAPTURE (Fig. 5)
                • Tiger moves onto an empty point between two dogs on the same line
                  (Dog – empty – Dog) and removes both dogs.

                DOG SHIELD (Fig. 6)
                • If a dog move creates Dog–Tiger–Dog on a line, the tiger cannot
                  use sandwich capture on the following turn.

                VICTORY
                • Dogs: surround the tiger so it has no legal move, or trap it (Fig. 3–4).
                • Tiger: capture dogs until only 2 remain (automatic win, Fig. 7).
                • With only 2 dogs, dogs cannot trap the tiger.

                CONTROLS
                • Undo: button or Ctrl+Z (last full round when possible).
                • Restart: button or Ctrl+R.
                """;
        JTextArea area = new JTextArea(rules);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.BUTTON_FONT);
        area.setBackground(new Color(50, 36, 28));
        area.setForeground(Theme.TEXT_LIGHT);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(new JScrollPane(area), BorderLayout.CENTER);

        dialog.add(content, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}

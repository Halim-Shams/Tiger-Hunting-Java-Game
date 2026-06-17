package com.tigerhunting.view;

import java.awt.Color;
import java.awt.Font;

/**
 * Ancient Chinese-inspired palette for the UI.
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(26, 18, 12);
    public static final Color BOARD_LINE = new Color(212, 175, 55);
    public static final Color POINT_FILL = new Color(60, 42, 30);
    public static final Color TRAP_HIGHLIGHT = new Color(139, 0, 0, 120);
    public static final Color TRAP_RING = new Color(220, 50, 50);

    /** Tiger gradient endpoints (orange-gold). */
    public static final Color TIGER_GRADIENT_TOP = new Color(255, 210, 90);
    public static final Color TIGER_GRADIENT_BOTTOM = new Color(230, 120, 20);
    public static final Color TIGER_BORDER = new Color(255, 200, 60);
    public static final Color TIGER_GLYPH = new Color(80, 35, 5);

    /** Semi-matte ivory dog pieces. */
    public static final Color DOG_PIECE = new Color(245, 238, 225);
    public static final Color DOG_BORDER = new Color(72, 72, 78);
    public static final Color DOG_GLYPH = new Color(55, 55, 62);

    /** Legacy alias kept for turn-label tinting. */
    public static final Color TIGER_PIECE = TIGER_GRADIENT_TOP;

    public static final Color SELECTED_GLOW = new Color(255, 210, 80, 140);
    public static final Color SELECTED_RING = new Color(255, 235, 150, 200);
    public static final Color LEGAL_MOVE_GLOW = new Color(140, 255, 120, 55);
    public static final Color LEGAL_MOVE_RING = new Color(210, 255, 120, 170);

    public static final Color PANEL_BG = new Color(40, 28, 20);
    public static final Color TEXT_GOLD = new Color(255, 223, 120);
    public static final Color TEXT_LIGHT = new Color(245, 240, 230);

    public static final Color BUTTON_BG = new Color(32, 22, 16);
    public static final Color BUTTON_BORDER = new Color(180, 145, 60);

    public static final Font TITLE_FONT = new Font("Serif", Font.BOLD, 28);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.PLAIN, 14);

    private Theme() {
    }
}

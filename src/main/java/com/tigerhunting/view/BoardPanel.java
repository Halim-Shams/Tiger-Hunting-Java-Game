package com.tigerhunting.view;

import com.tigerhunting.GameConstants;
import com.tigerhunting.logic.GameLogic;
import com.tigerhunting.model.BoardGraph;
import com.tigerhunting.model.PieceType;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Vector-style board renderer for the standard 5×5 grid.
 */
public class BoardPanel extends JPanel {

    private static final int MIN_PAD = 28;

    /** Base radii at reference cell size (~116px); scaled in layout. */
    private static final double REF_CELL = 116.0;
    private static final double DOG_RADIUS_RATIO = 0.19;
    private static final double TIGER_RADIUS_RATIO = 0.225;
    private static final double POINT_RADIUS_RATIO = 0.065;
    private static final double CENTER_HUB_RATIO = 0.26;

    private final GameLogic logic;
    private final AnimationState animation = new AnimationState();
    private final ConfettiEffect confetti = new ConfettiEffect();

    private int selectedId = -1;
    private List<Integer> legalDestinations = List.of();
    private boolean useUnicodeIcons = true;
    private Consumer<Integer> clickListener;

    private final Map<Integer, Point2D.Double> layoutCache = new HashMap<>();
    private int cachedWidth = -1;
    private int cachedHeight = -1;
    private final Timer animationTimer;

    public BoardPanel(GameLogic logic) {
        this.logic = logic;
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(520, 600));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutCache.clear();
            }
        });
        animationTimer = new Timer(16, e -> animation.tick(this::repaint));
    }

    public void setClickListener(Consumer<Integer> listener) {
        this.clickListener = listener;
    }

    public void setUseUnicodeIcons(boolean useUnicodeIcons) {
        this.useUnicodeIcons = useUnicodeIcons;
        repaint();
    }

    public void setSelectedId(int selectedId) {
        this.selectedId = selectedId;
        if (selectedId >= 0) {
            legalDestinations = logic.getLegalDestinations(selectedId);
        } else {
            legalDestinations = List.of();
        }
        repaint();
    }

    public void clearSelection() {
        selectedId = -1;
        legalDestinations = List.of();
        repaint();
    }

    public AnimationState getAnimation() {
        return animation;
    }

    public void playConfetti() {
        confetti.burst(this);
    }

    public Point2D.Double getPointCenter(int id) {
        if (cachedWidth != getWidth() || cachedHeight != getHeight()) {
            layoutCache.clear();
            cachedWidth = getWidth();
            cachedHeight = getHeight();
        }
        return layoutCache.computeIfAbsent(id, this::computeCenter);
    }

    private record LayoutMetrics(
            double cellSize,
            double gridLeftX,
            double gridTopY,
            double startY,
            double dogRadius,
            double tigerRadius,
            double pointRadius,
            double centerHubRadius) {
    }

    private LayoutMetrics layoutMetrics() {
        double availW = getWidth() - MIN_PAD * 2.0;
        double availH = getHeight() - MIN_PAD * 2.0;
        if (availW <= 0 || availH <= 0) {
            availW = 464;
            availH = 520;
        }

        // 5×5 grid plus one extra cell above for the diamond
        double boardScale = 0.98;

        double usableHeight = availH / 1.45; // reserve space for diamond
        double gridSide = Math.min(availW, usableHeight) * boardScale;
        double cellSize = gridSide / (GameConstants.BOARD_SIZE - 1);
        double totalHeight = gridSide + cellSize; // diamond adds one cell
        double gridLeftX = (getWidth() - gridSide) / 2.0;
        
        // center the whole board including the diamond
        double startY = (getHeight() - totalHeight) / 2.0 + cellSize * 1.4;
        double gridTopY = startY;
        

        double scale = cellSize / REF_CELL;
        return new LayoutMetrics(
                cellSize,
                gridLeftX,
                gridTopY,
                startY,
                REF_CELL * DOG_RADIUS_RATIO * scale,
                REF_CELL * TIGER_RADIUS_RATIO * scale,
                REF_CELL * POINT_RADIUS_RATIO * scale,
                REF_CELL * CENTER_HUB_RATIO * scale);
    }

    private LayoutMetrics metrics() {
        return layoutMetrics();
    }

    private Point2D.Double computeCenter(int id) {
        LayoutMetrics m = metrics();

        // Normal 5×5 grid
        if (id < GameConstants.GRID_POINT_COUNT) {
            int row = id / GameConstants.BOARD_SIZE;
            int col = id % GameConstants.BOARD_SIZE;

            return new Point2D.Double(
                    m.gridLeftX() + col * m.cellSize(),
                    m.gridTopY() + row * m.cellSize());
        }

        // Existing top-center grid node (id 2)
        Point2D.Double topCenter = new Point2D.Double(
                m.gridLeftX() + 2 * m.cellSize(),
                m.gridTopY());

        double diamondWidth = m.cellSize() * 0.75;
        double diamondHeight = m.cellSize() * 0.80;

        switch (id) {

            // left node of diamond
            case GameConstants.DIAMOND_MIDDLE_LEFT:
                return new Point2D.Double(
                        topCenter.x - diamondWidth,
                        topCenter.y - diamondHeight);

            // center node of diamond
            case GameConstants.DIAMOND_MIDDLE_CENTER:
                return new Point2D.Double(
                        topCenter.x,
                        topCenter.y - diamondHeight);

            // right node of diamond
            case GameConstants.DIAMOND_MIDDLE_RIGHT:
                return new Point2D.Double(
                        topCenter.x + diamondWidth,
                        topCenter.y - diamondHeight);

            // top apex (trap)
            case GameConstants.TRAP_POINT_ID:
                return new Point2D.Double(
                        topCenter.x,
                        topCenter.y - m.cellSize() * 1.6);

            default:
                return topCenter;
        }
    }



    private double pieceRadius(PieceType type) {
        LayoutMetrics m = metrics();
        return type == PieceType.TIGER ? m.tigerRadius() : m.dogRadius();
    }

    private void handleClick(int x, int y) {
        if (!logic.isPlaying() || animation.isActive()) {
            return;
        }
        int hit = findNearestPoint(x, y);
        if (hit >= 0 && clickListener != null) {
            clickListener.accept(hit);
        }
    }

    private int findNearestPoint(int x, int y) {
        LayoutMetrics m = metrics();
        int best = -1;
        double bestDist = m.pointRadius() * 4.5;
        for (int id = 0; id < GameConstants.POINT_COUNT; id++) {
            Point2D.Double c = getPointCenter(id);
            double d = c.distance(x, y);
            if (d < bestDist) {
                bestDist = d;
                best = id;
            }
        }
        return best;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        paintBackgroundPattern(g2);
        paintBoardLines(g2);
        paintCentralHub(g2);
        paintTrapHub(g2);
        paintIntersectionPoints(g2);
        paintHighlights(g2);
        paintPieces(g2);
        confetti.paint(g2);
        g2.dispose();
    }

    private void paintBackgroundPattern(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 8));
        for (int i = 0; i < getWidth(); i += 24) {
            g2.drawLine(i, 0, i, getHeight());
        }
        for (int j = 0; j < getHeight(); j += 24) {
            g2.drawLine(0, j, getWidth(), j);
        }
    }

    private void paintBoardLines(Graphics2D g2) {
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(Theme.BOARD_LINE);
        for (int[] edge : BoardGraph.getAllEdges()) {
            drawEdge(g2, edge[0], edge[1]);
        }
    }

    private void drawEdge(Graphics2D g2, int fromId, int toId) {
        Point2D.Double a = getPointCenter(fromId);
        Point2D.Double b = getPointCenter(toId);
        g2.drawLine((int) a.x, (int) a.y, (int) b.x, (int) b.y);
    }

    /**
     * Large central grid intersection (tiger start) — no trap label.
     */
    private void paintCentralHub(Graphics2D g2) {
        LayoutMetrics m = metrics();
        Point2D.Double c = getPointCenter(BoardGraph.CENTER_ID);
        double r = m.centerHubRadius();
        g2.setColor(Theme.POINT_FILL);
        g2.fill(new Ellipse2D.Double(c.x - r, c.y - r, r * 2, r * 2));
        g2.setColor(Theme.BOARD_LINE);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(c.x - r, c.y - r, r * 2, r * 2));
    }

    // Trap apex shown as a larger outlined circle
    private void paintTrapHub(Graphics2D g2) {
        LayoutMetrics m = metrics();

        Point2D.Double c = getPointCenter(BoardGraph.TRAP_ID);

        double r = m.centerHubRadius() * 0.9;

        // Circle outline only
        g2.setColor(Theme.BOARD_LINE);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(
                c.x - r,
                c.y - r,
                r * 2,
                r * 2));

        // Labels
        g2.setColor(Theme.BOARD_LINE);

        // English label
        Font englishFont = new Font("SansSerif", Font.BOLD, 12);
        g2.setFont(englishFont);
        FontMetrics fm1 = g2.getFontMetrics();

        String english = "Trap";

        g2.drawString(
                english,
                (int)(c.x - fm1.stringWidth(english) / 2.0),
                (int)(c.y - r - 8));

        // Chinese label
        Font chineseFont = new Font("Serif", Font.PLAIN, 12);
        g2.setFont(chineseFont);
        FontMetrics fm2 = g2.getFontMetrics();

        String chinese = "陷阱";

        g2.drawString(
                chinese,
                (int)(c.x - fm2.stringWidth(chinese) / 2.0),
                (int)(c.y + r + fm2.getAscent() + 3));
    }


    private void paintIntersectionPoints(Graphics2D g2) {
        LayoutMetrics m = metrics();
        double pr = m.pointRadius();
        for (int id = 0; id < GameConstants.POINT_COUNT; id++) {
            if (id == BoardGraph.CENTER_ID || id == BoardGraph.TRAP_ID) {
                continue;
            }
            Point2D.Double c = getPointCenter(id);
            g2.setColor(Theme.POINT_FILL);
            g2.fill(new Ellipse2D.Double(c.x - pr, c.y - pr, pr * 2, pr * 2));
        }
    }

    private void paintHighlights(Graphics2D g2) {
        LayoutMetrics m = metrics();
        for (int dest : legalDestinations) {
            paintLegalMoveIndicator(g2, getPointCenter(dest), m.pointRadius());
        }
        if (selectedId >= 0) {
            PieceType selectedType = logic.getPieceAt(selectedId);
            double radius = pieceRadius(selectedType);
            paintSelectionGlow(g2, getPointCenter(selectedId), radius);
        }
    }

    private void paintLegalMoveIndicator(Graphics2D g2, Point2D.Double c, double baseRadius) {
        double outer = baseRadius * 2.6;
        double inner = baseRadius * 1.85;
        g2.setColor(Theme.LEGAL_MOVE_GLOW);
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(c.x - outer, c.y - outer, outer * 2, outer * 2));
        g2.setColor(Theme.LEGAL_MOVE_RING);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(c.x - inner, c.y - inner, inner * 2, inner * 2));
    }

    private void paintSelectionGlow(Graphics2D g2, Point2D.Double c, double radius) {
        double outer = radius + 10;
        g2.setColor(Theme.SELECTED_GLOW);
        g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(c.x - outer, c.y - outer, outer * 2, outer * 2));
        g2.setColor(Theme.SELECTED_RING);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(c.x - radius - 5, c.y - radius - 5,
                (radius + 5) * 2, (radius + 5) * 2));
    }

    private void paintPieces(Graphics2D g2) {
        PieceType[] board = logic.getBoardCopy();
        buildAnimationOverrides();

        for (AnimationState.AnimatedPiece ap : animation.getMovingPieces().values()) {
            paintAnimatedPiece(g2, ap);
        }

        for (int pointId = 0; pointId < GameConstants.POINT_COUNT; pointId++) {
            PieceType type = board[pointId];
            if (animation.getFadingDogIds().contains(pointId)) {
                float fade = 1f - animation.getFadeProgress();
                if (fade > 0) {
                    paintPiece(g2, pointId, PieceType.DOG, fade);
                }
                continue;
            }
            final int pid = pointId;
            if (animation.getMovingPieces().values().stream()
                    .anyMatch(ap -> ap.fromId() == pid || ap.toId() == pid)) {
                continue;
            }
            if (type != PieceType.EMPTY) {
                paintPiece(g2, pointId, type, 1f);
            }
        }
    }

    private Map<Integer, PieceType> buildAnimationOverrides() {
        Map<Integer, PieceType> map = new HashMap<>();
        for (AnimationState.AnimatedPiece ap : animation.getMovingPieces().values()) {
            map.put(ap.fromId(), PieceType.EMPTY);
            map.put(ap.toId(), PieceType.EMPTY);
        }
        return map;
    }

    private void paintAnimatedPiece(Graphics2D g2, AnimationState.AnimatedPiece ap) {
        Point2D.Double from = getPointCenter(ap.fromId());
        Point2D.Double to = getPointCenter(ap.toId());
        float t = animation.getProgress();
        double x = from.x + (to.x - from.x) * t;
        double y = from.y + (to.y - from.y) * t;
        paintPieceAt(g2, x, y, ap.type(), 1f);
    }

    private void paintPiece(Graphics2D g2, int id, PieceType type, float alpha) {
        Point2D.Double c = getPointCenter(id);
        paintPieceAt(g2, c.x, c.y, type, alpha);
    }

    private void paintPieceAt(Graphics2D g2, double x, double y, PieceType type, float alpha) {
        int alpha255 = (int) (255 * alpha);
        double radius = pieceRadius(type);

        if (type == PieceType.TIGER) {
            GradientPaint gradient = new GradientPaint(
                    (float) (x - radius), (float) (y - radius),
                    new Color(Theme.TIGER_GRADIENT_TOP.getRed(), Theme.TIGER_GRADIENT_TOP.getGreen(),
                            Theme.TIGER_GRADIENT_TOP.getBlue(), alpha255),
                    (float) (x + radius), (float) (y + radius),
                    new Color(Theme.TIGER_GRADIENT_BOTTOM.getRed(), Theme.TIGER_GRADIENT_BOTTOM.getGreen(),
                            Theme.TIGER_GRADIENT_BOTTOM.getBlue(), alpha255));
            g2.setPaint(gradient);
            g2.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
            g2.setColor(new Color(Theme.TIGER_BORDER.getRed(), Theme.TIGER_BORDER.getGreen(),
                    Theme.TIGER_BORDER.getBlue(), alpha255));
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
        } else {
            g2.setColor(new Color(Theme.DOG_PIECE.getRed(), Theme.DOG_PIECE.getGreen(),
                    Theme.DOG_PIECE.getBlue(), alpha255));
            g2.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
            g2.setColor(new Color(Theme.DOG_BORDER.getRed(), Theme.DOG_BORDER.getGreen(),
                    Theme.DOG_BORDER.getBlue(), alpha255));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
        }

        if (useUnicodeIcons) {
            String symbol = type == PieceType.TIGER ? "虎" : "犬";
            float fontSize = (float) (type == PieceType.TIGER ? radius * 0.95 : radius * 0.82);
            g2.setFont(new Font("Serif", Font.BOLD, Math.max(14, (int) fontSize)));
            Color glyph = type == PieceType.TIGER ? Theme.TIGER_GLYPH : Theme.DOG_GLYPH;
            g2.setColor(new Color(glyph.getRed(), glyph.getGreen(), glyph.getBlue(), alpha255));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(symbol, (int) (x - fm.stringWidth(symbol) / 2.0),
                    (int) (y + fm.getAscent() / 2.5));
        } else {
            g2.setColor(type == PieceType.TIGER ? Theme.TIGER_GLYPH : Theme.DOG_GLYPH);
            g2.drawString(type == PieceType.TIGER ? "T" : "D",
                    (int) x - 5, (int) y + 5);
        }
    }

    public void startAnimationForMove(PieceType type, int from, int to, List<Integer> captured,
                                      Runnable onEnd) {
        animation.startMove(type, from, to, () -> {
            if (!captured.isEmpty()) {
                animation.addFadingDogs(captured);
            } else if (onEnd != null) {
                onEnd.run();
            }
        });
        if (!captured.isEmpty()) {
            Timer end = new Timer(GameConstants.CAPTURE_FADE_MS, e -> {
                ((Timer) e.getSource()).stop();
                if (onEnd != null) {
                    onEnd.run();
                }
            });
            end.setRepeats(false);
            end.start();
        }
        animationTimer.start();
    }
}

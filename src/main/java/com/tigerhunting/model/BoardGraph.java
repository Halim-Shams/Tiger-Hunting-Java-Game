package com.tigerhunting.model;

import com.tigerhunting.GameConstants;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Static topology of the traditional Tiger Hunting (捕虎棋) board.
 * <p>
 * The playable surface is a 5×5 grid (25 points) plus a trap apex (id 25)
 * at the top of the mountain extension, connected to grid points 0, 2, and 4.
 * The tiger starts at the grid center (id 12); the trap / 陷阱 is the apex.
 * </p>
 *
 * @author Tiger Hunting Game Project
 */
public final class BoardGraph implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Trap apex / 陷阱 (peak of diamond above grid). */
    public static final int TRAP_ID = GameConstants.TRAP_POINT_ID;

    /** Diamond middle row nodes (left, center, right above grid). */
    public static final int DIAMOND_LEFT = GameConstants.DIAMOND_MIDDLE_LEFT;
    public static final int DIAMOND_CENTER = GameConstants.DIAMOND_MIDDLE_CENTER;
    public static final int DIAMOND_RIGHT = GameConstants.DIAMOND_MIDDLE_RIGHT;

    /** Grid center — tiger start. */
    public static final int TIGER_START_ID = GameConstants.TIGER_START_ID;

    /** Grid center intersection (same as tiger start). */
    public static final int CENTER_ID = GameConstants.CENTER_POINT_ID;

    private static final int[][] NEIGHBORS = buildAdjacency();

    private static final List<BoardPoint> ALL_POINTS = buildAllPoints();

    private BoardGraph() {
    }

    private static List<BoardPoint> buildAllPoints() {
        List<BoardPoint> list = new ArrayList<>(GameConstants.POINT_COUNT);
        for (int id = 0; id < GameConstants.POINT_COUNT; id++) {
            list.add(new BoardPoint(id));
        }
        return Collections.unmodifiableList(list);
    }

    /**
     * Grid uses 8-way connectivity; diamond extension above connects center column only.
     */
    private static int[][] buildAdjacency() {
        int[][] adj = new int[GameConstants.POINT_COUNT][];

        // Grid points: 8-way connectivity
        for (int id = 0; id < GameConstants.GRID_POINT_COUNT; id++) {
            BoardPoint p = new BoardPoint(id);
            List<Integer> neighbors = new ArrayList<>();
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) {
                        continue;
                    }
                    int nr = p.getRow() + dr;
                    int nc = p.getCol() + dc;
                    if (nr >= 0 && nr < GameConstants.BOARD_SIZE
                            && nc >= 0 && nc < GameConstants.BOARD_SIZE) {
                        neighbors.add(nr * GameConstants.BOARD_SIZE + nc);
                    }
                }
            }
            adj[id] = neighbors.stream().mapToInt(Integer::intValue).toArray();
        }

        // Left node
        adj[DIAMOND_LEFT] = new int[]{
                DIAMOND_CENTER,
                TRAP_ID,
                2
        };

        // Center node
        adj[DIAMOND_CENTER] = new int[]{
                DIAMOND_LEFT,
                DIAMOND_RIGHT,
                TRAP_ID,
                2
        };

        // Right node
        adj[DIAMOND_RIGHT] = new int[]{
                DIAMOND_CENTER,
                TRAP_ID,
                2
        };

        // Top-center grid node connects upward to all three diamond nodes
        adj[2] = appendNeighbor(adj[2], DIAMOND_LEFT);
        adj[2] = appendNeighbor(adj[2], DIAMOND_CENTER);
        adj[2] = appendNeighbor(adj[2], DIAMOND_RIGHT);

        // Trap connects downward to all three
        adj[TRAP_ID] = new int[]{
                DIAMOND_LEFT,
                DIAMOND_CENTER,
                DIAMOND_RIGHT
        };

        return adj;
    }

    private static int[] appendNeighbor(int[] neighbors, int extra) {
        for (int n : neighbors) {
            if (n == extra) {
                return neighbors;
            }
        }
        int[] extended = new int[neighbors.length + 1];
        System.arraycopy(neighbors, 0, extended, 0, neighbors.length);
        extended[neighbors.length] = extra;
        return extended;
    }

    public static int[] getNeighborIds(int pointId) {
        validateId(pointId);
        return NEIGHBORS[pointId].clone();
    }

    public static List<BoardPoint> getNeighbors(BoardPoint point) {
        int[] ids = getNeighborIds(point.getId());
        List<BoardPoint> result = new ArrayList<>(ids.length);
        for (int id : ids) {
            result.add(new BoardPoint(id));
        }
        return result;
    }

    public static List<BoardPoint> getAllPoints() {
        return ALL_POINTS;
    }

    public static BoardPoint getPoint(int id) {
        return ALL_POINTS.get(id);
    }

    public static boolean isTrap(int pointId) {
        return pointId == TRAP_ID;
    }

    public static int[] getInitialDogPositions() {
        return new int[]{
                0, 1, 2, 3, 4,
                5, 9,
                10, 14,
                15, 19,
                20, 21, 22, 23, 24
        };
    }

    public static List<Integer> getLineThrough(int originId, int throughId) {
        validateId(originId);
        validateId(throughId);
        if (originId == throughId) {
            return List.of(originId);
        }
        BoardPoint origin = new BoardPoint(originId);
        BoardPoint through = new BoardPoint(throughId);
        int dr = Integer.signum(through.getRow() - origin.getRow());
        int dc = Integer.signum(through.getCol() - origin.getCol());
        if (dr == 0 && dc == 0) {
            return List.of(originId);
        }
        if (dr != 0 && dc != 0
                && Math.abs(through.getRow() - origin.getRow()) != Math.abs(through.getCol() - origin.getCol())) {
            return List.of(originId);
        }

        Set<Integer> line = new LinkedHashSet<>();
        line.add(originId);
        collectRay(line, origin, dr, dc);
        collectRay(line, origin, -dr, -dc);
        return new ArrayList<>(line);
    }

    private static void collectRay(Set<Integer> line, BoardPoint start, int dr, int dc) {
        int row = start.getRow();
        int col = start.getCol();
        while (true) {
            row += dr;
            col += dc;
            Integer id = idAt(row, col);
            if (id == null) {
                break;
            }
            line.add(id);
        }
    }

    private static Integer idAt(int row, int col) {
        // Diamond extension rows above grid (row -1 and -2)
        if (row == -1) {
            if (col == 1) return DIAMOND_LEFT;
            if (col == 2) return DIAMOND_CENTER;
            if (col == 3) return DIAMOND_RIGHT;
        }
        if (row == -2 && col == 2) {
            return TRAP_ID;
        }
        // Standard grid
        if (row >= 0 && row < GameConstants.BOARD_SIZE
                && col >= 0 && col < GameConstants.BOARD_SIZE) {
            return row * GameConstants.BOARD_SIZE + col;
        }
        return null;
    }

    public static List<Integer> getSegment(int fromId, int toId) {
        List<Integer> line = getLineThrough(fromId, toId);
        if (!line.contains(fromId) || !line.contains(toId)) {
            return List.of(fromId, toId);
        }
        BoardPoint from = new BoardPoint(fromId);
        BoardPoint to = new BoardPoint(toId);
        int dr = Integer.signum(to.getRow() - from.getRow());
        int dc = Integer.signum(to.getCol() - from.getCol());
        List<Integer> segment = new ArrayList<>();
        int row = from.getRow();
        int col = from.getCol();
        while (true) {
            Integer id = idAt(row, col);
            if (id == null) {
                break;
            }
            segment.add(id);
            if (id == toId) {
                break;
            }
            row += dr;
            col += dc;
        }
        return segment;
    }

    /**
     * All line segments for rendering (grid + mountain extension).
     */
    public static List<int[]> getAllEdges() {
        List<int[]> edges = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (int id = 0; id < GameConstants.POINT_COUNT; id++) {
            for (int neighbor : NEIGHBORS[id]) {
                if (id < neighbor) {
                    String key = id + "-" + neighbor;
                    if (seen.add(key)) {
                        edges.add(new int[]{id, neighbor});
                    }
                }
            }
        }
        return edges;
    }

    /**
     * Extra outline edges that complete the mountain/trap silhouette above the grid.
     */
    public static List<int[]> getMountainOutlineEdges() {
        return List.of();
    }

    private static void validateId(int pointId) {
        if (pointId < 0 || pointId >= GameConstants.POINT_COUNT) {
            throw new IllegalArgumentException("Invalid point id: " + pointId);
        }
    }
}

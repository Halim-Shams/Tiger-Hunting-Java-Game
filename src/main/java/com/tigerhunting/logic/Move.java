package com.tigerhunting.logic;

import com.tigerhunting.model.Player;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * Immutable description of a single piece action.
 */
public class Move implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Player player;
    private final int fromId;
    private final int toId;
    private final List<Integer> capturedDogIds;

    public Move(Player player, int fromId, int toId, List<Integer> capturedDogIds) {
        this.player = player;
        this.fromId = fromId;
        this.toId = toId;
        this.capturedDogIds = List.copyOf(capturedDogIds);
    }

    public static Move simple(Player player, int fromId, int toId) {
        return new Move(player, fromId, toId, Collections.emptyList());
    }

    public Player getPlayer() {
        return player;
    }

    public int getFromId() {
        return fromId;
    }

    public int getToId() {
        return toId;
    }

    public List<Integer> getCapturedDogIds() {
        return capturedDogIds;
    }

    public boolean isCapture() {
        return !capturedDogIds.isEmpty();
    }

    @Override
    public String toString() {
        if (isCapture()) {
            return player + ": " + fromId + " -> " + toId + " (ate " + capturedDogIds + ")";
        }
        return player + ": " + fromId + " -> " + toId;
    }
}

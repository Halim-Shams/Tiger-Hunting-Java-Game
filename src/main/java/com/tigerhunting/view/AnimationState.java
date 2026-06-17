package com.tigerhunting.view;

import com.tigerhunting.GameConstants;
import com.tigerhunting.model.PieceType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tracks in-flight piece animations (translation and capture fade).
 */
public class AnimationState {

    private final Map<PieceType, AnimatedPiece> movingPieces = new HashMap<>();
    private final Set<Integer> fadingDogIds = new HashSet<>();
    private long animationStartMs;
    private boolean active;

    public void startMove(PieceType type, int fromId, int toId, Runnable onComplete) {
        movingPieces.clear();
        fadingDogIds.clear();
        movingPieces.put(type, new AnimatedPiece(type, fromId, toId, onComplete));
        animationStartMs = System.currentTimeMillis();
        active = true;
    }

    public void addFadingDogs(Iterable<Integer> dogIds) {
        for (int id : dogIds) {
            fadingDogIds.add(id);
        }
        animationStartMs = System.currentTimeMillis();
        active = true;
    }

    public boolean isActive() {
        return active;
    }

    public float getProgress() {
        long elapsed = System.currentTimeMillis() - animationStartMs;
        return Math.min(1f, elapsed / (float) GameConstants.MOVE_ANIMATION_MS);
    }

    public float getFadeProgress() {
        long elapsed = System.currentTimeMillis() - animationStartMs;
        return Math.min(1f, elapsed / (float) GameConstants.CAPTURE_FADE_MS);
    }

    public Map<PieceType, AnimatedPiece> getMovingPieces() {
        return movingPieces;
    }

    public Set<Integer> getFadingDogIds() {
        return fadingDogIds;
    }

    public void tick(Runnable repaint) {
        if (!active) {
            return;
        }
        float moveP = getProgress();
        float fadeP = getFadeProgress();
        if (moveP >= 1f) {
            for (AnimatedPiece ap : movingPieces.values()) {
                if (ap.onComplete != null) {
                    ap.onComplete.run();
                }
            }
            movingPieces.clear();
        }
        if (moveP >= 1f && (fadingDogIds.isEmpty() || fadeP >= 1f)) {
            fadingDogIds.clear();
            active = false;
        }
        repaint.run();
    }

    public record AnimatedPiece(PieceType type, int fromId, int toId, Runnable onComplete) {
    }
}

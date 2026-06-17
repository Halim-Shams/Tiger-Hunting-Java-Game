package com.tigerhunting.util;

import com.tigerhunting.logic.GameLogic;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * One-shot utility to write {@code saves/sample-game.ser} for the README bonus.
 */
public final class SaveGameBootstrap {

    private SaveGameBootstrap() {
    }

    public static void main(String[] args) throws Exception {
        GameLogic logic = new GameLogic();
        int dogTo = logic.getLegalDestinations(0).get(0);
        logic.tryMove(0, dogTo);
        int tigerPos = logic.getTigerPosition();
        int tigerTo = logic.getLegalDestinations(tigerPos).get(0);
        logic.tryMove(tigerPos, tigerTo);
        Path path = Path.of("saves", "sample-game.ser");
        Files.createDirectories(path.getParent());
        SaveGameUtil.save(logic, path);
        System.out.println("Wrote " + path.toAbsolutePath());
    }
}

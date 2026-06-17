package com.tigerhunting.util;

import com.tigerhunting.logic.GameLogic;
import com.tigerhunting.logic.GameSnapshot;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Bonus save/load helper using Java serialization.
 */
public final class SaveGameUtil {

    private static final Logger LOGGER = Logger.getLogger(SaveGameUtil.class.getName());

    private SaveGameUtil() {
    }

    public static void save(GameLogic logic, Path path) throws IOException {
        GameSnapshot snapshot = logic.createSnapshot();
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
            out.writeObject(snapshot);
        }
    }

    public static void load(GameLogic logic, Path path) throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            Object obj = in.readObject();
            if (obj instanceof GameSnapshot snapshot) {
                logic.restore(snapshot);
            } else {
                throw new IOException("Unexpected save format");
            }
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Save file incompatible", e);
            throw new IOException("Save file incompatible", e);
        }
    }
}

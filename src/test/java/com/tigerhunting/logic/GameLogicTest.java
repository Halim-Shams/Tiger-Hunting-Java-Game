package com.tigerhunting.logic;

import com.tigerhunting.GameConstants;
import com.tigerhunting.model.BoardGraph;
import com.tigerhunting.model.GameState;
import com.tigerhunting.model.PieceType;
import com.tigerhunting.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameLogicTest {

    private GameLogic logic;

    @BeforeEach
    void setUp() {
        logic = new GameLogic();
    }

    @Test
    void initialBoardHasSixteenDogsAndCenterTiger() {
        assertEquals(16, logic.getDogCount());
        assertEquals(PieceType.TIGER, logic.getPieceAt(BoardGraph.TIGER_START_ID));
        assertEquals(Player.DOGS, logic.getCurrentPlayer());
    }

    @Test
    void dogsMoveFirstToAdjacentEmpty() {
        List<Integer> moves = logic.getLegalDestinations(0);
        assertFalse(moves.isEmpty());
        assertTrue(logic.tryMove(0, moves.get(0)).isPresent());
        assertEquals(Player.TIGER, logic.getCurrentPlayer());
    }

    @Test
    void tigerAutoWinsWhenTwoDogsRemain() {
        PieceType[] b = new PieceType[GameConstants.POINT_COUNT];
        Arrays.fill(b, PieceType.EMPTY);
        b[12] = PieceType.TIGER;
        b[0] = PieceType.DOG;
        b[4] = PieceType.DOG;
        logic.setBoardStateForTest(b, Player.DOGS, GameState.PLAYING);
        logic.tryMove(0, 1);
        assertEquals(GameState.TIGER_VICTORY, logic.getGameState());
    }

    @Test
    void sandwichCaptureDetectsFlankingDogs() {
        PieceType[] b = new PieceType[GameConstants.POINT_COUNT];
        Arrays.fill(b, PieceType.EMPTY);
        b[12] = PieceType.TIGER;
        b[11] = PieceType.DOG;
        b[13] = PieceType.DOG;
        logic.setBoardStateForTest(b, Player.TIGER, GameState.PLAYING);
        List<Integer> cap = logic.detectSandwichCapture(12, 7);
        assertTrue(cap.contains(11));
        assertTrue(cap.contains(13));
    }

    @Test
    void formsDogTigerDogPattern() {
        PieceType[] b = new PieceType[GameConstants.POINT_COUNT];
        Arrays.fill(b, PieceType.EMPTY);
        b[12] = PieceType.TIGER;
        b[11] = PieceType.DOG;
        b[13] = PieceType.DOG;
        logic.setBoardStateForTest(b, Player.TIGER, GameState.PLAYING);
        assertTrue(logic.formsDogTigerDog());
    }

    @Test
    void undoRestoresPreviousState() {
        int to = logic.getLegalDestinations(0).get(0);
        logic.tryMove(0, to);
        assertTrue(logic.undo());
        assertEquals(Player.DOGS, logic.getCurrentPlayer());
    }
}

package site.evilskeleton.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import site.evilskeleton.pieces.Bishop;
import site.evilskeleton.pieces.King;
import site.evilskeleton.pieces.Knight;
import site.evilskeleton.pieces.Pawn;
import site.evilskeleton.pieces.Piece;
import site.evilskeleton.pieces.Queen;
import site.evilskeleton.pieces.Rook;

/**
 * Tests for the BoardController, which owns the logical state of the board.
 * These cover the two ways a board can be instantiated: CLASSIC and CHESS_960.
 */
public class BoardControllerTest {

    // Rows 2 through 5 are the empty middle of the board in both modes
    private static void assertMiddleOfBoardIsEmpty(Cell[][] board) {
        for (int row = 2; row <= 5; row++)
            for (int col = 0; col < 8; col++)
                assertNull(board[row][col].getpiece(), "cell " + row + "," + col + " should be empty");
    }

    // Both modes leave the pawns on their standard rows, black on row 1 and white on row 6
    private static void assertPawnsAreUntouched(Cell[][] board) {
        for (int col = 0; col < 8; col++) {
            assertInstanceOf(Pawn.class, board[1][col].getpiece(), "black pawn at column " + col);
            assertInstanceOf(Pawn.class, board[6][col].getpiece(), "white pawn at column " + col);
            assertEquals(1, board[1][col].getpiece().getcolor(), "black pawn colour at column " + col);
            assertEquals(0, board[6][col].getpiece().getcolor(), "white pawn colour at column " + col);
        }
    }

    @Test
    public void classicModeBuildsTheStandardStartingPosition() {
        BoardController controller = new BoardController(Mode.CLASSIC);
        Cell[][] board = controller.getBoardState();

        // Every square must exist and know its own coordinates
        for (int row = 0; row < 8; row++)
            for (int col = 0; col < 8; col++) {
                assertNotNull(board[row][col], "cell " + row + "," + col + " should exist");
                assertEquals(row, board[row][col].x, "cell row");
                assertEquals(col, board[row][col].y, "cell column");
            }

        Class<?>[] expectedBackRank = { Rook.class, Knight.class, Bishop.class, King.class,
                                        Queen.class, Bishop.class, Knight.class, Rook.class };
        for (int col = 0; col < 8; col++) {
            assertEquals(expectedBackRank[col], board[0][col].getpiece().getClass(),
                    "black back rank at column " + col);
            assertEquals(expectedBackRank[col], board[7][col].getpiece().getClass(),
                    "white back rank at column " + col);
            assertEquals(1, board[0][col].getpiece().getcolor(), "black back rank colour at column " + col);
            assertEquals(0, board[7][col].getpiece().getcolor(), "white back rank colour at column " + col);
        }

        assertPawnsAreUntouched(board);
        assertMiddleOfBoardIsEmpty(board);

        // The kings must be on their classic squares, and the tracked coordinates must
        // agree with where they actually stand. The check/checkmate code indexes the
        // board with these values, so a mismatch would break the whole game.
        assertEquals(7, controller.getKing(0).getx(), "white king row");
        assertEquals(3, controller.getKing(0).gety(), "white king column");
        assertEquals(0, controller.getKing(1).getx(), "black king row");
        assertEquals(3, controller.getKing(1).gety(), "black king column");
        assertSame(controller.getKing(0), board[7][3].getpiece(), "white king should sit on its tracked square");
        assertSame(controller.getKing(1), board[0][3].getpiece(), "black king should sit on its tracked square");

        // White always moves first
        assertEquals(0, controller.getChance(), "white should have the first turn");
    }

    @Test
    public void chess960ModeRandomizesTheBackRankButLeavesThePawnsAlone() {
        Set<String> layoutsSeen = new HashSet<String>();

        // The layout is random, so build a good number of boards and assert the
        // rules that must hold for every single one of them.
        for (int trial = 0; trial < 30; trial++) {
            BoardController controller = new BoardController(Mode.CHESS_960);
            Cell[][] board = controller.getBoardState();

            StringBuilder layout = new StringBuilder();
            Map<String, Integer> pieceCounts = new HashMap<String, Integer>();

            for (int col = 0; col < 8; col++) {
                Piece white = board[7][col].getpiece();
                Piece black = board[0][col].getpiece();
                assertNotNull(white, "white back rank at column " + col);
                assertNotNull(black, "black back rank at column " + col);
                assertEquals(0, white.getcolor(), "white back rank colour at column " + col);
                assertEquals(1, black.getcolor(), "black back rank colour at column " + col);

                // Both colours mirror the same randomized arrangement
                assertEquals(white.getClass(), black.getClass(),
                        "column " + col + " should hold the same kind of piece for both colours");

                String kind = white.getClass().getSimpleName();
                layout.append(kind).append('-');
                pieceCounts.merge(kind, 1, Integer::sum);
            }

            // Whatever the order, the back rank is always exactly one king, one queen,
            // two rooks, two knights and two bishops
            assertEquals(1, pieceCounts.getOrDefault("King", 0).intValue(), "number of kings");
            assertEquals(1, pieceCounts.getOrDefault("Queen", 0).intValue(), "number of queens");
            assertEquals(2, pieceCounts.getOrDefault("Rook", 0).intValue(), "number of rooks");
            assertEquals(2, pieceCounts.getOrDefault("Knight", 0).intValue(), "number of knights");
            assertEquals(2, pieceCounts.getOrDefault("Bishop", 0).intValue(), "number of bishops");

            assertPawnsAreUntouched(board);
            assertMiddleOfBoardIsEmpty(board);

            // The randomized king still has to know where it is
            King whiteKing = controller.getKing(0);
            King blackKing = controller.getKing(1);
            assertEquals(7, whiteKing.getx(), "white king row");
            assertEquals(0, blackKing.getx(), "black king row");
            assertSame(whiteKing, board[whiteKing.getx()][whiteKing.gety()].getpiece(),
                    "white king should sit on its tracked square");
            assertSame(blackKing, board[blackKing.getx()][blackKing.gety()].getpiece(),
                    "black king should sit on its tracked square");

            assertEquals(0, controller.getChance(), "white should have the first turn");

            layoutsSeen.add(layout.toString());
        }

        // With 5040 possible arrangements, 30 identical boards in a row would mean
        // the shuffle is not happening at all.
        assertTrue(layoutsSeen.size() > 1,
                "the back rank should be randomized, but every board was laid out the same: " + layoutsSeen);
    }
}

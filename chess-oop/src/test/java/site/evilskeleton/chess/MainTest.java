package site.evilskeleton.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import site.evilskeleton.pieces.King;
import site.evilskeleton.pieces.Knight;
import site.evilskeleton.pieces.Pawn;
import site.evilskeleton.pieces.Rook;

/**
 * Unit test for simple App.
 */
public class MainTest {

    @TempDir
    Path gameDataDir;

    private String originalUserDir;

    /*
     * Player reads and writes "chessgamedata.dat" out of System.getProperty("user.dir"),
     * which during a build is the project folder that holds the real save file. Point
     * user.dir at a fresh temporary folder for the duration of each test so the tests
     * get a clean slate and the real game data is left alone.
     */
    @BeforeEach
    public void redirectGameDataToTempFolder() {
        originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", gameDataDir.toAbsolutePath().toString());
    }

    @AfterEach
    public void restoreGameDataLocation() {
        System.setProperty("user.dir", originalUserDir);
    }

    //Builds a board of 64 empty cells so a test can set up an exact position
    private static Cell[][] emptyBoard() {
        Cell[][] board = new Cell[8][8];
        for (int row = 0; row < 8; row++)
            for (int col = 0; col < 8; col++)
                board[row][col] = new Cell(row, col, null);
        return board;
    }

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue() {
        assertTrue(true);
    }

    @Test
    public void updatePlayerSavesThePlayerAndOverwritesTheExistingRecord() {
        Player ada = new Player("Ada");
        ada.updateGamesPlayed();
        ada.updateGamesWon();
        ada.Update_Player();

        assertTrue(Files.exists(gameDataDir.resolve("chessgamedata.dat")),
                "saving a player should create the game data file");

        ArrayList<Player> afterFirstSave = Player.fetch_players();
        assertEquals(1, afterFirstSave.size(), "one player was saved");
        assertEquals("Ada", afterFirstSave.get(0).name());
        assertEquals(1, afterFirstSave.get(0).gamesplayed().intValue());
        assertEquals(1, afterFirstSave.get(0).gameswon().intValue());

        // Saving the same player again has to update the record in place rather
        // than appending a second copy of them
        ada.updateGamesPlayed();
        ada.Update_Player();

        ArrayList<Player> afterSecondSave = Player.fetch_players();
        assertEquals(1, afterSecondSave.size(), "re-saving a player should not create a duplicate record");
        assertEquals("Ada", afterSecondSave.get(0).name());
        assertEquals(2, afterSecondSave.get(0).gamesplayed().intValue(), "the updated stats should have been written");
        assertEquals(1, afterSecondSave.get(0).gameswon().intValue());
    }

    @Test
    public void fetchPlayersLoadsEveryStoredPlayer() {
        // Nothing has been saved yet, so there is no file to read
        assertTrue(Player.fetch_players().isEmpty(), "with no data file there should be no players");

        Player ada = new Player("Ada");
        ada.updateGamesPlayed();
        ada.Update_Player();

        Player grace = new Player("Grace");
        grace.updateGamesPlayed();
        grace.updateGamesPlayed();
        grace.updateGamesWon();
        grace.Update_Player();

        Player alan = new Player("Alan");
        alan.Update_Player();

        ArrayList<Player> loaded = Player.fetch_players();
        assertEquals(3, loaded.size(), "every saved player should be loaded back");

        Map<String, Player> byName = new HashMap<String, Player>();
        for (Player player : loaded)
            byName.put(player.name(), player);
        assertEquals(new HashSet<String>(Arrays.asList("Ada", "Grace", "Alan")), byName.keySet());

        assertEquals(1, byName.get("Ada").gamesplayed().intValue());
        assertEquals(0, byName.get("Ada").gameswon().intValue());
        assertEquals(2, byName.get("Grace").gamesplayed().intValue());
        assertEquals(1, byName.get("Grace").gameswon().intValue());
        assertEquals(0, byName.get("Alan").gamesplayed().intValue());
        assertEquals(0, byName.get("Alan").gameswon().intValue());

        // Loading rebuilds the players from the file, so they are copies and not
        // the very objects that were written out
        assertNotSame(grace, byName.get("Grace"));
    }

    @Test
    public void kingIsInDangerOnlyWhenAnEnemyPieceCanActuallyReachIt() {
        Cell[][] board = emptyBoard();
        King whiteKing = new King("WK", "/White_King.png", 0, 4, 4);
        board[4][4].setPiece(whiteKing);

        assertFalse(whiteKing.isindanger(board), "a lone king on an empty board is safe");

        // A black rook with a clear path along the rank puts the king in check
        board[4][0].setPiece(new Rook("BR01", "/Black_Rook.png", 1));
        assertTrue(whiteKing.isindanger(board), "an unobstructed enemy rook on the same rank is a threat");

        // Putting one of the king's own pieces in the way blocks that line
        board[4][2].setPiece(new Pawn("WP01", "/White_Pawn.png", 0));
        assertFalse(whiteKing.isindanger(board), "a friendly piece in the way blocks the rook");

        // A rook of the king's own colour is never a threat
        board[4][0].removePiece();
        board[4][2].removePiece();
        board[4][0].setPiece(new Rook("WR01", "/White_Rook.png", 0));
        assertFalse(whiteKing.isindanger(board), "a friendly rook is not a threat");

        // A knight attacks regardless of anything standing in between
        board[4][0].removePiece();
        board[3][2].setPiece(new Knight("BK01", "/Black_Knight.png", 1));
        assertTrue(whiteKing.isindanger(board), "an enemy knight a knight's move away is a threat");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void filterdestinationDropsTheMovesThatWouldExposeTheKing() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
                "Main is a JFrame, so this test needs a display to build one");

        /*
         * A pinned rook. The white rook on (4,2) is the only thing standing between
         * the black rook on (4,0) and the white king on (4,4):
         *
         *   column:   0     1     2     3     4
         *   row 4:  [BR01][    ][WR01][    ][ WK ]
         *
         * So the rook may only move along that rank. Stepping off it exposes the king
         * and filterdestination has to throw those moves away.
         */
        Cell[][] board = emptyBoard();
        King whiteKing = new King("WK", "/White_King.png", 0, 4, 4);
        King blackKing = new King("BK", "/Black_King.png", 1, 0, 0);
        board[4][4].setPiece(whiteKing);
        board[0][0].setPiece(blackKing);
        board[4][2].setPiece(new Rook("WR01", "/White_Rook.png", 0));
        board[4][0].setPiece(new Rook("BR01", "/Black_Rook.png", 1));

        // A controller holding these two kings, with white to move
        BoardController controller = new BoardController(Mode.CLASSIC);
        setPrivateField(controller, "wk", whiteKing);
        setPrivateField(controller, "bk", blackKing);
        assertEquals(0, controller.getChance(), "white should be the one to move");

        Constructor<Main> constructor = Main.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        Main main = constructor.newInstance();
        try {
            setPrivateField(main, "boardState", board);
            setPrivateField(main, "boardController", controller);

            Cell from = board[4][2];
            ArrayList<Cell> candidates = new ArrayList<Cell>(Arrays.asList(
                    board[4][1],   // still on the rank and still blocking  -> legal
                    board[4][0],   // captures the attacking rook           -> legal
                    board[3][2],   // steps off the rank, exposing the king -> illegal
                    board[5][2])); // steps off the rank, exposing the king -> illegal

            Method filterdestination =
                    Main.class.getDeclaredMethod("filterdestination", ArrayList.class, Cell.class);
            filterdestination.setAccessible(true);
            ArrayList<Cell> legal = (ArrayList<Cell>) filterdestination.invoke(main, candidates, from);

            Set<Cell> legalCells = new HashSet<Cell>(legal);
            assertEquals(2, legal.size(), "only the two moves along the rank keep the king safe");
            assertTrue(legalCells.contains(board[4][1]), "sliding along the rank should stay legal");
            assertTrue(legalCells.contains(board[4][0]), "capturing the attacker should stay legal");
            assertFalse(legalCells.contains(board[3][2]), "moving off the rank exposes the king");
            assertFalse(legalCells.contains(board[5][2]), "moving off the rank exposes the king");

            // filterdestination must not disturb the real board it was asked about
            assertEquals(4, candidates.size(), "the candidate list should not be modified");
            assertSameRookStillOnItsSquare(board);
        } finally {
            main.dispose();
        }
    }

    private static void assertSameRookStillOnItsSquare(Cell[][] board) {
        assertTrue(board[4][2].getpiece() instanceof Rook, "the rook should still be on its original square");
        assertEquals(0, board[4][2].getpiece().getcolor(), "and it should still be the white rook");
        assertTrue(board[4][0].getpiece() instanceof Rook, "the attacking rook should still be there");
        assertEquals(1, board[4][0].getpiece().getcolor(), "and it should still be the black rook");
    }
}

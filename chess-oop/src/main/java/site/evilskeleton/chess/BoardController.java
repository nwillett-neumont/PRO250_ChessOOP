package site.evilskeleton.chess;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import site.evilskeleton.pieces.*;

/**
 * This class owns the chess board's logical state (the pieces and the board
 * itself) independent of any Swing/UI code. It is responsible for
 * instantiating the board according to the selected {@link Mode} and for
 * exposing the state needed to drive the game's rules.
 */
public class BoardController {

    //Piece References (mirrors the piece fields previously declared in Main, minus anything UI related)
    private Rook wr01, wr02, br01, br02;
    private Knight wk01, wk02, bk01, bk02;
    private Bishop wb01, wb02, bb01, bb02;
    private Pawn wp[], bp[];
    private Queen wq, bq;
    private King wk, bk;

    //Board state and turn tracking
    private Cell boardState[][];
    private int chance = 0;

    //Constructor
    BoardController(Mode mode) {
        if (mode == Mode.CLASSIC)
            initializeClassicBoard();
        else
            initializeRandomizedBoard();
    }

    //Access Methods

    public Cell[][] getBoardState() {
        return boardState;
    }

    public int getChance() {
        return chance;
    }

    //Flips whose turn it is (0 = White, 1 = Black)
    public void toggleChance() {
        chance ^= 1;
    }

    //Returns the King belonging to the given color (0 = White, 1 = Black)
    public King getKing(int color) {
        if (color == 0)
            return wk;
        else
            return bk;
    }

    //Sets up the board exactly as it is laid out in Main for a standard game of Chess
    private void initializeClassicBoard() {
        wr01 = new Rook("WR01", "/White_Rook.png", 0);
        wr02 = new Rook("WR02", "/White_Rook.png", 0);
        br01 = new Rook("BR01", "/Black_Rook.png", 1);
        br02 = new Rook("BR02", "/Black_Rook.png", 1);
        wk01 = new Knight("WK01", "/White_Knight.png", 0);
        wk02 = new Knight("WK02", "/White_Knight.png", 0);
        bk01 = new Knight("BK01", "/Black_Knight.png", 1);
        bk02 = new Knight("BK02", "/Black_Knight.png", 1);
        wb01 = new Bishop("WB01", "/White_Bishop.png", 0);
        wb02 = new Bishop("WB02", "/White_Bishop.png", 0);
        bb01 = new Bishop("BB01", "/Black_Bishop.png", 1);
        bb02 = new Bishop("BB02", "/Black_Bishop.png", 1);
        wq = new Queen("WQ", "/White_Queen.png", 0);
        bq = new Queen("BQ", "/Black_Queen.png", 1);
        wk = new King("WK", "/White_King.png", 0, 7, 3);
        bk = new King("BK", "/Black_King.png", 1, 0, 3);
        wp = new Pawn[8];
        bp = new Pawn[8];
        for (int i = 0; i < 8; i++) {
            wp[i] = new Pawn("WP0" + (i + 1), "/White_Pawn.png", 0);
            bp[i] = new Pawn("BP0" + (i + 1), "/Black_Pawn.png", 1);
        }

        boardState = new Cell[8][8];
        Piece P;
        for (int i = 0; i < 8; i++)
            for (int j = 0; j < 8; j++) {
                P = null;
                if (i == 0 && j == 0)
                    P = br01;
                else if (i == 0 && j == 7)
                    P = br02;
                else if (i == 7 && j == 0)
                    P = wr01;
                else if (i == 7 && j == 7)
                    P = wr02;
                else if (i == 0 && j == 1)
                    P = bk01;
                else if (i == 0 && j == 6)
                    P = bk02;
                else if (i == 7 && j == 1)
                    P = wk01;
                else if (i == 7 && j == 6)
                    P = wk02;
                else if (i == 0 && j == 2)
                    P = bb01;
                else if (i == 0 && j == 5)
                    P = bb02;
                else if (i == 7 && j == 2)
                    P = wb01;
                else if (i == 7 && j == 5)
                    P = wb02;
                else if (i == 0 && j == 3)
                    P = bk;
                else if (i == 0 && j == 4)
                    P = bq;
                else if (i == 7 && j == 3)
                    P = wk;
                else if (i == 7 && j == 4)
                    P = wq;
                else if (i == 1)
                    P = bp[j];
                else if (i == 6)
                    P = wp[j];
                boardState[i][j] = new Cell(i, j, P);
            }
    }

    //Sets up the board with a randomized back rank (King, Queen, Bishop x2, Knight x2, Rook x2)
    //Pawns keep their original positions. Both colors share the same randomized layout.
    private void initializeRandomizedBoard() {
        wp = new Pawn[8];
        bp = new Pawn[8];
        for (int i = 0; i < 8; i++) {
            wp[i] = new Pawn("WP0" + (i + 1), "/White_Pawn.png", 0);
            bp[i] = new Pawn("BP0" + (i + 1), "/Black_Pawn.png", 1);
        }

        List<Character> backRank = new ArrayList<Character>(Arrays.asList('R', 'R', 'N', 'N', 'B', 'B', 'Q', 'K'));
        Collections.shuffle(backRank);

        boardState = new Cell[8][8];
        int rookCount = 0, knightCount = 0, bishopCount = 0;

        for (int col = 0; col < 8; col++) {
            Piece whitePiece, blackPiece;
            switch (backRank.get(col)) {
                case 'R':
                    rookCount++;
                    if (rookCount == 1) {
                        wr01 = new Rook("WR01", "/White_Rook.png", 0);
                        br01 = new Rook("BR01", "/Black_Rook.png", 1);
                        whitePiece = wr01;
                        blackPiece = br01;
                    } else {
                        wr02 = new Rook("WR02", "/White_Rook.png", 0);
                        br02 = new Rook("BR02", "/Black_Rook.png", 1);
                        whitePiece = wr02;
                        blackPiece = br02;
                    }
                    break;
                case 'N':
                    knightCount++;
                    if (knightCount == 1) {
                        wk01 = new Knight("WK01", "/White_Knight.png", 0);
                        bk01 = new Knight("BK01", "/Black_Knight.png", 1);
                        whitePiece = wk01;
                        blackPiece = bk01;
                    } else {
                        wk02 = new Knight("WK02", "/White_Knight.png", 0);
                        bk02 = new Knight("BK02", "/Black_Knight.png", 1);
                        whitePiece = wk02;
                        blackPiece = bk02;
                    }
                    break;
                case 'B':
                    bishopCount++;
                    if (bishopCount == 1) {
                        wb01 = new Bishop("WB01", "/White_Bishop.png", 0);
                        bb01 = new Bishop("BB01", "/Black_Bishop.png", 1);
                        whitePiece = wb01;
                        blackPiece = bb01;
                    } else {
                        wb02 = new Bishop("WB02", "/White_Bishop.png", 0);
                        bb02 = new Bishop("BB02", "/Black_Bishop.png", 1);
                        whitePiece = wb02;
                        blackPiece = bb02;
                    }
                    break;
                case 'Q':
                    wq = new Queen("WQ", "/White_Queen.png", 0);
                    bq = new Queen("BQ", "/Black_Queen.png", 1);
                    whitePiece = wq;
                    blackPiece = bq;
                    break;
                default: // 'K'
                    wk = new King("WK", "/White_King.png", 0, 7, col);
                    bk = new King("BK", "/Black_King.png", 1, 0, col);
                    whitePiece = wk;
                    blackPiece = bk;
                    break;
            }

            for (int row = 0; row < 8; row++) {
                Piece P = null;
                if (row == 0)
                    P = blackPiece;
                else if (row == 7)
                    P = whitePiece;
                else if (row == 1)
                    P = bp[col];
                else if (row == 6)
                    P = wp[col];
                boardState[row][col] = new Cell(row, col, P);
            }
        }
    }
}

package com.epitech.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {

    private Board board;

    @BeforeEach
    public void setUp() {
        board = new Board();
    }

    @Test
    public void testInitialBoardSetup() {
        // Test a few key pieces
        // White pieces
        assertEquals(Piece.PieceType.ROOK, board.getPiece(7, 0).getType());
        assertEquals(Piece.PieceColor.WHITE, board.getPiece(7, 0).getColor());
        assertEquals(Piece.PieceType.PAWN, board.getPiece(6, 3).getType());
        assertEquals(Piece.PieceColor.WHITE, board.getPiece(6, 3).getColor());

        // Black pieces
        assertEquals(Piece.PieceType.KING, board.getPiece(0, 4).getType());
        assertEquals(Piece.PieceColor.BLACK, board.getPiece(0, 4).getColor());
        assertEquals(Piece.PieceType.PAWN, board.getPiece(1, 5).getType());
        assertEquals(Piece.PieceColor.BLACK, board.getPiece(1, 5).getColor());

        // Empty squares
        assertNull(board.getPiece(4, 4));
    }

    @Test
    public void testWhitePawnMoves() {
        // Test initial one-step move
        assertTrue(board.movePiece(6, 4, 5, 4), "White pawn should move one step forward.");
        assertNotNull(board.getPiece(5, 4));
    }

    @Test
    public void testWhitePawnInitialTwoStepMove() {
        assertTrue(board.movePiece(6, 4, 4, 4), "White pawn should move two steps forward on its first move.");
        assertNotNull(board.getPiece(4, 4));
    }

    @Test
    public void testPawnCannotMoveTwoStepsIfNotInitial() {
        // Move pawn one step
        board.movePiece(6, 4, 5, 4);
        // Black makes a move
        board.movePiece(1, 4, 2, 4);
        // Now try to move the white pawn two steps
        assertFalse(board.movePiece(5, 4, 3, 4), "Pawn cannot move two steps after its initial move.");
    }

    @Test
    public void testPawnCannotMoveForwardIfBlocked() {
        // Move white pawn
        board.movePiece(6, 4, 5, 4);
        // Move black pawn to block
        board.movePiece(1, 4, 3, 4);
        board.movePiece(5, 4, 4, 4);
        // Now white pawn at 4,4 is blocked by black pawn at 3,4
        assertFalse(board.movePiece(4, 4, 3, 4), "Pawn cannot move forward if blocked.");
    }

    @Test
    public void testWhitePawnCapture() {
        // Set up a capture scenario
        board.movePiece(6, 4, 4, 4); // White pawn to e4
        board.movePiece(1, 3, 3, 3); // Black pawn to d5
        // White's turn again, pawn at e4 captures pawn at d5
        assertTrue(board.movePiece(4, 4, 3, 3), "White pawn should capture diagonally.");
        assertEquals(Piece.PieceType.PAWN, board.getPiece(3, 3).getType());
        assertEquals(Piece.PieceColor.WHITE, board.getPiece(3, 3).getColor());
    }

    @Test
    public void testRookValidMoveOnEmptyBoard() {
        // Clear a path for the white rook by moving pawns out of the way.
        board.movePiece(6, 0, 4, 0); // White P a4
        board.movePiece(1, 0, 3, 0); // Black P a5
        board.movePiece(7, 0, 5, 0); // White R a3
        board.movePiece(1, 1, 2, 1); // Black P b6
        
        // Now the rook is at (5,0) and the 5th rank is clear. Let's move it horizontally.
        assertTrue(board.movePiece(5, 0, 5, 4), "Rook should move horizontally on an open row.");
    }

    @Test
    public void testRookCannotJumpOverPieces() {
        // The path for the rook at (7,0) is blocked by the pawn at (6,0)
        assertFalse(board.movePiece(7, 0, 5, 0), "Rook cannot jump over its own pawn.");
    }

    @Test
    public void testRookInvalidDiagonalMove() {
        // Move pawn to free the rook
        board.movePiece(6, 1, 5, 1);
        board.movePiece(1, 1, 2, 1);
        // Try to move rook diagonally
        assertFalse(board.movePiece(7, 0, 6, 1), "Rook cannot move diagonally."); // This test is flawed if the rook is at 7,0
    }

    @Test
    public void testRookCapture() {
        // Setup a valid capture scenario
        // 1. White moves pawn h2 to h4
        board.movePiece(6, 7, 4, 7);
        // 2. Black moves pawn d7 to d5
        board.movePiece(1, 3, 3, 3);
        // 3. White moves rook h1 to h3
        board.movePiece(7, 7, 5, 7);
        // 4. Black moves pawn e7 to e5
        board.movePiece(1, 4, 3, 4);
        // 5. White rook at h3 (5,7) moves to d3 (5,3)
        board.movePiece(5, 7, 5, 3);
        // 6. Black pawn moves a7 to a6
        board.movePiece(1, 0, 2, 0);
        // 7. White rook at d3 (5,3) can now capture black pawn at d5 (3,3)
        assertTrue(board.movePiece(5, 3, 3, 3), "Rook should capture the black pawn.");
        assertEquals(Piece.PieceType.ROOK, board.getPiece(3, 3).getType());
        assertEquals(Piece.PieceColor.WHITE, board.getPiece(3, 3).getColor());
    }

    @Test
    public void testRookCannotCaptureOwnPiece() {
        // White's turn. Rook at (7,0), Pawn at (6,0).
        assertFalse(board.movePiece(7, 0, 6, 0), "Rook cannot capture its own pawn.");
    }

    @Test
    void testStalemateCondition() {
        // 1. Setup
        // Create an empty board for testing
        Board board = new Board(true); 

        // Create a classic stalemate position:
        // Black King at a8 (row 0, col 0)
        // White Queen at c7 (row 1, col 2)
        // White King at a6 (row 2, col 0)
        board.setPiece(0, 0, new Piece(Piece.PieceType.KING, Piece.PieceColor.BLACK));
        board.setPiece(1, 2, new Piece(Piece.PieceType.QUEEN, Piece.PieceColor.WHITE));
        board.setPiece(2, 0, new Piece(Piece.PieceType.KING, Piece.PieceColor.WHITE));

        // It's Black's turn to move.
        board.setCurrentPlayer(Piece.PieceColor.BLACK);

        // 2. Assertions
        // The black king is NOT in check...
        assertFalse(board.isKingInCheck(Piece.PieceColor.BLACK), "King should not be in check for a stalemate.");
        
        // ...but Black has no legal moves.
        assertTrue(board.isStalemate(Piece.PieceColor.BLACK), "Board should be in a stalemate condition for Black.");
    }

    @Test
    void testNotStalemateWhenMoveIsPossible() {
        // Setup a similar position, but give black a pawn that can move.
        Board board = new Board(true); 

        board.setPiece(0, 0, new Piece(Piece.PieceType.KING, Piece.PieceColor.BLACK));
        board.setPiece(4, 4, new Piece(Piece.PieceType.PAWN, Piece.PieceColor.BLACK)); // A pawn that can move
        board.setPiece(1, 2, new Piece(Piece.PieceType.QUEEN, Piece.PieceColor.WHITE));
        board.setPiece(2, 0, new Piece(Piece.PieceType.KING, Piece.PieceColor.WHITE));

        board.setCurrentPlayer(Piece.PieceColor.BLACK);

        // Assertions
        assertFalse(board.isKingInCheck(Piece.PieceColor.BLACK), "King should not be in check.");
        assertFalse(board.isStalemate(Piece.PieceColor.BLACK), "It should not be stalemate because the pawn can move.");
    }
}
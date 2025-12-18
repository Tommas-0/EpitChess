
package com.epitech.chess;

import java.util.ArrayList;

public class Board {
    public static final int BOARD_SIZE = 8;
    private Piece[][] board;
    private Piece.PieceColor currentPlayer;

    public Board() {

        board = new Piece[BOARD_SIZE][BOARD_SIZE];
        currentPlayer = Piece.PieceColor.WHITE;
        setupInitialPieces();
    }

    /**
     * Constructor for testing purposes. Creates an empty board.
     * @param forTesting A boolean flag to activate this constructor.
     */
    public Board(boolean forTesting) {
        board = new Piece[BOARD_SIZE][BOARD_SIZE];
        currentPlayer = Piece.PieceColor.WHITE; // Default to white's turn
    }

    public Piece getPiece(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return null;
        }
        return board[row][col];
    }

    public void setPiece(int row, int col, Piece piece) {
        board[row][col] = piece;
    }

    public Piece.PieceColor getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(Piece.PieceColor color) {
        this.currentPlayer = color;
    }

    public boolean movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        Piece pieceToMove = getPiece(fromRow, fromCol);
        if (pieceToMove == null || pieceToMove.getColor() != currentPlayer) {
            return false;
        }

        ArrayList<int[]> validMoves = getValidMoves(fromRow, fromCol);
        boolean isValid = false;
        for (int[] move : validMoves) {
            if (move[0] == toRow && move[1] == toCol) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            return false;
        }

        // Temporarily make the move to check for self-check
        Piece capturedPiece = getPiece(toRow, toCol);
        board[toRow][toCol] = pieceToMove;
        board[fromRow][fromCol] = null;

        // Check if the current player's king is in check after the move
        if (isKingInCheck(currentPlayer)) {
            // If it is, undo the move and return false (illegal move)
            board[fromRow][fromCol] = pieceToMove;
            board[toRow][toCol] = capturedPiece;
            return false;
        }

        currentPlayer = (currentPlayer == Piece.PieceColor.WHITE) ? Piece.PieceColor.BLACK : Piece.PieceColor.WHITE;
        return true;
    }

    /**
     * Checks if the king of a given color is currently under attack.
     * @param kingColor The color of the king to check.
     * @return true if the king is in check, false otherwise.
     */
    public boolean isKingInCheck(Piece.PieceColor kingColor) {
        int[] kingPos = findKingPosition(kingColor);
        if (kingPos == null) return false;

        Piece.PieceColor opponentColor = (kingColor == Piece.PieceColor.WHITE) ? Piece.PieceColor.BLACK : Piece.PieceColor.WHITE;

        // Check if any opponent piece can attack the king's square
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Piece piece = getPiece(r, c);
                if (piece != null && piece.getColor() == opponentColor) {
                    ArrayList<int[]> moves = getValidMoves(r, c);
                    for (int[] move : moves) {
                        if (move[0] == kingPos[0] && move[1] == kingPos[1]) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks if the given player is in checkmate.
     * A player is in checkmate if their king is in check and there are no legal moves to get out of check.
     * @param playerColor The color of the player to check.
     * @return true if the player is in checkmate, false otherwise.
     */
    public boolean isCheckmate(Piece.PieceColor playerColor) {
        // 1. The king must be in check to be checkmated.
        if (!isKingInCheck(playerColor)) {
            return false;
        }

        // 2. Check if there are any legal moves left that get the king out of check.
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Piece piece = getPiece(r, c);
                if (piece != null && piece.getColor() == playerColor) {
                    ArrayList<int[]> moves = getValidMoves(r, c);
                    for (int[] move : moves) {
                        int toRow = move[0];
                        int toCol = move[1];

                        // Simulate the move
                        Piece capturedPiece = getPiece(toRow, toCol);
                        board[toRow][toCol] = piece;
                        board[r][c] = null;

                        boolean stillInCheck = isKingInCheck(playerColor);

                        // Undo the move
                        board[r][c] = piece;
                        board[toRow][toCol] = capturedPiece;

                        if (!stillInCheck) {
                            // Found a legal move that saves the king. It's not checkmate.
                            return false;
                        }
                    }
                }
            }
        }
        return true; // No legal moves found to escape the check. It's checkmate.
    }

    /**
     * Checks if the given player is in stalemate.
     * A player is in stalemate if they are not in check and have no legal moves.
     * @param playerColor The color of the player to check.
     * @return true if the player is in stalemate, false otherwise.
     */
    public boolean isStalemate(Piece.PieceColor playerColor) {
        // 1. The king must NOT be in check for a stalemate.
        if (isKingInCheck(playerColor)) {
            return false;
        }

        // 2. Check if there are any legal moves left.
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Piece piece = getPiece(r, c);
                if (piece != null && piece.getColor() == playerColor) {
                    ArrayList<int[]> moves = getValidMoves(r, c);
                    for (int[] move : moves) {
                        int toRow = move[0];
                        int toCol = move[1];

                        // Simulate the move to see if it's legal (doesn't result in self-check)
                        Piece capturedPiece = getPiece(toRow, toCol);
                        board[toRow][toCol] = piece;
                        board[r][c] = null;

                        boolean stillInCheck = isKingInCheck(playerColor);

                        board[r][c] = piece;
                        board[toRow][toCol] = capturedPiece;

                        if (!stillInCheck) {
                            return false; // Found a legal move, so it's not stalemate.
                        }
                    }
                }
            }
        }
        return true; // No legal moves found. It's stalemate.
    }
    /**
     * Promotes a pawn at a given position to a new piece type.
     * @param row The row of the pawn.
     * @param col The column of the pawn.
     * @param newType The new piece type to promote to.
     */
    public void promotePawn(int row, int col, Piece.PieceType newType) {
        Piece pawn = getPiece(row, col);
        setPiece(row, col, new Piece(newType, pawn.getColor()));
    }
    /**
     * Generates a list of valid moves for a piece at a given position.
     */
    public ArrayList<int[]> getValidMoves(int fromRow, int fromCol) {
        ArrayList<int[]> moves = new ArrayList<>();
        Piece piece = getPiece(fromRow, fromCol);
        if (piece == null) {
            return moves;
        }

        MoveStrategy strategy;
        switch (piece.getType()) {
            case PAWN:
                strategy = new PawnMoveStrategy();
                break;
            case ROOK:
                strategy = new RookMoveStrategy();
                break;
            case KNIGHT:
                strategy = new KnightMoveStrategy();
                break;
            case BISHOP:
                strategy = new BishopMoveStrategy();
                break;
            case QUEEN:
                strategy = new QueenMoveStrategy();
                break;
            case KING:
                strategy = new KingMoveStrategy();
                break;
            default:
                return moves;
        }

        // Delegate move generation to the selected strategy.
        return strategy.generateMoves(this, piece, fromRow, fromCol);
    }

    /**
     * Finds the position of the king for a given color.
     * @param kingColor The color of the king to find.
     * @return An array [row, col] of the king's position, or null if not found.
     */
    private int[] findKingPosition(Piece.PieceColor kingColor) {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Piece p = getPiece(r, c);
                if (p != null && p.getType() == Piece.PieceType.KING && p.getColor() == kingColor) {
                    return new int[]{r, c};
                }
            }
        }
        return null;
    }

    private void setupInitialPieces() {
        // White pieces
        for (int i = 0; i < BOARD_SIZE; i++) {
            board[6][i] = new Piece(Piece.PieceType.PAWN, Piece.PieceColor.WHITE);
        }
        board[7][0] = new Piece(Piece.PieceType.ROOK, Piece.PieceColor.WHITE);
        board[7][1] = new Piece(Piece.PieceType.KNIGHT, Piece.PieceColor.WHITE);
        board[7][2] = new Piece(Piece.PieceType.BISHOP, Piece.PieceColor.WHITE);
        board[7][3] = new Piece(Piece.PieceType.QUEEN, Piece.PieceColor.WHITE);
        board[7][4] = new Piece(Piece.PieceType.KING, Piece.PieceColor.WHITE);
        board[7][5] = new Piece(Piece.PieceType.BISHOP, Piece.PieceColor.WHITE);
        board[7][6] = new Piece(Piece.PieceType.KNIGHT, Piece.PieceColor.WHITE);
        board[7][7] = new Piece(Piece.PieceType.ROOK, Piece.PieceColor.WHITE);

        // Black pieces
        for (int i = 0; i < BOARD_SIZE; i++) {
            board[1][i] = new Piece(Piece.PieceType.PAWN, Piece.PieceColor.BLACK);
        }
        board[0][0] = new Piece(Piece.PieceType.ROOK, Piece.PieceColor.BLACK);
        board[0][1] = new Piece(Piece.PieceType.KNIGHT, Piece.PieceColor.BLACK);
        board[0][2] = new Piece(Piece.PieceType.BISHOP, Piece.PieceColor.BLACK);
        board[0][3] = new Piece(Piece.PieceType.QUEEN, Piece.PieceColor.BLACK);
        board[0][4] = new Piece(Piece.PieceType.KING, Piece.PieceColor.BLACK);
        board[0][5] = new Piece(Piece.PieceType.BISHOP, Piece.PieceColor.BLACK);
        board[0][6] = new Piece(Piece.PieceType.KNIGHT, Piece.PieceColor.BLACK);
        board[0][7] = new Piece(Piece.PieceType.ROOK, Piece.PieceColor.BLACK);
    }
}

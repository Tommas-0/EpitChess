package com.epitech.chess;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the history of moves in a chess game.
 * Allows for move recording, undo functionality, and move notation.
 */
public class MoveHistory {
    
    private List<Move> moves;
    private int currentMoveIndex;

    public MoveHistory() {
        this.moves = new ArrayList<>();
        this.currentMoveIndex = -1;
    }

    /**
     * Adds a move to the history.
     */
    public void addMove(Move move) {
        // If we're not at the end of history (after undos), remove future moves
        if (currentMoveIndex < moves.size() - 1) {
            moves = new ArrayList<>(moves.subList(0, currentMoveIndex + 1));
        }
        moves.add(move);
        currentMoveIndex++;
    }

    /**
     * Gets the last move made.
     */
    public Move getLastMove() {
        if (currentMoveIndex >= 0 && currentMoveIndex < moves.size()) {
            return moves.get(currentMoveIndex);
        }
        return null;
    }

    /**
     * Checks if undo is possible.
     */
    public boolean canUndo() {
        return currentMoveIndex >= 0;
    }

    /**
     * Checks if redo is possible.
     */
    public boolean canRedo() {
        return currentMoveIndex < moves.size() - 1;
    }

    /**
     * Gets the move to undo.
     */
    public Move undo() {
        if (canUndo()) {
            Move move = moves.get(currentMoveIndex);
            currentMoveIndex--;
            return move;
        }
        return null;
    }

    /**
     * Gets the move to redo.
     */
    public Move redo() {
        if (canRedo()) {
            currentMoveIndex++;
            return moves.get(currentMoveIndex);
        }
        return null;
    }

    /**
     * Gets all moves in algebraic notation.
     */
    public List<String> getMovesNotation() {
        List<String> notation = new ArrayList<>();
        for (int i = 0; i <= currentMoveIndex; i++) {
            notation.add(moves.get(i).toAlgebraicNotation());
        }
        return notation;
    }

    /**
     * Gets the full move history.
     */
    public List<Move> getMoves() {
        return new ArrayList<>(moves.subList(0, currentMoveIndex + 1));
    }

    /**
     * Clears the move history.
     */
    public void clear() {
        moves.clear();
        currentMoveIndex = -1;
    }

    /**
     * Gets the number of moves made.
     */
    public int getMoveCount() {
        return currentMoveIndex + 1;
    }

    /**
     * Represents a single chess move with all necessary information for undo/redo.
     */
    public static class Move {
        private int fromRow;
        private int fromCol;
        private int toRow;
        private int toCol;
        private Piece movedPiece;
        private Piece capturedPiece;
        private Piece.PieceType promotedTo;
        private boolean wasEnPassant;
        private boolean wasCastling;
        private boolean wasCheck;
        private boolean wasCheckmate;

        public Move(int fromRow, int fromCol, int toRow, int toCol, Piece movedPiece) {
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
            this.movedPiece = movedPiece;
            this.capturedPiece = null;
            this.promotedTo = null;
            this.wasEnPassant = false;
            this.wasCastling = false;
            this.wasCheck = false;
            this.wasCheckmate = false;
        }

        // Getters and setters
        public int getFromRow() { return fromRow; }
        public int getFromCol() { return fromCol; }
        public int getToRow() { return toRow; }
        public int getToCol() { return toCol; }
        public Piece getMovedPiece() { return movedPiece; }
        public Piece getCapturedPiece() { return capturedPiece; }
        public void setCapturedPiece(Piece piece) { this.capturedPiece = piece; }
        public Piece.PieceType getPromotedTo() { return promotedTo; }
        public void setPromotedTo(Piece.PieceType type) { this.promotedTo = type; }
        public boolean wasEnPassant() { return wasEnPassant; }
        public void setEnPassant(boolean enPassant) { this.wasEnPassant = enPassant; }
        public boolean wasCastling() { return wasCastling; }
        public void setCastling(boolean castling) { this.wasCastling = castling; }
        public boolean wasCheck() { return wasCheck; }
        public void setCheck(boolean check) { this.wasCheck = check; }
        public boolean wasCheckmate() { return wasCheckmate; }
        public void setCheckmate(boolean checkmate) { this.wasCheckmate = checkmate; }

        /**
         * Converts the move to algebraic notation (e.g., "e4", "Nf3", "O-O").
         */
        public String toAlgebraicNotation() {
            StringBuilder notation = new StringBuilder();

            // Castling
            if (wasCastling) {
                if (toCol > fromCol) {
                    return "O-O"; // Kingside castling
                } else {
                    return "O-O-O"; // Queenside castling
                }
            }

            // Piece symbol (empty for pawns)
            if (movedPiece.getType() != Piece.PieceType.PAWN) {
                notation.append(getPieceSymbol(movedPiece.getType()));
            }

            // Starting file for pawn captures
            if (movedPiece.getType() == Piece.PieceType.PAWN && capturedPiece != null) {
                notation.append((char) ('a' + fromCol));
            }

            // Capture notation
            if (capturedPiece != null) {
                notation.append("x");
            }

            // Destination square
            notation.append((char) ('a' + toCol));
            notation.append(8 - toRow);

            // Promotion
            if (promotedTo != null) {
                notation.append("=").append(getPieceSymbol(promotedTo));
            }

            // Check or checkmate
            if (wasCheckmate) {
                notation.append("#");
            } else if (wasCheck) {
                notation.append("+");
            }

            return notation.toString();
        }

        private String getPieceSymbol(Piece.PieceType type) {
            switch (type) {
                case KING: return "K";
                case QUEEN: return "Q";
                case ROOK: return "R";
                case BISHOP: return "B";
                case KNIGHT: return "N";
                default: return "";
            }
        }

        @Override
        public String toString() {
            return toAlgebraicNotation();
        }
    }
}
package com.epitech.chess;

import java.util.ArrayList;
/**
 * Implements the movement strategy for a Pawn.
 * Pawns have the most complex movement rules in chess.
 */
public class PawnMoveStrategy implements MoveStrategy {

    @Override
    public ArrayList<int[]> generateMoves(Board board, Piece piece, int fromRow, int fromCol) {
        ArrayList<int[]> moves = new ArrayList<>();
        Piece.PieceColor color = piece.getColor();
        int forwardDirection = (color == Piece.PieceColor.WHITE) ? -1 : 1;

        // 1. Standard one-square move forward
        int oneStepRow = fromRow + forwardDirection;
        if (oneStepRow >= 0 && oneStepRow < Board.BOARD_SIZE && board.getPiece(oneStepRow, fromCol) == null) {
            moves.add(new int[]{oneStepRow, fromCol});

            // 2. Initial two-square move forward
            boolean isInitialMove = (color == Piece.PieceColor.WHITE && fromRow == 6) || (color == Piece.PieceColor.BLACK && fromRow == 1);
            int twoStepsRow = fromRow + 2 * forwardDirection;
            if (isInitialMove && board.getPiece(twoStepsRow, fromCol) == null) {
                moves.add(new int[]{twoStepsRow, fromCol});
            }
        }

        // Diagonal capture
        int[] captureCols = {fromCol - 1, fromCol + 1};
        for (int toCol : captureCols) {
            if (oneStepRow >= 0 && oneStepRow < Board.BOARD_SIZE && toCol >= 0 && toCol < Board.BOARD_SIZE) {
                Piece targetPiece = board.getPiece(oneStepRow, toCol);
                if (targetPiece != null && targetPiece.getColor() != color) {
                    moves.add(new int[]{oneStepRow, toCol});
                }
            }
        }

        // En passant would be added here in a more complete implementation.
        
        return moves;
    }
}